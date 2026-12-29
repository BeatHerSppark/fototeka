package com.fototeka.order.web.extensions

import com.fototeka.order.core.domain.OrderItem
import com.fototeka.order.core.dto.AddressDto
import com.fototeka.order.core.dto.CheckoutDto
import com.fototeka.order.core.dto.OrderDetails
import com.fototeka.order.web.request.CheckoutRequest
import com.fototeka.order.web.response.AddressResponse
import com.fototeka.order.web.response.OrderItemResponse
import com.fototeka.order.web.response.OrderPaymentResponse
import com.fototeka.order.web.response.OrderResponse
import com.fototeka.order.web.response.ShipmentResponse

fun CheckoutRequest.toDto() = CheckoutDto(
    customerName = customerName,
    customerEmail = customerEmail,
    address = AddressDto(phone, address, city, postalCode),
    paymentMethod = paymentMethod,
    expectedTotal = expectedTotal,
)

fun OrderDetails.toResponse() = OrderResponse(
    id = order.orderId,
    status = order.status,
    customerName = order.customerName,
    customerEmail = order.customerEmail,
    items = order.items.sortedBy { it.isUpsell }.map { it.toResponse() },
    itemsTotal = order.itemsTotal,
    shippingCost = order.shippingCost,
    total = order.total,
    createdAt = order.createdAt,
    payment = payment?.let { OrderPaymentResponse(it.method, it.status, it.cpayRef, invoice?.invoiceNo) },
    shipment = ShipmentResponse(
        status = shipment.status,
        nextStatuses = shipment.status.next,
        phone = shipment.phone,
        address = shipment.address,
        city = shipment.city,
        postalCode = shipment.postalCode,
        waybillNo = shipment.waybillNo,
        expectedShipDate = shipDate,
        expectedDeliveryDate = deliveryDate,
        shippedAt = shipment.shippedAt,
        deliveredAt = shipment.deliveredAt,
    ),
)

fun OrderItem.toResponse() = OrderItemResponse(article.title, article.images.firstOrNull()?.url, quantity, unitPrice, isUpsell)

fun AddressDto.toResponse() = AddressResponse(phone, address, city, postalCode)
