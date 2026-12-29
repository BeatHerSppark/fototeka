package com.fototeka.recommendation.core.dto

import com.fototeka.recommendation.core.domain.Recommendation

data class RecommendedAccessory(val recommendation: Recommendation, val discountPct: Int)
