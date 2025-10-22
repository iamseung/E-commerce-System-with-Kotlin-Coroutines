package com.ecommerce.adapter.persistence

import com.ecommerce.domain.model.Order
import com.ecommerce.domain.port.output.OrderRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Component

@Component
class OrderRepositoryAdapter(
    private val jpaRepository: OrderJpaRepository
) : OrderRepository {

    override suspend fun save(order: Order): Order = withContext(Dispatchers.IO) {
        jpaRepository.save(OrderEntity.fromDomain(order)).toDomain()
    }

    override suspend fun findById(id: Long): Order? = withContext(Dispatchers.IO) {
        jpaRepository.findById(id).orElse(null)?.toDomain()
    }

    override suspend fun findByUserId(userId: Long): List<Order> = withContext(Dispatchers.IO) {
        jpaRepository.findByUserId(userId).map { it.toDomain() }
    }

    override suspend fun findAll(): List<Order> = withContext(Dispatchers.IO) {
        jpaRepository.findAll().map { it.toDomain() }
    }

    override suspend fun delete(id: Long) = withContext(Dispatchers.IO) {
        jpaRepository.deleteById(id)
    }
}
