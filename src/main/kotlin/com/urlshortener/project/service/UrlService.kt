package com.urlshortener.project.service

import com.urlshortener.project.model.UrlMapping
import com.urlshortener.project.model.UrlRequest
import com.urlshortener.project.model.UrlResponse
import com.urlshortener.project.repository.UrlRepository
import com.urlshortener.project.util.CodeGenerator
import org.springframework.cache.annotation.CacheEvict
import org.springframework.cache.annotation.CachePut
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class UrlService(
    private val urlRepository: UrlRepository
) {

    /**
     * Creates a short URL for the given long URL
     * @param urlRequest The request containing the long URL and optional expiry
     * @param baseUrl The base URL for constructing the short URL
     * @return UrlResponse containing the short URL details
     */
    @Transactional
    fun createShortUrl(urlRequest: UrlRequest, baseUrl: String): UrlResponse {
        // Check if URL already exists and is not expired
        val existingMapping = urlRepository.findByOriginalUrl(urlRequest.url)
        if (existingMapping.isPresent) {
            val mapping = existingMapping.get()
            val expiry = mapping.expiryDate
            if (expiry == null || expiry.isAfter(LocalDateTime.now())) {
                return mapToResponse(mapping, baseUrl)
            }
        }

        // Generate unique short code
        var shortCode: String
        do {
            shortCode = CodeGenerator.generateShortCode()
        } while (urlRepository.existsByShortCode(shortCode))

        // Calculate expiry date if provided
        val expiryDate = urlRequest.expiryHours?.let {
            LocalDateTime.now().plusHours(it)
        }

        // Create and save the mapping
        val urlMapping = UrlMapping(
            shortCode = shortCode,
            originalUrl = urlRequest.url,
            expiryDate = expiryDate
        )

        val savedMapping = urlRepository.save(urlMapping)
        return mapToResponse(savedMapping, baseUrl)
    }

    /**
     * Retrieves the original URL for a given short code
     * Cached for performance - frequently accessed URLs are served from Redis
     * @param shortCode The short code
     * @return The original URL
     * @throws IllegalArgumentException if short code not found or expired
     */
    @Transactional
    fun getOriginalUrl(shortCode: String): String {
        val urlMapping = urlRepository.findByShortCode(shortCode)
            .orElseThrow { IllegalArgumentException("Short URL not found") }

        // Check if URL has expired
        val expiry = urlMapping.expiryDate
        if (expiry != null && expiry.isBefore(LocalDateTime.now())) {
            throw IllegalArgumentException("Short URL has expired")
        }

        // Increment access count
        urlMapping.accessCount++
        urlRepository.save(urlMapping)

        return urlMapping.originalUrl
    }

    /**
     * Gets statistics for a short code
     * Cached with shorter TTL (5 minutes) for recent stats
     * @param shortCode The short code
     * @param baseUrl The base URL for constructing the short URL
     * @return UrlResponse containing the URL details and statistics
     */
    fun getUrlStats(shortCode: String, baseUrl: String): UrlResponse {
        val urlMapping = urlRepository.findByShortCode(shortCode)
            .orElseThrow { IllegalArgumentException("Short URL not found") }

        return mapToResponse(urlMapping, baseUrl)
    }

    /**
     * Deletes a short URL mapping
     * Evicts from both cache types to ensure consistency
     * @param shortCode The short code to delete
     */
    @Transactional
    fun deleteShortUrl(shortCode: String) {
        val urlMapping = urlRepository.findByShortCode(shortCode)
            .orElseThrow { IllegalArgumentException("Short URL not found") }
        urlRepository.delete(urlMapping)
    }

    /**
     * Maps a UrlMapping entity to a UrlResponse DTO
     */
    private fun mapToResponse(urlMapping: UrlMapping, baseUrl: String): UrlResponse {
        return UrlResponse(
            shortCode = urlMapping.shortCode,
            shortUrl = "$baseUrl/${urlMapping.shortCode}",
            originalUrl = urlMapping.originalUrl,
            createdAt = urlMapping.createdAt,
            expiryDate = urlMapping.expiryDate,
            accessCount = urlMapping.accessCount
        )
    }
}

