package com.clau.framoryx.srv.authenticator.support

import com.clau.framoryx.srv.authenticator.domain.user.UserDomain
import com.clau.framoryx.srv.authenticator.domain.user.vo.Email
import com.clau.framoryx.srv.authenticator.domain.user.vo.PasswordHash
import com.clau.framoryx.srv.authenticator.domain.user.vo.Phone
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserName
import com.clau.framoryx.srv.authenticator.domain.user.vo.document.Document
import java.time.Instant

object UserFixtures {
    const val VALID_CPF = "52998224725"
    const val VALID_CNPJ = "11222333000181"
    const val VALID_PHONE = "11912345678"
    const val VALID_PASSWORD = "Senha@Forte123"
    val FIXED_NOW: Instant = Instant.parse("2026-12-13T10:00:00Z")

    fun aUser(
        email: String = "maria.silva@example.com",
        document: String = VALID_CPF,
        now: Instant = FIXED_NOW,
    ): UserDomain = UserDomain.register(
        name = UserName.from("Maria Silva"),
        email = Email.from(email),
        document = Document.from(document),
        phone = Phone.from(VALID_PHONE),
        passwordHash = PasswordHash.of("{noop}hash"),
        now = now,
    )
}
