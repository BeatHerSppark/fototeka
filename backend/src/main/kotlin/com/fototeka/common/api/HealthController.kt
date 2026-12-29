package com.fototeka.common.api

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/** Does not touch the database, so health checks do not keep the serverless database awake. */
@RestController
@RequestMapping("/api/health")
class HealthController {

    @GetMapping
    fun check(): Map<String, String> = mapOf("status" to "UP")
}
