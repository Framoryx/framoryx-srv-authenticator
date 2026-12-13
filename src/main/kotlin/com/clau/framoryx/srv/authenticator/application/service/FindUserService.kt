package com.clau.framoryx.srv.authenticator.application.service

import com.clau.framoryx.srv.authenticator.application.annotation.UseCase
import com.clau.framoryx.srv.authenticator.application.port.`in`.FindUserUseCase
import com.clau.framoryx.srv.authenticator.application.port.out.UserRepositoryPort
import com.clau.framoryx.srv.authenticator.domain.exception.UserNotFoundException
import com.clau.framoryx.srv.authenticator.domain.user.UserDomain
import com.clau.framoryx.srv.authenticator.domain.user.vo.Email
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserID

@UseCase
class FindUserService(
    private val userRepository: UserRepositoryPort,
) : FindUserUseCase {

    override fun findById(id: UserID): UserDomain =
        userRepository.findById(id) ?: throw UserNotFoundException()

    override fun findByEmail(email: Email): UserDomain? =
        userRepository.findByEmail(email)
}
