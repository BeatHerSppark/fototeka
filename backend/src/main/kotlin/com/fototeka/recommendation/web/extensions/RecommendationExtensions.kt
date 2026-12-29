package com.fototeka.recommendation.web.extensions

import com.fototeka.catalog.web.extensions.toSummaryResponse
import com.fototeka.recommendation.core.dto.RecommendedAccessory
import com.fototeka.recommendation.core.service.discounted
import com.fototeka.recommendation.web.response.RecommendationResponse

fun RecommendedAccessory.toResponse() = RecommendationResponse(
    id = recommendation.recId,
    sourceModel = recommendation.sourceModel,
    type = recommendation.recType,
    accessory = recommendation.accessory.toSummaryResponse(),
    discountPct = discountPct,
    discountedPrice = recommendation.accessory.currentPrice.discounted(discountPct),
)
