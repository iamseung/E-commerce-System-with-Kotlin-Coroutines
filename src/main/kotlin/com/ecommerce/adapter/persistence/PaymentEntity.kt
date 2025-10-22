package com.ecommerce.adapter.persistence

import com.ecommerce.domain.model.Payment
import com.ecommerce.domain.model.PaymentMethod
import com.ecommerce.domain.model.PaymentStatus
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "payments")
class PaymentEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val orderId: Long,

    @Column(nullable = false)
    val userId: Long,

    @Column(nullable = false)
    val amount: BigDecimal,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val paymentMethod: PaymentMethod,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: PaymentStatus = PaymentStatus.PENDING,

    @Column
    val transactionId: String? = null,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    fun toDomain(): Payment = Payment(
        id = id,
        orderId = orderId,
        userId = userId,
        amount = amount,
        paymentMethod = paymentMethod,
        status = status,
        transactionId = transactionId,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(payment: Payment): PaymentEntity = PaymentEntity(
            id = payment.id,
            orderId = payment.orderId,
            userId = payment.userId,
            amount = payment.amount,
            paymentMethod = payment.paymentMethod,
            status = payment.status,
            transactionId = payment.transactionId,
            createdAt = payment.createdAt,
            updatedAt = payment.updatedAt
        )
    }
}
