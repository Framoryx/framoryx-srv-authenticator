package com.clau.framoryx.srv.authenticator.domain.user.vo

import com.clau.framoryx.srv.authenticator.domain.exception.PhoneException

@JvmInline
value class Phone private constructor(val value: String) {
    override fun toString(): String = value.maskKeepingLast(VISIBLE_DIGITS)

    companion object {
        private const val VISIBLE_DIGITS = 4
        private val MOBILE_PHONE_PATTERN = Regex("^[1-9]{2}9[0-9]{8}$")
        private val NON_DIGITS = Regex("\\D")

        fun from(rawValue: String): Phone {
            val digits = rawValue.replace(NON_DIGITS, "")

            if (!MOBILE_PHONE_PATTERN.matches(digits)) {
                throw PhoneException(details = "O telefone informado é inválido. Informe DDD e número com 9 dígitos.")
            }

            return Phone(digits)
        }
    }
}
