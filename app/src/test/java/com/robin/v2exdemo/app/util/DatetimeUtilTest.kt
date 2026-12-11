package com.robin.v2exdemo.app.util

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.TimeZone

class DatetimeUtilTest {

    private lateinit var originalTimeZone: TimeZone

    @Before
    fun setUp() {
        originalTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(originalTimeZone)
    }

    @Test
    fun `formatDate returns empty string for null date`() {
        assertEquals("", DatetimeUtil.formatDate(null, DatetimeUtil.DATE_PATTERN))
    }

    @Test
    fun `formatDate formats timestamp in UTC`() {
        assertEquals(
            "1970-01-01",
            DatetimeUtil.formatDate(0L, DatetimeUtil.DATE_PATTERN)
        )
        assertEquals(
            "2023-11-14 22:13",
            DatetimeUtil.formatDate(1_700_000_000_000L, DatetimeUtil.DATE_PATTERN_MM)
        )
    }

    @Test
    fun `formatDate parses valid date string`() {
        val date = DatetimeUtil.formatDate("yyyy-MM-dd", "2024-01-02")
        assertEquals("2024-01-02", DatetimeUtil.formatDate(date, "yyyy-MM-dd"))
    }

    @Test
    fun `formatDate falls back to current day for invalid date string`() {
        val before = System.currentTimeMillis()
        val date = DatetimeUtil.formatDate("yyyy-MM-dd", "not-a-date")
        val after = System.currentTimeMillis()

        assertTrue(date.time <= after)
        assertTrue(after - date.time < 24 * 60 * 60 * 1000L)
        assertTrue(before - date.time < 24 * 60 * 60 * 1000L)
    }

    @Test
    fun `stampToDate converts seconds string`() {
        assertEquals(1_700_000_000_000L, DatetimeUtil.stampToDate("1700000000000").time)
    }
}
