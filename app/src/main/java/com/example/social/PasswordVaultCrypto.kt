package com.example.social

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class HashedPassword(
    val hashBase64: String,
    val saltBase64: String,
    val iterations: Int
)

/**
 * Cryptographic password hashing & username validation helper.
 * Uses PBKDF2-HMAC-SHA256 with a 16-byte SecureRandom salt and constant-time digest comparison.
 * Plaintext passwords are never stored in Firestore or logged.
 */
object PasswordVaultCrypto {
    const val DEFAULT_ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"

    private val USERNAME_REGEX = Regex("^[a-z0-9_]{3,20}$")
    private val secureRandom = SecureRandom()

    fun normalizeUsername(raw: String): String {
        return raw.trim().lowercase().removePrefix("@")
    }

    fun isValidUsername(username: String): Boolean {
        return USERNAME_REGEX.matches(username)
    }

    fun hashPassword(password: String, iterations: Int = DEFAULT_ITERATIONS): HashedPassword {
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        val chars = password.toCharArray()
        return try {
            val derived = deriveKey(chars, salt, iterations)
            HashedPassword(
                hashBase64 = Base64.encodeToString(derived, Base64.NO_WRAP),
                saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP),
                iterations = iterations
            )
        } finally {
            chars.fill('\u0000')
        }
    }

    fun verifyPassword(
        password: String,
        expectedHashBase64: String,
        saltBase64: String,
        iterations: Int
    ): Boolean {
        if (expectedHashBase64.isBlank() || saltBase64.isBlank() || iterations < 100_000) {
            return false
        }
        val chars = password.toCharArray()
        return try {
            val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
            val expected = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
            val candidate = deriveKey(chars, salt, iterations)
            MessageDigest.isEqual(candidate, expected)
        } catch (_: Throwable) {
            false
        } finally {
            chars.fill('\u0000')
        }
    }

    private fun deriveKey(password: CharArray, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
