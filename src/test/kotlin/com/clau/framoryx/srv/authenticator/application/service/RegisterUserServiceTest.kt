package com.clau.framoryx.srv.authenticator.application.service

import com.clau.framoryx.srv.authenticator.application.port.`in`.command.RegisterUserCommand
import com.clau.framoryx.srv.authenticator.domain.exception.DocumentException
import com.clau.framoryx.srv.authenticator.domain.exception.PasswordException
import com.clau.framoryx.srv.authenticator.domain.exception.UserAlreadyExistsException
import com.clau.framoryx.srv.authenticator.domain.user.vo.PasswordHash
import com.clau.framoryx.srv.authenticator.support.InMemoryUserRepository
import com.clau.framoryx.srv.authenticator.support.UserFixtures
import java.time.Clock
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class RegisterUserServiceTest {

    private val repository = InMemoryUserRepository()
    private val service = RegisterUserService(
        userRepository = repository,
        passwordHasher = { PasswordHash.of("{test}" + it.value.reversed()) },
        clock = Clock.fixed(UserFixtures.FIXED_NOW, ZoneOffset.UTC),
    )

    private fun command(
        email: String = "maria.silva@example.com",
        document: String = "529.982.247-25",
        password: String = UserFixtures.VALID_PASSWORD,
    ) = RegisterUserCommand(
        name = "Maria Silva",
        email = email,
        document = document,
        phone = "(11) 91234-5678",
        password = password,
    )

    @Test
    fun `registers user with normalized data and hashed password`() {
        val user = service.register(command())

        assertEquals("maria.silva@example.com", user.email.value)
        assertEquals(UserFixtures.VALID_CPF, user.document.value)
        assertEquals("11912345678", user.phone.value)
        assertTrue(user.passwordHash.value.startsWith("{test}"))
        assertEquals(UserFixtures.FIXED_NOW, user.createdAt)
        assertEquals(1, repository.all.size)
    }

    @Test
    fun `rejects duplicated e-mail or document`() {
        service.register(command())

        assertFailsWith<UserAlreadyExistsException> { service.register(command(document = UserFixtures.VALID_CNPJ)) }
        assertFailsWith<UserAlreadyExistsException> { service.register(command(email = "outra@example.com")) }
        assertEquals(1, repository.all.size)
    }

    @Test
    fun `propagates domain validation errors without persisting`() {
        assertFailsWith<DocumentException> { service.register(command(document = "123")) }
        assertFailsWith<PasswordException> { service.register(command(password = "fraca")) }
        assertTrue(repository.all.isEmpty())
    }

    @Test
    fun `command string form does not expose sensitive data`() {
        val text = command().toString()

        assertTrue("maria.silva" !in text && UserFixtures.VALID_PASSWORD !in text && "529" !in text)
    }
}
