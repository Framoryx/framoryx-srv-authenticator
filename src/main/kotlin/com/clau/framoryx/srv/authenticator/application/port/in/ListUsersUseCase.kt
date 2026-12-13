package com.clau.framoryx.srv.authenticator.application.port.`in`

import com.clau.framoryx.srv.authenticator.application.pagination.PageResult
import com.clau.framoryx.srv.authenticator.application.port.`in`.query.ListUsersQuery
import com.clau.framoryx.srv.authenticator.domain.user.UserDomain

fun interface ListUsersUseCase {
    fun list(query: ListUsersQuery): PageResult<UserDomain>
}
