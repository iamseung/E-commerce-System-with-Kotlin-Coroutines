package com.ecommerce

import com.ecommerce.domain.model.Inventory
import com.ecommerce.domain.model.Product
import com.ecommerce.domain.model.User
import com.ecommerce.domain.port.output.InventoryRepository
import com.ecommerce.domain.port.output.ProductRepository
import com.ecommerce.domain.port.output.UserRepository
import kotlinx.coroutines.runBlocking
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class DataInitializer(
    private val userRepository: UserRepository,
    private val productRepository: ProductRepository,
    private val inventoryRepository: InventoryRepository
) : ApplicationRunner {

    override fun run(args: ApplicationArguments) = runBlocking {
        // 사용자 초기 데이터
        val user1 = userRepository.save(
            User(
                email = "john@example.com",
                name = "John Doe",
                phoneNumber = "010-1234-5678",
                address = "Seoul, Korea"
            )
        )

        val user2 = userRepository.save(
            User(
                email = "jane@example.com",
                name = "Jane Smith",
                phoneNumber = "010-9876-5432",
                address = "Busan, Korea"
            )
        )

        println("Initialized users: ${user1.name}, ${user2.name}")

        // 상품 초기 데이터
        val product1 = productRepository.save(
            Product(
                name = "Laptop",
                description = "High-performance laptop",
                price = BigDecimal("1500000"),
                category = "Electronics"
            )
        )

        val product2 = productRepository.save(
            Product(
                name = "Wireless Mouse",
                description = "Ergonomic wireless mouse",
                price = BigDecimal("35000"),
                category = "Electronics"
            )
        )

        val product3 = productRepository.save(
            Product(
                name = "Mechanical Keyboard",
                description = "RGB mechanical keyboard",
                price = BigDecimal("120000"),
                category = "Electronics"
            )
        )

        val product4 = productRepository.save(
            Product(
                name = "T-Shirt",
                description = "Cotton t-shirt",
                price = BigDecimal("25000"),
                category = "Clothing"
            )
        )

        val product5 = productRepository.save(
            Product(
                name = "Jeans",
                description = "Denim jeans",
                price = BigDecimal("65000"),
                category = "Clothing"
            )
        )

        println("Initialized ${listOf(product1, product2, product3, product4, product5).size} products")

        // 재고 초기 데이터
        listOf(product1, product2, product3, product4, product5).forEach { product ->
            inventoryRepository.save(
                Inventory(
                    productId = product.id!!,
                    quantity = 100,
                    reservedQuantity = 0
                )
            )
        }

        println("Initialized inventory for all products")
    }
}
