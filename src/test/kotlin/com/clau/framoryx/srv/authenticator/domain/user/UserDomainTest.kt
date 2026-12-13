package com.clau.framoryx.srv.authenticator.domain.user

import com.clau.framoryx.srv.authenticator.domain.user.vo.PasswordHash
import com.clau.framoryx.srv.authenticator.domain.user.vo.Phone
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserName
import com.clau.framoryx.srv.authenticator.support.UserFixtures
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class UserDomainTest {

    @Test
    fun `register creates active user with timestamps`() {
        val user = UserFixtures.aUser()

        assertTrue(user.isActive)
        assertFalse(user.isAdmin)
        assertEquals(UserFixtures.FIXED_NOW, user.createdAt)
        assertEquals(UserFixtures.FIXED_NOW, user.updatedAt)
    }

    @Test
    fun `behaviors change state and touch updatedAt`() {
        val user = UserFixtures.aUser()
        val later = UserFixtures.FIXED_NOW.plusSeconds(60)

        user.rename(UserName.from("Maria Souza"), later)
        user.changePhone(Phone.from("21987654321"), later)
        user.changePassword(PasswordHash.of("{noop}new"), later)
        user.deactivate(later)
        user.changeRole(UserRole.ADMIN, later)

        assertEquals("Maria Souza", user.name.value)
        assertEquals("21987654321", user.phone.value)
        assertEquals("{noop}new", user.passwordHash.value)
        assertFalse(user.isActive)
        assertTrue(user.isAdmin)
        assertEquals(later, user.updatedAt)
        assertEquals(UserFixtures.FIXED_NOW, user.createdAt)
    }

    @Test
    fun `restore keeps identity and equality is by id`() {
        val user = UserFixtures.aUser()
        val restored = UserDomain.restore(
            id = user.id,
            name = user.name,
            email = user.email,
            document = user.document,
            phone = user.phone,
            passwordHash = user.passwordHash,
            status = UserStatus.INACTIVE,
            role = UserRole.ADMIN,
            createdAt = user.createdAt,
            updatedAt = user.updatedAt,
        )

        assertTrue(restored.isAdmin)
        assertEquals(user, restored)
        assertEquals(user.hashCode(), restored.hashCode())
        assertNotEquals(user, UserFixtures.aUser())
        assertFalse(restored.toString().contains(user.email.value))
    }
}
