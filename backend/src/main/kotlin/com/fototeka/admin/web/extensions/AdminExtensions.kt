package com.fototeka.admin.web.extensions

import com.fototeka.admin.web.request.PublishDeviceRequest
import com.fototeka.admin.web.response.RecommendationRuleResponse
import com.fototeka.catalog.core.dto.NewDeviceDto
import com.fototeka.recommendation.core.domain.Recommendation

fun PublishDeviceRequest.toDto() = NewDeviceDto(
    categorySlug = categorySlug,
    brand = brand.trim(),
    model = model.trim(),
    description = description.trim(),
    conditionGrade = conditionGrade,
    damageNotes = damageNotes?.trim()?.ifEmpty { null },
    price = price,
    salePrice = salePrice,
    receivedAt = receivedAt,
    imageUrls = imageUrls.map { it.trim() }.filter { it.isNotEmpty() },
)

fun Recommendation.toRuleResponse() = RecommendationRuleResponse(
    id = recId,
    sourceModel = sourceModel,
    accessory = accessory.title,
    type = recType,
    score = score,
    discountPct = discountPct,
    displayCount = displayCount,
    addCount = addCount,
    active = active,
)
