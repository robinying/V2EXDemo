package com.hgj.jetpackmvvm.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BooleanExtensionTest {

    @Test
    fun `then returns value only when condition is true`() {
        assertEquals("yes", true.then("yes"))
        assertNull(false.then("yes"))
    }

    @Test
    fun `then returns default when condition is false`() {
        assertEquals("value", true.then("value", "fallback"))
        assertEquals("fallback", false.then("value", "fallback"))
    }

    @Test
    fun `then selects the matching lambda`() {
        assertEquals("a", true.then({ "a" }, { "b" }))
        assertEquals("b", false.then({ "a" }, { "b" }))
    }

    @Test
    fun `reified then returns nullable lambda result`() {
        assertEquals("x", true.then { "x" })
        assertNull(false.then { "x" })
    }
}
