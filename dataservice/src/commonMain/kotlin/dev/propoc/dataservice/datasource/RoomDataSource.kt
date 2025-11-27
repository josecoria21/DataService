package dev.propoc.dataservice.datasource

import dev.propoc.dataservice.database.BaseDao
import kotlinx.coroutines.flow.Flow

/**
 * Base Room data source implementation
 *
 * Wraps a Room DAO to implement the DataSource interface
 *
 * @param T The entity type
 * @param ID The ID type
 */
abstract class RoomDataSource<T : Any, ID>(
    protected val dao: BaseDao<T>
) : DataSource<T, ID> {

    /**
     * Override to provide Flow of all entities from DAO
     */
    abstract override fun getAllFlow(): Flow<List<T>>

    /**
     * Override to provide all entities from DAO
     */
    abstract override suspend fun getAll(): List<T>

    /**
     * Override to provide Flow of entity by ID from DAO
     */
    abstract override fun getByIdFlow(id: ID): Flow<T?>

    /**
     * Override to provide entity by ID from DAO
     */
    abstract override suspend fun getById(id: ID): T?

    override suspend fun insert(entity: T): ID {
        val id = dao.insert(entity)
        @Suppress("UNCHECKED_CAST")
        return id as ID
    }

    override suspend fun insertAll(entities: List<T>): List<ID> {
        val ids = dao.insertAll(entities)
        @Suppress("UNCHECKED_CAST")
        return ids as List<ID>
    }

    override suspend fun update(entity: T) {
        dao.update(entity)
    }

    override suspend fun updateAll(entities: List<T>) {
        dao.updateAll(entities)
    }

    override suspend fun delete(entity: T) {
        dao.delete(entity)
    }

    override suspend fun deleteAll(entities: List<T>) {
        dao.deleteAll(entities)
    }

    /**
     * Override to provide clear implementation
     */
    abstract override suspend fun clear()
}
