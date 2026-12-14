package com.clau.framoryx.srv.authenticator.domain.exception

class PasswordException(
    details: String,
    cause: Throwable? = null,
) : DomainException(
    code = "PASSWORD_ERROR",
    details = details,
    cause = cause,
)
