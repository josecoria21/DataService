package dev.propoc.dataservice.firebase

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.functions.FirebaseFunctions
import dev.gitlive.firebase.functions.HttpsCallableResult
import dev.gitlive.firebase.functions.functions
import dev.propoc.dataservice.util.Result
import dev.propoc.dataservice.util.safeCall
import kotlinx.serialization.DeserializationStrategy

/**
 * Service for calling Firebase Cloud Functions
 */
class FirebaseFunctionsService(
    private val functions: FirebaseFunctions = Firebase.functions
) {
    /**
     * Call a Firebase Cloud Function
     *
     * @param functionName Name of the cloud function
     * @param deserializer Deserializer for the response type
     * @param data Data to pass to the function
     * @return Result containing the function response
     */
    suspend fun <T> callFunction(
        functionName: String,
        deserializer: DeserializationStrategy<T>,
        data: Any? = null
    ): Result<T> = safeCall {
        val callable = functions.httpsCallable(functionName)
        val result: HttpsCallableResult = if (data != null) {
            callable.invoke(data)
        } else {
            callable.invoke()
        }
        result.data(deserializer)
    }

    /**
     * Call a Firebase Cloud Function that doesn't return data
     *
     * @param functionName Name of the cloud function
     * @param data Data to pass to the function
     * @return Result indicating success or failure
     */
    suspend fun callFunctionWithoutResponse(
        functionName: String,
        data: Any? = null
    ): Result<Unit> = safeCall {
        val callable = functions.httpsCallable(functionName)
        if (data != null) {
            callable.invoke(data)
        } else {
            callable.invoke()
        }
        Unit
    }
}
