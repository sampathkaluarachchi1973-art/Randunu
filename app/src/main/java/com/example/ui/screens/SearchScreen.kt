package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.SocialPlatform
import com.example.ui.components.InfluencerResultCard
import com.example.ui.state.InfluencerSearchResult
import com.example.ui.state.MarketplaceUiState
import com.example.ui.state.SearchFilterState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    state: MarketplaceUiState,
    onUpdateFilter: ((SearchFilterState) -> SearchFilterState) -> Unit,
    onResetFilter: () -> Unit,
    onOpenInfluencer: (String) -> Unit,
    onOpenBusiness: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onOpenScore: (InfluencerSearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    var modeIndex by remember { mutableIntStateOf(0) } // 0 = Influencers, 1 = Businesses
    var showFiltersSheet by remember { mutableStateOf(false) }

    val results = remember(state.influencers, state.socialAccounts, state.videos, state.searchFilter, state.activeBusiness) {
        state.enrichedInfluencers(applyFilters = true)
    }

    val filteredBusinesses = remember(state.businesses, state.searchFilter) {
        val q = state.searchFilter.query.trim().lowercase()
        state.businesses.filter { !it.suspended }.filter { b ->
            (q.isBlank() ||
                b.businessName.lowercase().contains(q) ||
                b.username.lowercase().contains(q) ||
                b.country.lowercase().contains(q) ||
                b.city.lowercase().contains(q) ||
                b.mainCategory.lowercase().contains(q) ||
                b.subcategory.lowercase().contains(q)) &&
                (state.searchFilter.country.isBlank() || b.country.equals(state.searchFilter.country, true)) &&
                (state.searchFilter.city.isBlank() || b.city.equals(state.searchFilter.city, true)) &&
                (state.searchFilter.mainCategory.isBlank() || b.mainCategory.equals(state.searchFilter.mainCategory, true))
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(text = "Search & Discovery", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(10.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = modeIndex == 0,
                    onClick = { modeIndex = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) { Text("Influencers (${results.size})") }
                SegmentedButton(
                    selected = modeIndex == 1,
                    onClick = { modeIndex = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) { Text("Businesses (${filteredBusinesses.size})") }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = state.searchFilter.query,
                    onValueChange = { txt -> onUpdateFilter { it.copy(query = txt) } },
                    placeholder = { Text("Name, nickname, @username, city, category...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.searchFilter.query.isNotBlank()) {
                            IconButton(onClick = { onUpdateFilter { it.copy(query = "") } }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_screen_input")
                )
                OutlinedButton(
                    onClick = { showFiltersSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(54.dp).testTag("open_advanced_filters_btn")
                ) {
                    Icon(Icons.Filled.FilterList, contentDescription = "Advanced Filters")
                }
            }

            // Active Filter Chips Summary
            val f = state.searchFilter
            val activeTags = buildList {
                if (f.mainCategory.isNotBlank()) add(f.mainCategory)
                if (f.subcategory.isNotBlank()) add(f.subcategory)
                if (f.country.isNotBlank()) add(f.country)
                if (f.city.isNotBlank()) add(f.city)
                if (f.platform != null) add(f.platform.displayName)
                if (f.maxDistanceKm > 0) add("≤${f.maxDistanceKm}km")
                if (f.minFollowers > 0) add("≥${f.minFollowers / 1000}K followers")
                if (f.minEngagementRate > 0) add("≥${f.minEngagementRate}% eng")
                if (f.verifiedOnly) add("Verified only")
            }
            if (activeTags.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    activeTags.forEach { tag ->
                        FilterChip(
                            selected = true,
                            onClick = { showFiltersSheet = true },
                            label = { Text(tag, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                    TextButton(onClick = onResetFilter) { Text("Reset") }
                }
            }
        }

        if (modeIndex == 0) {
            if (results.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize().padding(24.dp)
                ) {
                    Text("No creators match your current filters.", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onResetFilter) { Text("Clear Filters") }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(results, key = { it.profile.id }) { item ->
                        InfluencerResultCard(
                            item = item,
                            isSaved = state.isSaved(item.profile.id),
                            onOpenProfile = { onOpenInfluencer(item.profile.id) },
                            onToggleSave = { onToggleSave(item.profile.id) },
                            onOpenScore = { onOpenScore(item) }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredBusinesses, key = { it.id }) { biz ->
                    FeaturedBusinessCard(
                        biz = biz,
                        onClick = { onOpenBusiness(biz.id) }
                    )
                }
            }
        }
    }

    if (showFiltersSheet) {
        AdvancedFiltersSheet(
            state = state,
            onUpdateFilter = onUpdateFilter,
            onResetFilter = onResetFilter,
            onDismiss = { showFiltersSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AdvancedFiltersSheet(
    state: MarketplaceUiState,
    onUpdateFilter: ((SearchFilterState) -> SearchFilterState) -> Unit,
    onResetFilter: () -> Unit,
    onDismiss: () -> Unit
) {
    val f = state.searchFilter
    var catExpanded by remember { mutableStateOf(false) }
    var subCatExpanded by remember { mutableStateOf(false) }
    val selectedCatEntity = state.categories.firstOrNull { it.name == f.mainCategory }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Advanced Discovery Filters", style = MaterialTheme.typography.headlineSmall)
                TextButton(onClick = onResetFilter) { Text("Reset All") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = f.country,
                    onValueChange = { v -> onUpdateFilter { it.copy(country = v) } },
                    label = { Text("Country") },
                    placeholder = { Text("Japan, Sri Lanka...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = f.city,
                    onValueChange = { v -> onUpdateFilter { it.copy(city = v) } },
                    label = { Text("City") },
                    placeholder = { Text("Tokyo, Colombo...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // Distance Slider
            Column {
                Text(
                    text = if (f.maxDistanceKm == 0) "Max Distance: Anywhere Worldwide" else "Max Distance from Business: ${f.maxDistanceKm} km",
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = f.maxDistanceKm.toFloat(),
                    onValueChange = { v -> onUpdateFilter { it.copy(maxDistanceKm = v.toInt()) } },
                    valueRange = 0f..500f,
                    steps = 9
                )
            }

            // Category Dropdown
            ExposedDropdownMenuBox(
                expanded = catExpanded,
                onExpandedChange = { catExpanded = !catExpanded }
            ) {
                OutlinedTextField(
                    value = f.mainCategory.ifBlank { "All Categories" },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Main Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("All Categories") },
                        onClick = {
                            onUpdateFilter { it.copy(mainCategory = "", subcategory = "") }
                            catExpanded = false
                        }
                    )
                    state.categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.name) },
                            onClick = {
                                onUpdateFilter { it.copy(mainCategory = cat.name, subcategory = "") }
                                catExpanded = false
                            }
                        )
                    }
                }
            }

            if (selectedCatEntity != null) {
                ExposedDropdownMenuBox(
                    expanded = subCatExpanded,
                    onExpandedChange = { subCatExpanded = !subCatExpanded }
                ) {
                    OutlinedTextField(
                        value = f.subcategory.ifBlank { "All Subcategories" },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Subcategory") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subCatExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = subCatExpanded, onDismissRequest = { subCatExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("All Subcategories") },
                            onClick = {
                                onUpdateFilter { it.copy(subcategory = "") }
                                subCatExpanded = false
                            }
                        )
                        selectedCatEntity.subcategories().forEach { sub ->
                            DropdownMenuItem(
                                text = { Text(sub) },
                                onClick = {
                                    onUpdateFilter { it.copy(subcategory = sub) }
                                    subCatExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Social Platform
            Text("Social Media Platform", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = f.platform == null,
                    onClick = { onUpdateFilter { it.copy(platform = null) } },
                    label = { Text("Any") }
                )
                SocialPlatform.entries.forEach { plat ->
                    FilterChip(
                        selected = f.platform == plat,
                        onClick = { onUpdateFilter { it.copy(platform = plat) } },
                        label = { Text(plat.displayName) }
                    )
                }
            }

            // Followers Range & Avg Views
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = if (f.minFollowers == 0L) "" else f.minFollowers.toString(),
                    onValueChange = { v -> onUpdateFilter { it.copy(minFollowers = v.toLongOrNull() ?: 0L) } },
                    label = { Text("Min Followers") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = if (f.maxFollowers == 0L) "" else f.maxFollowers.toString(),
                    onValueChange = { v -> onUpdateFilter { it.copy(maxFollowers = v.toLongOrNull() ?: 0L) } },
                    label = { Text("Max Followers") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = if (f.minAvgViews == 0L) "" else f.minAvgViews.toString(),
                    onValueChange = { v -> onUpdateFilter { it.copy(minAvgViews = v.toLongOrNull() ?: 0L) } },
                    label = { Text("Min Avg Views") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = if (f.minEngagementRate == 0.0) "" else f.minEngagementRate.toString(),
                    onValueChange = { v -> onUpdateFilter { it.copy(minEngagementRate = v.toDoubleOrNull() ?: 0.0) } },
                    label = { Text("Min Eng. %") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = if (f.minCommercialVideos == 0) "" else f.minCommercialVideos.toString(),
                    onValueChange = { v -> onUpdateFilter { it.copy(minCommercialVideos = v.toIntOrNull() ?: 0) } },
                    label = { Text("Min Videos") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = f.language,
                    onValueChange = { v -> onUpdateFilter { it.copy(language = v) } },
                    label = { Text("Language") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = f.verifiedOnly,
                    onCheckedChange = { checked -> onUpdateFilter { it.copy(verifiedOnly = checked) } }
                )
                Spacer(Modifier.width(6.dp))
                Text("Verified Influencers Only", style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Apply Filters") }
        }
    }
}
