package com.clau.framoryx.srv.authenticator.infrastructure.crypto

interface DataCipher {
    fun encrypt(plaintext: String, context: String): String

    fun decrypt(ciphertext: String, context: String): String
}
