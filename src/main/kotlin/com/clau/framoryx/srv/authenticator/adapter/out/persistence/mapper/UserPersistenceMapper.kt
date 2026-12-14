package com.clau.framoryx.srv.authenticator.adapter.out.persistence.mapper

import com.clau.framoryx.srv.authenticator.adapter.out.persistence.entity.UserEntity
import com.clau.framoryx.srv.authenticator.adapter.out.persistence.protection.ProtectedField
import com.clau.framoryx.srv.authenticator.adapter.out.persistence.protection.UserDataProtector
import com.clau.framoryx.srv.authenticator.domain.user.UserDomain
import com.clau.framoryx.srv.authenticator.domain.user.UserRole
import com.clau.framoryx.srv.authenticator.domain.user.UserStatus
import com.clau.framoryx.srv.authenticator.domain.user.vo.Email
import com.clau.framoryx.srv.authenticator.domain.user.vo.PasswordHash
import com.clau.framoryx.srv.authenticator.domain.user.vo.Phone
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserID
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserName
import com.clau.framoryx.srv.authenticator.domain.user.vo.document.Document

fun UserDomain.toEntity(protector: UserDataProtector): UserEntity = UserEntity(
    id = id.value,
    name = name.value,
    emailCiphertext = protector.encrypt(ProtectedField.EMAIL, id, email.value),
    emailHash = protector.index(ProtectedField.EMAIL, email.value),
    documentCiphertext = protector.encrypt(ProtectedField.DOCUMENT, id, document.value),
    documentHash = protector.index(ProtectedField.DOCUMENT, document.value),
    phoneCiphertext = protector.encrypt(ProtectedField.PHONE, id, phone.value),
    phoneHash = protector.index(ProtectedField.PHONE, phone.value),
    passwordHash = passwordHash.value,
    status = status.name,
    role = role.name,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun UserEntity.updateFrom(user: UserDomain, protector: UserDataProtector): UserEntity = apply {
    name = user.name.value
    phoneCiphertext = protector.encrypt(ProtectedField.PHONE, user.id, user.phone.value)
    phoneHash = protector.index(ProtectedField.PHONE, user.phone.value)
    passwordHash = user.passwordHash.value
    status = user.status.name
    role = user.role.name
    updatedAt = user.updatedAt
}

fun UserEntity.toDomain(protector: UserDataProtector): UserDomain {
    val userId = UserID.of(id)

    return UserDomain.restore(
        id = userId,
        name = UserName.from(name),
        email = Email.from(protector.decrypt(ProtectedField.EMAIL, userId, emailCiphertext)),
        document = Document.from(protector.decrypt(ProtectedField.DOCUMENT, userId, documentCiphertext)),
        phone = Phone.from(protector.decrypt(ProtectedField.PHONE, userId, phoneCiphertext)),
        passwordHash = PasswordHash.of(passwordHash),
        status = UserStatus.valueOf(status),
        role = UserRole.valueOf(role),
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}
