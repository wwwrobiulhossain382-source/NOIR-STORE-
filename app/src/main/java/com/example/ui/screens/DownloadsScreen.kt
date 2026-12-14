package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.DownloadTaskStatus
import com.example.data.local.LocalDownloadEntity
import com.example.data.model.DownloadHistoryRecord
import com.example.data.model.StoreApplication
import com.example.engine.formatBytes
import com.example.ui.components.EmptyStateView
import com.example.ui.components.TrustSecurityBanner
import com.example.ui.components.noirAtmosphere
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.LocalNoirPalette

@Composable
fun DownloadsScreen(
    downloads: List<LocalDownloadEntity>,
    syncedHistory: List<DownloadHistoryRecord>,
    catalogApps: List<StoreApplication>,
    localCacheSizeBytes: Long,
    listState: LazyListState,
    bottomContentPadding: Dp,
    onPause: (String) -> Unit,
    onResumeOrRetry: (StoreApplication) -> Unit,
    onCancel: (String) -> Unit,
    onInstallApk: (String) -> Unit,
    onClearHistory: () -> Unit,
    onClearApkCache: () -> Unit
) {
    val palette = LocalNoirPalette.current
    val active = downloads.filter {
        it.taskStatus == DownloadTaskStatus.DOWNLOADING ||
            it.taskStatus == DownloadTaskStatus.PAUSED ||
            it.taskStatus == DownloadTaskStatus.VERIFYING ||
            it.taskStatus == DownloadTaskStatus.QUEUED
    }
    val completedAndFailed = downloads.filter {
        it.taskStatus == DownloadTaskStatus.COMPLETED ||
            it.taskStatus == DownloadTaskStatus.FAILED ||
            it.taskStatus == DownloadTaskStatus.CANCELLED
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .noirAtmosphere(palette.isDark, MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "01 // TRANSFER PIPELINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGreen
                    )
                    Text(text = "Download Manager", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Local APK cache: ${formatBytes(localCacheSizeBytes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedText
                    )
                }
                OutlinedButton(
                    onClick = onClearApkCache,
                    modifier = Modifier.testTag("downloads_clear_cache")
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Free Space")
                }
            }
        }

        if (downloads.isEmpty() && syncedHistory.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No Downloads Yet",
                    subtitle = "Verified APK downloads, live speeds, SHA-256 checks, and installer handoffs appear here."
                )
            }
        }

        if (active.isNotEmpty()) {
            item {
                Text("Active & Paused", style = MaterialTheme.typography.titleMedium)
            }
            items(active, key = { "dl_act_${it.downloadId}" }) { item ->
                val app = catalogApps.firstOrNull { it.id == item.appId }
                ActiveDownloadCard(
                    item = item,
                    onPause = { onPause(item.downloadId) },
                    onResume = { if (app != null) onResumeOrRetry(app) },
                    onCancel = { onCancel(item.downloadId) }
                )
            }
        }

        if (completedAndFailed.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Downloaded Packages", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = onClearHistory) {
                        Text("Clear List", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            items(completedAndFailed, key = { "dl_done_${it.downloadId}" }) { item ->
                val app = catalogApps.firstOrNull { it.id == item.appId }
                CompletedOrFailedDownloadCard(
                    item = item,
                    onInstall = { item.localFilePath?.let(onInstallApk) },
                    onRetry = { if (app != null) onResumeOrRetry(app) }
                )
            }
        }

        if (syncedHistory.isNotEmpty()) {
            item {
                Text("Account Cloud History", style = MaterialTheme.typography.titleMedium)
            }
            items(syncedHistory, key = { "cloud_dl_${it.id}" }) { record ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.cardElevated,
                    border = BorderStroke(1.dp, palette.hairlineBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(record.appName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "v${record.versionName} (${record.versionCode}) · ${formatBytes(record.fileSize)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.mutedText
                            )
                        }
                        Text(
                            text = record.status,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (record.status == "COMPLETED") EmeraldGreen else palette.mutedText
                        )
                    }
                }
            }
        }

        item {
            TrustSecurityBanner()
        }
    }
}

@Composable
private fun ActiveDownloadCard(
    item: LocalDownloadEntity,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit
) {
    val palette = LocalNoirPalette.current
    val pct = (item.progressFraction * 100).toInt()
    val remaining = (item.totalBytes - item.downloadedBytes).coerceAtLeast(0L)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.cardElevated,
        border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.appName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "v${item.versionName} · $pct%",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGreen
                    )
                }
                Row {
                    IconButton(
                        onClick = if (item.taskStatus == DownloadTaskStatus.PAUSED) onResume else onPause,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (item.taskStatus == DownloadTaskStatus.PAUSED) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = if (item.taskStatus == DownloadTaskStatus.PAUSED) "Resume" else "Pause",
                            tint = EmeraldGreen
                        )
                    }
                    IconButton(
                        onClick = onCancel,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Cancel,
                            contentDescription = "Cancel download",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            LinearProgressIndicator(
                progress = { item.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = EmeraldGreen,
                trackColor = palette.hairlineBorder
            )
            Text(
                text = when (item.taskStatus) {
                    DownloadTaskStatus.VERIFYING -> "Verifying SHA-256 checksum & package manifest..."
                    DownloadTaskStatus.PAUSED -> item.errorMessage ?: "Paused · ${formatBytes(remaining)} remaining"
                    else -> "${formatBytes(item.downloadedBytes)} / ${formatBytes(item.totalBytes)} (${formatBytes(remaining)} left) · ${formatBytes(item.speedBytesPerSec)}/s"
                },
                style = MaterialTheme.typography.labelSmall,
                color = palette.mutedText
            )
        }
    }
}

@Composable
private fun CompletedOrFailedDownloadCard(
    item: LocalDownloadEntity,
    onInstall: () -> Unit,
    onRetry: () -> Unit
) {
    val palette = LocalNoirPalette.current
    val isOk = item.taskStatus == DownloadTaskStatus.COMPLETED
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.cardElevated,
        border = BorderStroke(
            1.dp,
            if (isOk) palette.hairlineBorder else MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isOk) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = if (isOk) EmeraldGreen else MaterialTheme.colorScheme.error
                    )
                    Column {
                        Text(item.appName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "v${item.versionName} · ${formatBytes(item.totalBytes)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedText
                        )
                    }
                }
                if (isOk) {
                    Button(
                        onClick = onInstall,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldGreen,
                            contentColor = DeepBlack
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Icon(Icons.Filled.InstallMobile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Install")
                    }
                } else {
                    OutlinedButton(onClick = onRetry) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Retry")
                    }
                }
            }
            if (isOk) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(14.dp))
                    Text(
                        text = "SHA-256 Verified: ${item.expectedSha256.take(24)}...",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGreen
                    )
                }
            } else if (!item.errorMessage.isNullOrBlank()) {
                Text(
                    text = item.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
