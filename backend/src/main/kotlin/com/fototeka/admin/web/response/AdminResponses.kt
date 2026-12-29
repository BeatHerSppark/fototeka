package com.fototeka.admin.web.response

import com.fototeka.admin.core.dto.AccessoryStock
import com.fototeka.admin.core.dto.MonthlySales
import com.fototeka.admin.core.dto.Punctuality
import com.fototeka.admin.core.dto.RecommendationPerformance
import com.fototeka.recommendation.core.domain.RecommendationType
import java.math.BigDecimal

data class ReportsResponse(
    val monthlySales: List<MonthlySales>,
    val publishedWithin24Hours: Punctuality,
    val sameDayShipping: Punctuality,
    val recommendations: List<RecommendationPerformance>,
    val accessoryStock: List<AccessoryStock>,
)

data class RecommendationRuleResponse(
    val id: Long,
    val sourceModel: String,
    val accessory: String,
    val type: RecommendationType,
    val score: BigDecimal,
    val discountPct: Int,
    val displayCount: Int,
    val addCount: Int,
    val active: Boolean,
)
