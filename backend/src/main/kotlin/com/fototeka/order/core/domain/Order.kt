package com.fototeka.order.core.domain

import com.fototeka.catalog.core.domain.Article
import com.fototeka.payment.core.domain.PaymentMethod
import jakarta.persistence.*
import java.io.Serializable
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "orders", schema = "sales")
class Order(
    /** Empty for guest orders. */
    val userId: Long?,
    val customerName: String,
    val customerEmail: String,
    val itemsTotal: BigDecimal,
    val shippingCost: BigDecimal,
    @Enumerated(EnumType.STRING) val paymentMethod: PaymentMethod,
    val createdAt: Instant,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val orderId: Long = 0

    @Enumerated(EnumType.STRING)
    var status: OrderStatus = OrderStatus.NEW

    val total: BigDecimal = itemsTotal + shippingCost

    val source: String = "WEB"

    @OneToMany(mappedBy = "order", cascade = [CascadeType.ALL], fetch = FetchType.EAGER)
    val items: MutableList<OrderItem> = mutableListOf()

    fun addItem(article: Article, quantity: Int, unitPrice: BigDecimal, isUpsell: Boolean) {
        items += OrderItem(this, article, quantity, unitPrice, isUpsell)
    }
}

enum class OrderStatus { NEW, CONFIRMED, SHIPPED, DELIVERED, CANCELLED, RETURNED }

@Entity
@Table(name = "order_items", schema = "sales")
class OrderItem(
    @ManyToOne @MapsId("orderId") @JoinColumn(name = "order_id") val order: Order,
    @ManyToOne @MapsId("articleId") @JoinColumn(name = "article_id") val article: Article,
    val quantity: Int,
    /** The price at the moment of purchase, discount included. */
    val unitPrice: BigDecimal,
    @Column(name = "is_upsell") val isUpsell: Boolean,
) {
    @EmbeddedId
    val id: OrderItemId = OrderItemId(order.orderId, article.articleId)
}

@Embeddable
data class OrderItemId(val orderId: Long, val articleId: Long) : Serializable
