package com.fototeka.recommendation.core.service

import com.fototeka.catalog.core.domain.ArticleStatus
import com.fototeka.common.core.exception.NotFoundException
import com.fototeka.recommendation.core.domain.Recommendation
import com.fototeka.recommendation.core.dto.RecommendedAccessory
import com.fototeka.recommendation.core.repository.RecommendationRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode

@Service
class RecommendationEngine(private val recommendationRepository: RecommendationRepository) {

    /** The best accessories for these cameras, without what is already in the cart or out of stock. */
    @Transactional(readOnly = true)
    fun findRecommendations(models: Set<String>, excludedArticleIds: Set<Long> = emptySet()): List<RecommendedAccessory> =
        findActive(models)
            .filter { it.recommendation.accessory.status == ArticleStatus.IN_STOCK }
            .filter { it.recommendation.accessory.articleId !in excludedArticleIds }
            .take(MAX_SHOWN)

    /** Discount in percent by accessory id. */
    @Transactional(readOnly = true)
    fun findDiscounts(models: Set<String>): Map<Long, Int> =
        findActive(models).associate { it.recommendation.accessory.articleId to it.discountPct }

    @Transactional
    fun recordDisplay(recommendationIds: Set<Long>) = recommendationRepository.incrementDisplayCount(recommendationIds)

    /** Returns false when the accessory is not actually recommended for these cameras. */
    @Transactional
    fun recordAdd(models: Set<String>, accessoryId: Long): Boolean {
        val accepted = findActive(models).find { it.recommendation.accessory.articleId == accessoryId } ?: return false
        recommendationRepository.incrementAddCount(accepted.recommendation.recId)
        return true
    }

    @Transactional
    fun computeBoughtTogether(): Int = recommendationRepository.computeBoughtTogether(BOUGHT_TOGETHER_DISCOUNT_PCT)

    @Transactional(readOnly = true)
    fun findAll(): List<Recommendation> = recommendationRepository.findAllByOrderBySourceModelAscScoreDesc()

    @Transactional
    fun update(recommendationId: Long, discountPct: Int, active: Boolean): Recommendation {
        val recommendation = recommendationRepository.findByIdOrNull(recommendationId)
            ?: throw NotFoundException("Recommendation not found.")
        recommendation.discountPct = discountPct
        recommendation.active = active
        return recommendation
    }

    /** An accessory can be recommended by several rows: it is listed once, with the best score and the best discount. */
    private fun findActive(models: Set<String>): List<RecommendedAccessory> {
        if (models.isEmpty()) return emptyList()
        return recommendationRepository.findBySourceModelInAndActiveTrueOrderByScoreDescRecId(models)
            .groupBy { it.accessory.articleId }
            .values
            .map { rows -> RecommendedAccessory(rows.first(), rows.maxOf { it.discountPct }) }
    }

    private companion object {
        const val MAX_SHOWN = 3
        const val BOUGHT_TOGETHER_DISCOUNT_PCT = 5
    }
}

/** Prices are in whole denars. */
fun BigDecimal.discounted(discountPct: Int): BigDecimal =
    if (discountPct == 0) this
    else (this * (100 - discountPct).toBigDecimal()).divide(BigDecimal(100), 0, RoundingMode.HALF_UP).setScale(2)
