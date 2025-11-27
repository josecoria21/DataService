package dev.propoc.dataservice.database

/**
 * Configuration for database initialization
 *
 * @param databaseName Name of the database file
 * @param enableEncryption Whether to enable SQLCipher encryption (Android only, iOS uses system encryption)
 * @param enableWAL Whether to enable Write-Ahead Logging for better concurrency
 * @param inMemory Whether to create an in-memory database (useful for testing)
 */
data class DatabaseConfig(
    val databaseName: String = "app_database.db",
    val enableEncryption: Boolean = true,
    val enableWAL: Boolean = true,
    val inMemory: Boolean = false
)
