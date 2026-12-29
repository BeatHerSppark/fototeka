package com.fototeka.cart.core.domain

import com.fototeka.catalog.core.domain.Article
import jakarta.persistence.*
import java.io.Serializable
import java.time.Instant

@Entity
@Table(name = "carts", schema = "sales")
class Cart(
    val sessionToken: String,
    val userId: Long?,
    var expiresAt: Instant,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val cartId: Long = 0

    val createdAt: Instant = Instant.now()

    @OneToMany(mappedBy = "cart", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.EAGER)
    val items: MutableList<CartItem> = mutableListOf()

    fun findItem(articleId: Long): CartItem? = items.find { it.article.articleId == articleId }

    fun addItem(article: Article, quantity: Int, reservedUntil: Instant?): CartItem =
        CartItem(this, article, quantity, reservedUntil).also { items += it }
}

@Entity
@Table(name = "cart_items", schema = "sales")
class CartItem(
    @ManyToOne @MapsId("cartId") @JoinColumn(name = "cart_id") val cart: Cart,
    @ManyToOne @MapsId("articleId") @JoinColumn(name = "article_id") val article: Article,
    var quantity: Int,
    /** Set only for unique cameras. */
    var reservedUntil: Instant?,
) {
    @EmbeddedId
    val id: CartItemId = CartItemId(cart.cartId, article.articleId)

    /** The customer accepted this accessory as a recommendation. */
    @Column(name = "is_upsell")
    var isUpsell: Boolean = false
}

@Embeddable
data class CartItemId(val cartId: Long, val articleId: Long) : Serializable
