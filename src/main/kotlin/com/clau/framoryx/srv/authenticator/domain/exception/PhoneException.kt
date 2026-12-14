package com.clau.framoryx.srv.authenticator.domain.exception

class PhoneException(
    details: String,
    cause: Throwable? = null,
) : DomainException(
    code = "PHONE_ERROR",
    details = details,
    cause = cause,
)
