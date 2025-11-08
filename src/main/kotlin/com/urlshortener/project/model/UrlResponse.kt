package com.urlshortener.project.model

import java.io.Serializable
import java.time.LocalDateTime

data class UrlResponse(
    val shortCode: String,
    val shortUrl: String,
    val originalUrl: String,
    val createdAt: LocalDateTime,
    val expiryDate: LocalDateTime? = null,
    val accessCount: Long = 0
) : Serializable

