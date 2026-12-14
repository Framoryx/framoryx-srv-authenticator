package com.clau.framoryx.srv.authenticator.application.port.out.criteria

import com.clau.framoryx.srv.authenticator.domain.exception.InvalidSearchCriteriaException
import java.time.Instant

data class InstantRange private constructor(
    val from: Instant?,
    val to: Instant?,
) {
    companion object {
        fun of(from: Instant?, to: Instant?, label: String): InstantRange? {
            if (from == null && to == null) return null

            if (from != null && to != null && from.isAfter(to)) {
                throw InvalidSearchCriteriaException("O início do intervalo de $label deve ser anterior ou igual ao fim.")
            }

            return InstantRange(from, to)
        }
    }
}
