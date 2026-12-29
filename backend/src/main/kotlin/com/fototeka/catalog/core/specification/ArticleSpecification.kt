package com.fototeka.catalog.core.specification

import com.fototeka.catalog.core.domain.Article
import com.fototeka.catalog.core.domain.ArticleStatus
import com.fototeka.catalog.core.domain.Category
import com.fototeka.catalog.core.domain.Device
import com.fototeka.catalog.core.dto.ArticleFilter
import jakarta.persistence.criteria.CriteriaBuilder
import jakarta.persistence.criteria.Predicate
import jakarta.persistence.criteria.Root
import org.springframework.data.jpa.domain.Specification
import java.math.BigDecimal

/** Everything a customer can see: published articles that are not sold. */
fun ArticleFilter.toSpecification() = Specification<Article> { root, _, cb ->
    val currentPrice = root.get<BigDecimal>("databasePrice")
    val predicates = listOfNotNull(
        cb.notEqual(root.get<ArticleStatus>("status"), ArticleStatus.SOLD),
        cb.isNotNull(root.get<Any>("publishedAt")),
        category?.let { cb.equal(root.get<Category>("category").get<String>("slug"), it) },
        brand?.let { cb.equal(root.get<String>("brand"), it) },
        condition?.let { cb.equal(cb.treat(root, Device::class.java).get<Any>("conditionGrade"), it) },
        minPrice?.let { cb.greaterThanOrEqualTo(currentPrice, it) },
        maxPrice?.let { cb.lessThanOrEqualTo(currentPrice, it) },
        search?.takeIf { it.isNotBlank() }?.let { matchesSearch(root, cb, it) },
    )
    cb.and(*predicates.toTypedArray())
}

private fun matchesSearch(root: Root<Article>, cb: CriteriaBuilder, search: String): Predicate {
    val document = cb.concat(cb.concat(root.get("title"), " "), root.get<String>("description"))
    return cb.isTrue(cb.function("catalog.matches_search", Boolean::class.javaObjectType, document, cb.literal(search)))
}
