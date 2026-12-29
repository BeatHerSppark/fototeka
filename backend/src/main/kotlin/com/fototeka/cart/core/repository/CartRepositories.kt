package com.fototeka.cart.core.repository

import com.fototeka.cart.core.domain.Cart
import com.fototeka.cart.core.domain.CartItem
import com.fototeka.cart.core.domain.CartItemId
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.Instant

interface CartRepository : JpaRepository<Cart, Long> {
    fun findByUserId(userId: Long): Cart?
    fun findBySessionTokenAndUserIdIsNull(sessionToken: String): Cart?
}

interface CartItemRepository : JpaRepository<CartItem, CartItemId> {
    fun findByReservedUntilBefore(moment: Instant): List<CartItem>

    @Query("SELECT DISTINCT i.reservedUntil FROM CartItem i WHERE i.reservedUntil IS NOT NULL")
    fun findExpiryTimes(): List<Instant>
}
