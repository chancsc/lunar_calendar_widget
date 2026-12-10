package com.skyblue.simplecalendar

import org.junit.Assert.assertEquals
import org.junit.Test

/** Pure lunar formatting (spec v0.4) — no Android APIs, runs on the JVM. */
class LunarDateTest {
    @Test
    fun `lunar days 1 to 10 use 初`() {
        assertEquals("初一", formatLunarDay(1))
        assertEquals("初五", formatLunarDay(5))
        assertEquals("初十", formatLunarDay(10))
    }

    @Test
    fun `lunar days 11 to 19 use 十`() {
        assertEquals("十一", formatLunarDay(11))
        assertEquals("十五", formatLunarDay(15))
        assertEquals("十九", formatLunarDay(19))
    }

    @Test
    fun `lunar day 20 is 二十 and 21 to 29 use 廿`() {
        assertEquals("二十", formatLunarDay(20))
        assertEquals("廿一", formatLunarDay(21))
        assertEquals("廿九", formatLunarDay(29))
    }

    @Test
    fun `lunar day 30 is 三十`() {
        assertEquals("三十", formatLunarDay(30))
    }

    @Test
    fun `month line shows 大 for 30 days and 小 for 29`() {
        assertEquals("十二月小", formatLunarMonth(12, false, 29))
        assertEquals("一月大", formatLunarMonth(1, false, 30))
    }

    @Test
    fun `leap month is prefixed with 闰`() {
        assertEquals("闰六月大", formatLunarMonth(6, true, 30))
    }

    @Test
    fun `lunar day 1 and 15 are red, others green`() {
        assertEquals(true, LunarDate(12, 1, false, 29).isRed)
        assertEquals(true, LunarDate(12, 15, false, 29).isRed)
        assertEquals(false, LunarDate(12, 16, false, 29).isRed)
    }

    @Test
    fun `gregorian month label in all three languages`() {
        assertEquals("January 2025", monthYearLabel(WidgetLanguage.ENGLISH, 2025, 1))
        assertEquals("Januari 2025", monthYearLabel(WidgetLanguage.MALAY, 2025, 1))
        assertEquals("2025年1月", monthYearLabel(WidgetLanguage.CHINESE, 2025, 1))
    }

    @Test
    fun `weekday name in the chosen language only`() {
        // 1 = Sunday in java.util.Calendar.
        assertEquals("Sunday", weekdayName(WidgetLanguage.ENGLISH, 1))
        assertEquals("Ahad", weekdayName(WidgetLanguage.MALAY, 1))
        assertEquals("星期日", weekdayName(WidgetLanguage.CHINESE, 1))
        assertEquals("Thursday", weekdayName(WidgetLanguage.ENGLISH, 5))
        assertEquals("Khamis", weekdayName(WidgetLanguage.MALAY, 5))
        assertEquals("星期四", weekdayName(WidgetLanguage.CHINESE, 5))
    }
}
