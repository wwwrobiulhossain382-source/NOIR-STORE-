package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.DownloadTaskStatus
import com.example.data.local.LocalDownloadEntity
import com.example.data.model.GraphicsMode
import com.example.data.model.InstalledStatus
import com.example.data.model.ResolvedAppState
import com.example.engine.formatBytes
import com.example.ui.theme.DarkEmerald
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNoirPalette
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.Silver

enum class MainNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    EXPLORE("explore", "Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
    UPDATES("updates", "Updates", Icons.Filled.SystemUpdate, Icons.Outlined.SystemUpdate),
    DOWNLOADS("downloads", "Downloads", Icons.Filled.Download, Icons.Outlined.Download),
    PROFILE("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

/**
 * Architectural ambient obsidian backdrop with a restrained top-right emerald aura
 * and subtle tonal depth so screens read like a bespoke NØIR console rather than a flat list.
 */
fun Modifier.noirAtmosphere(isDark: Boolean, baseColor: Color): Modifier = this
    .background(baseColor)
    .drawBehind {
        if (isDark) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        EmeraldGreen.copy(alpha = 0.09f),
                        DarkEmerald.copy(alpha = 0.03f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.06f),
                    radius = size.maxDimension * 0.65f
                )
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        DeepBlack.copy(alpha = 0.45f)
                    )
                )
            )
        } else {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        EmeraldGreen.copy(alpha = 0.07f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.05f),
                    radius = size.maxDimension * 0.5f
                )
            )
        }
    }

@Composable
fun NoirSectionHeader(
    index: String,
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "$index //",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                letterSpacing = 1.6.sp,
                color = EmeraldGreen
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedText
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel.uppercase(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = EmeraldGreen
                )
            }
        }
    }
}

@Composable
fun NoirGlassSurface(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    graphicsMode: GraphicsMode = GraphicsMode.HIGH,
    borderColor: Color? = null,
    content: @Composable () -> Unit
) {
    val palette = LocalNoirPalette.current
    val bgColor = when (graphicsMode) {
        GraphicsMode.LOW -> MaterialTheme.colorScheme.surface
        GraphicsMode.MEDIUM -> palette.cardElevated.copy(alpha = 0.94f)
        GraphicsMode.HIGH -> palette.glassSurface
    }
    val elevation = if (graphicsMode == GraphicsMode.LOW) 0.dp else 10.dp
    Surface(
        modifier = modifier.shadow(elevation = elevation, shape = shape, clip = false),
        shape = shape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor ?: palette.hairlineBorder)
    ) {
        content()
    }
}

@Composable
fun NoirStoreLogoMark(modifier: Modifier = Modifier, size: Dp = 36.dp) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.linearGradient(listOf(Color(0xFF0E1613), DeepBlack))
            )
            .border(1.dp, EmeraldGreen.copy(alpha = 0.55f), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.66f)) {
            val w = this.size.width
            val h = this.size.height
            val outer = Path().apply {
                moveTo(w * 0.5f, 0f)
                lineTo(w, h * 0.5f)
                lineTo(w * 0.5f, h)
                lineTo(0f, h * 0.5f)
                close()
            }
            drawPath(outer, color = EmeraldGreen, style = Stroke(width = w * 0.1f))
            val inner = Path().apply {
                moveTo(w * 0.5f, h * 0.25f)
                lineTo(w * 0.75f, h * 0.5f)
                lineTo(w * 0.5f, h * 0.75f)
                lineTo(w * 0.25f, h * 0.5f)
                close()
            }
            drawPath(inner, color = EmeraldGreen.copy(alpha = 0.88f))
        }
    }
}

@Composable
fun NoirAppEmblem(
    iconKey: String,
    iconUrl: String?,
    appName: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    highlightAccent: Boolean = false
) {
    val palette = LocalNoirPalette.current
    val shape = RoundedCornerShape((size.value * 0.26f).dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.radialGradient(
                    listOf(
                        if (highlightAccent) EmeraldGreen.copy(alpha = 0.16f) else Color(0xFF141C19),
                        DeepBlack
                    )
                )
            )
            .border(
                width = 1.dp,
                color = if (highlightAccent) EmeraldGreen.copy(alpha = 0.45f) else palette.hairlineBorder,
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!iconUrl.isNullOrBlank()) {
            AsyncImage(
                model = iconUrl,
                contentDescription = "$appName icon",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Canvas(modifier = Modifier.size(size * 0.58f)) {
                val w = this.size.width
                val h = this.size.height
                val stroke = w * 0.11f
                when (iconKey) {
                    "noir_music" -> {
                        drawCircle(
                            color = EmeraldGreen,
                            radius = w * 0.36f,
                            style = Stroke(width = stroke)
                        )
                        drawLine(
                            color = Silver,
                            start = Offset(w * 0.5f, h * 0.22f),
                            end = Offset(w * 0.5f, h * 0.78f),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = EmeraldGreen,
                            start = Offset(w * 0.28f, h * 0.38f),
                            end = Offset(w * 0.28f, h * 0.62f),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = EmeraldGreen,
                            start = Offset(w * 0.72f, h * 0.38f),
                            end = Offset(w * 0.72f, h * 0.62f),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round
                        )
                    }
                    "noir_nexus" -> {
                        drawLine(EmeraldGreen, Offset(w * 0.2f, h * 0.25f), Offset(w * 0.8f, h * 0.75f), stroke)
                        drawLine(Silver, Offset(w * 0.8f, h * 0.25f), Offset(w * 0.2f, h * 0.75f), stroke)
                        drawCircle(EmeraldGreen, w * 0.16f, Offset(w * 0.5f, h * 0.5f))
                        drawCircle(Silver, w * 0.11f, Offset(w * 0.2f, h * 0.25f))
                        drawCircle(Silver, w * 0.11f, Offset(w * 0.8f, h * 0.75f))
                    }
                    "noir_atlas" -> {
                        drawCircle(Silver.copy(alpha = 0.7f), w * 0.42f, style = Stroke(stroke * 0.75f))
                        val needle = Path().apply {
                            moveTo(w * 0.5f, h * 0.12f)
                            lineTo(w * 0.66f, h * 0.5f)
                            lineTo(w * 0.5f, h * 0.88f)
                            lineTo(w * 0.34f, h * 0.5f)
                            close()
                        }
                        drawPath(needle, EmeraldGreen)
                    }
                    "noir_vault" -> {
                        val hex = Path().apply {
                            moveTo(w * 0.5f, h * 0.08f)
                            lineTo(w * 0.88f, h * 0.28f)
                            lineTo(w * 0.88f, h * 0.72f)
                            lineTo(w * 0.5f, h * 0.92f)
                            lineTo(w * 0.12f, h * 0.72f)
                            lineTo(w * 0.12f, h * 0.28f)
                            close()
                        }
                        drawPath(hex, EmeraldGreen, style = Stroke(stroke))
                        drawRect(
                            color = Silver,
                            topLeft = Offset(w * 0.38f, h * 0.38f),
                            size = Size(w * 0.24f, h * 0.24f)
                        )
                    }
                    "noir_design_studio" -> {
                        drawRect(
                            color = Silver,
                            topLeft = Offset(w * 0.16f, h * 0.16f),
                            size = Size(w * 0.5f, h * 0.5f),
                            style = Stroke(stroke * 0.85f)
                        )
                        drawCircle(
                            color = EmeraldGreen,
                            radius = w * 0.26f,
                            center = Offset(w * 0.62f, h * 0.62f),
                            style = Stroke(stroke)
                        )
                    }
                    "noir_app_studio" -> {
                        val leftBracket = Path().apply {
                            moveTo(w * 0.38f, h * 0.22f)
                            lineTo(w * 0.14f, h * 0.5f)
                            lineTo(w * 0.38f, h * 0.78f)
                        }
                        val rightBracket = Path().apply {
                            moveTo(w * 0.62f, h * 0.22f)
                            lineTo(w * 0.86f, h * 0.5f)
                            lineTo(w * 0.62f, h * 0.78f)
                        }
                        drawPath(leftBracket, EmeraldGreen, style = Stroke(stroke, cap = StrokeCap.Round))
                        drawPath(rightBracket, EmeraldGreen, style = Stroke(stroke, cap = StrokeCap.Round))
                        drawCircle(Silver, w * 0.08f, Offset(w * 0.5f, h * 0.5f))
                    }
                    else -> {
                        val diamond = Path().apply {
                            moveTo(w * 0.5f, h * 0.1f)
                            lineTo(w * 0.9f, h * 0.5f)
                            lineTo(w * 0.5f, h * 0.9f)
                            lineTo(w * 0.1f, h * 0.5f)
                            close()
                        }
                        drawPath(diamond, EmeraldGreen, style = Stroke(stroke))
                    }
                }
            }
        }
    }
}

@Composable
fun StatusPillBadge(status: InstalledStatus, modifier: Modifier = Modifier) {
    val palette = LocalNoirPalette.current
    val (label, bg, fg) = when (status) {
        InstalledStatus.UP_TO_DATE -> Triple("INSTALLED", DarkEmerald.copy(alpha = 0.28f), EmeraldGreen)
        InstalledStatus.UPDATE_AVAILABLE -> Triple("UPDATE", EmeraldGreen.copy(alpha = 0.22f), EmeraldGreen)
        InstalledStatus.NOT_INSTALLED -> Triple("VERIFIED", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
        InstalledStatus.INCOMPATIBLE -> Triple("INCOMPATIBLE", palette.warningContainer, palette.warning)
        InstalledStatus.UNPUBLISHED -> Triple("STAGED", MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), palette.mutedText)
        InstalledStatus.SIGNATURE_MISMATCH -> Triple("SIGN CONFLICT", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.error)
        InstalledStatus.UNKNOWN -> Triple("UNKNOWN", MaterialTheme.colorScheme.surfaceVariant, palette.mutedText)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = bg,
        border = BorderStroke(0.75.dp, fg.copy(alpha = 0.25f))
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.5.sp,
            letterSpacing = 0.8.sp,
            color = fg,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

/**
 * Architectural Bento tile used for the official NØIR Suite matrix on Home,
 * giving each NØIR product a sculpted dark hardware-module presence instead of Play Store list rows.
 */
@Composable
fun NoirBentoAppTile(
    moduleCode: String,
    resolved: ResolvedAppState,
    activeDownload: LocalDownloadEntity?,
    onCardClick: () -> Unit,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirPalette.current
    val app = resolved.app
    val isLive = app.isPublishedAndDownloadable
    val borderBrush = Brush.verticalGradient(
        listOf(
            if (isLive) EmeraldGreen.copy(alpha = 0.45f) else palette.hairlineBorder,
            palette.hairlineBorder.copy(alpha = 0.4f)
        )
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (palette.isDark) {
                    Brush.linearGradient(listOf(Color(0xFF131917), Color(0xFF0A0E0D)))
                } else {
                    Brush.linearGradient(listOf(palette.cardElevated, MaterialTheme.colorScheme.surface))
                }
            )
            .border(1.dp, borderBrush, RoundedCornerShape(20.dp))
            .clickable(onClick = onCardClick)
            .testTag("bento_card_${app.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = moduleCode,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = palette.mutedText
                )
                StatusPillBadge(status = resolved.status)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NoirAppEmblem(
                    iconKey = app.iconKey,
                    iconUrl = app.iconUrl,
                    appName = app.appName,
                    size = 46.dp,
                    highlightAccent = isLive
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = app.shortDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )

            if (activeDownload != null &&
                (activeDownload.taskStatus == DownloadTaskStatus.DOWNLOADING ||
                    activeDownload.taskStatus == DownloadTaskStatus.VERIFYING)
            ) {
                LinearProgressIndicator(
                    progress = { activeDownload.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = EmeraldGreen,
                    trackColor = palette.hairlineBorder
                )
            }

            HorizontalDivider(color = palette.hairlineBorder.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isLive) "v${app.currentVersionName}" else "AWAITING APK",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = if (isLive) EmeraldGreen else palette.mutedText
                )
                val ctaLabel = when {
                    activeDownload?.taskStatus == DownloadTaskStatus.DOWNLOADING ->
                        "${(activeDownload.progressFraction * 100).toInt()}%"
                    activeDownload?.taskStatus == DownloadTaskStatus.VERIFYING -> "VERIFY"
                    resolved.status == InstalledStatus.UP_TO_DATE -> "OPEN"
                    resolved.status == InstalledStatus.UPDATE_AVAILABLE -> "UPDATE"
                    resolved.status == InstalledStatus.NOT_INSTALLED -> "GET"
                    else -> "INSPECT"
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isLive) EmeraldGreen.copy(alpha = 0.16f) else Color.Transparent,
                    border = BorderStroke(
                        1.dp,
                        if (isLive) EmeraldGreen.copy(alpha = 0.5f) else palette.hairlineBorder
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onPrimaryAction)
                        .minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = ctaLabel,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        color = if (isLive) EmeraldGreen else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun NoirAppCard(
    resolved: ResolvedAppState,
    activeDownload: LocalDownloadEntity?,
    onCardClick: () -> Unit,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirPalette.current
    val app = resolved.app
    val isLive = app.isPublishedAndDownloadable
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (palette.isDark) {
                    Brush.linearGradient(listOf(Color(0xFF131917), Color(0xFF0A0E0D)))
                } else {
                    Brush.linearGradient(listOf(palette.cardElevated, MaterialTheme.colorScheme.surface))
                }
            )
            .border(
                width = 1.dp,
                color = if (isLive) EmeraldGreen.copy(alpha = 0.35f) else palette.hairlineBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onCardClick)
            .testTag("app_card_${app.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NoirAppEmblem(
                    iconKey = app.iconKey,
                    iconUrl = app.iconUrl,
                    appName = app.appName,
                    size = 52.dp,
                    highlightAccent = isLive
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = app.appName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        StatusPillBadge(status = resolved.status)
                    }
                    Text(
                        text = "${app.packageName} · ${app.category}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = palette.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val versionSizeText = if (isLive) {
                        "v${app.currentVersionName} · ${formatBytes(app.apkFileSize)} · SDK ${app.minSdkVersion}+"
                    } else {
                        "AWAITING SIGNED APK RELEASE"
                    }
                    Text(
                        text = versionSizeText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = if (isLive) EmeraldGreen else palette.mutedText
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = app.shortDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (activeDownload != null &&
                (activeDownload.taskStatus == DownloadTaskStatus.DOWNLOADING ||
                    activeDownload.taskStatus == DownloadTaskStatus.VERIFYING)
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { activeDownload.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = EmeraldGreen,
                    trackColor = palette.hairlineBorder
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = palette.hairlineBorder.copy(alpha = 0.55f))
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (app.downloadCount > 0) "${app.downloadCount} VERIFIED INSTALLS" else app.developerName.uppercase(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 0.6.sp,
                    color = palette.mutedText
                )
                AppActionChipButton(
                    status = resolved.status,
                    activeDownload = activeDownload,
                    onClick = onPrimaryAction,
                    testTag = "app_action_${app.id}"
                )
            }
        }
    }
}

@Composable
fun AppActionChipButton(
    status: InstalledStatus,
    activeDownload: LocalDownloadEntity?,
    onClick: () -> Unit,
    testTag: String
) {
    val isDownloading = activeDownload?.taskStatus == DownloadTaskStatus.DOWNLOADING ||
        activeDownload?.taskStatus == DownloadTaskStatus.VERIFYING
    val isReadyToInstall = activeDownload?.taskStatus == DownloadTaskStatus.COMPLETED &&
        !activeDownload.localFilePath.isNullOrBlank() &&
        (status == InstalledStatus.NOT_INSTALLED || status == InstalledStatus.UPDATE_AVAILABLE)

    when {
        isDownloading -> {
            OutlinedButton(
                onClick = onClick,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(38.dp)
                    .minimumInteractiveComponentSize()
                    .testTag(testTag),
                border = BorderStroke(1.dp, EmeraldGreen)
            ) {
                val pct = (activeDownload.progressFraction * 100).toInt()
                Text("$pct%", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = EmeraldGreen)
            }
        }
        isReadyToInstall -> {
            Button(
                onClick = onClick,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(38.dp)
                    .minimumInteractiveComponentSize()
                    .testTag(testTag),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldGreen,
                    contentColor = DeepBlack
                )
            ) {
                Text("INSTALL APK", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        status == InstalledStatus.UP_TO_DATE -> {
            OutlinedButton(
                onClick = onClick,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(38.dp)
                    .minimumInteractiveComponentSize()
                    .testTag(testTag),
                border = BorderStroke(1.dp, EmeraldGreen)
            ) {
                Text("OPEN", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = EmeraldGreen)
            }
        }
        status == InstalledStatus.UPDATE_AVAILABLE || status == InstalledStatus.NOT_INSTALLED -> {
            Button(
                onClick = onClick,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(38.dp)
                    .minimumInteractiveComponentSize()
                    .testTag(testTag),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldGreen,
                    contentColor = DeepBlack
                )
            ) {
                Text(
                    if (status == InstalledStatus.UPDATE_AVAILABLE) "UPDATE" else "INSTALL",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        else -> {
            OutlinedButton(
                onClick = onClick,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(38.dp)
                    .minimumInteractiveComponentSize()
                    .testTag(testTag)
            ) {
                Text("INSPECT", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun NoirFloatingCapsuleNav(
    selectedTab: MainNavTab,
    updateCount: Int,
    hasActiveDownload: Boolean,
    visible: Boolean,
    graphicsMode: GraphicsMode,
    reducedAnimations: Boolean,
    onSelectTab: (MainNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirPalette.current
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (reducedAnimations) fadeIn() else slideInVertically(
            initialOffsetY = { it },
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
        ) + fadeIn(),
        exit = if (reducedAnimations) fadeOut() else slideOutVertically(
            targetOffsetY = { it },
            animationSpec = spring(stiffness = Spring.StiffnessMedium)
        ) + fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            val dockShape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .shadow(if (graphicsMode == GraphicsMode.LOW) 0.dp else 14.dp, dockShape)
                    .clip(dockShape)
                    .background(
                        if (graphicsMode == GraphicsMode.LOW) MaterialTheme.colorScheme.surface
                        else if (palette.isDark) Color(0xEC080C0A)
                        else palette.glassSurface
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                palette.hairlineBorder,
                                EmeraldGreen.copy(alpha = 0.4f),
                                palette.hairlineBorder
                            )
                        ),
                        shape = dockShape
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MainNavTab.entries.forEach { tab ->
                        val selected = tab == selectedTab
                        val fg = if (selected) EmeraldGreen else palette.mutedText
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectTab(tab) }
                                .minimumInteractiveComponentSize()
                                .padding(vertical = 6.dp)
                                .testTag("nav_${tab.route}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            BadgedBox(
                                badge = {
                                    if (tab == MainNavTab.UPDATES && updateCount > 0) {
                                        Badge(
                                            containerColor = EmeraldGreen,
                                            contentColor = DeepBlack
                                        ) {
                                            Text(updateCount.toString())
                                        }
                                    } else if (tab == MainNavTab.DOWNLOADS && hasActiveDownload) {
                                        Badge(containerColor = EmeraldGreen)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                    tint = fg,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = tab.label.uppercase(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                letterSpacing = 0.6.sp,
                                color = fg,
                                maxLines = 1,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                            Box(
                                modifier = Modifier
                                    .width(if (selected) 18.dp else 0.dp)
                                    .height(2.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) EmeraldGreen else Color.Transparent)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoirNavigationRail(
    selectedTab: MainNavTab,
    updateCount: Int,
    hasActiveDownload: Boolean,
    onSelectTab: (MainNavTab) -> Unit
) {
    val palette = LocalNoirPalette.current
    NavigationRail(
        containerColor = if (palette.isDark) DeepBlack else palette.deepBackdrop,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        NoirStoreLogoMark(size = 40.dp)
        Spacer(modifier = Modifier.height(24.dp))
        MainNavTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("rail_${tab.route}"),
                icon = {
                    BadgedBox(
                        badge = {
                            if (tab == MainNavTab.UPDATES && updateCount > 0) {
                                Badge(containerColor = EmeraldGreen, contentColor = DeepBlack) {
                                    Text(updateCount.toString())
                                }
                            } else if (tab == MainNavTab.DOWNLOADS && hasActiveDownload) {
                                Badge(containerColor = EmeraldGreen)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label
                        )
                    }
                },
                label = {
                    Text(
                        text = tab.label.uppercase(),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = EmeraldGreen,
                    selectedTextColor = EmeraldGreen,
                    indicatorColor = EmeraldGreen.copy(alpha = 0.16f),
                    unselectedIconColor = palette.mutedText,
                    unselectedTextColor = palette.mutedText
                )
            )
        }
    }
}

@Composable
fun FloatingMiniDownloadBar(
    download: LocalDownloadEntity,
    graphicsMode: GraphicsMode,
    onPauseResume: () -> Unit,
    onOpenDownloads: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoirPalette.current
    val pct = (download.progressFraction * 100).toInt()
    NoirGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .clickable(onClick = onOpenDownloads)
            .testTag("mini_download_bar"),
        shape = RoundedCornerShape(18.dp),
        graphicsMode = graphicsMode,
        borderColor = EmeraldGreen.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(EmeraldGreen.copy(alpha = 0.15f))
                    .border(1.dp, EmeraldGreen.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = "Active download",
                    tint = EmeraldGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${download.appName} · $pct%",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val statusDetail = if (download.taskStatus == DownloadTaskStatus.VERIFYING) {
                    "VERIFYING SHA-256 INTEGRITY..."
                } else {
                    "${formatBytes(download.downloadedBytes)} / ${formatBytes(download.totalBytes)} · ${formatBytes(download.speedBytesPerSec)}/s"
                }
                Text(
                    text = statusDetail,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = palette.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { download.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = EmeraldGreen,
                    trackColor = palette.hairlineBorder
                )
            }
            IconButton(
                onClick = onPauseResume,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = if (download.taskStatus == DownloadTaskStatus.PAUSED) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    contentDescription = if (download.taskStatus == DownloadTaskStatus.PAUSED) "Resume download" else "Pause download",
                    tint = EmeraldGreen
                )
            }
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val palette = LocalNoirPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_state_vault),
            contentDescription = title,
            modifier = Modifier
                .widthIn(max = 220.dp)
                .height(145.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, palette.hairlineBorder, RoundedCornerShape(18.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.mutedText
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, EmeraldGreen)
            ) {
                Text(actionLabel.uppercase(), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = EmeraldGreen)
            }
        }
    }
}

@Composable
fun TrustSecurityBanner(modifier: Modifier = Modifier) {
    val palette = LocalNoirPalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (palette.isDark) ObsidianBlack else palette.cardElevated,
        border = BorderStroke(1.dp, palette.hairlineBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Security,
                contentDescription = "Security notice",
                tint = EmeraldGreen,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "SHA-256 verification confirms package integrity prior to Android installer handoff.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedText
            )
        }
    }
}
