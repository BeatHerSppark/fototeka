package com.fototeka.user.core.dto

import com.fototeka.user.core.domain.User

data class RegistrationDto(
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String?,
    val password: String,
    val newsletterOptIn: Boolean,
)

data class ProfileDto(val firstName: String, val lastName: String, val phone: String?, val newsletterOptIn: Boolean)

data class AuthenticatedUser(val user: User, val token: String)
