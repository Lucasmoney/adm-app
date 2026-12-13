package com.admlabs.adm.core.updater

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import com.admlabs.adm.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

data class AppReleaseInfo(
    val tagName: String,
    val cleanVersion: String,
    val title: String,
    val notes: String,
    val apkUrl: String,
    val apkName: String,
    val htmlUrl: String
)

/**
 * Checks GitHub Releases (Lucasmoney/adm-app) for newer signed APKs, downloads with live progress,
 * and launches Android's native Package Installer via FileProvider for 1-tap in-place upgrades.
 */
object GitHubAppUpdater {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun isNewerVersion(remoteVersion: String, localVersion: String): Boolean {
        val r = remoteVersion.removePrefix("v").removePrefix("V").split(".").map { it.toIntOrNull() ?: 0 }
        val l = localVersion.removePrefix("v").removePrefix("V").split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(r.size, l.size)
        for (i in 0 until maxLen) {
            val rv = r.getOrElse(i) { 0 }
            val lv = l.getOrElse(i) { 0 }
            if (rv > lv) return true
            if (rv < lv) return false
        }
        return false
    }

    suspend fun checkLatestRelease(): AppReleaseInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val url = "https://api.github.com/repos/${BuildConfig.GITHUB_REPO}/releases/latest"
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "ADM-Android/${BuildConfig.VERSION_NAME}")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string() ?: return@use null
                val json = JSONObject(body)
                val tag = json.optString("tag_name", "").trim()
                val cleanVer = tag.removePrefix("v").removePrefix("V")
                if (cleanVer.isBlank() || !isNewerVersion(cleanVer, BuildConfig.VERSION_NAME)) {
                    return@use null
                }
                val assets = json.optJSONArray("assets")
                var apkUrl = ""
                var apkName = "adm-update.apk"
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val a = assets.getJSONObject(i)
                        val name = a.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkUrl = a.optString("browser_download_url", "")
                            apkName = name
                            break
                        }
                    }
                }
                if (apkUrl.isBlank()) return@use null
                AppReleaseInfo(
                    tagName = tag,
                    cleanVersion = cleanVer,
                    title = json.optString("name", "ADM $tag").ifBlank { "ADM $tag" },
                    notes = json.optString("body", "Melhorias e novidades disponíveis no GitHub!").ifBlank { "Nova versão pronta para instalar." },
                    apkUrl = apkUrl,
                    apkName = apkName,
                    htmlUrl = json.optString("html_url", "https://github.com/${BuildConfig.GITHUB_REPO}/releases")
                )
            }
        }.getOrNull()
    }

    suspend fun downloadApk(
        context: Context,
        release: AppReleaseInfo,
        onProgress: (Float) -> Unit
    ): File? = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url(release.apkUrl)
                .header("User-Agent", "ADM-Android/${BuildConfig.VERSION_NAME}")
                .build()
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.cacheDir
            val outFile = File(dir, "adm-update-${release.cleanVersion}.apk")
            if (outFile.exists()) outFile.delete()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val respBody = resp.body ?: return@use null
                val totalBytes = respBody.contentLength()
                respBody.byteStream().use { input ->
                    FileOutputStream(outFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var copied = 0L
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            copied += read
                            if (totalBytes > 0L) {
                                onProgress((copied.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                        output.flush()
                    }
                }
                onProgress(1f)
                outFile
            }
        }.getOrNull()
    }

    fun installApk(context: Context, apkFile: File): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            return "Ative 'Permitir desta fonte' e toque em Baixar e Instalar novamente."
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
        return null
    }
}
