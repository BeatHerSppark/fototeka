package com.fototeka.catalog.core.service

import com.fototeka.catalog.core.domain.Article
import com.fototeka.catalog.core.domain.Device
import com.fototeka.catalog.core.dto.ArticleFilter
import com.fototeka.catalog.core.dto.ArticleSort
import com.fototeka.catalog.core.dto.CatalogFilters
import com.fototeka.catalog.core.dto.NewDeviceDto
import com.fototeka.catalog.core.repository.ArticleRepository
import com.fototeka.catalog.core.repository.CategoryRepository
import com.fototeka.catalog.core.specification.toSpecification
import com.fototeka.common.core.exception.InvalidRequestException
import com.fototeka.common.core.exception.NotFoundException
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.Clock

@Service
class CatalogService(
    private val articleRepository: ArticleRepository,
    private val categoryRepository: CategoryRepository,
    private val clock: Clock,
) {
    @Transactional(readOnly = true)
    fun search(filter: ArticleFilter, sort: ArticleSort, page: Int): Page<Article> =
        articleRepository.findAll(filter.toSpecification(), PageRequest.of(page.coerceAtLeast(0), PAGE_SIZE, sort.toSort()))

    @Transactional(readOnly = true)
    fun findBySeoUrl(seoUrl: String): Article =
        articleRepository.findBySeoUrl(seoUrl) ?: throw NotFoundException("This product does not exist.")

    @Transactional(readOnly = true)
    fun findFilters() = CatalogFilters(categoryRepository.findAll(Sort.by("categoryId")), articleRepository.findBrands())

    @Transactional
    fun publishDevice(device: NewDeviceDto): Article {
        requireValidPrices(device.price, device.salePrice)
        val category = categoryRepository.findBySlug(device.categorySlug)
            ?: throw InvalidRequestException("Unknown category ${device.categorySlug}.")
        val title = "${device.brand} ${device.model}"
        val now = clock.instant()
        val article = Device(
            category = category,
            title = title,
            brand = device.brand,
            model = title,
            description = device.description,
            price = device.price,
            salePrice = device.salePrice,
            seoUrl = uniqueSeoUrl(title),
            receivedAt = device.receivedAt ?: now,
            publishedAt = now,
            conditionGrade = device.conditionGrade,
            damageNotes = device.damageNotes,
        )
        device.imageUrls.forEach(article::addImage)
        return articleRepository.save(article)
    }

    @Transactional
    fun updatePrice(articleId: Long, price: BigDecimal, salePrice: BigDecimal?): Article {
        requireValidPrices(price, salePrice)
        val article = articleRepository.findByIdOrNull(articleId) ?: throw NotFoundException("Article not found.")
        article.price = price
        article.salePrice = salePrice
        return article
    }

    private fun requireValidPrices(price: BigDecimal, salePrice: BigDecimal?) {
        if (salePrice != null && salePrice >= price) throw InvalidRequestException("The sale price must be lower than the price.")
    }

    /** Used cameras repeat, so the second Canon IXUS 190 becomes canon-ixus-190-2. */
    private fun uniqueSeoUrl(title: String): String {
        val base = title.lowercase().replace(NOT_URL_SAFE, "-").trim('-').ifEmpty { "camera" }
        return generateSequence(1) { it + 1 }
            .map { if (it == 1) base else "$base-$it" }
            .first { !articleRepository.existsBySeoUrl(it) }
    }

    private fun ArticleSort.toSort(): Sort = when (this) {
        ArticleSort.NEWEST -> Sort.by(Sort.Direction.DESC, "publishedAt")
        ArticleSort.PRICE_ASC -> Sort.by("databasePrice")
        ArticleSort.PRICE_DESC -> Sort.by(Sort.Direction.DESC, "databasePrice")
        ArticleSort.NAME -> Sort.by("title")
    }.and(Sort.by("articleId"))

    private companion object {
        const val PAGE_SIZE = 12
        val NOT_URL_SAFE = Regex("[^a-z0-9]+")
    }
}
