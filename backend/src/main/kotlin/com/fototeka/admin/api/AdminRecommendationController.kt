package com.fototeka.admin.api

import com.fototeka.admin.web.extensions.toRuleResponse
import com.fototeka.admin.web.request.UpdateRecommendationRequest
import com.fototeka.admin.web.response.RecommendationRuleResponse
import com.fototeka.recommendation.core.service.RecommendationEngine
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/admin/recommendations")
class AdminRecommendationController(private val recommendationEngine: RecommendationEngine) {

    @GetMapping
    fun findAll(): List<RecommendationRuleResponse> = recommendationEngine.findAll().map { it.toRuleResponse() }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: UpdateRecommendationRequest): RecommendationRuleResponse =
        recommendationEngine.update(id, request.discountPct, request.active).toRuleResponse()

    /** Refreshes the "bought together" rows from the order history. */
    @PostMapping("/compute")
    fun compute(): List<RecommendationRuleResponse> {
        recommendationEngine.computeBoughtTogether()
        return findAll()
    }
}
