package com.fototeka.user.api

import com.fototeka.user.core.service.UserService
import com.fototeka.user.web.extensions.toDto
import com.fototeka.user.web.extensions.toResponse
import com.fototeka.user.web.request.LoginRequest
import com.fototeka.user.web.request.RegisterRequest
import com.fototeka.user.web.response.AuthResponse
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(private val userService: UserService) {

    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): AuthResponse =
        userService.register(request.toDto()).toResponse()

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): AuthResponse =
        userService.login(request.email, request.password).toResponse()
}
