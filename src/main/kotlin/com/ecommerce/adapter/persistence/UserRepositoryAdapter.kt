package com.ecommerce.adapter.persistence

import com.ecommerce.domain.model.User
import com.ecommerce.domain.port.output.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Component

@Component
class UserRepositoryAdapter(
    private val jpaRepository: UserJpaRepository
) : UserRepository {

    override suspend fun save(user: User): User = withContext(Dispatchers.IO) {
        jpaRepository.save(UserEntity.fromDomain(user)).toDomain()
    }

    override suspend fun findById(id: Long): User? = withContext(Dispatchers.IO) {
        jpaRepository.findById(id).orElse(null)?.toDomain()
    }

    override suspend fun findByEmail(email: String): User? = withContext(Dispatchers.IO) {
        jpaRepository.findByEmail(email)?.toDomain()
    }

    override suspend fun findAll(): List<User> = withContext(Dispatchers.IO) {
        jpaRepository.findAll().map { it.toDomain() }
    }

    override suspend fun delete(id: Long) = withContext(Dispatchers.IO) {
        jpaRepository.deleteById(id)
    }
}
