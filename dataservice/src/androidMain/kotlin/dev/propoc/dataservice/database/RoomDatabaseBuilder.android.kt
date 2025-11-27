package dev.propoc.dataservice.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.propoc.dataservice.storage.SecureStorageFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

/**
 * Android application context holder
 * Must be initialized before using the database
 */
object AndroidContext {
    private var context: Context? = null

    fun init(appContext: Context) {
        context = appContext.applicationContext
    }

    fun get(): Context {
        return context ?: throw IllegalStateException(
            "AndroidContext not initialized. Call AndroidContext.init(context) in your Application class"
        )
    }
}

actual object RoomDatabaseBuilderConfigurator {
    private const val PASSPHRASE_KEY = "room_database_passphrase"

    actual fun <T : RoomDatabase> configure(
        builder: RoomDatabase.Builder<T>,
        config: DatabaseConfig
    ): RoomDatabase.Builder<T> {
        // Configure SQLCipher encryption if enabled
        if (config.enableEncryption && !config.inMemory) {
            val passphrase = getOrCreateDatabasePassphrase()
            val factory = SupportOpenHelperFactory(passphrase)
            builder.openHelperFactory(factory)
        }

        // Set driver
        builder.setDriver(BundledSQLiteDriver())

        // Set query coroutine context
        builder.setQueryCoroutineContext(Dispatchers.IO)

        return builder
    }

    /**
     * Get or create a secure passphrase for database encryption
     * Stored in Android Keystore via SecureStorage
     */
    private fun getOrCreateDatabasePassphrase(): ByteArray {
        val secureStorage = SecureStorageFactory.create()

        return runBlocking {
            var passphrase = secureStorage.getString(PASSPHRASE_KEY)

            if (passphrase == null) {
                // Generate a new secure passphrase
                passphrase = generateSecurePassphrase()
                secureStorage.saveString(PASSPHRASE_KEY, passphrase)
            }

            passphrase.toByteArray()
        }
    }

    /**
     * Generate a cryptographically secure random passphrase
     */
    private fun generateSecurePassphrase(): String {
        val random = java.security.SecureRandom()
        val bytes = ByteArray(32)
        random.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
