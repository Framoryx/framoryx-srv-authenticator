package com.clau.framoryx.srv.authenticator.domain.user

import com.clau.framoryx.srv.authenticator.domain.user.vo.Email
import com.clau.framoryx.srv.authenticator.domain.user.vo.PasswordHash
import com.clau.framoryx.srv.authenticator.domain.user.vo.Phone
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserID
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserName
import com.clau.framoryx.srv.authenticator.domain.user.vo.document.Document
import java.time.Instant

class UserDomain private constructor(
    val id: UserID,
    name: UserName,
    val email: Email,
    val document: Document,
    phone: Phone,
    passwordHash: PasswordHash,
    status: UserStatus,
    role: UserRole,
    val createdAt: Instant,
    updatedAt: Instant,
) {
    var name: UserName = name
        private set

    var phone: Phone = phone
        private set

    var passwordHash: PasswordHash = passwordHash
        private set

    var status: UserStatus = status
        private set

    var role: UserRole = role
        private set

    var updatedAt: Instant = updatedAt
        private set

    val isActive: Boolean
        get() = status == UserStatus.ACTIVE

    val isAdmin: Boolean
        get() = role == UserRole.ADMIN

    fun rename(newName: UserName, now: Instant) {
        name = newName
        touch(now)
    }

    fun changePhone(newPhone: Phone, now: Instant) {
        phone = newPhone
        touch(now)
    }

    fun changePassword(newPasswordHash: PasswordHash, now: Instant) {
        passwordHash = newPasswordHash
        touch(now)
    }

    fun deactivate(now: Instant) {
        status = UserStatus.INACTIVE
        touch(now)
    }

    fun changeRole(newRole: UserRole, now: Instant) {
        role = newRole
        touch(now)
    }

    private fun touch(now: Instant) {
        updatedAt = now
    }

    override fun equals(other: Any?): Boolean = other is UserDomain && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "UserDomain(id=$id, status=$status, role=$role)"

    companion object {
        fun register(
            name: UserName,
            email: Email,
            document: Document,
            phone: Phone,
            passwordHash: PasswordHash,
            now: Instant,
        ): UserDomain = UserDomain(
            id = UserID.generate(),
            name = name,
            email = email,
            document = document,
            phone = phone,
            passwordHash = passwordHash,
            status = UserStatus.ACTIVE,
            role = UserRole.USER,
            createdAt = now,
            updatedAt = now,
        )

        fun restore(
            id: UserID,
            name: UserName,
            email: Email,
            document: Document,
            phone: Phone,
            passwordHash: PasswordHash,
            status: UserStatus,
            role: UserRole,
            createdAt: Instant,
            updatedAt: Instant,
        ): UserDomain = UserDomain(
            id = id,
            name = name,
            email = email,
            document = document,
            phone = phone,
            passwordHash = passwordHash,
            status = status,
            role = role,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
    }
}
