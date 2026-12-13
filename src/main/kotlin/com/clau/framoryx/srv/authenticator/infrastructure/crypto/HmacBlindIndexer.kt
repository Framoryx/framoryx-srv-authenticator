package com.clau.framoryx.srv.authenticator.infrastructure.crypto

import java.util.HexFormat
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

class HmacBlindIndexer private constructor(
    private val key: SecretKey,
) : BlindIndexer {

    override fun compute(value: String, context: String): String {
        val mac = Mac.getInstance(ALGORITHM).apply { init(key) }
        val digest = mac.doFinal("$context$CONTEXT_SEPARATOR$value".toByteArray(Charsets.UTF_8))

        return HexFormat.of().formatHex(digest)
    }

    companion object {
        private const val ALGORITHM = "HmacSHA256"
        private const val MINIMUM_KEY_BYTES = 32
        private const val CONTEXT_SEPARATOR = '|'

        fun from(properties: CryptoProperties): HmacBlindIndexer =
            HmacBlindIndexer(
                SecretKeySpec(properties.blindIndexKey.decodeKey("blind-index-key", MINIMUM_KEY_BYTES), ALGORITHM),
            )
    }
}
