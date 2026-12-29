package com.fototeka.order.core.service

import com.fototeka.cart.core.repository.CartItemRepository
import com.fototeka.cart.core.service.ReservationExtendedEvent
import com.fototeka.cart.core.service.ReservationService
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.scheduling.TaskScheduler
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionalEventListener
import java.time.Instant

/**
 * Runs exactly when a reservation ends instead of polling, so the serverless database can sleep in between.
 * Reservations that ended while the server was off are released on startup.
 */
@Component
class ReservationScheduler(
    private val taskScheduler: TaskScheduler,
    private val reservationService: ReservationService,
    private val orderService: OrderService,
    private val cartItemRepository: CartItemRepository,
) {
    @EventListener(ApplicationReadyEvent::class)
    fun onStartup() {
        releaseExpired()
        cartItemRepository.findExpiryTimes().forEach(::schedule)
    }

    @TransactionalEventListener
    fun onReservation(event: ReservationExtendedEvent) = schedule(event.reservedUntil)

    private fun schedule(reservedUntil: Instant) {
        taskScheduler.schedule(::releaseExpired, reservedUntil.plusSeconds(1))
    }

    private fun releaseExpired() {
        reservationService.releaseExpired()
        orderService.cancelUnpaid()
    }
}
