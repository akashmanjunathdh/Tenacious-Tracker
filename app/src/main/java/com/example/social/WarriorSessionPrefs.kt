package com.example.social

import android.content.Context

/**
 * Persists the non-sensitive "unlocked warrior session" marker per Firebase Auth UID
 * so users stay continuously signed in across app exits/restarts until they explicitly
 * Sign Out or manually Lock Vault.
 *
 * Never stores passwords, hashes, or tokens — Firebase Auth independently secures all
 * cloud requests with the active Google Sign-In session.
 */
class WarriorSessionPrefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun loadUnlockedProfile(uid: String): GymProfile? {
        if (uid.isBlank()) return null
        val savedUid = prefs.getString(KEY_UNLOCKED_UID, null) ?: return null
        if (savedUid != uid) return null
        val username = prefs.getString(KEY_USERNAME, null)?.takeIf { it.isNotBlank() } ?: return null
        return GymProfile(
            id = uid,
            userId = uid,
            username = username,
            displayName = prefs.getString(KEY_DISPLAY_NAME, null) ?: "Member",
            bio = prefs.getString(KEY_BIO, null) ?: "",
            favoriteWarriorId = prefs.getString(KEY_WARRIOR_ID, null) ?: "avatar_bolt",
            fitnessScore = prefs.getLong(KEY_FITNESS_SCORE, 100L),
            publicProfile = prefs.getBoolean(KEY_PUBLIC_PROFILE, true)
        )
    }

    fun markUnlocked(profile: GymProfile) {
        if (profile.userId.isBlank() || profile.username.isBlank()) return
        prefs.edit()
            .putString(KEY_UNLOCKED_UID, profile.userId)
            .putString(KEY_USERNAME, profile.username)
            .putString(KEY_DISPLAY_NAME, profile.displayName)
            .putString(KEY_BIO, profile.bio)
            .putString(KEY_WARRIOR_ID, profile.favoriteWarriorId)
            .putLong(KEY_FITNESS_SCORE, profile.fitnessScore)
            .putBoolean(KEY_PUBLIC_PROFILE, profile.publicProfile)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "tenacious_warrior_session"
        const val KEY_UNLOCKED_UID = "unlocked_uid"
        const val KEY_USERNAME = "username"
        const val KEY_DISPLAY_NAME = "display_name"
        const val KEY_BIO = "bio"
        const val KEY_WARRIOR_ID = "warrior_id"
        const val KEY_FITNESS_SCORE = "fitness_score"
        const val KEY_PUBLIC_PROFILE = "public_profile"
    }
}
