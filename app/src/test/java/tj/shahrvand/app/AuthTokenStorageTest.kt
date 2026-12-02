package tj.shahrvand.app

import java.util.Base64
import javax.crypto.spec.SecretKeySpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class AuthTokenStorageTest {
    @Test
    fun aesGcmRoundTripsAndUsesFreshIvForEachEncryption() {
        val cipher = testCipher()
        val first = cipher.encrypt("access-secret", "access_token")
        val second = cipher.encrypt("access-secret", "access_token")

        assertNotEquals(first, second)
        assertFalse(first.contains("access-secret"))
        assertEquals("access-secret", cipher.decrypt(first, "access_token"))
    }

    @Test
    fun authenticatedDataPreventsSwappingAccessAndRefreshTokens() {
        val cipher = testCipher()
        val encrypted = cipher.encrypt("access-secret", "access_token")

        try {
            cipher.decrypt(encrypted, "refresh_token")
            fail("Ciphertext must not decrypt under a different token purpose")
        } catch (_: Exception) {
            // Expected: AES/GCM authentication fails when the purpose differs.
        }
    }

    @Test
    fun tamperedCiphertextIsRejected() {
        val cipher = testCipher()
        val encrypted = cipher.encrypt("refresh-secret", "refresh_token")
        val parts = encrypted.split('.', limit = 3)
        val bytes = Base64.getUrlDecoder().decode(parts[2])
        bytes[bytes.lastIndex] = (bytes.last().toInt() xor 1).toByte()
        val tampered = parts[0] + "." + parts[1] + "." +
            Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)

        try {
            cipher.decrypt(tampered, "refresh_token")
            fail("Tampered ciphertext must not be accepted")
        } catch (_: Exception) {
            // Expected: AES/GCM authentication fails.
        }
    }

    @Test
    fun migratesLegacyTokensOnlyAfterEncryptedValuesAreSaved() {
        val secure = MemoryTokenPreferences()
        val legacy = MemoryTokenPreferences()
        legacy.write(
            mapOf("access_token" to "legacy-access", "refresh_token" to "legacy-refresh"),
            mapOf("session_expires_at" to 1_900_000_000L)
        )
        val storage = AuthTokenStorage(secure, legacy, testCipher())

        val loaded = storage.load()

        assertEquals(AuthTokenSession("legacy-access", "legacy-refresh", 1_900_000_000L), loaded)
        assertNotEquals("legacy-access", secure.getString("access_token_encrypted_v1"))
        assertNotEquals("legacy-refresh", secure.getString("refresh_token_encrypted_v1"))
        assertNull(legacy.getString("access_token"))
        assertNull(legacy.getString("refresh_token"))
        assertEquals(1_900_000_000L, secure.getLong("session_expires_at_v1", 0L))
    }

    @Test
    fun savesRotatedTokensAndClearsLegacyPlaintext() {
        val secure = MemoryTokenPreferences()
        val legacy = MemoryTokenPreferences()
        val storage = AuthTokenStorage(secure, legacy, testCipher())
        val session = AuthTokenSession("new-access", "new-refresh", 1_900_000_123L)

        storage.save(session)

        assertEquals(session, storage.load())
        assertNull(legacy.getString("access_token"))
        assertNull(legacy.getString("refresh_token"))
    }

    @Test
    fun clearRemovesEncryptedAndLegacyTokens() {
        val secure = MemoryTokenPreferences()
        val legacy = MemoryTokenPreferences()
        val storage = AuthTokenStorage(secure, legacy, testCipher())
        storage.save(AuthTokenSession("access", "refresh", 100L))

        storage.clear()

        assertNull(secure.getString("access_token_encrypted_v1"))
        assertNull(secure.getString("refresh_token_encrypted_v1"))
        assertEquals(0L, secure.getLong("session_expires_at_v1", 0L))
        assertNull(legacy.getString("access_token"))
        assertNull(legacy.getString("refresh_token"))
    }

    @Test
    fun incompleteLegacySessionIsNotSilentlyDeleted() {
        val secure = MemoryTokenPreferences()
        val legacy = MemoryTokenPreferences()
        legacy.write(mapOf("access_token" to "legacy-access"), emptyMap())
        val storage = AuthTokenStorage(secure, legacy, testCipher())

        try {
            storage.load()
            fail("Incomplete legacy session must be surfaced")
        } catch (_: IllegalStateException) {
            // The incomplete legacy data is preserved for diagnosis/re-authentication.
        }

        assertEquals("legacy-access", legacy.getString("access_token"))
    }

    @Test
    fun failedEncryptedWritePreservesLegacyTokensForRetry() {
        val secure = MemoryTokenPreferences(failWrites = true)
        val legacy = MemoryTokenPreferences()
        legacy.write(
            mapOf("access_token" to "legacy-access", "refresh_token" to "legacy-refresh"),
            mapOf("session_expires_at" to 1_900_000_000L)
        )
        val storage = AuthTokenStorage(secure, legacy, testCipher())

        try {
            storage.load()
            fail("A failed encrypted write must stop migration")
        } catch (_: IllegalStateException) {
            // Legacy values remain until encrypted storage is durable.
        }

        assertEquals("legacy-access", legacy.getString("access_token"))
        assertEquals("legacy-refresh", legacy.getString("refresh_token"))
        assertNull(secure.getString("access_token_encrypted_v1"))
    }

    @Test
    fun corruptEncryptedSessionDoesNotFallBackToLegacyPlaintext() {
        val secure = MemoryTokenPreferences()
        val legacy = MemoryTokenPreferences()
        secure.write(
            mapOf(
                "access_token_encrypted_v1" to "v1.bad.bad",
                "refresh_token_encrypted_v1" to "v1.bad.bad"
            ),
            mapOf("session_expires_at_v1" to 100L)
        )
        legacy.write(
            mapOf("access_token" to "legacy-access", "refresh_token" to "legacy-refresh"),
            emptyMap()
        )
        val storage = AuthTokenStorage(secure, legacy, testCipher())

        try {
            storage.load()
            fail("Corrupt encrypted data must not trigger plaintext fallback")
        } catch (_: Exception) {
            // Require re-authentication rather than using legacy plaintext.
        }

        assertEquals("legacy-access", legacy.getString("access_token"))
        assertEquals("legacy-refresh", legacy.getString("refresh_token"))
    }

    private fun testCipher() = AesGcmTokenCipher(
        keyProvider = { SecretKeySpec(ByteArray(32) { (it + 1).toByte() }, "AES") }
    )

    private class MemoryTokenPreferences(
        private val failWrites: Boolean = false
    ) : TokenPreferences {
        private val strings = mutableMapOf<String, String>()
        private val longs = mutableMapOf<String, Long>()

        override fun getString(key: String): String? = strings[key]

        override fun getLong(key: String, defaultValue: Long): Long =
            longs[key] ?: defaultValue

        override fun write(strings: Map<String, String>, longs: Map<String, Long>): Boolean {
            if (failWrites) return false
            this.strings.putAll(strings)
            this.longs.putAll(longs)
            return true
        }

        override fun remove(keys: Set<String>): Boolean {
            keys.forEach {
                strings.remove(it)
                longs.remove(it)
            }
            return true
        }
    }
}
