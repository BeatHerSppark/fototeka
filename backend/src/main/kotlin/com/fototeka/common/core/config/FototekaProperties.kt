package com.fototeka.common.core.config

import org.springframework.boot.context.properties.ConfigurationProperties
import java.math.BigDecimal
import java.time.Duration
import java.time.LocalTime
import java.time.ZoneId

@ConfigurationProperties("fototeka")
data class FototekaProperties(
    val jwt: Jwt,
    val manager: Manager,
    val shop: Shop,
) {
    data class Jwt(val secret: String, val expiresIn: Duration)

    data class Manager(val email: String, val password: String)

    data class Shop(
        val zone: ZoneId,
        val shippingCost: BigDecimal,
        val reservation: Duration,
        val sameDayCutoff: LocalTime,
    )
}
