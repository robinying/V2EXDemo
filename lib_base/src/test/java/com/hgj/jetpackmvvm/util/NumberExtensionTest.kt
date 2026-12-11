package com.hgj.jetpackmvvm.util

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.util.Locale

class NumberExtensionTest {

    private lateinit var originalLocale: Locale

    @Before
    fun setUp() {
        originalLocale = Locale.getDefault()
        Locale.setDefault(Locale.US)
    }

    @After
    fun tearDown() {
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `formatNumber floors to two decimals by default`() {
        assertEquals("1.23", 1.239.formatNumber())
    }

    @Test
    fun `formatNumber keeps single decimal digit`() {
        assertEquals("2.8", 2.8.formatNumber())
    }

    @Test
    fun `formatNumber supports grouping separators`() {
        assertEquals("1,234.56", 1234.567.formatNumber(addComma = true))
    }

    @Test
    fun `string formatNumber parses decimal text`() {
        assertEquals("1,234.56", "1234.567".formatNumber(addComma = true))
    }

    @Test
    fun `string formatNumber returns zero for invalid text`() {
        assertEquals("0", "abc".formatNumber())
    }

    @Test
    fun `toIntWithNull parses numbers and falls back to default`() {
        assertEquals(42, "42".toIntWithNull())
        assertEquals(0, "abc".toIntWithNull())
        assertEquals(-1, null.toIntWithNull(-1))
    }

    @Test
    fun `toFloatWithNull parses numbers and falls back to default`() {
        assertEquals(3.5f, "3.5".toFloatWithNull(), 0.0001f)
        assertEquals(1f, "abc".toFloatWithNull(1f), 0.0001f)
    }

    @Test
    fun `toDoubleWithNull parses numbers and falls back to default`() {
        assertEquals(2.25, "2.25".toDoubleWithNull(), 0.0001)
        assertEquals(0.0, null.toDoubleWithNull(), 0.0001)
    }

    @Test
    fun `toBigDecimalWithNull parses decimal and falls back to zero`() {
        assertEquals(BigDecimal("1.5"), "1.5".toBigDecimalWithNull())
        assertEquals(BigDecimal.ZERO, "abc".toBigDecimalWithNull())
    }
}
