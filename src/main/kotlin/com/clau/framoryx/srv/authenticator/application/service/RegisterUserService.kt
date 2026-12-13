package com.clau.framoryx.srv.authenticator.application.service

import com.clau.framoryx.srv.authenticator.application.annotation.UseCase
import com.clau.framoryx.srv.authenticator.application.port.`in`.RegisterUserUseCase
import com.clau.framoryx.srv.authenticator.application.port.`in`.command.RegisterUserCommand
import com.clau.framoryx.srv.authenticator.application.port.out.PasswordHasherPort
import com.clau.framoryx.srv.authenticator.application.port.out.UserRepositoryPort
import com.clau.framoryx.srv.authenticator.domain.exception.UserAlreadyExistsException
import com.clau.framoryx.srv.authenticator.domain.user.UserDomain
import com.clau.framoryx.srv.authenticator.domain.user.vo.Email
import com.clau.framoryx.srv.authenticator.domain.user.vo.Phone
import com.clau.framoryx.srv.authenticator.domain.user.vo.RawPassword
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserName
import com.clau.framoryx.srv.authenticator.domain.user.vo.document.Document
import java.time.Clock
import java.time.Instant

@UseCase
class RegisterUserService(
    private val userRepository: UserRepositoryPort,
    private val passwordHasher: PasswordHasherPort,
    private val clock: Clock,
) : RegisterUserUseCase {

    override fun register(command: RegisterUserCommand): UserDomain {
        val email = Email.from(command.email)
        val document = Document.from(command.document)

        if (userRepository.existsByEmailOrDocument(email, document)) {
            throw UserAlreadyExistsException()
        }

        val user = UserDomain.register(
            name = UserName.from(command.name),
            email = email,
            document = document,
            phone = Phone.from(command.phone),
            passwordHash = passwordHasher.hash(RawPassword.from(command.password)),
            now = Instant.now(clock),
        )

        return userRepository.save(user)
    }
}
