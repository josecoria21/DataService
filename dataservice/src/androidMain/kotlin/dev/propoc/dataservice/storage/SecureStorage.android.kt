package dev.propoc.dataservice.storage

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import dev.propoc.dataservice.database.AndroidContext
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Android implementation of SecureStorage using Android Keystore
 */
class AndroidSecureStorage(
    private val context: Context = AndroidContext.get()
) : SecureStorage {

    private val keyStore: KeyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply {
        load(null)
    }

    private val preferences: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    override suspend fun saveString(key: String, value: String) {
        val encryptedValue = encrypt(value)
        preferences.edit()
            .putString(key, encryptedValue)
            .apply()
    }

    override suspend fun getString(key: String): String? {
        val encryptedValue = preferences.getString(key, null) ?: return null
        return try {
            decrypt(encryptedValue)
        } catch (e: Exception) {
            // If decryption fails, return null
            null
        }
    }

    override suspend fun delete(key: String) {
        preferences.edit()
            .remove(key)
            .apply()
    }

    override suspend fun clear() {
        preferences.edit()
            .clear()
            .apply()
    }

    override suspend fun contains(key: String): Boolean {
        return preferences.contains(key)
    }

    /**
     * Encrypt a string using Android Keystore
     */
    private fun encrypt(plaintext: String): String {
        val cipher = getCipher()
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())

        val iv = cipher.iv
        val encrypted = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))

        // Combine IV and encrypted data
        val combined = iv + encrypted

        return Base64.getEncoder().encodeToString(combined)
    }

    /**
     * Decrypt a string using Android Keystore
     */
    private fun decrypt(encrypted: String): String {
        val combined = Base64.getDecoder().decode(encrypted)

        // Extract IV and encrypted data
        val iv = combined.copyOfRange(0, IV_SIZE)
        val encryptedData = combined.copyOfRange(IV_SIZE, combined.size)

        val cipher = getCipher()
        val spec = GCMParameterSpec(TAG_SIZE, iv)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), spec)

        val decrypted = cipher.doFinal(encryptedData)
        return String(decrypted, Charsets.UTF_8)
    }

    /**
     * Get or create a secret key in the Android Keystore
     */
    private fun getOrCreateSecretKey(): SecretKey {
        if (keyStore.containsAlias(KEY_ALIAS)) {
            val entry = keyStore.getEntry(KEY_ALIAS, null)
            return (entry as KeyStore.SecretKeyEntry).secretKey
        }

        // Create a new key
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            KEYSTORE_PROVIDER
        )

        val keyGenParameterSpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()

        keyGenerator.init(keyGenParameterSpec)
        return keyGenerator.generateKey()
    }

    /**
     * Get a cipher instance
     */
    private fun getCipher(): Cipher {
        return Cipher.getInstance(TRANSFORMATION)
    }

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "dataservice_secure_storage_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val PREFS_NAME = "dataservice_secure_storage"
        private const val IV_SIZE = 12
        private const val TAG_SIZE = 128
    }
}

actual object SecureStorageFactory {
    actual fun create(): SecureStorage {
        return AndroidSecureStorage()
    }
}
