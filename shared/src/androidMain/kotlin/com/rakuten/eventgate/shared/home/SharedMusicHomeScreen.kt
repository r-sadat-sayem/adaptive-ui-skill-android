@file:OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3Api::class)

package com.rakuten.eventgate.shared.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rakuten.eventgate.shared.home.data.demoHomeScreenData
import com.rakuten.eventgate.shared.home.model.DiscoveryCard
import com.rakuten.eventgate.shared.home.model.DiscoveryCardType
import com.rakuten.eventgate.shared.home.model.FeaturedBanner
import com.rakuten.eventgate.shared.home.model.FeedItem
import com.rakuten.eventgate.shared.home.model.FeedItemType
import com.rakuten.eventgate.shared.home.model.HomeDetailContent
import com.rakuten.eventgate.shared.home.model.HomeScreenData
import com.rakuten.eventgate.shared.home.model.QuickAccessCategory
import com.rakuten.eventgate.shared.home.model.QuickAccessItem
import com.rakuten.eventgate.shared.player.PlayerState
import com.rakuten.eventgate.shared.player.SharedMusicPlayerScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class HomeTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Filled.Home),
    SEARCH("Search", Icons.Filled.Search),
    LIBRARY("Library", Icons.Filled.LibraryMusic),
    PROFILE("Profile", Icons.Filled.Person),
}

private data class MiniTrack(val title: String, val artist: String, val durationSec: Int)

private val demoPlaylist = listOf(
    MiniTrack("City Lights", "Eventgate Beats", 92),
    MiniTrack("Midnight Drive", "Revamp Studio", 110),
    MiniTrack("Neon Rain", "Adaptive Audio", 84),
)

private fun resolveTrackIndex(current: Int, direction: Int, size: Int) =
    (current + direction + size) % size

@Composable
fun SharedMusicHomeScreen(modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableStateOf(HomeTab.HOME) }
    val navigator = rememberListDetailPaneScaffoldNavigator<HomeDetailContent>()
    val scope = rememberCoroutineScope()
    var playerItem by remember { mutableStateOf<FeedItem?>(null) }
    var playerState by remember { mutableStateOf(PlayerState()) }
    var sheetVisible by remember { mutableStateOf(false) }
    var playerDarkMode by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    LaunchedEffect(playerState.isPlaying, playerState.currentIndex, playerState.elapsedSec) {
        val track = demoPlaylist.getOrNull(playerState.currentIndex) ?: return@LaunchedEffect
        if (!playerState.isPlaying) return@LaunchedEffect
        delay(1000)
        playerState = if (playerState.elapsedSec >= track.durationSec) {
            playerState.copy(
                currentIndex = resolveTrackIndex(playerState.currentIndex, 1, demoPlaylist.size),
                elapsedSec = 0,
            )
        } else {
            playerState.copy(elapsedSec = playerState.elapsedSec + 1)
        }
    }
    val onPlayPause: () -> Unit = {
        playerState = playerState.copy(isPlaying = !playerState.isPlaying)
    }
    val onSeek: (Float) -> Unit = { sec ->
        playerState = playerState.copy(elapsedSec = sec.toInt())
    }
    val onVolume: (Float) -> Unit = { vol ->
        playerState = playerState.copy(volume = vol)
    }
    val onPrev: () -> Unit = {
        playerState = playerState.copy(
            currentIndex = resolveTrackIndex(playerState.currentIndex, -1, demoPlaylist.size),
            elapsedSec = 0,
        )
    }
    val onNext: () -> Unit = {
        playerState = playerState.copy(
            currentIndex = resolveTrackIndex(playerState.currentIndex, 1, demoPlaylist.size),
            elapsedSec = 0,
        )
    }
    LaunchedEffect(selectedTab) {
        playerItem = null
        if (sheetVisible) { sheetState.hide(); sheetVisible = false }
        while (navigator.canNavigateBack()) navigator.navigateBack()
    }
    BackHandler(enabled = navigator.canNavigateBack()) {
        scope.launch { navigator.navigateBack() }
    }

    NavigationSuiteScaffold(
        modifier = modifier.statusBarsPadding(),
        navigationSuiteItems = {
            HomeTab.entries.forEach { tab ->
                item(
                    selected = tab == selectedTab,
                    onClick = { selectedTab = tab },
                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                    label = { Text(tab.label) },
                )
            }
        },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Main content — takes all available space above the mini-player
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    HomeTab.HOME -> NavigableListDetailPaneScaffold(
                        navigator = navigator,
                        listPane = {
                            AnimatedPane {
                                HomeContent(
                                    data = demoHomeScreenData,
                                    onFeedItemClick = { item ->
                                        scope.launch {
                                            navigator.navigateTo(
                                                ListDetailPaneScaffoldRole.Detail,
                                                HomeDetailContent.ForYouDetail(item),
                                            )
                                        }
                                    },
                                    onPlayNow = {
                                        playerItem = demoHomeScreenData.featuredBanner.let {
                                            FeedItem("featured", it.title, it.description, FeedItemType.TRENDING_SONG)
                                        }
                                        playerState = playerState.copy(isPlaying = true)
                                    },
                                    onDiscoverMore = {
                                        scope.launch {
                                            navigator.navigateTo(
                                                ListDetailPaneScaffoldRole.Detail,
                                                HomeDetailContent.DiscoverFull,
                                            )
                                        }
                                    },
                                    onDiscoverCardClick = { card ->
                                        playerItem = FeedItem("disc-${card.id}", card.title, card.subtitle, FeedItemType.TRENDING_SONG)
                                        playerState = playerState.copy(isPlaying = true)
                                    },
                                )
                            }
                        },
                        detailPane = {
                            AnimatedPane {
                                when (val key = navigator.currentDestination?.contentKey) {
                                    is HomeDetailContent.ForYouDetail -> FeedItemDetailPane(
                                        item = key.item,
                                        onPlayNow = {
                                            playerItem = key.item
                                            playerState = playerState.copy(isPlaying = true)
                                        },
                                    )
                                    HomeDetailContent.DiscoverFull -> DiscoverFullPane(
                                        cards = demoHomeScreenData.discoveryCards,
                                        onCardClick = { card ->
                                            playerItem = FeedItem("disc-${card.id}", card.title, card.subtitle, FeedItemType.TRENDING_SONG)
                                            playerState = playerState.copy(isPlaying = true)
                                        },
                                    )
                                    null -> FeedItemDetailEmpty()
                                }
                            }
                        },
                    )
                    HomeTab.SEARCH -> TabPlaceholder("Search")
                    HomeTab.LIBRARY -> TabPlaceholder("Library")
                    HomeTab.PROFILE -> TabPlaceholder("Profile")
                }
            }

            // Mini-player pill — sits below content, slides in/out
            AnimatedVisibility(
                visible = playerItem != null,
                enter = slideInVertically { it },
                exit = slideOutVertically { it },
            ) {
                MiniPlayerBar(
                    track = demoPlaylist.getOrNull(playerState.currentIndex),
                    state = playerState,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onTap = { sheetVisible = true },
                    onDismiss = {
                        playerItem = null
                        playerState = playerState.copy(isPlaying = false)
                    },
                )
            }
        }

        // Full player bottom sheet
        if (sheetVisible) {
            ModalBottomSheet(
                onDismissRequest = { sheetVisible = false },
                sheetState = sheetState,
                dragHandle = { BottomSheetDefaults.DragHandle() },
            ) {
                BackHandler {
                    scope.launch { sheetState.hide() }.invokeOnCompletion { sheetVisible = false }
                }
                SharedMusicPlayerScreen(
                    isWear = false,
                    state = playerState,
                    darkMode = playerDarkMode,
                    onDarkModeToggle = { playerDarkMode = !playerDarkMode },
                    onPlayPause = onPlayPause,
                    onSeek = onSeek,
                    onVolume = onVolume,
                    onPrev = onPrev,
                    onNext = onNext,
                )
            }
        }
    }
}

@Composable
private fun HomeContent(
    data: HomeScreenData,
    onFeedItemClick: (FeedItem) -> Unit,
    onPlayNow: () -> Unit,
    onDiscoverMore: () -> Unit,
    onDiscoverCardClick: (DiscoveryCard) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item { HomeHeader() }
        item { Spacer(Modifier.height(8.dp)) }

        item { SectionLabel("Quick Access") }
        item { HomeQuickAccessRow(data.quickAccessItems) }
        item { Spacer(Modifier.height(4.dp)) }

        item { SectionLabel("Discover") }
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth < 600.dp) {
                    // Phone (Compact): horizontal scroll row — all cards visible, no More button
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 0.dp),
                    ) {
                        items(data.discoveryCards, key = { it.id }) { card ->
                            DiscoveryCardItem(
                                card = card,
                                onClick = { onDiscoverCardClick(card) },
                                modifier = Modifier.width(160.dp),
                            )
                        }
                    }
                } else {
                    // Tablet / Medium+ (Expanded): 3-card grid + More button → detail pane
                    val colWidth = (maxWidth - 12.dp) / 2
                    val cardHeight = colWidth / 0.85f
                    val gridHeight = cardHeight * 2 + 12.dp
                    Column {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 150.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(gridHeight),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            userScrollEnabled = false,
                        ) {
                            items(data.discoveryCards.take(3), key = { it.id }) { card ->
                                DiscoveryCardItem(card = card, onClick = { onDiscoverCardClick(card) })
                            }
                        }
                        TextButton(
                            onClick = onDiscoverMore,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("More")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(4.dp)) }

        item { SectionLabel("Featured") }
        item { HomeFeaturedBanner(data.featuredBanner, onPlayNow = onPlayNow) }
        item { Spacer(Modifier.height(4.dp)) }

        item { SectionLabel("For You") }
        items(data.feedItems) { feedItem ->
            FeedItemRow(
                item = feedItem,
                onClick = { onFeedItemClick(feedItem) },
            )
        }
    }
}

@Composable
private fun FeedItemDetailPane(
    item: FeedItem,
    onPlayNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .aspectRatio(1f)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.secondaryContainer,
                        )
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = feedItemIcon(item.feedItemType),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(0.4f),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }

        Text(
            text = item.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = item.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(8.dp))

        Button(onClick = onPlayNow, modifier = Modifier.fillMaxWidth(0.7f)) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text("Play Now", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun FeedItemDetailEmpty() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Select an item to see details",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MiniPlayerBar(
    track: MiniTrack?,
    state: PlayerState,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onTap: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = Color(0xFF10C97A)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .shadow(8.dp, RoundedCornerShape(50.dp))
            .clip(RoundedCornerShape(50.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onTap)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.9f),
                            MaterialTheme.colorScheme.surfaceVariant,
                        )
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.MusicNote,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = Color.White,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track?.title ?: "Not playing",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = track?.artist ?: "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        FilledIconButton(
            onClick = onPlayPause,
            modifier = Modifier.size(36.dp),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = accentColor),
        ) {
            Icon(
                imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (state.isPlaying) "Pause" else "Play",
                modifier = Modifier.size(18.dp),
                tint = Color.White,
            )
        }
        IconButton(
            onClick = onNext,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.SkipNext,
                contentDescription = "Skip next",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(32.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Stop playback",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun DiscoverFullPane(
    cards: List<DiscoveryCard>,
    onCardClick: (DiscoveryCard) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Discover",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(cards, key = { it.id }) { card ->
                DiscoveryCardItem(card = card, onClick = { onCardClick(card) })
            }
        }
    }
}

@Composable
private fun HomeHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "S",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "Good evening,",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Sadat",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        IconButton(onClick = {}) {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = "Notifications",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(vertical = 8.dp),
    )
}

@Composable
private fun HomeQuickAccessRow(items: List<QuickAccessItem>) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 0.dp),
    ) {
        items(items, key = { it.id }) { item ->
            FilterChip(
                selected = false,
                onClick = {},
                label = {
                    Text(
                        text = item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = quickAccessIcon(item.category),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
            )
        }
    }
}

@Composable
private fun DiscoveryCardItem(
    card: DiscoveryCard,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.aspectRatio(0.85f),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(card.gradientStartHex),
                                Color(card.gradientEndHex),
                            )
                        )
                    )
            )
            Icon(
                imageVector = Icons.Filled.MusicNote,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.3f),
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.Center),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = card.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            text = discoveryCardBadge(card.cardType),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun HomeFeaturedBanner(banner: FeaturedBanner, onPlayNow: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val accentColor = Color(banner.accentHex)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                accentColor,
                                accentColor.copy(alpha = 0.6f),
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = banner.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = banner.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onPlayNow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = accentColor,
                    ),
                ) {
                    Text(
                        text = banner.ctaLabel,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedItemRow(item: FeedItem, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        headlineContent = {
            Text(
                text = item.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(
                text = item.subtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = feedItemIcon(item.feedItemType),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(24.dp),
                )
            }
        },
        trailingContent = {
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "More options",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

@Composable
private fun TabPlaceholder(label: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "$label — coming soon",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun quickAccessIcon(category: QuickAccessCategory): ImageVector = when (category) {
    QuickAccessCategory.RECENTLY_PLAYED -> Icons.Filled.MusicNote
    QuickAccessCategory.FAVORITE_ARTIST -> Icons.Filled.Favorite
    QuickAccessCategory.GENRE -> Icons.Filled.GraphicEq
    QuickAccessCategory.MOOD -> Icons.Filled.SelfImprovement
}

private fun feedItemIcon(type: FeedItemType): ImageVector = when (type) {
    FeedItemType.TRENDING_SONG -> Icons.Filled.MusicNote
    FeedItemType.ARTIST -> Icons.Filled.Album
    FeedItemType.PODCAST -> Icons.Filled.Podcasts
}

private fun discoveryCardBadge(type: DiscoveryCardType): String = when (type) {
    DiscoveryCardType.RECOMMENDED_ALBUM -> "Album"
    DiscoveryCardType.NEW_RELEASE -> "New Release"
}
