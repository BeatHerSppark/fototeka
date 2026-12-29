package com.fototeka.cart.core.config

import com.fototeka.cart.core.dto.CartOwner
import com.fototeka.common.core.exception.InvalidRequestException
import com.fototeka.user.api.userId
import org.springframework.context.annotation.Configuration
import org.springframework.core.MethodParameter
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import java.util.UUID

/** Lets controllers take a [CartOwner] parameter, read from the cart header and the signed-in user. */
class CartOwnerArgumentResolver : HandlerMethodArgumentResolver {

    override fun supportsParameter(parameter: MethodParameter) = parameter.parameterType == CartOwner::class.java

    override fun resolveArgument(
        parameter: MethodParameter,
        mavContainer: ModelAndViewContainer?,
        webRequest: NativeWebRequest,
        binderFactory: WebDataBinderFactory?,
    ): CartOwner {
        val token = webRequest.getHeader(CART_HEADER)?.let { runCatching { UUID.fromString(it) }.getOrNull() }
            ?: throw InvalidRequestException("The $CART_HEADER header must be a UUID.")
        val jwt = SecurityContextHolder.getContext().authentication?.principal as? Jwt
        return CartOwner(token, jwt?.userId)
    }

    private companion object {
        const val CART_HEADER = "X-Cart-Token"
    }
}

@Configuration
class CartWebConfiguration : WebMvcConfigurer {
    override fun addArgumentResolvers(resolvers: MutableList<HandlerMethodArgumentResolver>) {
        resolvers += CartOwnerArgumentResolver()
    }
}
