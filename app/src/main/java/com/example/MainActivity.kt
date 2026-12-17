package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AccountRole
import com.example.data.model.CommercialVideoEntity
import com.example.ui.components.ScoreBreakdownSheet
import com.example.ui.components.VideoPlayerSheet
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthLoginScreen
import com.example.ui.screens.BusinessDashboardScreen
import com.example.ui.screens.BusinessProfileScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfluencerDashboardScreen
import com.example.ui.screens.InfluencerProfileScreen
import com.example.ui.screens.MessagingScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SendCollaborationRequestSheet
import com.example.ui.screens.SignUpWizardScreen
import com.example.ui.screens.UploadCommercialVideoSheet
import com.example.ui.screens.VideosFeedScreen
import com.example.ui.state.InfluencerSearchResult
import com.example.ui.state.MarketplaceViewModel
import com.example.ui.theme.InfluencerMarketTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InfluencerMarketTheme {
                InfluencerMarketplaceApp()
            }
        }
    }
}

private enum class TopTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Filled.Home),
    DISCOVER("Discover", Icons.Filled.Search),
    VIDEOS("Videos", Icons.Filled.PlayCircle),
    INBOX("Messages", Icons.Filled.ChatBubble),
    DASHBOARD("Dashboard", Icons.Filled.Dashboard)
}

private sealed interface OverlayDestination {
    data class InfluencerProfile(val id: String) : OverlayDestination
    data class BusinessProfile(val id: String) : OverlayDestination
    data object Login : OverlayDestination
    data object SignUp : OverlayDestination
    data object Notifications : OverlayDestination
    data object AdminPortal : OverlayDestination
}

@Composable
fun InfluencerMarketplaceApp(
    viewModel: MarketplaceViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var overlay by remember { mutableStateOf<OverlayDestination?>(null) }

    var activeVideoPlayer by remember { mutableStateOf<CommercialVideoEntity?>(null) }
    var activeScoreTarget by remember { mutableStateOf<InfluencerSearchResult?>(null) }
    var collabRequestTargetId by remember { mutableStateOf<String?>(null) }
    var showUploadVideoSheet by remember { mutableStateOf(false) }

    var chatBusinessId by remember { mutableStateOf<String?>(null) }
    var chatInfluencerId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    if (overlay != null) {
        BackHandler { overlay = null }
    }

    if (!state.isReady) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavRail && overlay == null) {
                    NavigationBar {
                        TopTab.entries.forEachIndexed { idx, tab ->
                            NavigationBarItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail && overlay == null) {
                    NavigationRail {
                        TopTab.entries.forEachIndexed { idx, tab ->
                            NavigationRailItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (val dest = overlay) {
                        is OverlayDestination.InfluencerProfile -> {
                            InfluencerProfileScreen(
                                influencerId = dest.id,
                                state = state,
                                onBack = { overlay = null },
                                onToggleSave = { viewModel.toggleSaveInfluencer(dest.id) },
                                onOpenScoreBreakdown = {
                                    state.influencers.firstOrNull { it.id == dest.id }?.let { inf ->
                                        val enriched = state.enrichedInfluencers(false).firstOrNull { it.profile.id == inf.id }
                                        if (enriched != null) activeScoreTarget = enriched
                                    }
                                },
                                onPlayVideo = { activeVideoPlayer = it },
                                onOpenInfluencer = { overlay = OverlayDestination.InfluencerProfile(it) },
                                onOpenBusiness = { overlay = OverlayDestination.BusinessProfile(it) },
                                onSendCollaborationRequest = {
                                    if (state.activeBusiness == null) {
                                        viewModel.showMessage("Sign in or switch to a Business account to send a collaboration request.")
                                        overlay = OverlayDestination.Login
                                    } else {
                                        collabRequestTargetId = dest.id
                                    }
                                },
                                onMessageCreator = {
                                    val biz = state.activeBusiness
                                    if (biz == null) {
                                        viewModel.showMessage("Sign in as a Business account to start messaging.")
                                        overlay = OverlayDestination.Login
                                    } else {
                                        chatBusinessId = biz.id
                                        chatInfluencerId = dest.id
                                        overlay = null
                                        selectedTab = TopTab.INBOX.ordinal
                                    }
                                },
                                onReportReview = { rev, reason -> viewModel.reportReview(rev, reason) }
                            )
                        }
                        is OverlayDestination.BusinessProfile -> {
                            BusinessProfileScreen(
                                businessId = dest.id,
                                state = state,
                                onBack = { overlay = null },
                                onPlayVideo = { activeVideoPlayer = it },
                                onOpenInfluencer = { overlay = OverlayDestination.InfluencerProfile(it) }
                            )
                        }
                        OverlayDestination.Login -> {
                            AuthLoginScreen(
                                state = state,
                                viewModel = viewModel,
                                onBack = { overlay = null },
                                onGoToSignUp = { overlay = OverlayDestination.SignUp },
                                onSignedIn = {
                                    overlay = null
                                    selectedTab = TopTab.DASHBOARD.ordinal
                                }
                            )
                        }
                        OverlayDestination.SignUp -> {
                            SignUpWizardScreen(
                                state = state,
                                viewModel = viewModel,
                                onBack = { overlay = null },
                                onCompleted = {
                                    overlay = null
                                    selectedTab = TopTab.DASHBOARD.ordinal
                                }
                            )
                        }
                        OverlayDestination.Notifications -> {
                            NotificationsScreen(
                                state = state,
                                viewModel = viewModel,
                                onBack = { overlay = null }
                            )
                        }
                        OverlayDestination.AdminPortal -> {
                            AdminDashboardScreen(
                                state = state,
                                viewModel = viewModel,
                                onBack = { overlay = null }
                            )
                        }
                        null -> {
                            when (TopTab.entries[selectedTab]) {
                                TopTab.HOME -> {
                                    HomeScreen(
                                        state = state,
                                        onSearchQuerySubmit = { q ->
                                            viewModel.updateSearchFilter { it.copy(query = q) }
                                            selectedTab = TopTab.DISCOVER.ordinal
                                        },
                                        onApplyPresetSearch = { cat, country, city, platform ->
                                            viewModel.updateSearchFilter {
                                                it.copy(
                                                    query = "",
                                                    mainCategory = cat,
                                                    country = country,
                                                    city = city,
                                                    platform = platform
                                                )
                                            }
                                            selectedTab = TopTab.DISCOVER.ordinal
                                        },
                                        onSelectCategory = { cat ->
                                            viewModel.updateSearchFilter { it.copy(mainCategory = cat, subcategory = "") }
                                            selectedTab = TopTab.DISCOVER.ordinal
                                        },
                                        onOpenInfluencer = { overlay = OverlayDestination.InfluencerProfile(it) },
                                        onOpenBusiness = { overlay = OverlayDestination.BusinessProfile(it) },
                                        onPlayVideo = { activeVideoPlayer = it },
                                        onToggleSave = { viewModel.toggleSaveInfluencer(it) },
                                        onOpenScore = { activeScoreTarget = it },
                                        onOpenLogin = { overlay = OverlayDestination.Login },
                                        onOpenSignUp = { overlay = OverlayDestination.SignUp },
                                        onOpenNotifications = { overlay = OverlayDestination.Notifications },
                                        onOpenVideosFeed = { selectedTab = TopTab.VIDEOS.ordinal },
                                        onOpenDiscover = { selectedTab = TopTab.DISCOVER.ordinal },
                                        onOpenAdmin = { overlay = OverlayDestination.AdminPortal }
                                    )
                                }
                                TopTab.DISCOVER -> {
                                    SearchScreen(
                                        state = state,
                                        onUpdateFilter = viewModel::updateSearchFilter,
                                        onResetFilter = viewModel::resetSearchFilter,
                                        onOpenInfluencer = { overlay = OverlayDestination.InfluencerProfile(it) },
                                        onOpenBusiness = { overlay = OverlayDestination.BusinessProfile(it) },
                                        onToggleSave = { viewModel.toggleSaveInfluencer(it) },
                                        onOpenScore = { activeScoreTarget = it }
                                    )
                                }
                                TopTab.VIDEOS -> {
                                    VideosFeedScreen(
                                        state = state,
                                        onPlayVideo = { activeVideoPlayer = it },
                                        onOpenInfluencer = { overlay = OverlayDestination.InfluencerProfile(it) },
                                        onOpenBusiness = { overlay = OverlayDestination.BusinessProfile(it) },
                                        onUploadVideoClick = { showUploadVideoSheet = true }
                                    )
                                }
                                TopTab.INBOX -> {
                                    MessagingScreen(
                                        state = state,
                                        viewModel = viewModel,
                                        initialThreadBusinessId = chatBusinessId,
                                        initialThreadInfluencerId = chatInfluencerId,
                                        onOpenLogin = { overlay = OverlayDestination.Login }
                                    )
                                }
                                TopTab.DASHBOARD -> {
                                    val acc = state.activeAccount
                                    when {
                                        acc == null -> {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.fillMaxSize().padding(24.dp)
                                            ) {
                                                Spacer(Modifier.height(60.dp))
                                                Text("Your INFLUENCER.COM Workspace", style = MaterialTheme.typography.headlineSmall)
                                                Spacer(Modifier.height(8.dp))
                                                Text(
                                                    "Sign in or register as an Influencer, Business, or Admin to access your full dashboard.",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(Modifier.height(16.dp))
                                                Button(onClick = { overlay = OverlayDestination.Login }) { Text("Login / Quick Switch Account") }
                                                Spacer(Modifier.height(8.dp))
                                                Button(onClick = { overlay = OverlayDestination.SignUp }) { Text("Create New Account") }
                                            }
                                        }
                                        acc.role == AccountRole.BUSINESS && state.activeBusiness != null -> {
                                            BusinessDashboardScreen(
                                                business = state.activeBusiness!!,
                                                state = state,
                                                viewModel = viewModel,
                                                onOpenDiscover = { selectedTab = TopTab.DISCOVER.ordinal },
                                                onOpenInfluencer = { overlay = OverlayDestination.InfluencerProfile(it) },
                                                onOpenMessages = { selectedTab = TopTab.INBOX.ordinal }
                                            )
                                        }
                                        acc.role == AccountRole.INFLUENCER && state.activeInfluencer != null -> {
                                            InfluencerDashboardScreen(
                                                influencer = state.activeInfluencer!!,
                                                state = state,
                                                viewModel = viewModel,
                                                onOpenPublicProfile = { overlay = OverlayDestination.InfluencerProfile(state.activeInfluencer!!.id) },
                                                onOpenMessages = { selectedTab = TopTab.INBOX.ordinal },
                                                onPlayVideo = { activeVideoPlayer = it },
                                                onOpenInfluencer = { overlay = OverlayDestination.InfluencerProfile(it) },
                                                onOpenBusiness = { overlay = OverlayDestination.BusinessProfile(it) }
                                            )
                                        }
                                        acc.role == AccountRole.ADMIN -> {
                                            AdminDashboardScreen(
                                                state = state,
                                                viewModel = viewModel,
                                                onBack = { selectedTab = TopTab.HOME.ordinal }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Platform-Controlled Commercial Video Player Modal with Clickable Creator Overlay
    activeVideoPlayer?.let { vid ->
        VideoPlayerSheet(
            video = vid,
            tags = state.tagsForVideo(vid.id),
            influencers = state.influencers,
            onDismiss = { activeVideoPlayer = null },
            onOpenInfluencerProfile = { infId -> overlay = OverlayDestination.InfluencerProfile(infId) },
            onOpenBusinessProfile = { bizId -> if (bizId != null) overlay = OverlayDestination.BusinessProfile(bizId) },
            onReportVideo = { reason -> viewModel.reportVideo(vid, reason) }
        )
    }

    // 100-Point Performance Score Transparent Breakdown Sheet
    activeScoreTarget?.let { res ->
        ScoreBreakdownSheet(
            influencer = res.profile,
            breakdown = res.scoreBreakdown,
            onDismiss = { activeScoreTarget = null }
        )
    }

    // Send Collaboration Request Sheet
    if (collabRequestTargetId != null && state.activeBusiness != null) {
        val targetInf = state.influencers.firstOrNull { it.id == collabRequestTargetId }
        if (targetInf != null) {
            SendCollaborationRequestSheet(
                business = state.activeBusiness!!,
                influencer = targetInf,
                state = state,
                viewModel = viewModel,
                onDismiss = { collabRequestTargetId = null }
            )
        }
    }

    // Quick Upload Video Sheet
    if (showUploadVideoSheet && state.activeInfluencer != null) {
        UploadCommercialVideoSheet(
            uploader = state.activeInfluencer!!,
            state = state,
            viewModel = viewModel,
            onDismiss = { showUploadVideoSheet = false }
        )
    }
}
