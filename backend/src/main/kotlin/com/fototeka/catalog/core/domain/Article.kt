package com.fototeka.catalog.core.domain

import com.fototeka.common.core.exception.ConflictException
import jakarta.persistence.*
import org.hibernate.annotations.Formula
import java.math.BigDecimal
import java.time.Instant

/** Anything the store sells. One table, with a subclass for each way of counting stock. */
@Entity
@Table(name = "articles", schema = "catalog")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "article_type")
abstract class Article(
    @ManyToOne @JoinColumn(name = "category_id") val category: Category,
    val title: String,
    val brand: String,
    val model: String,
    val description: String,
    var price: BigDecimal,
    var salePrice: BigDecimal?,
    var quantity: Int,
    val seoUrl: String,
    val receivedAt: Instant,
    val publishedAt: Instant?,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val articleId: Long = 0

    @Enumerated(EnumType.STRING)
    var status: ArticleStatus = ArticleStatus.IN_STOCK

    val warrantyDays: Int = 30

    val sourceRef: String? = null

    @OneToMany(mappedBy = "article", cascade = [CascadeType.ALL], fetch = FetchType.EAGER)
    @OrderBy("sortOrder")
    val images: MutableList<ArticleImage> = mutableListOf()

    abstract val type: ArticleType

    /** The same value as [currentPrice], computed by the database for sorting and filtering. */
    @Formula("COALESCE(sale_price, price)")
    val databasePrice: BigDecimal? = null

    /** The price before any recommendation discount. */
    val currentPrice: BigDecimal get() = salePrice ?: price

    /** Takes the quantity out of stock for good, when an order is confirmed. */
    abstract fun sell(quantity: Int)

    /** Puts the quantity back, when an order is cancelled or returned. */
    abstract fun returnToStock(quantity: Int)

    fun addImage(url: String) {
        images += ArticleImage(this, url, images.size + 1)
    }
}

/** A unique used camera: there is exactly one, so it is reserved while it sits in a cart. */
@Entity
@DiscriminatorValue("DEVICE")
class Device(
    category: Category, title: String, brand: String, model: String, description: String,
    price: BigDecimal, salePrice: BigDecimal?, seoUrl: String, receivedAt: Instant, publishedAt: Instant?,
    @Enumerated(EnumType.STRING) val conditionGrade: ConditionGrade,
    val damageNotes: String?,
) : Article(category, title, brand, model, description, price, salePrice, 1, seoUrl, receivedAt, publishedAt) {

    override val type: ArticleType get() = ArticleType.DEVICE

    fun reserve() {
        if (status != ArticleStatus.IN_STOCK) throw ConflictException("$title is no longer available.")
        status = ArticleStatus.RESERVED
    }

    fun release() {
        if (status == ArticleStatus.RESERVED) status = ArticleStatus.IN_STOCK
    }

    fun markSold() {
        if (status != ArticleStatus.RESERVED) throw ConflictException("$title is no longer reserved.")
        status = ArticleStatus.SOLD
        quantity = 0
    }

    override fun sell(quantity: Int) = markSold()

    override fun returnToStock(quantity: Int) {
        status = ArticleStatus.IN_STOCK
        this.quantity = 1
    }
}

/** Film, batteries, cards and other goods that are counted. */
@Entity
@DiscriminatorValue("ACCESSORY")
class Accessory(
    category: Category, title: String, brand: String, model: String, description: String,
    price: BigDecimal, salePrice: BigDecimal?, quantity: Int, seoUrl: String, receivedAt: Instant, publishedAt: Instant?,
) : Article(category, title, brand, model, description, price, salePrice, quantity, seoUrl, receivedAt, publishedAt) {

    override val type: ArticleType get() = ArticleType.ACCESSORY

    fun requireStock(quantity: Int) {
        if (quantity > this.quantity) throw ConflictException("Only ${this.quantity} left of $title.")
    }

    fun adjustStock(delta: Int) {
        quantity += delta
        status = if (quantity > 0) ArticleStatus.IN_STOCK else ArticleStatus.SOLD
    }

    override fun sell(quantity: Int) {
        requireStock(quantity)
        adjustStock(-quantity)
    }

    override fun returnToStock(quantity: Int) = adjustStock(quantity)
}

enum class ArticleType { DEVICE, ACCESSORY }

enum class ArticleStatus { IN_STOCK, RESERVED, SOLD }

enum class ConditionGrade { MINT, VERY_GOOD, GOOD, DAMAGED, VISIBLY_DAMAGED }
