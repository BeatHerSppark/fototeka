package com.fototeka.shipment.core.repository

import com.fototeka.shipment.core.domain.Shipment
import org.springframework.data.jpa.repository.JpaRepository

interface ShipmentRepository : JpaRepository<Shipment, Long> {
    fun findByOrderId(orderId: Long): Shipment?
}
