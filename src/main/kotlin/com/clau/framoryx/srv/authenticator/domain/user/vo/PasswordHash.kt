package com.clau.framoryx.srv.authenticator.domain.user.vo

import com.clau.framoryx.srv.authenticator.domain.exception.PasswordException

@JvmInline
value class PasswordHash private constructor(val value: String) {
    override fun toString(): String = "[PROTECTED]"

    companion object {
        fun of(hashedValue: String): PasswordHash {
            if (hashedValue.isBlank()) {
                throw PasswordException(details = "O hash da senha não pode ser vazio.")
            }

            return PasswordHash(hashedValue)
        }
    }
}
