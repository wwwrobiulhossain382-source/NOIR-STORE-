package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.LocalDownloadEntity
import com.example.data.model.AppCategory
import com.example.data.model.InstalledStatus
import com.example.data.model.PlatformSettings
import com.example.data.model.PublicationStatus
import com.example.data.model.ResolvedAppState
import com.example.data.model.UiState
import com.example.engine.formatBytes
import com.example.ui.components.AppActionChipButton
import com.example.ui.components.NoirAppEmblem
import com.example.ui.components.NoirBentoAppTile
import com.example.ui.components.NoirSectionHeader
import com.example.ui.components.NoirStoreLogoMark
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.noirAtmosphere
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNoirPalette

@Composable
fun HomeScreen(
    appsState: UiState<List<ResolvedAppState>>,
    downloads: List<LocalDownloadEntity>,
    unreadNotificationCount: Int,
    platformSettings: PlatformSettings?,
    isSignedIn: Boolean,
    listState: LazyListState,
    bottomContentPadding: Dp,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenExploreCategory: (String) -> Unit,
    onOpenExploreAll: () -> Unit,
    onAppClick: (String) -> Unit,
    onAppPrimaryAction: (ResolvedAppState) -> Unit
) {
    val palette = LocalNoirPalette.current

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .noirAtmosphere(palette.isDark, MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // A. Architectural Header + Frosted Utility Cluster
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NoirStoreLogoMark(size = 40.dp)
                    Column {
                        Text(
                            text = "NØIR APP STORE",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "YOUR APPS. ONE ECOSYSTEM.",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.1.sp,
                            color = EmeraldGreen
                        )
                    }
                }

                // Unified frosted utility pill instead of generic Play Store toolbar icons
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = palette.glassSurface,
                    border = BorderStroke(1.dp, palette.hairlineBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier
                                .size(42.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("home_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search applications",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier
                                .size(42.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("home_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationCount > 0) {
                                        Badge(
                                            containerColor = EmeraldGreen,
                                            contentColor = DeepBlack
                                        ) {
                                            Text(unreadNotificationCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = "Notifications",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenProfile,
                            modifier = Modifier
                                .size(42.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("home_profile_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSignedIn) EmeraldGreen.copy(alpha = 0.22f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        1.dp,
                                        if (isSignedIn) EmeraldGreen else palette.hairlineBorder,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "User profile",
                                    tint = if (isSignedIn) EmeraldGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Maintenance Banner if enabled by Super Admin
        if (platformSettings?.maintenanceMode == true && platformSettings.maintenanceNotice.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.warningContainer,
                    border = BorderStroke(1.dp, palette.warning.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = platformSettings.maintenanceNotice,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.warning,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        when (appsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = EmeraldGreen)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = appsState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            is UiState.Success -> {
                val allApps = appsState.data
                val featuredApps = allApps.filter { it.app.featured }.ifEmpty { allApps.take(3) }
                val noirCollection = allApps.filter {
                    it.app.developerName.contains("NØIR", ignoreCase = true)
                }
                val publishedApps = allApps.filter {
                    it.app.publicationStatus == PublicationStatus.PUBLISHED.name && it.app.isPublishedAndDownloadable
                }
                val installedCount = allApps.count { it.installedInfo.installed }
                val recentlyAdded = publishedApps.sortedByDescending { it.app.createdAt?.seconds ?: 0L }
                val popularApps = publishedApps.sortedByDescending { it.app.downloadCount }
                val recentlyUpdated = publishedApps.sortedByDescending { it.app.updatedAt?.seconds ?: 0L }

                // B. Unified Interactive Flagship Spotlight Stage (Pager)
                item {
                    val pagerState = rememberPagerState(pageCount = { featuredApps.size.coerceAtLeast(1) })
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalPager(
                            state = pagerState,
                            pageSpacing = 12.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) { page ->
                            val resolved = featuredApps[page]
                            val dl = downloads.firstOrNull {
                                it.appId == resolved.app.id && it.versionCode == resolved.app.currentVersionCode
                            }
                            FlagshipSpotlightStage(
                                index = page + 1,
                                total = featuredApps.size,
                                resolved = resolved,
                                activeDownload = dl,
                                onInspect = { onAppClick(resolved.app.id) },
                                onPrimaryAction = { onAppPrimaryAction(resolved) }
                            )
                        }

                        // Precision bar indicators
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                repeat(featuredApps.size) { idx ->
                                    val active = idx == pagerState.currentPage
                                    Box(
                                        modifier = Modifier
                                            .width(if (active) 28.dp else 10.dp)
                                            .height(3.dp)
                                            .clip(CircleShape)
                                            .background(if (active) EmeraldGreen else palette.hairlineBorder)
                                    )
                                }
                            }
                            Text(
                                text = "SYS // ${publishedApps.size} LIVE · $installedCount ON DEVICE",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp,
                                color = palette.mutedText
                            )
                        }
                    }
                }

                // C. NØIR Collection — Architectural Bento Matrix
                item {
                    NoirSectionHeader(
                        index = "01",
                        title = "NØIR Collection",
                        subtitle = "Official NØIR Technology ecosystem suite",
                        actionLabel = "Catalog",
                        onAction = onOpenExploreAll
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val columns = if (maxWidth >= 720.dp) 3 else 2
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            noirCollection.chunked(columns).forEachIndexed { rowIndex, rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEachIndexed { colIndex, itemState ->
                                        val num = rowIndex * columns + colIndex + 1
                                        val dl = downloads.firstOrNull {
                                            it.appId == itemState.app.id && it.versionCode == itemState.app.currentVersionCode
                                        }
                                        NoirBentoAppTile(
                                            moduleCode = "N-0$num",
                                            resolved = itemState,
                                            activeDownload = dl,
                                            onCardClick = { onAppClick(itemState.app.id) },
                                            onPrimaryAction = { onAppPrimaryAction(itemState) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(columns - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // D. Live Release Ledger (Recently Added / Popular / Updated)
                item {
                    NoirSectionHeader(
                        index = "02",
                        title = "Release Ledger",
                        subtitle = "Verified cryptographic builds & live distribution"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (recentlyAdded.isEmpty()) {
                        // Crisp architectural staging strip instead of generic Play Store placeholder box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF101614), Color(0xFF0B0F0E))
                                    )
                                )
                                .border(1.dp, palette.hairlineBorder, RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldGreen.copy(alpha = 0.7f))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "0 PUBLISHED APK BUILDS",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        letterSpacing = 0.8.sp,
                                        color = EmeraldGreen
                                    )
                                    Text(
                                        text = "The 6 official NØIR modules above remain staged until signed APK binaries are verified and published.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.mutedText
                                    )
                                }
                            }
                        }
                    } else {
                        LedgerSectionBlock(
                            label = "NEWLY PUBLISHED",
                            items = recentlyAdded.take(4),
                            downloads = downloads,
                            onAppClick = onAppClick,
                            onPrimaryAction = onAppPrimaryAction
                        )
                    }
                }

                if (popularApps.isNotEmpty()) {
                    item {
                        LedgerSectionBlock(
                            label = "MOST DOWNLOADED",
                            items = popularApps.take(4),
                            downloads = downloads,
                            onAppClick = onAppClick,
                            onPrimaryAction = onAppPrimaryAction
                        )
                    }
                }

                if (recentlyUpdated.isNotEmpty()) {
                    item {
                        LedgerSectionBlock(
                            label = "RECENTLY UPDATED",
                            items = recentlyUpdated.take(4),
                            downloads = downloads,
                            onAppClick = onAppClick,
                            onPrimaryAction = onAppPrimaryAction
                        )
                    }
                }

                // E. Ecosystem Categories
                item {
                    NoirSectionHeader(
                        index = "03",
                        title = "Domains",
                        subtitle = "Navigate by capability"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        itemsIndexed(AppCategory.entries) { idx, category ->
                            DomainTileChip(
                                index = "0${idx + 1}",
                                category = category,
                                onClick = { onOpenExploreCategory(category.label) }
                            )
                        }
                    }
                }

                // F. Explore Complete Catalog Portal
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF0E1815), DeepBlack)
                                )
                            )
                            .border(1.dp, EmeraldGreen.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "FULL CATALOG MATRIX",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.2.sp,
                                    color = EmeraldGreen
                                )
                                Text(
                                    text = "Inspect Every NØIR Release",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Query by build status, updates, and architecture.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedText
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = onOpenExploreAll,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldGreen,
                                    contentColor = DeepBlack
                                ),
                                modifier = Modifier.testTag("home_explore_more_button")
                            ) {
                                Text("EXPLORE", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlagshipSpotlightStage(
    index: Int,
    total: Int,
    resolved: ResolvedAppState,
    activeDownload: LocalDownloadEntity?,
    onInspect: () -> Unit,
    onPrimaryAction: () -> Unit
) {
    val palette = LocalNoirPalette.current
    val app = resolved.app
    val isLive = app.isPublishedAndDownloadable

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(228.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(DeepBlack)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(EmeraldGreen.copy(alpha = 0.55f), palette.hairlineBorder)
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onInspect)
            .testTag("spotlight_${app.id}")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_noir_hero_banner),
            contentDescription = app.appName,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.55f),
            contentScale = ContentScale.Crop
        )

        // Asymmetric oversized watermark emblem on the right
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 18.dp, y = (-6).dp)
                .alpha(0.28f)
        ) {
            NoirAppEmblem(
                iconKey = app.iconKey,
                iconUrl = app.iconUrl,
                appName = app.appName,
                size = 148.dp,
                highlightAccent = true
            )
        }

        // Architectural gradient scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            DeepBlack.copy(alpha = 0.96f),
                            DeepBlack.copy(alpha = 0.84f),
                            DeepBlack.copy(alpha = 0.35f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "0$index / 0$total",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = EmeraldGreen
                    )
                    Text(
                        text = "· FLAGSHIP",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                        color = Color(0xFFC4CECA)
                    )
                }
                StatusPillBadge(status = resolved.status)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                NoirAppEmblem(
                    iconKey = app.iconKey,
                    iconUrl = app.iconUrl,
                    appName = app.appName,
                    size = 60.dp,
                    highlightAccent = true
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.shortDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFC4CECA),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isLive) {
                        "v${app.currentVersionName} · ${formatBytes(app.apkFileSize)} · SHA-256"
                    } else {
                        "${app.category.uppercase()} · AWAITING RELEASE"
                    },
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = if (isLive) EmeraldGreen else Color(0xFF8C9792),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                AppActionChipButton(
                    status = resolved.status,
                    activeDownload = activeDownload,
                    onClick = onPrimaryAction,
                    testTag = "featured_action_${app.id}"
                )
            }
        }
    }
}

@Composable
private fun LedgerSectionBlock(
    label: String,
    items: List<ResolvedAppState>,
    downloads: List<LocalDownloadEntity>,
    onAppClick: (String) -> Unit,
    onPrimaryAction: (ResolvedAppState) -> Unit
) {
    val palette = LocalNoirPalette.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (palette.isDark) Color(0xFF0E1311) else palette.cardElevated,
        border = BorderStroke(1.dp, palette.hairlineBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                letterSpacing = 1.2.sp,
                color = EmeraldGreen,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
            items.forEachIndexed { idx, resolved ->
                val app = resolved.app
                val dl = downloads.firstOrNull {
                    it.appId == app.id && it.versionCode == app.currentVersionCode
                }
                HorizontalDivider(color = palette.hairlineBorder.copy(alpha = 0.6f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAppClick(app.id) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "0${idx + 1}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = palette.mutedText
                    )
                    NoirAppEmblem(
                        iconKey = app.iconKey,
                        iconUrl = app.iconUrl,
                        appName = app.appName,
                        size = 42.dp,
                        highlightAccent = true
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.appName,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "v${app.currentVersionName} · ${formatBytes(app.apkFileSize)} · ${app.downloadCount} installs",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = palette.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    AppActionChipButton(
                        status = resolved.status,
                        activeDownload = dl,
                        onClick = { onPrimaryAction(resolved) },
                        testTag = "ledger_action_${app.id}"
                    )
                }
            }
        }
    }
}

@Composable
private fun DomainTileChip(
    index: String,
    category: AppCategory,
    onClick: () -> Unit
) {
    val palette = LocalNoirPalette.current
    val icon: ImageVector = when (category) {
        AppCategory.MUSIC_AUDIO -> Icons.Filled.MusicNote
        AppCategory.PRODUCTIVITY -> Icons.Filled.Workspaces
        AppCategory.PERSONALIZATION -> Icons.Filled.Speed
        AppCategory.SECURITY_PRIVACY -> Icons.Filled.Security
        AppCategory.TOOLS_UTILITIES -> Icons.Filled.Build
        AppCategory.DESIGN_CREATIVITY -> Icons.Filled.Palette
        AppCategory.OTHER_NOIR -> Icons.Filled.Category
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (palette.isDark) Color(0xFF101513) else palette.cardElevated)
            .border(1.dp, palette.hairlineBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = index,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = EmeraldGreen
            )
            Icon(
                imageVector = icon,
                contentDescription = category.label,
                tint = EmeraldGreen,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = category.label,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
