package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountRole
import com.example.ui.state.MarketplaceUiState
import com.example.ui.state.MarketplaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthLoginScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onBack: () -> Unit,
    onGoToSignUp: () -> Unit,
    onSignedIn: () -> Unit
) {
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Account & Sign In") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (state.activeAccount != null) {
                EmailVerificationBannerCard(state = state, viewModel = viewModel)
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Signed in as @${state.activeAccount.username}", style = MaterialTheme.typography.titleMedium)
                        Text("Role: ${state.activeAccount.role.name} • ${state.activeAccount.email}", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = onSignedIn) { Text("Open Dashboard") }
                            OutlinedButton(onClick = { viewModel.logout() }) { Text("Sign Out") }
                        }
                    }
                }
                HorizontalDivider()
            }

            Text("Sign In to INFLUENCER.COM", style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(
                value = identifier,
                onValueChange = { identifier = it },
                label = { Text("Username or Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("login_identifier_input")
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("login_password_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { viewModel.login(identifier, password, onSignedIn) },
                    enabled = identifier.isNotBlank() && password.isNotBlank(),
                    modifier = Modifier.weight(1f).testTag("login_submit_btn")
                ) { Text("Login") }
                OutlinedButton(
                    onClick = onGoToSignUp,
                    modifier = Modifier.weight(1f).testTag("login_to_signup_btn")
                ) { Text("Create Account") }
            }

            HorizontalDivider()
            Text("Quick Switch Global Accounts (Demo)", style = MaterialTheme.typography.titleMedium)
            Text(
                "Explore Business, Influencer, and Admin workflows immediately or create your own new account.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            state.accounts.forEach { acc ->
                Surface(
                    color = if (state.activeAccount?.id == acc.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("demo_switch_${acc.username}")
                        .clickable {
                            viewModel.switchDemoAccount(acc.id)
                            onSignedIn()
                        }
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Column {
                            Text("@${acc.username}", style = MaterialTheme.typography.titleSmall)
                            Text("${acc.role.name} • ${acc.email}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = if (state.activeAccount?.id == acc.id) "Active" else "Switch →",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmailVerificationBannerCard(state: MarketplaceUiState, viewModel: MarketplaceViewModel) {
    val acc = state.activeAccount ?: return
    if (acc.emailVerified) return
    var enteredCode by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.MarkEmailRead, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Verify Your Email Address", style = MaterialTheme.typography.titleMedium)
            }
            Text(
                "A verification code was sent to ${acc.email}. (Demo Preview Code: ${acc.verificationCode})",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = enteredCode,
                    onValueChange = { enteredCode = it },
                    label = { Text("6-Digit Code") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("email_verify_code_input")
                )
                Button(
                    onClick = { viewModel.verifyEmail(enteredCode) },
                    modifier = Modifier.testTag("email_verify_submit_btn")
                ) { Text("Verify") }
            }
            TextButton(onClick = { viewModel.resendVerificationCode() }) {
                Text("Request another verification code")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SignUpWizardScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onBack: () -> Unit,
    onCompleted: () -> Unit
) {
    var selectedRole by remember { mutableStateOf<AccountRole?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (selectedRole) {
                            AccountRole.INFLUENCER -> "Influencer Registration"
                            AccountRole.BUSINESS -> "Business Registration"
                            else -> "Create Account"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (selectedRole != null) selectedRole = null else onBack()
                    }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedRole == null) {
                Text(
                    text = "What type of account do you want to create?",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Each account type unlocks a dedicated profile, discovery workflow, and dashboard.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("signup_choose_influencer")
                        .clickable { selectedRole = AccountRole.INFLUENCER },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.size(56.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Influencer / Content Creator", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Build your commercial video portfolio, connect YouTube/TikTok/IG/FB, and receive paid brand deals.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("signup_choose_business")
                        .clickable { selectedRole = AccountRole.BUSINESS },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.size(56.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Business, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Business / Company / Brand", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Discover verified global or nearby creators, launch campaigns, and manage collaborations.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (selectedRole == AccountRole.BUSINESS) {
                BusinessRegistrationForm(state = state, viewModel = viewModel, onRegistered = onCompleted)
            } else {
                InfluencerRegistrationForm(state = state, viewModel = viewModel, onRegistered = onCompleted)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BusinessRegistrationForm(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onRegistered: () -> Unit
) {
    var businessName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(state.categories.firstOrNull()?.name ?: "Fashion & Clothing") }
    var selectedSubcategory by remember {
        mutableStateOf(state.categories.firstOrNull()?.subcategories()?.firstOrNull() ?: "Men's Fashion")
    }
    var country by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var locationLabel by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var catExpanded by remember { mutableStateOf(false) }
    var subExpanded by remember { mutableStateOf(false) }

    val currentCatObj = state.categories.firstOrNull { it.name == selectedCategory }

    OutlinedTextField(value = businessName, onValueChange = { businessName = it }, label = { Text("Business Name *") }, modifier = Modifier.fillMaxWidth())

    ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            label = { Text("Business Category") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
            state.categories.forEach { cat ->
                DropdownMenuItem(
                    text = { Text(cat.name) },
                    onClick = {
                        selectedCategory = cat.name
                        selectedSubcategory = cat.subcategories().firstOrNull() ?: ""
                        catExpanded = false
                    }
                )
            }
        }
    }

    if (currentCatObj != null) {
        ExposedDropdownMenuBox(expanded = subExpanded, onExpandedChange = { subExpanded = !subExpanded }) {
            OutlinedTextField(
                value = selectedSubcategory,
                onValueChange = {},
                readOnly = true,
                label = { Text("Business Subcategory") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = subExpanded, onDismissRequest = { subExpanded = false }) {
                currentCatObj.subcategories().forEach { sub ->
                    DropdownMenuItem(
                        text = { Text(sub) },
                        onClick = {
                            selectedSubcategory = sub
                            subExpanded = false
                        }
                    )
                }
            }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country *") }, modifier = Modifier.weight(1f))
        OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City *") }, modifier = Modifier.weight(1f))
    }
    OutlinedTextField(value = locationLabel, onValueChange = { locationLabel = it }, label = { Text("Business Street / District") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Business Email Address *") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username *") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password *") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = { Text("Confirm Password *") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())

    val valid = businessName.isNotBlank() && country.isNotBlank() && city.isNotBlank() &&
        email.contains("@") && username.isNotBlank() && password.length >= 4 && password == confirmPassword

    if (password.isNotBlank() && confirmPassword.isNotBlank() && password != confirmPassword) {
        Text("Passwords do not match.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }

    Button(
        onClick = {
            viewModel.registerBusiness(
                businessName, selectedCategory, selectedSubcategory, country, city, locationLabel,
                email, username, password, onRegistered
            )
        },
        enabled = valid,
        modifier = Modifier.fillMaxWidth().testTag("submit_business_registration")
    ) { Text("Register Business & Send Verification Code") }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InfluencerRegistrationForm(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onRegistered: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var creatorName by remember { mutableStateOf("") }
    var nicknames by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var locationLabel by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var languages by remember { mutableStateOf("English") }
    var collabPrefs by remember { mutableStateOf("Sponsored Reels, Commercial Videos, Brand Ambassador") }
    var avatarUri by remember { mutableStateOf<String?>(null) }
    var coverUri by remember { mutableStateOf<String?>(null) }

    val selectedCategories = remember { mutableStateListOf("Fashion & Clothing") }
    val selectedSubcategories = remember { mutableStateListOf("Women's Fashion") }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) avatarUri = uri.toString()
    }
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) coverUri = uri.toString()
    }

    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name *") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = creatorName, onValueChange = { creatorName = it }, label = { Text("Public Creator Name *") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = nicknames, onValueChange = { nicknames = it }, label = { Text("Other Names / Nicknames (comma separated)") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username *") }, modifier = Modifier.fillMaxWidth())

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (avatarUri == null) "Profile Photo" else "Photo Selected")
        }
        OutlinedButton(
            onClick = { coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (coverUri == null) "Cover Photo" else "Cover Selected")
        }
    }

    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Short Biography") }, minLines = 2, modifier = Modifier.fillMaxWidth())
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country *") }, modifier = Modifier.weight(1f))
        OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City *") }, modifier = Modifier.weight(1f))
    }
    OutlinedTextField(value = locationLabel, onValueChange = { locationLabel = it }, label = { Text("Current Neighborhood / Location") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = languages, onValueChange = { languages = it }, label = { Text("Languages") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = collabPrefs, onValueChange = { collabPrefs = it }, label = { Text("Collaboration Preferences") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address *") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password *") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())

    Text("Select Commercial Categories (Multi-select)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        state.categories.forEach { cat ->
            val selected = cat.name in selectedCategories
            FilterChip(
                selected = selected,
                onClick = {
                    if (selected) selectedCategories.remove(cat.name) else selectedCategories.add(cat.name)
                },
                label = { Text(cat.name, style = MaterialTheme.typography.labelSmall) }
            )
        }
    }

    val availableSubs = state.categories.filter { it.name in selectedCategories }.flatMap { it.subcategories() }
    if (availableSubs.isNotEmpty()) {
        Text("Select Subcategories", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            availableSubs.take(16).forEach { sub ->
                val selected = sub in selectedSubcategories
                FilterChip(
                    selected = selected,
                    onClick = {
                        if (selected) selectedSubcategories.remove(sub) else selectedSubcategories.add(sub)
                    },
                    label = { Text(sub, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    }

    val valid = fullName.isNotBlank() && username.isNotBlank() && country.isNotBlank() &&
        city.isNotBlank() && email.contains("@") && password.length >= 4 && selectedCategories.isNotEmpty()

    Button(
        onClick = {
            viewModel.registerInfluencer(
                fullName, creatorName, nicknames, username, avatarUri, coverUri, bio,
                country, city, locationLabel, email, password, languages,
                selectedCategories.joinToString("|"),
                selectedSubcategories.joinToString("|"),
                collabPrefs,
                onRegistered
            )
        },
        enabled = valid,
        modifier = Modifier.fillMaxWidth().testTag("submit_influencer_registration")
    ) { Text("Create Influencer Profile") }
}
