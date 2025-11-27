package dev.propoc.dataservice.repository

import kotlinx.coroutines.flow.Flow

/**
 * Base repository interface providing common data operations
 *
 * @param T The entity type
 * @param ID The ID type (usually String or Long)
 */
interface BaseRepository<T, ID> {
    /**
     * Get all entities as a Flow
     */
    fun getAllFlow(): Flow<List<T>>

    /**
     * Get all entities
     */
    suspend fun getAll(): List<T>

    /**
     * Get entity by ID as a Flow
     */
    fun getByIdFlow(id: ID): Flow<T?>

    /**
     * Get entity by ID
     */
    suspend fun getById(id: ID): T?

    /**
     * Insert a new entity
     * @return The ID of the inserted entity
     */
    suspend fun insert(entity: T): ID

    /**
     * Insert multiple entities
     */
    suspend fun insertAll(entities: List<T>): List<ID>

    /**
     * Update an existing entity
     */
    suspend fun update(entity: T)

    /**
     * Update multiple entities
     */
    suspend fun updateAll(entities: List<T>)

    /**
     * Delete an entity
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
