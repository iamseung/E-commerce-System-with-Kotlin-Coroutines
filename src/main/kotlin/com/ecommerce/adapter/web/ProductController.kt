package com.ecommerce.adapter.web

import com.ecommerce.domain.model.Product
import com.ecommerce.domain.port.output.ProductRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

data class CreateProductRequest(
    val name: String,
    val description: String,
    val price: BigDecimal,
    val category: String
)

@RestController
@RequestMapping("/api/products")
class ProductController(
    private val productRepository: ProductRepository
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun createProduct(@RequestBody request: CreateProductRequest): Product {
        val product = Product(
            name = request.name,
            description = request.description,
            price = request.price,
            category = request.category
        )
        return productRepository.save(product)
    }

    @GetMapping("/{productId}")
    suspend fun getProduct(@PathVariable productId: Long): Product {
        return productRepository.findById(productId)
            ?: throw IllegalArgumentException("Product not found: $productId")
    }

    @GetMapping
    suspend fun getAllProducts(): List<Product> = coroutineScope {
        async { productRepository.findAll() }.await()
    }

    @GetMapping("/category/{category}")
    suspend fun getProductsByCategory(@PathVariable category: String): List<Product> {
        return productRepository.findByCategory(category)
    }
}
