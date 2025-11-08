package com.urlshortener.project.util

import java.security.SecureRandom

object CodeGenerator {
    private const val CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
    private const val SHORT_CODE_LENGTH = 6
    private val random = SecureRandom()

    /**
     * Generates a random short code of specified length
     * @param length The length of the short code (default: 6)
     * @return A random alphanumeric string
     */
    fun generateShortCode(length: Int = SHORT_CODE_LENGTH): String {
        return (1..length)
            .map { CHARACTERS[random.nextInt(CHARACTERS.length)] }
            .joinToString("")
    }

    /**
     * Generates a short code based on a hash of the URL
     * This provides consistent codes for the same URL
     * @param url The original URL
     * @return A short code based on URL hash
     */
    fun generateHashBasedCode(url: String): String {
        val hash = url.hashCode().toLong() and 0xFFFFFFFFL
        return hash.toString(36).take(SHORT_CODE_LENGTH).padEnd(SHORT_CODE_LENGTH, '0')
    }
}

