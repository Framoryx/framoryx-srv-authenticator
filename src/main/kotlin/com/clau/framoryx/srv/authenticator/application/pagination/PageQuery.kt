package com.clau.framoryx.srv.authenticator.application.pagination

import com.clau.framoryx.srv.authenticator.domain.exception.InvalidSearchCriteriaException

data class PageQuery<S : Enum<S>> private constructor(
    val page: Int,
    val size: Int,
    val sortBy: S,
    val direction: SortDirection,
) {
    companion object {
        const val MAX_SIZE = 100

        fun <S : Enum<S>> of(page: Int, size: Int, sortBy: S, direction: SortDirection): PageQuery<S> {
            if (page < 0) {
                throw InvalidSearchCriteriaException("A página deve ser maior ou igual a zero.")
            }

            if (size !in 1..MAX_SIZE) {
                throw InvalidSearchCriteriaException("O tamanho da página deve estar entre 1 e $MAX_SIZE.")
            }

            return PageQuery(page, size, sortBy, direction)
        }
    }
}
