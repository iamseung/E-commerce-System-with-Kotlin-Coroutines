package com.ecommerce.adapter.persistence

import com.ecommerce.domain.model.Inventory
import com.ecommerce.domain.port.output.InventoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Component

@Component
class InventoryRepositoryAdapter(
    private val jpaRepository: InventoryJpaRepository
) : InventoryRepository {

    override suspend fun save(inventory: Inventory): Inventory = withContext(Dispatchers.IO) {
        jpaRepository.save(InventoryEntity.fromDomain(inventory)).toDomain()
    }

    override suspend fun findById(id: Long): Inventory? = withContext(Dispatchers.IO) {
        jpaRepository.findById(id).orElse(null)?.toDomain()
    }

    override suspend fun findByProductId(productId: Long): Inventory? = withContext(Dispatchers.IO) {
        jpaRepository.findByProductId(productId)?.toDomain()
    }

    override suspend fun findAll(): List<Inventory> = withContext(Dispatchers.IO) {
        jpaRepository.findAll().map { it.toDomain() }
    }
}
