package com.ecommerce.domain.port.output

import com.ecommerce.domain.model.User

interface UserRepository {
    suspend fun save(user: User): User
    suspend fun findById(id: Long): User?
    suspend fun findByEmail(email: String): User?
    suspend fun findAll(): List<User>
    suspend fun delete(id: Long)
}
