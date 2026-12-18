package com.vision.widgetcollections

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

data class YearStats(
    val year: Int,
    val dayOfYear: Int,
    val totalDaysInYear: Int,
    val yearDaysLeft: Int,
    val monthDaysLeft: Int,
    val weekDaysLeft: Int,
    val monthName: String,
    val formattedDate: String,
    val dayOfWeek: Int,
    val dayOfMonth: Int,
    val totalDaysInMonth: Int,
    val weekPercent: Int,
    val monthPercent: Int,
    val yearPercent: Int
)

object YearProgressRenderer {

    private val headerDateFmt = DateTimeFormatter.ofPattern("EEE MMM d yyyy", Locale.ENGLISH)

    private val monthNamesId = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    fun dayOfWeekColor(dayOfWeek: DayOfWeek): Int = when (dayOfWeek) {
        DayOfWeek.MONDAY -> Color.parseColor("#F97316")    // Senin: Oranye
        DayOfWeek.TUESDAY -> Color.parseColor("#FACC15")   // Selasa: Kuning
        DayOfWeek.WEDNESDAY -> Color.parseColor("#38BDF8") // Rabu: Biru Muda
        DayOfWeek.THURSDAY -> Color.parseColor("#A855F7")  // Kamis: Ungu
        DayOfWeek.FRIDAY -> Color.parseColor("#EC4899")    // Jumat: Pink
        DayOfWeek.SATURDAY, DayOfWeek.SUNDAY -> Color.parseColor("#22C55E") // Sabtu & Minggu: Hijau
    }

    fun computeStats(today: LocalDate = LocalDate.now()): YearStats {
        val totalDaysInYear = today.lengthOfYear()
        val dayOfYear = today.dayOfYear
        val yearDaysLeft = totalDaysInYear - dayOfYear
        val totalDaysInMonth = today.lengthOfMonth()
        val dayOfMonth = today.dayOfMonth
        val monthDaysLeft = totalDaysInMonth - dayOfMonth
        val dayOfWeek = today.dayOfWeek.value
        val weekDaysLeft = DayOfWeek.SUNDAY.value - dayOfWeek
        val monthName = monthNamesId[(today.monthValue - 1).coerceIn(0, 11)]

        return YearStats(
            year = today.year,
            dayOfYear = dayOfYear,
            totalDaysInYear = totalDaysInYear,
            yearDaysLeft = yearDaysLeft,
            monthDaysLeft = monthDaysLeft,
            weekDaysLeft = weekDaysLeft,
            monthName = monthName,
            formattedDate = today.format(headerDateFmt),
            dayOfWeek = dayOfWeek,
            dayOfMonth = dayOfMonth,
            totalDaysInMonth = totalDaysInMonth,
            weekPercent = (dayOfWeek * 100f / 7f).roundToInt(),
            monthPercent = (dayOfMonth * 100f / totalDaysInMonth).roundToInt(),
            yearPercent = (dayOfYear * 100f / totalDaysInYear).roundToInt()
        )
    }

    fun renderBitmap(
        widthPx: Int = 1020,
        heightPx: Int = 880,
        today: LocalDate = LocalDate.now(),
        config: WidgetConfig = WidgetConfig(),
        eventDates: Set<LocalDate> = emptySet(),
        cardAlpha: Int = 235,
        minimalGridOnly: Boolean = false,
        lightText: Boolean = false
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val stats = computeStats(today)

        val padX = widthPx * 0.048f
        val padY = minOf(widthPx, heightPx) * 0.048f
        val baseUnit = minOf(widthPx, heightPx)

        // 1. Dark rounded glass background (supports custom alpha for Lock Screen overlay)
        val bgRect = RectF(2f, 2f, widthPx - 2f, heightPx - 2f)
        val clampedAlpha = cardAlpha.coerceIn(0, 255)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(clampedAlpha, 18, 19, 24)
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(bgRect, 52f, 52f, bgPaint)

        val borderAlpha = if (clampedAlpha < 20) 0 else (clampedAlpha * 0.22f).toInt().coerceIn(28, 64)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(borderAlpha, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        if (borderAlpha > 0) {
            canvas.drawRoundRect(bgRect, 52f, 52f, borderPaint)
        }

        // 2. Top Header: "2026 • Des" + dot warna hari (kiri) & 3 rasio (kanan)
        val todayDayColor = dayOfWeekColor(today.dayOfWeek)
        var titleY = padY
        if (!minimalGridOnly) {
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = baseUnit * 0.054f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val monthSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#9CA3AF")
                textSize = baseUnit * 0.044f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            titleY = padY + titlePaint.textSize * 0.85f
            var tx = padX
            tx = drawSegment(canvas, stats.year.toString(), tx, titleY, titlePaint)
            tx = drawSegment(canvas, " • ${stats.monthName}", tx, titleY, monthSubPaint)

            val dayDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = todayDayColor
                style = Paint.Style.FILL
            }
            val dotR = baseUnit * 0.011f
            val dotCy = titleY - titlePaint.textSize * 0.30f
            canvas.drawCircle(tx + dotR * 2.2f, dotCy, dotR, dayDotPaint)

            val weekNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = todayDayColor
                textSize = baseUnit * 0.042f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val ratioNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#EF4444")
                textSize = baseUnit * 0.042f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val ratioDenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#8E95A2")
                textSize = baseUnit * 0.038f
            }

            val isRemaining = config.timeMode == TimeMode.REMAINING
            val ratios = if (isRemaining) {
                listOf(
                    Triple("${stats.weekDaysLeft}", "/7", weekNumPaint),
                    Triple("${stats.monthDaysLeft}", "/${stats.totalDaysInMonth}", ratioNumPaint),
                    Triple("${stats.yearDaysLeft}", "/${stats.totalDaysInYear}", ratioNumPaint)
                )
            } else {
                listOf(
                    Triple("${stats.dayOfWeek}", "/7", weekNumPaint),
                    Triple("${stats.dayOfMonth}", "/${stats.totalDaysInMonth}", ratioNumPaint),
                    Triple("${stats.dayOfYear}", "/${stats.totalDaysInYear}", ratioNumPaint)
                )
            }

            val ratioGap = baseUnit * 0.034f
            val totalRatiosW = ratios.sumOf { (num, den, numPaint) ->
                (numPaint.measureText(num) + ratioDenPaint.measureText(den)).toDouble()
            }.toFloat() + ratioGap * (ratios.size - 1)

            var rx = widthPx - padX - totalRatiosW
            ratios.forEachIndexed { index, (num, den, numPaint) ->
                rx = drawSegment(canvas, num, rx, titleY, numPaint)
                rx = drawSegment(canvas, den, rx, titleY, ratioDenPaint)
                if (index < ratios.lastIndex) rx += ratioGap
            }
        }

        // 3. Layout area untuk Grid (tengah) & 3 Progress Bar (bawah)
        val barsHeight = if (minimalGridOnly) 0f else baseUnit * 0.145f
        val barsBottom = heightPx - padY * 0.70f
        val barsTop = barsBottom - barsHeight

        val gridTop = if (minimalGridOnly) padY * 0.85f else titleY + baseUnit * 0.036f
        val gridBottom = if (minimalGridOnly) heightPx - padY * 0.85f else barsTop - baseUnit * 0.025f
        val gridLeft = padX
        val gridRight = widthPx - padX

        val cols = 20
        val totalDays = stats.totalDaysInYear
        val rows = (totalDays + cols - 1) / cols

        val cellW = (gridRight - gridLeft) / cols
        val cellH = (gridBottom - gridTop) / rows

        val dayTextSize = minOf(cellW, cellH) * 0.49f
        val pastPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (lightText) Color.parseColor("#99FFFFFF") else Color.parseColor("#3A3F4B")
            textSize = dayTextSize
            textAlign = Paint.Align.CENTER
        }
        val futurePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (lightText) Color.WHITE else Color.parseColor("#D1D5DB")
            textSize = dayTextSize
            textAlign = Paint.Align.CENTER
        }
        val weekendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (lightText) Color.parseColor("#4ADE80") else Color.parseColor("#22C55E")
            textSize = dayTextSize
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val todayCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = todayDayColor
            style = Paint.Style.FILL
        }
        val todayTextColor = if (today.dayOfWeek == DayOfWeek.TUESDAY || today.dayOfWeek == DayOfWeek.WEDNESDAY) {
            Color.parseColor("#14151A")
        } else {
            Color.WHITE
        }
        val todayTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = todayTextColor
            textSize = dayTextSize
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val eventDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#38BDF8")
            style = Paint.Style.FILL
        }
        val eventRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#38BDF8")
            style = Paint.Style.STROKE
            strokeWidth = (minOf(cellW, cellH) * 0.08f).coerceAtLeast(2f)
        }
        val dotFuturePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (lightText) Color.WHITE else Color.parseColor("#9CA3AF")
            style = Paint.Style.FILL
        }
        val dotPastPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (lightText) Color.parseColor("#80FFFFFF") else Color.parseColor("#3A3F4B")
            style = Paint.Style.FILL
        }
        val dotWeekendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (lightText) Color.parseColor("#4ADE80") else Color.parseColor("#22C55E")
            style = Paint.Style.FILL
        }
        val heatmapPaints = listOf(
            if (lightText) Color.parseColor("#4DFFFFFF") else Color.parseColor("#242833"),
            Color.parseColor("#14532D"),
            Color.parseColor("#15803D"),
            Color.parseColor("#22C55E"),
            Color.parseColor("#4ADE80")
        ).map { hex ->
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = hex
                style = Paint.Style.FILL
            }
        }
        val todayBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = todayDayColor
            style = Paint.Style.STROKE
            strokeWidth = (minOf(cellW, cellH) * 0.10f).coerceAtLeast(2.5f)
        }
        val whiteFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = minOf(cellW, cellH) * 0.62f
            textAlign = Paint.Align.CENTER
        }

        val jan1 = LocalDate.of(today.year, 1, 1)
        val radius = minOf(cellW, cellH) * 0.44f
        val invert = config.invertColors

        for (i in 0 until totalDays) {
            val date = jan1.plusDays(i.toLong())
            val col = i % cols
            val row = i / cols

            val cx = gridLeft + col * cellW + cellW / 2f
            val cy = gridTop + row * cellH + cellH / 2f

            val isToday = date == today
            val isPast = date.isBefore(today)
            val isWeekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
            val hasEvent = date in eventDates
            val customEmoji = config.dateEmojis[date]

            if (!customEmoji.isNullOrBlank()) {
                if (isToday) {
                    canvas.drawCircle(cx, cy, radius, todayCirclePaint)
                }
                val emojiBaseline = cy - (emojiPaint.descent() + emojiPaint.ascent()) / 2f
                canvas.drawText(customEmoji, cx, emojiBaseline, emojiPaint)
                continue
            }

            when (config.gridMode) {
                GridMode.NUMBERS -> {
                    val label = date.dayOfMonth.toString()
                    val paintToUse = when {
                        isToday -> {
                            canvas.drawCircle(cx, cy, radius, todayCirclePaint)
                            todayTextPaint
                        }
                        invert -> when {
                            isPast && isWeekend -> weekendPaint
                            isPast -> futurePaint
                            else -> pastPaint
                        }
                        isWeekend && !isPast -> weekendPaint
                        isPast -> pastPaint
                        else -> futurePaint
                    }
                    val textBaseline = cy - (paintToUse.descent() + paintToUse.ascent()) / 2f
                    canvas.drawText(label, cx, textBaseline, paintToUse)

                    if (hasEvent && !isToday) {
                        val dotR = (minOf(cellW, cellH) * 0.08f).coerceAtLeast(2.2f)
                        canvas.drawCircle(cx, cy + radius * 0.78f, dotR, eventDotPaint)
                    }
                }

                GridMode.DOTS -> {
                    val dotR = when {
                        isToday -> minOf(cellW, cellH) * 0.28f
                        else -> minOf(cellW, cellH) * 0.19f
                    }
                    val dotPaint = when {
                        isToday -> todayCirclePaint
                        invert -> when {
                            isPast && isWeekend -> dotWeekendPaint
                            isPast -> dotFuturePaint
                            else -> dotPastPaint
                        }
                        isWeekend && !isPast -> dotWeekendPaint
                        isPast -> dotPastPaint
                        else -> dotFuturePaint
                    }
                    canvas.drawCircle(cx, cy, dotR, dotPaint)
                    if (hasEvent) {
                        canvas.drawCircle(cx, cy, dotR + eventRingPaint.strokeWidth * 1.4f, eventRingPaint)
                    }
                }

                GridMode.HEATMAP -> {
                    val boxSize = minOf(cellW, cellH) * 0.72f
                    val half = boxSize / 2f
                    val corner = boxSize * 0.24f
                    val rect = RectF(cx - half, cy - half, cx + half, cy + half)
                    val customLevel = (config.heatmapLevels[date] ?: 0).coerceIn(0, 4)

                    if (invert && isToday) {
                        canvas.drawRoundRect(rect, corner, corner, whiteFillPaint)
                    } else {
                        val level = if (invert) {
                            when {
                                customLevel > 0 -> customLevel
                                isPast -> 3
                                else -> 0
                            }
                        } else {
                            customLevel
                        }
                        canvas.drawRoundRect(rect, corner, corner, heatmapPaints[level])
                        if (isToday) {
                            canvas.drawRoundRect(rect, corner, corner, todayBorderPaint)
                        }
                    }

                    if (hasEvent) {
                        val evR = (boxSize * 0.14f).coerceAtLeast(2.5f)
                        canvas.drawCircle(rect.right - evR * 1.2f, rect.top + evR * 1.2f, evR, eventDotPaint)
                    }
                }
            }
        }

        // 4. Bagian Bawah: Persentase (kiri) + Progress Bar (kanan) — disembunyikan di Lock Screen
        if (!minimalGridOnly) {
            val pctPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#EF4444")
                textSize = baseUnit * 0.036f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#3A3F4B")
                style = Paint.Style.FILL
            }
            val weekFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = todayDayColor
                style = Paint.Style.FILL
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#22C55E")
                style = Paint.Style.FILL
            }

            val isRemaining = config.timeMode == TimeMode.REMAINING
            val progressRows = if (isRemaining) {
                listOf(
                    (100 - stats.weekPercent) to (stats.weekDaysLeft.toFloat() / 7f),
                    (100 - stats.monthPercent) to (stats.monthDaysLeft.toFloat() / stats.totalDaysInMonth.toFloat()),
                    (100 - stats.yearPercent) to (stats.yearDaysLeft.toFloat() / stats.totalDaysInYear.toFloat())
                )
            } else {
                listOf(
                    stats.weekPercent to (stats.dayOfWeek.toFloat() / 7f),
                    stats.monthPercent to (stats.dayOfMonth.toFloat() / stats.totalDaysInMonth.toFloat()),
                    stats.yearPercent to (stats.dayOfYear.toFloat() / stats.totalDaysInYear.toFloat())
                )
            }

            val labelSlotW = pctPaint.measureText("100 %") + baseUnit * 0.025f
            val barLeft = padX + labelSlotW
            val barRight = widthPx - padX
            val barWidth = barRight - barLeft
            val barThickness = (baseUnit * 0.013f).coerceAtLeast(5f)
            val rowH = barsHeight / progressRows.size

            progressRows.forEachIndexed { index, (percent, fraction) ->
                val cy = barsTop + index * rowH + rowH / 2f
                val textBaseline = cy - (pctPaint.descent() + pctPaint.ascent()) / 2f
                canvas.drawText("$percent %", padX, textBaseline, pctPaint)

                val corner = barThickness / 2f
                if (index == 0) {
                    val segmentCount = 7
                    val segmentGap = (barThickness * 0.55f).coerceAtLeast(3f)
                    val segmentWidth = (barWidth - segmentGap * (segmentCount - 1)) / segmentCount
                    val filledSegments = if (isRemaining) stats.weekDaysLeft else stats.dayOfWeek

                    for (seg in 0 until segmentCount) {
                        val segLeft = barLeft + seg * (segmentWidth + segmentGap)
                        val segRight = segLeft + segmentWidth
                        val segRect = RectF(segLeft, cy - barThickness / 2f, segRight, cy + barThickness / 2f)
                        val segPaint = if (seg < filledSegments) weekFillPaint else trackPaint
                        canvas.drawRoundRect(segRect, corner, corner, segPaint)
                    }
                } else {
                    val trackRect = RectF(barLeft, cy - barThickness / 2f, barRight, cy + barThickness / 2f)
                    canvas.drawRoundRect(trackRect, corner, corner, trackPaint)

                    val clamped = fraction.coerceIn(0f, 1f)
                    if (clamped > 0f) {
                        val fillRight = (barLeft + barWidth * clamped).coerceAtLeast(barLeft + barThickness)
                        val fillRect = RectF(barLeft, cy - barThickness / 2f, fillRight, cy + barThickness / 2f)
                        canvas.drawRoundRect(fillRect, corner, corner, fillPaint)
                    }
                }
            }
        }

        return bitmap
    }

    private fun drawSegment(canvas: Canvas, text: String, x: Float, y: Float, paint: Paint): Float {
        canvas.drawText(text, x, y, paint)
        return x + paint.measureText(text)
    }
}
