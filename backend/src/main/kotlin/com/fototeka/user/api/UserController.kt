package com.fototeka.user.api

import com.fototeka.user.core.service.UserService
import com.fototeka.user.web.extensions.toDto
import com.fototeka.user.web.extensions.toResponse
import com.fototeka.user.web.request.ProfileRequest
import com.fototeka.user.web.response.UserResponse
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users")
class UserController(private val userService: UserService) {

    @GetMapping("/me")
    fun findMe(@AuthenticationPrincipal jwt: Jwt): UserResponse = userService.findById(jwt.userId).toResponse()

    @PutMapping("/me")
    fun updateMe(@AuthenticationPrincipal jwt: Jwt, @Valid @RequestBody request: ProfileRequest): UserResponse =
        userService.updateProfile(jwt.userId, request.toDto()).toResponse()
}

val Jwt.userId: Long get() = subject.toLong()
