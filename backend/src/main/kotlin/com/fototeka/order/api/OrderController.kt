package com.fototeka.order.api

import com.fototeka.cart.core.dto.CartOwner
import com.fototeka.order.core.service.CheckoutService
import com.fototeka.order.core.service.OrderService
import com.fototeka.order.web.extensions.toDto
import com.fototeka.order.web.extensions.toResponse
import com.fototeka.order.web.request.CheckoutRequest
import com.fototeka.order.web.request.OrderLookupRequest
import com.fototeka.order.web.response.AddressResponse
import com.fototeka.order.web.response.OrderResponse
import com.fototeka.user.api.userId
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/orders")
class OrderController(
    private val orderService: OrderService,
    private val checkoutService: CheckoutService,
) {
    @PostMapping
    fun checkout(owner: CartOwner, @Valid @RequestBody request: CheckoutRequest): OrderResponse =
        checkoutService.checkout(owner, request.toDto()).toResponse()

    @PostMapping("/lookup")
    fun lookup(@Valid @RequestBody request: OrderLookupRequest): OrderResponse =
        orderService.lookup(request.orderId, request.email).toResponse()

    @GetMapping
    fun findMine(@AuthenticationPrincipal jwt: Jwt): List<OrderResponse> =
        orderService.findByUser(jwt.userId).map { it.toResponse() }

    @GetMapping("/{id}")
    fun findById(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: Long): OrderResponse =
        orderService.findDetailsForUser(id, jwt.userId).toResponse()

    @GetMapping("/last-address")
    fun findLastAddress(@AuthenticationPrincipal jwt: Jwt): AddressResponse? =
        orderService.findLastAddress(jwt.userId)?.toResponse()
}
