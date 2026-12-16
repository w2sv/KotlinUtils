package com.w2sv.kotlinutils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ListKtTest {

    @Test
    fun `copy should return a new list with updates applied`() {
        val original = listOf(1, 2, 3)
        val updated = original.copy {
            add(4)
            removeAt(0)
        }

        // Ensure the updated list is correct
        assertEquals(listOf(2, 3, 4), updated)

        // Ensure the original list is not modified
        assertEquals(listOf(1, 2, 3), original)
    }

    @Test
    fun `copy should return an identical list if no update is applied`() {
        val original = listOf("a", "b", "c")
        val updated = original.copy {
            // no changes
        }

        // Should be equal in content
        assertEquals(original, updated)

        // But not the same reference
        assertTrue(original !== updated)
    }
}
