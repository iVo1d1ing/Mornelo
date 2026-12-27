package com.mornelo.app.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.mornelo.app.bridge.MorneloCoreBridge
import com.mornelo.app.bridge.UpdateCheckResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object AppUpdater {
    const val REPO_OWNER = "iVo1d1ing"
    const val REPO_NAME = "Mornelo"
    const val RELEASES_PAGE_URL = "https://github.com/$REPO_OWNER/$REPO_NAME/releases"
    private const val RELEASES_API_URL = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases?per_page=10"
    private const val PREFS_NAME = "mornelo_updater_prefs"
    private const val KEY_GITHUB_TOKEN = "github_ro_token"

    fun currentVersionName(context: Context): String {
        return runCatching {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            info.versionName ?: "0.3.0"
        }.getOrDefault("0.3.0")
    }

    fun loadSavedToken(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_GITHUB_TOKEN, "") ?: ""
    }

    fun saveToken(context: Context, token: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_GITHUB_TOKEN, token.trim())
            .apply()
    }

    suspend fun checkForUpdates(
        context: Context,
        tokenOverride: String? = null
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val current = currentVersionName(context)
        val token = (tokenOverride ?: loadSavedToken(context)).trim()
        try {
            val conn = (URL(RELEASES_API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12_000
                readTimeout = 15_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Mornelo/$current")
                if (token.isNotEmpty()) {
                    setRequestProperty("Authorization", "Bearer $token")
                }
            }
            val code = conn.responseCode
            val body = runCatching {
                (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader()
                    ?.use { it.readText() }
                    ?: ""
            }.getOrDefault("")
            conn.disconnect()

            when (code) {
                in 200..299 -> MorneloCoreBridge.evaluateReleases(current, body)
                404 -> UpdateCheckResult(
                    status = "error",
                    currentVersion = current,
                    htmlUrl = RELEASES_PAGE_URL,
                    message = "Repo is private or has no accessible releases. Make it public on GitHub or add a read-only token below."
                )
                401 -> UpdateCheckResult(
                    status = "error",
                    currentVersion = current,
                    htmlUrl = RELEASES_PAGE_URL,
                    message = "GitHub token was rejected (401). Check or clear the token below."
                )
                403, 429 -> UpdateCheckResult(
                    status = "error",
                    currentVersion = current,
                    htmlUrl = RELEASES_PAGE_URL,
                    message = "GitHub API rate limit hit ($code). Try again in a few minutes."
                )
                else -> UpdateCheckResult(
                    status = "error",
                    currentVersion = current,
                    htmlUrl = RELEASES_PAGE_URL,
                    message = "Update check failed (HTTP $code)."
                )
            }
        } catch (e: Exception) {
            UpdateCheckResult(
                status = "error",
                currentVersion = current,
                htmlUrl = RELEASES_PAGE_URL,
                message = "Could not reach GitHub: ${e.localizedMessage ?: "Check your internet connection."}"
            )
        }
    }

    /**
     * Streams the release APK safely into cache/updates/, handling GitHub redirects
     * without forwarding Authorization headers across origins.
     */
    suspend fun downloadApk(
        context: Context,
        apkUrl: String,
        apkApiUrl: String,
        apkName: String,
        expectedSizeBytes: Long,
        tokenOverride: String? = null,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = apkName.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "mornelo-update.apk" }
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            val target = File(dir, safeName)
            val temp = File(dir, "$safeName.part")
            val token = (tokenOverride ?: loadSavedToken(context)).trim()

            val targetUrl = if (token.isNotEmpty() && apkUrl.contains("github.com") && apkUrl.contains("/releases/download/") && apkApiUrl.isNotBlank()) {
                apkApiUrl
            } else {
                apkUrl
            }
            var currentUrl = URL(targetUrl)
            var conn: HttpURLConnection? = null
            var hops = 0
            while (hops < 6) {
                val next = (currentUrl.openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    setRequestProperty("Accept", "application/octet-stream")
                    setRequestProperty("User-Agent", "Mornelo/${currentVersionName(context)}")
                    // Only attach Authorization on the original GitHub API/origin host.
                    if (token.isNotEmpty() && (currentUrl.host == "api.github.com" || currentUrl.host == "github.com")) {
                        setRequestProperty("Authorization", "Bearer $token")
                    }
                }
                val code = next.responseCode
                if (code in listOf(301, 302, 303, 307, 308)) {
                    val loc = next.getHeaderField("Location") ?: error("Redirect missing Location header.")
                    next.disconnect()
                    currentUrl = URL(currentUrl, loc)
                    hops++
                    continue
                }
                if (code !in 200..299) {
                    next.disconnect()
                    error("Download failed (HTTP $code).")
                }
                conn = next
                break
            }

            val active = conn ?: error("Too many redirects while downloading APK.")
            val total = active.contentLengthLong.takeIf { it > 0L } ?: expectedSizeBytes.coerceAtLeast(1L)
            active.inputStream.use { input ->
                FileOutputStream(temp).use { output ->
                    val buf = ByteArray(16 * 1024)
                    var readTotal = 0L
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        output.write(buf, 0, n)
                        readTotal += n
                        onProgress((readTotal.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                    }
                }
            }
            active.disconnect()

            // Verify APK/ZIP magic header (PK\x03\x04) before trusting the file.
            val header = ByteArray(4)
            temp.inputStream().use { it.read(header) }
            val isZip = header[0] == 0x50.toByte() && header[1] == 0x4B.toByte() &&
                header[2] == 0x03.toByte() && header[3] == 0x04.toByte()
            if (!isZip || temp.length() < 1024L) {
                temp.delete()
                error("Downloaded file is not a valid APK package.")
            }

            if (target.exists()) target.delete()
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
            onProgress(1f)
            target
        }
    }

    /**
     * Launches Android's system package installer (or Unknown Apps settings if not yet allowed).
     * Returns true if the installer opened, false if permission settings were opened instead.
     */
    fun installApk(context: Context, apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val permIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(permIntent)
            return false
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
        return true
    }

    fun openReleasePage(context: Context, url: String) {
        val target = url.ifBlank { RELEASES_PAGE_URL }
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
