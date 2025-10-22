package com.ecommerce.domain.port.output

import com.ecommerce.domain.model.Product

interface ProductRepository {
    suspend fun save(product: Product): Product
    suspend fun findById(id: Long): Product?
    suspend fun findAll(): List<Product>
    suspend fun findByCategory(category: String): List<Product>
    suspend fun delete(id: Long)
}
