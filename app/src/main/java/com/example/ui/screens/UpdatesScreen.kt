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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.DismissedUpdateEntity
import com.example.data.local.LocalDownloadEntity
import com.example.data.model.InstalledStatus
import com.example.data.model.ResolvedAppState
import com.example.data.model.UiState
import com.example.data.model.UpdatePolicy
import com.example.engine.formatBytes
import com.example.ui.components.EmptyStateView
import com.example.ui.components.NoirAppEmblem
import com.example.ui.components.noirAtmosphere
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.LocalNoirPalette

@Composable
fun UpdatesScreen(
    appsState: UiState<List<ResolvedAppState>>,
    downloads: List<LocalDownloadEntity>,
    dismissedUpdates: List<DismissedUpdateEntity>,
    pendingQueueCount: Int,
    listState: LazyListState,
    bottomContentPadding: Dp,
    onRefreshUpdates: () -> Unit,
    onUpdateSingle: (ResolvedAppState) -> Unit,
    onQueueSelectedUpdates: (List<ResolvedAppState>) -> Unit,
    onContinueQueuedUpdate: () -> Unit,
    onDismissReminder: (String, Long) -> Unit,
    onOpenDetails: (String) -> Unit
) {
    val palette = LocalNoirPalette.current
    val resolvedList = (appsState as? UiState.Success)?.data ?: emptyList()

    val dismissedMap = remember(dismissedUpdates) {
        dismissedUpdates.associate { it.appId to it.dismissedVersionCode }
    }

    val updatesAvailable = remember(resolvedList, dismissedMap) {
        resolvedList.filter { item ->
            item.status == InstalledStatus.UPDATE_AVAILABLE &&
                (item.app.updatePolicy == UpdatePolicy.CRITICAL.name ||
                    dismissedMap[item.app.id] != item.app.currentVersionCode)
        }
    }

    val signatureConflicts = remember(resolvedList) {
        resolvedList.filter { it.status == InstalledStatus.SIGNATURE_MISMATCH }
    }

    val upToDateApps = remember(resolvedList) {
        resolvedList.filter { it.status == InstalledStatus.UP_TO_DATE }
    }

    var selectedIds by remember(updatesAvailable) {
        mutableStateOf(updatesAvailable.map { it.app.id }.toSet())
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
                        text = "01 // PACKAGE ENGINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGreen
                    )
                    Text(text = "Update Center", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "${updatesAvailable.size} update(s) available",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (updatesAvailable.isNotEmpty()) EmeraldGreen else palette.mutedText
                    )
                }
                OutlinedButton(
                    onClick = onRefreshUpdates,
                    border = BorderStroke(1.dp, EmeraldGreen),
                    modifier = Modifier.testTag("updates_refresh_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Check", color = EmeraldGreen)
                }
            }
        }

        if (pendingQueueCount > 0) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldGreen.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, EmeraldGreen)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$pendingQueueCount update(s) queued for confirmation",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldGreen
                            )
                            Text(
                                text = "Android requires your confirmation for each package install.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedText
                            )
                        }
                        Button(
                            onClick = onContinueQueuedUpdate,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldGreen,
                                contentColor = DeepBlack
                            )
                        ) {
                            Text("Install Next")
                        }
                    }
                }
            }
        }

        if (updatesAvailable.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Available Updates", style = MaterialTheme.typography.titleMedium)
                    val chosen = updatesAvailable.filter { selectedIds.contains(it.app.id) }
                    Button(
                        onClick = { onQueueSelectedUpdates(chosen) },
                        enabled = chosen.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldGreen,
                            contentColor = DeepBlack
                        ),
                        modifier = Modifier.testTag("updates_batch_button")
                    ) {
                        Icon(Icons.Filled.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Update Selected (${chosen.size})")
                    }
                }
            }

            items(updatesAvailable, key = { "upd_${it.app.id}" }) { resolved ->
                val app = resolved.app
                val isCritical = app.updatePolicy == UpdatePolicy.CRITICAL.name
                val isChecked = selectedIds.contains(app.id)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.cardElevated,
                    border = BorderStroke(
                        1.dp,
                        if (isCritical) palette.warning.copy(alpha = 0.6f) else palette.hairlineBorder
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    selectedIds = if (checked) selectedIds + app.id else selectedIds - app.id
                                },
                                colors = CheckboxDefaults.colors(checkedColor = EmeraldGreen)
                            )
                            NoirAppEmblem(
                                iconKey = app.iconKey,
                                iconUrl = app.iconUrl,
                                appName = app.appName,
                                size = 48.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.appName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "v${resolved.installedInfo.versionName ?: "?"} → v${app.currentVersionName} · ${formatBytes(app.apkFileSize)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldGreen
                                )
                                Text(
                                    text = "Policy: ${UpdatePolicy.safeValueOf(app.updatePolicy).label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCritical) palette.warning else palette.mutedText
                                )
                            }
                            if (!isCritical) {
                                IconButton(
                                    onClick = { onDismissReminder(app.id, app.currentVersionCode) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Dismiss optional update reminder"
                                    )
                                }
                            }
                        }

                        if (app.releaseNotes.isNotBlank()) {
                            Text(
                                text = app.releaseNotes,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedText
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = { onOpenDetails(app.id) }) {
                                Text("Version History", color = palette.mutedText)
                            }
                            Button(
                                onClick = { onUpdateSingle(resolved) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldGreen,
                                    contentColor = DeepBlack
                                )
                            ) {
                                Text("Update")
                            }
                        }
                    }
                }
            }
        } else {
            item {
                EmptyStateView(
                    title = "All Caught Up",
                    subtitle = "All installed NØIR applications are running their latest compatible verified releases."
                )
            }
        }

        if (signatureConflicts.isNotEmpty()) {
            item {
                Text("Compatibility Warnings", style = MaterialTheme.typography.titleMedium)
            }
            items(signatureConflicts, key = { "sig_${it.app.id}" }) { resolved ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(resolved.app.appName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Signing certificate mismatch prevents in-place update. View details to resolve.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        TextButton(onClick = { onOpenDetails(resolved.app.id) }) {
                            Text("Inspect")
                        }
                    }
                }
            }
        }

        if (upToDateApps.isNotEmpty()) {
            item {
                Text("Up to Date", style = MaterialTheme.typography.titleMedium)
            }
            items(upToDateApps, key = { "ok_${it.app.id}" }) { resolved ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.cardElevated,
                    border = BorderStroke(1.dp, palette.hairlineBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        NoirAppEmblem(
                            iconKey = resolved.app.iconKey,
                            iconUrl = resolved.app.iconUrl,
                            appName = resolved.app.appName,
                            size = 44.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(resolved.app.appName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "v${resolved.installedInfo.versionName ?: resolved.app.currentVersionName} · Verified",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.mutedText
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Up to date",
                            tint = EmeraldGreen
                        )
                    }
                }
            }
        }
    }
}
