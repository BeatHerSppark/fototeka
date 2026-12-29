package com.fototeka.user.core.domain

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "subscribers", schema = "access")
class Subscriber(
    val email: String,
    val name: String?,
    val source: String,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val subscriberId: Long = 0

    val subscribedAt: Instant = Instant.now()

    var active: Boolean = true
}
