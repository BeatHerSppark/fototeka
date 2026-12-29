package com.fototeka.user.core.service

import com.fototeka.common.core.config.FototekaProperties
import com.fototeka.user.core.domain.User
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.stereotype.Service
import java.time.Clock

@Service
class TokenService(
    private val jwtEncoder: JwtEncoder,
    private val properties: FototekaProperties,
    private val clock: Clock,
) {
    fun issue(user: User): String {
        val now = clock.instant()
        val claims = JwtClaimsSet.builder()
            .subject(user.userId.toString())
            .claim(ROLE_CLAIM, user.role.name)
            .issuedAt(now)
            .expiresAt(now + properties.jwt.expiresIn)
            .build()
        val header = JwsHeader.with(MacAlgorithm.HS256).build()
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).tokenValue
    }

    companion object {
        const val ROLE_CLAIM = "role"
    }
}
