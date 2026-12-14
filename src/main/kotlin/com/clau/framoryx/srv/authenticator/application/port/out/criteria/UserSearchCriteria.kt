package com.clau.framoryx.srv.authenticator.application.port.out.criteria

import com.clau.framoryx.srv.authenticator.domain.user.UserRole
import com.clau.framoryx.srv.authenticator.domain.user.UserStatus
import com.clau.framoryx.srv.authenticator.domain.user.vo.Email
import com.clau.framoryx.srv.authenticator.domain.user.vo.Phone
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserID
import com.clau.framoryx.srv.authenticator.domain.user.vo.document.Document

data class UserSearchCriteria(
    val ids: Set<UserID> = emptySet(),
    val nameContains: String? = null,
    val email: Email? = null,
    val document: Document? = null,
    val phone: Phone? = null,
    val statuses: Set<UserStatus> = emptySet(),
    val roles: Set<UserRole> = emptySet(),
    val createdAt: InstantRange? = null,
    val updatedAt: InstantRange? = null,
)
