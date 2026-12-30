package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.notifications.IbadahAudioState
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight

@Composable
fun IbadahAudioIconButton(
    isActive: Boolean,
    isPlaying: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
    isPreparing: Boolean = false,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (isActive) GoldAccent else MaterialTheme.colorScheme.primaryContainer
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isPreparing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = EmeraldMidnight,
                )
            } else {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = contentDescription,
                    tint = if (isActive) EmeraldMidnight else EmeraldPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun IbadahAudioMiniChip(
    isActive: Boolean,
    isPlaying: Boolean,
    playLabel: String = "Putar Audio",
    stopLabel: String = "Hentikan",
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    isPreparing: Boolean = false,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (isActive) GoldAccent else MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) GoldAccent else EmeraldPrimary.copy(alpha = 0.25f),
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (isPreparing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = EmeraldMidnight,
                )
            } else {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = if (isActive) EmeraldMidnight else EmeraldPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = when {
                    isPreparing -> "Menyiapkan..."
                    isPlaying -> stopLabel
                    else -> playLabel
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (isActive) EmeraldMidnight else EmeraldPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun IbadahAudioPlayerBar(
    audioState: IbadahAudioState,
    subtitleFallback: String,
    onTogglePauseResume: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(visible = audioState.isActive, modifier = modifier) {
        Surface(
            color = EmeraldMidnight,
            tonalElevation = 10.dp,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(GoldAccent.copy(alpha = 0.7f)),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (audioState.isPreparing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = GoldLight,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = audioState.currentTitle ?: "Audio Ibadah",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = when {
                                    audioState.isPreparing -> "Menyiapkan suara..."
                                    audioState.isPlaylistMode ->
                                        "Putar berurutan ${audioState.currentIndex + 1}/${audioState.totalTracks}"
                                    audioState.isTtsPlayback -> "Pembacaan Suara • $subtitleFallback"
                                    else -> subtitleFallback
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (audioState.isPlaylistMode) {
                            IconButton(
                                onClick = onPrevious,
                                modifier = Modifier.testTag("ibadah_audio_prev"),
                            ) {
                                Icon(Icons.Default.SkipPrevious, contentDescription = "Sebelumnya", tint = Color.White)
                            }
                        }
                        if (!audioState.isTtsPlayback && !audioState.isPreparing) {
                            IconButton(
                                onClick = onTogglePauseResume,
                                modifier = Modifier.testTag("ibadah_audio_pause"),
                            ) {
                                Icon(
                                    imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (audioState.isPlaying) "Jeda" else "Putar",
                                    tint = GoldLight,
                                )
                            }
                        }
                        if (audioState.isPlaylistMode) {
                            IconButton(
                                onClick = onNext,
                                modifier = Modifier.testTag("ibadah_audio_next"),
                            ) {
                                Icon(Icons.Default.SkipNext, contentDescription = "Berikutnya", tint = Color.White)
                            }
                        }
                        IconButton(
                            onClick = onStop,
                            modifier = Modifier.testTag("ibadah_audio_stop"),
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = "Hentikan", tint = Color(0xFFFF8A80))
                        }
                    }
                }
            }
        }
    }
}
