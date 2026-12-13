package com.clau.framoryx.srv.authenticator.domain.exception

class DocumentException(
    details: String,
    cause: Throwable? = null,
) : DomainException(
    code = "DOCUMENT_ERROR",
    details = details,
    cause = cause,
)