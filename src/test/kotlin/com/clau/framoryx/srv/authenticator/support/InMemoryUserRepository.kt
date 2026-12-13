package com.clau.framoryx.srv.authenticator.support

import com.clau.framoryx.srv.authenticator.application.pagination.PageQuery
import com.clau.framoryx.srv.authenticator.application.pagination.PageResult
import com.clau.framoryx.srv.authenticator.application.port.`in`.query.UserSortField
import com.clau.framoryx.srv.authenticator.application.port.out.UserRepositoryPort
import com.clau.framoryx.srv.authenticator.application.port.out.criteria.UserSearchCriteria
import com.clau.framoryx.srv.authenticator.domain.user.UserDomain
import com.clau.framoryx.srv.authenticator.domain.user.vo.Email
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserID
import com.clau.framoryx.srv.authenticator.domain.user.vo.document.Document

class InMemoryUserRepository : UserRepositoryPort {
    private val users = linkedMapOf<UserID, UserDomain>()

    val all: Collection<UserDomain>
        get() = users.values

    override fun save(user: UserDomain): UserDomain = user.also { users[it.id] = it }

    override fun findById(id: UserID): UserDomain? = users[id]

    override fun findByEmail(email: Email): UserDomain? = users.values.firstOrNull { it.email == email }

    override fun existsByEmailOrDocument(email: Email, document: Document): Boolean =
        users.values.any { it.email == email || it.document == document }

    var lastCriteria: UserSearchCriteria? = null
        private set

    var lastPageQuery: PageQuery<UserSortField>? = null
        private set

    override fun search(criteria: UserSearchCriteria, pageQuery: PageQuery<UserSortField>): PageResult<UserDomain> {
        lastCriteria = criteria
        lastPageQuery = pageQuery

        return PageResult(users.values.toList(), pageQuery.page, pageQuery.size, users.size.toLong())
    }
}
