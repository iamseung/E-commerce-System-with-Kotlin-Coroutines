package com.ecommerce.adapter.web

import com.ecommerce.domain.model.PaymentMethod
import com.ecommerce.domain.port.input.PaymentResponse
import com.ecommerce.domain.port.input.PaymentUseCase
import com.ecommerce.domain.port.input.ProcessPaymentCommand
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

data class ProcessPaymentRequest(
    val orderId: Long,
    val userId: Long,
    val amount: BigDecimal,
    val paymentMethod: PaymentMethod
)

@RestController
@RequestMapping("/api/payments")
class PaymentController(
    private val paymentUseCase: PaymentUseCase
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun processPayment(@RequestBody request: ProcessPaymentRequest): PaymentResponse {
        val command = ProcessPaymentCommand(
            orderId = request.orderId,
            userId = request.userId,
            amount = request.amount,
            paymentMethod = request.paymentMethod
        )
        return paymentUseCase.processPayment(command)
    }

    @GetMapping("/{paymentId}")
    suspend fun getPayment(@PathVariable paymentId: Long): PaymentResponse {
        return paymentUseCase.getPayment(paymentId)
            ?: throw IllegalArgumentException("Payment not found: $paymentId")
    }

    @PostMapping("/{paymentId}/refund")
    suspend fun refundPayment(@PathVariable paymentId: Long): PaymentResponse {
        return paymentUseCase.refundPayment(paymentId)
    }
}
