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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import com.example.data.model.CommercialVideoEntity
import com.example.ui.components.CommercialVideoCard
import com.example.ui.state.MarketplaceUiState

@Composable
fun VideosFeedScreen(
    state: MarketplaceUiState,
    onPlayVideo: (CommercialVideoEntity) -> Unit,
    onOpenInfluencer: (String) -> Unit,
    onOpenBusiness: (String) -> Unit,
    onUploadVideoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var feedMode by remember { mutableIntStateOf(0) } // 0=Trending, 1=Popular, 2=Recent
    var videoQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val filteredVideos = remember(state.videos, feedMode, videoQuery, selectedCategory) {
        val q = videoQuery.trim().lowercase()
        state.videos
            .filter { it.moderationStatus == "APPROVED" }
            .filter { selectedCategory == "All" || it.category == selectedCategory }
            .filter { v ->
                q.isBlank() ||
                    v.campaignTitle.lowercase().contains(q) ||
                    v.brandOrBusinessName.lowercase().contains(q) ||
                    v.productOrServiceName.lowercase().contains(q) ||
                    v.category.lowercase().contains(q)
            }
            .let { list ->
                when (feedMode) {
                    0 -> list.sortedWith(compareBy<CommercialVideoEntity> { if (it.trendingRank == 0) 999 else it.trendingRank }.thenByDescending { it.viewsCount })
                    1 -> list.sortedByDescending { it.viewsCount }
                    else -> list.sortedByDescending { it.createdAt }
                }
            }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Commercial Video Feed", style = MaterialTheme.typography.headlineMedium)
                if (state.activeInfluencer != null) {
                    Button(
                        onClick = onUploadVideoClick,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("videos_feed_upload_btn")
                    ) {
                        Icon(Icons.Filled.VideoCall, contentDescription = null)
                        Text(" Upload")
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Trending", "Popular", "Recent").forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = feedMode == idx,
                        onClick = { feedMode = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3)
                    ) { Text(label) }
                }
            }

            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = videoQuery,
                onValueChange = { videoQuery = it },
                placeholder = { Text("Search campaigns, brands, products...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == "All",
                        onClick = { selectedCategory = "All" },
                        label = { Text("All") }
                    )
                }
                items(state.categories.take(10), key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat.name,
                        onClick = { selectedCategory = cat.name },
                        label = { Text(cat.name) }
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(filteredVideos, key = { it.id }) { video ->
                CommercialVideoCard(
                    video = video,
                    tags = state.tagsForVideo(video.id),
                    onPlayVideo = { onPlayVideo(video) },
                    onInfluencerClick = onOpenInfluencer,
                    onBusinessClick = { bizId -> if (bizId != null) onOpenBusiness(bizId) }
                )
            }
        }
    }
}
