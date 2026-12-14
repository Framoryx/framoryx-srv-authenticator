package com.clau.framoryx.srv.authenticator.adapter.out.persistence.repository

import com.clau.framoryx.srv.authenticator.adapter.out.persistence.entity.UserEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import java.util.UUID

interface UserJpaRepository :
    JpaRepository<UserEntity, UUID>,
    JpaSpecificationExecutor<UserEntity> {

    fun findByEmailHash(emailHash: String): UserEntity?

    fun existsByEmailHashOrDocumentHash(emailHash: String, documentHash: String): Boolean
}
