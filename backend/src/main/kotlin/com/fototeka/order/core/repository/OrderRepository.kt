package com.fototeka.order.core.repository

import com.fototeka.order.core.domain.Order
import com.fototeka.order.core.domain.OrderStatus
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant

interface OrderRepository : JpaRepository<Order, Long> {
    fun findByUserIdOrderByOrderIdDesc(userId: Long): List<Order>
    fun findByStatusAndCreatedAtBefore(status: OrderStatus, moment: Instant): List<Order>
    fun findByStatusNotOrderByOrderIdDesc(status: OrderStatus, pageable: Pageable): Page<Order>
}
