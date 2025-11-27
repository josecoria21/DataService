package dev.propoc.dataservice.storage

import platform.Foundation.NSUserDefaults

/**
 * iOS implementation of SecureStorage using NSUserDefaults
 *
 * NOTE: This is a simplified implementation using NSUserDefaults.
 * For production use, consider implementing proper Keychain storage.
 * NSUserDefaults data is encrypted at rest on iOS devices, but Keychain
 * provides additional security features.
 */
class IOSSecureStorage : SecureStorage {
    private val userDefaults = NSUserDefaults.standardUserDefaults

    override suspend fun saveString(key: String, value: String) {
        userDefaults.setObject(value, forKey = key)
        userDefaults.synchronize()
    }

    override suspend fun getString(key: String): String? {
        return userDefaults.stringForKey(key)
    }

    override suspend fun delete(key: String) {
        userDefaults.removeObjectForKey(key)
        userDefaults.synchronize()
    }

    override suspend fun clear() {
        // Remove all keys associated with this service
        // Note: This removes ALL user defaults - in production, you'd want to
        // track which keys belong to SecureStorage
        val domain = userDefaults.dictionaryRepresentation().keys
        domain.forEach { key ->
            if (key is String && key.startsWith(PREFIX)) {
                userDefaults.removeObjectForKey(key)
            }
        }
        userDefaults.synchronize()
    }

    override suspend fun contains(key: String): Boolean {
        return userDefaults.stringForKey(key) != null
    }

    companion object {
        private const val PREFIX = "dev.propoc.dataservice.SecureStorage_"
    }
}

actual object SecureStorageFactory {
    actual fun create(): SecureStorage {
        return IOSSecureStorage()
    }
}
