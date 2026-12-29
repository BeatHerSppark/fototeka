package com.fototeka.shipment.core.service

import com.fototeka.common.core.exception.ConflictException
import com.fototeka.common.core.exception.NotFoundException
import com.fototeka.common.core.service.Notifier
import com.fototeka.order.core.domain.Order
import com.fototeka.order.core.domain.OrderStatus
import com.fototeka.order.core.dto.OrderDetails
import com.fototeka.order.core.service.OrderService
import com.fototeka.payment.core.service.PaymentService
import com.fototeka.shipment.core.domain.Shipment
import com.fototeka.shipment.core.domain.ShipmentStatus
import com.fototeka.shipment.core.repository.ShipmentRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

/** Moves a shipment through its states and keeps the order, payment and stock in step with it. */
@Service
class ShipmentService(
    private val shipmentRepository: ShipmentRepository,
    private val orderService: OrderService,
    private val paymentService: PaymentService,
    private val notifier: Notifier,
    private val clock: Clock,
) {
    @Transactional
    fun updateStatus(orderId: Long, next: ShipmentStatus): OrderDetails {
        val order = orderService.findById(orderId)
        if (order.status == OrderStatus.NEW) throw ConflictException("The order is not confirmed yet.")
        val shipment = shipmentRepository.findByOrderId(orderId) ?: throw NotFoundException("Shipment not found.")
        shipment.moveTo(next)
        when (next) {
            ShipmentStatus.SHIPPED -> handToCourier(order, shipment)
            ShipmentStatus.DELIVERED -> confirmDelivery(order, shipment)
            ShipmentStatus.RETURNED -> undoSale(order, OrderStatus.RETURNED)
            ShipmentStatus.CANCELLED -> undoSale(order, OrderStatus.CANCELLED)
            ShipmentStatus.CREATED, ShipmentStatus.PACKED, ShipmentStatus.FAILED -> Unit
        }
        return orderService.findDetails(orderId)
    }

    private fun handToCourier(order: Order, shipment: Shipment) {
        shipment.courier = COURIER
        shipment.shippedAt = clock.instant()
        order.status = OrderStatus.SHIPPED
        notifier.orderShipped(order.orderId, shipment.waybillNo)
    }

    private fun confirmDelivery(order: Order, shipment: Shipment) {
        shipment.deliveredAt = clock.instant()
        order.status = OrderStatus.DELIVERED
        paymentService.settleOnDelivery(order.orderId)
    }

    private fun undoSale(order: Order, status: OrderStatus) {
        order.status = status
        orderService.returnToStock(order)
        paymentService.reverse(order.orderId)
    }

    private companion object {
        const val COURIER = "Demo courier"
    }
}
