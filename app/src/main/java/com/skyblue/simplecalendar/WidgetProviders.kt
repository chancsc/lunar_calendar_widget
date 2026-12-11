package com.skyblue.simplecalendar

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context

/**
 * One provider class per widget entry (3 kinds × Medium / Big).
 * The kind and size are fixed per class; the renderer decides the
 * layout from them, and the widget's min width/height from its
 * provider info decides the bitmap size.
 */
abstract class BaseWidgetProvider(
    private val kind: WidgetRenderer.Kind,
    private val size: WidgetRenderer.Size,
) : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (id in appWidgetIds) {
            WidgetUpdater.updateWidget(context, appWidgetManager, id, kind, size)
        }
        WidgetUpdater.scheduleMidnightUpdate(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle,
    ) {
        // Resized: redraw at the new size.
        WidgetUpdater.updateWidget(context, appWidgetManager, appWidgetId, kind, size)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            WidgetPrefs.clearLanguage(context, id)
        }
    }
}

class WeekdaySmallWidgetProvider :
    BaseWidgetProvider(WidgetRenderer.Kind.WEEKDAY, WidgetRenderer.Size.SMALL)

class WeekdayMediumWidgetProvider :
    BaseWidgetProvider(WidgetRenderer.Kind.WEEKDAY, WidgetRenderer.Size.MEDIUM)

class WeekdayBigWidgetProvider :
    BaseWidgetProvider(WidgetRenderer.Kind.WEEKDAY, WidgetRenderer.Size.BIG)

class LunarSmallWidgetProvider :
    BaseWidgetProvider(WidgetRenderer.Kind.LUNAR, WidgetRenderer.Size.SMALL)

class LunarMediumWidgetProvider :
    BaseWidgetProvider(WidgetRenderer.Kind.LUNAR, WidgetRenderer.Size.MEDIUM)

class LunarBigWidgetProvider :
    BaseWidgetProvider(WidgetRenderer.Kind.LUNAR, WidgetRenderer.Size.BIG)

class GregorianSmallWidgetProvider :
    BaseWidgetProvider(WidgetRenderer.Kind.GREGORIAN, WidgetRenderer.Size.SMALL)

class GregorianMediumWidgetProvider :
    BaseWidgetProvider(WidgetRenderer.Kind.GREGORIAN, WidgetRenderer.Size.MEDIUM)

class GregorianBigWidgetProvider :
    BaseWidgetProvider(WidgetRenderer.Kind.GREGORIAN, WidgetRenderer.Size.BIG)
