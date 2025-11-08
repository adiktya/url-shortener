package com.urlshortener.project.model

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern

data class UrlRequest(
    @field:NotBlank(message = "URL cannot be blank")
    @field:Pattern(
        regexp = "^(https?://)(www\\.)?[a-zA-Z0-9\\-._~:/?#\\[\\]@!$&'()*+,;=]+$",
        message = "Invalid URL format"
    )
    val url: String,

    val expiryHours: Long? = null  // Optional: URL expires after specified hours
)

