package com.fototeka.recommendation.core.repository

import com.fototeka.recommendation.core.domain.Recommendation
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query

interface RecommendationRepository : JpaRepository<Recommendation, Long> {
    fun findBySourceModelInAndActiveTrueOrderByScoreDescRecId(sourceModels: Collection<String>): List<Recommendation>

    fun findAllByOrderBySourceModelAscScoreDesc(): List<Recommendation>

    // Counters are incremented in the database, so parallel requests do not lose updates.
    @Modifying
    @Query("UPDATE Recommendation r SET r.displayCount = r.displayCount + 1 WHERE r.recId IN :recIds")
    fun incrementDisplayCount(recIds: Collection<Long>)

    @Modifying
    @Query("UPDATE Recommendation r SET r.addCount = r.addCount + 1 WHERE r.recId = :recId")
    fun incrementAddCount(recId: Long)

    /** Share of orders with a camera model that also had an accessory, once at least two orders agree. */
    @Modifying(clearAutomatically = true)
    @Query(
        nativeQuery = true,
        value = """
            WITH device_orders AS (
                SELECT DISTINCT i.order_id, a.model
                FROM sales.order_items i
                         JOIN sales.orders o ON o.order_id = i.order_id AND o.status IN ('CONFIRMED', 'SHIPPED', 'DELIVERED')
                         JOIN catalog.articles a ON a.article_id = i.article_id AND a.article_type = 'DEVICE'
            ), model_totals AS (
                SELECT model, count(*) AS orders FROM device_orders GROUP BY model
            )
            INSERT INTO recommendation.recommendations (source_model, accessory_id, rec_type, score, discount_pct)
            SELECT d.model, a.article_id, 'BOUGHT_TOGETHER', round(100.0 * count(*) / max(t.orders), 2), :discountPct
            FROM device_orders d
                     JOIN model_totals t ON t.model = d.model
                     JOIN sales.order_items i ON i.order_id = d.order_id
                     JOIN catalog.articles a ON a.article_id = i.article_id AND a.article_type = 'ACCESSORY'
            GROUP BY d.model, a.article_id
            HAVING count(*) >= 2
            ON CONFLICT (source_model, accessory_id, rec_type) DO UPDATE SET score = EXCLUDED.score
        """,
    )
    fun computeBoughtTogether(discountPct: Int): Int
}
