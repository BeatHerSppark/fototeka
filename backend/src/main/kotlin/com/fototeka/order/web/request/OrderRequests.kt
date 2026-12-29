package com.fototeka.order.web.request

import com.fototeka.payment.core.domain.PaymentMethod
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.math.BigDecimal

data class CheckoutRequest(
    @field:NotBlank @field:Size(max = 200) val customerName: String,
    @field:NotBlank @field:Email @field:Size(max = 255) val customerEmail: String,
    @field:NotBlank @field:Size(max = 50) val phone: String,
    @field:NotBlank @field:Size(max = 300) val address: String,
    @field:NotBlank @field:Size(max = 100) val city: String,
    @field:NotBlank @field:Size(max = 20) val postalCode: String,
    val paymentMethod: PaymentMethod,
    val expectedTotal: BigDecimal,
)

data class OrderLookupRequest(val orderId: Long, @field:NotBlank val email: String)
