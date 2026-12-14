package com.clau.framoryx.srv.authenticator.infrastructure.crypto

import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class HmacBlindIndexerTest {

    private fun indexer(key: ByteArray = ByteArray(32) { 7 }) = HmacBlindIndexer.from(
        CryptoProperties(
            activeKeyId = "v1",
            encryptionKeys = emptyMap(),
            blindIndexKey = Base64.getEncoder().encodeToString(key),
        ),
    )

    @Test
    fun `is deterministic and scoped by context`() {
        val indexer = indexer()

        val first = indexer.compute("maria@example.com", "users.email")

        assertEquals(64, first.length)
        assertEquals(first, indexer.compute("maria@example.com", "users.email"))
        assertNotEquals(first, indexer.compute("maria@example.com", "users.document"))
        assertNotEquals(first, indexer(ByteArray(32) { 8 }).compute("maria@example.com", "users.email"))
    }

    @Test
    fun `rejects short keys`() {
        assertFailsWith<DataProtectionException> { indexer(ByteArray(16)) }
    }
}
