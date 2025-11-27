package dev.propoc.dataservice.network

import io.ktor.client.request.*
import kotlinx.serialization.json.Json

/**
 * Configuration for HTTP client
 *
 * @param baseUrl Base URL for API requests
 * @param enableLogging Whether to enable request/response logging
 * @param timeoutMillis Request timeout in milliseconds
 * @param json Custom JSON configuration for serialization
 * @param headers Default headers to include in all requests
 */
data class NetworkConfig(
    val baseUrl: String = "",
    val enableLogging: Boolean = true,
    val timeoutMillis: Long = 30_000,
    val json: Json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
        encodeDefaults = true
    },
    val headers: Map<String, String> = emptyMap()
)

/**
 * Interface for configuring request headers
 */
fun interface HeaderProvider {
    suspend fun getHeaders(): Map<String, String>
}

/**
 * Extension function to apply headers to a request
 */
fun HttpRequestBuilder.applyHeaders(headers: Map<String, String>) {
    headers.forEach { (key, value) ->
        header(key, value)
    }
}
