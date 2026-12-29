package com.fototeka.admin.api

import com.fototeka.admin.web.extensions.toDto
import com.fototeka.admin.web.request.PublishDeviceRequest
import com.fototeka.admin.web.request.UpdatePriceRequest
import com.fototeka.catalog.core.service.CatalogService
import com.fototeka.catalog.web.extensions.toResponse
import com.fototeka.catalog.web.response.ArticleResponse
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/admin/articles")
class AdminCatalogController(private val catalogService: CatalogService) {

    @PostMapping
    fun publishDevice(@Valid @RequestBody request: PublishDeviceRequest): ArticleResponse =
        catalogService.publishDevice(request.toDto()).toResponse()

    @PutMapping("/{id}/price")
    fun updatePrice(@PathVariable id: Long, @Valid @RequestBody request: UpdatePriceRequest): ArticleResponse =
        catalogService.updatePrice(id, request.price, request.salePrice).toResponse()
}
