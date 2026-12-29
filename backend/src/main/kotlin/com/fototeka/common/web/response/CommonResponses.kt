package com.fototeka.common.web.response

import org.springframework.data.domain.Page

data class ErrorResponse(val message: String)

data class PageResponse<T>(
    val items: List<T>,
    val page: Int,
    val totalPages: Int,
    val totalItems: Long,
)

fun <T : Any, R> Page<T>.toResponse(transform: (T) -> R) = PageResponse(
    items = content.map(transform),
    page = number,
    totalPages = totalPages,
    totalItems = totalElements,
)
