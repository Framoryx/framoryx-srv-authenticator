package com.clau.framoryx.srv.authenticator.domain.exception

abstract class DomainException(
    val code: String,
    val details: String,
    cause: Throwable? = null,
) : RuntimeException(details, cause)