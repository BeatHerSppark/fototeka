package com.fototeka.admin.web.request

import com.fototeka.catalog.core.domain.ConditionGrade
import com.fototeka.shipment.core.domain.ShipmentStatus
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.Instant

data class PublishDeviceRequest(
    @field:NotBlank val categorySlug: String,
    @field:NotBlank @field:Size(max = 40) val brand: String,
    @field:NotBlank @field:Size(max = 100) val model: String,
    @field:NotBlank val description: String,
    val conditionGrade: ConditionGrade,
    val damageNotes: String? = null,
    @field:Positive val price: BigDecimal,
    @field:Positive val salePrice: BigDecimal? = null,
    val receivedAt: Instant? = null,
    @field:Size(max = 10) val imageUrls: List<String> = emptyList(),
)

data class UpdatePriceRequest(@field:Positive val price: BigDecimal, @field:Positive val salePrice: BigDecimal? = null)

data class UpdateShipmentRequest(val status: ShipmentStatus)

data class UpdateRecommendationRequest(@field:Min(0) @field:Max(90) val discountPct: Int, val active: Boolean)
