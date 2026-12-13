package com.clau.framoryx.srv.authenticator.domain.user.vo

import com.clau.framoryx.srv.authenticator.domain.exception.EmailException
import java.util.Locale

@JvmInline
value class Email private constructor(val value: String) {
    override fun toString(): String = value.maskEmail()

    companion object {
        private const val MAX_LENGTH = 254
        private val EMAIL_PATTERN = Regex("^[a-z0-9._%+-]+@[a-z0-9-]+(\\.[a-z0-9-]+)*\\.[a-z]{2,}$")

        fun from(rawValue: String): Email {
            val normalizedValue = rawValue.trim().lowercase(Locale.ROOT)

            if (normalizedValue.length > MAX_LENGTH || !EMAIL_PATTERN.matches(normalizedValue)) {
                throw EmailException(details = "O e-mail informado é inválido.")
            }

            return Email(normalizedValue)
        }
    }
}
