package com.ecommerce.domain.port.output

import com.ecommerce.domain.model.Inventory

interface InventoryRepository {
    suspend fun save(inventory: Inventory): Inventory
    suspend fun findById(id: Long): Inventory?
    suspend fun findByProductId(productId: Long): Inventory?
    suspend fun findAll(): List<Inventory>
}
