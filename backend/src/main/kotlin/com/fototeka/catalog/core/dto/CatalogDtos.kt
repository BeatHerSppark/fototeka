package com.fototeka.catalog.core.dto

import com.fototeka.catalog.core.domain.Category
import com.fototeka.catalog.core.domain.ConditionGrade
import java.math.BigDecimal
import java.time.Instant

data class ArticleFilter(
    val category: String? = null,
    val brand: String? = null,
    val condition: ConditionGrade? = null,
    val minPrice: BigDecimal? = null,
    val maxPrice: BigDecimal? = null,
    val search: String? = null,
)

enum class ArticleSort { NEWEST, PRICE_ASC, PRICE_DESC, NAME }

data class CatalogFilters(val categories: List<Category>, val brands: List<String>)

data class NewDeviceDto(
    val categorySlug: String,
    val brand: String,
    val model: String,
    val description: String,
    val conditionGrade: ConditionGrade,
    val damageNotes: String?,
    val price: BigDecimal,
    val salePrice: BigDecimal?,
    val receivedAt: Instant?,
    val imageUrls: List<String>,
)
