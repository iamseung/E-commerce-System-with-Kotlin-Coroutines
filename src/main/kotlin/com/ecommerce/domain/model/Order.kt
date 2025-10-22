package com.ecommerce.domain.model

import java.math.BigDecimal
import java.time.LocalDateTime

enum class OrderStatus {
    PENDING,
    PAYMENT_COMPLETED,
    CONFIRMED,
    SHIPPED,
    DELIVERED,
    CANCELLED
}

data class Order(
    val id: Long? = null,
    val userId: Long,
    val orderItems: List<OrderItem> = emptyList(),
    val totalAmount: BigDecimal,
    val status: OrderStatus = OrderStatus.PENDING,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    fun cancel(): Order {
        require(status == OrderStatus.PENDING) { "Can only cancel pending orders" }
        return copy(status = OrderStatus.CANCELLED, updatedAt = LocalDateTime.now())
    }

    fun confirm(): Order {
        require(status == OrderStatus.PAYMENT_COMPLETED) { "Can only confirm orders with completed payment" }
        return copy(status = OrderStatus.CONFIRMED, updatedAt = LocalDateTime.now())
    }

    fun ship(): Order {
        require(status == OrderStatus.CONFIRMED) { "Can only ship confirmed orders" }
        return copy(status = OrderStatus.SHIPPED, updatedAt = LocalDateTime.now())
    }

    fun deliver(): Order {
        require(status == OrderStatus.SHIPPED) { "Can only deliver shipped orders" }
        return copy(status = OrderStatus.DELIVERED, updatedAt = LocalDateTime.now())
    }
}
