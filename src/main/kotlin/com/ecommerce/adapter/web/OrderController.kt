package com.ecommerce.adapter.web

import com.ecommerce.domain.port.input.CreateOrderCommand
import com.ecommerce.domain.port.input.OrderItemRequest
import com.ecommerce.domain.port.input.OrderResponse
import com.ecommerce.domain.port.input.OrderUseCase
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

data class CreateOrderRequest(
    val userId: Long,
    val items: List<OrderItemDto>
)

data class OrderItemDto(
    val productId: Long,
    val quantity: Int
)

@RestController
@RequestMapping("/api/orders")
class OrderController(
    private val orderUseCase: OrderUseCase
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun createOrder(@RequestBody request: CreateOrderRequest): OrderResponse {
        val command = CreateOrderCommand(
            userId = request.userId,
            items = request.items.map { OrderItemRequest(it.productId, it.quantity) }
        )
        return orderUseCase.createOrder(command)
    }

    @GetMapping("/{orderId}")
    suspend fun getOrder(@PathVariable orderId: Long): OrderResponse {
        return orderUseCase.getOrder(orderId)
            ?: throw IllegalArgumentException("Order not found: $orderId")
    }

    @GetMapping("/user/{userId}")
    suspend fun getUserOrders(@PathVariable userId: Long): List<OrderResponse> {
        return orderUseCase.getUserOrders(userId)
    }

    @PostMapping("/{orderId}/cancel")
    suspend fun cancelOrder(@PathVariable orderId: Long): OrderResponse {
        return orderUseCase.cancelOrder(orderId)
    }
}
