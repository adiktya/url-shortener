package com.urlshortener.project.model

import jakarta.persistence.*
import java.io.Serializable
import java.time.LocalDateTime

@Entity
@Table(name = "url_mappings")
data class UrlMapping(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, unique = true)
    val shortCode: String,

    @Column(nullable = false, length = 2048)
    val originalUrl: String,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column
    val expiryDate: LocalDateTime? = null,

    @Column(nullable = false)
    var accessCount: Long = 0
) : Serializable

