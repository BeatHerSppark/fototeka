package com.fototeka.user.core.domain

import jakarta.persistence.*
import java.time.Instant

/** Customers and managers share one table; `role` tells them apart. */
@Entity
@Table(name = "users", schema = "access")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role")
abstract class User(
    var firstName: String,
    var lastName: String,
    val email: String,
    var phone: String?,
    var passwordHash: String?,
    var newsletterOptIn: Boolean,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val userId: Long = 0

    val googleId: String? = null

    val createdAt: Instant = Instant.now()

    val fullName: String get() = "$firstName $lastName"

    abstract val role: UserRole
}

enum class UserRole { CUSTOMER, MANAGER }

@Entity
@DiscriminatorValue("CUSTOMER")
class Customer(firstName: String, lastName: String, email: String, phone: String?, passwordHash: String?, newsletterOptIn: Boolean) :
    User(firstName, lastName, email, phone, passwordHash, newsletterOptIn) {
    override val role: UserRole get() = UserRole.CUSTOMER
}

@Entity
@DiscriminatorValue("MANAGER")
class Manager(firstName: String, lastName: String, email: String, passwordHash: String?) :
    User(firstName, lastName, email, phone = null, passwordHash, newsletterOptIn = false) {
    override val role: UserRole get() = UserRole.MANAGER
}
