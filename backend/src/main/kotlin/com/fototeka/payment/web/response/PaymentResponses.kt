package com.fototeka.payment.web.response

import com.fototeka.payment.core.domain.PaymentStatus
import java.math.BigDecimal

data class PaymentResponse(
    val reference: String,
    val orderId: Long,
    val amount: BigDecimal,
    val status: PaymentStatus,
)
