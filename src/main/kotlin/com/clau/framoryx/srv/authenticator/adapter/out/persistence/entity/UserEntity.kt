package com.clau.framoryx.srv.authenticator.adapter.out.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "users")
class UserEntity(
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    var id: UUID,

    @Column(name = "name", nullable = false, length = 120)
    var name: String,

    @Column(name = "email_ciphertext", nullable = false, length = 512)
    var emailCiphertext: String,

    @Column(name = "email_hash", nullable = false, unique = true, length = 64)
    var emailHash: String,

    @Column(name = "document_ciphertext", nullable = false, length = 512)
    var documentCiphertext: String,

    @Column(name = "document_hash", nullable = false, unique = true, length = 64)
    var documentHash: String,

    @Column(name = "phone_ciphertext", nullable = false, length = 512)
    var phoneCiphertext: String,

    @Column(name = "phone_hash", nullable = false, length = 64)
    var phoneHash: String,

    @Column(name = "password_hash", nullable = false, length = 255)
    var passwordHash: String,

    @Column(name = "status", nullable = false, length = 20)
    var status: String,

    @Column(name = "role", nullable = false, length = 20)
    var role: String,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant,

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant,

    @Version
    @Column(name = "version", nullable = false)
    var version: Long? = null,
) {
    override fun equals(other: Any?): Boolean = other is UserEntity && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "UserEntity(id=$id, status=$status, role=$role)"

    companion object {
        const val ID = "id"
        const val NAME = "name"
        const val EMAIL_HASH = "emailHash"
        const val DOCUMENT_HASH = "documentHash"
        const val PHONE_HASH = "phoneHash"
        const val STATUS = "status"
        const val ROLE = "role"
        const val CREATED_AT = "createdAt"
        const val UPDATED_AT = "updatedAt"
    }
}
