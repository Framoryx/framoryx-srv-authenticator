package com.clau.framoryx.srv.authenticator.domain.user.vo

import com.clau.framoryx.srv.authenticator.domain.exception.PasswordException
import com.clau.framoryx.srv.authenticator.support.UserFixtures
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PasswordTest {

    @Test
    fun `accepts strong password and hides it in string form`() {
        val password = RawPassword.from(UserFixtures.VALID_PASSWORD)

        assertEquals(UserFixtures.VALID_PASSWORD, password.value)
        assertEquals("********", password.toString())
    }

    @ParameterizedTest
    @ValueSource(strings = ["Ab1@", "semmaiuscula1@", "SEMMINUSCULA1@", "SemNumero@@", "SemEspecial123"])
    fun `rejects weak passwords`(rawValue: String) {
        assertFailsWith<PasswordException> { RawPassword.from(rawValue) }
    }

    @Test
    fun `rejects passwords above bcrypt byte limit`() {
        assertFailsWith<PasswordException> { RawPassword.from("Aa1@" + "ç".repeat(35)) }
    }

    @Test
    fun `password hash rejects blank and hides value`() {
        assertFailsWith<PasswordException> { PasswordHash.of(" ") }
        assertEquals("[PROTECTED]", PasswordHash.of("{bcrypt}x").toString())
    }
}
