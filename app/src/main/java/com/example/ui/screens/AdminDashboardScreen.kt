package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CategoryEntity
import com.example.data.model.MarketplaceFormatters
import com.example.data.model.PaymentStatus
import com.example.data.model.VerificationStatus
import com.example.ui.state.MarketplaceUiState
import com.example.ui.state.MarketplaceViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onBack: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var showAddCategory by remember { mutableStateOf(false) }

    val sections = listOf("Analytics", "Users & Verify", "Categories", "Moderation", "Payments")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Management Portal") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sections.size) { idx ->
                        FilterChip(
                            selected = tab == idx,
                            onClick = { tab = idx },
                            label = { Text(sections[idx]) },
                            modifier = Modifier.testTag("admin_tab_$idx")
                        )
                    }
                }
            }

            when (tab) {
                0 -> {
                    val totalCommission = state.payments.sumOf { it.platformCommission }
                    val premiumBiz = state.businesses.count { it.premiumSubscription }
                    val promotedCount = state.influencers.count { it.promotedListing } + state.businesses.count { it.promotedListing }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            DashKpiCard("Creators", "${state.influencers.size}", Modifier.weight(1f))
                            DashKpiCard("Businesses", "${state.businesses.size}", Modifier.weight(1f))
                            DashKpiCard("Videos", "${state.videos.size}", Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            DashKpiCard("Commission", MarketplaceFormatters.formatCurrency(totalCommission, "USD"), Modifier.weight(1f))
                            DashKpiCard("Premium Biz", "$premiumBiz", Modifier.weight(1f))
                            DashKpiCard("Promoted", "$promotedCount", Modifier.weight(1f))
                        }
                    }
                }
                1 -> {
                    item { Text("Verify & Feature Influencers", style = MaterialTheme.typography.titleMedium) }
                    items(state.influencers, key = { it.id }) { inf ->
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${inf.creatorName} (@${inf.username}) • ${inf.verificationStatus.name}", style = MaterialTheme.typography.titleSmall)
                                Text("${inf.city}, ${inf.country} • Completed: ${inf.completedCampaignsCount}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.verifyInfluencer(inf, VerificationStatus.VERIFIED) }) { Text("Verify") }
                                    OutlinedButton(onClick = { viewModel.toggleInfluencerPromoted(inf) }) {
                                        Text(if (inf.promotedListing) "Unfeature" else "Feature")
                                    }
                                    state.accounts.firstOrNull { it.id == inf.accountId }?.let { acc ->
                                        TextButton(onClick = { viewModel.toggleSuspendAccount(acc) }) {
                                            Text(if (acc.suspended) "Restore" else "Suspend")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Text("Verify & Manage Businesses", style = MaterialTheme.typography.titleMedium) }
                    items(state.businesses, key = { it.id }) { biz ->
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${biz.businessName} • ${biz.verificationStatus.name}", style = MaterialTheme.typography.titleSmall)
                                Text("${biz.mainCategory} • ${biz.city}, ${biz.country}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.verifyBusiness(biz, VerificationStatus.VERIFIED) }) { Text("Verify") }
                                    OutlinedButton(onClick = { viewModel.toggleBusinessPromoted(biz) }) {
                                        Text(if (biz.promotedListing) "Unfeature" else "Feature")
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    item {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("Categories & Subcategories (${state.categories.size})", style = MaterialTheme.typography.titleMedium)
                            Button(onClick = { showAddCategory = true }, modifier = Modifier.testTag("admin_add_category_btn")) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Text(" Add")
                            }
                        }
                    }
                    items(state.categories, key = { it.id }) { cat ->
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(14.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cat.name, style = MaterialTheme.typography.titleSmall)
                                    Text(cat.subcategories().joinToString(" • "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TextButton(onClick = { editingCategory = cat }) { Text("Edit") }
                            }
                        }
                    }
                }
                3 -> {
                    item { Text("Commercial Video Moderation & Reports", style = MaterialTheme.typography.titleMedium) }
                    items(state.videos, key = { it.id }) { vid ->
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${vid.campaignTitle} (${vid.moderationStatus})", style = MaterialTheme.typography.titleSmall)
                                Text("Brand: ${vid.brandOrBusinessName} • Reports: ${vid.reportCount} ${vid.reportReason ?: ""}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.moderateVideo(vid, "APPROVED") }) { Text("Approve") }
                                    OutlinedButton(onClick = { viewModel.moderateVideo(vid, "REMOVED") }) { Text("Takedown") }
                                }
                            }
                        }
                    }
                    item { Text("Business Reviews Moderation", style = MaterialTheme.typography.titleMedium) }
                    items(state.reviews, key = { it.id }) { rev ->
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${rev.businessName} → ${rev.campaignTitle} ${if (rev.reported) "[REPORTED]" else ""}", style = MaterialTheme.typography.titleSmall)
                                Text(rev.writtenFeedback, style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.moderateReview(rev, false) }) { Text("Keep Visible") }
                                    OutlinedButton(onClick = { viewModel.moderateReview(rev, true) }) { Text("Hide Abusive") }
                                }
                            }
                        }
                    }
                }
                4 -> {
                    item { Text("Payments, Commissions & Disputes", style = MaterialTheme.typography.titleMedium) }
                    items(state.payments, key = { it.id }) { pay ->
                        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(pay.campaignTitle, style = MaterialTheme.typography.titleSmall)
                                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                                        Text(pay.status.label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                }
                                Text("${pay.businessName} → ${pay.influencerName}", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "Gross: ${MarketplaceFormatters.formatCurrency(pay.grossAmount, pay.currency)} • Commission: ${MarketplaceFormatters.formatCurrency(pay.platformCommission, pay.currency)}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.updatePaymentStatus(pay, PaymentStatus.RELEASED) }) { Text("Release") }
                                    OutlinedButton(onClick = { viewModel.updatePaymentStatus(pay, PaymentStatus.DISPUTED) }) { Text("Dispute") }
                                    TextButton(onClick = { viewModel.updatePaymentStatus(pay, PaymentStatus.REFUNDED) }) { Text("Refund") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCategory || editingCategory != null) {
        val target = editingCategory
        var name by remember(target) { mutableStateOf(target?.name ?: "") }
        var subs by remember(target) { mutableStateOf(target?.subcategoriesPipe ?: "") }

        AlertDialog(
            onDismissRequest = { showAddCategory = false; editingCategory = null },
            title = { Text(if (target == null) "Add Category" else "Edit Category") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Category Name *") })
                    OutlinedTextField(
                        value = subs,
                        onValueChange = { subs = it },
                        label = { Text("Subcategories (separate with | )") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.upsertCategory(
                            CategoryEntity(
                                id = target?.id ?: "cat_${UUID.randomUUID().toString().take(6)}",
                                name = name.trim(),
                                subcategoriesPipe = subs.trim(),
                                sortOrder = target?.sortOrder ?: (state.categories.size + 1)
                            )
                        )
                        showAddCategory = false
                        editingCategory = null
                    },
                    enabled = name.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategory = false; editingCategory = null }) { Text("Cancel") }
            }
        )
    }
}
