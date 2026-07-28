package com.example.rentalhub.data.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Salted, iterated password hashing (SRS §15 "Encrypted Authentication").
 *
 * Stored format: `pbkdf2$<iterations>$<saltBase64>$<hashBase64>`.
 *
 * Earlier builds stored bare unsalted SHA-256 hex. [verify] still accepts those so
 * existing accounts keep working, and [needsUpgrade] lets the repository silently
 * re-hash them with PBKDF2 on the next successful sign-in.
 */
object PasswordHasher {

    private const val ALGORITHM = "PBKDF2WithHmacSHA1"
    private const val ITERATIONS = 25_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16
    private const val PREFIX = "pbkdf2"

    private val secureRandom = SecureRandom()

    fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val hash = derive(password, salt, ITERATIONS)
        return listOf(PREFIX, ITERATIONS.toString(), encode(salt), encode(hash)).joinToString("$")
    }

    fun verify(password: String, stored: String): Boolean {
        if (stored.isBlank()) return false
        return if (stored.startsWith("$PREFIX$")) {
            val parts = stored.split("$")
            if (parts.size != 4) return false
            val iterations = parts[1].toIntOrNull() ?: return false
            val salt = decode(parts[2]) ?: return false
            val expected = decode(parts[3]) ?: return false
            constantTimeEquals(derive(password, salt, iterations), expected)
        } else {
            constantTimeEquals(legacySha256(password).toByteArray(), stored.toByteArray())
        }
    }

    /** True when [stored] uses the old unsalted scheme and should be re-hashed. */
    fun needsUpgrade(stored: String): Boolean = !stored.startsWith("$PREFIX$")

    private fun derive(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH_BITS)
        return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
    }

    private fun legacySha256(password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray())
            .joinToString("") { "%02x".format(it) }

    private fun encode(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)

    private fun decode(value: String): ByteArray? =
        runCatching { Base64.decode(value, Base64.NO_WRAP) }.getOrNull()

    /** Compares without leaking length or position information through timing. */
    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var diff = 0
        for (i in a.indices) diff = diff or (a[i].toInt() xor b[i].toInt())
        return diff == 0
    }
}
