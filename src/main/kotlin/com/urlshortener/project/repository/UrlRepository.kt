package com.urlshortener.project.repository

import com.urlshortener.project.model.UrlMapping
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface UrlRepository : JpaRepository<UrlMapping, Long> {
    
    /**
     * Find a URL mapping by its short code
     */
    fun findByShortCode(shortCode: String): Optional<UrlMapping>

    /**
     * Check if a short code already exists
     */
    fun existsByShortCode(shortCode: String): Boolean

    /**
     * Find a URL mapping by original URL
     */
    fun findByOriginalUrl(originalUrl: String): Optional<UrlMapping>
}

