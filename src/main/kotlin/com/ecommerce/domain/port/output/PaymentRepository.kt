package com.ecommerce.domain.port.output

import com.ecommerce.domain.model.Payment

interface PaymentRepository {
    suspend fun save(payment: Payment): Payment
    suspend fun findById(id: Long): Payment?
    suspend fun findByOrderId(orderId: Long): Payment?
    suspend fun findByUserId(userId: Long): List<Payment>
    suspend fun findAll(): List<Payment>
}
