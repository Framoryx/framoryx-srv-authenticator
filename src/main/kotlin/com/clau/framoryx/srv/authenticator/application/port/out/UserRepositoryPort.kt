package com.clau.framoryx.srv.authenticator.application.port.out

import com.clau.framoryx.srv.authenticator.application.pagination.PageQuery
import com.clau.framoryx.srv.authenticator.application.pagination.PageResult
import com.clau.framoryx.srv.authenticator.application.port.`in`.query.UserSortField
import com.clau.framoryx.srv.authenticator.application.port.out.criteria.UserSearchCriteria
import com.clau.framoryx.srv.authenticator.domain.user.UserDomain
import com.clau.framoryx.srv.authenticator.domain.user.vo.Email
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserID
import com.clau.framoryx.srv.authenticator.domain.user.vo.document.Document

interface UserRepositoryPort {
    fun save(user: UserDomain): UserDomain

    fun findById(id: UserID): UserDomain?

    fun findByEmail(email: Email): UserDomain?

    fun existsByEmailOrDocument(email: Email, document: Document): Boolean

    fun search(criteria: UserSearchCriteria, pageQuery: PageQuery<UserSortField>): PageResult<UserDomain>
}
