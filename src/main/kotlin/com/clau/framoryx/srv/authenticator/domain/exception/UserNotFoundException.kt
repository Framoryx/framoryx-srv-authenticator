package com.clau.framoryx.srv.authenticator.domain.exception

class UserNotFoundException : DomainException(
    code = "USER_NOT_FOUND",
    details = "Usuário não encontrado.",
)
