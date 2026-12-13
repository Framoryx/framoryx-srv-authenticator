package com.clau.framoryx.srv.authenticator.application.port.`in`

import com.clau.framoryx.srv.authenticator.application.port.`in`.command.RegisterUserCommand
import com.clau.framoryx.srv.authenticator.domain.user.UserDomain

fun interface RegisterUserUseCase {
    fun register(command: RegisterUserCommand): UserDomain
}
