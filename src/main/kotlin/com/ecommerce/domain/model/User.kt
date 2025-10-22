package com.ecommerce.domain.model

import java.time.LocalDateTime

data class User(
    val id: Long? = null,
    val email: String,
    val name: String,
    val phoneNumber: String,
    val address: String,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
