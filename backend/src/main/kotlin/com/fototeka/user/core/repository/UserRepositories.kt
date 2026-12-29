package com.fototeka.user.core.repository

import com.fototeka.user.core.domain.Subscriber
import com.fototeka.user.core.domain.User
import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository : JpaRepository<User, Long> {
    fun findByEmail(email: String): User?
    fun existsByEmail(email: String): Boolean
}

interface SubscriberRepository : JpaRepository<Subscriber, Long> {
    fun findByEmail(email: String): Subscriber?
}
