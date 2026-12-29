package com.fototeka.order.web.response

import com.fototeka.order.core.domain.OrderStatus
import com.fototeka.payment.core.domain.PaymentMethod
import com.fototeka.payment.core.domain.PaymentStatus
import com.fototeka.shipment.core.domain.ShipmentStatus
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

data class OrderResponse(
    val id: Long,
    val status: OrderStatus,
    val customerName: String,
    val customerEmail: String,
    val items: List<OrderItemResponse>,
    val itemsTotal: BigDecimal,
    val shippingCost: BigDecimal,
    val total: BigDecimal,
    val createdAt: Instant,
    val payment: OrderPaymentResponse?,
    val shipment: ShipmentResponse,
)

data class OrderItemResponse(
    val title: String,
    val imageUrl: String?,
    val quantity: Int,
    val unitPrice: BigDecimal,
    val isUpsell: Boolean,
)

data class OrderPaymentResponse(
    val method: PaymentMethod,
    val status: PaymentStatus,
    val reference: String?,
    val invoiceNo: String?,
)

data class ShipmentResponse(
    val status: ShipmentStatus,
    val nextStatuses: Set<ShipmentStatus>,
    val phone: String,
    val address: String,
    val city: String,
    val postalCode: String,
    val waybillNo: String?,
    val expectedShipDate: LocalDate,
    val expectedDeliveryDate: LocalDate,
    val shippedAt: Instant?,
    val deliveredAt: Instant?,
)

data class AddressResponse(val phone: String, val address: String, val city: String, val postalCode: String)
