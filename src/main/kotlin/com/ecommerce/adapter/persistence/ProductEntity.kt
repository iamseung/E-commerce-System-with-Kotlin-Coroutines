package com.ecommerce.adapter.persistence

import com.ecommerce.domain.model.Product
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "products")
class ProductEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val name: String,

    @Column(nullable = false, length = 1000)
    val description: String,

    @Column(nullable = false)
    val price: BigDecimal,

    @Column(nullable = false)
    val category: String,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    fun toDomain(): Product = Product(
        id = id,
        name = name,
        description = description,
        price = price,
        category = category,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(product: Product): ProductEntity = ProductEntity(
            id = product.id,
            name = product.name,
            description = product.description,
            price = product.price,
            category = product.category,
            createdAt = product.createdAt,
            updatedAt = product.updatedAt
        )
    }
}
