package dev.propoc.dataservice.datasource

import dev.propoc.dataservice.firebase.FirestoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Base Firestore data source implementation
 *
 * Wraps a FirestoreRepository to implement the DataSource interface
 *
 * @param T The entity type
 * @param ID The ID type
 */
abstract class FirestoreDataSource<T : Any, ID>(
    protected val repository: FirestoreRepository<T>
) : DataSource<T, ID> {

    /**
     * Override to extract ID from entity
     */
    abstract fun getEntityId(entity: T): ID

    override fun getAllFlow(): Flow<List<T>> {
        return repository.getAllDocumentsFlow().map { result ->
            result.getOrNull() ?: emptyList()
        }
    }

    override suspend fun getAll(): List<T> {
        return repository.getAllDocuments().getOrNull() ?: emptyList()
    }

    override fun getByIdFlow(id: ID): Flow<T?> {
        return repository.getDocumentFlow(id.toString()).map { result ->
            result.getOrNull()
        }
    }

    override suspend fun getById(id: ID): T? {
        return repository.getDocument(id.toString()).getOrNull()
    }

    override suspend fun insert(entity: T): ID {
        val id = getEntityId(entity)
        repository.setDocument(id.toString(), entity)
        return id
    }

    override suspend fun insertAll(entities: List<T>): List<ID> {
        return entities.map { entity ->
            insert(entity)
        }
    }

    override suspend fun update(entity: T) {
        val id = getEntityId(entity)
        repository.setDocument(id.toString(), entity, merge = true)
    }

    override suspend fun updateAll(entities: List<T>) {
        entities.forEach { update(it) }
    }

    override suspend fun delete(entity: T) {
        val id = getEntityId(entity)
        repository.deleteDocument(id.toString())
    }

    override suspend fun deleteAll(entities: List<T>) {
        entities.forEach { delete(it) }
    }

    override suspend fun clear() {
        repository.deleteAllDocuments()
    }
}
