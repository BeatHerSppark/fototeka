package com.fototeka.shipment

import com.fototeka.common.core.config.FototekaProperties
import com.fototeka.shipment.core.service.ShippingCalendar
import java.math.BigDecimal
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals

class ShippingCalendarTest {
    private val zone = ZoneId.of("Europe/Skopje")
    private val calendar = ShippingCalendar(
        FototekaProperties(
            jwt = FototekaProperties.Jwt("", Duration.ZERO),
            manager = FototekaProperties.Manager("", ""),
            shop = FototekaProperties.Shop(zone, BigDecimal(150), Duration.ofMinutes(15), LocalTime.of(14, 0)),
        )
    )

    private fun at(dateTime: String) = LocalDateTime.parse(dateTime).atZone(zone).toInstant()

    @Test
    fun `before 14 00 ships the same day`() =
        assertEquals(LocalDate.parse("2026-12-15"), calendar.shipDate(at("2026-12-15T13:59")))

    @Test
    fun `from 14 00 ships the next working day`() =
        assertEquals(LocalDate.parse("2026-12-16"), calendar.shipDate(at("2026-12-15T14:00")))

    @Test
    fun `friday afternoon and weekend orders ship on monday`() {
        assertEquals(LocalDate.parse("2026-12-21"), calendar.shipDate(at("2026-12-18T15:00")))
        assertEquals(LocalDate.parse("2026-12-21"), calendar.shipDate(at("2026-12-19T09:00")))
    }

    @Test
    fun `delivery takes three working days`() =
        assertEquals(LocalDate.parse("2026-12-22"), calendar.deliveryDate(at("2026-12-17T10:00")))
}
