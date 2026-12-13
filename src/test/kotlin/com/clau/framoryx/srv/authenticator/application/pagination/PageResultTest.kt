package com.clau.framoryx.srv.authenticator.application.pagination

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PageResultTest {

    @Test
    fun `computes pages and maps content`() {
        val page = PageResult(listOf(1, 2), page = 0, size = 2, totalElements = 5)

        assertEquals(3, page.totalPages)
        assertTrue(page.hasNext)
        assertEquals(listOf("1", "2"), page.map { it.toString() }.content)
        assertFalse(PageResult(listOf(5), page = 2, size = 2, totalElements = 5).hasNext)
        assertEquals(0, PageResult(emptyList<Int>(), 0, 20, 0).totalPages)
    }
}
