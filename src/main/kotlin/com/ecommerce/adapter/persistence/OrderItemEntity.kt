package com.ecommerce.adapter.persistence

import com.ecommerce.domain.model.OrderItem
import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "order_items")
class OrderItemEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    val order: OrderEntity,

    @Column(nullable = false)
    val productId: Long,

    @Column(nullable = false)
    val productName: String,

    @Column(nullable = false)
    val quantity: Int,

    @Column(nullable = false)
    val unitPrice: BigDecimal,

    @Column(nullable = false)
    val totalPrice: BigDecimal
) {
    fun toDomain(): OrderItem = OrderItem(
        id = id,
        orderId = order.id,
        productId = productId,
        productName = productName,
        quantity = quantity,
        unitPrice = unitPrice,
        totalPrice = totalPrice
    )

    companion object {
        fun fromDomain(orderItem: OrderItem, orderEntity: OrderEntity): OrderItemEntity = OrderItemEntity(
            id = orderItem.id,
            order = orderEntity,
            productId = orderItem.productId,
            productName = orderItem.productName,
            quantity = orderItem.quantity,
            unitPrice = orderItem.unitPrice,
            totalPrice = orderItem.totalPrice
        )
    }
}
