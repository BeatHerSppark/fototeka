package com.fototeka.recommendation.core.domain

import com.fototeka.catalog.core.domain.Article
import jakarta.persistence.*
import java.math.BigDecimal

/** "Customers with this camera model also need this accessory." */
@Entity
@Table(name = "recommendations", schema = "recommendation")
class Recommendation(
    val sourceModel: String,
    @ManyToOne @JoinColumn(name = "accessory_id") val accessory: Article,
    @Enumerated(EnumType.STRING) val recType: RecommendationType,
    var score: BigDecimal,
    var discountPct: Int,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val recId: Long = 0

    var displayCount: Int = 0

    var addCount: Int = 0

    var active: Boolean = true
}

/** COMPATIBLE is a rule set by the manager, BOUGHT_TOGETHER is computed from past orders. */
enum class RecommendationType { COMPATIBLE, BOUGHT_TOGETHER }
