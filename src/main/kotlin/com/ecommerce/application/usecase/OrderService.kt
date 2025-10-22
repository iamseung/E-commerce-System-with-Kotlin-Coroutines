package com.ecommerce.application.usecase

import com.ecommerce.domain.model.Order
import com.ecommerce.domain.model.OrderItem
import com.ecommerce.domain.model.OrderStatus
import com.ecommerce.domain.port.input.*
import com.ecommerce.domain.port.output.InventoryRepository
import com.ecommerce.domain.port.output.OrderRepository
import com.ecommerce.domain.port.output.ProductRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
@Transactional
class OrderService(
    private val orderRepository: OrderRepository,
    private val productRepository: ProductRepository,
    private val inventoryRepository: InventoryRepository
) : OrderUseCase {

    override suspend fun createOrder(command: CreateOrderCommand): OrderResponse = coroutineScope {
        // 병렬로 상품 정보와 재고 정보를 가져옴
        val productDetailsJobs = command.items.map { item ->
            async {
                val product = productRepository.findById(item.productId)
                    ?: throw IllegalArgumentException("Product not found: ${item.productId}")
                val inventory = inventoryRepository.findByProductId(item.productId)
                    ?: throw IllegalArgumentException("Inventory not found for product: ${item.productId}")

                Triple(product, inventory, item.quantity)
            }
        }

        val productDetails = productDetailsJobs.map { it.await() }

        // 재고 확인 및 예약
        productDetails.forEach { (product, inventory, quantity) ->
            if (!inventory.canReserve(quantity)) {
                throw IllegalStateException("Insufficient inventory for product: ${product.name}")
            }
            val updatedInventory = inventory.reserve(quantity)
            inventoryRepository.save(updatedInventory)
        }

        // 주문 아이템 생성
        val orderItems = productDetails.map { (product, _, quantity) ->
            OrderItem.create(
                productId = product.id!!,
                productName = product.name,
                quantity = quantity,
                unitPrice = product.price
            )
        }

        // 총액 계산
        val totalAmount = orderItems.sumOf { it.totalPrice }

        // 주문 생성 및 저장
        val order = Order(
            userId = command.userId,
            orderItems = orderItems,
            totalAmount = totalAmount,
            status = OrderStatus.PENDING
        )

        val savedOrder = orderRepository.save(order)
        savedOrder.toResponse()
    }

    override suspend fun getOrder(orderId: Long): OrderResponse? {
        return orderRepository.findById(orderId)?.toResponse()
    }

    override suspend fun getUserOrders(userId: Long): List<OrderResponse> = coroutineScope {
        val orders = orderRepository.findByUserId(userId)
        orders.map { async { it.toResponse() } }.map { it.await() }
    }

    override suspend fun cancelOrder(orderId: Long): OrderResponse {
        val order = orderRepository.findById(orderId)
            ?: throw IllegalArgumentException("Order not found: $orderId")

        val cancelledOrder = order.cancel()

        // 재고 예약 해제
        cancelledOrder.orderItems.forEach { item ->
            val inventory = inventoryRepository.findByProductId(item.productId)
                ?: throw IllegalStateException("Inventory not found for product: ${item.productId}")

            val releasedInventory = inventory.release(item.quantity)
            inventoryRepository.save(releasedInventory)
        }

        val savedOrder = orderRepository.save(cancelledOrder)
        return savedOrder.toResponse()
    }

    private fun Order.toResponse() = OrderResponse(
        orderId = id!!,
        userId = userId,
        totalAmount = totalAmount,
        status = status.name,
        items = orderItems
    )
}
