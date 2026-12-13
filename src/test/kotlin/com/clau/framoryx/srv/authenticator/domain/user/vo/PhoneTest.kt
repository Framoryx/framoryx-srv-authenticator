package com.clau.framoryx.srv.authenticator.domain.user.vo

import com.clau.framoryx.srv.authenticator.domain.exception.PhoneException
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PhoneTest {

    @Test
    fun `keeps only digits`() {
        assertEquals("11912345678", Phone.from("(11) 91234-5678").value)
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "1191234567", "119123456789", "01912345678", "11812345678", "abcdefghijk"])
    fun `rejects invalid phones`(rawValue: String) {
        assertFailsWith<PhoneException> { Phone.from(rawValue) }
    }

    @Test
    fun `masks all but last digits when converted to string`() {
        assertEquals("*******5678", Phone.from("11912345678").toString())
    }
}
