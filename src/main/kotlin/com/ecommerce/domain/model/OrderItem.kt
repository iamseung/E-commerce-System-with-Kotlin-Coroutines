package com.ecommerce.domain.model

import java.math.BigDecimal

data class OrderItem(
    val id: Long? = null,
    val orderId: Long? = null,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val unitPrice: BigDecimal,
    val totalPrice: BigDecimal
) {
    companion object {
        fun create(productId: Long, productName: String, quantity: Int, unitPrice: BigDecimal): OrderItem {
            return OrderItem(
                productId = productId,
                productName = productName,
                quantity = quantity,
                unitPrice = unitPrice,
                totalPrice = unitPrice.multiply(BigDecimal(quantity))
            )
        }
    }
}
