package com.vision.widgetcollections

import android.Manifest
import android.app.DatePickerDialog
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.google.android.material.materialswitch.MaterialSwitch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var tvGreeting: TextView
    private lateinit var tvDateSub: TextView
    private lateinit var tvHeroSub: TextView
    private lateinit var tvBadgeVersion: TextView
    private lateinit var ivPreview: ImageView
    private lateinit var tvStatWeek: TextView
    private lateinit var tvStatMonth: TextView
    private lateinit var tvStatMonthLabel: TextView
    private lateinit var tvStatYear: TextView
    private lateinit var tvCalendarCount: TextView
    private lateinit var weekStripContainer: LinearLayout

    private lateinit var chipGridNumbers: TextView
    private lateinit var chipGridDots: TextView
    private lateinit var chipGridHeatmap: TextView
    private lateinit var chipTimePassed: TextView
    private lateinit var chipTimeRemaining: TextView

    private lateinit var switchInvertColors: MaterialSwitch
    private lateinit var switchCalendarSync: MaterialSwitch
    private lateinit var tvCalendarSubtitle: TextView
    private lateinit var tvHeatmapStatus: TextView
    private lateinit var btnLogHeatmap: TextView
    private lateinit var btnRefreshWidget: TextView
    private lateinit var cardUpdateBanner: LinearLayout
    private lateinit var tvUpdateTitle: TextView
    private lateinit var tvUpdateDesc: TextView
    private lateinit var btnDownloadUpdate: TextView
    private lateinit var btnCheckUpdate: TextView
    private lateinit var btnPickEmojiDate: TextView
    private lateinit var etEmojiInput: EditText
    private lateinit var btnSaveEmoji: TextView
    private lateinit var quickEmojiContainer: LinearLayout
    private lateinit var emojiListContainer: LinearLayout
    private lateinit var switchLockScreen: MaterialSwitch
    private lateinit var lockScreenControls: LinearLayout
    private lateinit var ivLockPreview: ImageView
    private lateinit var btnPickLockPhoto: TextView
    private lateinit var btnResetLockPhoto: TextView
    private lateinit var tvLockOpacityLabel: TextView
    private lateinit var seekLockOpacity: SeekBar
    private lateinit var tvLockPosLabel: TextView
    private lateinit var seekLockPos: SeekBar
    private lateinit var tvLockHorizLabel: TextView
    private lateinit var seekLockHoriz: SeekBar
    private lateinit var tvLockZoomLabel: TextView
    private lateinit var seekLockZoom: SeekBar
    private lateinit var switchLockLightText: MaterialSwitch
    private lateinit var btnApplyLockScreen: TextView
    private lateinit var contentScrollView: ScrollView
    private lateinit var navTabs: List<Pair<TextView, LinearLayout>>
    private var selectedEmojiDate: LocalDate = LocalDate.now()
    private var pendingRelease: ReleaseInfo? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val lockSyncExecutor = Executors.newSingleThreadExecutor()
    private val lockSyncRunnable = Runnable {
        if (WidgetPrefs.loadConfig(this).lockScreenEnabled) {
            val appCtx = applicationContext
            lockSyncExecutor.execute {
                LockScreenManager.applyToLockScreen(appCtx)
            }
        }
    }

    private val pickLockPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = LockScreenManager.saveBackgroundFromUri(this, uri)
            if (saved) {
                Toast.makeText(this, "Foto Lock Screen disimpan", Toast.LENGTH_SHORT).show()
                refreshAll()
            } else {
                Toast.makeText(this, "Gagal membaca foto", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val requestCalendarPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            WidgetPrefs.setCalendarSyncEnabled(this, true)
            switchCalendarSync.isChecked = true
            refreshAll()
        } else {
            WidgetPrefs.setCalendarSyncEnabled(this, false)
            switchCalendarSync.isChecked = false
            Toast.makeText(this, "Izin kalender ditolak", Toast.LENGTH_SHORT).show()
            refreshAll()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true

        setContentView(R.layout.activity_main)

        tvGreeting = findViewById(R.id.tvGreeting)
        tvDateSub = findViewById(R.id.tvDateSub)
        tvHeroSub = findViewById(R.id.tvHeroSub)
        tvBadgeVersion = findViewById(R.id.tvBadgeVersion)
        ivPreview = findViewById(R.id.ivPreview)
        tvStatWeek = findViewById(R.id.tvStatWeek)
        tvStatMonth = findViewById(R.id.tvStatMonth)
        tvStatMonthLabel = findViewById(R.id.tvStatMonthLabel)
        tvStatYear = findViewById(R.id.tvStatYear)
        tvCalendarCount = findViewById(R.id.tvCalendarCount)
        weekStripContainer = findViewById(R.id.weekStripContainer)

        chipGridNumbers = findViewById(R.id.chipGridNumbers)
        chipGridDots = findViewById(R.id.chipGridDots)
        chipGridHeatmap = findViewById(R.id.chipGridHeatmap)
        chipTimePassed = findViewById(R.id.chipTimePassed)
        chipTimeRemaining = findViewById(R.id.chipTimeRemaining)

        switchInvertColors = findViewById(R.id.switchInvertColors)
        switchCalendarSync = findViewById(R.id.switchCalendarSync)
        tvCalendarSubtitle = findViewById(R.id.tvCalendarSubtitle)
        tvHeatmapStatus = findViewById(R.id.tvHeatmapStatus)
        btnLogHeatmap = findViewById(R.id.btnLogHeatmap)
        btnRefreshWidget = findViewById(R.id.btnRefreshWidget)
        cardUpdateBanner = findViewById(R.id.cardUpdateBanner)
        tvUpdateTitle = findViewById(R.id.tvUpdateTitle)
        tvUpdateDesc = findViewById(R.id.tvUpdateDesc)
        btnDownloadUpdate = findViewById(R.id.btnDownloadUpdate)
        btnCheckUpdate = findViewById(R.id.btnCheckUpdate)
        btnPickEmojiDate = findViewById(R.id.btnPickEmojiDate)
        etEmojiInput = findViewById(R.id.etEmojiInput)
        btnSaveEmoji = findViewById(R.id.btnSaveEmoji)
        quickEmojiContainer = findViewById(R.id.quickEmojiContainer)
        emojiListContainer = findViewById(R.id.emojiListContainer)
        switchLockScreen = findViewById(R.id.switchLockScreen)
        lockScreenControls = findViewById(R.id.lockScreenControls)
        ivLockPreview = findViewById(R.id.ivLockPreview)
        btnPickLockPhoto = findViewById(R.id.btnPickLockPhoto)
        btnResetLockPhoto = findViewById(R.id.btnResetLockPhoto)
        tvLockOpacityLabel = findViewById(R.id.tvLockOpacityLabel)
        seekLockOpacity = findViewById(R.id.seekLockOpacity)
        tvLockPosLabel = findViewById(R.id.tvLockPosLabel)
        seekLockPos = findViewById(R.id.seekLockPos)
        tvLockHorizLabel = findViewById(R.id.tvLockHorizLabel)
        seekLockHoriz = findViewById(R.id.seekLockHoriz)
        tvLockZoomLabel = findViewById(R.id.tvLockZoomLabel)
        seekLockZoom = findViewById(R.id.seekLockZoom)
        switchLockLightText = findViewById(R.id.switchLockLightText)
        btnApplyLockScreen = findViewById(R.id.btnApplyLockScreen)
        contentScrollView = findViewById(R.id.contentScrollView)
        navTabs = listOf(
            findViewById<TextView>(R.id.navTabWidget) to findViewById(R.id.sectionWidget),
            findViewById<TextView>(R.id.navTabConfig) to findViewById(R.id.sectionConfig),
            findViewById<TextView>(R.id.navTabEmoji) to findViewById(R.id.sectionEmoji),
            findViewById<TextView>(R.id.navTabLock) to findViewById(R.id.sectionLock),
            findViewById<TextView>(R.id.navTabGuide) to findViewById(R.id.sectionGuide)
        )
        setupNavTabs()

        val initialConfig = WidgetPrefs.loadConfig(this)
        switchInvertColors.isChecked = initialConfig.invertColors
        switchCalendarSync.isChecked =
            initialConfig.calendarSyncEnabled && CalendarRepository.hasCalendarPermission(this)
        switchLockScreen.isChecked = initialConfig.lockScreenEnabled
        switchLockLightText.isChecked = initialConfig.lockLightText
        seekLockOpacity.progress = initialConfig.lockBgOpacity
        seekLockPos.progress = (initialConfig.lockVerticalPercent - 18).coerceIn(0, 40)
        seekLockHoriz.progress = initialConfig.lockHorizontalPercent.coerceIn(0, 100)
        seekLockZoom.progress = (initialConfig.lockScalePercent - 50).coerceIn(0, 50)

        chipGridNumbers.setOnClickListener {
            WidgetPrefs.setGridMode(this, GridMode.NUMBERS)
            refreshAll()
        }
        chipGridDots.setOnClickListener {
            WidgetPrefs.setGridMode(this, GridMode.DOTS)
            refreshAll()
        }
        chipGridHeatmap.setOnClickListener {
            WidgetPrefs.setGridMode(this, GridMode.HEATMAP)
            refreshAll()
        }

        chipTimePassed.setOnClickListener {
            WidgetPrefs.setTimeMode(this, TimeMode.PASSED)
            refreshAll()
        }
        chipTimeRemaining.setOnClickListener {
            WidgetPrefs.setTimeMode(this, TimeMode.REMAINING)
            refreshAll()
        }

        switchInvertColors.setOnCheckedChangeListener { _, isChecked ->
            WidgetPrefs.setInvertColors(this, isChecked)
            refreshAll()
        }

        switchCalendarSync.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (CalendarRepository.hasCalendarPermission(this)) {
                    WidgetPrefs.setCalendarSyncEnabled(this, true)
                    refreshAll()
                } else {
                    requestCalendarPermission.launch(Manifest.permission.READ_CALENDAR)
                }
            } else {
                WidgetPrefs.setCalendarSyncEnabled(this, false)
                refreshAll()
            }
        }

        btnLogHeatmap.setOnClickListener {
            val newLevel = WidgetPrefs.incrementHeatmapToday(this)
            Toast.makeText(this, "Heatmap hari ini: Level $newLevel/4", Toast.LENGTH_SHORT).show()
            refreshAll()
        }

        btnRefreshWidget.setOnClickListener {
            refreshAll()
            Toast.makeText(this, "Widget disinkronkan", Toast.LENGTH_SHORT).show()
        }

        setupQuickEmojiChips()
        updateSelectedEmojiDateLabel()

        btnPickEmojiDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    selectedEmojiDate = LocalDate.of(year, month + 1, dayOfMonth)
                    updateSelectedEmojiDateLabel()
                },
                selectedEmojiDate.year,
                selectedEmojiDate.monthValue - 1,
                selectedEmojiDate.dayOfMonth
            ).show()
        }

        btnSaveEmoji.setOnClickListener {
            val emoji = etEmojiInput.text?.toString()?.trim().orEmpty()
            if (emoji.isEmpty()) {
                Toast.makeText(this, "Masukkan atau pilih emoji dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            WidgetPrefs.setDateEmoji(this, selectedEmojiDate, emoji)
            etEmojiInput.setText("")
            Toast.makeText(this, "Emoji $emoji disimpan untuk $selectedEmojiDate", Toast.LENGTH_SHORT).show()
            refreshAll()
        }

        switchLockScreen.setOnCheckedChangeListener { _, isChecked ->
            WidgetPrefs.setLockScreenEnabled(this, isChecked)
            refreshAll()
        }

        switchLockLightText.setOnCheckedChangeListener { _, isChecked ->
            WidgetPrefs.setLockLightText(this, isChecked)
            refreshLockPreviewOnly()
            scheduleLockScreenAutoSync()
        }

        btnPickLockPhoto.setOnClickListener {
            pickLockPhotoLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        btnResetLockPhoto.setOnClickListener {
            LockScreenManager.clearBackground(this)
            Toast.makeText(this, "Background dikembalikan ke hitam polos", Toast.LENGTH_SHORT).show()
            refreshAll()
        }

        seekLockOpacity.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    WidgetPrefs.setLockBgOpacity(this@MainActivity, progress)
                    refreshLockPreviewOnly()
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {
                scheduleLockScreenAutoSync()
            }
        })

        seekLockPos.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    WidgetPrefs.setLockVerticalPercent(this@MainActivity, progress + 18)
                    refreshLockPreviewOnly()
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {
                scheduleLockScreenAutoSync()
            }
        })

        seekLockHoriz.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    WidgetPrefs.setLockHorizontalPercent(this@MainActivity, progress)
                    refreshLockPreviewOnly()
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {
                scheduleLockScreenAutoSync()
            }
        })

        seekLockZoom.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    WidgetPrefs.setLockScalePercent(this@MainActivity, progress + 50)
                    refreshLockPreviewOnly()
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {
                scheduleLockScreenAutoSync()
            }
        })

        btnApplyLockScreen.setOnClickListener {
            btnApplyLockScreen.isEnabled = false
            btnApplyLockScreen.text = "Memasang..."
            Thread {
                val ok = LockScreenManager.applyToLockScreen(applicationContext)
                runOnUiThread {
                    btnApplyLockScreen.isEnabled = true
                    btnApplyLockScreen.text = "Pasang ke Lock Screen Sekarang"
                    Toast.makeText(
                        this,
                        if (ok) "Lock Screen berhasil diperbarui!" else "Gagal memasang Lock Screen",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }.start()
        }

        btnCheckUpdate.setOnClickListener {
            checkGithubUpdates(manual = true)
        }

        btnDownloadUpdate.setOnClickListener {
            val release = pendingRelease ?: return@setOnClickListener
            btnDownloadUpdate.isEnabled = false
            btnDownloadUpdate.text = "0%"
            UpdateChecker.downloadAndInstall(
                context = this,
                release = release,
                onProgress = { pct -> btnDownloadUpdate.text = "$pct%" },
                onComplete = {
                    btnDownloadUpdate.isEnabled = true
                    btnDownloadUpdate.text = "Install"
                },
                onError = { err ->
                    btnDownloadUpdate.isEnabled = true
                    btnDownloadUpdate.text = "Update"
                    Toast.makeText(this, err, Toast.LENGTH_LONG).show()
                }
            )
        }

        refreshAll(syncLockScreen = false)
        checkGithubUpdates(manual = false)
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(lockSyncRunnable)
        super.onDestroy()
    }

    private fun checkGithubUpdates(manual: Boolean) {
        if (manual) {
            btnCheckUpdate.text = "Mengecek..."
            btnCheckUpdate.isEnabled = false
        }
        UpdateChecker.checkForUpdate(
            onResult = { release ->
                btnCheckUpdate.text = "Cek Update"
                btnCheckUpdate.isEnabled = true
                if (release != null) {
                    pendingRelease = release
                    cardUpdateBanner.visibility = View.VISIBLE
                    tvUpdateTitle.text = "Update v${release.versionName} tersedia"
                    tvUpdateDesc.text = release.notes.ifBlank {
                        "Tap Update untuk mengunduh & memasang versi terbaru."
                    }.lineSequence().firstOrNull().orEmpty()
                } else {
                    pendingRelease = null
                    cardUpdateBanner.visibility = View.GONE
                    if (manual) {
                        Toast.makeText(this, "Sudah versi terbaru (v${BuildConfig.VERSION_NAME})", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onError = { err ->
                btnCheckUpdate.text = "Cek Update"
                btnCheckUpdate.isEnabled = true
                if (manual) {
                    Toast.makeText(this, "Gagal cek update: $err", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun scheduleLockScreenAutoSync() {
        mainHandler.removeCallbacks(lockSyncRunnable)
        if (WidgetPrefs.loadConfig(this).lockScreenEnabled) {
            mainHandler.postDelayed(lockSyncRunnable, 400L)
        }
    }

    private fun refreshAll(syncLockScreen: Boolean = true) {
        val today = LocalDate.now()
        val stats = YearProgressRenderer.computeStats(today)
        val config = WidgetPrefs.loadConfig(this, today.year)
        val eventDates = if (config.calendarSyncEnabled) {
            CalendarRepository.getEventDatesForYear(this, today.year)
        } else {
            emptySet()
        }

        // Greeting & header text
        val hour = LocalTime.now().hour
        tvGreeting.text = when (hour) {
            in 4..11 -> "Good Morning"
            in 12..17 -> "Good Afternoon"
            else -> "Good Evening"
        }
        val dateFmt = DateTimeFormatter.ofPattern("EEE, MMM d • yyyy", Locale.ENGLISH)
        tvDateSub.text = today.format(dateFmt)
        tvHeroSub.text = "${stats.dayOfYear} days passed • ${stats.yearDaysLeft} days left in ${stats.year}"
        tvBadgeVersion.text = "v${BuildConfig.VERSION_NAME}"

        // Live preview bitmap
        ivPreview.setImageBitmap(
            YearProgressRenderer.renderBitmap(
                config = config,
                eventDates = eventDates
            )
        )

        // Hero stat pills
        val isRemaining = config.timeMode == TimeMode.REMAINING
        tvStatWeek.text = "${if (isRemaining) 100 - stats.weekPercent else stats.weekPercent}%"
        tvStatMonth.text = "${if (isRemaining) 100 - stats.monthPercent else stats.monthPercent}%"
        tvStatMonthLabel.text = stats.monthName
        tvStatYear.text = "${if (isRemaining) 100 - stats.yearPercent else stats.yearPercent}%"

        // Update Week Strip
        renderWeekStrip(today, eventDates)

        // Update Grid Style chips
        updateGridChips(config.gridMode)

        // Update Time Mode chips
        updateTimeChips(config.timeMode)

        // Update Saved Emoji Dates list
        renderEmojiList(config.dateEmojis)

        // Update Lock Screen section
        lockScreenControls.visibility = if (config.lockScreenEnabled) View.VISIBLE else View.GONE
        if (config.lockScreenEnabled) {
            refreshLockPreviewOnly(config, eventDates)
        }

        // Heatmap card & calendar subtitle
        val todayLevel = WidgetPrefs.getHeatmapToday(this, today)
        tvHeatmapStatus.text = "Level $todayLevel / 4 hari ini • Tap untuk catat"
        tvCalendarSubtitle.text = if (config.calendarSyncEnabled) {
            "Aktif • ${eventDates.size} hari dengan jadwal di ${stats.year}"
        } else {
            "Tandai tanggal yang ada jadwal dengan titik biru"
        }
        tvCalendarCount.text = if (config.calendarSyncEnabled) {
            "${eventDates.size} events"
        } else {
            "Week ${stats.dayOfWeek}/7"
        }

        // Push update to Home Screen widgets
        val mgr = AppWidgetManager.getInstance(this)
        val ids = mgr.getAppWidgetIds(ComponentName(this, YearWidgetProvider::class.java))
        if (ids.isNotEmpty()) {
            sendBroadcast(
                Intent(this, YearWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
            )
        }

        if (syncLockScreen && config.lockScreenEnabled) {
            scheduleLockScreenAutoSync()
        }
    }

    private fun renderWeekStrip(today: LocalDate, eventDates: Set<LocalDate>) {
        weekStripContainer.removeAllViews()
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val density = resources.displayMetrics.density

        for (i in 0 until 7) {
            val date = monday.plusDays(i.toLong())
            val isToday = date == today
            val hasEvent = date in eventDates

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setBackgroundResource(if (isToday) R.drawable.bg_day_today else R.drawable.bg_day_normal)
                val padV = (10 * density).toInt()
                setPadding(0, padV, 0, padV)
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    if (i < 6) marginEnd = (6 * density).toInt()
                }
            }

            val tvDow = TextView(this).apply {
                text = if (isToday) "Today" else date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                textSize = 10f
                setTextColor(if (isToday) Color.parseColor("#D1D5DB") else Color.parseColor("#6B7280"))
                gravity = Gravity.CENTER
            }

            val tvDay = TextView(this).apply {
                text = date.dayOfMonth.toString()
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(if (isToday) Color.WHITE else Color.parseColor("#14151A"))
                gravity = Gravity.CENTER
                setPadding(0, (3 * density).toInt(), 0, (2 * density).toInt())
            }

            val tvDot = TextView(this).apply {
                text = if (isToday || hasEvent) "●" else ""
                textSize = 8f
                setTextColor(
                    when {
                        isToday -> Color.parseColor("#FF5A1F")
                        hasEvent -> Color.parseColor("#38BDF8")
                        else -> Color.TRANSPARENT
                    }
                )
                gravity = Gravity.CENTER
            }

            card.addView(tvDow)
            card.addView(tvDay)
            card.addView(tvDot)
            weekStripContainer.addView(card)
        }
    }

    private fun updateGridChips(mode: GridMode) {
        val pairs = listOf(
            chipGridNumbers to (mode == GridMode.NUMBERS),
            chipGridDots to (mode == GridMode.DOTS),
            chipGridHeatmap to (mode == GridMode.HEATMAP)
        )
        for ((chip, active) in pairs) {
            chip.setBackgroundResource(if (active) R.drawable.bg_pill_lime else R.drawable.bg_pill_white)
            chip.setTextColor(Color.parseColor("#14151A"))
        }
    }

    private fun updateTimeChips(mode: TimeMode) {
        val passedActive = mode == TimeMode.PASSED
        chipTimePassed.setBackgroundResource(if (passedActive) R.drawable.bg_pill_black else R.drawable.bg_pill_white)
        chipTimePassed.setTextColor(if (passedActive) Color.WHITE else Color.parseColor("#14151A"))

        chipTimeRemaining.setBackgroundResource(if (!passedActive) R.drawable.bg_pill_black else R.drawable.bg_pill_white)
        chipTimeRemaining.setTextColor(if (!passedActive) Color.WHITE else Color.parseColor("#14151A"))
    }

    private fun updateSelectedEmojiDateLabel() {
        val fmt = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
        btnPickEmojiDate.text = selectedEmojiDate.format(fmt)
    }

    private fun refreshLockPreviewOnly(
        config: WidgetConfig = WidgetPrefs.loadConfig(this),
        eventDates: Set<LocalDate> = if (config.calendarSyncEnabled) {
            CalendarRepository.getEventDatesForYear(this)
        } else {
            emptySet()
        }
    ) {
        tvLockOpacityLabel.text = "Transparansi Kartu: ${config.lockBgOpacity}%"
        tvLockPosLabel.text = "Posisi Atas - Bawah: ${config.lockVerticalPercent}%"
        tvLockHorizLabel.text = "Posisi Kiri - Kanan: ${config.lockHorizontalPercent}%"
        tvLockZoomLabel.text = "Ukuran (Zoom): ${config.lockScalePercent}%"
        ivLockPreview.setImageBitmap(
            LockScreenManager.renderLockScreenBitmap(
                context = this,
                widthPx = 540,
                heightPx = 960,
                config = config,
                eventDates = eventDates
            )
        )
    }

    private fun setupQuickEmojiChips() {
        quickEmojiContainer.removeAllViews()
        val presets = listOf("🎂", "🎄", "✈️", "❤️", "🏆", "⚡", "🎉")
        val density = resources.displayMetrics.density
        presets.forEachIndexed { idx, emoji ->
            val chip = TextView(this).apply {
                text = emoji
                textSize = 16f
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.bg_pill_white)
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    (36 * density).toInt(),
                    1f
                ).apply {
                    if (idx < presets.lastIndex) marginEnd = (6 * density).toInt()
                }
                setOnClickListener {
                    etEmojiInput.setText(emoji)
                    etEmojiInput.setSelection(emoji.length)
                }
            }
            quickEmojiContainer.addView(chip)
        }
    }

    private fun renderEmojiList(dateEmojis: Map<LocalDate, String>) {
        emojiListContainer.removeAllViews()
        val density = resources.displayMetrics.density
        if (dateEmojis.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "Belum ada emoji tanggal yang disimpan."
                textSize = 12f
                setTextColor(Color.parseColor("#9CA3AF"))
                setPadding(0, (4 * density).toInt(), 0, 0)
            }
            emojiListContainer.addView(emptyTv)
            return
        }

        val fmt = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
        for ((date, emoji) in dateEmojis) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundResource(R.drawable.bg_pill_white)
                val padH = (12 * density).toInt()
                val padV = (8 * density).toInt()
                setPadding(padH, padV, padH, padV)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = (6 * density).toInt()
                }
            }

            val tvInfo = TextView(this).apply {
                text = "$emoji   ${date.format(fmt)}"
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#14151A"))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val btnDel = TextView(this).apply {
                text = "Hapus"
                textSize = 11f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#EF4444"))
                setPadding((8 * density).toInt(), (4 * density).toInt(), (4 * density).toInt(), (4 * density).toInt())
                setOnClickListener {
                    WidgetPrefs.removeDateEmoji(this@MainActivity, date)
                    refreshAll()
                }
            }

            row.addView(tvInfo)
            row.addView(btnDel)
            emojiListContainer.addView(row)
        }
    }

    private fun setupNavTabs() {
        navTabs.forEachIndexed { index, (tab, _) ->
            tab.setOnClickListener { selectNavTab(index) }
        }
        selectNavTab(0)
    }

    private fun selectNavTab(selectedIndex: Int) {
        navTabs.forEachIndexed { index, (tab, section) ->
            val active = index == selectedIndex
            section.visibility = if (active) View.VISIBLE else View.GONE
            tab.setBackgroundResource(if (active) R.drawable.bg_pill_black else R.drawable.bg_pill_white)
            tab.setTextColor(Color.parseColor(if (active) "#FFFFFF" else "#14151A"))
        }
        contentScrollView.scrollTo(0, 0)
    }
}
