package com.skyblue.simplecalendar

import android.content.Context
import android.content.SharedPreferences

/**
 * Per-widget-instance settings, in SharedPreferences (spec v0.4:
 * each widget instance stores its own language, so widgets can
 * differ). Lunar widgets have no language setting.
 */
object WidgetPrefs {
    private const val FILE = "simple_calendar_widgets"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun language(context: Context, appWidgetId: Int): WidgetLanguage =
        WidgetLanguage.fromCode(
            prefs(context).getString("lang_$appWidgetId", null),
        )

    fun hasLanguage(context: Context, appWidgetId: Int): Boolean =
        prefs(context).contains("lang_$appWidgetId")

    fun setLanguage(context: Context, appWidgetId: Int, language: WidgetLanguage) {
        prefs(context).edit().putString("lang_$appWidgetId", language.code).apply()
    }

    fun clearLanguage(context: Context, appWidgetId: Int) {
        prefs(context).edit().remove("lang_$appWidgetId").apply()
    }

    /**
     * Default language for a new Gregorian widget (spec v0.4): copy
     * the weekday widget's setting when one exists, otherwise the
     * phone's language. [weekdayLanguages] is the list of languages
     * stored for currently-added weekday widgets.
     */
    fun defaultGregorianLanguage(
        weekdayLanguages: List<WidgetLanguage>,
    ): WidgetLanguage = weekdayLanguages.firstOrNull()
        ?: WidgetLanguage.fromPhoneLocale()
}
