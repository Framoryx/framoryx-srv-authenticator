package com.clau.framoryx.srv.authenticator.domain.user.vo

import com.clau.framoryx.srv.authenticator.domain.exception.PasswordException

@JvmInline
value class RawPassword private constructor(val value: String) {
    override fun toString(): String = MASK

    companion object {
        private const val MASK = "********"
        private const val MIN_LENGTH = 8
        private const val MAX_BYTES = 72

        fun from(rawValue: String): RawPassword {
            if (rawValue.length < MIN_LENGTH || rawValue.toByteArray().size > MAX_BYTES) {
                throw PasswordException(
                    details = "A senha deve ter no mínimo $MIN_LENGTH caracteres e no máximo $MAX_BYTES bytes.",
                )
            }

            if (!rawValue.satisfiesComplexity()) {
                throw PasswordException(
                    details = "A senha deve conter letra maiúscula, letra minúscula, número e caractere especial.",
                )
            }

            return RawPassword(rawValue)
        }

        private fun String.satisfiesComplexity(): Boolean =
            any { it.isUpperCase() } &&
                any { it.isLowerCase() } &&
                any { it.isDigit() } &&
                any { !it.isLetterOrDigit() && !it.isWhitespace() }
    }
}
