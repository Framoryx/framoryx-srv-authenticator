package com.clau.framoryx.srv.authenticator.adapter.out.persistence.protection

import com.clau.framoryx.srv.authenticator.domain.user.vo.UserID
import com.clau.framoryx.srv.authenticator.infrastructure.crypto.BlindIndexer
import com.clau.framoryx.srv.authenticator.infrastructure.crypto.DataCipher
import org.springframework.stereotype.Component

@Component
class UserDataProtector(
    private val dataCipher: DataCipher,
    private val blindIndexer: BlindIndexer,
) {
    fun encrypt(field: ProtectedField, owner: UserID, plaintext: String): String =
        dataCipher.encrypt(plaintext, field.encryptionContext(owner))

    fun decrypt(field: ProtectedField, owner: UserID, ciphertext: String): String =
        dataCipher.decrypt(ciphertext, field.encryptionContext(owner))

    fun index(field: ProtectedField, value: String): String =
        blindIndexer.compute(value, field.indexContext())

    private fun ProtectedField.encryptionContext(owner: UserID): String = "$TABLE.$column:$owner"

    private fun ProtectedField.indexContext(): String = "$TABLE.$column"

    companion object {
        private const val TABLE = "users"
    }
}
