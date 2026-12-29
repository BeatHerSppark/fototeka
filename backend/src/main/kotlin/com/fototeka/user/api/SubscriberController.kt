package com.fototeka.user.api

import com.fototeka.user.core.service.SubscriberService
import com.fototeka.user.web.request.SubscribeRequest
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/subscribers")
class SubscriberController(private val subscriberService: SubscriberService) {

    @PostMapping
    fun subscribe(@Valid @RequestBody request: SubscribeRequest) =
        subscriberService.subscribe(request.email, name = null, source = "FOOTER")
}
