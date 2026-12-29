package com.fototeka.user.web.response

import com.fototeka.user.core.domain.UserRole

data class UserResponse(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String?,
    val role: UserRole,
    val newsletterOptIn: Boolean,
)

data class AuthResponse(val token: String, val user: UserResponse)
