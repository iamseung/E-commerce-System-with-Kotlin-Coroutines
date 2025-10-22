package com.ecommerce.domain.model

import java.math.BigDecimal
import java.time.LocalDateTime

enum class PaymentStatus {
    PENDING,
    COMPLETED,
    FAILED,
    REFUNDED
}

enum class PaymentMethod {
    CREDIT_CARD,
    DEBIT_CARD,
    BANK_TRANSFER,
    MOBILE_PAYMENT
}

data class Payment(
    val id: Long? = null,
    val orderId: Long,
    val userId: Long,
    val amount: BigDecimal,
    val paymentMethod: PaymentMethod,
    val status: PaymentStatus = PaymentStatus.PENDING,
    val transactionId: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    fun complete(transactionId: String): Payment {
        require(status == PaymentStatus.PENDING) { "Can only complete pending payments" }
        return copy(
            status = PaymentStatus.COMPLETED,
            transactionId = transactionId,
            updatedAt = LocalDateTime.now()
        )
    }

    fun fail(): Payment {
        require(status == PaymentStatus.PENDING) { "Can only fail pending payments" }
        return copy(status = PaymentStatus.FAILED, updatedAt = LocalDateTime.now())
    }

    fun refund(): Payment {
        require(status == PaymentStatus.COMPLETED) { "Can only refund completed payments" }
        return copy(status = PaymentStatus.REFUNDED, updatedAt = LocalDateTime.now())
    }
}
