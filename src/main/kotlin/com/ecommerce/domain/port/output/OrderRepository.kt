package com.ecommerce.domain.port.output

import com.ecommerce.domain.model.Order

interface OrderRepository {
    suspend fun save(order: Order): Order
    suspend fun findById(id: Long): Order?
    suspend fun findByUserId(userId: Long): List<Order>
    suspend fun findAll(): List<Order>
    suspend fun delete(id: Long)
}
