package com.vision.widgetcollections

import android.content.Context
import java.time.LocalDate

enum class GridMode {
    NUMBERS,
    DOTS,
    HEATMAP
}

enum class TimeMode {
    PASSED,
    REMAINING
}

data class WidgetConfig(
    val gridMode: GridMode = GridMode.NUMBERS,
    val timeMode: TimeMode = TimeMode.PASSED,
    val calendarSyncEnabled: Boolean = false,
    val invertColors: Boolean = false,
    val heatmapLevels: Map<LocalDate, Int> = emptyMap(),
    val dateEmojis: Map<LocalDate, String> = emptyMap(),
    val lockScreenEnabled: Boolean = false,
    val lockBgOpacity: Int = 45,
    val lockVerticalPercent: Int = 34,
    val lockHorizontalPercent: Int = 50,
    val lockScalePercent: Int = 86,
    val lockLightText: Boolean = true
)

object WidgetPrefs {
    private const val PREFS_NAME = "widget_collections_prefs"
    private const val KEY_GRID_MODE = "grid_mode"
    private const val KEY_TIME_MODE = "time_mode"
    private const val KEY_CALENDAR_SYNC = "calendar_sync_enabled"
    private const val KEY_INVERT_COLORS = "invert_colors"
    private const val KEY_HEATMAP_PREFIX = "heatmap_"
    private const val KEY_EMOJI_PREFIX = "emoji_"
    private const val KEY_LOCK_ENABLED = "lock_screen_enabled"
    private const val KEY_LOCK_OPACITY = "lock_bg_opacity"
    private const val KEY_LOCK_VERTICAL = "lock_vertical_percent"
    private const val KEY_LOCK_HORIZONTAL = "lock_horizontal_percent"
    private const val KEY_LOCK_SCALE = "lock_scale_percent"
    private const val KEY_LOCK_LIGHT_TEXT = "lock_light_text"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadConfig(context: Context, year: Int = LocalDate.now().year): WidgetConfig {
        val p = prefs(context)
        val gridMode = runCatching {
            GridMode.valueOf(p.getString(KEY_GRID_MODE, GridMode.NUMBERS.name) ?: GridMode.NUMBERS.name)
        }.getOrDefault(GridMode.NUMBERS)

        val timeMode = runCatching {
            TimeMode.valueOf(p.getString(KEY_TIME_MODE, TimeMode.PASSED.name) ?: TimeMode.PASSED.name)
        }.getOrDefault(TimeMode.PASSED)

        val calendarSync = p.getBoolean(KEY_CALENDAR_SYNC, false)
        val invertColors = p.getBoolean(KEY_INVERT_COLORS, false)

        val yearPrefix = "$KEY_HEATMAP_PREFIX$year-"
        val emojiPrefix = "$KEY_EMOJI_PREFIX$year-"
        val heatmap = mutableMapOf<LocalDate, Int>()
        val emojis = mutableMapOf<LocalDate, String>()
        for ((key, value) in p.all) {
            if (key.startsWith(yearPrefix) && value is Int && value > 0) {
                val dateStr = key.removePrefix(KEY_HEATMAP_PREFIX)
                runCatching { LocalDate.parse(dateStr) }.getOrNull()?.let { date ->
                    heatmap[date] = value.coerceIn(1, 4)
                }
            } else if (key.startsWith(emojiPrefix) && value is String && value.isNotBlank()) {
                val dateStr = key.removePrefix(KEY_EMOJI_PREFIX)
                runCatching { LocalDate.parse(dateStr) }.getOrNull()?.let { date ->
                    emojis[date] = value
                }
            }
        }

        return WidgetConfig(
            gridMode = gridMode,
            timeMode = timeMode,
            calendarSyncEnabled = calendarSync,
            invertColors = invertColors,
            heatmapLevels = heatmap,
            dateEmojis = emojis.toSortedMap(),
            lockScreenEnabled = p.getBoolean(KEY_LOCK_ENABLED, false),
            lockBgOpacity = p.getInt(KEY_LOCK_OPACITY, 45).coerceIn(0, 100),
            lockVerticalPercent = p.getInt(KEY_LOCK_VERTICAL, 34).coerceIn(18, 58),
            lockHorizontalPercent = p.getInt(KEY_LOCK_HORIZONTAL, 50).coerceIn(0, 100),
            lockScalePercent = p.getInt(KEY_LOCK_SCALE, 86).coerceIn(50, 100),
            lockLightText = p.getBoolean(KEY_LOCK_LIGHT_TEXT, true)
        )
    }

    fun setLockHorizontalPercent(context: Context, percent: Int) {
        prefs(context).edit().putInt(KEY_LOCK_HORIZONTAL, percent.coerceIn(0, 100)).apply()
    }

    fun setLockScalePercent(context: Context, percent: Int) {
        prefs(context).edit().putInt(KEY_LOCK_SCALE, percent.coerceIn(50, 100)).apply()
    }

    fun setLockLightText(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_LOCK_LIGHT_TEXT, enabled).apply()
    }

    fun setLockScreenEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_LOCK_ENABLED, enabled).apply()
    }

    fun setLockBgOpacity(context: Context, opacity: Int) {
        prefs(context).edit().putInt(KEY_LOCK_OPACITY, opacity.coerceIn(0, 100)).apply()
    }

    fun setLockVerticalPercent(context: Context, percent: Int) {
        prefs(context).edit().putInt(KEY_LOCK_VERTICAL, percent.coerceIn(18, 58)).apply()
    }

    fun setDateEmoji(context: Context, date: LocalDate, emoji: String) {
        val clean = emoji.trim()
        if (clean.isEmpty()) {
            removeDateEmoji(context, date)
        } else {
            prefs(context).edit().putString("$KEY_EMOJI_PREFIX$date", clean).apply()
        }
    }

    fun removeDateEmoji(context: Context, date: LocalDate) {
        prefs(context).edit().remove("$KEY_EMOJI_PREFIX$date").apply()
    }

    fun setGridMode(context: Context, mode: GridMode) {
        prefs(context).edit().putString(KEY_GRID_MODE, mode.name).apply()
    }

    fun setTimeMode(context: Context, mode: TimeMode) {
        prefs(context).edit().putString(KEY_TIME_MODE, mode.name).apply()
    }

    fun setCalendarSyncEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_CALENDAR_SYNC, enabled).apply()
    }

    fun setInvertColors(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_INVERT_COLORS, enabled).apply()
    }

    fun incrementHeatmapToday(context: Context, today: LocalDate = LocalDate.now()): Int {
        val p = prefs(context)
        val key = "$KEY_HEATMAP_PREFIX$today"
        val next = (p.getInt(key, 0) + 1).let { if (it > 4) 0 else it }
        if (next == 0) {
            p.edit().remove(key).apply()
        } else {
            p.edit().putInt(key, next).apply()
        }
        return next
    }

    fun getHeatmapToday(context: Context, today: LocalDate = LocalDate.now()): Int {
        return prefs(context).getInt("$KEY_HEATMAP_PREFIX$today", 0).coerceIn(0, 4)
    }
}
