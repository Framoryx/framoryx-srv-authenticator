package com.clau.framoryx.srv.authenticator.domain.user.vo

import java.util.UUID

@JvmInline
value class UserID private constructor(val value: UUID) {
    override fun toString(): String = value.toString()

    companion object {
        fun of(id: String): UserID {
            return UserID(UUID.fromString(id))
        }

        fun of(id: UUID): UserID {
            return UserID(id)
        }

        fun generate(): UserID {
            return UserID(UUID.randomUUID())
        }
    }
}
