package com.fototeka.user.web.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class RegisterRequest(
    @field:NotBlank @field:Size(max = 100) val firstName: String,
    @field:NotBlank @field:Size(max = 100) val lastName: String,
    @field:NotBlank @field:Email @field:Size(max = 255) val email: String,
    @field:Size(max = 50) val phone: String? = null,
    // BCrypt reads at most 72 bytes.
    @field:Size(min = 8, max = 72) val password: String,
    val newsletterOptIn: Boolean = false,
)

data class LoginRequest(@field:NotBlank val email: String, @field:NotBlank val password: String)

data class ProfileRequest(
    @field:NotBlank @field:Size(max = 100) val firstName: String,
    @field:NotBlank @field:Size(max = 100) val lastName: String,
    @field:Size(max = 50) val phone: String? = null,
    val newsletterOptIn: Boolean,
)

data class SubscribeRequest(@field:NotBlank @field:Email @field:Size(max = 255) val email: String)
