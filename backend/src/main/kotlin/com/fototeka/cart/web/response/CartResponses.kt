package com.fototeka.cart.web.response

import com.fototeka.catalog.web.response.ArticleSummaryResponse
import java.math.BigDecimal
import java.time.Instant

data class CartResponse(
    val items: List<CartItemResponse>,
    val itemsTotal: BigDecimal,
    val shippingCost: BigDecimal,
    val total: BigDecimal,
)

data class CartItemResponse(
    val article: ArticleSummaryResponse,
    val quantity: Int,
    val availableQuantity: Int,
    val isUpsell: Boolean,
    val discountPct: Int,
    val unitPrice: BigDecimal,
    val lineTotal: BigDecimal,
    val reservedUntil: Instant?,
)
