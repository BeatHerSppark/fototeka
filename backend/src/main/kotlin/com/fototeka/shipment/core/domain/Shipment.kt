package com.fototeka.shipment.core.domain

import com.fototeka.common.core.exception.ConflictException
import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "shipments", schema = "shipping")
class Shipment(
    val orderId: Long,
    val recipientName: String,
    val phone: String,
    val address: String,
    val city: String,
    val postalCode: String,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val shipmentId: Long = 0

    var courier: String? = null

    var waybillNo: String? = null

    @Enumerated(EnumType.STRING)
    var status: ShipmentStatus = ShipmentStatus.CREATED

    var shippedAt: Instant? = null

    var deliveredAt: Instant? = null

    fun moveTo(next: ShipmentStatus) {
        if (next !in status.next) throw ConflictException("A shipment cannot go from $status to $next.")
        status = next
    }
}

/** The state diagram from Homework 2, Figure 12. */
enum class ShipmentStatus {
    CREATED, PACKED, SHIPPED, DELIVERED, FAILED, RETURNED, CANCELLED;

    val next: Set<ShipmentStatus>
        get() = when (this) {
            CREATED -> setOf(PACKED, CANCELLED)
            PACKED -> setOf(SHIPPED, CANCELLED)
            SHIPPED -> setOf(DELIVERED, FAILED)
            FAILED -> setOf(RETURNED)
            DELIVERED, RETURNED, CANCELLED -> emptySet()
        }
}
