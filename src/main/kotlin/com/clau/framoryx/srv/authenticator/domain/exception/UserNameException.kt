package com.clau.framoryx.srv.authenticator.domain.exception

class UserNameException(
    details: String,
    cause: Throwable? = null,
) : DomainException(
    code = "USER_NAME_ERROR",
    details = details,
    cause = cause,
)
