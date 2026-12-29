package com.fototeka.payment.core.repository

import com.fototeka.payment.core.domain.Invoice
import com.fototeka.payment.core.domain.Payment
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query

interface PaymentRepository : JpaRepository<Payment, Long> {
    fun findByCpayRef(cpayRef: String): Payment?

    fun findFirstByOrderIdOrderByPaymentIdDesc(orderId: Long): Payment?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p WHERE p.cpayRef = :cpayRef")
    fun findByCpayRefForUpdate(cpayRef: String): Payment?
}

interface InvoiceRepository : JpaRepository<Invoice, Long> {
    fun findByOrderId(orderId: Long): Invoice?
}
