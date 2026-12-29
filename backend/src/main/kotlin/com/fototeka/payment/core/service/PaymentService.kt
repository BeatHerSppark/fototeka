package com.fototeka.payment.core.service

import com.fototeka.common.core.exception.ConflictException
import com.fototeka.common.core.exception.NotFoundException
import com.fototeka.payment.core.domain.Invoice
import com.fototeka.payment.core.domain.Payment
import com.fototeka.payment.core.domain.PaymentMethod
import com.fototeka.payment.core.domain.PaymentStatus
import com.fototeka.payment.core.repository.InvoiceRepository
import com.fototeka.payment.core.repository.PaymentRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Clock
import java.util.UUID

/** Card payments are simulated: the reference stands in for the one cPay would return, and no card data is taken. */
@Service
class PaymentService(
    private val paymentRepository: PaymentRepository,
    private val invoiceRepository: InvoiceRepository,
    private val clock: Clock,
) {
    @Transactional
    fun startCardPayment(orderId: Long, amount: BigDecimal): Payment =
        paymentRepository.save(Payment(orderId, amount, PaymentMethod.CARD, UUID.randomUUID().toString()))

    @Transactional
    fun registerCod(orderId: Long, amount: BigDecimal): Payment =
        paymentRepository.save(Payment(orderId, amount, PaymentMethod.COD, cpayRef = null))

    @Transactional(readOnly = true)
    fun findByReference(cpayRef: String): Payment =
        paymentRepository.findByCpayRef(cpayRef) ?: throw NotFoundException("Payment not found.")

    /** Locks the payment, so a double click or a repeated callback is processed once. */
    @Transactional
    fun findPendingForUpdate(cpayRef: String): Payment {
        val payment = paymentRepository.findByCpayRefForUpdate(cpayRef) ?: throw NotFoundException("Payment not found.")
        if (payment.status != PaymentStatus.PENDING) throw ConflictException("This payment was already processed.")
        return payment
    }

    @Transactional
    fun markPaid(payment: Payment): Invoice {
        payment.status = PaymentStatus.PAID
        payment.paidAt = clock.instant()
        return issueInvoice(payment)
    }

    @Transactional
    fun markFailed(payment: Payment) {
        payment.status = PaymentStatus.FAILED
    }

    /** Cash is collected by the courier on delivery. */
    @Transactional
    fun settleOnDelivery(orderId: Long) {
        val payment = findLatest(orderId) ?: return
        if (payment.method == PaymentMethod.COD && payment.status == PaymentStatus.PENDING) markPaid(payment)
    }

    @Transactional
    fun reverse(orderId: Long) {
        val payment = findLatest(orderId) ?: return
        payment.status = if (payment.status == PaymentStatus.PAID) PaymentStatus.REFUNDED else PaymentStatus.FAILED
    }

    @Transactional(readOnly = true)
    fun findLatest(orderId: Long): Payment? = paymentRepository.findFirstByOrderIdOrderByPaymentIdDesc(orderId)

    @Transactional(readOnly = true)
    fun findInvoice(orderId: Long): Invoice? = invoiceRepository.findByOrderId(orderId)

    private fun issueInvoice(payment: Payment): Invoice {
        // Prices include VAT, so its share of the total is rate / (100 + rate).
        val vat = (payment.amount * VAT_RATE).divide(BigDecimal(100) + VAT_RATE, 2, RoundingMode.HALF_UP)
        return invoiceRepository.save(
            Invoice(payment.orderId, "INV-%07d".format(payment.orderId), clock.instant(), vat, payment.amount)
        )
    }

    private companion object {
        val VAT_RATE = BigDecimal(18)
    }
}
