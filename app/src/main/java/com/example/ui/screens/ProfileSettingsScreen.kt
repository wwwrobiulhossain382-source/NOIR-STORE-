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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.local.NoirUserSettings
import com.example.data.model.AdminRole
import com.example.data.model.GraphicsMode
import com.example.data.model.ResolvedAppState
import com.example.data.model.SavedApp
import com.example.data.model.SupportCategory
import com.example.data.model.SupportRequest
import com.example.data.model.TextScaleOption
import com.example.data.model.ThemeMode
import com.example.data.model.UserProfile
import com.example.data.remote.UserRepository
import com.example.engine.formatBytes
import com.example.ui.components.AdminAccessNoticeCard
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.noirAtmosphere
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.LocalNoirPalette
import com.google.firebase.auth.FirebaseUser

@Composable
fun ProfileSettingsScreen(
    currentUser: FirebaseUser?,
    userProfile: UserProfile?,
    adminRole: AdminRole?,
    savedApps: List<SavedApp>,
    installedApps: List<ResolvedAppState>,
    supportRequests: List<SupportRequest>,
    settings: NoirUserSettings,
    localCacheBytes: Long,
    userRepository: UserRepository,
    listState: LazyListState,
    bottomContentPadding: Dp,
    onOpenAdminDashboard: () -> Unit,
    onOpenAppDetails: (String) -> Unit,
    onOpenDownloads: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (String) -> Unit,
    onTextScaleChange: (TextScaleOption) -> Unit,
    onGraphicsModeChange: (GraphicsMode) -> Unit,
    onReducedAnimChange: (Boolean) -> Unit,
    onBatteryConsciousChange: (Boolean) -> Unit,
    onWifiOnlyChange: (Boolean) -> Unit,
    onAutoCheckUpdatesChange: (Boolean) -> Unit,
    onNotifyNewAppsChange: (Boolean) -> Unit,
    onNotifyUpdatesChange: (Boolean) -> Unit,
    onNotifyImportantChange: (Boolean) -> Unit,
    onNotifyMaintenanceChange: (Boolean) -> Unit,
    onScreenReaderChange: (Boolean) -> Unit,
    onPrivacyChange: (Boolean) -> Unit,
    onToggleNoirId: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onSubmitSupport: (category: String, subject: String, message: String, appId: String?) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val palette = LocalNoirPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showSupportDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showLegalDialog by remember { mutableStateOf(false) }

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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.statusBarsPadding()) {
                Text(
                    text = "01 // IDENTITY & CONTROL",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldGreen
                )
                Text(text = "Profile & Settings", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "NØIR Ecosystem identity, preferences, and support",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedText
                )
            }
        }

        // Account / Guest Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.cardElevated,
                border = BorderStroke(1.dp, palette.hairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (currentUser == null) {
                        Text("Guest Mode Active", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "You can browse and download public NØIR releases as a guest. Sign in with Google to sync saved apps, download history, support tickets, or access NØIR Admin controls.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedText
                        )
                        GoogleSignInButton(
                            userRepository = userRepository,
                            onAuthSuccess = { onShowMessage("Signed in to NØIR APP STORE.") },
                            onAuthError = { msg -> onShowMessage(msg) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = userProfile?.displayName ?: currentUser.displayName ?: "NØIR Member",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = currentUser.email ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedText
                                )
                                Text(
                                    text = "Account status: ${userProfile?.accountStatus ?: "ACTIVE"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldGreen
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    userRepository.signOut(credentialManager, scope) {
                                        onShowMessage("Signed out.")
                                    }
                                },
                                modifier = Modifier.testTag("sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sign Out")
                            }
                        }

                        HorizontalDivider(color = palette.hairlineBorder)
                        SettingsSwitchRow(
                            title = "NØIR ID Integration Readiness",
                            subtitle = "Prepare this account for unified NØIR ID & NØIR Cloud handoff",
                            checked = userProfile?.noirIdLinked == true,
                            onCheckedChange = onToggleNoirId
                        )
                    }
                }
            }
        }

        // Admin Control Center Entry (only visible to authorized admins)
        if (adminRole != null) {
            item {
                AdminAccessNoticeCard(
                    onOpenAdmin = onOpenAdminDashboard,
                    roleLabel = adminRole.label
                )
            }
        }

        // Installed NØIR Apps & Saved Apps Summary
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.cardElevated,
                border = BorderStroke(1.dp, palette.hairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Your NØIR Ecosystem", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Installed NØIR apps detected: ${installedApps.size} · Saved library: ${savedApps.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedText
                    )
                    if (savedApps.isNotEmpty()) {
                        savedApps.forEach { saved ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Bookmark, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(16.dp))
                                    Text(saved.appName, style = MaterialTheme.typography.bodyMedium)
                                }
                                TextButton(onClick = { onOpenAppDetails(saved.appId) }) {
                                    Text("Open", color = EmeraldGreen)
                                }
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenDownloads,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open Download History & Storage")
                    }
                }
            }
        }

        // Appearance & Display Settings
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.cardElevated,
                border = BorderStroke(1.dp, palette.hairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Appearance & Accessibility", style = MaterialTheme.typography.titleMedium)

                    Text("Theme", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { onThemeChange(mode) },
                                label = { Text(mode.name, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("Text Size", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextScaleOption.entries.forEach { opt ->
                            FilterChip(
                                selected = settings.textScale == opt,
                                onClick = { onTextScaleChange(opt) },
                                label = { Text(opt.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("Language", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("English (Global)", "Deutsch", "Français").forEach { lang ->
                            FilterChip(
                                selected = settings.language == lang,
                                onClick = { onLanguageChange(lang) },
                                label = { Text(lang, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("Graphics & Surfaces", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GraphicsMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.graphicsMode == mode,
                                onClick = { onGraphicsModeChange(mode) },
                                label = { Text(mode.name, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    SettingsSwitchRow(
                        title = "Reduced Animations",
                        subtitle = "Minimize motion transitions across navigation and cards",
                        checked = settings.reducedAnimations,
                        onCheckedChange = onReducedAnimChange
                    )
                    SettingsSwitchRow(
                        title = "Battery-Conscious Mode",
                        subtitle = "Reduce background checks and glass depth effects",
                        checked = settings.batteryConsciousMode,
                        onCheckedChange = onBatteryConsciousChange
                    )
                    SettingsSwitchRow(
                        title = "Screen Reader Hints",
                        subtitle = "Provide extended accessibility announcements",
                        checked = settings.screenReaderHints,
                        onCheckedChange = onScreenReaderChange
                    )
                }
            }
        }

        // Download, Update, Notification & Privacy Controls
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.cardElevated,
                border = BorderStroke(1.dp, palette.hairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Downloads, Updates & Privacy", style = MaterialTheme.typography.titleMedium)
                    SettingsSwitchRow(
                        title = "Wi-Fi-Only Downloads",
                        subtitle = "Pause APK downloads when on metered cellular networks",
                        checked = settings.wifiOnlyDownloads,
                        onCheckedChange = onWifiOnlyChange
                    )
                    SettingsSwitchRow(
                        title = "Auto-Check Updates",
                        subtitle = "Compare installed NØIR versions when opening the store",
                        checked = settings.autoCheckUpdates,
                        onCheckedChange = onAutoCheckUpdatesChange
                    )
                    SettingsSwitchRow(
                        title = "New App Alerts",
                        subtitle = "Notify when new official NØIR apps launch",
                        checked = settings.notifyNewApps,
                        onCheckedChange = onNotifyNewAppsChange
                    )
                    SettingsSwitchRow(
                        title = "Update Alerts",
                        subtitle = "Notify when compatible newer versions are published",
                        checked = settings.notifyUpdates,
                        onCheckedChange = onNotifyUpdatesChange
                    )
                    SettingsSwitchRow(
                        title = "Important & Maintenance Notices",
                        subtitle = "Critical release and infrastructure announcements",
                        checked = settings.notifyImportantNotices && settings.notifyMaintenance,
                        onCheckedChange = {
                            onNotifyImportantChange(it)
                            onNotifyMaintenanceChange(it)
                        }
                    )
                    SettingsSwitchRow(
                        title = "Privacy-First Minimal Telemetry",
                        subtitle = "No unrestricted installed-app inventory collection",
                        checked = settings.privacyMinimalTelemetry,
                        onCheckedChange = onPrivacyChange
                    )
                    HorizontalDivider(color = palette.hairlineBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("APK Cache & Storage", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Current cache: ${formatBytes(localCacheBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedText
                            )
                        }
                        OutlinedButton(onClick = onClearCache) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clear Cache")
                        }
                    }
                }
            }
        }

        // Help, Support & About
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.cardElevated,
                border = BorderStroke(1.dp, palette.hairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Help, Support & About", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showHelpDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Help Center")
                        }
                        Button(
                            onClick = { showSupportDialog = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldGreen,
                                contentColor = DeepBlack
                            )
                        ) {
                            Text("Contact Support")
                        }
                    }
                    if (supportRequests.isNotEmpty()) {
                        HorizontalDivider(color = palette.hairlineBorder)
                        Text("My Support Tickets (${supportRequests.size})", style = MaterialTheme.typography.labelLarge)
                        supportRequests.take(3).forEach { req ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(req.subject, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                Text(req.status, style = MaterialTheme.typography.labelSmall, color = EmeraldGreen)
                            }
                        }
                    }
                    HorizontalDivider(color = palette.hairlineBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("NØIR APP STORE v1.0.0", style = MaterialTheme.typography.titleSmall)
                            Text("NØIR Technology Company", style = MaterialTheme.typography.bodySmall, color = palette.mutedText)
                        }
                        TextButton(onClick = { showLegalDialog = true }) {
                            Text("Privacy & Terms", color = EmeraldGreen)
                        }
                    }
                }
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = palette.cardElevated,
            title = { Text("NØIR Help & Troubleshooting") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Installation Permission: Enable 'Allow from this source' in Android Settings when installing your first NØIR APK.", style = MaterialTheme.typography.bodySmall)
                    Text("• Download Checksum: Every APK is verified against its published SHA-256 hash before Android installer handoff.", style = MaterialTheme.typography.bodySmall)
                    Text("• Update Signature Mismatch: Updates require the exact same signing certificate and package name as the installed version.", style = MaterialTheme.typography.bodySmall)
                    Text("• Windows / Desktop: Android APKs require a compatible Android device to install and run.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Close") }
            }
        )
    }

    if (showLegalDialog) {
        AlertDialog(
            onDismissRequest = { showLegalDialog = false },
            containerColor = palette.cardElevated,
            icon = { Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = EmeraldGreen) },
            title = { Text("Privacy Policy & Terms") },
            text = {
                Text(
                    "NØIR APP STORE collects only the minimum data needed to deliver verified APK updates and sync your optional account library. We never sell personal data or harvest unrestricted lists of installed third-party apps.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                TextButton(onClick = { showLegalDialog = false }) { Text("Understood") }
            }
        )
    }

    if (showSupportDialog) {
        var selectedCategory by remember { mutableStateOf(SupportCategory.GENERAL) }
        var subject by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            containerColor = palette.cardElevated,
            title = { Text("Contact NØIR Support") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(SupportCategory.INSTALL, SupportCategory.DOWNLOAD, SupportCategory.INVALID_APK, SupportCategory.GENERAL).forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.name, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Details") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitSupport(selectedCategory.name, subject, message, null)
                        showSupportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen, contentColor = DeepBlack)
                ) {
                    Text("Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSupportDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalNoirPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = palette.mutedText)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DeepBlack,
                checkedTrackColor = EmeraldGreen
            )
        )
    }
}
