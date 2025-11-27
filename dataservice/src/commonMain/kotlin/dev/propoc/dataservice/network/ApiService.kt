package dev.propoc.dataservice.network

import dev.propoc.dataservice.util.Result
import dev.propoc.dataservice.util.safeCall
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

/**
 * Base class for API services using Ktor
 *
 * Provides common HTTP methods with automatic error handling
 */
abstract class ApiService(
    protected val httpClient: HttpClient
) {
    /**
     * Perform a GET request
     */
    protected suspend inline fun <reified T> get(
        path: String,
        crossinline block: HttpRequestBuilder.() -> Unit = {}
    ): Result<T> = safeCall {
        httpClient.get(path) {
            block()
        }.body()
    }

    /**
     * Perform a POST request
     */
    protected suspend inline fun <reified T> post(
        path: String,
        body: Any? = null,
        crossinline block: HttpRequestBuilder.() -> Unit = {}
    ): Result<T> = safeCall {
        httpClient.post(path) {
            contentType(ContentType.Application.Json)
            body?.let { setBody(it) }
            block()
        }.body()
    }

    /**
     * Perform a PUT request
     */
    protected suspend inline fun <reified T> put(
        path: String,
        body: Any? = null,
        crossinline block: HttpRequestBuilder.() -> Unit = {}
    ): Result<T> = safeCall {
        httpClient.put(path) {
            contentType(ContentType.Application.Json)
            body?.let { setBody(it) }
            block()
        }.body()
    }

    /**
     * Perform a DELETE request
     */
    protected suspend inline fun <reified T> delete(
        path: String,
        crossinline block: HttpRequestBuilder.() -> Unit = {}
    ): Result<T> = safeCall {
        httpClient.delete(path) {
            block()
        }.body()
    }

    /**
     * Perform a PATCH request
     */
    protected suspend inline fun <reified T> patch(
        path: String,
        body: Any? = null,
        crossinline block: HttpRequestBuilder.() -> Unit = {}
    ): Result<T> = safeCall {
        httpClient.patch(path) {
            contentType(ContentType.Application.Json)
            body?.let { setBody(it) }
            block()
        }.body()
    }
}
