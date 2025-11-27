package dev.propoc.dataservice.database

import androidx.room.RoomDatabase
import androidx.room.RoomDatabase.Builder

/**
 * Platform-specific database builder configurator
 *
 * Applies platform-specific configuration to a RoomDatabase.Builder
 */
expect object RoomDatabaseBuilderConfigurator {
    /**
     * Apply platform-specific configuration to a database builder
     *
     * @param builder The RoomDatabase.Builder to configure
     * @param config Database configuration
     * @return The configured builder
     */
    fun <T : RoomDatabase> configure(
        builder: Builder<T>,
        config: DatabaseConfig
    ): Builder<T>
}
