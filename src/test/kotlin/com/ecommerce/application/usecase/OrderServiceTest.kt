package com.ecommerce.application.usecase

import com.ecommerce.domain.model.*
import com.ecommerce.domain.port.input.CreateOrderCommand
import com.ecommerce.domain.port.input.OrderItemRequest
import com.ecommerce.domain.port.output.InventoryRepository
import com.ecommerce.domain.port.output.OrderRepository
import com.ecommerce.domain.port.output.ProductRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import java.math.BigDecimal

/**
 * BehaviorSpec 스타일: BDD(Behavior-Driven Development) 스타일
 * Given-When-Then 구조로 테스트를 작성
 */
@OptIn(ExperimentalCoroutinesApi::class)
class OrderServiceTest : BehaviorSpec({

    val orderRepository = mockk<OrderRepository>()
    val productRepository = mockk<ProductRepository>()
    val inventoryRepository = mockk<InventoryRepository>()
    val orderService = OrderService(orderRepository, productRepository, inventoryRepository)

    Given("충분한 재고가 있는 상품") {
        val product = Product(
            id = 1L,
            name = "테스트 상품",
            description = "테스트 설명",
            price = BigDecimal("10000"),
            category = "전자기기"
        )

        val inventory = Inventory(
            id = 1L,
            productId = 1L,
            quantity = 100,
            reservedQuantity = 0
        )

        coEvery { productRepository.findById(1L) } returns product
        coEvery { inventoryRepository.findByProductId(1L) } returns inventory

        When("주문을 생성하면") {
            val orderItems = listOf(OrderItem.create(1L, "테스트 상품", 5, BigDecimal("10000")))
            val order = Order(
                id = 1L,
                userId = 1L,
                orderItems = orderItems,
                totalAmount = BigDecimal("50000"),
                status = OrderStatus.PENDING
            )

            val updatedInventory = inventory.copy(reservedQuantity = 5)
            coEvery { inventoryRepository.save(any()) } returns updatedInventory
            coEvery { orderRepository.save(any()) } returns order

            val command = CreateOrderCommand(
                userId = 1L,
                items = listOf(OrderItemRequest(productId = 1L, quantity = 5))
            )

            Then("주문이 성공적으로 생성되어야 한다") {
                runTest {
                    val result = orderService.createOrder(command)

                    result shouldNotBe null
                    result.items shouldHaveSize 1
                }
            }

            Then("재고가 예약되어야 한다") {
                runTest {
                    orderService.createOrder(command)
                    coVerify { inventoryRepository.save(match { it.reservedQuantity == 5 }) }
                }
            }

            Then("주문이 저장되어야 한다") {
                runTest {
                    orderService.createOrder(command)
                    coVerify { orderRepository.save(any()) }
                }
            }
        }
    }

    Given("재고가 부족한 상품") {
        val product = Product(
            id = 2L,
            name = "재고부족 상품",
            description = "테스트",
            price = BigDecimal("20000"),
            category = "의류"
        )

        val inventory = Inventory(
            id = 2L,
            productId = 2L,
            quantity = 10,
            reservedQuantity = 8
        )

        coEvery { productRepository.findById(2L) } returns product
        coEvery { inventoryRepository.findByProductId(2L) } returns inventory

        When("주문을 생성하려고 하면") {
            val command = CreateOrderCommand(
                userId = 1L,
                items = listOf(OrderItemRequest(productId = 2L, quantity = 5))
            )

            Then("예외가 발생해야 한다") {
                shouldThrow<IllegalStateException> {
                    runTest {
                        orderService.createOrder(command)
                    }
                }
            }
        }
    }

    Given("존재하는 주문") {
        val orderItems = listOf(OrderItem.create(1L, "테스트 상품", 3, BigDecimal("10000")))
        val order = Order(
            id = 100L,
            userId = 1L,
            orderItems = orderItems,
            totalAmount = BigDecimal("30000"),
            status = OrderStatus.PENDING
        )

        coEvery { orderRepository.findById(100L) } returns order

        When("주문을 조회하면") {
            Then("주문 정보가 반환되어야 한다") {
                runTest {
                    val result = orderService.getOrder(100L)
                    result shouldNotBe null
                }
            }
        }

        When("주문을 취소하면") {
            val inventory = Inventory(
                id = 1L,
                productId = 1L,
                quantity = 100,
                reservedQuantity = 3
            )

            coEvery { inventoryRepository.findByProductId(1L) } returns inventory
            coEvery { inventoryRepository.save(any()) } returns inventory.copy(reservedQuantity = 0)
            coEvery { orderRepository.save(any()) } returns order.copy(status = OrderStatus.CANCELLED)

            Then("주문이 취소되고 재고 예약이 해제되어야 한다") {
                runTest {
                    val result = orderService.cancelOrder(100L)
                    result shouldNotBe null
                    coVerify { inventoryRepository.save(match { it.reservedQuantity == 0 }) }
                }
            }
        }
    }

    Given("존재하지 않는 주문 ID") {
        coEvery { orderRepository.findById(999L) } returns null

        When("주문을 취소하려고 하면") {
            Then("예외가 발생해야 한다") {
                shouldThrow<IllegalArgumentException> {
                    runTest {
                        orderService.cancelOrder(999L)
                    }
                }
            }
        }
    }
})
