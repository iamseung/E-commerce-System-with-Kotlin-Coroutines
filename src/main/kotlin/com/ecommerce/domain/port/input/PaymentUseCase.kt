package com.ecommerce.domain.port.input

import com.ecommerce.domain.model.PaymentMethod
import java.math.BigDecimal

data class ProcessPaymentCommand(
    val orderId: Long,
    val userId: Long,
    val amount: BigDecimal,
    val paymentMethod: PaymentMethod
)

data class PaymentResponse(
    val paymentId: Long,
    val orderId: Long,
    val amount: BigDecimal,
    val status: String,
    val transactionId: String?
)

interface PaymentUseCase {
    suspend fun processPayment(command: ProcessPaymentCommand): PaymentResponse
    suspend fun getPayment(paymentId: Long): PaymentResponse?
    suspend fun refundPayment(paymentId: Long): PaymentResponse
}
