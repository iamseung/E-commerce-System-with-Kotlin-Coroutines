package com.ecommerce.adapter.persistence

import com.ecommerce.domain.model.Payment
import com.ecommerce.domain.port.output.PaymentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Component

@Component
class PaymentRepositoryAdapter(
    private val jpaRepository: PaymentJpaRepository
) : PaymentRepository {

    override suspend fun save(payment: Payment): Payment = withContext(Dispatchers.IO) {
        jpaRepository.save(PaymentEntity.fromDomain(payment)).toDomain()
    }

    override suspend fun findById(id: Long): Payment? = withContext(Dispatchers.IO) {
        jpaRepository.findById(id).orElse(null)?.toDomain()
    }

    override suspend fun findByOrderId(orderId: Long): Payment? = withContext(Dispatchers.IO) {
        jpaRepository.findByOrderId(orderId)?.toDomain()
    }

    override suspend fun findByUserId(userId: Long): List<Payment> = withContext(Dispatchers.IO) {
        jpaRepository.findByUserId(userId).map { it.toDomain() }
    }

    override suspend fun findAll(): List<Payment> = withContext(Dispatchers.IO) {
        jpaRepository.findAll().map { it.toDomain() }
    }
}
