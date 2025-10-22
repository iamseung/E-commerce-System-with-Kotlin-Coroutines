package com.ecommerce.adapter.persistence

import com.ecommerce.domain.model.Inventory
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "inventory")
class InventoryEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, unique = true)
    val productId: Long,

    @Column(nullable = false)
    val quantity: Int,

    @Column(nullable = false)
    val reservedQuantity: Int = 0,

    @Column(nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    fun toDomain(): Inventory = Inventory(
        id = id,
        productId = productId,
        quantity = quantity,
        reservedQuantity = reservedQuantity,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(inventory: Inventory): InventoryEntity = InventoryEntity(
            id = inventory.id,
            productId = inventory.productId,
            quantity = inventory.quantity,
            reservedQuantity = inventory.reservedQuantity,
            updatedAt = inventory.updatedAt
        )
    }
}
