package com.fototeka.cart.core.service

import com.fototeka.cart.core.domain.CartItem
import com.fototeka.cart.core.repository.CartItemRepository
import com.fototeka.catalog.core.domain.Device
import com.fototeka.catalog.core.repository.ArticleRepository
import com.fototeka.common.core.config.FototekaProperties
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant

data class ReservationExtendedEvent(val reservedUntil: Instant)

/** Holds a unique camera for one customer for 15 minutes (process 2 in Homework 2). */
@Service
class ReservationService(
    private val cartItemRepository: CartItemRepository,
    private val articleRepository: ArticleRepository,
    private val eventPublisher: ApplicationEventPublisher,
    private val properties: FototekaProperties,
    private val clock: Clock,
) {
    fun reserve(device: Device): Instant {
        device.reserve()
        return nextExpiry()
    }

    fun extend(items: Collection<CartItem>) {
        val reserved = items.filter { it.reservedUntil != null }
        if (reserved.isEmpty()) return
        val expiry = nextExpiry()
        reserved.forEach { it.reservedUntil = expiry }
    }

    /** Puts cameras from abandoned carts back on sale. */
    @Transactional
    fun releaseExpired() {
        cartItemRepository.findByReservedUntilBefore(clock.instant())
            .sortedBy { it.article.articleId }
            .forEach(::release)
    }

    fun release(item: CartItem) {
        val article = articleRepository.findByIdForUpdate(item.article.articleId)
        if (article is Device) article.release()
        item.cart.items.remove(item)
    }

    private fun nextExpiry(): Instant {
        val expiry = clock.instant() + properties.shop.reservation
        eventPublisher.publishEvent(ReservationExtendedEvent(expiry))
        return expiry
    }
}
