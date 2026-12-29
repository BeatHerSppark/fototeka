package com.fototeka.cart.web.request

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min

data class AddCartItemRequest(
    val articleId: Long,
    @field:Min(1) @field:Max(20) val quantity: Int = 1,
    val isUpsell: Boolean = false,
)

data class UpdateCartItemRequest(@field:Min(1) @field:Max(20) val quantity: Int)
