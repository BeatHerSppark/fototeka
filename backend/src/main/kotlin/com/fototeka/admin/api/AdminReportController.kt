package com.fototeka.admin.api

import com.fototeka.admin.core.repository.ReportRepository
import com.fototeka.admin.web.response.ReportsResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/admin/reports")
class AdminReportController(private val reportRepository: ReportRepository) {

    @GetMapping
    fun find() = ReportsResponse(
        monthlySales = reportRepository.findMonthlySales(),
        publishedWithin24Hours = reportRepository.findPublishedWithin24Hours(),
        sameDayShipping = reportRepository.findSameDayShipping(),
        recommendations = reportRepository.findRecommendationPerformance(),
        accessoryStock = reportRepository.findAccessoryStock(),
    )
}
