package dev.propoc.dataservice.firebase

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.*
import dev.propoc.dataservice.util.Result
import dev.propoc.dataservice.util.safeCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy

/**
 * Base repository for Firestore operations
 *
 * Provides common CRUD operations for Firestore collections
 *
 * @param T The data model type (must be serializable)
 */
abstract class FirestoreRepository<T : Any>(
    private val firestore: FirebaseFirestore = Firebase.firestore,
    private val deserializer: DeserializationStrategy<T>,
    private val serializer: SerializationStrategy<T>
) {
    /**
     * Get the collection reference
     * Override this to specify the collection path
     */
    abstract fun getCollectionPath(): String

    /**
     * Get collection reference
     */
    protected fun getCollection(): CollectionReference {
        return firestore.collection(getCollectionPath())
    }

    /**
     * Get a document by ID as Flow
     *
     * @param documentId Document ID
     * @return Flow of Result containing the document data
     */
    fun getDocumentFlow(documentId: String): Flow<Result<T>> {
        return getCollection()
            .document(documentId)
            .snapshots
            .map { snapshot ->
                if (snapshot.exists) {
                    Result.success(snapshot.data(deserializer))
                } else {
                    Result.error(Exception("Document not found"))
                }
            }
            .catch { e ->
                emit(Result.error(e as Exception))
            }
    }

    /**
     * Get a document by ID
     *
     * @param documentId Document ID
     * @return Result containing the document data
     */
    suspend fun getDocument(documentId: String): Result<T> = safeCall {
        val snapshot = getCollection().document(documentId).get()
        if (snapshot.exists) {
            snapshot.data(deserializer)
        } else {
            throw Exception("Document not found")
        }
    }

    /**
     * Get all documents in the collection as Flow
     *
     * @return Flow of Result containing list of documents
     */
    fun getAllDocumentsFlow(): Flow<Result<List<T>>> {
        return getCollection()
            .snapshots
            .map { querySnapshot ->
                Result.success(querySnapshot.documents.map { it.data(deserializer) })
            }
            .catch { e ->
                emit(Result.error(e as Exception))
            }
    }

    /**
     * Get all documents in the collection
     *
     * @return Result containing list of documents
     */
    suspend fun getAllDocuments(): Result<List<T>> = safeCall {
        getCollection().get().documents.map { it.data(deserializer) }
    }

    /**
     * Query documents with a where clause as Flow
     *
     * @param field Field name to query
     * @param value Value to match
     * @return Flow of Result containing list of matching documents
     */
    fun queryDocumentsFlow(field: String, value: Any): Flow<Result<List<T>>> {
        return getCollection()
            .where(field, equalTo = value)
            .snapshots
            .map { querySnapshot ->
                Result.success(querySnapshot.documents.map { it.data(deserializer) })
            }
            .catch { e ->
                emit(Result.error(e as Exception))
            }
    }

    /**
     * Add a new document
     *
     * @param data Document data
     * @return Result containing the document ID
     */
    suspend fun addDocument(data: T): Result<String> = safeCall {
        getCollection().add(serializer, data).id
    }

    /**
     * Set a document (create or replace)
     *
     * @param documentId Document ID
     * @param data Document data
     * @param merge Whether to merge with existing data
     * @return Result indicating success or failure
     */
    suspend fun setDocument(
        documentId: String,
        data: T,
        merge: Boolean = false
    ): Result<Unit> = safeCall {
        if (merge) {
            getCollection().document(documentId).set(serializer, data, encodeDefaults = true)
        } else {
            getCollection().document(documentId).set(serializer, data, encodeDefaults = true)
        }
    }

    /**
     * Update specific fields in a document
     *
     * @param documentId Document ID
     * @param updates Map of field names to values
     * @return Result indicating success or failure
     */
    suspend fun updateDocument(
        documentId: String,
        updates: Map<String, Any>
    ): Result<Unit> = safeCall {
        getCollection().document(documentId).update(updates)
    }

    /**
     * Delete a document
     *
     * @param documentId Document ID
     * @return Result indicating success or failure
     */
    suspend fun deleteDocument(documentId: String): Result<Unit> = safeCall {
        getCollection().document(documentId).delete()
    }

    /**
     * Delete all documents in a collection (use with caution!)
     *
     * @return Result indicating success or failure
     */
    suspend fun deleteAllDocuments(): Result<Unit> = safeCall {
        val documents = getCollection().get().documents
        documents.forEach { it.reference.delete() }
    }
}
