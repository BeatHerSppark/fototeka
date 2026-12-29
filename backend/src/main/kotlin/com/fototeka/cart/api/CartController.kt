package com.fototeka.cart.api

import com.fototeka.cart.core.dto.CartOwner
import com.fototeka.cart.core.service.CartService
import com.fototeka.cart.web.extensions.toResponse
import com.fototeka.cart.web.request.AddCartItemRequest
import com.fototeka.cart.web.request.UpdateCartItemRequest
import com.fototeka.cart.web.response.CartResponse
import com.fototeka.recommendation.web.extensions.toResponse
import com.fototeka.recommendation.web.response.RecommendationResponse
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/cart")
class CartController(private val cartService: CartService) {

    @GetMapping
    fun find(owner: CartOwner): CartResponse = cartService.findCart(owner).toResponse()

    @PostMapping("/items")
    fun addItem(owner: CartOwner, @Valid @RequestBody request: AddCartItemRequest): CartResponse =
        cartService.addToCart(owner, request.articleId, request.quantity, request.isUpsell).toResponse()

    @PutMapping("/items/{articleId}")
    fun updateItem(owner: CartOwner, @PathVariable articleId: Long, @Valid @RequestBody request: UpdateCartItemRequest): CartResponse =
        cartService.updateQuantity(owner, articleId, request.quantity).toResponse()

    @DeleteMapping("/items/{articleId}")
    fun removeItem(owner: CartOwner, @PathVariable articleId: Long): CartResponse =
        cartService.removeFromCart(owner, articleId).toResponse()

    @PostMapping("/merge")
    fun merge(owner: CartOwner): CartResponse = cartService.mergeGuestCart(owner).toResponse()

    @GetMapping("/recommendations")
    fun findRecommendations(owner: CartOwner): List<RecommendationResponse> =
        cartService.findRecommendations(owner).map { it.toResponse() }
}
