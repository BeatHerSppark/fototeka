package com.fototeka.user.core.service

import com.fototeka.common.core.exception.ConflictException
import com.fototeka.common.core.exception.NotFoundException
import com.fototeka.common.core.exception.UnauthorizedException
import com.fototeka.user.core.domain.Customer
import com.fototeka.user.core.domain.User
import com.fototeka.user.core.dto.AuthenticatedUser
import com.fototeka.user.core.dto.ProfileDto
import com.fototeka.user.core.dto.RegistrationDto
import com.fototeka.user.core.repository.UserRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val userRepository: UserRepository,
    private val subscriberService: SubscriberService,
    private val passwordEncoder: PasswordEncoder,
    private val tokenService: TokenService,
) {
    /** Compared against when the e-mail is unknown, so both failures take equally long. */
    private val unknownUserHash = passwordEncoder.encode("unknown-user")

    @Transactional
    fun register(registration: RegistrationDto): AuthenticatedUser {
        val email = registration.email.normalizedEmail()
        if (userRepository.existsByEmail(email)) throw ConflictException("An account with this e-mail already exists.")
        val user = userRepository.save(
            Customer(
                firstName = registration.firstName.trim(),
                lastName = registration.lastName.trim(),
                email = email,
                phone = registration.phone,
                passwordHash = passwordEncoder.encode(registration.password),
                newsletterOptIn = registration.newsletterOptIn,
            )
        )
        if (registration.newsletterOptIn) subscriberService.subscribe(email, user.fullName, "REGISTRATION")
        return AuthenticatedUser(user, tokenService.issue(user))
    }

    @Transactional(readOnly = true)
    fun login(email: String, password: String): AuthenticatedUser {
        val user = userRepository.findByEmail(email.normalizedEmail())
        val matches = passwordEncoder.matches(password, user?.passwordHash ?: unknownUserHash)
        if (user == null || !matches) throw UnauthorizedException("Wrong e-mail or password.")
        return AuthenticatedUser(user, tokenService.issue(user))
    }

    @Transactional(readOnly = true)
    fun findById(userId: Long): User =
        userRepository.findByIdOrNull(userId) ?: throw NotFoundException("Account not found.")

    @Transactional
    fun updateProfile(userId: Long, profile: ProfileDto): User {
        val user = findById(userId)
        user.firstName = profile.firstName.trim()
        user.lastName = profile.lastName.trim()
        user.phone = profile.phone
        if (user.newsletterOptIn != profile.newsletterOptIn) {
            user.newsletterOptIn = profile.newsletterOptIn
            if (profile.newsletterOptIn) subscriberService.subscribe(user.email, user.fullName, "PROFILE")
            else subscriberService.unsubscribe(user.email)
        }
        return user
    }
}

internal fun String.normalizedEmail() = trim().lowercase()
