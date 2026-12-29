package com.fototeka.common.core.exception

/** Business errors with a message that is safe to show to the customer. */
sealed class FototekaException(message: String) : RuntimeException(message)

class NotFoundException(message: String) : FototekaException(message)

class ConflictException(message: String) : FototekaException(message)

class InvalidRequestException(message: String) : FototekaException(message)

class UnauthorizedException(message: String) : FototekaException(message)
