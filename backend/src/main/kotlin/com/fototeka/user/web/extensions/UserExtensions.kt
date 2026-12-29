package com.fototeka.user.web.extensions

import com.fototeka.user.core.domain.User
import com.fototeka.user.core.dto.AuthenticatedUser
import com.fototeka.user.core.dto.ProfileDto
import com.fototeka.user.core.dto.RegistrationDto
import com.fototeka.user.web.request.ProfileRequest
import com.fototeka.user.web.request.RegisterRequest
import com.fototeka.user.web.response.AuthResponse
import com.fototeka.user.web.response.UserResponse

fun User.toResponse() = UserResponse(
    id = userId,
    firstName = firstName,
    lastName = lastName,
    email = email,
    phone = phone,
    role = role,
    newsletterOptIn = newsletterOptIn,
)

fun AuthenticatedUser.toResponse() = AuthResponse(token, user.toResponse())

fun RegisterRequest.toDto() = RegistrationDto(firstName, lastName, email, phone, password, newsletterOptIn)

fun ProfileRequest.toDto() = ProfileDto(firstName, lastName, phone, newsletterOptIn)
