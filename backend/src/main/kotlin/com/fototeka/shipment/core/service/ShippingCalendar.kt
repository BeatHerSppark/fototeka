package com.fototeka.shipment.core.service

import com.fototeka.common.core.config.FototekaProperties
import org.springframework.stereotype.Component
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate

/** Orders placed before 14:00 on a working day leave the same day, the rest on the next working day. */
@Component
class ShippingCalendar(private val properties: FototekaProperties) {

    fun shipDate(orderedAt: Instant): LocalDate {
        val local = orderedAt.atZone(properties.shop.zone)
        val inTime = local.toLocalTime() < properties.shop.sameDayCutoff
        return if (inTime) firstWorkingDay(local.toLocalDate()) else firstWorkingDay(local.toLocalDate().plusDays(1))
    }

    fun deliveryDate(orderedAt: Instant): LocalDate =
        (1..DELIVERY_WORKING_DAYS).fold(shipDate(orderedAt)) { date, _ -> firstWorkingDay(date.plusDays(1)) }

    private fun firstWorkingDay(date: LocalDate): LocalDate =
        generateSequence(date) { it.plusDays(1) }.first { it.dayOfWeek !in WEEKEND }

    private companion object {
        const val DELIVERY_WORKING_DAYS = 3
        val WEEKEND = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
    }
}
