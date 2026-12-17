package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.CommercialVideoEntity
import com.example.data.model.MarketplaceFormatters
import com.example.data.model.ReviewEntity
import com.example.data.model.SocialAccountEntity
import com.example.ui.components.CommercialVideoCard
import com.example.ui.components.MarketplaceAvatar
import com.example.ui.components.PlatformBadge
import com.example.ui.components.PromotedTag
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.drawableIdForKey
import com.example.ui.state.MarketplaceUiState
import com.example.ui.theme.AmberFeatured
import com.example.ui.theme.EmeraldVerified
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InfluencerProfileScreen(
    influencerId: String,
    state: MarketplaceUiState,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onOpenScoreBreakdown: () -> Unit,
    onPlayVideo: (CommercialVideoEntity) -> Unit,
    onOpenInfluencer: (String) -> Unit,
    onOpenBusiness: (String) -> Unit,
    onSendCollaborationRequest: () -> Unit,
    onMessageCreator: () -> Unit,
    onReportReview: (ReviewEntity, String) -> Unit
) {
    val profile = state.influencers.firstOrNull { it.id == influencerId }
    if (profile == null) {
        Scaffold(topBar = {
            TopAppBar(
                title = { Text("Influencer Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }) { pad ->
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Text("Influencer profile not found.")
            }
        }
        return
    }

    val socials = remember(state.socialAccounts, influencerId) { state.socialsFor(influencerId) }
    val portfolioVideos = remember(state.videos, state.videoTags, influencerId) { state.approvedVideosFor(influencerId) }
    val scoreBreakdown = remember(profile, socials, portfolioVideos) { state.scoreFor(profile) }
    val reviews = remember(state.reviews, influencerId) {
        state.reviews.filter { it.influencerId == influencerId && !it.moderationHidden }
    }
    val isSaved = state.isSaved(profile.id)

    var reviewToReport by remember { mutableStateOf<ReviewEntity?>(null) }
    var reportReason by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("@${profile.username}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleSave) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (isSaved) "Saved" else "Save influencer"
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Cover + Avatar Header
            item {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        if (!profile.coverUri.isNullOrBlank()) {
                            AsyncImage(
                                model = profile.coverUri,
                                contentDescription = "Cover photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = drawableIdForKey(profile.coverKey)),
                                contentDescription = "Cover photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))))
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        MarketplaceAvatar(
                            uri = profile.avatarUri,
                            fallbackKey = profile.avatarKey,
                            contentDescription = profile.creatorName,
                            size = 74.dp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = profile.creatorName, style = MaterialTheme.typography.headlineSmall)
                                Spacer(Modifier.width(6.dp))
                                VerifiedBadge(profile.verificationStatus)
                            }
                            Text(
                                text = "${profile.fullName} • @${profile.username}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (profile.nicknamesList().isNotEmpty()) {
                                Text(
                                    text = "Also known as: ${profile.nicknamesList().joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${profile.locationLabel} (${profile.city}, ${profile.country})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Bio, Languages, Categories & Action Buttons
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (profile.promotedListing) {
                        PromotedTag("Promoted Creator")
                    }
                    Text(text = profile.bio, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "Languages: ${profile.languagesCsv} • Collaboration Focus: ${profile.collaborationPreferences}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        profile.categoriesList().forEach { cat ->
                            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                                Text(cat, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                            }
                        }
                        profile.subcategoriesList().forEach { sub ->
                            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
                                Text(sub, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onSendCollaborationRequest,
                            modifier = Modifier.weight(1f).testTag("profile_send_collab_btn")
                        ) {
                            Icon(Icons.Filled.Handshake, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Collaborate")
                        }
                        OutlinedButton(
                            onClick = onMessageCreator,
                            modifier = Modifier.weight(1f).testTag("profile_message_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Message")
                        }
                    }
                }
            }

            // 100-Point Performance Score & Commercial Stats (Explicitly Separated from Star Rating)
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clickable(onClick = onOpenScoreBreakdown),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text("Platform Performance Score", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Tap to see 5-pillar 100-pt calculation",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(14.dp)) {
                                Text(
                                    text = "${scoreBreakdown.totalScore}/100",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            ProfileStat("Commercials", "${portfolioVideos.size}")
                            ProfileStat("Verified Reach", MarketplaceFormatters.formatCompactNumber(profile.verifiedCommercialReach))
                            ProfileStat("Campaigns", "${profile.completedCampaignsCount}")
                            ProfileStat("Brands", "${profile.collaboratingBusinessesCount}")
                        }
                    }
                }
            }

            // Connected Social Media Accounts
            item {
                Text(
                    text = "Connected Social Media Accounts",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            items(socials, key = { it.id }) { soc ->
                SocialMetricRowCard(soc = soc, modifier = Modifier.padding(horizontal = 16.dp))
            }

            // Commercial Video Portfolio
            item {
                Text(
                    text = "Commercial Portfolio (${portfolioVideos.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            if (portfolioVideos.isEmpty()) {
                item {
                    Text(
                        text = "No approved commercial videos yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                items(portfolioVideos, key = { "port_${it.id}" }) { vid ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        CommercialVideoCard(
                            video = vid,
                            tags = state.tagsForVideo(vid.id),
                            onPlayVideo = { onPlayVideo(vid) },
                            onInfluencerClick = onOpenInfluencer,
                            onBusinessClick = { bizId -> if (bizId != null) onOpenBusiness(bizId) }
                        )
                    }
                }
            }

            // Verified Business Feedback & Reviews
            item {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Text("Business Reviews (${reviews.size})", style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = AmberFeatured, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (reviews.isNotEmpty()) String.format(Locale.US, "%.1f / 5.0", profile.businessRatingAvg) else "No reviews",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }
            items(reviews, key = { it.id }) { rev ->
                Card(
                    modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rev.businessName, style = MaterialTheme.typography.titleSmall)
                                Text(rev.campaignTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (rev.verifiedCollaboration) {
                                    Surface(color = EmeraldVerified.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            "Verified Collab",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldVerified,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                IconButton(onClick = { reviewToReport = rev }) {
                                    Icon(Icons.Filled.Flag, contentDescription = "Report review", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        Text(rev.writtenFeedback, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = String.format(
                                Locale.US,
                                "★ %.1f • Comm %d • Prof %d • Quality %d • On-Time %d • Results %d",
                                rev.overallStars, rev.communicationRating, rev.professionalismRating,
                                rev.contentQualityRating, rev.deliveryOnTimeRating, rev.campaignResultsRating
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (reviewToReport != null) {
        AlertDialog(
            onDismissRequest = { reviewToReport = null },
            title = { Text("Report Inappropriate Review") },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    label = { Text("Reason for moderation") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    reviewToReport?.let { onReportReview(it, reportReason.ifBlank { "Abusive or fake review" }) }
                    reviewToReport = null
                    reportReason = ""
                }) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { reviewToReport = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun SocialMetricRowCard(soc: SocialAccountEntity, modifier: Modifier = Modifier) {
    val dateFmt = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.US) }
    val isVerifiedLive = soc.verifiedApiConnection && !soc.tokenExpired

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PlatformBadge(soc.platform)
                    Spacer(Modifier.width(8.dp))
                    Text(soc.handleOrChannelName, style = MaterialTheme.typography.titleSmall)
                }
                Surface(
                    color = if (isVerifiedLive) EmeraldVerified.copy(alpha = 0.14f) else AmberFeatured.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (isVerifiedLive) Icons.Filled.Verified else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = if (isVerifiedLive) EmeraldVerified else AmberFeatured,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = when {
                                soc.tokenExpired -> "Auth Expired"
                                soc.verifiedApiConnection -> "Verified API"
                                else -> "Self-Reported"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isVerifiedLive) EmeraldVerified else AmberFeatured
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                ProfileStat("Followers/Subs", MarketplaceFormatters.formatCompactNumber(soc.followersOrSubscribers))
                ProfileStat("Avg Views", MarketplaceFormatters.formatCompactNumber(soc.averageViews))
                ProfileStat("Engagement", String.format(Locale.US, "%.1f%%", soc.engagementRatePercent))
                ProfileStat("Reach", MarketplaceFormatters.formatCompactNumber(soc.reachEstimate))
            }
            Text(
                text = "${soc.profileLink} • Last updated ${dateFmt.format(Date(soc.lastUpdatedEpochMs))}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProfileStat(label: String, value: String) {
    Column {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessProfileScreen(
    businessId: String,
    state: MarketplaceUiState,
    onBack: () -> Unit,
    onPlayVideo: (CommercialVideoEntity) -> Unit,
    onOpenInfluencer: (String) -> Unit
) {
    val biz = state.businesses.firstOrNull { it.id == businessId }
    if (biz == null) {
        Scaffold(topBar = {
            TopAppBar(
                title = { Text("Business Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }) { pad ->
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Text("Business profile not found.")
            }
        }
        return
    }

    val bizCampaigns = state.campaigns.filter { it.businessId == biz.id }
    val bizVideos = state.videos.filter { it.businessId == biz.id || it.brandOrBusinessName.equals(biz.businessName, true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(biz.businessName) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.size(60.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Business, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(30.dp))
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(biz.businessName, style = MaterialTheme.typography.headlineSmall)
                                    Spacer(Modifier.width(6.dp))
                                    VerifiedBadge(biz.verificationStatus)
                                }
                                Text("${biz.mainCategory} • ${biz.subcategory}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Text("${biz.locationLabel} (${biz.city}, ${biz.country})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        if (biz.promotedListing) PromotedTag("Promoted Business")
                        Text(biz.description, style = MaterialTheme.typography.bodyMedium)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(biz.contactEmail, style = MaterialTheme.typography.bodySmall)
                        }
                        if (biz.phoneNumber.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(biz.phoneNumber, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (biz.websiteLink.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(biz.websiteLink, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (biz.socialLinksSummary.isNotBlank()) {
                            Text(biz.socialLinksSummary, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            if (bizCampaigns.isNotEmpty()) {
                item { Text("Open Brand Campaigns (${bizCampaigns.size})", style = MaterialTheme.typography.titleMedium) }
                items(bizCampaigns, key = { it.id }) { cmp ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(cmp.campaignName, style = MaterialTheme.typography.titleSmall)
                            Text("${cmp.productOrService} • ${cmp.requiredPlatform.displayName} • ${MarketplaceFormatters.formatCurrency(cmp.budgetAmount, cmp.currency)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(cmp.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (bizVideos.isNotEmpty()) {
                item { Text("Brand Commercials (${bizVideos.size})", style = MaterialTheme.typography.titleMedium) }
                items(bizVideos, key = { it.id }) { vid ->
                    CommercialVideoCard(
                        video = vid,
                        tags = state.tagsForVideo(vid.id),
                        onPlayVideo = { onPlayVideo(vid) },
                        onInfluencerClick = onOpenInfluencer,
                        onBusinessClick = {}
                    )
                }
            }
        }
    }
}
