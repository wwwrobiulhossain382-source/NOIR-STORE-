package com.example.engine

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.StatFs
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.data.local.DownloadDao
import com.example.data.local.DownloadTaskStatus
import com.example.data.local.LocalDownloadEntity
import com.example.data.local.NoirSettingsRepository
import com.example.data.model.StoreApplication
import com.example.data.remote.CatalogRepository
import com.example.data.remote.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

sealed interface InstallHandoffResult {
    data object LaunchedInstaller : InstallHandoffResult
    data object RequiresInstallPermission : InstallHandoffResult
    data class Failed(val message: String) : InstallHandoffResult
}

class DownloadEngine(
    private val context: Context,
    private val downloadDao: DownloadDao,
    private val settingsRepository: NoirSettingsRepository,
    private val apkInspector: ApkInspector,
    private val catalogRepository: CatalogRepository,
    private val userRepository: UserRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJobs = ConcurrentHashMap<String, Job>()

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val apkDir: File
        get() = File(context.filesDir, "apks").apply { mkdirs() }

    private val _pendingInstallQueue = MutableStateFlow<List<String>>(emptyList())
    val pendingInstallQueue: StateFlow<List<String>> = _pendingInstallQueue.asStateFlow()

    val downloadsFlow: Flow<List<LocalDownloadEntity>> = downloadDao.observeAllDownloads()

    fun startDownload(app: StoreApplication) {
        val url = app.apkDownloadUrl?.trim().orEmpty()
        val releaseId = app.currentReleaseId?.takeIf { it.isNotBlank() } ?: "${app.id}_v${app.currentVersionCode}"
        val sha256 = app.sha256Checksum?.trim().orEmpty()
        if (!app.isPublishedAndDownloadable || url.isBlank()) return

        val downloadId = releaseId
        if (activeJobs[downloadId]?.isActive == true) return

        val job = scope.launch {
            val existing = downloadDao.getById(downloadId)
            val now = System.currentTimeMillis()

            // Avoid recreating duplicate completed & verified downloads
            if (existing != null &&
                existing.taskStatus == DownloadTaskStatus.COMPLETED &&
                !existing.localFilePath.isNullOrBlank() &&
                File(existing.localFilePath).exists()
            ) {
                return@launch
            }

            val settings = settingsRepository.settingsFlow.first()
            if (settings.wifiOnlyDownloads && !isOnUnmeteredWifi()) {
                downloadDao.upsert(
                    createEntity(
                        downloadId = downloadId,
                        app = app,
                        releaseId = releaseId,
                        url = url,
                        sha256 = sha256,
                        status = DownloadTaskStatus.PAUSED,
                        downloadedBytes = existing?.downloadedBytes ?: 0L,
                        localFilePath = existing?.localFilePath,
                        errorMessage = "Paused: Wi-Fi-only download preference is enabled.",
                        createdAtMs = existing?.createdAtMs ?: now
                    )
                )
                return@launch
            }

            val targetFile = apkInspector.safeResolveInDir(apkDir, "${downloadId}.apk")
            val availableBytes = StatFs(apkDir.absolutePath).availableBytes
            if (app.apkFileSize > 0L && availableBytes < app.apkFileSize + 20L * 1024L * 1024L) {
                downloadDao.upsert(
                    createEntity(
                        downloadId = downloadId,
                        app = app,
                        releaseId = releaseId,
                        url = url,
                        sha256 = sha256,
                        status = DownloadTaskStatus.FAILED,
                        downloadedBytes = 0L,
                        localFilePath = null,
                        errorMessage = "Insufficient device storage for ${formatBytes(app.apkFileSize)}.",
                        createdAtMs = existing?.createdAtMs ?: now
                    )
                )
                return@launch
            }

            try {
                if (url.startsWith("local://")) {
                    val stagedPath = url.removePrefix("local://")
                    val stagedFile = File(stagedPath)
                    val stagingRoot = File(context.filesDir, "admin_staging").canonicalPath + File.separator
                    if (!stagedFile.canonicalPath.startsWith(stagingRoot) || !stagedFile.exists()) {
                        throw IllegalStateException("Local staged APK is no longer present on device.")
                    }
                    copyLocalWithProgress(downloadId, app, releaseId, url, sha256, stagedFile, targetFile, existing?.createdAtMs ?: now)
                } else {
                    if (!url.startsWith("https://", ignoreCase = true)) {
                        throw IllegalArgumentException("Blocked insecure APK URL. HTTPS is mandatory.")
                    }
                    downloadRemoteHttps(downloadId, app, releaseId, url, sha256, targetFile, existing?.createdAtMs ?: now)
                }

                // Verify SHA-256 & APK manifest
                downloadDao.upsert(
                    createEntity(
                        downloadId = downloadId,
                        app = app,
                        releaseId = releaseId,
                        url = url,
                        sha256 = sha256,
                        status = DownloadTaskStatus.VERIFYING,
                        downloadedBytes = targetFile.length(),
                        localFilePath = targetFile.absolutePath,
                        errorMessage = null,
                        createdAtMs = existing?.createdAtMs ?: now
                    ).copy(totalBytes = targetFile.length())
                )

                val actualSha = apkInspector.computeSha256(targetFile)
                if (!actualSha.equals(sha256, ignoreCase = true)) {
                    targetFile.delete()
                    throw SecurityException("SHA-256 integrity verification failed. Downloaded APK was discarded.")
                }

                val inspected = apkInspector.inspectLocalApkFile(targetFile).getOrThrow()
                if (inspected.packageName != app.packageName) {
                    targetFile.delete()
                    throw SecurityException("Package mismatch: expected ${app.packageName}, got ${inspected.packageName}.")
                }

                downloadDao.upsert(
                    createEntity(
                        downloadId = downloadId,
                        app = app,
                        releaseId = releaseId,
                        url = url,
                        sha256 = sha256,
                        status = DownloadTaskStatus.COMPLETED,
                        downloadedBytes = targetFile.length(),
                        localFilePath = targetFile.absolutePath,
                        errorMessage = null,
                        createdAtMs = existing?.createdAtMs ?: now
                    ).copy(totalBytes = targetFile.length(), speedBytesPerSec = 0L)
                )

                catalogRepository.incrementDownloadCount(app.id)
                userRepository.recordCloudDownloadHistory(
                    recordId = downloadId,
                    appId = app.id,
                    releaseId = releaseId,
                    appName = app.appName,
                    packageName = app.packageName,
                    versionName = app.currentVersionName,
                    versionCode = app.currentVersionCode,
                    fileSize = targetFile.length(),
                    sha256Checksum = sha256,
                    status = "COMPLETED"
                )
            } catch (e: CancellationException) {
                val current = downloadDao.getById(downloadId)
                if (current != null && current.taskStatus != DownloadTaskStatus.PAUSED && current.taskStatus != DownloadTaskStatus.CANCELLED) {
                    downloadDao.upsert(current.copy(status = DownloadTaskStatus.PAUSED.name, speedBytesPerSec = 0L, updatedAtMs = System.currentTimeMillis()))
                }
                throw e
            } catch (e: Exception) {
                downloadDao.upsert(
                    createEntity(
                        downloadId = downloadId,
                        app = app,
                        releaseId = releaseId,
                        url = url,
                        sha256 = sha256,
                        status = DownloadTaskStatus.FAILED,
                        downloadedBytes = targetFile.takeIf { it.exists() }?.length() ?: 0L,
                        localFilePath = null,
                        errorMessage = e.localizedMessage ?: "Download failed",
                        createdAtMs = existing?.createdAtMs ?: now
                    )
                )
                userRepository.recordCloudDownloadHistory(
                    recordId = downloadId,
                    appId = app.id,
                    releaseId = releaseId,
                    appName = app.appName,
                    packageName = app.packageName,
                    versionName = app.currentVersionName,
                    versionCode = app.currentVersionCode,
                    fileSize = app.apkFileSize,
                    sha256Checksum = sha256,
                    status = "FAILED"
                )
            } finally {
                activeJobs.remove(downloadId)
            }
        }
        activeJobs[downloadId] = job
    }

    private suspend fun copyLocalWithProgress(
        downloadId: String,
        app: StoreApplication,
        releaseId: String,
        url: String,
        sha256: String,
        srcFile: File,
        destFile: File,
        createdAtMs: Long
    ) {
        val total = srcFile.length()
        var copied = 0L
        var lastEmit = System.currentTimeMillis()
        var bytesSinceEmit = 0L

        FileInputStream(srcFile).use { input ->
            FileOutputStream(destFile).use { output ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    output.write(buffer, 0, read)
                    copied += read
                    bytesSinceEmit += read
                    val now = System.currentTimeMillis()
                    if (now - lastEmit >= 200L || copied == total) {
                        val elapsed = (now - lastEmit).coerceAtLeast(1L)
                        val speed = (bytesSinceEmit * 1000L) / elapsed
                        downloadDao.upsert(
                            createEntity(
                                downloadId = downloadId,
                                app = app,
                                releaseId = releaseId,
                                url = url,
                                sha256 = sha256,
                                status = DownloadTaskStatus.DOWNLOADING,
                                downloadedBytes = copied,
                                localFilePath = destFile.absolutePath,
                                errorMessage = null,
                                createdAtMs = createdAtMs
                            ).copy(totalBytes = total, speedBytesPerSec = speed)
                        )
                        lastEmit = now
                        bytesSinceEmit = 0L
                    }
                }
            }
        }
    }

    private suspend fun downloadRemoteHttps(
        downloadId: String,
        app: StoreApplication,
        releaseId: String,
        url: String,
        sha256: String,
        destFile: File,
        createdAtMs: Long
    ) {
        val existingBytes = if (destFile.exists()) destFile.length() else 0L
        val requestBuilder = Request.Builder().url(url)
        if (existingBytes > 0L) {
            requestBuilder.addHeader("Range", "bytes=$existingBytes-")
        }
        client.newCall(requestBuilder.build()).execute().use { response ->
            if (!response.isSuccessful && response.code != 416) {
                throw IllegalStateException("Server returned HTTP ${response.code}")
            }
            val isPartial = response.code == 206
            val append = isPartial && existingBytes > 0L
            val body = response.body ?: throw IllegalStateException("Empty download response body.")
            val contentLen = body.contentLength()
            val total = when {
                append && contentLen > 0L -> existingBytes + contentLen
                contentLen > 0L -> contentLen
                else -> app.apkFileSize
            }

            var downloaded = if (append) existingBytes else 0L
            var lastEmit = System.currentTimeMillis()
            var bytesSinceEmit = 0L

            body.byteStream().use { input ->
                FileOutputStream(destFile, append).use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        bytesSinceEmit += read
                        val now = System.currentTimeMillis()
                        if (now - lastEmit >= 250L) {
                            val elapsed = (now - lastEmit).coerceAtLeast(1L)
                            val speed = (bytesSinceEmit * 1000L) / elapsed
                            downloadDao.upsert(
                                createEntity(
                                    downloadId = downloadId,
                                    app = app,
                                    releaseId = releaseId,
                                    url = url,
                                    sha256 = sha256,
                                    status = DownloadTaskStatus.DOWNLOADING,
                                    downloadedBytes = downloaded,
                                    localFilePath = destFile.absolutePath,
                                    errorMessage = null,
                                    createdAtMs = createdAtMs
                                ).copy(totalBytes = total, speedBytesPerSec = speed)
                            )
                            lastEmit = now
                            bytesSinceEmit = 0L
                        }
                    }
                }
            }
        }
    }

    fun pauseDownload(downloadId: String) {
        scope.launch {
            val current = downloadDao.getById(downloadId) ?: return@launch
            downloadDao.upsert(
                current.copy(
                    status = DownloadTaskStatus.PAUSED.name,
                    speedBytesPerSec = 0L,
                    updatedAtMs = System.currentTimeMillis()
                )
            )
            activeJobs[downloadId]?.cancel()
        }
    }

    fun cancelDownload(downloadId: String) {
        scope.launch {
            val current = downloadDao.getById(downloadId)
            activeJobs[downloadId]?.cancel()
            if (current != null) {
                current.localFilePath?.let { path -> runCatching { File(path).delete() } }
                downloadDao.upsert(
                    current.copy(
                        status = DownloadTaskStatus.CANCELLED.name,
                        downloadedBytes = 0L,
                        speedBytesPerSec = 0L,
                        localFilePath = null,
                        errorMessage = "Cancelled by user.",
                        updatedAtMs = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun clearHistory() {
        scope.launch {
            downloadDao.clearCompletedHistory()
        }
    }

    fun clearAllLocalApks(): Long {
        val dir = apkDir
        var freed = 0L
        dir.listFiles()?.forEach { file ->
            freed += file.length()
            file.delete()
        }
        return freed
    }

    fun calculateLocalCacheSizeBytes(): Long {
        val apksBytes = apkDir.listFiles()?.sumOf { it.length() } ?: 0L
        val stagingBytes = File(context.filesDir, "admin_staging").listFiles()?.sumOf { it.length() } ?: 0L
        return apksBytes + stagingBytes
    }

    fun canInstallPackages(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallUnknownAppsSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun launchApkInstaller(localFilePath: String): InstallHandoffResult {
        val file = File(localFilePath)
        if (!file.exists()) {
            return InstallHandoffResult.Failed("APK file is missing from device storage. Please re-download.")
        }
        if (!canInstallPackages()) {
            return InstallHandoffResult.RequiresInstallPermission
        }
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            InstallHandoffResult.LaunchedInstaller
        } catch (e: Exception) {
            InstallHandoffResult.Failed(e.localizedMessage ?: "Unable to open Android package installer.")
        }
    }

    fun enqueueSequentialUpdateInstall(filePaths: List<String>) {
        _pendingInstallQueue.value = filePaths.distinct()
    }

    fun popNextQueuedInstall(): String? {
        val current = _pendingInstallQueue.value
        if (current.isEmpty()) return null
        val head = current.first()
        _pendingInstallQueue.value = current.drop(1)
        return head
    }

    private fun isOnUnmeteredWifi(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }

    private fun createEntity(
        downloadId: String,
        app: StoreApplication,
        releaseId: String,
        url: String,
        sha256: String,
        status: DownloadTaskStatus,
        downloadedBytes: Long,
        localFilePath: String?,
        errorMessage: String?,
        createdAtMs: Long
    ) = LocalDownloadEntity(
        downloadId = downloadId,
        appId = app.id,
        releaseId = releaseId,
        appName = app.appName,
        packageName = app.packageName,
        versionName = app.currentVersionName,
        versionCode = app.currentVersionCode,
        downloadUrl = url,
        expectedSha256 = sha256,
        expectedSigningCertSha256 = app.signingCertSha256.orEmpty(),
        totalBytes = app.apkFileSize,
        downloadedBytes = downloadedBytes,
        speedBytesPerSec = 0L,
        status = status.name,
        localFilePath = localFilePath,
        errorMessage = errorMessage,
        createdAtMs = createdAtMs,
        updatedAtMs = System.currentTimeMillis()
    )
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format("%.2f GB", gb)
        mb >= 1.0 -> String.format("%.1f MB", mb)
        kb >= 1.0 -> String.format("%.0f KB", kb)
        else -> "$bytes B"
    }
}
