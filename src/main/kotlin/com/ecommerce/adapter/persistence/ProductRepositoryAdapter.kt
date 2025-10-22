package com.ecommerce.adapter.persistence

import com.ecommerce.domain.model.Product
import com.ecommerce.domain.port.output.ProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Component

@Component
class ProductRepositoryAdapter(
    private val jpaRepository: ProductJpaRepository
) : ProductRepository {

    override suspend fun save(product: Product): Product = withContext(Dispatchers.IO) {
        jpaRepository.save(ProductEntity.fromDomain(product)).toDomain()
    }

    override suspend fun findById(id: Long): Product? = withContext(Dispatchers.IO) {
        jpaRepository.findById(id).orElse(null)?.toDomain()
    }

    override suspend fun findAll(): List<Product> = withContext(Dispatchers.IO) {
        jpaRepository.findAll().map { it.toDomain() }
    }

    override suspend fun findByCategory(category: String): List<Product> = withContext(Dispatchers.IO) {
        jpaRepository.findByCategory(category).map { it.toDomain() }
    }

    override suspend fun delete(id: Long) = withContext(Dispatchers.IO) {
        jpaRepository.deleteById(id)
    }
}
