package com.fototeka.admin.core.repository

import com.fototeka.admin.core.dto.AccessoryStock
import com.fototeka.admin.core.dto.MonthlySales
import com.fototeka.admin.core.dto.Punctuality
import com.fototeka.admin.core.dto.RecommendationPerformance
import com.fototeka.common.core.config.FototekaProperties
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

/** Read-only SQL aggregations over orders that were not cancelled or returned. */
@Repository
class ReportRepository(private val jdbcClient: JdbcClient, private val properties: FototekaProperties) {

    fun findMonthlySales(): List<MonthlySales> = jdbcClient.sql(
        """
        SELECT to_char(o.created_at AT TIME ZONE :zone, 'YYYY-MM')              AS month,
               count(*)                                                         AS orders,
               sum(o.items_total)                                               AS revenue,
               round(avg(o.items_total))                                        AS average_order_value,
               count(*) FILTER (WHERE upsell.revenue > 0)                       AS orders_with_recommendation,
               coalesce(sum(upsell.revenue), 0)                                 AS recommendation_revenue
        FROM sales.orders o
                 LEFT JOIN LATERAL (SELECT sum(i.quantity * i.unit_price) AS revenue
                                    FROM sales.order_items i
                                    WHERE i.order_id = o.order_id AND i.is_upsell) upsell ON TRUE
        WHERE o.status IN ('CONFIRMED', 'SHIPPED', 'DELIVERED')
        GROUP BY month
        ORDER BY month DESC
        LIMIT 12
        """
    ).param("zone", properties.shop.zone.id).query(MonthlySales::class.java).list().filterNotNull()

    /** Working-day orders placed before 14:00 that left the same day. Today's open orders are not counted yet. */
    fun findSameDayShipping(): Punctuality = jdbcClient.sql(
        """
        WITH eligible AS (SELECT (o.created_at AT TIME ZONE :zone)::DATE AS ordered_on,
                                 (s.shipped_at AT TIME ZONE :zone)::DATE AS shipped_on
                          FROM sales.orders o
                                   JOIN shipping.shipments s ON s.order_id = o.order_id
                          WHERE o.status IN ('CONFIRMED', 'SHIPPED', 'DELIVERED')
                            AND (o.created_at AT TIME ZONE :zone)::TIME < CAST(:cutoff AS TIME)
                            AND extract(ISODOW FROM o.created_at AT TIME ZONE :zone) < 6)
        SELECT count(*) FILTER (WHERE shipped_on = ordered_on) AS on_time, count(*) AS total
        FROM eligible
        WHERE shipped_on IS NOT NULL OR ordered_on < (now() AT TIME ZONE :zone)::DATE
        """
    ).param("zone", properties.shop.zone.id).param("cutoff", properties.shop.sameDayCutoff.toString())
        .query(Punctuality::class.java).single()

    fun findPublishedWithin24Hours(): Punctuality = jdbcClient.sql(
        """
        SELECT count(*) FILTER (WHERE published_at <= received_at + INTERVAL '24 hours') AS on_time, count(*) AS total
        FROM catalog.articles
        WHERE article_type = 'DEVICE' AND published_at IS NOT NULL
        """
    ).query(Punctuality::class.java).single()

    fun findRecommendationPerformance(): List<RecommendationPerformance> = jdbcClient.sql(
        """
        SELECT r.source_model, a.title AS accessory, r.display_count, r.add_count
        FROM recommendation.recommendations r
                 JOIN catalog.articles a ON a.article_id = r.accessory_id
        WHERE r.display_count > 0
        ORDER BY r.add_count DESC, r.display_count DESC
        LIMIT 10
        """
    ).query(RecommendationPerformance::class.java).list().filterNotNull()

    fun findAccessoryStock(): List<AccessoryStock> = jdbcClient.sql(
        """
        SELECT a.title, a.quantity, coalesce(sum(i.quantity) FILTER (WHERE o.order_id IS NOT NULL), 0) AS sold_last_30_days
        FROM catalog.articles a
                 LEFT JOIN sales.order_items i ON i.article_id = a.article_id
                 LEFT JOIN sales.orders o ON o.order_id = i.order_id
                                         AND o.status IN ('CONFIRMED', 'SHIPPED', 'DELIVERED')
                                         AND o.created_at > now() - INTERVAL '30 days'
        WHERE a.article_type = 'ACCESSORY'
        GROUP BY a.article_id
        ORDER BY a.quantity, a.title
        """
    ).query { row, _ -> AccessoryStock(row.getString("title"), row.getInt("quantity"), row.getInt("sold_last_30_days")) }.list()
}
