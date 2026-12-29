package com.fototeka.catalog.web.extensions

import com.fototeka.catalog.core.domain.Article
import com.fototeka.catalog.core.domain.Category
import com.fototeka.catalog.core.domain.Device
import com.fototeka.catalog.core.dto.CatalogFilters
import com.fototeka.catalog.web.response.ArticleResponse
import com.fototeka.catalog.web.response.ArticleSummaryResponse
import com.fototeka.catalog.web.response.CatalogFiltersResponse
import com.fototeka.catalog.web.response.CategoryResponse

fun Article.toSummaryResponse() = ArticleSummaryResponse(
    id = articleId,
    title = title,
    brand = brand,
    type = type,
    status = status,
    conditionGrade = (this as? Device)?.conditionGrade,
    price = price,
    salePrice = salePrice,
    seoUrl = seoUrl,
    imageUrl = images.firstOrNull()?.url,
)

fun Article.toResponse() = ArticleResponse(
    id = articleId,
    title = title,
    brand = brand,
    model = model,
    category = category.toResponse(),
    description = description,
    type = type,
    status = status,
    conditionGrade = (this as? Device)?.conditionGrade,
    damageNotes = (this as? Device)?.damageNotes,
    price = price,
    salePrice = salePrice,
    quantity = quantity,
    warrantyDays = warrantyDays,
    seoUrl = seoUrl,
    imageUrls = images.map { it.url },
)

fun Category.toResponse() = CategoryResponse(name, slug)

fun CatalogFilters.toResponse() = CatalogFiltersResponse(categories.map { it.toResponse() }, brands)
