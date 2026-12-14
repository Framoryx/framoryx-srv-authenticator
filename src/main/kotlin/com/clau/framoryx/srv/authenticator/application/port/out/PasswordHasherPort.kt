package com.clau.framoryx.srv.authenticator.application.port.out

import com.clau.framoryx.srv.authenticator.domain.user.vo.PasswordHash
import com.clau.framoryx.srv.authenticator.domain.user.vo.RawPassword

fun interface PasswordHasherPort {
    fun hash(password: RawPassword): PasswordHash
}
