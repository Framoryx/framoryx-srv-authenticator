package com.clau.framoryx.srv.authenticator.application.service

import com.clau.framoryx.srv.authenticator.application.annotation.UseCase
import com.clau.framoryx.srv.authenticator.application.pagination.PageQuery
import com.clau.framoryx.srv.authenticator.application.pagination.PageResult
import com.clau.framoryx.srv.authenticator.application.port.`in`.ListUsersUseCase
import com.clau.framoryx.srv.authenticator.application.port.`in`.query.ListUsersQuery
import com.clau.framoryx.srv.authenticator.application.port.out.UserRepositoryPort
import com.clau.framoryx.srv.authenticator.application.port.out.criteria.InstantRange
import com.clau.framoryx.srv.authenticator.application.port.out.criteria.UserSearchCriteria
import com.clau.framoryx.srv.authenticator.domain.user.UserDomain
import com.clau.framoryx.srv.authenticator.domain.user.vo.Email
import com.clau.framoryx.srv.authenticator.domain.user.vo.Phone
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserID
import com.clau.framoryx.srv.authenticator.domain.user.vo.document.Document

@UseCase
class ListUsersService(
    private val userRepository: UserRepositoryPort,
) : ListUsersUseCase {

    override fun list(query: ListUsersQuery): PageResult<UserDomain> =
        userRepository.search(
            criteria = query.toCriteria(),
            pageQuery = PageQuery.of(query.page, query.size, query.sortBy, query.direction),
        )

    private fun ListUsersQuery.toCriteria(): UserSearchCriteria = UserSearchCriteria(
        ids = ids.mapTo(linkedSetOf(), UserID::of),
        nameContains = name.nullIfBlank()?.trim(),
        email = email.nullIfBlank()?.let(Email::from),
        document = document.nullIfBlank()?.let(Document::from),
        phone = phone.nullIfBlank()?.let(Phone::from),
        statuses = statuses,
        roles = roles,
        createdAt = InstantRange.of(createdFrom, createdTo, "criação"),
        updatedAt = InstantRange.of(updatedFrom, updatedTo, "atualização"),
    )

    private fun String?.nullIfBlank(): String? = this?.takeIf { it.isNotBlank() }
}
