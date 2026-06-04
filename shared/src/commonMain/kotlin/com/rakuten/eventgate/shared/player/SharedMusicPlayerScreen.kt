package com.rakuten.eventgate.shared.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
import coil3.compose.AsyncImage
import com.rakuten.eventgate.shared.ui.screens.MusicQueueItem
import com.rakuten.eventgate.shared.ui.screens.MusicPlayerScreen
import com.rakuten.eventgate.shared.ui.theme.EventGateTheme
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class Track(
    val title: String,
    val artist: String,
    val durationSec: Int,
    val artworkUrl: String,
)

private data class PlayerPalette(
    val background: Color,
    val panel: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val mutedControl: Color,
    val mutedTrack: Color,
)

private val demoPlaylist = listOf(
    Track(
        title = "City Lights",
        artist = "Eventgate Beats",
        durationSec = 92,
        artworkUrl = "https://picsum.photos/600?random=21",
    ),
    Track(
        title = "Midnight Drive",
        artist = "Revamp Studio",
        durationSec = 110,
        artworkUrl = "https://picsum.photos/600?random=22",
    ),
    Track(
        title = "Neon Rain",
        artist = "Adaptive Audio",
        durationSec = 84,
        artworkUrl = "https://picsum.photos/600?random=23",
    ),
)

private fun resolveTrackIndex(current: Int, direction: Int, size: Int): Int =
    (current + direction + size) % size

private fun resolveNextTrackIndex(current: Int, size: Int, isShuffleEnabled: Boolean): Int {
    if (!isShuffleEnabled || size <= 1) return resolveTrackIndex(current, 1, size)

    var next = current
    while (next == current) {
        next = Random.nextInt(size)
    }
    return next
}

private fun formatDuration(sec: Int): String {
    val safe = if (sec < 0) 0 else sec
    return "${safe / 60}:${(safe % 60).toString().padStart(2, '0')}"
}

@Composable
fun SharedMusicPlayerScreen(
    modifier: Modifier = Modifier,
    isWear: Boolean,
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var isLiked by remember { mutableStateOf(false) }
    var isShuffleEnabled by remember { mutableStateOf(false) }
    var isRepeatEnabled by remember { mutableStateOf(false) }
    var darkModeOverride by remember { mutableStateOf<Boolean?>(null) }
    val systemDarkMode = isSystemInDarkTheme()

    val activeTrack = demoPlaylist.getOrNull(currentIndex)
    val queueItems = remember {
        demoPlaylist.map { track ->
            MusicQueueItem(
                title = track.title,
                artist = track.artist,
                durationLabel = formatDuration(track.durationSec),
            )
        }
    }
    val progress = if (activeTrack != null) {
        (elapsedSec.toFloat() / activeTrack.durationSec).coerceIn(0f, 1f)
    } else {
        0f
    }

    LaunchedEffect(isPlaying, currentIndex, activeTrack, isRepeatEnabled) {
        if (!isPlaying || activeTrack == null) return@LaunchedEffect
        while (isPlaying) {
            delay(1000)
            if (elapsedSec >= activeTrack.durationSec) {
                if (isRepeatEnabled) {
                    elapsedSec = 0
                } else {
                    currentIndex = resolveNextTrackIndex(
                        current = currentIndex,
                        size = demoPlaylist.size,
                        isShuffleEnabled = isShuffleEnabled,
                    )
                    elapsedSec = 0
                }
            } else {
                elapsedSec += 1
            }
        }
    }

    val effectiveDarkMode = darkModeOverride ?: systemDarkMode
    EventGateTheme(darkTheme = effectiveDarkMode) {
        if (isWear) {
            val colors = MaterialTheme.colorScheme
            val wearPalette = remember(colors) {
                PlayerPalette(
                    background = colors.surface,
                    panel = colors.surface,
                    textPrimary = colors.onSurface,
                    textSecondary = colors.onSurfaceVariant,
                    accent = colors.primary,
                    mutedControl = colors.outline.copy(alpha = 0.42f),
                    mutedTrack = colors.outline.copy(alpha = 0.28f),
                )
            }

            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(wearPalette.background),
            ) {
                WearPlayerLayout(
                    palette = wearPalette,
                    track = activeTrack,
                    progress = progress,
                    isPlaying = isPlaying,
                    onPlayPause = { isPlaying = !isPlaying },
                    onPrev = {
                        currentIndex = resolveTrackIndex(currentIndex, -1, demoPlaylist.size)
                        elapsedSec = 0
                    },
                    onNext = {
                        currentIndex = resolveTrackIndex(currentIndex, 1, demoPlaylist.size)
                        elapsedSec = 0
                    },
                )
            }
        } else {
            MusicPlayerScreen(
                title = activeTrack?.title ?: "No Track Loaded",
                artist = activeTrack?.artist ?: "Add music to start playback.",
                artworkUrl = activeTrack?.artworkUrl.orEmpty(),
                isLiked = isLiked,
                isPlaying = isPlaying,
                progress = progress,
                elapsedLabel = formatDuration(elapsedSec),
                totalLabel = formatDuration(activeTrack?.durationSec ?: 0),
                isShuffleEnabled = isShuffleEnabled,
                isRepeatEnabled = isRepeatEnabled,
                isDarkMode = effectiveDarkMode,
                playlist = queueItems,
                currentTrackIndex = currentIndex,
                currentTrackProgress = progress,
                onTrackSelected = { selectedIndex ->
                    currentIndex = selectedIndex
                    elapsedSec = 0
                    isPlaying = true
                },
                onThemeToggle = {
                    darkModeOverride = !(darkModeOverride ?: systemDarkMode)
                },
                onBack = {},
                onMore = {},
                onLikeToggle = { isLiked = !isLiked },
                onSeek = { ratio ->
                    val duration = activeTrack?.durationSec ?: 0
                    elapsedSec = (duration * ratio).toInt().coerceIn(0, duration)
                },
                onPlayPause = { isPlaying = !isPlaying },
                onPrevious = {
                    currentIndex = resolveTrackIndex(currentIndex, -1, demoPlaylist.size)
                    elapsedSec = 0
                },
                onNext = {
                    currentIndex = resolveNextTrackIndex(
                        current = currentIndex,
                        size = demoPlaylist.size,
                        isShuffleEnabled = isShuffleEnabled,
                    )
                    elapsedSec = 0
                },
                onShuffleToggle = { isShuffleEnabled = !isShuffleEnabled },
                onRepeatToggle = { isRepeatEnabled = !isRepeatEnabled },
                modifier = modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun WearPlayerLayout(
    palette: PlayerPalette,
    track: Track?,
    progress: Float,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(palette.background),
    ) {
        val minSide = if (maxWidth < maxHeight) maxWidth else maxHeight
        val compact = minSide <= 220.dp
        val ringInset = if (compact) 8.dp else 6.dp
        val artSize = when {
            minSide <= 192.dp -> minSide * 0.24f
            minSide <= 220.dp -> minSide * 0.28f
            else -> minSide * 0.32f
        }
        val sideControlSize = if (compact) 36.dp else 44.dp
        val primaryControlSize = if (compact) 50.dp else 60.dp
        val textGap = if (compact) 4.dp else 6.dp

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            palette.accent.copy(alpha = 0.18f),
                            palette.background,
                        )
                    )
                )
        )

        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxSize()
                .padding(ringInset),
            color = palette.accent,
            trackColor = palette.mutedTrack,
            strokeWidth = if (compact) 4.dp else 5.dp,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = (ringInset + (if (compact) 4.dp else 5.dp) + 10.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(textGap, Alignment.CenterVertically),
        ) {
            WearAlbumArt(
                size = artSize,
                palette = palette,
                artworkUrl = track?.artworkUrl.orEmpty(),
                isPlaying = isPlaying,
            )

            Text(
                text = track?.title ?: "No Track",
                color = palette.textPrimary,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = if (compact) 11.sp else 13.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = track?.artist ?: "Playback unavailable",
                color = palette.textSecondary,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = if (compact) 9.sp else 11.sp,
                    fontWeight = FontWeight.Normal,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                WearNavControl(size = sideControlSize, palette = palette, onClick = onPrev, isPrev = true)
                WearPrimaryControl(
                    isPlaying = isPlaying,
                    palette = palette,
                    onClick = onPlayPause,
                    size = primaryControlSize,
                )
                WearNavControl(size = sideControlSize, palette = palette, onClick = onNext, isPrev = false)
            }
        }
    }
}

@Composable
private fun WearAlbumArt(
    size: Dp,
    palette: PlayerPalette,
    artworkUrl: String,
    isPlaying: Boolean,
) {
    val discRotation = remember { Animatable(0f) }

    LaunchedEffect(isPlaying) {
        if (!isPlaying) {
            discRotation.stop()
            return@LaunchedEffect
        }
        while (true) {
            discRotation.animateTo(
                targetValue = discRotation.value + 360f,
                animationSpec = tween(durationMillis = 4500, easing = LinearEasing),
            )
        }
    }

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                shape = CircleShape
                clip = false
            }
            .rotate(discRotation.value % 360f)
            .clip(CircleShape)
            .background(palette.mutedControl.copy(alpha = 0.55f))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = 0.45f),
                        palette.panel,
                        palette.mutedControl,
                    )
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = artworkUrl,
            contentDescription = "Wear track artwork",
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop,
        )

        Box(
            modifier = Modifier
                .fillMaxSize(0.28f)
                .clip(CircleShape)
                .background(palette.panel.copy(alpha = 0.95f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.MusicNote,
                contentDescription = "App icon",
                modifier = Modifier.fillMaxSize(0.7f),
                tint = palette.accent,
            )
        }
    }
}

@Composable
private fun WearPrimaryControl(
    isPlaying: Boolean,
    palette: PlayerPalette,
    onClick: () -> Unit,
    size: Dp,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                shape = CircleShape
                clip = true
            },
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = palette.accent,
            contentColor = Color.White,
        ),
    ) {
        AnimatedContent(
            targetState = isPlaying,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(180)) },
            label = "WearPlayPauseIcon",
        ) { playing ->
            Icon(
                imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (playing) "Pause" else "Play",
                modifier = Modifier.size(size * 0.48f),
            )
        }
    }
}

@Composable
private fun WearNavControl(
    size: Dp,
    palette: PlayerPalette,
    onClick: () -> Unit,
    isPrev: Boolean,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                shape = CircleShape
                clip = true
            },
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = palette.mutedControl,
            contentColor = palette.textPrimary,
        ),
    ) {
        Icon(
            imageVector = if (isPrev) Icons.Filled.SkipPrevious else Icons.Filled.SkipNext,
            contentDescription = if (isPrev) "Previous" else "Next",
            modifier = Modifier.size(size * 0.5f),
        )
    }
}
