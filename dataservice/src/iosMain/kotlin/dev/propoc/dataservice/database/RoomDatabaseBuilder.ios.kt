package dev.propoc.dataservice.database

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/**
 * iOS implementation of Room database builder
 *
 * Note: iOS uses system-level encryption, so SQLCipher is not needed
 */
actual object RoomDatabaseBuilderConfigurator {
    actual fun <T : RoomDatabase> configure(
        builder: RoomDatabase.Builder<T>,
        config: DatabaseConfig
    ): RoomDatabase.Builder<T> {
        // Set driver
        builder.setDriver(BundledSQLiteDriver())

        // Set query coroutine context
        builder.setQueryCoroutineContext(Dispatchers.IO)

        return builder
    }
}
