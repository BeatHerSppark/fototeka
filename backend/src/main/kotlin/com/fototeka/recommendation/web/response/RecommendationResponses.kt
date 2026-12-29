package com.fototeka.recommendation.web.response

import com.fototeka.catalog.web.response.ArticleSummaryResponse
import com.fototeka.recommendation.core.domain.RecommendationType
import java.math.BigDecimal

data class RecommendationResponse(
    val id: Long,
    val sourceModel: String,
    val type: RecommendationType,
    val accessory: ArticleSummaryResponse,
    val discountPct: Int,
    val discountedPrice: BigDecimal,
)
