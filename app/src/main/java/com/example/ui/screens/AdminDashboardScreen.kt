package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdminAuditLog
import com.example.data.model.AdminRole
import com.example.data.model.AdminUser
import com.example.data.model.AppRelease
import com.example.data.model.PlatformSettings
import com.example.data.model.PublicationStatus
import com.example.data.model.ReleaseStatus
import com.example.data.model.StoreApplication
import com.example.data.model.SupportRequest
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.engine.ApkInspector
import com.example.engine.InspectedApkMetadata
import com.example.engine.formatBytes
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.LocalNoirPalette

private enum class AdminSection(val label: String) {
    OVERVIEW("Overview"),
    APPS("Applications"),
    RELEASES("APK Releases"),
    USERS_SUPPORT("Users & Support"),
    GOVERNANCE("Roles & Config")
}

@Composable
fun AdminDashboardScreen(
    adminRole: AdminRole?,
    applications: List<StoreApplication>,
    releases: List<AppRelease>,
    auditLogs: List<AdminAuditLog>,
    users: List<UserProfile>,
    admins: List<AdminUser>,
    supportRequests: List<SupportRequest>,
    platformSettings: PlatformSettings?,
    localStagingBytes: Long,
    inspectedApkState: UiState<InspectedApkMetadata>?,
    apkInspector: ApkInspector,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onSeedCatalog: () -> Unit,
    onSaveApplication: (StoreApplication, Boolean) -> Unit,
    onSetAppStatus: (StoreApplication, PublicationStatus, String) -> Unit,
    onDeleteApplication: (StoreApplication) -> Unit,
    onPickApkUri: (Uri) -> Unit,
    onClearInspectedApk: () -> Unit,
    onPublishRelease: (StoreApplication, AppRelease, Boolean) -> Unit,
    onUpdateReleaseStatus: (AppRelease, ReleaseStatus, String) -> Unit,
    onPublishNotice: (String, String, String, String?) -> Unit,
    onUpsertAdmin: (String, String, String, String, Boolean) -> Unit,
    onSetUserStatus: (String, String) -> Unit,
    onUpdateTicketStatus: (String, String) -> Unit,
    onUpdatePlatformSettings: (Boolean, String, String) -> Unit
) {
    val palette = LocalNoirPalette.current
    var activeSection by rememberSaveable { mutableStateOf(AdminSection.OVERVIEW) }
    var editingApp by remember { mutableStateOf<StoreApplication?>(null) }
    var creatingNewApp by remember { mutableStateOf(false) }
    var publishingApp by remember { mutableStateOf<StoreApplication?>(null) }
    var deletingApp by remember { mutableStateOf<StoreApplication?>(null) }
    var showNoticeDialog by remember { mutableStateOf(false) }
    var showAddAdminDialog by remember { mutableStateOf(false) }

    if (adminRole == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Unauthorized", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Administrator credentials are required to access the NØIR Admin Control Center.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.mutedText
            )
        }
        return
    }

    val canPublish = adminRole == AdminRole.SUPER_ADMIN || adminRole == AdminRole.APP_PUBLISHER
    val isSuperAdmin = adminRole == AdminRole.SUPER_ADMIN

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text("Admin Control Center", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "Role: ${adminRole.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldGreen
                        )
                    }
                }
                OutlinedButton(
                    onClick = { showNoticeDialog = true },
                    border = BorderStroke(1.dp, EmeraldGreen)
                ) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Notice", color = EmeraldGreen)
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_admin_console_banner),
                    contentDescription = "NØIR Admin Security Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DeepBlack.copy(alpha = 0.52f))
                        .padding(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "Centralized APK Release & Catalog Governance",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AdminSection.entries) { section ->
                    FilterChip(
                        selected = activeSection == section,
                        onClick = { activeSection = section },
                        label = { Text(section.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldGreen,
                            selectedLabelColor = DeepBlack
                        )
                    )
                }
            }
        }

        when (activeSection) {
            AdminSection.OVERVIEW -> {
                val publishedCount = applications.count { it.publicationStatus == PublicationStatus.PUBLISHED.name }
                val unpublishedCount = applications.count { it.publicationStatus != PublicationStatus.PUBLISHED.name }
                val totalDownloads = applications.sumOf { it.downloadCount }
                val storageTotal = releases.sumOf { it.apkFileSize } + localStagingBytes

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AdminMetricCard("Published Apps", publishedCount.toString(), Modifier.weight(1f))
                            AdminMetricCard("Unpublished", unpublishedCount.toString(), Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AdminMetricCard("Total Releases", releases.size.toString(), Modifier.weight(1f))
                            AdminMetricCard("Total Downloads", totalDownloads.toString(), Modifier.weight(1f))
                        }
                        AdminMetricCard("Tracked APK & Staging Volume", formatBytes(storageTotal), Modifier.fillMaxWidth())
                    }
                }

                if (canPublish) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.cardElevated,
                            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Official NØIR Catalog Sync", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Populate missing NØIR MUSIC, NEXUS, ATLAS, VAULT, DESIGN STUDIO & APP STUDIO listings as unpublished entries.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.mutedText
                                    )
                                }
                                Button(
                                    onClick = onSeedCatalog,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = DeepBlack),
                                    modifier = Modifier.testTag("admin_seed_catalog_button")
                                ) {
                                    Text("Sync")
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Recent Administrative Activity", style = MaterialTheme.typography.titleMedium)
                }
                if (auditLogs.isEmpty()) {
                    item {
                        Text("No audit entries recorded yet.", style = MaterialTheme.typography.bodySmall, color = palette.mutedText)
                    }
                } else {
                    items(auditLogs.take(10), key = { it.id }) { log ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.cardElevated,
                            border = BorderStroke(1.dp, palette.hairlineBorder)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Text("${log.action} · ${log.actorEmail}", style = MaterialTheme.typography.labelSmall, color = EmeraldGreen)
                                Text(log.summary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            AdminSection.APPS -> {
                if (canPublish) {
                    item {
                        Button(
                            onClick = { creatingNewApp = true },
                            modifier = Modifier.fillMaxWidth().testTag("admin_add_app_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = DeepBlack)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Create Application Listing")
                        }
                    }
                }

                items(applications, key = { "adm_app_${it.id}" }) { app ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.cardElevated,
                        border = BorderStroke(1.dp, palette.hairlineBorder)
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
                                    Text(app.appName, style = MaterialTheme.typography.titleMedium)
                                    Text("${app.packageName} · ${app.publicationStatus} (${app.visibility})", style = MaterialTheme.typography.labelSmall, color = EmeraldGreen)
                                }
                                Row {
                                    IconButton(onClick = { editingApp = app }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit listing")
                                    }
                                    if (isSuperAdmin) {
                                        IconButton(onClick = { deletingApp = app }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete listing", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (canPublish) {
                                    Button(
                                        onClick = {
                                            onClearInspectedApk()
                                            publishingApp = app
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = DeepBlack)
                                    ) {
                                        Icon(Icons.Filled.Publish, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Upload APK")
                                    }
                                    val nextStatus = if (app.publicationStatus == PublicationStatus.PUBLISHED.name) {
                                        PublicationStatus.UNPUBLISHED
                                    } else {
                                        PublicationStatus.PUBLISHED
                                    }
                                    OutlinedButton(
                                        onClick = { onSetAppStatus(app, nextStatus, app.visibility) },
                                        enabled = nextStatus == PublicationStatus.UNPUBLISHED || !app.apkDownloadUrl.isNullOrBlank()
                                    ) {
                                        Text(if (nextStatus == PublicationStatus.PUBLISHED) "Publish" else "Unpublish")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AdminSection.RELEASES -> {
                if (releases.isEmpty()) {
                    item {
                        Text(
                            text = "No APK releases have been uploaded yet. Open Applications → Upload APK to publish a verified binary.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.mutedText
                        )
                    }
                } else {
                    items(releases, key = { "adm_rel_${it.id}" }) { rel ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.cardElevated,
                            border = BorderStroke(1.dp, palette.hairlineBorder)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("${rel.packageName} · v${rel.versionName} (${rel.versionCode})", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Status: ${rel.releaseStatus} · ${formatBytes(rel.apkFileSize)} · SHA-256: ${rel.sha256Checksum.take(18)}...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldGreen
                                )
                                Text(rel.releaseNotes, style = MaterialTheme.typography.bodySmall, color = palette.mutedText)
                                if (canPublish) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onUpdateReleaseStatus(rel, ReleaseStatus.PUBLISHED, "public") }) {
                                            Text("Activate", style = MaterialTheme.typography.labelSmall)
                                        }
                                        OutlinedButton(onClick = { onUpdateReleaseStatus(rel, ReleaseStatus.DEPRECATED, "public") }) {
                                            Text("Deprecate", style = MaterialTheme.typography.labelSmall)
                                        }
                                        OutlinedButton(onClick = { onUpdateReleaseStatus(rel, ReleaseStatus.WITHDRAWN, "hidden") }) {
                                            Text("Withdraw", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AdminSection.USERS_SUPPORT -> {
                item {
                    Text("Support & Invalid APK Reports (${supportRequests.size})", style = MaterialTheme.typography.titleMedium)
                }
                items(supportRequests, key = { "sup_${it.id}" }) { ticket ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.cardElevated,
                        border = BorderStroke(1.dp, palette.hairlineBorder)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("${ticket.subject} (${ticket.category})", style = MaterialTheme.typography.titleSmall)
                            Text("${ticket.userEmail} · Status: ${ticket.status}", style = MaterialTheme.typography.labelSmall, color = EmeraldGreen)
                            Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = palette.mutedText)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("OPEN", "IN_PROGRESS", "RESOLVED").forEach { st ->
                                    FilterChip(
                                        selected = ticket.status == st,
                                        onClick = { onUpdateTicketStatus(ticket.id, st) },
                                        label = { Text(st, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (isSuperAdmin) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Registered Accounts (${users.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    items(users, key = { "usr_${it.id}" }) { usr ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.cardElevated,
                            border = BorderStroke(1.dp, palette.hairlineBorder)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(usr.displayName, style = MaterialTheme.typography.titleSmall)
                                    Text("${usr.email} · ${usr.accountStatus}", style = MaterialTheme.typography.labelSmall, color = palette.mutedText)
                                }
                                val next = if (usr.accountStatus == "ACTIVE") "SUSPENDED" else "ACTIVE"
                                OutlinedButton(onClick = { onSetUserStatus(usr.userId, next) }) {
                                    Text(if (next == "SUSPENDED") "Suspend" else "Activate")
                                }
                            }
                        }
                    }
                }
            }

            AdminSection.GOVERNANCE -> {
                if (!isSuperAdmin) {
                    item {
                        Text(
                            text = "Platform configuration and RBAC assignment require Super Admin privileges.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.mutedText
                        )
                    }
                } else {
                    item {
                        var maintMode by remember(platformSettings) { mutableStateOf(platformSettings?.maintenanceMode ?: false) }
                        var maintNotice by remember(platformSettings) { mutableStateOf(platformSettings?.maintenanceNotice ?: "") }
                        var storageLabel by remember(platformSettings) { mutableStateOf(platformSettings?.storageProviderLabel ?: "NØIR Verified Storage") }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.cardElevated,
                            border = BorderStroke(1.dp, palette.hairlineBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Platform & Storage Configuration", style = MaterialTheme.typography.titleMedium)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Maintenance Notice Banner")
                                    Switch(checked = maintMode, onCheckedChange = { maintMode = it })
                                }
                                OutlinedTextField(
                                    value = maintNotice,
                                    onValueChange = { maintNotice = it },
                                    label = { Text("Maintenance Message") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = storageLabel,
                                    onValueChange = { storageLabel = it },
                                    label = { Text("Active Storage Provider") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { onUpdatePlatformSettings(maintMode, maintNotice, storageLabel) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = DeepBlack)
                                ) {
                                    Text("Save Platform Settings")
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Admin Team (${admins.size})", style = MaterialTheme.typography.titleMedium)
                            OutlinedButton(onClick = { showAddAdminDialog = true }) {
                                Text("Assign Role")
                            }
                        }
                    }
                    items(admins, key = { "adm_role_${it.id}" }) { adm ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.cardElevated,
                            border = BorderStroke(1.dp, palette.hairlineBorder)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(adm.displayName, style = MaterialTheme.typography.titleSmall)
                                    Text("${adm.email} · ${adm.role}", style = MaterialTheme.typography.labelSmall, color = EmeraldGreen)
                                }
                                OutlinedButton(
                                    onClick = { onUpsertAdmin(adm.userId, adm.email, adm.displayName, adm.role, !adm.active) }
                                ) {
                                    Text(if (adm.active) "Disable" else "Enable")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (creatingNewApp || editingApp != null) {
        AdminEditAppDialog(
            existingApp = editingApp,
            onSave = { app, isNew ->
                onSaveApplication(app, isNew)
                creatingNewApp = false
                editingApp = null
            },
            onDismiss = {
                creatingNewApp = false
                editingApp = null
            }
        )
    }

    if (publishingApp != null) {
        AdminPublishApkDialog(
            app = publishingApp!!,
            inspectedApkState = inspectedApkState,
            apkInspector = apkInspector,
            onPickApkUri = onPickApkUri,
            onPublishRelease = { rel, notify ->
                onPublishRelease(publishingApp!!, rel, notify)
                publishingApp = null
            },
            onDismiss = {
                onClearInspectedApk()
                publishingApp = null
            }
        )
    }

    if (deletingApp != null) {
        AlertDialog(
            onDismissRequest = { deletingApp = null },
            containerColor = palette.cardElevated,
            title = { Text("Delete ${deletingApp?.appName}?") },
            text = { Text("This permanently removes the application catalog entry from Firestore.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteApplication(deletingApp!!)
                        deletingApp = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingApp = null }) { Text("Cancel") }
            }
        )
    }

    if (showNoticeDialog) {
        AdminPublishNoticeDialog(
            apps = applications,
            onPublish = onPublishNotice,
            onDismiss = { showNoticeDialog = false }
        )
    }

    if (showAddAdminDialog) {
        AdminAddMemberDialog(
            onSave = { uid, email, name, role ->
                onUpsertAdmin(uid, email, name, role, true)
            },
            onDismiss = { showAddAdminDialog = false }
        )
    }
}

@Composable
private fun AdminMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = LocalNoirPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = palette.cardElevated,
        border = BorderStroke(1.dp, palette.hairlineBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = value, style = MaterialTheme.typography.headlineMedium, color = EmeraldGreen)
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = palette.mutedText)
        }
    }
}
