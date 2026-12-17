package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountRole
import com.example.ui.state.MarketplaceUiState
import com.example.ui.state.MarketplaceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MessagingScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    initialThreadBusinessId: String?,
    initialThreadInfluencerId: String?,
    onOpenLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeAcc = state.activeAccount
    if (activeAcc == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Text("Direct Collaboration Messaging", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Sign in as a Business or Influencer to message partners, negotiate terms, and share campaign links.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                Button(onClick = onOpenLogin) { Text("Sign In / Switch Account") }
            }
        }
        return
    }

    var selectedThreadPair by remember(initialThreadBusinessId, initialThreadInfluencerId) {
        mutableStateOf(
            if (!initialThreadBusinessId.isNullOrBlank() && !initialThreadInfluencerId.isNullOrBlank()) {
                initialThreadBusinessId to initialThreadInfluencerId
            } else null
        )
    }

    val myMessages = remember(state.messages, state.activeBusiness, state.activeInfluencer) {
        when (activeAcc.role) {
            AccountRole.BUSINESS -> state.messages.filter { it.businessId == state.activeBusiness?.id }
            AccountRole.INFLUENCER -> state.messages.filter { it.influencerId == state.activeInfluencer?.id }
            AccountRole.ADMIN -> state.messages
        }
    }

    val threads = remember(myMessages) {
        myMessages.groupBy { it.businessId to it.influencerId }.entries.toList()
    }

    if (selectedThreadPair != null) {
        val (bizId, infId) = selectedThreadPair!!
        val bizName = state.businesses.firstOrNull { it.id == bizId }?.businessName ?: "Business"
        val infName = state.influencers.firstOrNull { it.id == infId }?.creatorName ?: "Creator"
        val threadMsgs = state.messages.filter { it.businessId == bizId && it.influencerId == infId }
        val partnerTitle = if (activeAcc.role == AccountRole.BUSINESS) infName else bizName

        var draft by remember { mutableStateOf("") }
        var linkDraft by remember { mutableStateOf("") }

        Column(modifier = modifier.fillMaxSize()) {
            Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)) {
                    IconButton(onClick = { selectedThreadPair = null }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to threads")
                    }
                    Column {
                        Text(partnerTitle, style = MaterialTheme.typography.titleMedium)
                        Text("Campaign & Direct Collaboration Thread", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(threadMsgs, key = { it.id }) { msg ->
                    val isMine = msg.senderAccountId == activeAcc.id
                    Column(
                        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = if (isMine) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            tonalElevation = 1.dp
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(msg.senderName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(2.dp))
                                Text(msg.body, style = MaterialTheme.typography.bodyMedium)
                                if (!msg.attachmentLink.isNullOrBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text("Attachment: ${msg.attachmentLink}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }
                }
            }

            Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = linkDraft,
                        onValueChange = { linkDraft = it },
                        label = { Text("Optional Brief / Deliverable Link") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text("Write a message...") },
                            modifier = Modifier.weight(1f).testTag("message_draft_input")
                        )
                        IconButton(
                            onClick = {
                                if (draft.isNotBlank()) {
                                    viewModel.sendMessage(bizId, infId, null, draft, linkDraft)
                                    draft = ""
                                    linkDraft = ""
                                }
                            },
                            modifier = Modifier.testTag("send_message_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    } else {
        Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
            Text("Messages", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(10.dp))
            if (threads.isEmpty()) {
                Text(
                    "No conversations yet. Open any creator profile to start a direct collaboration chat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(threads, key = { "${it.key.first}_${it.key.second}" }) { (pair, msgs) ->
                        val bizName = state.businesses.firstOrNull { it.id == pair.first }?.businessName ?: "Business"
                        val infName = state.influencers.firstOrNull { it.id == pair.second }?.creatorName ?: "Creator"
                        val title = if (activeAcc.role == AccountRole.BUSINESS) infName else bizName
                        val last = msgs.last()
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { selectedThreadPair = pair },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(title, style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.height(4.dp))
                                Text(last.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onBack: () -> Unit
) {
    val acc = state.activeAccount
    val myNotifs = remember(state.notifications, acc) {
        if (acc == null) state.notifications else state.notifications.filter { it.targetAccountId == acc.id }
    }
    val dateFmt = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.US) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    if (acc != null && myNotifs.any { !it.isRead }) {
                        TextButton(onClick = { viewModel.markNotificationsRead() }) {
                            Icon(Icons.Filled.DoneAll, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Mark Read")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (myNotifs.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No notifications yet.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(myNotifs, key = { it.id }) { n ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (n.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        )
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall)
                                Text(n.message, style = MaterialTheme.typography.bodySmall)
                                Text(dateFmt.format(Date(n.createdAt)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
