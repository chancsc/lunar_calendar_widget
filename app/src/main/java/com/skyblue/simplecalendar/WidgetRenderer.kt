package com.skyblue.simplecalendar

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle

/**
 * Draws each widget to a Bitmap with Canvas (spec v0.4: RemoteViews
 * cannot load custom fonts directly, so the text is rendered here
 * and shown in an ImageView).
 *
 * Colours (spec v0.4, sampled from Fei's calendar photos):
 * green #04A44A, red #F5260F. Neutral text is black in light mode,
 * white in dark mode. Background is transparent.
 */
object WidgetRenderer {
    const val GREEN = "#04A44A"
    const val RED = "#F5260F"

    enum class Kind { WEEKDAY, LUNAR, GREGORIAN }
    enum class Size { MEDIUM, BIG }

    private var anton: Typeface? = null
    private var notoBlack: Typeface? = null

    private fun antonTypeface(context: Context): Typeface {
        if (anton == null) {
            anton = runCatching {
                Typeface.createFromAsset(context.assets, "Anton-Regular.ttf")
            }.getOrNull() ?: Typeface.DEFAULT_BOLD
        }
        return anton!!
    }

    private fun notoBlackTypeface(context: Context): Typeface {
        if (notoBlack == null) {
            notoBlack = runCatching {
                Typeface.createFromAsset(context.assets, "NotoSerifSC-Black.ttf")
            }.getOrNull() ?: Typeface.DEFAULT_BOLD
        }
        return notoBlack!!
    }

    fun isDark(context: Context): Boolean {
        val mode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return mode == Configuration.UI_MODE_NIGHT_YES
    }

    private fun neutralColor(dark: Boolean): Int =
        if (dark) Color.WHITE else Color.parseColor("#1A1A1A")

    private fun green(): Int = Color.parseColor(GREEN)
    private fun red(): Int = Color.parseColor(RED)

    /** Bitmap size in px, from the widget's min width/height (dp). */
    fun bitmapSize(context: Context, options: Bundle?): Pair<Int, Int> {
        val density = context.resources.displayMetrics.density
        val wDp = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH) ?: 250
        val hDp = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT) ?: 110
        // 1.5× for crisp text on dense screens, capped so the bitmap
        // stays small (widgets are redrawn at midnight, not often).
        val w = (wDp * density * 1.5f).toInt().coerceIn(240, 1200)
        val h = (hDp * density * 1.5f).toInt().coerceIn(160, 800)
        return w to h
    }

    private fun paint(typeface: Typeface, color: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        this.color = color
        textAlign = Paint.Align.CENTER
    }

    /** Shrink [paint]'s text size until [text] fits in [maxWidth]. */
    private fun fit(paint: Paint, text: String, maxWidth: Float, startSize: Float) {
        var size = startSize
        paint.textSize = size
        while (size > 12f && paint.measureText(text) > maxWidth) {
            size -= 2f
            paint.textSize = size
        }
    }

    /** Draw [text] centred at (cx, cy) — cy is the visual centre. */
    private fun drawCentred(canvas: Canvas, paint: Paint, text: String, cx: Float, cy: Float) {
        val fm = paint.fontMetrics
        val baseline = cy - (fm.ascent + fm.descent) / 2f
        canvas.drawText(text, cx, baseline, paint)
    }

    fun render(
        context: Context,
        kind: Kind,
        size: Size,
        options: Bundle?,
        language: WidgetLanguage,
    ): Bitmap {
        val (w, h) = bitmapSize(context, options)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val dark = isDark(context)
        val today = gregorianToday()
        val lunar = lunarDateFor()
        when (kind) {
            Kind.WEEKDAY -> drawWeekday(canvas, w, h, today.dayOfWeek, dark)
            Kind.LUNAR -> drawLunar(context, canvas, w, h, lunar, size)
            Kind.GREGORIAN -> drawGregorian(context, canvas, w, h, today, lunar, language, dark, size)
        }
        return bitmap
    }

    private fun drawWeekday(canvas: Canvas, w: Int, h: Int, dayOfWeek: Int, dark: Boolean) {
        val lines = weekdayLines(dayOfWeek)
        val paint = paint(Typeface.DEFAULT, neutralColor(dark))
        val centres = listOf(0.22f, 0.50f, 0.78f)
        for (i in lines.indices) {
            val text = lines[i]
            fit(paint, text, w * 0.92f, h * 0.24f)
            drawCentred(canvas, paint, text, w / 2f, h * centres[i])
        }
    }

    private fun drawLunar(context: Context, canvas: Canvas, w: Int, h: Int, lunar: LunarDate, size: Size) {
        val color = if (lunar.isRed) red() else green()
        val paint = paint(notoBlackTypeface(context), color)
        // Month line, small at the top.
        val monthSize = h * if (size == Size.BIG) 0.20f else 0.18f
        fit(paint, lunar.monthText, w * 0.92f, monthSize)
        drawCentred(canvas, paint, lunar.monthText, w / 2f, h * 0.22f)
        // Day, large below.
        val daySize = h * if (size == Size.BIG) 0.58f else 0.52f
        fit(paint, lunar.dayText, w * 0.92f, daySize)
        drawCentred(canvas, paint, lunar.dayText, w / 2f, h * 0.66f)
    }

    private fun drawGregorian(
        context: Context,
        canvas: Canvas,
        w: Int,
        h: Int,
        today: GregorianToday,
        lunar: LunarDate,
        language: WidgetLanguage,
        dark: Boolean,
        size: Size,
    ) {
        val dayColor = if (today.isSunday) red() else green()
        val dayText = today.day.toString()
        val monthText = monthYearLabel(language, today.year, today.month)
        val lunarColor = if (lunar.isRed) red() else green()
        if (size == Size.BIG) {
            // Big day on the left, month/year + lunar stacked on the right.
            val dayPaint = paint(antonTypeface(context), dayColor)
            fit(dayPaint, dayText, w * 0.48f, h * 0.85f)
            drawCentred(canvas, dayPaint, dayText, w * 0.27f, h * 0.52f)

            val monthPaint = paint(Typeface.DEFAULT, neutralColor(dark))
            fit(monthPaint, monthText, w * 0.46f, h * 0.17f)
            drawCentred(canvas, monthPaint, monthText, w * 0.72f, h * 0.36f)

            val lunarPaint = paint(notoBlackTypeface(context), lunarColor)
            fit(lunarPaint, lunar.dayText, w * 0.46f, h * 0.24f)
            drawCentred(canvas, lunarPaint, lunar.dayText, w * 0.72f, h * 0.70f)
        } else {
            // Medium: day, month label, lunar day stacked underneath.
            val dayPaint = paint(antonTypeface(context), dayColor)
            fit(dayPaint, dayText, w * 0.92f, h * 0.48f)
            drawCentred(canvas, dayPaint, dayText, w / 2f, h * 0.36f)

            val monthPaint = paint(Typeface.DEFAULT, neutralColor(dark))
            fit(monthPaint, monthText, w * 0.92f, h * 0.13f)
            drawCentred(canvas, monthPaint, monthText, w / 2f, h * 0.66f)

            val lunarPaint = paint(notoBlackTypeface(context), lunarColor)
            fit(lunarPaint, lunar.dayText, w * 0.92f, h * 0.18f)
            drawCentred(canvas, lunarPaint, lunar.dayText, w / 2f, h * 0.88f)
        }
    }
}
