package dev.propoc.dataservice

/**
 * Platform information interface
 */
interface Platform {
    val name: String
    val version: String
}

/**
 * Get the current platform
 */
expect fun getPlatform(): Platform