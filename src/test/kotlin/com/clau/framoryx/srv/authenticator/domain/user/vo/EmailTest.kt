package com.clau.framoryx.srv.authenticator.domain.user.vo

import com.clau.framoryx.srv.authenticator.domain.exception.EmailException
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class EmailTest {

    @Test
    fun `normalizes case and surrounding spaces`() {
        assertEquals("maria.silva@example.com", Email.from("  Maria.Silva@Example.COM ").value)
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "maria", "maria@", "@example.com", "maria@example", "maria silva@example.com"])
    fun `rejects invalid e-mails`(rawValue: String) {
        assertFailsWith<EmailException> { Email.from(rawValue) }
    }

    @Test
    fun `rejects e-mails longer than the limit`() {
        assertFailsWith<EmailException> { Email.from("a".repeat(250) + "@example.com") }
    }

    @Test
    fun `masks value when converted to string`() {
        val masked = Email.from("maria.silva@example.com").toString()

        assertEquals("m***@example.com", masked)
        assertFalse(masked.contains("silva"))
    }
}
