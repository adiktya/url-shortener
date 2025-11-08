package com.urlshortener.project.controller

import com.urlshortener.project.model.UrlRequest
import com.urlshortener.project.model.UrlResponse
import com.urlshortener.project.service.UrlService
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.view.RedirectView

@RestController
class UrlController(
    private val urlService: UrlService
) {

    /**
     * Creates a short URL
     * POST /api/shorten
     */
    @PostMapping("/api/shorten")
    fun shortenUrl(
        @Valid @RequestBody urlRequest: UrlRequest,
        request: HttpServletRequest
    ): ResponseEntity<UrlResponse> {
        val baseUrl = getBaseUrl(request)
        val response = urlService.createShortUrl(urlRequest, baseUrl)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    /**
     * Redirects to the original URL
     * GET /s/{shortCode} or GET /{shortCode} (if not static resource)
     */
    @GetMapping("/{shortCode:[a-zA-Z0-9]{6}}")
    fun redirectToOriginalUrl(@PathVariable shortCode: String): RedirectView {
        val originalUrl = urlService.getOriginalUrl(shortCode)
        val redirectView = RedirectView(originalUrl)
        redirectView.setStatusCode(org.springframework.http.HttpStatus.FOUND) // 302 redirect
        return redirectView
    }

    /**
     * Gets statistics for a short URL
     * GET /api/stats/{shortCode}
     */
    @GetMapping("/api/stats/{shortCode}")
    fun getUrlStats(
        @PathVariable shortCode: String,
        request: HttpServletRequest
    ): ResponseEntity<UrlResponse> {
        val baseUrl = getBaseUrl(request)
        val response = urlService.getUrlStats(shortCode, baseUrl)
        return ResponseEntity.ok(response)
    }

    /**
     * Deletes a short URL
     * DELETE /api/shorten/{shortCode}
     */
    @DeleteMapping("/api/shorten/{shortCode}")
    fun deleteShortUrl(@PathVariable shortCode: String): ResponseEntity<Map<String, String>> {
        urlService.deleteShortUrl(shortCode)
        return ResponseEntity.ok(mapOf("message" to "Short URL deleted successfully"))
    }

    /**
     * Health check endpoint
     * GET /api/health
     */
    @GetMapping("/api/health")
    fun healthCheck(): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(mapOf(
            "status" to "UP",
            "service" to "URL Shortener"
        ))
    }

    /**
     * Exception handler for illegal arguments
     */
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(e: IllegalArgumentException): ResponseEntity<Map<String, String>> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            mapOf("error" to (e.message ?: "Invalid request"))
        )
    }

    /**
     * Constructs the base URL from the HTTP request
     */
    private fun getBaseUrl(request: HttpServletRequest): String {
        return "${request.scheme}://${request.serverName}:${request.serverPort}${request.contextPath}"
    }
}

