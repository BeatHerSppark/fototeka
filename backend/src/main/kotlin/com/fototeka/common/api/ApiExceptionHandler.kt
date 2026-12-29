package com.fototeka.common.api

import com.fototeka.common.core.exception.ConflictException
import com.fototeka.common.core.exception.FototekaException
import com.fototeka.common.core.exception.InvalidRequestException
import com.fototeka.common.core.exception.NotFoundException
import com.fototeka.common.core.exception.UnauthorizedException
import com.fototeka.common.web.response.ErrorResponse
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler
    fun handle(exception: FototekaException): ResponseEntity<ErrorResponse> {
        val status = when (exception) {
            is NotFoundException -> HttpStatus.NOT_FOUND
            is ConflictException -> HttpStatus.CONFLICT
            is InvalidRequestException -> HttpStatus.BAD_REQUEST
            is UnauthorizedException -> HttpStatus.UNAUTHORIZED
        }
        return ResponseEntity.status(status).body(ErrorResponse(exception.message.orEmpty()))
    }

    @ExceptionHandler
    fun handle(exception: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val message = exception.bindingResult.fieldErrors.joinToString("; ") { "${it.field}: ${it.defaultMessage}" }
        return ResponseEntity.badRequest().body(ErrorResponse(message))
    }

    /** Two requests raced for the same unique value; the database let only one through. */
    @ExceptionHandler
    fun handle(exception: DataIntegrityViolationException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse("This was changed in the meantime. Please try again."))
}
