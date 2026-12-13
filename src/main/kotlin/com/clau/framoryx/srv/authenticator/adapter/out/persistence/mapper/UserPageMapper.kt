package com.clau.framoryx.srv.authenticator.adapter.out.persistence.mapper

import com.clau.framoryx.srv.authenticator.adapter.out.persistence.entity.UserEntity
import com.clau.framoryx.srv.authenticator.application.pagination.PageQuery
import com.clau.framoryx.srv.authenticator.application.pagination.SortDirection
import com.clau.framoryx.srv.authenticator.application.port.`in`.query.UserSortField
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort

fun PageQuery<UserSortField>.toPageable(): Pageable {
    val sortDirection = direction.toSpringDirection()

    return PageRequest.of(
        page,
        size,
        Sort.by(sortDirection, sortBy.toAttribute()).and(Sort.by(sortDirection, UserEntity.ID)),
    )
}

private fun SortDirection.toSpringDirection(): Sort.Direction = when (this) {
    SortDirection.ASC -> Sort.Direction.ASC
    SortDirection.DESC -> Sort.Direction.DESC
}

private fun UserSortField.toAttribute(): String = when (this) {
    UserSortField.NAME -> UserEntity.NAME
    UserSortField.STATUS -> UserEntity.STATUS
    UserSortField.ROLE -> UserEntity.ROLE
    UserSortField.CREATED_AT -> UserEntity.CREATED_AT
    UserSortField.UPDATED_AT -> UserEntity.UPDATED_AT
}
