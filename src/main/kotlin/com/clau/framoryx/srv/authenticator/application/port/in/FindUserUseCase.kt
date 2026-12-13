package com.clau.framoryx.srv.authenticator.application.port.`in`

import com.clau.framoryx.srv.authenticator.domain.user.UserDomain
import com.clau.framoryx.srv.authenticator.domain.user.vo.Email
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserID

interface FindUserUseCase {
    fun findById(id: UserID): UserDomain

    fun findByEmail(email: Email): UserDomain?
}
