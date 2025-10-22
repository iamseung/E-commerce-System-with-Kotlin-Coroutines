package com.ecommerce.application.usecase

import com.ecommerce.domain.model.OrderStatus
import com.ecommerce.domain.model.Payment
import com.ecommerce.domain.model.PaymentStatus
import com.ecommerce.domain.port.input.PaymentResponse
import com.ecommerce.domain.port.input.PaymentUseCase
import com.ecommerce.domain.port.input.ProcessPaymentCommand
import com.ecommerce.domain.port.output.InventoryRepository
import com.ecommerce.domain.port.output.OrderRepository
import com.ecommerce.domain.port.output.PaymentRepository
import kotlinx.coroutines.delay
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional
class PaymentService(
    private val paymentRepository: PaymentRepository,
    private val orderRepository: OrderRepository,
    private val inventoryRepository: InventoryRepository
) : PaymentUseCase {

    override suspend fun processPayment(command: ProcessPaymentCommand): PaymentResponse {
        // 주문 확인
        val order = orderRepository.findById(command.orderId)
            ?: throw IllegalArgumentException("Order not found: ${command.orderId}")

        if (order.status != OrderStatus.PENDING) {
            throw IllegalStateException("Order is not in pending status")
        }

        // 결제 생성
        val payment = Payment(
            orderId = command.orderId,
            userId = command.userId,
            amount = command.amount,
            paymentMethod = command.paymentMethod,
            status = PaymentStatus.PENDING
        )

        val savedPayment = paymentRepository.save(payment)

        // 외부 결제 게이트웨이 호출 시뮬레이션 (비동기)
        val transactionId = processExternalPayment(command)

        // 결제 완료 처리
        val completedPayment = savedPayment.complete(transactionId)
        val finalPayment = paymentRepository.save(completedPayment)

        // 주문 상태 업데이트
        val updatedOrder = order.copy(status = OrderStatus.PAYMENT_COMPLETED)
        orderRepository.save(updatedOrder)

        // 재고 확정 (예약에서 실제 차감)
        order.orderItems.forEach { item ->
            val inventory = inventoryRepository.findByProductId(item.productId)
                ?: throw IllegalStateException("Inventory not found for product: ${item.productId}")

            val deductedInventory = inventory.deduct(item.quantity)
            inventoryRepository.save(deductedInventory)
        }

        return finalPayment.toResponse()
    }

    override suspend fun getPayment(paymentId: Long): PaymentResponse? {
        return paymentRepository.findById(paymentId)?.toResponse()
    }

    override suspend fun refundPayment(paymentId: Long): PaymentResponse {
        val payment = paymentRepository.findById(paymentId)
            ?: throw IllegalArgumentException("Payment not found: $paymentId")

        val refundedPayment = payment.refund()
        val savedPayment = paymentRepository.save(refundedPayment)

        // 주문 취소
        val order = orderRepository.findById(payment.orderId)
            ?: throw IllegalStateException("Order not found: ${payment.orderId}")

        val cancelledOrder = order.cancel()
        orderRepository.save(cancelledOrder)

        // 재고 복원
        order.orderItems.forEach { item ->
            val inventory = inventoryRepository.findByProductId(item.productId)
                ?: throw IllegalStateException("Inventory not found for product: ${item.productId}")

            val restoredInventory = inventory.copy(
                quantity = inventory.quantity + item.quantity
            )
            inventoryRepository.save(restoredInventory)
        }

        return savedPayment.toResponse()
    }

    // 외부 결제 게이트웨이 호출 시뮬레이션 (코루틴 사용)
    private suspend fun processExternalPayment(command: ProcessPaymentCommand): String {
        // 외부 API 호출 시뮬레이션 - 논블로킹 대기
        delay(1000)
        return "TXN-${UUID.randomUUID()}"
    }

    private fun Payment.toResponse() = PaymentResponse(
        paymentId = id!!,
        orderId = orderId,
        amount = amount,
        status = status.name,
        transactionId = transactionId
    )
}
