package com.fototeka.catalog.web.response

import com.fototeka.catalog.core.domain.ArticleStatus
import com.fototeka.catalog.core.domain.ArticleType
import com.fototeka.catalog.core.domain.ConditionGrade
import java.math.BigDecimal

data class ArticleSummaryResponse(
    val id: Long,
    val title: String,
    val brand: String,
    val type: ArticleType,
    val status: ArticleStatus,
    val conditionGrade: ConditionGrade?,
    val price: BigDecimal,
    val salePrice: BigDecimal?,
    val seoUrl: String,
    val imageUrl: String?,
)

data class ArticleResponse(
    val id: Long,
    val title: String,
    val brand: String,
    val model: String,
    val category: CategoryResponse,
    val description: String,
    val type: ArticleType,
    val status: ArticleStatus,
    val conditionGrade: ConditionGrade?,
    val damageNotes: String?,
    val price: BigDecimal,
    val salePrice: BigDecimal?,
    val quantity: Int,
    val warrantyDays: Int,
    val seoUrl: String,
    val imageUrls: List<String>,
)

data class CategoryResponse(val name: String, val slug: String)

data class CatalogFiltersResponse(val categories: List<CategoryResponse>, val brands: List<String>)
