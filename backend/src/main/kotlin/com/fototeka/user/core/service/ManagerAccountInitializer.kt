package com.fototeka.user.core.service

import com.fototeka.common.core.config.FototekaProperties
import com.fototeka.user.core.domain.Manager
import com.fototeka.user.core.repository.UserRepository
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component

/** Creates the manager account from the environment, so no password is ever committed. */
@Component
class ManagerAccountInitializer(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val properties: FototekaProperties,
) : ApplicationRunner {

    override fun run(args: ApplicationArguments) {
        val (email, password) = properties.manager
        if (email.isBlank() || password.isBlank() || userRepository.existsByEmail(email.normalizedEmail())) return
        userRepository.save(Manager("Store", "Manager", email.normalizedEmail(), passwordEncoder.encode(password)))
    }
}
