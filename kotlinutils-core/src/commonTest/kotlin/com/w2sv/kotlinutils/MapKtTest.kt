package com.w2sv.kotlinutils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MapKtTest {

    @Test
    fun keysWhere() {
        val map = mapOf(1 to true, 2 to false, 3 to false)
        assertEquals(listOf(2, 3), map.keysWhere { !it })
    }

    @Test
    fun keysWhereToSet() {
        val map = mapOf(1 to true, 2 to false, 3 to false)
        assertEquals(setOf(2, 3), map.keysWhereToSet { !it })
    }

    @Test
    fun copy() {
        val original = mapOf("A" to 1, "B" to 2)
        val copied = original.copy { this["C"] = 3 }
        assertEquals(mapOf("A" to 1, "B" to 2, "C" to 3), copied)
        assertEquals(mapOf("A" to 1, "B" to 2), original) // Ensure original is unchanged
    }

    @Test
    fun update() {
        assertEquals(
            mapOf("A" to 11, "B" to 2),
            mutableMapOf("A" to 1, "B" to 2).update("A") { it + 10 }
        )
    }

    @Test
    fun `update non-existent key throws exception`() {
        assertFailsWith<NoSuchElementException> {
            mutableMapOf("A" to 1).update("B") { it + 10 }
        }
    }

    @Test
    fun `updateOrPut should update existing non-null value`() {
        val map = mutableMapOf("a" to 1, "b" to 2)
        val result = map.updateOrPut("a", transform = { it + 10 }, defaultValue = { 0 })

        assertEquals(mapOf("a" to 11, "b" to 2), result)
    }

    @Test
    fun `updateOrPut should insert value if key is not present`() {
        val map = mutableMapOf("x" to 100)
        val result = map.updateOrPut("y", transform = { it + 1 }, defaultValue = { 42 })

        assertEquals(mapOf("x" to 100, "y" to 42), result)
    }

    @Test
    fun `updateOrPut should insert value if key is present but null`() {
        val map = mutableMapOf<String, Int?>("k" to null)
        val result = map.updateOrPut("k", transform = { it!! + 5 }, defaultValue = { 99 })

        assertEquals(mapOf("k" to 99), result)
    }

    @Test
    fun `updateOrPut stores a null transformation result`() {
        val map = mutableMapOf<String, Int?>("key" to 1)
        map.updateOrPut("key", transform = { null }, defaultValue = { error("unexpected default") })
        assertEquals(mapOf<String, Int?>("key" to null), map)
    }
}
