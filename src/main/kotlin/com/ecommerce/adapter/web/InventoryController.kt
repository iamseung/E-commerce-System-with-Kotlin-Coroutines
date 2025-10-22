package com.ecommerce.adapter.web

import com.ecommerce.domain.model.Inventory
import com.ecommerce.domain.port.output.InventoryRepository
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

data class CreateInventoryRequest(
    val productId: Long,
    val quantity: Int
)

data class UpdateInventoryRequest(
    val quantity: Int
)

@RestController
@RequestMapping("/api/inventory")
class InventoryController(
    private val inventoryRepository: InventoryRepository
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun createInventory(@RequestBody request: CreateInventoryRequest): Inventory {
        val inventory = Inventory(
            productId = request.productId,
            quantity = request.quantity
        )
        return inventoryRepository.save(inventory)
    }

    @GetMapping("/{inventoryId}")
    suspend fun getInventory(@PathVariable inventoryId: Long): Inventory {
        return inventoryRepository.findById(inventoryId)
            ?: throw IllegalArgumentException("Inventory not found: $inventoryId")
    }

    @GetMapping("/product/{productId}")
    suspend fun getInventoryByProduct(@PathVariable productId: Long): Inventory {
        return inventoryRepository.findByProductId(productId)
            ?: throw IllegalArgumentException("Inventory not found for product: $productId")
    }

    @PutMapping("/{inventoryId}")
    suspend fun updateInventory(
        @PathVariable inventoryId: Long,
        @RequestBody request: UpdateInventoryRequest
    ): Inventory {
        val inventory = inventoryRepository.findById(inventoryId)
            ?: throw IllegalArgumentException("Inventory not found: $inventoryId")

        val updatedInventory = inventory.copy(quantity = request.quantity)
        return inventoryRepository.save(updatedInventory)
    }

    @GetMapping
    suspend fun getAllInventory(): List<Inventory> {
        return inventoryRepository.findAll()
    }
}
