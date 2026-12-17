package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import com.example.data.model.BusinessProfileEntity
import com.example.data.model.CollaborationRequestEntity
import com.example.data.model.CollaborationStatus
import com.example.data.model.MarketplaceFormatters
import com.example.ui.components.MarketplaceAvatar
import com.example.ui.components.PromotedTag
import com.example.ui.components.VerifiedBadge
import com.example.ui.state.MarketplaceUiState
import com.example.ui.state.MarketplaceViewModel

@Composable
fun BusinessDashboardScreen(
    business: BusinessProfileEntity,
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onOpenDiscover: () -> Unit,
    onOpenInfluencer: (String) -> Unit,
    onOpenMessages: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tab by remember { mutableIntStateOf(0) }
    var showCreateCampaign by remember { mutableStateOf(false) }
    var reviewTargetCollab by remember { mutableStateOf<CollaborationRequestEntity?>(null) }

    val myCollabs = remember(state.collaborations, business.id) {
        state.collaborations.filter { it.businessId == business.id }
    }
    val myCampaigns = remember(state.campaigns, business.id) {
        state.campaigns.filter { it.businessId == business.id }
    }
    val myPayments = remember(state.payments, business.id) {
        state.payments.filter { it.businessId == business.id }
    }
    val savedProfiles = remember(state.savedInfluencers, state.influencers, business.id) {
        val ids = state.savedInfluencers.filter { it.businessId == business.id }.map { it.influencerId }.toSet()
        state.influencers.filter { it.id in ids }
    }

    val sections = listOf("Overview", "Campaigns", "Saved", "Payments", "Profile")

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
                        Text(business.businessName, style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.width(6.dp))
                        VerifiedBadge(business.verificationStatus)
                    }
                    Text(
                        text = "${business.mainCategory} • ${business.city}, ${business.country}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { showCreateCampaign = true },
                    modifier = Modifier.testTag("biz_create_campaign_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text(" Campaign")
                }
            }
        }

        item { EmailVerificationBannerCard(state = state, viewModel = viewModel) }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sections.size) { idx ->
                    FilterChip(
                        selected = tab == idx,
                        onClick = { tab = idx },
                        label = { Text(sections[idx]) }
                    )
                }
            }
        }

        when (tab) {
            0 -> {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        DashKpiCard("Active Collabs", "${myCollabs.count { it.status == CollaborationStatus.AGREED_ACTIVE || it.status == CollaborationStatus.DELIVERABLES_SUBMITTED }}", Modifier.weight(1f))
                        DashKpiCard("Completed", "${myCollabs.count { it.status == CollaborationStatus.COMPLETED }}", Modifier.weight(1f))
                        DashKpiCard("Saved", "${savedProfiles.size}", Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = onOpenDiscover, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Search, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Find Creators")
                        }
                        OutlinedButton(onClick = onOpenMessages, modifier = Modifier.weight(1f)) {
                            Text("Messages")
                        }
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Business Growth & Subscriptions", style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Premium Business Plan", style = MaterialTheme.typography.bodyMedium)
                                    Text("Advanced campaign analytics & priority support", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = business.premiumSubscription,
                                    onCheckedChange = { viewModel.toggleBusinessPremium(business) }
                                )
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Featured Business Listing", style = MaterialTheme.typography.bodyMedium)
                                    Text("Promoted placement on Home feed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = business.promotedListing,
                                    onCheckedChange = { viewModel.toggleBusinessPromoted(business) }
                                )
                            }
                            if (business.promotedListing) PromotedTag("Promoted Listing Active")
                        }
                    }
                }
                item { Text("Recent Collaboration Activity", style = MaterialTheme.typography.titleMedium) }
                items(myCollabs, key = { it.id }) { col ->
                    BusinessCollabCard(
                        collab = col,
                        alreadyReviewed = state.reviews.any { it.collaborationId == col.id },
                        onConfirmComplete = { viewModel.confirmCompletion(col) },
                        onLeaveReview = { reviewTargetCollab = col },
                        onOpenCreator = { onOpenInfluencer(col.influencerId) }
                    )
                }
            }
            1 -> {
                item { Text("My Campaigns (${myCampaigns.size})", style = MaterialTheme.typography.titleMedium) }
                items(myCampaigns, key = { it.id }) { cmp ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(cmp.campaignName, style = MaterialTheme.typography.titleSmall)
                            Text("${cmp.category} • ${cmp.requiredPlatform.displayName} • ${MarketplaceFormatters.formatCurrency(cmp.budgetAmount, cmp.currency)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text("Target: ${cmp.targetCity}, ${cmp.targetCountry} • Publish by ${cmp.publishingDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                item { Text("Collaboration Requests (${myCollabs.size})", style = MaterialTheme.typography.titleMedium) }
                items(myCollabs, key = { "c_${it.id}" }) { col ->
                    BusinessCollabCard(
                        collab = col,
                        alreadyReviewed = state.reviews.any { it.collaborationId == col.id },
                        onConfirmComplete = { viewModel.confirmCompletion(col) },
                        onLeaveReview = { reviewTargetCollab = col },
                        onOpenCreator = { onOpenInfluencer(col.influencerId) }
                    )
                }
            }
            2 -> {
                item { Text("Saved Influencers (${savedProfiles.size})", style = MaterialTheme.typography.titleMedium) }
                items(savedProfiles, key = { it.id }) { inf ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenInfluencer(inf.id) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                            MarketplaceAvatar(inf.avatarUri, inf.avatarKey, inf.creatorName, size = 48.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(inf.creatorName, style = MaterialTheme.typography.titleSmall)
                                Text("@${inf.username} • ${inf.city}, ${inf.country}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedButton(onClick = { viewModel.toggleSaveInfluencer(inf.id) }) { Text("Remove") }
                        }
                    }
                }
            }
            3 -> {
                item { Text("Payment History & Platform Fees", style = MaterialTheme.typography.titleMedium) }
                items(myPayments, key = { it.id }) { pay ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(pay.campaignTitle, style = MaterialTheme.typography.titleSmall)
                                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                                    Text(pay.status.label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                            }
                            Text("Creator: ${pay.influencerName}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "Gross: ${MarketplaceFormatters.formatCurrency(pay.grossAmount, pay.currency)} • Commission (${pay.commissionRatePercent.toInt()}%): ${MarketplaceFormatters.formatCurrency(pay.platformCommission, pay.currency)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            4 -> {
                item {
                    BusinessProfileEditorCard(business = business, onSave = { viewModel.updateBusinessProfile(it) })
                }
            }
        }
    }

    if (showCreateCampaign) {
        CreateCampaignSheet(
            business = business,
            state = state,
            onCreate = { viewModel.createCampaign(it) },
            onDismiss = { showCreateCampaign = false }
        )
    }

    reviewTargetCollab?.let { col ->
        VerifiedReviewDialog(
            collab = col,
            onSubmit = { c, p, q, t, r, text ->
                viewModel.submitVerifiedReview(col, c, p, q, t, r, text)
                reviewTargetCollab = null
            },
            onDismiss = { reviewTargetCollab = null }
        )
    }
}

@Composable
fun DashKpiCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BusinessCollabCard(
    collab: CollaborationRequestEntity,
    alreadyReviewed: Boolean,
    onConfirmComplete: () -> Unit,
    onLeaveReview: () -> Unit,
    onOpenCreator: () -> Unit
) {
    val activeBudget = collab.negotiatedBudget ?: collab.proposedBudget
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(collab.campaignTitle, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Creator: ${collab.influencerName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onOpenCreator)
                    )
                }
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                    Text(collab.status.label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
            Text(
                "Budget: ${MarketplaceFormatters.formatCurrency(activeBudget, collab.currency)} • ${collab.requiredPlatform.displayName} • Due ${collab.publishingDate}",
                style = MaterialTheme.typography.bodySmall
            )
            if (collab.deliverableLinks.isNotBlank()) {
                Text("Submitted Links: ${collab.deliverableLinks}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (collab.status == CollaborationStatus.DELIVERABLES_SUBMITTED || collab.status == CollaborationStatus.AGREED_ACTIVE) {
                    Button(onClick = onConfirmComplete) { Text("Confirm Completion & Release Pay") }
                }
                if (collab.status == CollaborationStatus.COMPLETED && !alreadyReviewed) {
                    Button(onClick = onLeaveReview) {
                        Icon(Icons.Filled.Star, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Leave Verified Review")
                    }
                }
            }
        }
    }
}

@Composable
private fun BusinessProfileEditorCard(
    business: BusinessProfileEntity,
    onSave: (BusinessProfileEntity) -> Unit
) {
    var name by remember(business.id) { mutableStateOf(business.businessName) }
    var desc by remember(business.id) { mutableStateOf(business.description) }
    var city by remember(business.id) { mutableStateOf(business.city) }
    var country by remember(business.id) { mutableStateOf(business.country) }
    var phone by remember(business.id) { mutableStateOf(business.phoneNumber) }
    var website by remember(business.id) { mutableStateOf(business.websiteLink) }
    var socials by remember(business.id) { mutableStateOf(business.socialLinksSummary) }

    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Business Profile Settings", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Business Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Website Link") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = socials, onValueChange = { socials = it }, label = { Text("Social Media Links") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onSave(
                        business.copy(
                            businessName = name,
                            description = desc,
                            country = country,
                            city = city,
                            phoneNumber = phone,
                            websiteLink = website,
                            socialLinksSummary = socials
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save Business Profile") }
        }
    }
}
