package com.clau.framoryx.srv.authenticator.domain.user.vo

import com.clau.framoryx.srv.authenticator.domain.exception.UserNameException

@JvmInline
value class UserName private constructor(val value: String) {
    companion object {
        private const val MIN_LENGTH = 2
        private const val MAX_LENGTH = 120
        private val MULTIPLE_SPACES = Regex("\\s+")

        fun from(rawValue: String): UserName {
            val normalizedValue = rawValue.trim().replace(MULTIPLE_SPACES, " ")

            if (normalizedValue.length !in MIN_LENGTH..MAX_LENGTH) {
                throw UserNameException(
                    details = "O nome deve ter entre $MIN_LENGTH e $MAX_LENGTH caracteres.",
                )
            }

            return UserName(normalizedValue)
        }
    }
}
