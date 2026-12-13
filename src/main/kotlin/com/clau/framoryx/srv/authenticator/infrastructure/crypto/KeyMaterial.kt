package com.clau.framoryx.srv.authenticator.infrastructure.crypto

import java.util.Base64

internal fun String.decodeKey(name: String, minimumBytes: Int): ByteArray {
    val decoded = runCatching { Base64.getDecoder().decode(trim()) }
        .getOrElse { throw DataProtectionException("A chave '$name' não está em Base64 válido.", it) }

    if (decoded.size < minimumBytes) {
        throw DataProtectionException("A chave '$name' deve ter ao menos $minimumBytes bytes.")
    }

    return decoded
}
