package com.ecommerce.adapter.persistence

import com.ecommerce.domain.model.Order
import com.ecommerce.domain.model.OrderStatus
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "orders")
class OrderEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val userId: Long,

    @OneToMany(mappedBy = "order", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.EAGER)
    val orderItems: MutableList<OrderItemEntity> = mutableListOf(),

    @Column(nullable = false)
    val totalAmount: BigDecimal,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: OrderStatus = OrderStatus.PENDING,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    fun toDomain(): Order = Order(
        id = id,
        userId = userId,
        orderItems = orderItems.map { it.toDomain() },
        totalAmount = totalAmount,
        status = status,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(order: Order): OrderEntity {
            val entity = OrderEntity(
                id = order.id,
                userId = order.userId,
                totalAmount = order.totalAmount,
                status = order.status,
                createdAt = order.createdAt,
                updatedAt = order.updatedAt
            )
            entity.orderItems.addAll(
                order.orderItems.map { OrderItemEntity.fromDomain(it, entity) }
            )
            return entity
        }
    }
}
