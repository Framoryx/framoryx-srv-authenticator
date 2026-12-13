package com.clau.framoryx.srv.authenticator.infrastructure.crypto

import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class AesGcmDataCipherTest {

    private val firstKey = Base64.getEncoder().encodeToString(ByteArray(32) { 1 })
    private val secondKey = Base64.getEncoder().encodeToString(ByteArray(32) { 2 })
    private val blindKey = Base64.getEncoder().encodeToString(ByteArray(32) { 3 })

    private fun cipher(activeKeyId: String = "v1", keys: Map<String, String> = mapOf("v1" to firstKey)) =
        AesGcmDataCipher.from(CryptoProperties(activeKeyId, keys, blindKey))

    @Test
    fun `encrypts with random iv and decrypts back`() {
        val cipher = cipher()

        val first = cipher.encrypt("52998224725", "users.document:1")
        val second = cipher.encrypt("52998224725", "users.document:1")

        assertNotEquals(first, second)
        assertTrue(first.startsWith("v1:"))
        assertFalse(first.contains("52998224725"))
        assertEquals("52998224725", cipher.decrypt(first, "users.document:1"))
    }

    @Test
    fun `fails when context differs`() {
        val cipher = cipher()
        val encrypted = cipher.encrypt("valor", "users.email:1")

        assertFailsWith<DataProtectionException> { cipher.decrypt(encrypted, "users.email:2") }
    }

    @Test
    fun `fails when ciphertext is tampered or malformed`() {
        val cipher = cipher()
        val encrypted = cipher.encrypt("valor", "ctx")
        val tampered = encrypted.dropLast(2) + if (encrypted.endsWith("AA")) "BB" else "AA"

        assertFailsWith<DataProtectionException> { cipher.decrypt(tampered, "ctx") }
        assertFailsWith<DataProtectionException> { cipher.decrypt("v1:%%%", "ctx") }
        assertFailsWith<DataProtectionException> { cipher.decrypt("v1:AAAA", "ctx") }
        assertFailsWith<DataProtectionException> { cipher.decrypt("unknown:AAAA", "ctx") }
    }

    @Test
    fun `decrypts values from previous key after rotation`() {
        val encryptedWithOldKey = cipher().encrypt("valor", "ctx")
        val rotated = cipher(activeKeyId = "v2", keys = mapOf("v1" to firstKey, "v2" to secondKey))

        assertEquals("valor", rotated.decrypt(encryptedWithOldKey, "ctx"))
        assertTrue(rotated.encrypt("valor", "ctx").startsWith("v2:"))
    }

    @Test
    fun `rejects invalid configuration`() {
        assertFailsWith<DataProtectionException> { cipher(activeKeyId = "v9") }
        assertFailsWith<DataProtectionException> { cipher(keys = mapOf("v1" to "não-base64")) }
        assertFailsWith<DataProtectionException> {
            cipher(keys = mapOf("v1" to Base64.getEncoder().encodeToString(ByteArray(16))))
        }
        assertFailsWith<DataProtectionException> {
            cipher(keys = mapOf("v1" to Base64.getEncoder().encodeToString(ByteArray(48))))
        }
        assertFailsWith<DataProtectionException> { cipher(activeKeyId = "v:1", keys = mapOf("v:1" to firstKey)) }
    }
}
