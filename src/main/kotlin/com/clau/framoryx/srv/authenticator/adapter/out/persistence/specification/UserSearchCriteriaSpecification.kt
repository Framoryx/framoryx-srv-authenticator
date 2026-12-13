package com.clau.framoryx.srv.authenticator.adapter.out.persistence.specification

import com.clau.framoryx.srv.authenticator.adapter.out.persistence.entity.UserEntity
import com.clau.framoryx.srv.authenticator.adapter.out.persistence.protection.ProtectedField
import com.clau.framoryx.srv.authenticator.adapter.out.persistence.protection.UserDataProtector
import com.clau.framoryx.srv.authenticator.application.port.out.criteria.UserSearchCriteria
import org.springframework.data.jpa.domain.Specification

fun UserSearchCriteria.toSpecification(protector: UserDataProtector): Specification<UserEntity> =
    Specification.allOf(
        listOfNotNull(
            ids.takeIf { it.isNotEmpty() }?.let { ids -> UserSpecifications.idIn(ids.map { it.value }) },
            nameContains?.let(UserSpecifications::nameContains),
            email?.let { UserSpecifications.attributeEquals(UserEntity.EMAIL_HASH, protector.index(ProtectedField.EMAIL, it.value)) },
            document?.let {
                UserSpecifications.attributeEquals(UserEntity.DOCUMENT_HASH, protector.index(ProtectedField.DOCUMENT, it.value))
            },
            phone?.let { UserSpecifications.attributeEquals(UserEntity.PHONE_HASH, protector.index(ProtectedField.PHONE, it.value)) },
            statuses.takeIf { it.isNotEmpty() }?.let { values ->
                UserSpecifications.attributeIn(UserEntity.STATUS, values.map { it.name })
            },
            roles.takeIf { it.isNotEmpty() }?.let { values -> UserSpecifications.attributeIn(UserEntity.ROLE, values.map { it.name }) },
            createdAt?.let { UserSpecifications.instantWithin(UserEntity.CREATED_AT, it) },
            updatedAt?.let { UserSpecifications.instantWithin(UserEntity.UPDATED_AT, it) },
        ),
    )
