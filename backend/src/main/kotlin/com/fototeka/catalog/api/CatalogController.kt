package com.fototeka.catalog.api

import com.fototeka.catalog.core.domain.ConditionGrade
import com.fototeka.catalog.core.dto.ArticleFilter
import com.fototeka.catalog.core.dto.ArticleSort
import com.fototeka.catalog.core.service.CatalogService
import com.fototeka.catalog.web.extensions.toResponse
import com.fototeka.catalog.web.extensions.toSummaryResponse
import com.fototeka.catalog.web.response.ArticleResponse
import com.fototeka.catalog.web.response.ArticleSummaryResponse
import com.fototeka.catalog.web.response.CatalogFiltersResponse
import com.fototeka.common.web.response.PageResponse
import com.fototeka.common.web.response.toResponse
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@RestController
@RequestMapping("/api/catalog")
class CatalogController(private val catalogService: CatalogService) {

    @GetMapping("/articles")
    fun search(
        @RequestParam category: String?,
        @RequestParam brand: String?,
        @RequestParam condition: ConditionGrade?,
        @RequestParam minPrice: BigDecimal?,
        @RequestParam maxPrice: BigDecimal?,
        @RequestParam search: String?,
        @RequestParam(defaultValue = "NEWEST") sort: ArticleSort,
        @RequestParam(defaultValue = "0") page: Int,
    ): PageResponse<ArticleSummaryResponse> =
        catalogService.search(ArticleFilter(category, brand, condition, minPrice, maxPrice, search), sort, page)
            .toResponse { it.toSummaryResponse() }

    @GetMapping("/articles/{seoUrl}")
    fun findBySeoUrl(@PathVariable seoUrl: String): ArticleResponse = catalogService.findBySeoUrl(seoUrl).toResponse()

    @GetMapping("/filters")
    fun findFilters(): CatalogFiltersResponse = catalogService.findFilters().toResponse()
}
