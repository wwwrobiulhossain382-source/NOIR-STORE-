package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminRole
import com.example.data.model.AppCategory
import com.example.data.model.AppRelease
import com.example.data.model.NotificationType
import com.example.data.model.PublicationStatus
import com.example.data.model.ReleaseStatus
import com.example.data.model.StoreApplication
import com.example.data.model.UiState
import com.example.data.model.UpdatePolicy
import com.example.engine.ApkInspector
import com.example.engine.InspectedApkMetadata
import com.example.engine.formatBytes
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.LocalNoirPalette

@Composable
fun AdminEditAppDialog(
    existingApp: StoreApplication?,
    onSave: (StoreApplication, isNew: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalNoirPalette.current
    val isNew = existingApp == null
    var appName by remember { mutableStateOf(existingApp?.appName ?: "") }
    var packageName by remember { mutableStateOf(existingApp?.packageName ?: "com.noir.") }
    var developerName by remember { mutableStateOf(existingApp?.developerName ?: "NØIR Technology Company") }
    var shortDesc by remember { mutableStateOf(existingApp?.shortDescription ?: "") }
    var fullDesc by remember { mutableStateOf(existingApp?.fullDescription ?: "") }
    var category by remember { mutableStateOf(existingApp?.category ?: AppCategory.PRODUCTIVITY.label) }
    var iconKey by remember { mutableStateOf(existingApp?.iconKey ?: "noir_default") }
    var iconUrl by remember { mutableStateOf(existingApp?.iconUrl ?: "") }
    var featured by remember { mutableStateOf(existingApp?.featured ?: false) }
    var visibility by remember { mutableStateOf(existingApp?.visibility ?: "public") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardElevated,
        title = { Text(if (existingApp == null) "Add Application Listing" else "Edit ${existingApp.appName}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = appName,
                    onValueChange = { appName = it },
                    label = { Text("Application Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = packageName,
                    onValueChange = { packageName = it },
                    enabled = isNew,
                    label = { Text("Package Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = developerName,
                    onValueChange = { developerName = it },
                    label = { Text("Developer Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = shortDesc,
                    onValueChange = { shortDesc = it },
                    label = { Text("Short Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fullDesc,
                    onValueChange = { fullDesc = it },
                    label = { Text("Full Description") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = iconUrl,
                    onValueChange = { iconUrl = it },
                    label = { Text("Custom Icon HTTPS URL (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Category", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AppCategory.entries.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { cat ->
                                FilterChip(
                                    selected = category == cat.label,
                                    onClick = { category = cat.label },
                                    label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Featured on Home")
                    Switch(checked = featured, onCheckedChange = { featured = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Public Catalog Visibility")
                    Switch(
                        checked = visibility == "public",
                        onCheckedChange = { visibility = if (it) "public" else "hidden" }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val model = (existingApp ?: StoreApplication()).copy(
                        appName = appName.trim(),
                        packageName = packageName.trim(),
                        developerName = developerName.trim(),
                        shortDescription = shortDesc.trim(),
                        fullDescription = fullDesc.trim(),
                        category = category,
                        iconKey = iconKey,
                        iconUrl = iconUrl.trim().takeIf { it.isNotBlank() },
                        featured = featured,
                        visibility = visibility,
                        publicationStatus = existingApp?.publicationStatus ?: PublicationStatus.UNPUBLISHED.name,
                        currentVersionName = existingApp?.currentVersionName ?: "Pending Release"
                    )
                    onSave(model, isNew)
                },
                enabled = appName.isNotBlank() && packageName.isNotBlank() && shortDesc.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = DeepBlack)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AdminPublishApkDialog(
    app: StoreApplication,
    inspectedApkState: UiState<InspectedApkMetadata>?,
    apkInspector: ApkInspector,
    onPickApkUri: (Uri) -> Unit,
    onPublishRelease: (AppRelease, notifyUsers: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalNoirPalette.current
    val apkPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onPickApkUri(uri)
    }

    var downloadUrl by remember { mutableStateOf("") }
    var useLocalStagedForTesting by remember { mutableStateOf(false) }
    var releaseNotes by remember { mutableStateOf("") }
    var updatePolicy by remember { mutableStateOf(UpdatePolicy.OPTIONAL) }
    var notifyUsers by remember { mutableStateOf(true) }

    val inspected = (inspectedApkState as? UiState.Success)?.data
    val compatibilityError = remember(app, inspected) {
        if (inspected != null) apkInspector.validateReleaseCompatibility(app, inspected) else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardElevated,
        title = { Text("Publish APK Release · ${app.appName}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Select a real signed .apk file. NØIR APP STORE inspects its Android manifest, versionCode, signing certificate, and computes SHA-256 automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedText
                )

                OutlinedButton(
                    onClick = { apkPicker.launch(arrayOf("application/vnd.android.package-archive", "*/*")) },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, EmeraldGreen)
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select Real APK File", color = EmeraldGreen)
                }

                when (inspectedApkState) {
                    is UiState.Loading -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = EmeraldGreen, strokeWidth = 2.dp)
                            Text("Inspecting APK binary & computing SHA-256...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    is UiState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = inspectedApkState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    is UiState.Success -> {
                        val meta = inspectedApkState.data
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.deepBackdrop,
                            border = BorderStroke(
                                1.dp,
                                if (compatibilityError == null) EmeraldGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.error
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Package: ${meta.packageName}", style = MaterialTheme.typography.labelSmall)
                                Text("Version: v${meta.versionName} (code ${meta.versionCode})", style = MaterialTheme.typography.labelSmall)
                                Text("Size: ${formatBytes(meta.fileSize)} · Min SDK ${meta.minSdkVersion}", style = MaterialTheme.typography.labelSmall)
                                Text("SHA-256: ${meta.sha256Checksum.take(28)}...", style = MaterialTheme.typography.labelSmall, color = EmeraldGreen)
                                Text("Signer: ${meta.signingCertSha256.take(28)}...", style = MaterialTheme.typography.labelSmall, color = palette.mutedText)
                                if (compatibilityError != null) {
                                    Text(
                                        text = compatibilityError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = useLocalStagedForTesting,
                                onCheckedChange = { useLocalStagedForTesting = it }
                            )
                            Text(
                                text = "Use locally staged APK on this device for immediate test handoff",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (!useLocalStagedForTesting) {
                            OutlinedTextField(
                                value = downloadUrl,
                                onValueChange = { downloadUrl = it },
                                label = { Text("HTTPS APK Distribution URL") },
                                placeholder = { Text("https://cdn.noir.tech/releases/app.apk") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = releaseNotes,
                            onValueChange = { releaseNotes = it },
                            label = { Text("Release Notes") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Update Policy", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            UpdatePolicy.entries.forEach { policy ->
                                FilterChip(
                                    selected = updatePolicy == policy,
                                    onClick = { updatePolicy = policy },
                                    label = { Text(policy.label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = notifyUsers, onCheckedChange = { notifyUsers = it })
                            Text("Publish release notification", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    null -> Unit
                }
            }
        },
        confirmButton = {
            val effectiveUrl = if (useLocalStagedForTesting && inspected != null) {
                "local://${inspected.stagedFilePath}"
            } else {
                downloadUrl.trim()
            }
            val canPublish = inspected != null &&
                compatibilityError == null &&
                (useLocalStagedForTesting || effectiveUrl.startsWith("https://"))

            Button(
                onClick = {
                    val meta = inspected ?: return@Button
                    onPublishRelease(
                        AppRelease(
                            appId = app.id,
                            packageName = meta.packageName,
                            versionName = meta.versionName,
                            versionCode = meta.versionCode,
                            apkDownloadUrl = effectiveUrl,
                            apkFileSize = meta.fileSize,
                            sha256Checksum = meta.sha256Checksum,
                            signingCertSha256 = meta.signingCertSha256,
                            minSdkVersion = meta.minSdkVersion,
                            supportedAbis = app.supportedAbis,
                            releaseNotes = releaseNotes.trim().ifBlank { "Verified release v${meta.versionName}." },
                            releaseStatus = ReleaseStatus.PUBLISHED.name,
                            updatePolicy = updatePolicy.name,
                            visibility = "public"
                        ),
                        notifyUsers
                    )
                },
                enabled = canPublish,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = DeepBlack)
            ) {
                Text("Publish Release")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AdminPublishNoticeDialog(
    apps: List<StoreApplication>,
    onPublish: (title: String, body: String, type: String, targetAppId: String?) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalNoirPalette.current
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(NotificationType.IMPORTANT_NOTICE) }
    var selectedAppId by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardElevated,
        title = { Text("Publish Announcement") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        NotificationType.IMPORTANT_NOTICE,
                        NotificationType.MAINTENANCE,
                        NotificationType.UNAVAILABLE
                    ).forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Message") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Target App (Optional)", style = MaterialTheme.typography.labelSmall)
                apps.take(4).forEach { app ->
                    FilterChip(
                        selected = selectedAppId == app.id,
                        onClick = { selectedAppId = if (selectedAppId == app.id) null else app.id },
                        label = { Text(app.appName, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onPublish(title, body, selectedType.name, selectedAppId)
                    onDismiss()
                },
                enabled = title.isNotBlank() && body.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = DeepBlack)
            ) {
                Text("Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AdminAddMemberDialog(
    onSave: (uid: String, email: String, displayName: String, role: String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalNoirPalette.current
    var uid by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(AdminRole.APP_PUBLISHER) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardElevated,
        title = { Text("Assign Administrator Role") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = uid, onValueChange = { uid = it }, label = { Text("Firebase User UID") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Verified Email") }, singleLine = true)
                OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text("Display Name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AdminRole.entries.forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(uid, email, displayName, role.name)
                    onDismiss()
                },
                enabled = uid.isNotBlank() && email.isNotBlank() && displayName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = DeepBlack)
            ) {
                Text("Grant Role")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
