package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BusinessProfileEntity
import com.example.data.model.CampaignEntity
import com.example.data.model.CollaborationRequestEntity
import com.example.data.model.InfluencerProfileEntity
import com.example.data.model.SocialPlatform
import com.example.ui.state.MarketplaceUiState
import com.example.ui.state.MarketplaceViewModel
import com.example.ui.theme.AmberFeatured
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateCampaignSheet(
    business: BusinessProfileEntity,
    state: MarketplaceUiState,
    onCreate: (CampaignEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var product by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(business.mainCategory.ifBlank { state.categories.firstOrNull()?.name ?: "Fashion & Clothing" }) }
    var description by remember { mutableStateOf("") }
    var targetCountry by remember { mutableStateOf(business.country) }
    var targetCity by remember { mutableStateOf(business.city) }
    var budget by remember { mutableStateOf("1000") }
    var currency by remember { mutableStateOf(state.preferredCurrency) }
    var startDate by remember { mutableStateOf("2026-12-20") }
    var endDate by remember { mutableStateOf("2027-01-10") }
    var platform by remember { mutableStateOf(SocialPlatform.INSTAGRAM) }
    var contentType by remember { mutableStateOf("Commercial Reel / Video") }
    var deliverables by remember { mutableStateOf("1x Main Commercial Video, 2x Stories") }
    var publishingDate by remember { mutableStateOf("2027-01-05") }
    var requirements by remember { mutableStateOf("Include product close-up and creator commentary.") }
    var catExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Create Collaboration Campaign", style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Campaign Name *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = product, onValueChange = { product = it }, label = { Text("Product or Service *") }, modifier = Modifier.fillMaxWidth())

            ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Campaign Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                    state.categories.forEach { cat ->
                        DropdownMenuItem(text = { Text(cat.name) }, onClick = { category = cat.name; catExpanded = false })
                    }
                }
            }

            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Campaign Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = targetCountry, onValueChange = { targetCountry = it }, label = { Text("Target Country") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = targetCity, onValueChange = { targetCity = it }, label = { Text("Target City") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("Budget *") }, modifier = Modifier.weight(1.4f))
                OutlinedTextField(value = currency, onValueChange = { currency = it.uppercase() }, label = { Text("Currency") }, modifier = Modifier.weight(0.8f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Start Date") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text("End Date") }, modifier = Modifier.weight(1f))
            }

            Text("Required Platform", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SocialPlatform.entries.forEach { plat ->
                    FilterChip(selected = platform == plat, onClick = { platform = plat }, label = { Text(plat.displayName) })
                }
            }

            OutlinedTextField(value = contentType, onValueChange = { contentType = it }, label = { Text("Required Content Type") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = deliverables, onValueChange = { deliverables = it }, label = { Text("Expected Deliverables") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = publishingDate, onValueChange = { publishingDate = it }, label = { Text("Publishing Date") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = requirements, onValueChange = { requirements = it }, label = { Text("Other Requirements") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    onCreate(
                        CampaignEntity(
                            id = "cmp_${UUID.randomUUID().toString().take(8)}",
                            businessId = business.id,
                            businessName = business.businessName,
                            campaignName = name.trim(),
                            productOrService = product.trim(),
                            category = category,
                            description = description.trim(),
                            targetCountry = targetCountry.trim(),
                            targetCity = targetCity.trim(),
                            budgetAmount = budget.toDoubleOrNull() ?: 500.0,
                            currency = currency.ifBlank { "USD" },
                            startDate = startDate,
                            endDate = endDate,
                            requiredPlatform = platform,
                            contentType = contentType,
                            deliverables = deliverables,
                            publishingDate = publishingDate,
                            requirements = requirements
                        )
                    )
                    onDismiss()
                },
                enabled = name.isNotBlank() && product.isNotBlank() && (budget.toDoubleOrNull() ?: 0.0) > 0,
                modifier = Modifier.fillMaxWidth().testTag("submit_create_campaign")
            ) { Text("Publish Campaign") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendCollaborationRequestSheet(
    business: BusinessProfileEntity,
    influencer: InfluencerProfileEntity,
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onDismiss: () -> Unit
) {
    val myCampaigns = remember(state.campaigns, business.id) {
        state.campaigns.filter { it.businessId == business.id }
    }
    var selectedCampaign by remember { mutableStateOf(myCampaigns.firstOrNull()) }
    var budget by remember { mutableStateOf((selectedCampaign?.budgetAmount ?: 800.0).toInt().toString()) }
    var deliverables by remember { mutableStateOf(selectedCampaign?.deliverables ?: "1x Commercial Video + 2 Stories") }
    var pubDate by remember { mutableStateOf(selectedCampaign?.publishingDate ?: "2027-01-05") }
    var instructions by remember { mutableStateOf(selectedCampaign?.requirements ?: "") }
    var campExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Send Collaboration Request", style = MaterialTheme.typography.headlineSmall)
            Text("To: ${influencer.creatorName} (@${influencer.username})", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)

            if (myCampaigns.isNotEmpty()) {
                ExposedDropdownMenuBox(expanded = campExpanded, onExpandedChange = { campExpanded = !campExpanded }) {
                    OutlinedTextField(
                        value = selectedCampaign?.campaignName ?: "Select Campaign",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Campaign") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = campExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = campExpanded, onDismissRequest = { campExpanded = false }) {
                        myCampaigns.forEach { cmp ->
                            DropdownMenuItem(
                                text = { Text(cmp.campaignName) },
                                onClick = {
                                    selectedCampaign = cmp
                                    budget = cmp.budgetAmount.toInt().toString()
                                    deliverables = cmp.deliverables
                                    pubDate = cmp.publishingDate
                                    instructions = cmp.requirements
                                    campExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("Proposed Budget (${state.preferredCurrency})") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = deliverables, onValueChange = { deliverables = it }, label = { Text("Deliverables") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = pubDate, onValueChange = { pubDate = it }, label = { Text("Publishing Date") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("Additional Instructions") }, minLines = 2, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    val cmp = selectedCampaign ?: CampaignEntity(
                        id = "cmp_${UUID.randomUUID().toString().take(8)}",
                        businessId = business.id,
                        businessName = business.businessName,
                        campaignName = "${business.businessName} Direct Collaboration",
                        productOrService = business.mainCategory,
                        category = business.mainCategory,
                        description = "Direct collaboration offer",
                        targetCountry = influencer.country,
                        targetCity = influencer.city,
                        budgetAmount = budget.toDoubleOrNull() ?: 500.0,
                        currency = state.preferredCurrency,
                        startDate = "2026-12-20",
                        endDate = pubDate,
                        requiredPlatform = SocialPlatform.INSTAGRAM,
                        contentType = "Commercial Video",
                        deliverables = deliverables,
                        publishingDate = pubDate,
                        requirements = instructions
                    )
                    if (selectedCampaign == null) viewModel.createCampaign(cmp)
                    viewModel.sendCollaborationRequest(
                        campaign = cmp,
                        influencer = influencer,
                        proposedBudget = budget.toDoubleOrNull() ?: 500.0,
                        currency = cmp.currency,
                        deliverables = deliverables,
                        publishingDate = pubDate,
                        instructions = instructions
                    )
                    onDismiss()
                },
                enabled = (budget.toDoubleOrNull() ?: 0.0) > 0,
                modifier = Modifier.fillMaxWidth().testTag("submit_collab_request")
            ) { Text("Send Collaboration Offer") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UploadCommercialVideoSheet(
    uploader: InfluencerProfileEntity,
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onDismiss: () -> Unit
) {
    var brandName by remember { mutableStateOf("") }
    var campaignTitle by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(uploader.categoriesList().firstOrNull() ?: "Fashion & Clothing") }
    var productName by remember { mutableStateOf("") }
    var localVideoUri by remember { mutableStateOf<String?>(null) }
    var externalLink by remember { mutableStateOf("") }
    var originalSocialLink by remember { mutableStateOf("") }
    var campaignDate by remember { mutableStateOf("2026-12-16") }
    var description by remember { mutableStateOf("") }
    var catExpanded by remember { mutableStateOf(false) }

    val taggedCreators = remember { mutableStateListOf<InfluencerProfileEntity>() }

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) localVideoUri = uri.toString()
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Upload Commercial Video", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Showcase authorized brand commercials. Tagged co-creators receive an approval request before listing.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(value = brandName, onValueChange = { brandName = it }, label = { Text("Brand or Business Name *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = campaignTitle, onValueChange = { campaignTitle = it }, label = { Text("Campaign Title *") }, modifier = Modifier.fillMaxWidth())

            ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Commercial Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                    state.categories.forEach { cat ->
                        DropdownMenuItem(text = { Text(cat.name) }, onClick = { category = cat.name; catExpanded = false })
                    }
                }
            }

            OutlinedTextField(value = productName, onValueChange = { productName = it }, label = { Text("Product or Service Name *") }, modifier = Modifier.fillMaxWidth())

            OutlinedButton(
                onClick = { videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.VideoLibrary, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (localVideoUri == null) "Pick Video from Device (Photo Picker)" else "Device Video Selected ✓")
            }

            OutlinedTextField(value = externalLink, onValueChange = { externalLink = it }, label = { Text("Permitted External Video Link (Optional)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = originalSocialLink, onValueChange = { originalSocialLink = it }, label = { Text("Original Social Media Link") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = campaignDate, onValueChange = { campaignDate = it }, label = { Text("Campaign Date") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Campaign Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())

            Text("Tag Participating Influencers", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                state.influencers.filter { it.id != uploader.id && !it.suspended }.forEach { other ->
                    val selected = other in taggedCreators
                    FilterChip(
                        selected = selected,
                        onClick = {
                            if (selected) taggedCreators.remove(other) else taggedCreators.add(other)
                        },
                        label = { Text(other.creatorName) }
                    )
                }
            }

            Button(
                onClick = {
                    viewModel.uploadCommercialVideo(
                        brandOrBusinessName = brandName,
                        campaignTitle = campaignTitle,
                        category = category,
                        productOrServiceName = productName,
                        localVideoUri = localVideoUri,
                        externalVideoLink = externalLink,
                        originalSocialLink = originalSocialLink,
                        campaignDate = campaignDate,
                        description = description,
                        taggedInfluencers = taggedCreators.toList()
                    )
                    onDismiss()
                },
                enabled = brandName.isNotBlank() && campaignTitle.isNotBlank() && productName.isNotBlank(),
                modifier = Modifier.fillMaxWidth().testTag("submit_upload_video")
            ) { Text("Publish Commercial to Portfolio") }
        }
    }
}

@Composable
fun VerifiedReviewDialog(
    collab: CollaborationRequestEntity,
    onSubmit: (Int, Int, Int, Int, Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    var comm by remember { mutableIntStateOf(5) }
    var prof by remember { mutableIntStateOf(5) }
    var quality by remember { mutableIntStateOf(5) }
    var timely by remember { mutableIntStateOf(5) }
    var results by remember { mutableIntStateOf(5) }
    var feedback by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Verified Collaboration Review") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("${collab.influencerName} • ${collab.campaignTitle}", style = MaterialTheme.typography.titleSmall)
                StarPickerRow("Communication", comm) { comm = it }
                StarPickerRow("Professionalism", prof) { prof = it }
                StarPickerRow("Content Quality", quality) { quality = it }
                StarPickerRow("Delivery on Time", timely) { timely = it }
                StarPickerRow("Campaign Results", results) { results = it }
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    label = { Text("Written Feedback") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(comm, prof, quality, timely, results, feedback) },
                enabled = feedback.isNotBlank()
            ) { Text("Submit Verified Review") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun StarPickerRow(label: String, value: Int, onChange: (Int) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Row {
            (1..5).forEach { star ->
                IconButton(onClick = { onChange(star) }) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "$star stars",
                        tint = if (star <= value) AmberFeatured else MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}
