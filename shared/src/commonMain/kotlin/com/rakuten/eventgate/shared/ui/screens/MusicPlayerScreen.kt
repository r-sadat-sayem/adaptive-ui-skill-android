@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.rakuten.eventgate.shared.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Expand
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rakuten.eventgate.shared.ui.components.ArtworkCard
import com.rakuten.eventgate.shared.ui.components.PlayerMetaRow
import com.rakuten.eventgate.shared.ui.components.PlayerProgressSection
import com.rakuten.eventgate.shared.ui.components.PlayerTransportControls
import com.rakuten.eventgate.shared.ui.components.PlaylistPanel
import kotlinx.coroutines.launch

private val TabletBreakpoint = 700.dp
private val MobileSheetPeekHeight = 92.dp

data class MusicQueueItem(
    val title: String,
    val artist: String,
    val durationLabel: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicPlayerScreen(
    title: String,
    artist: String,
    artworkUrl: String,
    isLiked: Boolean,
    isPlaying: Boolean,
    progress: Float,
    elapsedLabel: String,
    totalLabel: String,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    isDarkMode: Boolean,
    playlist: List<MusicQueueItem>,
    currentTrackIndex: Int,
    currentTrackProgress: Float,
    onTrackSelected: (Int) -> Unit,
    onThemeToggle: () -> Unit,
    onBack: () -> Unit,
    onMore: () -> Unit,
    onLikeToggle: () -> Unit,
    onSeek: (Float) -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onShuffleToggle: () -> Unit,
    onRepeatToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Now Playing") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onThemeToggle, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = if (isDarkMode) "Enable light mode" else "Enable dark mode",
                        )
                    }
                    IconButton(onClick = onMore, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "More",
                        )
                    }
                },
            )
        },
    ) { contentPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(16.dp),
        ) {
            if (maxWidth >= TabletBreakpoint) {
                TabletPlayerContent(
                    title = title,
                    artist = artist,
                    artworkUrl = artworkUrl,
                    isLiked = isLiked,
                    isPlaying = isPlaying,
                    progress = progress,
                    elapsedLabel = elapsedLabel,
                    totalLabel = totalLabel,
                    isShuffleEnabled = isShuffleEnabled,
                    isRepeatEnabled = isRepeatEnabled,
                    playlist = playlist,
                    currentTrackIndex = currentTrackIndex,
                    currentTrackProgress = currentTrackProgress,
                    onTrackSelected = onTrackSelected,
                    onLikeToggle = onLikeToggle,
                    onSeek = onSeek,
                    onPlayPause = onPlayPause,
                    onPrevious = onPrevious,
                    onNext = onNext,
                    onShuffleToggle = onShuffleToggle,
                    onRepeatToggle = onRepeatToggle,
                )
            } else {
                MobilePlayerContent(
                    title = title,
                    artist = artist,
                    artworkUrl = artworkUrl,
                    isLiked = isLiked,
                    isPlaying = isPlaying,
                    progress = progress,
                    elapsedLabel = elapsedLabel,
                    totalLabel = totalLabel,
                    isShuffleEnabled = isShuffleEnabled,
                    isRepeatEnabled = isRepeatEnabled,
                    playlist = playlist,
                    currentTrackIndex = currentTrackIndex,
                    currentTrackProgress = currentTrackProgress,
                    onTrackSelected = onTrackSelected,
                    onLikeToggle = onLikeToggle,
                    onSeek = onSeek,
                    onPlayPause = onPlayPause,
                    onPrevious = onPrevious,
                    onNext = onNext,
                    onShuffleToggle = onShuffleToggle,
                    onRepeatToggle = onRepeatToggle,
                )
            }
        }
    }
}

@Composable
private fun MobilePlayerContent(
    title: String,
    artist: String,
    artworkUrl: String,
    isLiked: Boolean,
    isPlaying: Boolean,
    progress: Float,
    elapsedLabel: String,
    totalLabel: String,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    playlist: List<MusicQueueItem>,
    currentTrackIndex: Int,
    currentTrackProgress: Float,
    onTrackSelected: (Int) -> Unit,
    onLikeToggle: () -> Unit,
    onSeek: (Float) -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onShuffleToggle: () -> Unit,
    onRepeatToggle: () -> Unit,
) {
    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        skipHiddenState = true,
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)
    val scope = rememberCoroutineScope()

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = MobileSheetPeekHeight,
        sheetDragHandle = { BottomSheetDefaults.DragHandle() },
        sheetContent = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                PlaylistPanel(
                    tracks = playlist,
                    currentTrackIndex = currentTrackIndex,
                    isPlaying = isPlaying,
                    currentTrackProgress = currentTrackProgress,
                    onTrackSelected = onTrackSelected,
                    constrainListHeight = true,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(bottom = MobileSheetPeekHeight + 12.dp),
            verticalArrangement = Arrangement.Top,
        ) {
            ArtworkCard(
                artworkUrl = artworkUrl,
                isPlaying = isPlaying,
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.height(20.dp))

            PlayerMetaRow(
                title = title,
                artist = artist,
                isLiked = isLiked,
                onLikeToggle = onLikeToggle,
            )
            Spacer(modifier = Modifier.height(16.dp))

            PlayerProgressSection(
                progress = progress,
                onSeek = onSeek,
                elapsedLabel = elapsedLabel,
                totalLabel = totalLabel,
            )
            Spacer(modifier = Modifier.height(24.dp))

            PlayerTransportControls(
                isPlaying = isPlaying,
                isShuffleEnabled = isShuffleEnabled,
                isRepeatEnabled = isRepeatEnabled,
                onPlayPause = onPlayPause,
                onPrevious = onPrevious,
                onNext = onNext,
                onShuffleToggle = onShuffleToggle,
                onRepeatToggle = onRepeatToggle,
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TabletPlayerContent(
    title: String,
    artist: String,
    artworkUrl: String,
    isLiked: Boolean,
    isPlaying: Boolean,
    progress: Float,
    elapsedLabel: String,
    totalLabel: String,
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    playlist: List<MusicQueueItem>,
    currentTrackIndex: Int,
    currentTrackProgress: Float,
    onTrackSelected: (Int) -> Unit,
    onLikeToggle: () -> Unit,
    onSeek: (Float) -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onShuffleToggle: () -> Unit,
    onRepeatToggle: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight(),
        ) {
            PlaylistPanel(
                tracks = playlist,
                currentTrackIndex = currentTrackIndex,
                isPlaying = isPlaying,
                currentTrackProgress = currentTrackProgress,
                onTrackSelected = onTrackSelected,
                constrainListHeight = false,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
        ) {
            ArtworkCard(
                artworkUrl = artworkUrl,
                isPlaying = isPlaying,
            )
            Spacer(modifier = Modifier.height(16.dp))

            PlayerMetaRow(
                title = title,
                artist = artist,
                isLiked = isLiked,
                onLikeToggle = onLikeToggle,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Playback",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(16.dp))

            PlayerProgressSection(
                progress = progress,
                onSeek = onSeek,
                elapsedLabel = elapsedLabel,
                totalLabel = totalLabel,
            )
            Spacer(modifier = Modifier.height(28.dp))

            PlayerTransportControls(
                isPlaying = isPlaying,
                isShuffleEnabled = isShuffleEnabled,
                isRepeatEnabled = isRepeatEnabled,
                onPlayPause = onPlayPause,
                onPrevious = onPrevious,
                onNext = onNext,
                onShuffleToggle = onShuffleToggle,
                onRepeatToggle = onRepeatToggle,
            )
        }
    }
}
