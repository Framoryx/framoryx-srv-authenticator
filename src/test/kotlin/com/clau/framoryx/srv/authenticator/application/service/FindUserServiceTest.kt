package com.clau.framoryx.srv.authenticator.application.service

import com.clau.framoryx.srv.authenticator.domain.exception.UserNotFoundException
import com.clau.framoryx.srv.authenticator.domain.user.vo.Email
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserID
import com.clau.framoryx.srv.authenticator.support.InMemoryUserRepository
import com.clau.framoryx.srv.authenticator.support.UserFixtures
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class FindUserServiceTest {

    private val repository = InMemoryUserRepository()
    private val service = FindUserService(repository)

    @Test
    fun `finds existing user by id and e-mail`() {
        val user = repository.save(UserFixtures.aUser())

        assertEquals(user, service.findById(user.id))
        assertEquals(user, service.findByEmail(user.email))
    }

    @Test
    fun `signals absence`() {
        assertFailsWith<UserNotFoundException> { service.findById(UserID.generate()) }
        assertNull(service.findByEmail(Email.from("ninguem@example.com")))
    }
}
