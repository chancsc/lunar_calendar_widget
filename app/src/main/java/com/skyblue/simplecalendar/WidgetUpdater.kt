package com.skyblue.simplecalendar

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import java.util.Calendar

/**
 * Updates widgets and schedules the midnight refresh (spec v0.4:
 * midnight, date change, first added, and after a reboot).
 *
 * Tap does nothing in v0.1, so no click PendingIntent is set here
 * on purpose — setting one would make a tap do something.
 */
object WidgetUpdater {
    const val ACTION_MIDNIGHT_UPDATE = "com.skyblue.simplecalendar.ACTION_MIDNIGHT_UPDATE"

    private val ALL_PROVIDERS = listOf(
        WeekdaySmallWidgetProvider::class.java,
        WeekdayMediumWidgetProvider::class.java,
        WeekdayBigWidgetProvider::class.java,
        LunarSmallWidgetProvider::class.java,
        LunarMediumWidgetProvider::class.java,
        LunarBigWidgetProvider::class.java,
        GregorianSmallWidgetProvider::class.java,
        GregorianMediumWidgetProvider::class.java,
        GregorianBigWidgetProvider::class.java,
    )

    fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        kind: WidgetRenderer.Kind,
        size: WidgetRenderer.Size,
    ) {
        val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
        val language = if (WidgetPrefs.hasLanguage(context, appWidgetId)) {
            WidgetPrefs.language(context, appWidgetId)
        } else {
            WidgetLanguage.fromPhoneLocale()
        }
        val bitmap = WidgetRenderer.render(context, kind, size, options, language)
        val views = RemoteViews(context.packageName, R.layout.widget_image)
        views.setImageViewBitmap(R.id.widget_image, bitmap)
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    fun updateAllWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        for (provider in ALL_PROVIDERS) {
            val ids = manager.getAppWidgetIds(ComponentName(context, provider))
            for (id in ids) {
                val (kind, size) = kindAndSizeFor(provider)
                updateWidget(context, manager, id, kind, size)
            }
        }
        scheduleMidnightUpdate(context)
    }

    /** Languages stored for currently-added weekday widgets. */
    fun weekdayWidgetLanguages(context: Context): List<WidgetLanguage> {
        val manager = AppWidgetManager.getInstance(context)
        val out = mutableListOf<WidgetLanguage>()
        for (provider in listOf(
            WeekdaySmallWidgetProvider::class.java,
            WeekdayMediumWidgetProvider::class.java,
            WeekdayBigWidgetProvider::class.java,
        )) {
            for (id in manager.getAppWidgetIds(ComponentName(context, provider))) {
                if (WidgetPrefs.hasLanguage(context, id)) {
                    out += WidgetPrefs.language(context, id)
                }
            }
        }
        return out
    }

    fun kindAndSizeFor(provider: Class<*>): Pair<WidgetRenderer.Kind, WidgetRenderer.Size> =
        kindAndSizeForProviderName(provider.name)

    /**
     * Kind + size for a provider class name. Used by the config
     * screen, which only has the provider's class name from the
     * widget info — the old minWidth heuristic misclassifies Small
     * (a 2×1 Small is as wide as a Medium strip), so the size must
     * come from the provider class itself.
     */
    fun kindAndSizeForProviderName(className: String): Pair<WidgetRenderer.Kind, WidgetRenderer.Size> =
        when (className) {
            WeekdaySmallWidgetProvider::class.java.name ->
                WidgetRenderer.Kind.WEEKDAY to WidgetRenderer.Size.SMALL
            WeekdayMediumWidgetProvider::class.java.name ->
                WidgetRenderer.Kind.WEEKDAY to WidgetRenderer.Size.MEDIUM
            WeekdayBigWidgetProvider::class.java.name ->
                WidgetRenderer.Kind.WEEKDAY to WidgetRenderer.Size.BIG
            LunarSmallWidgetProvider::class.java.name ->
                WidgetRenderer.Kind.LUNAR to WidgetRenderer.Size.SMALL
            LunarMediumWidgetProvider::class.java.name ->
                WidgetRenderer.Kind.LUNAR to WidgetRenderer.Size.MEDIUM
            LunarBigWidgetProvider::class.java.name ->
                WidgetRenderer.Kind.LUNAR to WidgetRenderer.Size.BIG
            GregorianSmallWidgetProvider::class.java.name ->
                WidgetRenderer.Kind.GREGORIAN to WidgetRenderer.Size.SMALL
            GregorianMediumWidgetProvider::class.java.name ->
                WidgetRenderer.Kind.GREGORIAN to WidgetRenderer.Size.MEDIUM
            GregorianBigWidgetProvider::class.java.name ->
                WidgetRenderer.Kind.GREGORIAN to WidgetRenderer.Size.BIG
            else -> throw IllegalArgumentException("Unknown widget provider: $className")
        }

    fun scheduleMidnightUpdate(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            ?: return
        val intent = Intent(context, WidgetRefreshReceiver::class.java).apply {
            action = ACTION_MIDNIGHT_UPDATE
        }
        val pending = PendingIntent.getBroadcast(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val nextMidnight = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, nextMidnight.timeInMillis, pending,
                )
                return
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, nextMidnight.timeInMillis, pending,
            )
            return
        }
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, nextMidnight.timeInMillis, pending,
        )
    }
}

/** Refreshes all widgets on date / time / timezone change, reboot and midnight. */
class WidgetRefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        WidgetUpdater.updateAllWidgets(context)
    }
}
