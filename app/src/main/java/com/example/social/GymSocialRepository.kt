package com.example.social

import android.content.Context
import com.example.R
import com.example.ui.GoalWithProgress
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Authenticated Firestore repository for Warrior Credentials, atomic unique @usernames,
 * Gym Squad community profiles, and the directed Follow graph.
 *
 * Always initialized against the named applet database (R.string.firestore_database_id).
 */
class GymSocialRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    suspend fun loadAccountBootstrap(userId: String): Result<AccountBootstrap> {
        val profilePath = "gym_profiles/$userId"
        val credPath = "users/$userId/private/credentials"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }

            val profileSnap = db.collection("gym_profiles").document(uid).get().await()
            val credSnap = db.collection("users").document(uid)
                .collection("private").document("credentials").get().await()

            val profile = if (profileSnap.exists()) {
                profileSnap.toObject(GymProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null

            val creds = if (credSnap.exists()) {
                credSnap.toObject(WarriorCredentials::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null

            Result.success(AccountBootstrap(profile = profile, credentials = creds))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "$profilePath | $credPath")
            Result.failure(e)
        }
    }

    suspend fun checkUsernameAvailable(rawUsername: String): Result<Boolean> {
        val normalized = PasswordVaultCrypto.normalizeUsername(rawUsername)
        if (!PasswordVaultCrypto.isValidUsername(normalized)) {
            return Result.failure(IllegalArgumentException("Use 3–20 lowercase letters, numbers, or underscores."))
        }
        val path = "usernames/$normalized"
        return try {
            requireUserId()
            val snap = db.collection("usernames").document(normalized).get().await()
            Result.success(!snap.exists())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    /**
     * Atomically reserves a unique lowercase @username, writes the owner-only salted PBKDF2
     * credentials document, and creates the public Gym Squad profile in a single Firestore transaction.
     */
    suspend fun registerWarriorAccount(
        rawUsername: String,
        password: String,
        displayName: String,
        bio: String,
        favoriteWarriorId: String,
        fitnessScore: Long
    ): Result<GymProfile> {
        val username = PasswordVaultCrypto.normalizeUsername(rawUsername)
        val cleanDisplay = displayName.trim().take(40)
        val cleanBio = bio.trim().take(180)
        val cleanWarrior = favoriteWarriorId.trim().lowercase().ifBlank { "avatar_bolt" }.take(30)
        val safeScore = fitnessScore.coerceIn(0L, 1_000_000L)

        if (!PasswordVaultCrypto.isValidUsername(username)) {
            return Result.failure(IllegalArgumentException("Username must be 3–20 chars (a-z, 0-9, _)."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (cleanDisplay.isEmpty()) {
            return Result.failure(IllegalArgumentException("Display name is required."))
        }

        val hashed = withContext(Dispatchers.Default) {
            PasswordVaultCrypto.hashPassword(password)
        }

        var logPath = "usernames/$username"
        return try {
            val uid = requireUserId()
            val usernameRef = db.collection("usernames").document(username)
            val credsRef = db.collection("users").document(uid)
                .collection("private").document("credentials")
            val profileRef = db.collection("gym_profiles").document(uid)
            logPath = "${usernameRef.path} + ${credsRef.path} + ${profileRef.path}"

            db.runTransaction { tx ->
                val existingName = tx.get(usernameRef)
                if (existingName.exists()) {
                    throw IllegalStateException("Username @$username is already taken.")
                }

                tx.set(
                    usernameRef,
                    mapOf(
                        "uid" to uid,
                        "username" to username,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                tx.set(
                    credsRef,
                    mapOf(
                        "userId" to uid,
                        "username" to username,
                        "passwordHash" to hashed.hashBase64,
                        "passwordSalt" to hashed.saltBase64,
                        "kdfIterations" to hashed.iterations,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                tx.set(
                    profileRef,
                    mapOf(
                        "userId" to uid,
                        "username" to username,
                        "displayName" to cleanDisplay,
                        "bio" to cleanBio,
                        "favoriteWarriorId" to cleanWarrior,
                        "fitnessScore" to safeScore,
                        "publicProfile" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(
                GymProfile(
                    id = uid,
                    userId = uid,
                    username = username,
                    displayName = cleanDisplay,
                    bio = cleanBio,
                    favoriteWarriorId = cleanWarrior,
                    fitnessScore = safeScore,
                    publicProfile = true
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, logPath)
            Result.failure(e)
        }
    }

    /**
     * Verifies the returning user's unique @username and password against their owner-only
     * salted PBKDF2 hash stored in Firestore.
     */
    suspend fun verifyVaultCredentials(
        userId: String,
        enteredUsername: String,
        enteredPassword: String
    ): Result<Boolean> {
        val normalized = PasswordVaultCrypto.normalizeUsername(enteredUsername)
        val credPath = "users/$userId/private/credentials"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val snap = db.collection("users").document(uid)
                .collection("private").document("credentials").get().await()
            val creds = snap.toObject(
                WarriorCredentials::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.failure(IllegalStateException("Credentials not found for this account."))

            if (creds.username != normalized) {
                return Result.success(false)
            }
            val verified = withContext(Dispatchers.Default) {
                PasswordVaultCrypto.verifyPassword(
                    password = enteredPassword,
                    expectedHashBase64 = creds.passwordHash,
                    saltBase64 = creds.passwordSalt,
                    iterations = creds.kdfIterations.toInt()
                )
            }
            Result.success(verified)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, credPath)
            Result.failure(e)
        }
    }

    suspend fun resetVaultPassword(userId: String, newPassword: String): Result<Unit> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        val hashed = withContext(Dispatchers.Default) {
            PasswordVaultCrypto.hashPassword(newPassword)
        }
        val credPath = "users/$userId/private/credentials"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            db.collection("users").document(uid)
                .collection("private").document("credentials")
                .update(
                    mapOf(
                        "passwordHash" to hashed.hashBase64,
                        "passwordSalt" to hashed.saltBase64,
                        "kdfIterations" to hashed.iterations,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, credPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        userId: String,
        displayName: String,
        bio: String,
        favoriteWarriorId: String,
        fitnessScore: Long,
        publicProfile: Boolean
    ): Result<Unit> {
        val cleanDisplay = displayName.trim().take(40)
        if (cleanDisplay.isEmpty()) {
            return Result.failure(IllegalArgumentException("Display name cannot be empty."))
        }
        val cleanBio = bio.trim().take(180)
        val cleanWarrior = favoriteWarriorId.trim().lowercase().ifBlank { "avatar_bolt" }.take(30)
        val safeScore = fitnessScore.coerceIn(0L, 1_000_000L)
        val path = "gym_profiles/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            db.collection("gym_profiles").document(uid)
                .update(
                    mapOf(
                        "displayName" to cleanDisplay,
                        "bio" to cleanBio,
                        "favoriteWarriorId" to cleanWarrior,
                        "fitnessScore" to safeScore,
                        "publicProfile" to publicProfile,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun findProfileByUsername(rawUsername: String): Result<GymProfile?> {
        val normalized = PasswordVaultCrypto.normalizeUsername(rawUsername)
        if (!PasswordVaultCrypto.isValidUsername(normalized)) {
            return Result.failure(IllegalArgumentException("Enter a valid @username (3–20 lowercase letters, digits, or _)."))
        }
        var path = "usernames/$normalized"
        return try {
            requireUserId()
            val nameSnap = db.collection("usernames").document(normalized).get().await()
            if (!nameSnap.exists()) return Result.success(null)
            val targetUid = nameSnap.getString("uid")
            if (targetUid.isNullOrBlank()) return Result.success(null)

            path = "gym_profiles/$targetUid"
            val profileSnap = db.collection("gym_profiles").document(targetUid).get().await()
            val profile = if (profileSnap.exists()) {
                profileSnap.toObject(GymProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    fun observeMyProfile(userId: String): Flow<GymProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "gym_profiles/$uid"
        emitAll(
            db.collection("gym_profiles").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(GymProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logListenerFailure(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    /**
     * Strictly aligned with firestore.rules: `allow list: if isSignedIn() && resource.data.publicProfile == true`.
     */
    fun observeCommunityProfiles(): Flow<List<GymProfile>> = flow {
        val uid = requireUserId()
        val path = "gym_profiles"
        emitAll(
            db.collection("gym_profiles")
                .whereEqualTo("publicProfile", true)
                .limit(60)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(GymProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logListenerFailure(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    /**
     * Strictly aligned with firestore.rules: `resource.data.followerUid == request.auth.uid`.
     */
    fun observeFollowing(userId: String): Flow<List<GymFollow>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "gym_follows"
        emitAll(
            db.collection("gym_follows")
                .whereEqualTo("followerUid", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(GymFollow::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logListenerFailure(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    /**
     * Strictly aligned with firestore.rules: `resource.data.followingUid == request.auth.uid`.
     */
    fun observeFollowers(userId: String): Flow<List<GymFollow>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "gym_follows"
        emitAll(
            db.collection("gym_follows")
                .whereEqualTo("followingUid", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(GymFollow::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logListenerFailure(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun followWarrior(myProfile: GymProfile, target: GymProfile): Result<Unit> {
        var path = "gym_follows"
        return try {
            val uid = requireUserId()
            require(uid == myProfile.userId) { "Profile owner mismatch" }
            require(target.userId.isNotBlank() && target.userId != uid) { "Cannot follow yourself" }

            val followId = "${uid}_${target.userId}"
            val docRef = db.collection("gym_follows").document(followId)
            path = docRef.path

            docRef.set(
                mapOf(
                    "followerUid" to uid,
                    "followerUsername" to myProfile.username,
                    "followerDisplayName" to myProfile.displayName.take(40),
                    "followerWarriorId" to myProfile.favoriteWarriorId.take(30),
                    "followingUid" to target.userId,
                    "followingUsername" to target.username,
                    "followingDisplayName" to target.displayName.take(40),
                    "followingWarriorId" to target.favoriteWarriorId.take(30),
                    "status" to FollowStatus.PENDING,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun unfollowWarrior(targetUserId: String): Result<Unit> {
        var path = "gym_follows"
        return try {
            val uid = requireUserId()
            require(targetUserId.isNotBlank()) { "Target user ID required" }
            val followId = "${uid}_${targetUserId}"
            val docRef = db.collection("gym_follows").document(followId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    /**
     * Approves an incoming pending follow request so the requester can view this user's shared goals & progress.
     */
    suspend fun acceptFollowRequest(followerUid: String): Result<Unit> {
        var path = "gym_follows"
        return try {
            val uid = requireUserId()
            require(followerUid.isNotBlank() && followerUid != uid) { "Invalid requester ID" }
            val followId = "${followerUid}_${uid}"
            val docRef = db.collection("gym_follows").document(followId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "status" to FollowStatus.ACCEPTED,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Declines an incoming follow request or removes an existing follower.
     */
    suspend fun declineOrRemoveFollower(followerUid: String): Result<Unit> {
        var path = "gym_follows"
        return try {
            val uid = requireUserId()
            require(followerUid.isNotBlank()) { "Requester ID required" }
            val followId = "${followerUid}_${uid}"
            val docRef = db.collection("gym_follows").document(followId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    /**
     * Syncs the owner's local goals & progress summary to `/shared_goals/{uid}`.
     * Server rules strictly restrict reads to the owner, Super Admin, and accepted followers.
     */
    suspend fun syncMySharedGoals(
        userId: String,
        goalsWithProgress: List<GoalWithProgress>
    ): Result<Unit> {
        val path = "shared_goals/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }

            val capped = goalsWithProgress.take(40)
            val totalCompletedDays = capped.sumOf { it.completedDays.size }.coerceIn(0, 100_000)
            val overallProgressPct = if (capped.isEmpty()) {
                0
            } else {
                (capped.map { it.progressPercentage.coerceIn(0f, 1f) }.average() * 100.0)
                    .toInt()
                    .coerceIn(0, 100)
            }

            val mappedGoals = capped.map { item ->
                val g = item.goal
                val latestWeightLabel = if (g.isWeightTracker) {
                    val latest = item.weightEntries.lastOrNull()
                    val currentStr = latest?.let {
                        String.format(Locale.US, "%.1f %s", it.weight, g.weightUnit)
                    } ?: "-- ${g.weightUnit}"
                    val targetStr = g.targetWeight?.let {
                        " -> " + String.format(Locale.US, "%.1f %s", it, g.weightUnit)
                    }.orEmpty()
                    (currentStr + targetStr).take(40)
                } else {
                    ""
                }
                val priorityLabel = when (g.priority) {
                    1 -> "CRITICAL"
                    2 -> "HIGH"
                    3 -> "MEDIUM"
                    else -> "LOW"
                }
                mapOf(
                    "name" to g.name.trim().take(60),
                    "progressPct" to (item.progressPercentage * 100f).toInt().coerceIn(0, 100),
                    "completedDays" to item.completedDays.size.coerceAtLeast(0),
                    "totalDays" to item.totalDays.coerceAtLeast(0),
                    "isSingular" to g.isSingular,
                    "isWeightTracker" to g.isWeightTracker,
                    "latestWeightLabel" to latestWeightLabel,
                    "priority" to priorityLabel
                )
            }

            db.collection("shared_goals").document(uid)
                .set(
                    mapOf(
                        "userId" to uid,
                        "totalGoals" to capped.size,
                        "overallProgressPct" to overallProgressPct,
                        "totalCompletedDays" to totalCompletedDays,
                        "goals" to mappedGoals,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Silent error logging; offline local tracking continues unaffected
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Fetches an accepted friend's synced goals & progress from `/shared_goals/{targetUserId}`.
     * Enforced server-side: returns PERMISSION_DENIED unless `gym_follows/{viewerUid}_{targetUid}.status == 'accepted'`.
     */
    suspend fun fetchFriendSharedGoals(targetUserId: String): Result<SharedGoalsSnapshot?> {
        val path = "shared_goals/$targetUserId"
        return try {
            requireUserId()
            require(targetUserId.isNotBlank()) { "Target user ID required" }
            val snap = db.collection("shared_goals").document(targetUserId).get().await()
            val snapshot = if (snap.exists()) {
                snap.toObject(SharedGoalsSnapshot::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                null
            }
            Result.success(snapshot)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    /**
     * Permanently deletes the current user's cloud account data after verifying their vault password:
     * all outgoing & incoming follow edges, public gym profile, owner-only credentials vault,
     * and releases the unique @username reservation.
     */
    suspend fun deleteWarriorAccount(userId: String, password: String): Result<Unit> {
        var currentPath = "users/$userId/private/credentials"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }

            val credsRef = db.collection("users").document(uid)
                .collection("private").document("credentials")
            val credSnap = credsRef.get().await()
            val creds = if (credSnap.exists()) {
                credSnap.toObject(
                    WarriorCredentials::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null

            if (creds != null) {
                val verified = withContext(Dispatchers.Default) {
                    PasswordVaultCrypto.verifyPassword(
                        password = password,
                        expectedHashBase64 = creds.passwordHash,
                        saltBase64 = creds.passwordSalt,
                        iterations = creds.kdfIterations.toInt()
                    )
                }
                if (!verified) {
                    return Result.failure(IllegalArgumentException("Incorrect password."))
                }
            }

            val profileRef = db.collection("gym_profiles").document(uid)
            val usernameToRelease = creds?.username?.takeIf { it.isNotBlank() } ?: run {
                currentPath = profileRef.path
                profileRef.get().await().getString("username").orEmpty()
            }

            currentPath = "gym_follows"
            val outgoingFollows = db.collection("gym_follows")
                .whereEqualTo("followerUid", uid)
                .get()
                .await()
            val incomingFollows = db.collection("gym_follows")
                .whereEqualTo("followingUid", uid)
                .get()
                .await()

            val refsToDelete = LinkedHashMap<String, com.google.firebase.firestore.DocumentReference>()
            for (doc in outgoingFollows.documents) {
                refsToDelete[doc.reference.path] = doc.reference
            }
            for (doc in incomingFollows.documents) {
                refsToDelete[doc.reference.path] = doc.reference
            }
            val sharedGoalsRef = db.collection("shared_goals").document(uid)
            refsToDelete[sharedGoalsRef.path] = sharedGoalsRef
            refsToDelete[profileRef.path] = profileRef
            refsToDelete[credsRef.path] = credsRef

            if (usernameToRelease.isNotBlank()) {
                val usernameRef = db.collection("usernames").document(usernameToRelease)
                currentPath = usernameRef.path
                val usernameSnap = usernameRef.get().await()
                if (usernameSnap.exists() && usernameSnap.getString("uid") == uid) {
                    refsToDelete[usernameRef.path] = usernameRef
                }
            }

            // Firestore limits WriteBatch to 500 operations; commit in safe chunks of 450.
            currentPath = "account_delete_batch/$uid"
            refsToDelete.values.chunked(450).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { ref -> batch.delete(ref) }
                batch.commit().await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, currentPath)
            Result.failure(e)
        }
    }

    /**
     * Checks whether the currently signed-in Google account has server-enforced Super Admin privileges
     * (either the verified bootstrapped developer email or a record in /admins/{uid}).
     */
    suspend fun checkIsSuperAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email.equals(BOOTSTRAPPED_SUPER_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        return try {
            db.collection("admins").document(user.uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Super Admin only: observes all warrior profiles in /gym_profiles (both public and private).
     * Strictly enforced server-side by firestore.rules (`isBootstrappedSuperAdmin()`).
     */
    fun observeAllProfilesForAdmin(): Flow<List<GymProfile>> = flow {
        val uid = requireUserId()
        val path = "gym_profiles"
        emitAll(
            db.collection("gym_profiles")
                .limit(200)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(GymProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logListenerFailure(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    /**
     * Super Admin only: edits any user's profile fields and optionally resets their salted vault password.
     */
    suspend fun adminUpdateUserProfile(
        targetUserId: String,
        displayName: String,
        bio: String,
        favoriteWarriorId: String,
        fitnessScore: Long,
        publicProfile: Boolean,
        newPassword: String? = null
    ): Result<Unit> {
        val cleanDisplay = displayName.trim().take(40)
        if (cleanDisplay.isEmpty()) {
            return Result.failure(IllegalArgumentException("Display name cannot be empty."))
        }
        val cleanBio = bio.trim().take(180)
        val cleanWarrior = favoriteWarriorId.trim().lowercase().ifBlank { "avatar_bolt" }.take(30)
        val safeScore = fitnessScore.coerceIn(0L, 1_000_000L)
        val trimmedPassword = newPassword?.takeIf { it.isNotEmpty() }
        if (trimmedPassword != null && trimmedPassword.length < 6) {
            return Result.failure(IllegalArgumentException("Reset password must be at least 6 characters."))
        }

        var currentPath = "gym_profiles/$targetUserId"
        return try {
            requireUserId()
            require(targetUserId.isNotBlank()) { "Target user ID is required." }

            db.collection("gym_profiles").document(targetUserId)
                .update(
                    mapOf(
                        "displayName" to cleanDisplay,
                        "bio" to cleanBio,
                        "favoriteWarriorId" to cleanWarrior,
                        "fitnessScore" to safeScore,
                        "publicProfile" to publicProfile,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

            if (trimmedPassword != null) {
                val hashed = withContext(Dispatchers.Default) {
                    PasswordVaultCrypto.hashPassword(trimmedPassword)
                }
                val credsRef = db.collection("users").document(targetUserId)
                    .collection("private").document("credentials")
                currentPath = credsRef.path
                credsRef.update(
                    mapOf(
                        "passwordHash" to hashed.hashBase64,
                        "passwordSalt" to hashed.saltBase64,
                        "kdfIterations" to hashed.iterations,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, currentPath)
            Result.failure(e)
        }
    }

    /**
     * Super Admin only: permanently deletes any target user's cloud profile, private credentials vault,
     * unique @username claim, and all outgoing & incoming follow edges.
     */
    suspend fun adminDeleteUser(targetUserId: String, targetUsername: String): Result<Unit> {
        var currentPath = "gym_profiles/$targetUserId"
        return try {
            val adminUid = requireUserId()
            require(targetUserId.isNotBlank()) { "Target user ID is required." }
            require(targetUserId != adminUid) {
                "Use Delete Account on your own profile card to delete your own account."
            }

            currentPath = "gym_follows"
            val outgoingFollows = db.collection("gym_follows")
                .whereEqualTo("followerUid", targetUserId)
                .get()
                .await()
            val incomingFollows = db.collection("gym_follows")
                .whereEqualTo("followingUid", targetUserId)
                .get()
                .await()

            val refsToDelete = LinkedHashMap<String, com.google.firebase.firestore.DocumentReference>()
            for (doc in outgoingFollows.documents) {
                refsToDelete[doc.reference.path] = doc.reference
            }
            for (doc in incomingFollows.documents) {
                refsToDelete[doc.reference.path] = doc.reference
            }

            val sharedGoalsRef = db.collection("shared_goals").document(targetUserId)
            val profileRef = db.collection("gym_profiles").document(targetUserId)
            val credsRef = db.collection("users").document(targetUserId)
                .collection("private").document("credentials")
            refsToDelete[sharedGoalsRef.path] = sharedGoalsRef
            refsToDelete[profileRef.path] = profileRef
            refsToDelete[credsRef.path] = credsRef

            val cleanUsername = PasswordVaultCrypto.normalizeUsername(targetUsername)
            if (cleanUsername.isNotBlank()) {
                val usernameRef = db.collection("usernames").document(cleanUsername)
                currentPath = usernameRef.path
                val usernameSnap = usernameRef.get().await()
                if (usernameSnap.exists() && usernameSnap.getString("uid") == targetUserId) {
                    refsToDelete[usernameRef.path] = usernameRef
                }
            }

            currentPath = "admin_delete_batch/$targetUserId"
            refsToDelete.values.chunked(450).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { ref -> batch.delete(ref) }
                batch.commit().await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, currentPath)
            Result.failure(e)
        }
    }

    private fun logListenerFailure(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    companion object {
        const val BOOTSTRAPPED_SUPER_ADMIN_EMAIL = "mynewlife2273@gmail.com"
    }
}
