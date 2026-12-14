package com.clau.framoryx.srv.authenticator.domain.user.vo.document

import com.clau.framoryx.srv.authenticator.domain.exception.DocumentException
import com.clau.framoryx.srv.authenticator.domain.user.vo.maskKeepingLast
import java.util.Locale

@JvmInline
value class Document private constructor(
    val value: String,
) {
    override fun toString(): String = value.maskKeepingLast(VISIBLE_CHARACTERS)

    companion object {
        private const val VISIBLE_CHARACTERS = 2
        private val FORMATTING_CHARACTERS = Regex("[.\\-/\\s]")

        fun from(rawValue: String): Document {
            val normalizedValue = rawValue
                .replace(FORMATTING_CHARACTERS, "")
                .uppercase(Locale.ROOT)

            if (!normalizedValue.isValidDocument()) {
                throw DocumentException(
                    details = "O documento informado é inválido.",
                )
            }

            return Document(normalizedValue)
        }
    }
}
