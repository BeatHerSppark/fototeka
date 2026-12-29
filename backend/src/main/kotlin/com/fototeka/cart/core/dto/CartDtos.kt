package com.fototeka.cart.core.dto

import com.fototeka.cart.core.domain.CartItem
import java.math.BigDecimal
import java.util.UUID

/** Whose cart a request works with: the signed-in customer's, or the browser session's. */
data class CartOwner(val sessionToken: UUID, val userId: Long?)

data class PricedCartItem(val item: CartItem, val discountPct: Int, val unitPrice: BigDecimal) {
    val lineTotal: BigDecimal get() = unitPrice * item.quantity.toBigDecimal()
}

data class PricedCart(val items: List<PricedCartItem>, val shippingCost: BigDecimal) {
    val itemsTotal: BigDecimal get() = items.sumOf { it.lineTotal }
    val total: BigDecimal get() = itemsTotal + shippingCost
}
