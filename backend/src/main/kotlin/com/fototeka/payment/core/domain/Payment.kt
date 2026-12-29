package com.fototeka.payment.core.domain

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "payments", schema = "payment")
class Payment(
    val orderId: Long,
    val amount: BigDecimal,
    @Enumerated(EnumType.STRING) val method: PaymentMethod,
    val cpayRef: String?,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val paymentId: Long = 0

    @Enumerated(EnumType.STRING)
    var status: PaymentStatus = PaymentStatus.PENDING

    var paidAt: Instant? = null
}

enum class PaymentMethod { CARD, COD }

enum class PaymentStatus { PENDING, PAID, FAILED, REFUNDED }

@Entity
@Table(name = "invoices", schema = "payment")
class Invoice(
    val orderId: Long,
    val invoiceNo: String,
    val issuedAt: Instant,
    val vatAmount: BigDecimal,
    val total: BigDecimal,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val invoiceId: Long = 0

    /** Rendering the PDF is not part of the demo. */
    val pdfUrl: String? = null
}
