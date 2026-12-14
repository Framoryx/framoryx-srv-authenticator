package com.clau.framoryx.srv.authenticator.adapter.out.security

import com.clau.framoryx.srv.authenticator.application.port.out.PasswordHasherPort
import com.clau.framoryx.srv.authenticator.domain.user.vo.PasswordHash
import com.clau.framoryx.srv.authenticator.domain.user.vo.RawPassword
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component

@Component
class PasswordHasherAdapter(
    private val passwordEncoder: PasswordEncoder,
) : PasswordHasherPort {

    override fun hash(password: RawPassword): PasswordHash =
        PasswordHash.of(requireNotNull(passwordEncoder.encode(password.value)))
}
