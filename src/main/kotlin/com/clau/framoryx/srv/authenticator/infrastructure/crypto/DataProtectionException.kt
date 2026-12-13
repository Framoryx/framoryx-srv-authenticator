package com.clau.framoryx.srv.authenticator.infrastructure.crypto

class DataProtectionException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
