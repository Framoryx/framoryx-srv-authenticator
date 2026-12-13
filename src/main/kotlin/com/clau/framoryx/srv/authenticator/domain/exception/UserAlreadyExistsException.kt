package com.clau.framoryx.srv.authenticator.domain.exception

class UserAlreadyExistsException(
    cause: Throwable? = null,
) : DomainException(
    code = "USER_ALREADY_EXISTS",
    details = "Já existe um usuário cadastrado com os dados informados.",
    cause = cause,
)
