package com.clau.framoryx.srv.authenticator.adapter.out.persistence

import com.clau.framoryx.srv.authenticator.adapter.out.persistence.mapper.toDomain
import com.clau.framoryx.srv.authenticator.adapter.out.persistence.mapper.toPageable
import com.clau.framoryx.srv.authenticator.adapter.out.persistence.specification.toSpecification
import com.clau.framoryx.srv.authenticator.adapter.out.persistence.mapper.toEntity
import com.clau.framoryx.srv.authenticator.adapter.out.persistence.mapper.updateFrom
import com.clau.framoryx.srv.authenticator.adapter.out.persistence.protection.ProtectedField
import com.clau.framoryx.srv.authenticator.adapter.out.persistence.protection.UserDataProtector
import com.clau.framoryx.srv.authenticator.adapter.out.persistence.repository.UserJpaRepository
import com.clau.framoryx.srv.authenticator.application.pagination.PageQuery
import com.clau.framoryx.srv.authenticator.application.pagination.PageResult
import com.clau.framoryx.srv.authenticator.application.port.`in`.query.UserSortField
import com.clau.framoryx.srv.authenticator.application.port.out.UserRepositoryPort
import com.clau.framoryx.srv.authenticator.application.port.out.criteria.UserSearchCriteria
import com.clau.framoryx.srv.authenticator.domain.exception.UserAlreadyExistsException
import com.clau.framoryx.srv.authenticator.domain.user.UserDomain
import com.clau.framoryx.srv.authenticator.domain.user.vo.Email
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserID
import com.clau.framoryx.srv.authenticator.domain.user.vo.document.Document
import org.hibernate.exception.ConstraintViolationException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class UserPersistenceAdapter(
    private val userJpaRepository: UserJpaRepository,
    private val protector: UserDataProtector,
) : UserRepositoryPort {

    override fun save(user: UserDomain): UserDomain {
        val entity = userJpaRepository.findByIdOrNull(user.id.value)
            ?.updateFrom(user, protector)
            ?: user.toEntity(protector)

        return try {
            userJpaRepository.saveAndFlush(entity).toDomain(protector)
        } catch (exception: DataIntegrityViolationException) {
            if (exception.isUniqueIdentityViolation()) throw UserAlreadyExistsException(exception)
            throw exception
        }
    }

    private fun DataIntegrityViolationException.isUniqueIdentityViolation(): Boolean {
        val constraintName = (cause as? ConstraintViolationException)?.constraintName.orEmpty()

        return UNIQUE_IDENTITY_CONSTRAINTS.any { constraintName.contains(it, ignoreCase = true) }
    }

    @Transactional(readOnly = true)
    override fun findById(id: UserID): UserDomain? =
        userJpaRepository.findByIdOrNull(id.value)?.toDomain(protector)

    @Transactional(readOnly = true)
    override fun findByEmail(email: Email): UserDomain? =
        userJpaRepository.findByEmailHash(protector.index(ProtectedField.EMAIL, email.value))
            ?.toDomain(protector)

    @Transactional(readOnly = true)
    override fun existsByEmailOrDocument(email: Email, document: Document): Boolean =
        userJpaRepository.existsByEmailHashOrDocumentHash(
            emailHash = protector.index(ProtectedField.EMAIL, email.value),
            documentHash = protector.index(ProtectedField.DOCUMENT, document.value),
        )

    @Transactional(readOnly = true)
    override fun search(criteria: UserSearchCriteria, pageQuery: PageQuery<UserSortField>): PageResult<UserDomain> {
        val page = userJpaRepository.findAll(criteria.toSpecification(protector), pageQuery.toPageable())

        return PageResult(
            content = page.content.map { it.toDomain(protector) },
            page = pageQuery.page,
            size = pageQuery.size,
            totalElements = page.totalElements,
        )
    }

    companion object {
        private val UNIQUE_IDENTITY_CONSTRAINTS = setOf("uk_users_email_hash", "uk_users_document_hash")
    }
}
