package com.urlshortener.project.controller

import org.springframework.cache.CacheManager
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/cache")
class CacheController(
    private val cacheManager: CacheManager
) {

    /**
     * Get cache statistics
     * GET /api/cache/stats
     */
    @GetMapping("/stats")
    fun getCacheStats(): ResponseEntity<Map<String, Any>> {
        val caches = cacheManager.cacheNames
        val cacheInfo = mutableMapOf<String, Any>()

        caches.forEach { cacheName ->
            val cache = cacheManager.getCache(cacheName)
            if (cache != null) {
                cacheInfo[cacheName] = mapOf(
                    "name" to cacheName,
                    "nativeCache" to cache.nativeCache.javaClass.simpleName
                )
            }
        }

        return ResponseEntity.ok(
            mapOf(
                "caches" to cacheInfo,
                "totalCaches" to caches.size,
                "cacheNames" to caches
            )
        )
    }

    /**
     * Clear specific cache
     * DELETE /api/cache/{cacheName}
     */
    @DeleteMapping("/{cacheName}")
    fun clearCache(@PathVariable cacheName: String): ResponseEntity<Map<String, String>> {
        val cache = cacheManager.getCache(cacheName)
        return if (cache != null) {
            cache.clear()
            ResponseEntity.ok(mapOf("message" to "Cache '$cacheName' cleared successfully"))
        } else {
            ResponseEntity.notFound().build()
        }
    }

    /**
     * Clear all caches
     * DELETE /api/cache
     */
    @DeleteMapping
    fun clearAllCaches(): ResponseEntity<Map<String, Any>> {
        val cacheNames = cacheManager.cacheNames
        cacheNames.forEach { cacheName ->
            cacheManager.getCache(cacheName)?.clear()
        }
        return ResponseEntity.ok(
            mapOf(
                "message" to "All caches cleared successfully",
                "clearedCaches" to cacheNames
            )
        )
    }

    /**
     * Evict specific key from cache
     * DELETE /api/cache/{cacheName}/key/{key}
     */
    @DeleteMapping("/{cacheName}/key/{key}")
    fun evictCacheKey(
        @PathVariable cacheName: String,
        @PathVariable key: String
    ): ResponseEntity<Map<String, String>> {
        val cache = cacheManager.getCache(cacheName)
        return if (cache != null) {
            cache.evict(key)
            ResponseEntity.ok(
                mapOf("message" to "Key '$key' evicted from cache '$cacheName'")
            )
        } else {
            ResponseEntity.notFound().build()
        }
    }
}

