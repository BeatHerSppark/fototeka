package com.fototeka

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.testcontainers.postgresql.PostgreSQLContainer
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

/** Runs the whole application against a real PostgreSQL with all migrations. */
@SpringBootTest(properties = ["fototeka.manager.email=manager@fototeka.test", "fototeka.manager.password=test-password"])
@AutoConfigureMockMvc
@Import(TestInfrastructure::class)
annotation class IntegrationTest

@TestConfiguration(proxyBeanMethods = false)
class TestInfrastructure {
    @Bean
    @ServiceConnection
    fun postgres() = PostgreSQLContainer("postgres:17-alpine")

    @Bean
    @Primary
    fun testClock() = TestClock()
}

/** Real time, plus whatever the test skipped ahead. */
class TestClock : Clock() {
    private var offset = Duration.ZERO

    fun advance(duration: Duration) {
        offset += duration
    }

    override fun instant(): Instant = Instant.now() + offset
    override fun getZone(): ZoneId = ZoneOffset.UTC
    override fun withZone(zone: ZoneId): Clock = this
}
