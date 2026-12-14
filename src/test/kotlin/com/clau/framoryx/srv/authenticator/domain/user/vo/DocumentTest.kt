package com.clau.framoryx.srv.authenticator.domain.user.vo

import com.clau.framoryx.srv.authenticator.domain.exception.DocumentException
import com.clau.framoryx.srv.authenticator.domain.user.vo.document.Document
import com.clau.framoryx.srv.authenticator.support.UserFixtures
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DocumentTest {

    @ParameterizedTest
    @ValueSource(strings = ["529.982.247-25", "52998224725", " 52998224725 "])
    fun `accepts valid cpf with or without formatting`(rawValue: String) {
        assertEquals(UserFixtures.VALID_CPF, Document.from(rawValue).value)
    }

    @Test
    fun `accepts valid cnpj with formatting`() {
        assertEquals(UserFixtures.VALID_CNPJ, Document.from("11.222.333/0001-81").value)
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "11111111111", "52998224726", "11222333000180", "123"])
    fun `rejects invalid documents`(rawValue: String) {
        assertFailsWith<DocumentException> { Document.from(rawValue) }
    }

    @Test
    fun `masks value when converted to string`() {
        assertEquals("*********25", Document.from(UserFixtures.VALID_CPF).toString())
    }
}
