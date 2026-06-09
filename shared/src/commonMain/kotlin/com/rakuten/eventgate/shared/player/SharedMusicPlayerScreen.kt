package com.rakuten.eventgate.shared.player

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Track(
    val title: String,
    val artist: String,
    val durationSec: Int,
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
    Track(title = "City Lights", artist = "Eventgate Beats", durationSec = 92),
    Track(title = "Midnight Drive", artist = "Revamp Studio", durationSec = 110),
    Track(title = "Neon Rain", artist = "Adaptive Audio", durationSec = 84),
)

private val TabletBreakpoint = 700.dp

private fun resolveTrackIndex(current: Int, direction: Int, size: Int): Int =
    (current + direction + size) % size

private fun formatDuration(sec: Int): String {
    val safe = if (sec < 0) 0 else sec
    return "${safe / 60}:${(safe % 60).toString().padStart(2, '0')}"
}

data class PlayerState(
    val currentIndex: Int = 0,
    val elapsedSec: Int = 0,
    val isPlaying: Boolean = false,
    val volume: Float = 0.66f,
)

@Composable
fun SharedMusicPlayerScreen(
    modifier: Modifier = Modifier,
    isWear: Boolean,
    state: PlayerState = PlayerState(),
    darkMode: Boolean = false,
    onDarkModeToggle: () -> Unit = {},
    onPlayPause: () -> Unit = {},
    onSeek: (Float) -> Unit = {},
    onVolume: (Float) -> Unit = {},
    onPrev: () -> Unit = {},
    onNext: () -> Unit = {},
) {
    val palette = remember(darkMode) {
        if (darkMode) {
            PlayerPalette(
                background = Color(0xFF141414),
                panel = Color(0xFF1E1E1E),
                textPrimary = Color(0xFFF5F6F7),
                textSecondary = Color(0xFF9AA1A7),
                accent = Color(0xFF10C97A),
                mutedControl = Color(0xFF3A4045),
                mutedTrack = Color(0xFF2A2E31),
            )
        } else {
            PlayerPalette(
                background = Color(0xFFFFFFFF),
                panel = Color(0xFFF5F6F7),
                textPrimary = Color(0xFF111418),
                textSecondary = Color(0xFF6E747A),
                accent = Color(0xFF10C97A),
                mutedControl = Color(0xFFE0E3E6),
                mutedTrack = Color(0xFFD8DCE0),
            )
        }
    }

    val currentIndex = state.currentIndex
    val elapsedSec = state.elapsedSec
    val isPlaying = state.isPlaying
    val volume = state.volume
    val activeTrack = demoPlaylist.getOrNull(currentIndex)
    val progress = if (activeTrack != null) {
        (elapsedSec.toFloat() / activeTrack.durationSec).coerceIn(0f, 1f)
    } else 0f

    MaterialTheme {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(palette.background)
                .padding(if (isWear) 0.dp else 16.dp)
        ) {
        if (isWear) {
            WearPlayerLayout(
                palette = palette,
                track = activeTrack,
                progress = progress,
                isPlaying = isPlaying,
                onPlayPause = onPlayPause,
                onPrev = onPrev,
                onNext = onNext,
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isTablet = maxWidth >= TabletBreakpoint
                if (isTablet) {
                    TabletPlayerLayout(
                        palette = palette,
                        darkMode = darkMode,
                        track = activeTrack,
                        elapsedSec = elapsedSec,
                        progress = progress,
                        volume = volume,
                        isPlaying = isPlaying,
                        onModeToggle = onDarkModeToggle,
                        onSeek = onSeek,
                        onVolume = onVolume,
                        onPlayPause = onPlayPause,
                        onPrev = onPrev,
                        onNext = onNext,
                    )
                } else {
                    MobilePlayerLayout(
                        palette = palette,
                        darkMode = darkMode,
                        track = activeTrack,
                        elapsedSec = elapsedSec,
                        progress = progress,
                        volume = volume,
                        isPlaying = isPlaying,
                        onModeToggle = onDarkModeToggle,
                        onSeek = onSeek,
                        onVolume = onVolume,
                        onPlayPause = onPlayPause,
                        onPrev = onPrev,
                        onNext = onNext,
                    )
                }
            }
        }
    }
    }
}

// ── Mobile ───────────────────────────────────────────────────────────────────

@Composable
private fun MobilePlayerLayout(
    palette: PlayerPalette,
    darkMode: Boolean,
    track: Track?,
    elapsedSec: Int,
    progress: Float,
    volume: Float,
    isPlaying: Boolean,
    onModeToggle: () -> Unit,
    onSeek: (Float) -> Unit,
    onVolume: (Float) -> Unit,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    val bodyStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        color = palette.textSecondary,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(palette.panel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onModeToggle) {
                Text(
                    text = if (darkMode) "Dark Mode" else "Light Mode",
                    color = palette.accent,
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }

        MobileAlbumArt(palette = palette)
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = track?.title ?: "No Track Loaded",
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = track?.artist ?: "Add music to start playback.",
            style = bodyStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(16.dp))
        Slider(
            value = if (track != null) elapsedSec.toFloat() else 0f,
            onValueChange = onSeek,
            valueRange = 0f..(track?.durationSec?.toFloat() ?: 1f),
            enabled = track != null,
            colors = SliderDefaults.colors(
                thumbColor = palette.accent,
                activeTrackColor = palette.accent,
                inactiveTrackColor = palette.mutedTrack,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatDuration(elapsedSec), style = bodyStyle)
            Text(formatDuration(track?.durationSec ?: 0), style = bodyStyle)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Volume", style = bodyStyle.copy(color = palette.textPrimary))
        Slider(
            value = volume,
            onValueChange = onVolume,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = palette.accent,
                activeTrackColor = palette.accent,
                inactiveTrackColor = palette.mutedTrack,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MobileNavControl(size = 62.dp, palette = palette, onClick = onPrev, isPrev = true)
            MobilePrimaryControl(isPlaying = isPlaying, palette = palette, onClick = onPlayPause, size = 90.dp)
            MobileNavControl(size = 62.dp, palette = palette, onClick = onNext, isPrev = false)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.background.copy(alpha = if (darkMode) 0.34f else 0.95f))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "MP3 • 193 kb/s • 44.1 kHz",
                style = bodyStyle.copy(fontSize = 12.sp),
                color = palette.textSecondary,
            )
            Text("•••", style = bodyStyle.copy(color = palette.textPrimary))
        }
    }
}

@Composable
private fun TabletPlayerLayout(
    palette: PlayerPalette,
    darkMode: Boolean,
    track: Track?,
    elapsedSec: Int,
    progress: Float,
    volume: Float,
    isPlaying: Boolean,
    onModeToggle: () -> Unit,
    onSeek: (Float) -> Unit,
    onVolume: (Float) -> Unit,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    val bodyStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
        color = palette.textSecondary,
    )

    Row(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(32.dp))
            .background(palette.panel)
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(28.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(0.2f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .shadow(12.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                palette.accent.copy(alpha = 0.95f),
                                palette.panel,
                                palette.mutedControl,
                            )
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = "Album artwork placeholder",
                    modifier = Modifier.fillMaxSize(0.4f),
                    tint = Color.White.copy(alpha = 0.85f),
                )
            }
        }

        Column(
            modifier = Modifier.weight(0.8f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = track?.title ?: "No Track Loaded",
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = track?.artist ?: "Add music to start playback.",
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.Normal,
                    color = palette.textSecondary,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onModeToggle) {
                    Text(
                        text = if (darkMode) "Dark Mode" else "Light Mode",
                        color = palette.accent,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
            }

            Slider(
                value = if (track != null) elapsedSec.toFloat() else 0f,
                onValueChange = onSeek,
                valueRange = 0f..(track?.durationSec?.toFloat() ?: 1f),
                enabled = track != null,
                colors = SliderDefaults.colors(
                    thumbColor = palette.accent,
                    activeTrackColor = palette.accent,
                    inactiveTrackColor = palette.mutedTrack,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatDuration(elapsedSec), style = bodyStyle)
                Text(formatDuration(track?.durationSec ?: 0), style = bodyStyle)
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Volume", style = bodyStyle.copy(color = palette.textPrimary))
            Slider(
                value = volume,
                onValueChange = onVolume,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = palette.accent,
                    activeTrackColor = palette.accent,
                    inactiveTrackColor = palette.mutedTrack,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MobileNavControl(size = 68.dp, palette = palette, onClick = onPrev, isPrev = true)
                MobilePrimaryControl(isPlaying = isPlaying, palette = palette, onClick = onPlayPause, size = 102.dp)
                MobileNavControl(size = 68.dp, palette = palette, onClick = onNext, isPrev = false)
            }

            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.background.copy(alpha = if (darkMode) 0.34f else 0.95f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "MP3 • 193 kb/s • 44.1 kHz",
                    style = bodyStyle.copy(fontSize = 12.sp),
                    color = palette.textSecondary,
                )
                Text("•••", style = bodyStyle.copy(color = palette.textPrimary))
            }
        }
    }
}

@Composable
private fun MobileAlbumArt(palette: PlayerPalette) {
    Box(
        modifier = Modifier
            .fillMaxWidth(0.65f)
            .aspectRatio(1f)
            .shadow(16.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = 0.95f),
                        palette.panel,
                        palette.mutedControl,
                    )
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.MusicNote,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(0.4f),
            tint = Color.White.copy(alpha = 0.85f),
        )
    }
}

@Composable
private fun MobilePrimaryControl(
    isPlaying: Boolean,
    palette: PlayerPalette,
    onClick: () -> Unit,
    size: Dp,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier
            .size(size)
            .shadow(10.dp, CircleShape),
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = palette.accent,
            contentColor = Color.White,
        ),
    ) {
        // AnimatedContent gives Material-spec cross-fade between play and pause icons
        AnimatedContent(
            targetState = isPlaying,
            transitionSpec = {
                fadeIn(tween(200)) togetherWith fadeOut(tween(200))
            },
            label = "PlayPauseIcon",
        ) { playing ->
            Icon(
                imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (playing) "Pause" else "Play",
                modifier = Modifier.size(size * 0.45f),
            )
        }
    }
}

@Composable
private fun MobileNavControl(
    size: Dp,
    palette: PlayerPalette,
    onClick: () -> Unit,
    isPrev: Boolean,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier
            .size(size)
            .shadow(4.dp, CircleShape),
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = palette.mutedControl,
            contentColor = palette.textPrimary,
        ),
    ) {
        Icon(
            imageVector = if (isPrev) Icons.Filled.SkipPrevious
                          else Icons.Filled.SkipNext,
            contentDescription = if (isPrev) "Previous" else "Next",
            modifier = Modifier.size(size * 0.45f),
        )
    }
}

// ── Wear OS ──────────────────────────────────────────────────────────────────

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
            minSide <= 192.dp -> minSide * 0.30f
            minSide <= 220.dp -> minSide * 0.34f
            else -> minSide * 0.38f
        }
        val sideControlSize = if (compact) 36.dp else 44.dp
        val primaryControlSize = if (compact) 50.dp else 60.dp
        val textGap = if (compact) 4.dp else 6.dp

        // Radial glow background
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

        // Fixed column — NO verticalScroll; content is sized to always fit the watch face
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Horizontal inset = ringInset + progress ring width + extra breathing room
                .padding(horizontal = (ringInset + (if (compact) 4.dp else 5.dp) + 10.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(textGap, Alignment.CenterVertically),
        ) {
            WearAlbumArt(size = artSize, palette = palette)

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
private fun WearAlbumArt(size: Dp, palette: PlayerPalette) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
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
        Icon(
            imageVector = Icons.Filled.MusicNote,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(0.45f),
            tint = Color.White.copy(alpha = 0.8f),
        )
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
            .shadow(8.dp, CircleShape),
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
            .shadow(3.dp, CircleShape),
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = palette.mutedControl,
            contentColor = palette.textPrimary,
        ),
    ) {
        Icon(
            imageVector = if (isPrev) Icons.Filled.SkipPrevious
                          else Icons.Filled.SkipNext,
            contentDescription = if (isPrev) "Previous" else "Next",
            modifier = Modifier.size(size * 0.5f),
        )
    }
}
