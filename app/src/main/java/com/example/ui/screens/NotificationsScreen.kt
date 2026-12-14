package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.NotificationType
import com.example.data.model.StoreNotification
import com.example.ui.components.EmptyStateView
import com.example.ui.components.noirAtmosphere
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.LocalNoirPalette
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun NotificationsScreen(
    notifications: List<StoreNotification>,
    readIds: Set<String>,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onNotificationClick: (StoreNotification) -> Unit
) {
    val palette = LocalNoirPalette.current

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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(
                        text = "01 // DISPATCH INBOX",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGreen
                    )
                    Text("Notifications", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Release alerts & NØIR platform notices",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedText
                    )
                }
            }
        }

        if (notifications.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No Notifications",
                    subtitle = "New release alerts, security updates, and platform notices will appear here."
                )
            }
        } else {
            items(notifications, key = { it.id }) { item ->
                val isUnread = !readIds.contains(item.id)
                val typeLabel = NotificationType.safeValueOf(item.type).label
                val dateText = item.createdAt?.toDate()?.let {
                    SimpleDateFormat("MMM d · HH:mm", Locale.getDefault()).format(it)
                } ?: "Recent"
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNotificationClick(item) },
                    shape = RoundedCornerShape(16.dp),
                    color = palette.cardElevated,
                    border = BorderStroke(
                        1.dp,
                        if (isUnread) EmeraldGreen.copy(alpha = 0.5f) else palette.hairlineBorder
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Notifications,
                                    contentDescription = null,
                                    tint = if (isUnread) EmeraldGreen else palette.mutedText
                                )
                                Text(
                                    text = typeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isUnread) EmeraldGreen else palette.mutedText
                                )
                            }
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.mutedText
                            )
                        }
                        Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = item.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedText
                        )
                        if (!item.targetAppId.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Tap to view application →",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldGreen
                            )
                        }
                    }
                }
            }
        }
    }
}
