package com.fototeka.cart.core.service

import com.fototeka.cart.core.domain.Cart
import com.fototeka.cart.core.dto.PricedCart
import com.fototeka.cart.core.dto.PricedCartItem
import com.fototeka.catalog.core.domain.ArticleType
import com.fototeka.common.core.config.FototekaProperties
import com.fototeka.recommendation.core.service.RecommendationEngine
import com.fototeka.recommendation.core.service.discounted
import org.springframework.stereotype.Component
import java.math.BigDecimal

/**
 * Prices are always worked out here from the current catalog. A recommendation discount holds only while a camera
 * it belongs to is in the same cart.
 */
@Component
class CartPricing(
    private val recommendationEngine: RecommendationEngine,
    private val properties: FototekaProperties,
) {
    fun price(cart: Cart?): PricedCart {
        val items = cart?.items.orEmpty()
        val discounts = recommendationEngine.findDiscounts(cart.deviceModels())
        val priced = items.sortedBy { it.article.type }.map { item ->
            val discount = if (item.isUpsell) discounts[item.article.articleId] ?: 0 else 0
            PricedCartItem(item, discount, item.article.currentPrice.discounted(discount))
        }
        return PricedCart(priced, if (priced.isEmpty()) BigDecimal.ZERO else properties.shop.shippingCost)
    }
}

fun Cart?.deviceModels(): Set<String> =
    this?.items.orEmpty().map { it.article }.filter { it.type == ArticleType.DEVICE }.map { it.model }.toSet()
