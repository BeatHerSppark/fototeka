package com.fototeka.payment.api

import com.fototeka.cart.core.dto.CartOwner
import com.fototeka.order.core.service.CheckoutService
import com.fototeka.payment.core.service.PaymentService
import com.fototeka.payment.web.extensions.toResponse
import com.fototeka.payment.web.request.CompletePaymentRequest
import com.fototeka.payment.web.response.PaymentResponse
import org.springframework.web.bind.annotation.*

/** Simulated card payments. With cPay, `complete` would be a callback signed by the bank. */
@RestController
@RequestMapping("/api/payments")
class PaymentController(
    private val paymentService: PaymentService,
    private val checkoutService: CheckoutService,
) {
    @GetMapping("/{reference}")
    fun findByReference(@PathVariable reference: String): PaymentResponse =
        paymentService.findByReference(reference).toResponse()

    @PostMapping("/{reference}/complete")
    fun complete(owner: CartOwner, @PathVariable reference: String, @RequestBody request: CompletePaymentRequest): PaymentResponse =
        checkoutService.completeCardPayment(reference, request.approved, owner).toResponse()

    @PostMapping("/{reference}/retry")
    fun retry(owner: CartOwner, @PathVariable reference: String): PaymentResponse =
        checkoutService.retryCardPayment(reference, owner).toResponse()
}
