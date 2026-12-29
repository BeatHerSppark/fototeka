package com.fototeka.admin.core.dto

import java.math.BigDecimal

data class MonthlySales(
    val month: String,
    val orders: Int,
    val revenue: BigDecimal,
    val averageOrderValue: BigDecimal,
    val ordersWithRecommendation: Int,
    val recommendationRevenue: BigDecimal,
)

/** How many out of all met the target. */
data class Punctuality(val onTime: Int, val total: Int)

data class RecommendationPerformance(
    val sourceModel: String,
    val accessory: String,
    val displayCount: Int,
    val addCount: Int,
)

data class AccessoryStock(val title: String, val quantity: Int, val soldLast30Days: Int)
