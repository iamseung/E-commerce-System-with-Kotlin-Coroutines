package com.ecommerce.domain.port.input

import com.ecommerce.domain.model.Order
import com.ecommerce.domain.model.OrderItem
import java.math.BigDecimal

data class CreateOrderCommand(
    val userId: Long,
    val items: List<OrderItemRequest>
)

data class OrderItemRequest(
    val productId: Long,
    val quantity: Int
)

data class OrderResponse(
    val orderId: Long,
    val userId: Long,
    val totalAmount: BigDecimal,
    val status: String,
    val items: List<OrderItem>
)

interface OrderUseCase {
    suspend fun createOrder(command: CreateOrderCommand): OrderResponse
    suspend fun getOrder(orderId: Long): OrderResponse?
    suspend fun getUserOrders(userId: Long): List<OrderResponse>
    suspend fun cancelOrder(orderId: Long): OrderResponse
}
