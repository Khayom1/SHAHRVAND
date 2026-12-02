package tj.shahrvand.app

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal data class AuthTokenSession(
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Long
)

internal interface TokenCipher {
    fun encrypt(value: String, purpose: String): String
    fun decrypt(value: String, purpose: String): String
}

internal interface TokenPreferences {
    fun getString(key: String): String?
    fun getLong(key: String, defaultValue: Long): Long
    fun write(strings: Map<String, String>, longs: Map<String, Long>): Boolean
    fun remove(keys: Set<String>): Boolean
}

internal class SharedPreferencesTokenPreferences(
    private val preferences: SharedPreferences
) : TokenPreferences {
    override fun getString(key: String): String? = preferences.getString(key, null)

    override fun getLong(key: String, defaultValue: Long): Long =
        preferences.getLong(key, defaultValue)

    override fun write(strings: Map<String, String>, longs: Map<String, Long>): Boolean {
        val editor = preferences.edit()
        strings.forEach { (key, value) -> editor.putString(key, value) }
        longs.forEach { (key, value) -> editor.putLong(key, value) }
        return editor.commit()
    }

    override fun remove(keys: Set<String>): Boolean {
        val editor = preferences.edit()
        keys.forEach(editor::remove)
        return editor.commit()
    }
}

/**
 * Versioned AES/GCM envelope. The purpose is authenticated as additional data so an
 * access-token ciphertext cannot be substituted for a refresh-token ciphertext.
 */
internal class AesGcmTokenCipher(
    private val keyProvider: () -> SecretKey,
    private val secureRandom: SecureRandom = SecureRandom()
) : TokenCipher {
    override fun encrypt(value: String, purpose: String): String {
        require(purpose.isNotBlank())
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, keyProvider(), secureRandom)
        cipher.updateAAD(aad(purpose))
        val encrypted = cipher.doFinal(value.toByteArray(StandardCharsets.UTF_8))
        val iv = cipher.iv ?: throw IllegalStateException("AES/GCM did not provide an IV")
        require(iv.size == GCM_IV_BYTES) { "Unexpected AES/GCM IV length" }
        return VERSION + "." + ENCODER.encodeToString(iv) + "." + ENCODER.encodeToString(encrypted)
    }

    override fun decrypt(value: String, purpose: String): String {
        require(purpose.isNotBlank())
        val parts = value.split('.', limit = 3)
        require(parts.size == 3 && parts[0] == VERSION) { "Unsupported encrypted token format" }
        val iv = DECODER.decode(parts[1])
        val encrypted = DECODER.decode(parts[2])
        require(iv.size == GCM_IV_BYTES && encrypted.size >= GCM_TAG_BYTES) {
            "Invalid encrypted token envelope"
        }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, keyProvider(), GCMParameterSpec(GCM_TAG_BITS, iv))
        cipher.updateAAD(aad(purpose))
        return String(cipher.doFinal(encrypted), StandardCharsets.UTF_8)
    }

    private fun aad(purpose: String): ByteArray =
        (VERSION + ":shahrvand-auth:" + purpose).toByteArray(StandardCharsets.UTF_8)

    private companion object {
        const val VERSION = "v1"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_IV_BYTES = 12
        const val GCM_TAG_BITS = 128
        const val GCM_TAG_BYTES = GCM_TAG_BITS / 8
        val ENCODER = Base64.getUrlEncoder().withoutPadding()
        val DECODER = Base64.getUrlDecoder()
    }
}

/** AES key is generated and retained by Android Keystore; it is never written to preferences. */
internal class AndroidKeystoreTokenCipher : TokenCipher {
    private val delegate = AesGcmTokenCipher(::getOrCreateKey)

    override fun encrypt(value: String, purpose: String): String =
        delegate.encrypt(value, purpose)

    override fun decrypt(value: String, purpose: String): String =
        delegate.decrypt(value, purpose)

    private fun getOrCreateKey(): SecretKey = synchronized(KEY_LOCK) {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return@synchronized it }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .setKeySize(256)
                .build()
        )
        generator.generateKey()
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "tj.shahrvand.auth.tokens.v1"
        val KEY_LOCK = Any()
    }
}

/**
 * Stores session credentials encrypted at rest and migrates the legacy plaintext keys
 * only after both encrypted credentials have been durably committed.
 */
internal class AuthTokenStorage private constructor(
    private val securePreferences: TokenPreferences,
    private val legacyPreferences: TokenPreferences,
    private val cipher: TokenCipher
) {
    constructor(context: Context, legacyPreferences: SharedPreferences) : this(
        SharedPreferencesTokenPreferences(
            context.applicationContext.getSharedPreferences(SECURE_PREFS_NAME, Context.MODE_PRIVATE)
        ),
        SharedPreferencesTokenPreferences(legacyPreferences),
        AndroidKeystoreTokenCipher()
    )

    @Synchronized
    fun load(): AuthTokenSession? {
        val encryptedAccess = securePreferences.getString(ACCESS_KEY)
        val encryptedRefresh = securePreferences.getString(REFRESH_KEY)
        if (encryptedAccess != null || encryptedRefresh != null) {
            if (encryptedAccess.isNullOrBlank() || encryptedRefresh.isNullOrBlank()) {
                throw IllegalStateException("Stored authentication session is incomplete")
            }
            val session = AuthTokenSession(
                accessToken = cipher.decrypt(encryptedAccess, ACCESS_PURPOSE),
                refreshToken = cipher.decrypt(encryptedRefresh, REFRESH_PURPOSE),
                expiresAt = securePreferences.getLong(EXPIRES_KEY, 0L)
            )
            removeLegacyTokens()
            return session
        }

        val legacyAccess = legacyPreferences.getString(LEGACY_ACCESS_KEY).orEmpty()
        val legacyRefresh = legacyPreferences.getString(LEGACY_REFRESH_KEY).orEmpty()
        if (legacyAccess.isBlank() && legacyRefresh.isBlank()) return null
        if (legacyAccess.isBlank() || legacyRefresh.isBlank()) {
            throw IllegalStateException("Legacy authentication session is incomplete")
        }

        val legacySession = AuthTokenSession(
            accessToken = legacyAccess,
            refreshToken = legacyRefresh,
            expiresAt = legacyPreferences.getLong(LEGACY_EXPIRES_KEY, 0L)
        )
        save(legacySession)
        return legacySession
    }

    @Synchronized
    fun save(session: AuthTokenSession) {
        require(session.accessToken.isNotBlank() && session.refreshToken.isNotBlank()) {
            "Authentication tokens must not be blank"
        }
        val saved = securePreferences.write(
            strings = mapOf(
                ACCESS_KEY to cipher.encrypt(session.accessToken, ACCESS_PURPOSE),
                REFRESH_KEY to cipher.encrypt(session.refreshToken, REFRESH_PURPOSE)
            ),
            longs = mapOf(EXPIRES_KEY to session.expiresAt)
        )
        check(saved) { "Could not persist encrypted authentication tokens" }
        removeLegacyTokens()
    }

    @Synchronized
    fun clear() {
        val secureCleared = securePreferences.remove(SECURE_KEYS)
        val legacyCleared = legacyPreferences.remove(LEGACY_KEYS)
        check(secureCleared && legacyCleared) { "Could not clear authentication tokens" }
    }

    private fun removeLegacyTokens() {
        check(legacyPreferences.remove(LEGACY_KEYS)) {
            "Could not remove legacy plaintext authentication tokens"
        }
    }

    private companion object {
        const val SECURE_PREFS_NAME = "shahrvand_secure_auth_v1"
        const val ACCESS_KEY = "access_token_encrypted_v1"
        const val REFRESH_KEY = "refresh_token_encrypted_v1"
        const val EXPIRES_KEY = "session_expires_at_v1"
        const val LEGACY_ACCESS_KEY = "access_token"
        const val LEGACY_REFRESH_KEY = "refresh_token"
        const val LEGACY_EXPIRES_KEY = "session_expires_at"
        const val ACCESS_PURPOSE = "access_token"
        const val REFRESH_PURPOSE = "refresh_token"
        val SECURE_KEYS = setOf(ACCESS_KEY, REFRESH_KEY, EXPIRES_KEY)
        val LEGACY_KEYS = setOf(LEGACY_ACCESS_KEY, LEGACY_REFRESH_KEY, LEGACY_EXPIRES_KEY)
    }
}
