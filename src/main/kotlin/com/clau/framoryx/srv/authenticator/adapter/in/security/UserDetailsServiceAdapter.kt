package com.clau.framoryx.srv.authenticator.adapter.`in`.security

import com.clau.framoryx.srv.authenticator.application.port.`in`.FindUserUseCase
import com.clau.framoryx.srv.authenticator.domain.exception.EmailException
import com.clau.framoryx.srv.authenticator.domain.user.vo.Email
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Component

@Component
class UserDetailsServiceAdapter(
    private val findUserUseCase: FindUserUseCase,
) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {
        val email = try {
            Email.from(username)
        } catch (exception: EmailException) {
            throw UsernameNotFoundException(INVALID_CREDENTIALS, exception)
        }

        val user = findUserUseCase.findByEmail(email) ?: throw UsernameNotFoundException(INVALID_CREDENTIALS)

        return AuthenticatedUser.from(user)
    }

    companion object {
        private const val INVALID_CREDENTIALS = "Credenciais inválidas."
    }
}
