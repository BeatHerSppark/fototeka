package com.fototeka.cart.core.service

import com.fototeka.cart.core.domain.Cart
import com.fototeka.cart.core.domain.CartItem
import com.fototeka.cart.core.dto.CartOwner
import com.fototeka.cart.core.dto.PricedCart
import com.fototeka.cart.core.repository.CartRepository
import com.fototeka.catalog.core.domain.Accessory
import com.fototeka.catalog.core.domain.Article
import com.fototeka.catalog.core.domain.Device
import com.fototeka.catalog.core.repository.ArticleRepository
import com.fototeka.common.core.exception.NotFoundException
import com.fototeka.recommendation.core.dto.RecommendedAccessory
import com.fototeka.recommendation.core.service.RecommendationEngine
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Duration

@Service
class CartService(
    private val cartRepository: CartRepository,
    private val articleRepository: ArticleRepository,
    private val reservationService: ReservationService,
    private val recommendationEngine: RecommendationEngine,
    private val cartPricing: CartPricing,
    private val clock: Clock,
) {
    @Transactional
    fun findCart(owner: CartOwner): PricedCart {
        reservationService.releaseExpired()
        return cartPricing.price(findByOwner(owner))
    }

    @Transactional
    fun addToCart(owner: CartOwner, articleId: Long, quantity: Int, isUpsell: Boolean): PricedCart {
        reservationService.releaseExpired()
        val cart = findByOwner(owner) ?: createCart(owner)
        val article = articleRepository.findByIdForUpdate(articleId)?.takeIf { it.publishedAt != null }
            ?: throw NotFoundException("This product does not exist.")
        val item = cart.findItem(articleId)?.also { increaseQuantity(it, article, quantity) }
            ?: newItem(cart, article, quantity)
        if (isUpsell && !item.isUpsell) {
            item.isUpsell = recommendationEngine.recordAdd(cart.deviceModels(), articleId)
        }
        return cartPricing.price(cart)
    }

    @Transactional
    fun updateQuantity(owner: CartOwner, articleId: Long, quantity: Int): PricedCart {
        val cart = findByOwner(owner)
        val item = cart?.findItem(articleId) ?: throw NotFoundException("This product is not in your cart.")
        val article = item.article
        if (article is Accessory) {
            article.requireStock(quantity)
            item.quantity = quantity
        }
        return cartPricing.price(cart)
    }

    @Transactional
    fun removeFromCart(owner: CartOwner, articleId: Long): PricedCart {
        val cart = findByOwner(owner)
        cart?.findItem(articleId)?.let(reservationService::release)
        return cartPricing.price(cart)
    }

    /** After sign-in, moves what the customer picked as a guest into their own cart. */
    @Transactional
    fun mergeGuestCart(owner: CartOwner): PricedCart {
        reservationService.releaseExpired()
        val guestCart = findByOwner(owner.copy(userId = null))
        if (owner.userId == null || guestCart == null) return cartPricing.price(findByOwner(owner))

        val userCart = findByOwner(owner) ?: createCart(owner)
        guestCart.items.forEach { guestItem ->
            val existing = userCart.findItem(guestItem.article.articleId)
            if (existing == null) {
                userCart.addItem(guestItem.article, guestItem.quantity, guestItem.reservedUntil).isUpsell = guestItem.isUpsell
            } else {
                existing.quantity = (existing.quantity + guestItem.quantity).coerceAtMost(existing.article.quantity.coerceAtLeast(1))
                existing.isUpsell = existing.isUpsell || guestItem.isUpsell
            }
        }
        cartRepository.delete(guestCart)
        return cartPricing.price(userCart)
    }

    @Transactional(readOnly = true)
    fun findRecommendations(owner: CartOwner): List<RecommendedAccessory> {
        val cart = findByOwner(owner) ?: return emptyList()
        return recommendationEngine.findRecommendations(cart.deviceModels(), cart.items.map { it.article.articleId }.toSet())
    }

    fun findByOwner(owner: CartOwner): Cart? =
        if (owner.userId != null) cartRepository.findByUserId(owner.userId)
        else cartRepository.findBySessionTokenAndUserIdIsNull(owner.sessionToken.toString())

    private fun createCart(owner: CartOwner): Cart = cartRepository.save(
        Cart(
            // A signed-in cart follows the account, not the browser, so it must not occupy the browser's token.
            sessionToken = owner.userId?.let { "user-$it" } ?: owner.sessionToken.toString(),
            userId = owner.userId,
            expiresAt = clock.instant() + CART_LIFETIME,
        )
    )

    private fun newItem(cart: Cart, article: Article, quantity: Int): CartItem {
        if (article is Device) return cart.addItem(article, 1, reservationService.reserve(article))
        (article as Accessory).requireStock(quantity)
        return cart.addItem(article, quantity, reservedUntil = null)
    }

    private fun increaseQuantity(item: CartItem, article: Article, quantity: Int) {
        if (article !is Accessory) return
        article.requireStock(item.quantity + quantity)
        item.quantity += quantity
    }

    private companion object {
        val CART_LIFETIME: Duration = Duration.ofDays(30)
    }
}
