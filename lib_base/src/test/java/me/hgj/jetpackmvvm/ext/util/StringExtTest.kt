package me.hgj.jetpackmvvm.ext.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StringExtTest {

    @Test
    fun `isPhone accepts mobile numbers`() {
        assertTrue("13800138000".isPhone())
        assertTrue("013800138000".isPhone())
    }

    @Test
    fun `isPhone rejects invalid numbers`() {
        assertFalse("12345".isPhone())
        assertFalse("23800138000".isPhone())
        assertFalse((null as String?).isPhone())
    }

    @Test
    fun `isEmail accepts valid addresses`() {
        assertTrue("test.user+tag@example.com".isEmail())
        assertTrue("user@sub.example.cn".isEmail())
    }

    @Test
    fun `isEmail rejects invalid addresses`() {
        assertFalse("test@".isEmail())
        assertFalse("@example.com".isEmail())
        assertFalse("plain-text".isEmail())
        assertFalse((null as String?).isEmail())
    }

    @Test
    fun `isTel accepts landline and service numbers`() {
        assertTrue("010-12345678".isTel())
        assertTrue("4001234567".isTel())
        assertFalse("12345".isTel())
    }

    @Test
    fun `toJson serializes objects`() {
        val json = mapOf("name" to "v2ex", "count" to 2).toJson()
        assertTrue(json.contains("\"name\":\"v2ex\""))
        assertTrue(json.contains("\"count\":2"))
    }
}
