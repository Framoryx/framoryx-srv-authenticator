package com.clau.framoryx.srv.authenticator.domain.user.vo

import com.clau.framoryx.srv.authenticator.domain.exception.UserNameException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class UserNameTest {

    @Test
    fun `collapses internal spaces and trims`() {
        assertEquals("Maria da Silva", UserName.from("  Maria   da Silva ").value)
    }

    @Test
    fun `rejects too short or too long names`() {
        assertFailsWith<UserNameException> { UserName.from(" a ") }
        assertFailsWith<UserNameException> { UserName.from("a".repeat(121)) }
    }
}
