package com.example.social

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object FollowStatus {
    const val PENDING = "pending"
    const val ACCEPTED = "accepted"
}

@Keep
@IgnoreExtraProperties
data class WarriorCredentials(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val passwordHash: String = "",
    val passwordSalt: String = "",
    val kdfIterations: Long = PasswordVaultCrypto.DEFAULT_ITERATIONS.toLong(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GymProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val bio: String = "",
    val favoriteWarriorId: String = "avatar_bolt",
    val fitnessScore: Long = 100L,
    val publicProfile: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GymFollow(
    @DocumentId val id: String = "",
    val followerUid: String = "",
    val followerUsername: String = "",
    val followerDisplayName: String = "",
    val followerWarriorId: String = "avatar_bolt",
    val followingUid: String = "",
    val followingUsername: String = "",
    val followingDisplayName: String = "",
    val followingWarriorId: String = "avatar_bolt",
    val status: String = FollowStatus.ACCEPTED,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val isPending: Boolean get() = status == FollowStatus.PENDING
    val isAccepted: Boolean get() = status == FollowStatus.ACCEPTED
}

@Keep
@IgnoreExtraProperties
data class SharedGoalItem(
    val name: String = "",
    val progressPct: Int = 0,
    val completedDays: Int = 0,
    val totalDays: Int = 0,
    val isSingular: Boolean = false,
    val isWeightTracker: Boolean = false,
    val latestWeightLabel: String = "",
    val priority: String = "MEDIUM"
)

@Keep
@IgnoreExtraProperties
data class SharedGoalsSnapshot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val totalGoals: Int = 0,
    val overallProgressPct: Int = 0,
    val totalCompletedDays: Int = 0,
    val goals: List<SharedGoalItem> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class FriendGoalsTarget(
    val userId: String,
    val username: String,
    val displayName: String,
    val warriorId: String
)

data class AccountBootstrap(
    val profile: GymProfile?,
    val credentials: WarriorCredentials?
)
