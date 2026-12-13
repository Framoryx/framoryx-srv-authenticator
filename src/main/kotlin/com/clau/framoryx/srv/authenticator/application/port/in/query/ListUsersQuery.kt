package com.clau.framoryx.srv.authenticator.application.port.`in`.query

import com.clau.framoryx.srv.authenticator.application.pagination.SortDirection
import com.clau.framoryx.srv.authenticator.domain.user.UserRole
import com.clau.framoryx.srv.authenticator.domain.user.UserStatus
import java.time.Instant
import java.util.UUID

data class ListUsersQuery(
    val ids: Set<UUID> = emptySet(),
    val name: String? = null,
    val email: String? = null,
    val document: String? = null,
    val phone: String? = null,
    val statuses: Set<UserStatus> = emptySet(),
    val roles: Set<UserRole> = emptySet(),
    val createdFrom: Instant? = null,
    val createdTo: Instant? = null,
    val updatedFrom: Instant? = null,
    val updatedTo: Instant? = null,
    val page: Int = 0,
    val size: Int = 20,
    val sortBy: UserSortField = UserSortField.CREATED_AT,
    val direction: SortDirection = SortDirection.DESC,
) {
    override fun toString(): String =
        "ListUsersQuery(statuses=$statuses, roles=$roles, page=$page, size=$size, sortBy=$sortBy, direction=$direction)"
}
