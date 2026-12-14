package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.LocalDownloadEntity
import com.example.data.model.AppCategory
import com.example.data.model.InstalledStatus
import com.example.data.model.PublicationStatus
import com.example.data.model.ResolvedAppState
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.NoirAppCard
import com.example.ui.components.noirAtmosphere
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.LocalNoirPalette
import com.example.viewmodel.ExploreFilter
import com.example.viewmodel.ExploreSort

@Composable
fun ExploreScreen(
    appsState: UiState<List<ResolvedAppState>>,
    downloads: List<LocalDownloadEntity>,
    initialCategoryFilter: String?,
    listState: LazyListState,
    bottomContentPadding: Dp,
    onAppClick: (String) -> Unit,
    onAppPrimaryAction: (ResolvedAppState) -> Unit
) {
    val palette = LocalNoirPalette.current
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable(initialCategoryFilter) {
        mutableStateOf(initialCategoryFilter)
    }
    var selectedFilter by rememberSaveable { mutableStateOf(ExploreFilter.ALL) }
    var selectedSort by rememberSaveable { mutableStateOf(ExploreSort.RECENTLY_UPDATED) }

    val filteredApps = remember(appsState, query, selectedCategory, selectedFilter, selectedSort) {
        val list = (appsState as? UiState.Success)?.data ?: emptyList()
        list.filter { item ->
            val q = query.trim()
            val matchesQuery = q.isBlank() ||
                item.app.appName.contains(q, ignoreCase = true) ||
                item.app.category.contains(q, ignoreCase = true) ||
                item.app.developerName.contains(q, ignoreCase = true) ||
                item.app.packageName.contains(q, ignoreCase = true)

            val matchesCategory = selectedCategory == null ||
                item.app.category.equals(selectedCategory, ignoreCase = true)

            val matchesFilter = when (selectedFilter) {
                ExploreFilter.ALL -> true
                ExploreFilter.PUBLISHED_ONLY ->
                    item.app.publicationStatus == PublicationStatus.PUBLISHED.name && item.app.isPublishedAndDownloadable
                ExploreFilter.INSTALLED -> item.installedInfo.installed
                ExploreFilter.UPDATES_AVAILABLE -> item.status == InstalledStatus.UPDATE_AVAILABLE
            }
            matchesQuery && matchesCategory && matchesFilter
        }.let { matched ->
            when (selectedSort) {
                ExploreSort.RECENTLY_UPDATED -> matched.sortedByDescending { it.app.updatedAt?.seconds ?: 0L }
                ExploreSort.RECENTLY_ADDED -> matched.sortedByDescending { it.app.createdAt?.seconds ?: 0L }
                ExploreSort.POPULARITY -> matched.sortedByDescending { it.app.downloadCount }
                ExploreSort.NAME -> matched.sortedBy { it.app.appName }
            }
        }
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Text(
                    text = "01 // CATALOG MATRIX",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldGreen
                )
                Text(
                    text = "Explore Catalog",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Search verified NØIR apps by name, category, or developer",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedText
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explore_search_input"),
                    placeholder = { Text("Search apps, categories, developers...") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(imageVector = Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldGreen,
                        unfocusedBorderColor = palette.hairlineBorder
                    )
                )
            }
        }

        // Status Filters
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filterLabels = listOf(
                    ExploreFilter.ALL to "All Apps",
                    ExploreFilter.PUBLISHED_ONLY to "Downloadable",
                    ExploreFilter.INSTALLED to "Installed",
                    ExploreFilter.UPDATES_AVAILABLE to "Updates Available"
                )
                items(filterLabels) { (filter, label) ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldGreen,
                            selectedLabelColor = DeepBlack
                        )
                    )
                }
            }
        }

        // Category Filters
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All Categories") }
                    )
                }
                items(AppCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat.label,
                        onClick = {
                            selectedCategory = if (selectedCategory == cat.label) null else cat.label
                        },
                        label = { Text(cat.label) }
                    )
                }
            }
        }

        // Sort Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filteredApps.size} applications",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.mutedText
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ExploreSort.entries) { sort ->
                        FilterChip(
                            selected = selectedSort == sort,
                            onClick = { selectedSort = sort },
                            label = { Text(sort.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        if (filteredApps.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No Matching Applications",
                    subtitle = "No applications match your current search or filter criteria.",
                    actionLabel = "Reset Filters",
                    onAction = {
                        query = ""
                        selectedCategory = null
                        selectedFilter = ExploreFilter.ALL
                    }
                )
            }
        } else {
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val cols = if (maxWidth >= 700.dp) 2 else 1
                    if (cols == 2) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filteredApps.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { itemState ->
                                        val dl = downloads.firstOrNull {
                                            it.appId == itemState.app.id && it.versionCode == itemState.app.currentVersionCode
                                        }
                                        NoirAppCard(
                                            resolved = itemState,
                                            activeDownload = dl,
                                            onCardClick = { onAppClick(itemState.app.id) },
                                            onPrimaryAction = { onAppPrimaryAction(itemState) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filteredApps.forEach { itemState ->
                                val dl = downloads.firstOrNull {
                                    it.appId == itemState.app.id && it.versionCode == itemState.app.currentVersionCode
                                }
                                NoirAppCard(
                                    resolved = itemState,
                                    activeDownload = dl,
                                    onCardClick = { onAppClick(itemState.app.id) },
                                    onPrimaryAction = { onAppPrimaryAction(itemState) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
