package com.skyblue.simplecalendar

import java.util.Calendar
import java.util.Locale

/** The three widget languages (spec v0.4). */
enum class WidgetLanguage(val code: String) {
    ENGLISH("en"),
    MALAY("ms"),
    CHINESE("zh");

    companion object {
        fun fromCode(code: String?): WidgetLanguage = when (code) {
            "ms" -> MALAY
            "zh" -> CHINESE
            else -> ENGLISH
        }

        /** Phone language, mapped to one of the three options. */
        fun fromPhoneLocale(): WidgetLanguage = when (Locale.getDefault().language) {
            "ms", "in", "id" -> MALAY
            "zh" -> CHINESE
            else -> ENGLISH
        }
    }

    val label: String
        get() = when (this) {
            ENGLISH -> "English"
            MALAY -> "Bahasa Melayu"
            CHINESE -> "中文"
        }
}

private val WEEKDAYS_EN = arrayOf(
    "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday",
)
private val WEEKDAYS_MS = arrayOf(
    "Ahad", "Isnin", "Selasa", "Rabu", "Khamis", "Jumaat", "Sabtu",
)
private val WEEKDAYS_ZH = arrayOf(
    "星期日", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六",
)

// Short weekday names for the Small Weekday widget (1×1, spec v0.8):
// EN 3-letter, MS standard Malaysian abbreviations, ZH single character.
private val WEEKDAYS_SHORT_EN = arrayOf(
    "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat",
)
private val WEEKDAYS_SHORT_MS = arrayOf(
    "Aha", "Isn", "Sel", "Rab", "Kha", "Jum", "Sab",
)
private val WEEKDAYS_SHORT_ZH = arrayOf(
    "日", "一", "二", "三", "四", "五", "六",
)

private val MONTHS_EN = arrayOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)
private val MONTHS_MS = arrayOf(
    "Januari", "Februari", "Mac", "April", "Mei", "Jun",
    "Julai", "Ogos", "September", "Oktober", "November", "Disember",
)

/**
 * Weekday name for [dayOfWeek] (java.util.Calendar: 1 = Sunday ..
 * 7 = Saturday) in this language. Used by the Weekday widget (one
 * line, in the chosen language) and by the Gregorian widget's
 * language-specific pieces.
 */
fun weekdayName(language: WidgetLanguage, dayOfWeek: Int): String = when (language) {
    WidgetLanguage.ENGLISH -> WEEKDAYS_EN[dayOfWeek - 1]
    WidgetLanguage.MALAY -> WEEKDAYS_MS[dayOfWeek - 1]
    WidgetLanguage.CHINESE -> WEEKDAYS_ZH[dayOfWeek - 1]
}

/** Short weekday name for the Small Weekday widget (spec v0.8). */
fun shortWeekdayName(language: WidgetLanguage, dayOfWeek: Int): String = when (language) {
    WidgetLanguage.ENGLISH -> WEEKDAYS_SHORT_EN[dayOfWeek - 1]
    WidgetLanguage.MALAY -> WEEKDAYS_SHORT_MS[dayOfWeek - 1]
    WidgetLanguage.CHINESE -> WEEKDAYS_SHORT_ZH[dayOfWeek - 1]
}

/**
 * Gregorian month + year label (spec v0.4):
 * EN "January 2025", MS "Januari 2025", ZH "2025年1月".
 */
fun monthYearLabel(language: WidgetLanguage, year: Int, month: Int): String = when (language) {
    WidgetLanguage.ENGLISH -> "${MONTHS_EN[month - 1]} $year"
    WidgetLanguage.MALAY -> "${MONTHS_MS[month - 1]} $year"
    WidgetLanguage.CHINESE -> "${year}年${month}月"
}

/** Today's Gregorian fields, from the device clock. */
data class GregorianToday(val year: Int, val month: Int, val day: Int, val dayOfWeek: Int) {
    /** Green Monday–Saturday, red on Sunday (spec v0.4). */
    val isSunday: Boolean get() = dayOfWeek == Calendar.SUNDAY
}

fun gregorianToday(): GregorianToday {
    val cal = Calendar.getInstance()
    return GregorianToday(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH),
        dayOfWeek = cal.get(Calendar.DAY_OF_WEEK),
    )
}
