package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CollaborationRequestEntity
import com.example.data.model.CollaborationStatus
import com.example.data.model.InfluencerProfileEntity
import com.example.data.model.MarketplaceFormatters
import com.example.data.model.SocialAccountEntity
import com.example.data.model.SocialPlatform
import com.example.data.model.TagApprovalStatus
import com.example.ui.components.CommercialVideoCard
import com.example.ui.components.PromotedTag
import com.example.ui.components.VerifiedBadge
import com.example.ui.state.MarketplaceUiState
import com.example.ui.state.MarketplaceViewModel
import java.util.UUID

@Composable
fun InfluencerDashboardScreen(
    influencer: InfluencerProfileEntity,
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onOpenPublicProfile: () -> Unit,
    onOpenMessages: () -> Unit,
    onPlayVideo: (com.example.data.model.CommercialVideoEntity) -> Unit,
    onOpenInfluencer: (String) -> Unit,
    onOpenBusiness: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var tab by remember { mutableIntStateOf(0) }
    var showUploadVideo by remember { mutableStateOf(false) }
    var showConnectSocial by remember { mutableStateOf(false) }
    var negotiateTarget by remember { mutableStateOf<CollaborationRequestEntity?>(null) }
    var deliverableTarget by remember { mutableStateOf<CollaborationRequestEntity?>(null) }

    val mySocials = remember(state.socialAccounts, influencer.id) { state.socialsFor(influencer.id) }
    val myPortfolio = remember(state.videos, state.videoTags, influencer.id) { state.approvedVideosFor(influencer.id) }
    val myTagRequests = remember(state.videoTags, influencer.id) {
        state.videoTags.filter { it.influencerId == influencer.id && it.approvalStatus == TagApprovalStatus.PENDING }
    }
    val myCollabs = remember(state.collaborations, influencer.id) {
        state.collaborations.filter { it.influencerId == influencer.id }
    }
    val myPayments = remember(state.payments, influencer.id) {
        state.payments.filter { it.influencerId == influencer.id }
    }
    val score = remember(influencer, mySocials, myPortfolio) { state.scoreFor(influencer) }

    val sections = listOf("Overview", "Socials", "Portfolio", "Collabs", "Earnings", "Edit Profile")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(influencer.creatorName, style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.width(6.dp))
                        VerifiedBadge(influencer.verificationStatus)
                    }
                    Text("@${influencer.username} • ${influencer.city}, ${influencer.country}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(
                    onClick = { showUploadVideo = true },
                    modifier = Modifier.testTag("inf_upload_video_btn")
                ) {
                    Icon(Icons.Filled.VideoCall, contentDescription = null)
                    Text(" Video")
                }
            }
        }

        item { EmailVerificationBannerCard(state = state, viewModel = viewModel) }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sections.size) { idx ->
                    val label = if (idx == 2 && myTagRequests.isNotEmpty()) "${sections[idx]} (${myTagRequests.size})" else sections[idx]
                    FilterChip(selected = tab == idx, onClick = { tab = idx }, label = { Text(label) })
                }
            }
        }

        when (tab) {
            0 -> {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        DashKpiCard("Score", "${score.totalScore}/100", Modifier.weight(1f))
                        DashKpiCard("Followers", MarketplaceFormatters.formatCompactNumber(mySocials.sumOf { it.followersOrSubscribers }), Modifier.weight(1f))
                        DashKpiCard("Commercials", "${myPortfolio.size}", Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = onOpenPublicProfile, modifier = Modifier.weight(1f)) { Text("Public Profile") }
                        OutlinedButton(onClick = onOpenMessages, modifier = Modifier.weight(1f)) { Text("Messages") }
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(14.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Promote Influencer Profile", style = MaterialTheme.typography.titleSmall)
                                Text("Appear in Featured Discovery slots (clearly labeled Promoted)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (influencer.promotedListing) PromotedTag("Promoted Creator")
                            }
                            Switch(checked = influencer.promotedListing, onCheckedChange = { viewModel.toggleInfluencerPromoted(influencer) })
                        }
                    }
                }
                if (myTagRequests.isNotEmpty()) {
                    item { Text("Pending Video Tag Requests (${myTagRequests.size})", style = MaterialTheme.typography.titleMedium) }
                    items(myTagRequests, key = { it.id }) { tag ->
                        val vid = state.videos.firstOrNull { it.id == tag.videoId }
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Tagged in: ${vid?.campaignTitle ?: tag.videoId}", style = MaterialTheme.typography.titleSmall)
                                Text("Brand: ${vid?.brandOrBusinessName ?: "Commercial"}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.respondToVideoTag(tag, true) }) { Text("Approve Tag") }
                                    OutlinedButton(onClick = { viewModel.respondToVideoTag(tag, false) }) { Text("Decline") }
                                }
                            }
                        }
                    }
                }
                item { Text("Collaboration Requests (${myCollabs.size})", style = MaterialTheme.typography.titleMedium) }
                items(myCollabs, key = { it.id }) { col ->
                    InfluencerCollabCard(
                        collab = col,
                        onAccept = { viewModel.respondToCollaboration(col, CollaborationStatus.AGREED_ACTIVE) },
                        onDecline = { viewModel.respondToCollaboration(col, CollaborationStatus.DECLINED) },
                        onNegotiate = { negotiateTarget = col },
                        onSubmitWork = { deliverableTarget = col }
                    )
                }
            }
            1 -> {
                item {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Social Media Connections", style = MaterialTheme.typography.titleMedium)
                        Button(onClick = { showConnectSocial = true }, modifier = Modifier.testTag("connect_social_btn")) {
                            Icon(Icons.Filled.Link, contentDescription = null)
                            Text(" Connect")
                        }
                    }
                }
                items(mySocials, key = { it.id }) { soc ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SocialMetricRowCard(soc = soc)
                        if (soc.tokenExpired || !soc.verifiedApiConnection) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.connectOrUpdateSocialAccount(
                                        soc.copy(verifiedApiConnection = true, tokenExpired = false)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (soc.tokenExpired) "Reconnect Expired ${soc.platform.displayName} Authorization" else "Verify Official ${soc.platform.displayName} Connection")
                            }
                        }
                    }
                }
            }
            2 -> {
                if (myTagRequests.isNotEmpty()) {
                    item { Text("Tag Approval Requests", style = MaterialTheme.typography.titleMedium) }
                    items(myTagRequests, key = { "tag_${it.id}" }) { tag ->
                        val vid = state.videos.firstOrNull { it.id == tag.videoId }
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(vid?.campaignTitle ?: "Commercial Tag Request", style = MaterialTheme.typography.titleSmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.respondToVideoTag(tag, true) }) { Text("Approve") }
                                    OutlinedButton(onClick = { viewModel.respondToVideoTag(tag, false) }) { Text("Decline") }
                                }
                            }
                        }
                    }
                }
                item { Text("My Commercial Portfolio (${myPortfolio.size})", style = MaterialTheme.typography.titleMedium) }
                items(myPortfolio, key = { it.id }) { vid ->
                    CommercialVideoCard(
                        video = vid,
                        tags = state.tagsForVideo(vid.id),
                        onPlayVideo = { onPlayVideo(vid) },
                        onInfluencerClick = onOpenInfluencer,
                        onBusinessClick = { bizId -> if (bizId != null) onOpenBusiness(bizId) }
                    )
                }
            }
            3 -> {
                item { Text("All Collaborations (${myCollabs.size})", style = MaterialTheme.typography.titleMedium) }
                items(myCollabs, key = { "ic_${it.id}" }) { col ->
                    InfluencerCollabCard(
                        collab = col,
                        onAccept = { viewModel.respondToCollaboration(col, CollaborationStatus.AGREED_ACTIVE) },
                        onDecline = { viewModel.respondToCollaboration(col, CollaborationStatus.DECLINED) },
                        onNegotiate = { negotiateTarget = col },
                        onSubmitWork = { deliverableTarget = col }
                    )
                }
            }
            4 -> {
                item {
                    val netTotal = myPayments.sumOf { it.netInfluencerEarnings }
                    DashKpiCard("Total Net Earnings", MarketplaceFormatters.formatCurrency(netTotal, state.preferredCurrency), Modifier.fillMaxWidth())
                }
                items(myPayments, key = { it.id }) { pay ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(pay.campaignTitle, style = MaterialTheme.typography.titleSmall)
                                Text(pay.status.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            Text("Brand: ${pay.businessName}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "Net Payout: ${MarketplaceFormatters.formatCurrency(pay.netInfluencerEarnings, pay.currency)} (after ${pay.commissionRatePercent.toInt()}% fee)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
            5 -> {
                item {
                    InfluencerProfileEditorCard(
                        influencer = influencer,
                        state = state,
                        onSave = { viewModel.updateInfluencerProfile(it) }
                    )
                }
            }
        }
    }

    if (showUploadVideo) {
        UploadCommercialVideoSheet(
            uploader = influencer,
            state = state,
            viewModel = viewModel,
            onDismiss = { showUploadVideo = false }
        )
    }

    if (showConnectSocial) {
        ConnectSocialAccountDialog(
            influencerId = influencer.id,
            onConnect = { viewModel.connectOrUpdateSocialAccount(it); showConnectSocial = false },
            onDismiss = { showConnectSocial = false }
        )
    }

    negotiateTarget?.let { col ->
        var counterOffer by remember(col.id) { mutableStateOf((col.negotiatedBudget ?: col.proposedBudget).toInt().toString()) }
        var note by remember(col.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { negotiateTarget = null },
            title = { Text("Negotiate Budget & Terms") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(col.campaignTitle, style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(value = counterOffer, onValueChange = { counterOffer = it }, label = { Text("Proposed Amount (${col.currency})") })
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Message / Requested Changes") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.respondToCollaboration(
                        col,
                        CollaborationStatus.NEGOTIATING,
                        counterOffer.toDoubleOrNull(),
                        note
                    )
                    negotiateTarget = null
                }) { Text("Send Counter-Offer") }
            },
            dismissButton = { TextButton(onClick = { negotiateTarget = null }) { Text("Cancel") } }
        )
    }

    deliverableTarget?.let { col ->
        var links by remember(col.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { deliverableTarget = null },
            title = { Text("Submit Completed Deliverables") },
            text = {
                OutlinedTextField(
                    value = links,
                    onValueChange = { links = it },
                    label = { Text("Published Video / Social Links *") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitDeliverables(col, links)
                        deliverableTarget = null
                    },
                    enabled = links.isNotBlank()
                ) { Text("Submit Work") }
            },
            dismissButton = { TextButton(onClick = { deliverableTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun InfluencerCollabCard(
    collab: CollaborationRequestEntity,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onNegotiate: () -> Unit,
    onSubmitWork: () -> Unit
) {
    val activeBudget = collab.negotiatedBudget ?: collab.proposedBudget
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(collab.campaignTitle, style = MaterialTheme.typography.titleSmall)
                    Text("${collab.businessName} • ${collab.requiredPlatform.displayName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                    Text(collab.status.label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
            Text("Budget: ${MarketplaceFormatters.formatCurrency(activeBudget, collab.currency)} • Publish: ${collab.publishingDate}", style = MaterialTheme.typography.labelLarge)
            Text("Deliverables: ${collab.deliverables}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            when (collab.status) {
                CollaborationStatus.PENDING, CollaborationStatus.NEGOTIATING -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onAccept) { Text("Accept") }
                        OutlinedButton(onClick = onNegotiate) { Text("Negotiate") }
                        TextButton(onClick = onDecline) { Text("Decline") }
                    }
                }
                CollaborationStatus.AGREED_ACTIVE -> {
                    Button(onClick = onSubmitWork) { Text("Submit Deliverables") }
                }
                else -> Unit
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConnectSocialAccountDialog(
    influencerId: String,
    onConnect: (SocialAccountEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var platform by remember { mutableStateOf(SocialPlatform.YOUTUBE) }
    var handle by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }
    var followers by remember { mutableStateOf("25000") }
    var avgViews by remember { mutableStateOf("12000") }
    var engagement by remember { mutableStateOf("4.5") }
    var isOfficialAuth by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Connect Social Media Account") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SocialPlatform.entries.forEach { p ->
                        FilterChip(selected = platform == p, onClick = { platform = p }, label = { Text(p.displayName) })
                    }
                }
                OutlinedTextField(value = handle, onValueChange = { handle = it }, label = { Text("Channel / Username *") })
                OutlinedTextField(value = link, onValueChange = { link = it }, label = { Text("Profile Link *") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = followers, onValueChange = { followers = it }, label = { Text("Followers") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = avgViews, onValueChange = { avgViews = it }, label = { Text("Avg Views") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = engagement, onValueChange = { engagement = it }, label = { Text("Engagement %") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isOfficialAuth, onCheckedChange = { isOfficialAuth = it })
                    Text("Authorize Official Platform API Sync", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val f = followers.toLongOrNull() ?: 0L
                    val av = avgViews.toLongOrNull() ?: 0L
                    onConnect(
                        SocialAccountEntity(
                            id = "soc_${UUID.randomUUID().toString().take(8)}",
                            influencerId = influencerId,
                            platform = platform,
                            handleOrChannelName = handle.trim(),
                            profileLink = link.trim(),
                            followersOrSubscribers = f,
                            totalVideoViews = av * 20,
                            averageViews = av,
                            reachEstimate = (f * 0.85).toLong(),
                            engagementRatePercent = engagement.toDoubleOrNull() ?: 0.0,
                            verifiedApiConnection = isOfficialAuth,
                            tokenExpired = false
                        )
                    )
                },
                enabled = handle.isNotBlank() && link.isNotBlank()
            ) { Text("Connect") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InfluencerProfileEditorCard(
    influencer: InfluencerProfileEntity,
    state: MarketplaceUiState,
    onSave: (InfluencerProfileEntity) -> Unit
) {
    var fullName by remember(influencer.id) { mutableStateOf(influencer.fullName) }
    var creatorName by remember(influencer.id) { mutableStateOf(influencer.creatorName) }
    var nicknames by remember(influencer.id) { mutableStateOf(influencer.nicknamesCsv) }
    var bio by remember(influencer.id) { mutableStateOf(influencer.bio) }
    var country by remember(influencer.id) { mutableStateOf(influencer.country) }
    var city by remember(influencer.id) { mutableStateOf(influencer.city) }
    var languages by remember(influencer.id) { mutableStateOf(influencer.languagesCsv) }
    var avatarUri by remember(influencer.id) { mutableStateOf(influencer.avatarUri) }
    var selectedCategories by remember(influencer.id) { mutableStateOf(influencer.categoriesList()) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) avatarUri = uri.toString()
    }

    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Edit Influencer Profile", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Update Profile Photo")
            }
            OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = creatorName, onValueChange = { creatorName = it }, label = { Text("Creator Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = nicknames, onValueChange = { nicknames = it }, label = { Text("Nicknames (comma separated)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Biography") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = languages, onValueChange = { languages = it }, label = { Text("Languages") }, modifier = Modifier.fillMaxWidth())

            Text("Commercial Categories", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                state.categories.take(12).forEach { cat ->
                    val active = cat.name in selectedCategories
                    FilterChip(
                        selected = active,
                        onClick = {
                            selectedCategories = if (active) selectedCategories - cat.name else selectedCategories + cat.name
                        },
                        label = { Text(cat.name, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Button(
                onClick = {
                    onSave(
                        influencer.copy(
                            fullName = fullName,
                            creatorName = creatorName,
                            nicknamesCsv = nicknames,
                            bio = bio,
                            country = country,
                            city = city,
                            languagesCsv = languages,
                            avatarUri = avatarUri,
                            categoriesCsv = selectedCategories.joinToString("|")
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save Profile Changes") }
        }
    }
}
