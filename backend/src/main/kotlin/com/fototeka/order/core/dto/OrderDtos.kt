package com.fototeka.order.core.dto

import com.fototeka.order.core.domain.Order
import com.fototeka.payment.core.domain.Invoice
import com.fototeka.payment.core.domain.Payment
import com.fototeka.payment.core.domain.PaymentMethod
import com.fototeka.shipment.core.domain.Shipment
import java.math.BigDecimal
import java.time.LocalDate

data class CheckoutDto(
    val customerName: String,
    val customerEmail: String,
    val address: AddressDto,
    val paymentMethod: PaymentMethod,
    /** What the customer saw; the order is refused if the cart is worth something else by now. */
    val expectedTotal: BigDecimal,
)

data class AddressDto(val phone: String, val address: String, val city: String, val postalCode: String)

data class OrderDetails(
    val order: Order,
    val shipment: Shipment,
    val payment: Payment?,
    val invoice: Invoice?,
    val shipDate: LocalDate,
    val deliveryDate: LocalDate,
)
