package com.fototeka.order.core.service

import com.fototeka.cart.core.dto.CartOwner
import com.fototeka.common.core.exception.ConflictException
import com.fototeka.order.core.dto.CheckoutDto
import com.fototeka.order.core.dto.OrderDetails
import com.fototeka.payment.core.domain.Payment
import com.fototeka.payment.core.domain.PaymentMethod
import com.fototeka.payment.core.domain.PaymentStatus
import com.fototeka.payment.core.service.PaymentService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/** Process 1 in Homework 2: connects the order with its payment. */
@Service
class CheckoutService(
    private val orderService: OrderService,
    private val paymentService: PaymentService,
) {
    /** Cash on delivery confirms the order at once; a card order waits for [completeCardPayment]. */
    @Transactional
    fun checkout(owner: CartOwner, checkout: CheckoutDto): OrderDetails {
        val order = orderService.createOrder(owner, checkout)
        when (checkout.paymentMethod) {
            PaymentMethod.CARD -> paymentService.startCardPayment(order.orderId, order.total)
            PaymentMethod.COD -> {
                paymentService.registerCod(order.orderId, order.total)
                orderService.confirmOrder(order, owner)
            }
        }
        return orderService.findDetails(order.orderId)
    }

    /** The bank's answer. An approved payment still fails if the reservation ran out in the meantime. */
    @Transactional
    fun completeCardPayment(cpayRef: String, approved: Boolean, owner: CartOwner): Payment {
        val payment = paymentService.findPendingForUpdate(cpayRef)
        val order = orderService.findById(payment.orderId)
        if (approved && orderService.isConfirmable(order, owner)) {
            orderService.confirmOrder(order, owner)
            paymentService.markPaid(payment)
        } else {
            paymentService.markFailed(payment)
        }
        return payment
    }

    @Transactional
    fun retryCardPayment(cpayRef: String, owner: CartOwner): Payment {
        val failed = paymentService.findByReference(cpayRef)
        if (failed.status != PaymentStatus.FAILED) throw ConflictException("Only a failed payment can be repeated.")
        if (!orderService.isConfirmable(orderService.findById(failed.orderId), owner)) {
            throw ConflictException("The reservation has expired. Please order again.")
        }
        return paymentService.startCardPayment(failed.orderId, failed.amount)
    }
}
