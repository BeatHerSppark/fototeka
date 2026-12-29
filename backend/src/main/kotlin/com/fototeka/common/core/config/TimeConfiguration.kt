package com.fototeka.common.core.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableScheduling
import java.time.Clock

@Configuration
@EnableScheduling
class TimeConfiguration {

    @Bean
    fun clock(): Clock = Clock.systemUTC()
}
