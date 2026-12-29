package com.fototeka.cart.web.extensions

import com.fototeka.cart.core.dto.PricedCart
import com.fototeka.cart.core.dto.PricedCartItem
import com.fototeka.cart.web.response.CartItemResponse
import com.fototeka.cart.web.response.CartResponse
import com.fototeka.catalog.web.extensions.toSummaryResponse

fun PricedCart.toResponse() = CartResponse(
    items = items.map { it.toResponse() },
    itemsTotal = itemsTotal,
    shippingCost = shippingCost,
    total = total,
)

fun PricedCartItem.toResponse() = CartItemResponse(
    article = item.article.toSummaryResponse(),
    quantity = item.quantity,
    availableQuantity = item.article.quantity,
    isUpsell = item.isUpsell,
    discountPct = discountPct,
    unitPrice = unitPrice,
    lineTotal = lineTotal,
    reservedUntil = item.reservedUntil,
)
