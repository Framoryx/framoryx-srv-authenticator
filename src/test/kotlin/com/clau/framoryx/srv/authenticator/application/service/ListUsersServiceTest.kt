package com.clau.framoryx.srv.authenticator.application.service

import com.clau.framoryx.srv.authenticator.application.pagination.SortDirection
import com.clau.framoryx.srv.authenticator.application.port.`in`.query.ListUsersQuery
import com.clau.framoryx.srv.authenticator.application.port.`in`.query.UserSortField
import com.clau.framoryx.srv.authenticator.domain.exception.DocumentException
import com.clau.framoryx.srv.authenticator.domain.exception.InvalidSearchCriteriaException
import com.clau.framoryx.srv.authenticator.domain.user.UserRole
import com.clau.framoryx.srv.authenticator.domain.user.UserStatus
import com.clau.framoryx.srv.authenticator.support.InMemoryUserRepository
import com.clau.framoryx.srv.authenticator.support.UserFixtures
import java.time.Instant
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ListUsersServiceTest {

    private val repository = InMemoryUserRepository()
    private val service = ListUsersService(repository)

    @Test
    fun `converts raw filters into normalized criteria`() {
        val id = UUID.randomUUID()
        val from = Instant.parse("2026-01-01T00:00:00Z")
        val to = Instant.parse("2026-12-31T00:00:00Z")
        repository.save(UserFixtures.aUser())

        val result = service.list(
            ListUsersQuery(
                ids = setOf(id),
                name = "  silva ",
                email = "Maria.Silva@Example.com",
                document = "529.982.247-25",
                phone = "(11) 91234-5678",
                statuses = setOf(UserStatus.ACTIVE),
                roles = setOf(UserRole.ADMIN),
                createdFrom = from,
                createdTo = to,
                updatedFrom = from,
                page = 2,
                size = 10,
                sortBy = UserSortField.NAME,
                direction = SortDirection.ASC,
            ),
        )

        val criteria = requireNotNull(repository.lastCriteria)
        val pageQuery = requireNotNull(repository.lastPageQuery)
        assertEquals(setOf(id), criteria.ids.map { it.value }.toSet())
        assertEquals("silva", criteria.nameContains)
        assertEquals("maria.silva@example.com", criteria.email?.value)
        assertEquals(UserFixtures.VALID_CPF, criteria.document?.value)
        assertEquals(UserFixtures.VALID_PHONE, criteria.phone?.value)
        assertEquals(setOf(UserStatus.ACTIVE), criteria.statuses)
        assertEquals(setOf(UserRole.ADMIN), criteria.roles)
        assertEquals(from, criteria.createdAt?.from)
        assertEquals(to, criteria.createdAt?.to)
        assertNull(criteria.updatedAt?.to)
        assertEquals(UserSortField.NAME, pageQuery.sortBy)
        assertEquals(SortDirection.ASC, pageQuery.direction)
        assertEquals(2, result.page)
        assertEquals(1, result.content.size)
    }

    @Test
    fun `blank filters are ignored`() {
        service.list(ListUsersQuery(name = " ", email = "", document = " ", phone = ""))

        val criteria = requireNotNull(repository.lastCriteria)
        assertNull(criteria.nameContains)
        assertNull(criteria.email)
        assertNull(criteria.document)
        assertNull(criteria.phone)
        assertNull(criteria.createdAt)
        assertTrue(criteria.ids.isEmpty())
    }

    @Test
    fun `rejects invalid criteria`() {
        val later = Instant.parse("2026-12-31T00:00:00Z")
        val earlier = Instant.parse("2026-01-01T00:00:00Z")

        assertFailsWith<InvalidSearchCriteriaException> { service.list(ListUsersQuery(createdFrom = later, createdTo = earlier)) }
        assertFailsWith<InvalidSearchCriteriaException> { service.list(ListUsersQuery(updatedFrom = later, updatedTo = earlier)) }
        assertFailsWith<InvalidSearchCriteriaException> { service.list(ListUsersQuery(page = -1)) }
        assertFailsWith<InvalidSearchCriteriaException> { service.list(ListUsersQuery(size = 0)) }
        assertFailsWith<InvalidSearchCriteriaException> { service.list(ListUsersQuery(size = 101)) }
        assertFailsWith<DocumentException> { service.list(ListUsersQuery(document = "123")) }
    }
}
