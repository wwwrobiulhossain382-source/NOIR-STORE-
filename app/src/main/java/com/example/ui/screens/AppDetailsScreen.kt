package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.local.DownloadTaskStatus
import com.example.data.local.LocalDownloadEntity
import com.example.data.model.AppRelease
import com.example.data.model.InstalledStatus
import com.example.data.model.ResolvedAppState
import com.example.engine.formatBytes
import com.example.ui.components.EmptyStateView
import com.example.ui.components.NoirAppEmblem
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TrustSecurityBanner
import com.example.ui.components.noirAtmosphere
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNoirPalette
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Locale

private enum class DossierTab(val code: String, val label: String) {
    OVERVIEW("01", "Overview"),
    RELEASES("02", "Releases"),
    SECURITY("03", "Security")
}

@Composable
fun AppDetailsScreen(
    resolved: ResolvedAppState?,
    releasesFlow: Flow<List<AppRelease>>,
    downloads: List<LocalDownloadEntity>,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onPrimaryAction: (ResolvedAppState) -> Unit,
    onToggleSave: (ResolvedAppState) -> Unit,
    onReportIssue: (String) -> Unit
) {
    val palette = LocalNoirPalette.current
    val context = LocalContext.current

    if (resolved == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .noirAtmosphere(palette.isDark, MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            EmptyStateView(
                title = "Application Not Found",
                subtitle = "This application listing may have been removed or unpublished."
            )
        }
        return
    }

    val app = resolved.app
    val releases by releasesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val activeDl = downloads.firstOrNull {
        it.appId == app.id && it.versionCode == app.currentVersionCode
    }
    var selectedTab by rememberSaveable { mutableStateOf(DossierTab.OVERVIEW) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .noirAtmosphere(palette.isDark, MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Floating Action Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.glassSurface,
                    border = BorderStroke(1.dp, palette.hairlineBorder)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("details_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }

                Text(
                    text = "RELEASE DOSSIER",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp,
                    color = palette.mutedText
                )

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = palette.glassSurface,
                    border = BorderStroke(1.dp, palette.hairlineBorder)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onToggleSave(resolved) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("details_save_button")
                        ) {
                            Icon(
                                imageVector = if (resolved.isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = if (resolved.isSaved) "Remove from saved" else "Save app",
                                tint = if (resolved.isSaved) EmeraldGreen else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { onReportIssue(app.id) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Flag,
                                contentDescription = "Report issue or invalid APK"
                            )
                        }
                    }
                }
            }
        }

        // Architectural Dossier Hero Stage
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (palette.isDark) {
                            Brush.linearGradient(listOf(Color(0xFF131B18), DeepBlack))
                        } else {
                            Brush.linearGradient(listOf(palette.cardElevated, MaterialTheme.colorScheme.surface))
                        }
                    )
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(EmeraldGreen.copy(alpha = 0.4f), palette.hairlineBorder)
                        ),
                        RoundedCornerShape(24.dp)
                    )
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(EmeraldGreen.copy(alpha = 0.14f), Color.Transparent)
                            ),
                            radius = size.width * 0.45f,
                            center = Offset(size.width * 0.18f, size.height * 0.35f)
                        )
                    }
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NoirAppEmblem(
                            iconKey = app.iconKey,
                            iconUrl = app.iconUrl,
                            appName = app.appName,
                            size = 80.dp,
                            highlightAccent = app.isPublishedAndDownloadable
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = app.developerName.uppercase(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp,
                                color = EmeraldGreen
                            )
                            Text(
                                text = app.appName,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPillBadge(status = resolved.status)
                                Text(
                                    text = app.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.mutedText
                                )
                            }
                        }
                    }

                    Text(
                        text = app.shortDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Hairline 4-Column Hardware Spec Matrix (No box clutter)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .border(1.dp, palette.hairlineBorder, RoundedCornerShape(14.dp))
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpecMetric(
                    label = "VERSION",
                    value = if (app.isPublishedAndDownloadable) app.currentVersionName else "PENDING",
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(modifier = Modifier.fillMaxHeight(), color = palette.hairlineBorder)
                SpecMetric(
                    label = "PAYLOAD",
                    value = if (app.apkFileSize > 0) formatBytes(app.apkFileSize) else "—",
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(modifier = Modifier.fillMaxHeight(), color = palette.hairlineBorder)
                SpecMetric(
                    label = "ANDROID",
                    value = "SDK ${app.minSdkVersion}+",
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(modifier = Modifier.fillMaxHeight(), color = palette.hairlineBorder)
                SpecMetric(
                    label = "INSTALLS",
                    value = app.downloadCount.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Sculpted Action Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (resolved.status == InstalledStatus.SIGNATURE_MISMATCH) {
                    StatusAlertStrip(
                        text = "Signing certificate conflict: Uninstall the mismatched build on this device before installing this verified release.",
                        isError = true
                    )
                } else if (resolved.status == InstalledStatus.INCOMPATIBLE) {
                    StatusAlertStrip(
                        text = "Requires Android SDK ${app.minSdkVersion}+ (this device runs SDK ${Build.VERSION.SDK_INT}).",
                        isError = false
                    )
                } else if (resolved.status == InstalledStatus.UNPUBLISHED) {
                    StatusAlertStrip(
                        text = "Catalog module staged. Binary distribution activates once NØIR Engineering publishes a verified signed APK.",
                        isError = false
                    )
                }

                if (activeDl != null &&
                    (activeDl.taskStatus == DownloadTaskStatus.DOWNLOADING ||
                        activeDl.taskStatus == DownloadTaskStatus.VERIFYING)
                ) {
                    LinearProgressIndicator(
                        progress = { activeDl.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = EmeraldGreen,
                        trackColor = palette.hairlineBorder
                    )
                    val pct = (activeDl.progressFraction * 100).toInt()
                    Text(
                        text = if (activeDl.taskStatus == DownloadTaskStatus.VERIFYING) {
                            "VERIFYING SHA-256 INTEGRITY..."
                        } else {
                            "DOWNLOADING $pct% · ${formatBytes(activeDl.downloadedBytes)} / ${formatBytes(activeDl.totalBytes)} · ${formatBytes(activeDl.speedBytesPerSec)}/s"
                        },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = EmeraldGreen
                    )
                }

                val buttonEnabled = resolved.status != InstalledStatus.UNPUBLISHED &&
                    resolved.status != InstalledStatus.INCOMPATIBLE &&
                    resolved.status != InstalledStatus.SIGNATURE_MISMATCH

                val buttonText = when {
                    activeDl?.taskStatus == DownloadTaskStatus.DOWNLOADING -> "DOWNLOADING..."
                    activeDl?.taskStatus == DownloadTaskStatus.VERIFYING -> "VERIFYING INTEGRITY..."
                    activeDl?.taskStatus == DownloadTaskStatus.COMPLETED &&
                        (resolved.status == InstalledStatus.NOT_INSTALLED || resolved.status == InstalledStatus.UPDATE_AVAILABLE) ->
                        "VERIFY & INSTALL APK"
                    resolved.status == InstalledStatus.UP_TO_DATE -> "OPEN ${app.appName}"
                    resolved.status == InstalledStatus.UPDATE_AVAILABLE ->
                        "UPDATE TO v${app.currentVersionName} (${formatBytes(app.apkFileSize)})"
                    resolved.status == InstalledStatus.NOT_INSTALLED ->
                        "INSTALL v${app.currentVersionName} (${formatBytes(app.apkFileSize)})"
                    resolved.status == InstalledStatus.INCOMPATIBLE -> "DEVICE INCOMPATIBLE"
                    resolved.status == InstalledStatus.SIGNATURE_MISMATCH -> "SIGNATURE MISMATCH"
                    else -> "AWAITING SIGNED APK RELEASE"
                }

                Button(
                    onClick = { onPrimaryAction(resolved) },
                    enabled = buttonEnabled && activeDl?.taskStatus != DownloadTaskStatus.DOWNLOADING,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("details_primary_action"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreen,
                        contentColor = DeepBlack
                    )
                ) {
                    Text(
                        text = buttonText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }

                if (resolved.installedInfo.installed) {
                    Text(
                        text = "INSTALLED ON DEVICE: v${resolved.installedInfo.versionName ?: "?"} (BUILD ${resolved.installedInfo.versionCode})",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = EmeraldGreen
                    )
                }
            }
        }

        // Screenshots (only if real URLs exist)
        if (app.screenshots.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(app.screenshots) { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "${app.appName} screenshot",
                            modifier = Modifier
                                .size(width = 180.dp, height = 320.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, palette.hairlineBorder, RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }

        // Segmented Dossier Switcher (Overview | Releases | Security)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (palette.isDark) DeepBlack else palette.cardElevated)
                    .border(1.dp, palette.hairlineBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DossierTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) EmeraldGreen.copy(alpha = 0.16f) else Color.Transparent)
                            .clickable { selectedTab = tab }
                            .minimumInteractiveComponentSize()
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${tab.code} ${tab.label.uppercase()}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 0.6.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) EmeraldGreen else palette.mutedText
                        )
                    }
                }
            }
        }

        // Dossier Tab Content
        when (selectedTab) {
            DossierTab.OVERVIEW -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "ARCHITECTURE BRIEF",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            color = EmeraldGreen
                        )
                        Text(
                            text = app.fullDescription,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (app.features.isNotEmpty()) {
                            HorizontalDivider(color = palette.hairlineBorder)
                            Text(
                                text = "CAPABILITIES",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp,
                                color = EmeraldGreen
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                app.features.forEach { feat ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = EmeraldGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(text = feat, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            DossierTab.RELEASES -> {
                item {
                    val updatedDate = (app.releaseDate ?: app.updatedAt)?.toDate()?.let {
                        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(it)
                    } ?: "Pending"
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CURRENT RELEASE NOTES",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp,
                                color = EmeraldGreen
                            )
                            Text(
                                text = updatedDate.uppercase(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = palette.mutedText
                            )
                        }
                        Text(
                            text = app.releaseNotes.ifBlank { "No release notes provided." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.mutedText
                        )
                        HorizontalDivider(color = palette.hairlineBorder)
                        Text(
                            text = "VERSION LEDGER",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            color = EmeraldGreen
                        )
                        if (releases.isEmpty()) {
                            Text(
                                text = "No archived APK releases recorded yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedText
                            )
                        } else {
                            releases.forEach { rel ->
                                val dateStr = (rel.publishedAt ?: rel.createdAt)?.toDate()?.let {
                                    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(it)
                                } ?: "—"
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "v${rel.versionName} (Build ${rel.versionCode}) · ${rel.releaseStatus}",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = rel.releaseNotes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.mutedText
                                        )
                                    }
                                    Text(
                                        text = "$dateStr\n${formatBytes(rel.apkFileSize)}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = palette.mutedText
                                    )
                                }
                                HorizontalDivider(color = palette.hairlineBorder.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }

            DossierTab.SECURITY -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "CRYPTOGRAPHIC METADATA",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            color = EmeraldGreen
                        )
                        Text(
                            text = "PACKAGE: ${app.packageName}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!app.sha256Checksum.isNullOrBlank()) {
                            Text(
                                text = "SHA-256: ${app.sha256Checksum}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = EmeraldGreen
                            )
                        }
                        if (!app.signingCertSha256.isNullOrBlank()) {
                            Text(
                                text = "SIGNER CERT: ${app.signingCertSha256}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = palette.mutedText
                            )
                        }

                        HorizontalDivider(color = palette.hairlineBorder)
                        Text(
                            text = "DECLARED PERMISSIONS",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            color = EmeraldGreen
                        )
                        if (app.permissions.isEmpty()) {
                            Text(
                                text = "No special permissions declared.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedText
                            )
                        } else {
                            app.permissions.forEach { perm ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.Security,
                                        contentDescription = null,
                                        tint = EmeraldGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = perm,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = palette.hairlineBorder)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(app.privacyPolicyUrl)))
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.PrivacyTip, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Privacy Policy", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(app.developerWebsite)))
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Developer Site", style = MaterialTheme.typography.labelSmall)
                            }
                        }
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
private fun SpecMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirPalette.current
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            letterSpacing = 0.8.sp,
            color = palette.mutedText
        )
    }
}

@Composable
private fun StatusAlertStrip(text: String, isError: Boolean) {
    val palette = LocalNoirPalette.current
    val fg = if (isError) MaterialTheme.colorScheme.error else palette.mutedText
    val border = if (isError) MaterialTheme.colorScheme.error.copy(alpha = 0.5f) else palette.hairlineBorder
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isError) MaterialTheme.colorScheme.errorContainer else Color.Transparent,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = if (isError) MaterialTheme.colorScheme.error else EmeraldGreen,
                modifier = Modifier.size(16.dp)
            )
            Text(text = text, style = MaterialTheme.typography.bodySmall, color = fg)
        }
    }
}
