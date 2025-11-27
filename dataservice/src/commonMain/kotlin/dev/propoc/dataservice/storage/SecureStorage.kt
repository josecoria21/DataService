package dev.propoc.dataservice.storage

/**
 * Platform-agnostic secure storage interface for sensitive data
 *
 * On Android: Uses Android Keystore
 * On iOS: Uses iOS Keychain
 */
interface SecureStorage {
    /**
     * Store a value securely
     *
     * @param key The key to store the value under
     * @param value The value to store
     */
    suspend fun saveString(key: String, value: String)

    /**
     * Retrieve a value securely
     *
     * @param key The key to retrieve the value for
     * @return The stored value, or null if not found
     */
    suspend fun getString(key: String): String?

    /**
     * Delete a value
     *
     * @param key The key to delete
     */
    suspend fun delete(key: String)

    /**
     * Clear all stored values
     */
    suspend fun clear()

    /**
     * Check if a key exists
     *
     * @param key The key to check
     * @return true if the key exists, false otherwise
     */
    suspend fun contains(key: String): Boolean
}

/**
 * Factory for creating platform-specific SecureStorage implementations
 */
expect object SecureStorageFactory {
    fun create(): SecureStorage
}
