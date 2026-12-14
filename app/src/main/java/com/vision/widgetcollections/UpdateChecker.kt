package com.vision.widgetcollections

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val versionName: String,
    val tagName: String,
    val notes: String,
    val apkDownloadUrl: String
)

object UpdateChecker {

    const val GITHUB_OWNER = "ilhamlii21"
    const val GITHUB_REPO = "widget-collections"

    private val mainHandler = Handler(Looper.getMainLooper())

    fun checkForUpdate(
        currentVersion: String = BuildConfig.VERSION_NAME,
        onResult: (ReleaseInfo?) -> Unit,
        onError: (String) -> Unit
    ) {
        Thread {
            try {
                val apiUrl = "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
                val conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "WidgetCollections-Android")
                }

                val code = conn.responseCode
                if (code == 404) {
                    mainHandler.post { onResult(null) }
                    return@Thread
                }
                if (code !in 200..299) {
                    mainHandler.post { onError("HTTP $code") }
                    return@Thread
                }

                val body = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()

                val json = JSONObject(body)
                val tagName = json.optString("tag_name", "").trim()
                val remoteVersion = tagName.removePrefix("v").removePrefix("V").trim()
                val notes = json.optString("body", "").trim()

                var apkUrl = ""
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.getJSONObject(i)
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkUrl = asset.optString("browser_download_url", "")
                            break
                        }
                    }
                }

                if (remoteVersion.isNotEmpty() && apkUrl.isNotEmpty() && isNewerVersion(remoteVersion, currentVersion)) {
                    val info = ReleaseInfo(
                        versionName = remoteVersion,
                        tagName = tagName,
                        notes = notes,
                        apkDownloadUrl = apkUrl
                    )
                    mainHandler.post { onResult(info) }
                } else {
                    mainHandler.post { onResult(null) }
                }
            } catch (e: Exception) {
                mainHandler.post { onError(e.message ?: "Gagal memeriksa update") }
            }
        }.start()
    }

    fun downloadAndInstall(
        context: Context,
        release: ReleaseInfo,
        onProgress: (Int) -> Unit,
        onComplete: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!context.packageManager.canRequestPackageInstalls()) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            onError("Izinkan 'Install unknown apps' dulu, lalu tekan Update lagi.")
            return
        }

        Thread {
            try {
                val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
                updatesDir.listFiles()?.forEach { it.delete() }
                val apkFile = File(updatesDir, "widgetcollectionsv${release.versionName}.apk")

                val conn = (URL(release.apkDownloadUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 15000
                    readTimeout = 30000
                    setRequestProperty("User-Agent", "WidgetCollections-Android")
                }

                if (conn.responseCode !in 200..299) {
                    mainHandler.post { onError("Gagal download APK (HTTP ${conn.responseCode})") }
                    return@Thread
                }

                val totalBytes = conn.contentLengthLong
                var downloaded = 0L
                val buffer = ByteArray(8192)

                conn.inputStream.use { input ->
                    FileOutputStream(apkFile).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalBytes > 0) {
                                val pct = ((downloaded * 100) / totalBytes).toInt().coerceIn(0, 100)
                                mainHandler.post { onProgress(pct) }
                            }
                        }
                    }
                }
                conn.disconnect()

                mainHandler.post {
                    onComplete()
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        apkFile
                    )
                    val installIntent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/vnd.android.package-archive")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(installIntent)
                }
            } catch (e: Exception) {
                mainHandler.post { onError(e.message ?: "Gagal mengunduh update") }
            }
        }.start()
    }

    internal fun isNewerVersion(remote: String, current: String): Boolean {
        val rParts = remote.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val cParts = current.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }
}
