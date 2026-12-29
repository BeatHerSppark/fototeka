package com.fototeka.recommendation.api

import com.fototeka.recommendation.core.service.RecommendationEngine
import com.fototeka.recommendation.web.extensions.toResponse
import com.fototeka.recommendation.web.request.RecordDisplayRequest
import com.fototeka.recommendation.web.response.RecommendationResponse
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/recommendations")
class RecommendationController(private val recommendationEngine: RecommendationEngine) {

    @GetMapping
    fun findByModel(@RequestParam model: String): List<RecommendationResponse> =
        recommendationEngine.findRecommendations(setOf(model)).map { it.toResponse() }

    @PostMapping("/displays")
    fun recordDisplay(@Valid @RequestBody request: RecordDisplayRequest) =
        recommendationEngine.recordDisplay(request.recommendationIds)
}
