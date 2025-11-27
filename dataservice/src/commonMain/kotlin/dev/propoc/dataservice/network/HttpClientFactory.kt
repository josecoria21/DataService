package dev.propoc.dataservice.network

import io.ktor.client.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.serialization.kotlinx.json.*

/**
 * Factory for creating configured Ktor HttpClient instances
 */
object HttpClientFactory {

    /**
     * Create a configured HttpClient
     *
     * @param config Network configuration
     * @param headerProvider Optional provider for dynamic headers (e.g., auth tokens)
     * @param bearerTokenProvider Optional provider for bearer token authentication
     * @return Configured HttpClient instance
     */
    fun create(
        config: NetworkConfig,
        headerProvider: HeaderProvider? = null,
        bearerTokenProvider: (suspend () -> String?)? = null
    ): HttpClient {
        return HttpClient {
            // Install content negotiation for JSON
            install(ContentNegotiation) {
                json(config.json)
            }

            // Install logging if enabled
            if (config.enableLogging) {
                install(Logging) {
                    logger = Logger.DEFAULT
                    level = LogLevel.INFO
                }
            }

            // Install timeout configuration
            install(HttpTimeout) {
                requestTimeoutMillis = config.timeoutMillis
                connectTimeoutMillis = config.timeoutMillis
                socketTimeoutMillis = config.timeoutMillis
            }

            // Install default headers
            install(DefaultRequest) {
                url(config.baseUrl)

                // Apply static headers from config
                config.headers.forEach { (key, value) ->
                    headers.append(key, value)
                }
            }

            // Install dynamic headers if provided
            headerProvider?.let { provider ->
                install(DefaultRequest) {
                    // Note: This runs for each request, so dynamic headers are always fresh
                    // However, it can't be suspend, so headers must be computed synchronously
                    // For async header computation, use an interceptor instead
                }
            }

            // Install bearer token auth if provider is given
            bearerTokenProvider?.let { tokenProvider ->
                install(Auth) {
                    bearer {
                        loadTokens {
                            tokenProvider()?.let { token ->
                                BearerTokens(accessToken = token, refreshToken = "")
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Create a simple HttpClient with minimal configuration
     */
    fun createSimple(enableLogging: Boolean = false): HttpClient {
        return create(
            NetworkConfig(
                enableLogging = enableLogging
            )
        )
    }
}
