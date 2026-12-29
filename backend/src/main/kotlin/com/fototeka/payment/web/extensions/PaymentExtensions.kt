package com.fototeka.payment.web.extensions

import com.fototeka.payment.core.domain.Payment
import com.fototeka.payment.web.response.PaymentResponse

fun Payment.toResponse() = PaymentResponse(cpayRef.orEmpty(), orderId, amount, status)
