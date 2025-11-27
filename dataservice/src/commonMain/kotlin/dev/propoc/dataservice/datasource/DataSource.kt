package dev.propoc.dataservice.datasource

import kotlinx.coroutines.flow.Flow

/**
 * Generic data source interface
 *
 * Abstracts the underlying data storage mechanism (Room, Firestore, etc.)
 *
 * @param T The entity type
 * @param ID The ID type
 */
interface DataSource<T, ID> {
    /**
     * Get all entities as Flow
     */
    fun getAllFlow(): Flow<List<T>>

    /**
     * Get all entities
     */
    suspend fun getAll(): List<T>

    /**
     * Get entity by ID as Flow
     */
    fun getByIdFlow(id: ID): Flow<T?>

    /**
     * Get entity by ID
     */
    suspend fun getById(id: ID): T?

    /**
     * Insert entity
     */
    suspend fun insert(entity: T): ID

    /**
     * Insert multiple entities
     */
    suspend fun insertAll(entities: List<T>): List<ID>

    /**
     * Update entity
     */
    suspend fun update(entity: T)

    /**
     * Update multiple entities
     */
    suspend fun updateAll(entities: List<T>)

    /**
     * Delete entity
     */
    suspend fun delete(entity: T)

    /**
     * Delete multiple entities
     */
    suspend fun deleteAll(entities: List<T>)

    /**
     * Delete all entities
     */
    suspend fun clear()
}

/**
 * Data source strategy for selecting backend
 */
enum class DataSourceStrategy {
    /**
     * Use only local database (Room)
     */
    ROOM_ONLY,

    /**
     * Use only cloud database (Firestore)
     */
    FIRESTORE_ONLY,

    /**
     * Use both Room and Firestore with sync
     */
    HYBRID
}
