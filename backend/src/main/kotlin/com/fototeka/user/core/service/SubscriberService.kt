package com.fototeka.user.core.service

import com.fototeka.user.core.domain.Subscriber
import com.fototeka.user.core.repository.SubscriberRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class SubscriberService(private val subscriberRepository: SubscriberRepository) {

    @Transactional
    fun subscribe(email: String, name: String?, source: String) {
        val normalized = email.normalizedEmail()
        val existing = subscriberRepository.findByEmail(normalized)
        if (existing != null) existing.active = true
        else subscriberRepository.save(Subscriber(normalized, name, source))
    }

    @Transactional
    fun unsubscribe(email: String) {
        subscriberRepository.findByEmail(email.normalizedEmail())?.active = false
    }
}
