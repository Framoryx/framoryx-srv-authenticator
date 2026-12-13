package com.clau.framoryx.srv.authenticator.domain.exception

class EmailException(
    details: String,
    cause: Throwable? = null,
) : DomainException(
    code = "EMAIL_ERROR",
    details = details,
    cause = cause,
)
