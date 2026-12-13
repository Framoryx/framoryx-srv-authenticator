package com.clau.framoryx.srv.authenticator.adapter.`in`.rest.handler

import com.clau.framoryx.srv.authenticator.domain.exception.DomainException
import com.clau.framoryx.srv.authenticator.domain.exception.UserAlreadyExistsException
import com.clau.framoryx.srv.authenticator.domain.exception.UserNotFoundException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.security.access.AccessDeniedException
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class RestExceptionHandler : ResponseEntityExceptionHandler() {

    @ExceptionHandler(DomainException::class)
    fun handleDomainException(exception: DomainException): ProblemDetail =
        problemOf(exception.httpStatus(), exception.details).apply {
            setProperty(CODE_PROPERTY, exception.code)
        }

    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDenied(exception: AccessDeniedException): ProblemDetail =
        problemOf(HttpStatus.FORBIDDEN, "Acesso negado.").apply {
            setProperty(CODE_PROPERTY, "ACCESS_DENIED")
        }

    @ExceptionHandler(Exception::class)
    fun handleUnexpectedException(exception: Exception): ProblemDetail {
        log.error("Erro inesperado ao processar a requisição.", exception)

        return problemOf(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno. Tente novamente mais tarde.").apply {
            setProperty(CODE_PROPERTY, "INTERNAL_ERROR")
        }
    }

    override fun handleMethodArgumentNotValid(
        exception: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        val problem = problemOf(HttpStatus.BAD_REQUEST, "A requisição possui campos inválidos.").apply {
            setProperty(CODE_PROPERTY, "VALIDATION_ERROR")
            setProperty(
                ERRORS_PROPERTY,
                exception.bindingResult.fieldErrors.map { it.toViolation() },
            )
        }

        return handleExceptionInternal(exception, problem, headers, status, request)
    }

    private fun FieldError.toViolation(): FieldViolation = FieldViolation(
        field = field,
        message = if (isBindingFailure) INVALID_VALUE_MESSAGE else defaultMessage.orEmpty(),
    )

    private fun DomainException.httpStatus(): HttpStatus = when (this) {
        is UserAlreadyExistsException -> HttpStatus.CONFLICT
        is UserNotFoundException -> HttpStatus.NOT_FOUND
        else -> HttpStatus.BAD_REQUEST
    }

    private fun problemOf(status: HttpStatus, detail: String): ProblemDetail =
        ProblemDetail.forStatusAndDetail(status, detail)

    data class FieldViolation(val field: String, val message: String)

    companion object {
        private const val CODE_PROPERTY = "code"
        private const val ERRORS_PROPERTY = "errors"
        private const val INVALID_VALUE_MESSAGE = "Valor inválido."
        private val log = LoggerFactory.getLogger(RestExceptionHandler::class.java)
    }
}
