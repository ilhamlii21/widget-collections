package com.vision.widgetcollections

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object CalendarRepository {

    fun hasCalendarPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun getEventDatesForYear(context: Context, year: Int = LocalDate.now().year): Set<LocalDate> {
        if (!hasCalendarPermission(context)) return emptySet()

        val zone = ZoneId.systemDefault()
        val startMillis = LocalDate.of(year, 1, 1).atStartOfDay(zone).toInstant().toEpochMilli()
        val endMillis = LocalDate.of(year, 12, 31).atTime(23, 59, 59).atZone(zone).toInstant().toEpochMilli()

        val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(uriBuilder, startMillis)
        ContentUris.appendId(uriBuilder, endMillis)

        val projection = arrayOf(
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.ALL_DAY
        )

        val result = HashSet<LocalDate>()
        runCatching {
            context.contentResolver.query(uriBuilder.build(), projection, null, null, null)?.use { cursor ->
                val beginIdx = cursor.getColumnIndex(CalendarContract.Instances.BEGIN)
                val allDayIdx = cursor.getColumnIndex(CalendarContract.Instances.ALL_DAY)
                if (beginIdx < 0) return@use

                while (cursor.moveToNext()) {
                    val begin = cursor.getLong(beginIdx)
                    val isAllDay = allDayIdx >= 0 && cursor.getInt(allDayIdx) == 1
                    val eventZone = if (isAllDay) ZoneId.of("UTC") else zone
                    val date = Instant.ofEpochMilli(begin).atZone(eventZone).toLocalDate()
                    if (date.year == year) {
                        result.add(date)
                    }
                }
            }
        }
        return result
    }
}
