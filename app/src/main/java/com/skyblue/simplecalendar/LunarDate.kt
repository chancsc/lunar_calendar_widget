package com.skyblue.simplecalendar

import android.icu.util.Calendar as IcuCalendar
import android.icu.util.ChineseCalendar
import java.util.Date

/**
 * Lunar (Chinese calendar) date for a Gregorian date, via
 * `android.icu.util.ChineseCalendar` (API 24+, spec v0.4).
 *
 * Pure formatting lives in [formatLunarDay] / [formatLunarMonth]
 * so it can be unit-tested on the JVM; only [lunarDateFor] touches
 * the ICU calendar.
 */
data class LunarDate(
    val month: Int, // 1..12
    val day: Int, // 1..30
    val isLeapMonth: Boolean,
    val monthLength: Int, // 29 (小) or 30 (大)
) {
    val monthText: String get() = formatLunarMonth(month, isLeapMonth, monthLength)
    val dayText: String get() = formatLunarDay(day)
    /** Red on lunar day 1 (初一) and day 15 (十五), green otherwise. */
    val isRed: Boolean get() = day == 1 || day == 15
}

private val MONTH_CHARS = arrayOf(
    "一", "二", "三", "四", "五", "六", "七", "八", "九", "十", "十一", "十二",
)

/** e.g. 十二月小, 闰六月大. */
fun formatLunarMonth(month: Int, isLeapMonth: Boolean, monthLength: Int): String {
    val name = MONTH_CHARS[month - 1] + "月"
    val size = if (monthLength == 30) "大" else "小"
    return if (isLeapMonth) "闰$name$size" else "$name$size"
}

/**
 * Day in Chinese characters (spec v0.4):
 * 1..10 初一..初十, 11..19 十一..十九, 20 二十,
 * 21..29 廿一..廿九, 30 三十.
 */
fun formatLunarDay(day: Int): String {
    val digits = arrayOf("一", "二", "三", "四", "五", "六", "七", "八", "九")
    return when (day) {
        in 1..10 -> "初" + if (day == 10) "十" else digits[day - 1]
        in 11..19 -> "十" + digits[day - 11]
        20 -> "二十"
        in 21..29 -> "廿" + digits[day - 21]
        30 -> "三十"
        else -> day.toString()
    }
}

/** Lunar date for [date] (default: now), in the device timezone. */
fun lunarDateFor(date: Date = Date()): LunarDate {
    val cal = ChineseCalendar()
    cal.time = date
    val month = cal.get(ChineseCalendar.MONTH) + 1
    val day = cal.get(ChineseCalendar.DAY_OF_MONTH)
    val isLeap = cal.get(ChineseCalendar.IS_LEAP_MONTH) == 1
    val monthLength = cal.getActualMaximum(IcuCalendar.DAY_OF_MONTH)
    return LunarDate(month, day, isLeap, monthLength)
}
