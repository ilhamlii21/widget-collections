package com.vision.widgetcollections

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.roundToInt

object LockScreenManager {

    private const val BG_FILE_NAME = "lock_bg.jpg"

    fun getBackgroundFile(context: Context): File = File(context.filesDir, BG_FILE_NAME)

    fun hasCustomBackground(context: Context): Boolean = getBackgroundFile(context).exists()

    fun saveBackgroundFromUri(context: Context, uri: Uri): Boolean {
        return runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, boundsOpts)
            }
            val maxDim = max(boundsOpts.outWidth, boundsOpts.outHeight).coerceAtLeast(1)
            var sampleSize = 1
            while (maxDim / sampleSize > 2400) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return false

            FileOutputStream(getBackgroundFile(context)).use { out ->
                decoded.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            decoded.recycle()
            true
        }.getOrDefault(false)
    }

    fun clearBackground(context: Context) {
        val file = getBackgroundFile(context)
        if (file.exists()) file.delete()
    }

    fun renderLockScreenBitmap(
        context: Context,
        widthPx: Int,
        heightPx: Int,
        config: WidgetConfig = WidgetPrefs.loadConfig(context),
        eventDates: Set<LocalDate> = emptySet(),
        today: LocalDate = LocalDate.now()
    ): Bitmap {
        val result = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        // 1. Background: custom photo (center-crop) or AMOLED black
        val bgFile = getBackgroundFile(context)
        val bgBitmap = if (bgFile.exists()) {
            runCatching { BitmapFactory.decodeFile(bgFile.absolutePath) }.getOrNull()
        } else {
            null
        }

        if (bgBitmap != null) {
            drawCenterCrop(canvas, bgBitmap, widthPx, heightPx)
            bgBitmap.recycle()
        } else {
            canvas.drawColor(Color.parseColor("#0B0C10"))
        }

        // 2. Translucent Year Progress Widget Overlay
        val scale = config.lockScalePercent.coerceIn(50, 100) / 100f
        val widgetW = (widthPx * scale).roundToInt().coerceAtLeast(260)
        val widgetH = (widgetW * 0.86f).roundToInt().coerceAtLeast(220)
        val alpha = (config.lockBgOpacity * 255f / 100f).roundToInt().coerceIn(0, 255)

        val widgetBmp = YearProgressRenderer.renderBitmap(
            widthPx = widgetW,
            heightPx = widgetH,
            today = today,
            config = config,
            eventDates = eventDates,
            cardAlpha = alpha,
            minimalGridOnly = true,
            lightText = config.lockLightText
        )

        val maxLeft = (widthPx - widgetW).coerceAtLeast(0)
        val left = maxLeft * (config.lockHorizontalPercent.coerceIn(0, 100) / 100f)
        val maxTop = (heightPx - widgetH - heightPx * 0.06f).coerceAtLeast(heightPx * 0.14f)
        val top = (heightPx * (config.lockVerticalPercent / 100f))
            .coerceIn(heightPx * 0.14f, maxTop)

        canvas.drawBitmap(widgetBmp, left, top, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        widgetBmp.recycle()

        return result
    }

    fun applyToLockScreen(context: Context): Boolean {
        return runCatching {
            val dm = context.resources.displayMetrics
            val w = dm.widthPixels.coerceIn(720, 1440)
            val h = dm.heightPixels.coerceIn(1280, 3200)
            val config = WidgetPrefs.loadConfig(context)
            val eventDates = if (config.calendarSyncEnabled) {
                CalendarRepository.getEventDatesForYear(context)
            } else {
                emptySet()
            }

            val bitmap = renderLockScreenBitmap(
                context = context,
                widthPx = w,
                heightPx = h,
                config = config,
                eventDates = eventDates
            )
            val wm = WallpaperManager.getInstance(context)
            wm.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
            bitmap.recycle()
            true
        }.getOrDefault(false)
    }

    private fun drawCenterCrop(canvas: Canvas, source: Bitmap, targetW: Int, targetH: Int) {
        val srcRatio = source.width.toFloat() / source.height.toFloat()
        val dstRatio = targetW.toFloat() / targetH.toFloat()
        val srcRect = if (srcRatio > dstRatio) {
            val croppedW = (source.height * dstRatio).roundToInt()
            val xOff = (source.width - croppedW) / 2
            Rect(xOff, 0, xOff + croppedW, source.height)
        } else {
            val croppedH = (source.width / dstRatio).roundToInt()
            val yOff = (source.height - croppedH) / 2
            Rect(0, yOff, source.width, yOff + croppedH)
        }
        val dstRect = Rect(0, 0, targetW, targetH)
        canvas.drawBitmap(source, srcRect, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))
    }
}
