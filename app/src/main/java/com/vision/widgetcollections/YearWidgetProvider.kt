package com.vision.widgetcollections

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews

class YearWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, YearWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                onUpdate(context, mgr, ids)
            }
            if (WidgetPrefs.loadConfig(context).lockScreenEnabled) {
                Thread { LockScreenManager.applyToLockScreen(context.applicationContext) }.start()
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            renderAndPush(context, appWidgetManager, appWidgetId, options)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        renderAndPush(context, appWidgetManager, appWidgetId, newOptions)
    }

    private fun renderAndPush(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        options: Bundle?
    ) {
        val minW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 300) ?: 300
        val maxH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 260) ?: 260
        val minH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 240) ?: 240

        // Gunakan lebar & tinggi aktual widget agar rasio gambar 1:1 dengan ukuran di Home Screen
        val dpW = minW.coerceAtLeast(180)
        val dpH = ((minH + maxH) / 2).coerceAtLeast(140)
        val scale = 2.6f
        val pxW = (dpW * scale).toInt().coerceIn(520, 1400)
        val pxH = (dpH * scale).toInt().coerceIn(420, 1400)

        val config = WidgetPrefs.loadConfig(context)
        val eventDates = if (config.calendarSyncEnabled) {
            CalendarRepository.getEventDatesForYear(context)
        } else {
            emptySet()
        }

        val bitmap = YearProgressRenderer.renderBitmap(
            widthPx = pxW,
            heightPx = pxH,
            config = config,
            eventDates = eventDates
        )
        val openAppIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val views = RemoteViews(context.packageName, R.layout.widget_year)
        views.setImageViewBitmap(R.id.year_widget_image, bitmap)
        views.setOnClickPendingIntent(R.id.year_widget_image, openAppIntent)
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
