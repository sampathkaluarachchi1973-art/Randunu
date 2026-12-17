package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BusinessProfileEntity
import com.example.data.model.CommercialVideoEntity
import com.example.data.model.MarketplaceFormatters
import com.example.data.model.SocialPlatform
import com.example.data.model.VerificationStatus
import com.example.ui.components.CommercialVideoCard
import com.example.ui.components.InfluencerResultCard
import com.example.ui.components.MarketplaceAvatar
import com.example.ui.components.PromotedTag
import com.example.ui.components.VerifiedBadge
import com.example.ui.state.InfluencerSearchResult
import com.example.ui.state.MarketplaceUiState
import com.example.ui.theme.AmberFeatured
import java.util.Locale

@Composable
fun HomeScreen(
    state: MarketplaceUiState,
    onSearchQuerySubmit: (String) -> Unit,
    onApplyPresetSearch: (String, String, String, SocialPlatform?) -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenInfluencer: (String) -> Unit,
    onOpenBusiness: (String) -> Unit,
    onPlayVideo: (CommercialVideoEntity) -> Unit,
    onToggleSave: (String) -> Unit,
    onOpenScore: (InfluencerSearchResult) -> Unit,
    onOpenLogin: () -> Unit,
    onOpenSignUp: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenVideosFeed: () -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var quickQuery by remember { mutableStateOf("") }
    var selectedVideoCategory by remember { mutableStateOf("All") }

    val allEnriched = remember(state.influencers, state.socialAccounts, state.videos, state.videoTags, state.activeBusiness) {
        state.enrichedInfluencers(applyFilters = false)
    }
    val trendingVideos = remember(state.videos, selectedVideoCategory) {
        state.videos
            .filter { it.moderationStatus == "APPROVED" }
            .filter { selectedVideoCategory == "All" || it.category == selectedVideoCategory }
            .sortedByDescending { it.viewsCount }
    }
    val popularInfluencers = remember(allEnriched) {
        allEnriched.sortedByDescending { it.totalFollowers }.take(5)
    }
    val topRatedInfluencers = remember(allEnriched) {
        allEnriched.sortedByDescending { it.profile.businessRatingAvg }.take(5)
    }
    val nearbyInfluencers = remember(allEnriched) {
        allEnriched.filter { it.distanceKm >= 0 }.sortedBy { it.distanceKm }.take(4)
    }
    val featuredBusinesses = remember(state.businesses) {
        state.businesses.filter { !it.suspended }.sortedByDescending { it.promotedListing }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header Bar with Logo, Auth & Notifications
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "INFLUENCER.COM",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Global Creator & Brand Marketplace",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier.testTag("home_admin_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = "Admin Portal",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_btn")
                    ) {
                        BadgedBox(
                            badge = {
                                if (state.unreadNotificationsCount > 0) {
                                    Badge { Text("${state.unreadNotificationsCount}") }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications"
                            )
                        }
                    }
                    if (state.activeAccount == null) {
                        TextButton(
                            onClick = onOpenLogin,
                            modifier = Modifier.testTag("home_login_btn")
                        ) { Text("Login") }
                        Button(
                            onClick = onOpenSignUp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("home_signup_btn")
                        ) { Text("Sign Up") }
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .testTag("home_active_account_pill")
                                .clickable(onClick = onOpenLogin)
                        ) {
                            Text(
                                text = "@${state.activeAccount.username}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Home Search Bar + Quick Global Matching Presets
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = quickQuery,
                    onValueChange = { quickQuery = it },
                    placeholder = { Text("Search name, nickname, @user, brand, city, category...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        TextButton(
                            onClick = { onSearchQuerySubmit(quickQuery) },
                            modifier = Modifier.testTag("home_search_go_btn")
                        ) { Text("Search") }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )

                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        PresetFilterChip("Tokyo Fashion • IG") {
                            onApplyPresetSearch("Fashion & Clothing", "Japan", "Tokyo", SocialPlatform.INSTAGRAM)
                        }
                    }
                    item {
                        PresetFilterChip("Colombo Restaurants • TikTok") {
                            onApplyPresetSearch("Food & Beverage", "Sri Lanka", "Colombo", SocialPlatform.TIKTOK)
                        }
                    }
                    item {
                        PresetFilterChip("Tech Reviewers • YouTube") {
                            onApplyPresetSearch("Technology", "", "", SocialPlatform.YOUTUBE)
                        }
                    }
                }
            }
        }

        // Editorial Hero Showcase Banner
        item {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenDiscover)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_marketplace_1797435111850),
                    contentDescription = "Influencer.com Global Marketplace",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF0F172A).copy(alpha = 0.88f),
                                    Color(0xFF0F172A).copy(alpha = 0.35f)
                                )
                            )
                        )
                )
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "22 GLOBAL INDUSTRIES • VERIFIED METRICS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Connect Brands with Verified Creators Worldwide",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Watch commercial reels, tap featured creators, and launch escrow-backed campaigns.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Main Feature: Commercial Video Feed
        item {
            SectionHeader(
                title = "Trending Commercial Videos",
                actionLabel = "All Videos",
                onAction = onOpenVideosFeed
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                val filterCats = listOf("All", "Fashion & Clothing", "Food & Beverage", "Technology", "Beauty & Personal Care")
                items(filterCats) { cat ->
                    FilterChip(
                        selected = selectedVideoCategory == cat,
                        onClick = { selectedVideoCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(trendingVideos, key = { it.id }) { video ->
                    CommercialVideoCard(
                        video = video,
                        tags = state.tagsForVideo(video.id),
                        onPlayVideo = { onPlayVideo(video) },
                        onInfluencerClick = onOpenInfluencer,
                        onBusinessClick = { bizId -> if (bizId != null) onOpenBusiness(bizId) },
                        modifier = Modifier.width(310.dp)
                    )
                }
            }
        }

        // 22 Categories Quick Explorer
        item {
            SectionHeader(
                title = "Browse 22 Industries",
                actionLabel = "Filter All",
                onAction = onOpenDiscover
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.categories, key = { it.id }) { cat ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .testTag("home_category_${cat.id}")
                            .clickable { onSelectCategory(cat.name) }
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(text = cat.name, style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = "${cat.subcategories().size} subcategories",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Popular & Recommended Influencers
        item {
            SectionHeader(
                title = "Popular & Recommended Creators",
                actionLabel = "Search All",
                onAction = onOpenDiscover
            )
        }
        items(popularInfluencers, key = { "pop_${it.profile.id}" }) { item ->
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                InfluencerResultCard(
                    item = item,
                    isSaved = state.isSaved(item.profile.id),
                    onOpenProfile = { onOpenInfluencer(item.profile.id) },
                    onToggleSave = { onToggleSave(item.profile.id) },
                    onOpenScore = { onOpenScore(item) }
                )
            }
        }

        // Top Rated & Nearby Strip
        item {
            SectionHeader(
                title = "Top-Rated & Nearby Talent",
                actionLabel = "Distance Search",
                onAction = onOpenDiscover
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items((topRatedInfluencers + nearbyInfluencers).distinctBy { it.profile.id }, key = { "mini_${it.profile.id}" }) { res ->
                    val p = res.profile
                    Card(
                        modifier = Modifier
                            .width(210.dp)
                            .clickable { onOpenInfluencer(p.id) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MarketplaceAvatar(p.avatarUri, p.avatarKey, p.creatorName, size = 44.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = p.creatorName,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        VerifiedBadge(p.verificationStatus)
                                    }
                                    Text(
                                        text = "${p.city}, ${p.country}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Score ${res.scoreBreakdown.totalScore}/100",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = AmberFeatured, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = String.format(Locale.US, "%.1f", p.businessRatingAvg),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                            if (res.distanceKm >= 0) {
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = "${res.distanceKm.toInt()} km away",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Featured Businesses
        item {
            SectionHeader(
                title = "Featured Businesses & Brands",
                actionLabel = "View All",
                onAction = onOpenDiscover
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featuredBusinesses, key = { it.id }) { biz ->
                    FeaturedBusinessCard(biz = biz, onClick = { onOpenBusiness(biz.id) })
                }
            }
        }
    }
}

@Composable
private fun PresetFilterChip(label: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun SectionHeader(title: String, actionLabel: String, onAction: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        TextButton(onClick = onAction) { Text(actionLabel) }
    }
}

@Composable
fun FeaturedBusinessCard(biz: BusinessProfileEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(250.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Business,
                            contentDescription = biz.businessName,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = biz.businessName,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(4.dp))
                        VerifiedBadge(biz.verificationStatus)
                    }
                    Text(
                        text = "${biz.city}, ${biz.country}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (biz.promotedListing) PromotedTag("Promoted Brand")
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${biz.mainCategory} • ${biz.subcategory}",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = biz.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
