package com.urlshortener.project

import com.urlshortener.project.model.UrlRequest
import com.urlshortener.project.repository.UrlRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UrlShortenerIntegrationTests {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var urlRepository: UrlRepository

    private val baseUrl: String
        get() = "http://localhost:$port"

    @BeforeEach
    fun setUp() {
        // Clean database before each test
        urlRepository.deleteAll()
    }

    @Test
    fun `should create short URL successfully`() {
        // Given
        val urlRequest = UrlRequest(url = "https://www.example.com/long/url")

        // When
        val response: ResponseEntity<Map<*, *>> = restTemplate.postForEntity(
            "$baseUrl/api/shorten",
            urlRequest,
            Map::class.java
        )

        // Then
        assertEquals(HttpStatus.CREATED, response.statusCode)
        assertNotNull(response.body)
        assertTrue(response.body!!.containsKey("shortCode"))
        assertTrue(response.body!!.containsKey("shortUrl"))
        assertEquals("https://www.example.com/long/url", response.body!!["originalUrl"])
    }

    @Test
    fun `should create short URL with expiry`() {
        // Given
        val urlRequest = UrlRequest(url = "https://www.example.com/expiring", expiryHours = 24)

        // When
        val response: ResponseEntity<Map<*, *>> = restTemplate.postForEntity(
            "$baseUrl/api/shorten",
            urlRequest,
            Map::class.java
        )

        // Then
        assertEquals(HttpStatus.CREATED, response.statusCode)
        assertNotNull(response.body)
        assertNotNull(response.body!!["expiryDate"])
    }

    @Test
    fun `should redirect to original URL`() {
        // Given - Create a short URL first
        val urlRequest = UrlRequest(url = "https://www.example.com/redirect-test")
        val createResponse: ResponseEntity<Map<*, *>> = restTemplate.postForEntity(
            "$baseUrl/api/shorten",
            urlRequest,
            Map::class.java
        )
        val shortCode = createResponse.body!!["shortCode"] as String

        // When - Access the short URL
        // We can't actually test the full redirect to external URL in integration test
        // Instead, verify that accessing the URL increments the access count
        try {
            restTemplate.getForEntity("$baseUrl/$shortCode", String::class.java)
        } catch (e: Exception) {
            // External URL may not be accessible, that's ok
        }

        // Then - Verify access count was incremented (which means redirect was attempted)
        val statsResponse: ResponseEntity<Map<*, *>> = restTemplate.getForEntity(
            "$baseUrl/api/stats/$shortCode",
            Map::class.java
        )
        assertEquals(HttpStatus.OK, statsResponse.statusCode)
        assertTrue((statsResponse.body!!["accessCount"] as Int) >= 1)
    }

    @Test
    fun `should get URL statistics`() {
        // Given - Create a short URL first
        val urlRequest = UrlRequest(url = "https://www.example.com/stats-test")
        val createResponse: ResponseEntity<Map<*, *>> = restTemplate.postForEntity(
            "$baseUrl/api/shorten",
            urlRequest,
            Map::class.java
        )
        val shortCode = createResponse.body!!["shortCode"] as String

        // When
        val statsResponse: ResponseEntity<Map<*, *>> = restTemplate.getForEntity(
            "$baseUrl/api/stats/$shortCode",
            Map::class.java
        )

        // Then
        assertEquals(HttpStatus.OK, statsResponse.statusCode)
        assertNotNull(statsResponse.body)
        assertEquals(shortCode, statsResponse.body!!["shortCode"])
        assertEquals("https://www.example.com/stats-test", statsResponse.body!!["originalUrl"])
    }

    @Test
    fun `should delete short URL`() {
        // Given - Create a short URL first
        val urlRequest = UrlRequest(url = "https://www.example.com/delete-test")
        val createResponse: ResponseEntity<Map<*, *>> = restTemplate.postForEntity(
            "$baseUrl/api/shorten",
            urlRequest,
            Map::class.java
        )
        val shortCode = createResponse.body!!["shortCode"] as String

        // When
        restTemplate.delete("$baseUrl/api/shorten/$shortCode")

        // Then - Try to get stats for deleted URL
        val statsResponse: ResponseEntity<Map<*, *>> = restTemplate.getForEntity(
            "$baseUrl/api/stats/$shortCode",
            Map::class.java
        )
        assertEquals(HttpStatus.NOT_FOUND, statsResponse.statusCode)
    }

    @Test
    fun `should reject invalid URL`() {
        // Given
        val urlRequest = UrlRequest(url = "not-a-valid-url")

        // When
        val response: ResponseEntity<Map<*, *>> = restTemplate.postForEntity(
            "$baseUrl/api/shorten",
            urlRequest,
            Map::class.java
        )

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
    }

    @Test
    fun `should return 404 for non-existent short code`() {
        // When
        val response: ResponseEntity<Map<*, *>> = restTemplate.getForEntity(
            "$baseUrl/api/stats/nonexistent",
            Map::class.java
        )

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }

    @Test
    fun `should increment access count on redirect`() {
        // Given - Create a short URL
        val urlRequest = UrlRequest(url = "https://www.example.com/access-count-test")
        val createResponse: ResponseEntity<Map<*, *>> = restTemplate.postForEntity(
            "$baseUrl/api/shorten",
            urlRequest,
            Map::class.java
        )
        val shortCode = createResponse.body!!["shortCode"] as String

        // Initial access count should be 0
        val initialStats: ResponseEntity<Map<*, *>> = restTemplate.getForEntity(
            "$baseUrl/api/stats/$shortCode",
            Map::class.java
        )
        assertEquals(0, initialStats.body!!["accessCount"])

        // When - Access the short URL
        restTemplate.getForEntity("$baseUrl/$shortCode", String::class.java)

        // Then - Access count should be incremented
        val updatedStats: ResponseEntity<Map<*, *>> = restTemplate.getForEntity(
            "$baseUrl/api/stats/$shortCode",
            Map::class.java
        )
        assertEquals(1, updatedStats.body!!["accessCount"])
    }

    @Test
    fun `health check should return UP`() {
        // When
        val response: ResponseEntity<Map<*, *>> = restTemplate.getForEntity(
            "$baseUrl/api/health",
            Map::class.java
        )

        // Then
        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals("UP", response.body!!["status"])
        assertEquals("URL Shortener", response.body!!["service"])
    }
}

