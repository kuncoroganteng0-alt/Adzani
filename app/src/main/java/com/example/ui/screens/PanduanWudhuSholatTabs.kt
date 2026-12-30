package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.WudhuSholatGuides
import com.example.data.model.GuideIllustration
import com.example.data.model.GuideStep
import com.example.notifications.IbadahAudioManager
import com.example.notifications.IbadahAudioState
import com.example.notifications.IbadahAudioTrack
import com.example.ui.components.GuideIllustrationCard
import com.example.ui.components.IbadahAudioIconButton
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

private val WudhuRukunNumbers = setOf(3, 4, 5, 7)

@Composable
internal fun WudhuGuideTab(
    context: Context,
    audioManager: IbadahAudioManager,
    audioState: IbadahAudioState,
    onCopyText: (String, String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    var completedSteps by remember { mutableStateOf(emptySet<Int>()) }
    val steps = WudhuSholatGuides.wudhuSteps
    val progress = if (steps.isEmpty()) 0f else completedSteps.size.toFloat() / steps.size.toFloat()
    val wudhuPlaylist = remember {
        steps.filter { it.arabic.isNotBlank() }.map { step ->
            IbadahAudioTrack(
                id = "wudhu_${step.number}",
                title = step.title,
                rawResId = wudhuAudioRes(step.number),
                ttsArabicText = step.arabic,
                ttsIndonesianText = step.translation.ifBlank { step.description },
            )
        }
    }
    val isWudhuPlaylistActive = audioState.isActive &&
        audioState.isPlaylistMode &&
        audioState.currentTrackId?.startsWith("wudhu_") == true

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = EmeraldPrimary.copy(alpha = 0.12f),
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tata Cara Wudhu Lengkap",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Posisi berdiri menghadap keran • Niat hingga doa setelah wudhu",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Clean Progress & Checklist Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (completedSteps.size == steps.size) {
                                    "Alhamdulillah, seluruh langkah selesai"
                                } else {
                                    "Progres Belajar Wudhu"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                            )
                            Text(
                                text = "${completedSteps.size} dari ${steps.size} langkah ditandai • 4 Rukun, 4 Sunnah",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (completedSteps.isNotEmpty()) {
                            TextButton(
                                onClick = { completedSteps = emptySet() },
                                modifier = Modifier.testTag("wudhu_reset_progress_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Ulang")
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (completedSteps.size == steps.size) GoldAccent else EmeraldPrimary,
                        trackColor = MaterialTheme.colorScheme.surface,
                    )
                }
            }
        }

        // Play All Wudhu Bacaan Button
        item {
            GuidePlayAllBar(
                isPlaying = isWudhuPlaylistActive,
                idleLabel = "Putar Semua Bacaan Wudhu (Basmalah, Niat, Doa)",
                playingLabel = "Hentikan Bacaan Wudhu",
                testTag = "guide_wudhu_play_all_button",
                onClick = {
                    if (isWudhuPlaylistActive) {
                        audioManager.stop()
                    } else {
                        audioManager.startPlaylist(
                            context = context,
                            tracks = wudhuPlaylist,
                            onUnavailable = { onShowMessage("Audio tidak dapat diputar saat ini") },
                        )
                    }
                },
            )
        }

        items(steps, key = { "w_${it.number}" }) { step ->
            val trackId = "wudhu_${step.number}"
            val isDone = step.number in completedSteps
            val isRukun = step.number in WudhuRukunNumbers
            val isTrackActive = audioState.currentTrackId == trackId

            CleanGuideStepCard(
                step = step,
                counterLabel = "Langkah ${step.number} / ${steps.size}",
                statusPill = if (isRukun) "Rukun Wudhu" else "Sunnah",
                isStatusHighlighted = isRukun,
                isCompleted = isDone,
                onToggleCompleted = {
                    completedSteps = if (isDone) completedSteps - step.number else completedSteps + step.number
                },
                isAudioActive = isTrackActive,
                isAudioPlaying = isTrackActive && audioState.isPlaying,
                isAudioPreparing = isTrackActive && audioState.isPreparing,
                onPlayAudio = if (step.arabic.isNotBlank()) {
                    {
                        audioManager.toggleSingle(
                            context,
                            IbadahAudioTrack(
                                id = trackId,
                                title = step.title,
                                rawResId = wudhuAudioRes(step.number),
                                ttsArabicText = step.arabic,
                                ttsIndonesianText = step.translation.ifBlank { step.description },
                            ),
                            onUnavailable = { onShowMessage("Audio tidak dapat diputar saat ini") },
                        )
                    }
                } else null,
                onCopy = if (step.arabic.isNotBlank()) {
                    {
                        onCopyText(
                            "${step.title}\n${step.arabic}\n${step.latin}\n\"${step.translation}\"",
                            "Bacaan ${step.title} disalin",
                        )
                    }
                } else null,
            )
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
internal fun SholatWajibTab(
    context: Context,
    audioManager: IbadahAudioManager,
    audioState: IbadahAudioState,
    onCopyText: (String, String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    var selectedSection by rememberSaveable { mutableStateOf("Semua") }
    val filters = remember { listOf("Semua", "Niat 5 Waktu", "Gerakan & Bacaan") }

    val showIntentions = selectedSection == "Semua" || selectedSection == "Niat 5 Waktu"
    val showMovements = selectedSection == "Semua" || selectedSection == "Gerakan & Bacaan"

    val niatPlaylist = remember {
        WudhuSholatGuides.obligatoryIntentions.map { step ->
            IbadahAudioTrack(
                id = "niat_wajib_${step.number}",
                title = step.title,
                rawResId = niatWajibAudioRes(step.number),
                ttsArabicText = step.arabic,
                ttsIndonesianText = step.translation,
            )
        }
    }
    val movementPlaylist = remember {
        WudhuSholatGuides.sholatMovements.map { step ->
            IbadahAudioTrack(
                id = "sholat_move_${step.number}",
                title = step.title,
                rawResId = sholatMoveAudioRes(step.number),
                ttsArabicText = step.arabic,
                ttsIndonesianText = step.translation.ifBlank { step.description },
            )
        }
    }
    val activeTracks = when (selectedSection) {
        "Niat 5 Waktu" -> niatPlaylist
        "Gerakan & Bacaan" -> movementPlaylist
        else -> niatPlaylist + movementPlaylist
    }
    val isSholatPlaylistActive = audioState.isActive &&
        audioState.isPlaylistMode &&
        (audioState.currentTrackId?.startsWith("niat_wajib_") == true ||
            audioState.currentTrackId?.startsWith("sholat_move_") == true)

    val rakaatSummary = remember {
        listOf(
            "Subuh" to "2 Rakaat",
            "Dzuhur" to "4 Rakaat",
            "Ashar" to "4 Rakaat",
            "Maghrib" to "3 Rakaat",
            "Isya" to "4 Rakaat",
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = EmeraldPrimary.copy(alpha = 0.12f),
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Mosque,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Panduan Sholat Fardhu",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Niat 5 waktu & urutan gerakan sholat lengkap dengan bacaan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Compact 5-Waktu Rakaat Summary Strip
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(rakaatSummary) { (name, rakaat) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.36f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                            )
                            Text(
                                text = rakaat,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Section Filter Chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(filters) { filter ->
                    val selected = selectedSection == filter
                    val countLabel = when (filter) {
                        "Niat 5 Waktu" -> " (5)"
                        "Gerakan & Bacaan" -> " (8)"
                        else -> " (13)"
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { selectedSection = filter },
                        label = {
                            Text(
                                text = "$filter$countLabel",
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("guide_wajib_filter_${filter.lowercase().replace(" ", "_").replace("&", "dan")}"),
                    )
                }
            }
        }

        // Play All CTA Bar
        item {
            GuidePlayAllBar(
                isPlaying = isSholatPlaylistActive,
                idleLabel = when (selectedSection) {
                    "Niat 5 Waktu" -> "Putar Semua Niat Sholat 5 Waktu"
                    "Gerakan & Bacaan" -> "Putar Semua Bacaan Gerakan Sholat"
                    else -> "Putar Semua Niat & Bacaan Sholat"
                },
                playingLabel = "Hentikan Putar Berurutan",
                testTag = "guide_wajib_play_all_button",
                onClick = {
                    if (isSholatPlaylistActive) {
                        audioManager.stop()
                    } else {
                        audioManager.startPlaylist(
                            context = context,
                            tracks = activeTracks,
                            onUnavailable = { onShowMessage("Audio tidak dapat diputar saat ini") },
                        )
                    }
                },
            )
        }

        if (showIntentions) {
            item {
                SectionDividerTitle(
                    title = "Niat Sholat Fardhu 5 Waktu",
                    subtitle = "Subuh, Dzuhur, Ashar, Maghrib & Isya",
                )
            }
            items(WudhuSholatGuides.obligatoryIntentions, key = { "n_${it.number}" }) { step ->
                val trackId = "niat_wajib_${step.number}"
                val isTrackActive = audioState.currentTrackId == trackId
                CleanGuideStepCard(
                    step = step,
                    counterLabel = "Niat ${step.number} / 5",
                    statusPill = "Fardhu",
                    isStatusHighlighted = true,
                    isAudioActive = isTrackActive,
                    isAudioPlaying = isTrackActive && audioState.isPlaying,
                    isAudioPreparing = isTrackActive && audioState.isPreparing,
                    onPlayAudio = {
                        audioManager.toggleSingle(
                            context,
                            IbadahAudioTrack(
                                id = trackId,
                                title = step.title,
                                rawResId = niatWajibAudioRes(step.number),
                                ttsArabicText = step.arabic,
                                ttsIndonesianText = step.translation,
                            ),
                            onUnavailable = { onShowMessage("Audio tidak dapat diputar saat ini") },
                        )
                    },
                    onCopy = {
                        onCopyText(
                            "${step.title}\n${step.arabic}\n${step.latin}\n\"${step.translation}\"",
                            "Niat ${step.title} disalin",
                        )
                    },
                )
            }
        }

        if (showMovements) {
            item {
                if (showIntentions) Spacer(Modifier.height(4.dp))
                SectionDividerTitle(
                    title = "Urutan Gerakan & Bacaan Sholat",
                    subtitle = "Dari takbiratul ihram hingga salam dengan tuma'ninah",
                )
            }
            items(WudhuSholatGuides.sholatMovements, key = { "m_${it.number}" }) { step ->
                val trackId = "sholat_move_${step.number}"
                val isTrackActive = audioState.currentTrackId == trackId
                CleanGuideStepCard(
                    step = step,
                    counterLabel = "Gerakan ${step.number} / 8",
                    statusPill = "Rukun Sholat",
                    isStatusHighlighted = true,
                    isAudioActive = isTrackActive,
                    isAudioPlaying = isTrackActive && audioState.isPlaying,
                    isAudioPreparing = isTrackActive && audioState.isPreparing,
                    onPlayAudio = if (step.arabic.isNotBlank()) {
                        {
                            audioManager.toggleSingle(
                                context,
                                IbadahAudioTrack(
                                    id = trackId,
                                    title = step.title,
                                    rawResId = sholatMoveAudioRes(step.number),
                                    ttsArabicText = step.arabic,
                                    ttsIndonesianText = step.translation.ifBlank { step.description },
                                ),
                                onUnavailable = { onShowMessage("Audio tidak dapat diputar saat ini") },
                            )
                        }
                    } else null,
                    onCopy = if (step.arabic.isNotBlank()) {
                        {
                            onCopyText(
                                "${step.title}\n${step.arabic}\n${step.latin}\n\"${step.translation}\"",
                                "Bacaan ${step.title} disalin",
                            )
                        }
                    } else null,
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun SectionDividerTitle(
    title: String,
    subtitle: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(4.dp))
        HorizontalDivider(color = GoldAccent.copy(alpha = 0.30f))
    }
}

@Composable
private fun GuidePlayAllBar(
    isPlaying: Boolean,
    idleLabel: String,
    playingLabel: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isPlaying) GoldAccent else EmeraldPrimary,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = if (isPlaying) EmeraldMidnight else Color.White,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isPlaying) playingLabel else idleLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (isPlaying) EmeraldMidnight else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CleanGuideStepCard(
    step: GuideStep,
    counterLabel: String,
    statusPill: String,
    isStatusHighlighted: Boolean,
    isCompleted: Boolean = false,
    onToggleCompleted: (() -> Unit)? = null,
    isAudioActive: Boolean = false,
    isAudioPlaying: Boolean = false,
    isAudioPreparing: Boolean = false,
    onPlayAudio: (() -> Unit)? = null,
    onCopy: (() -> Unit)? = null,
) {
    val borderColor = when {
        isAudioActive -> GoldAccent
        isCompleted -> EmeraldPrimary.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = when {
            isAudioActive -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f)
            isCompleted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.16f)
            else -> MaterialTheme.colorScheme.surface
        },
        tonalElevation = if (isAudioActive) 2.dp else 0.5.dp,
        border = BorderStroke(
            width = if (isAudioActive || isCompleted) 1.4.dp else 1.dp,
            color = borderColor,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (isCompleted) GoldAccent else EmeraldPrimary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = step.number.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) EmeraldMidnight else Color.White,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = counterLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isStatusHighlighted) {
                                EmeraldPrimary.copy(alpha = 0.12f)
                            } else {
                                GoldAccent.copy(alpha = 0.18f)
                            },
                        ) {
                            Text(
                                text = statusPill,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isStatusHighlighted) EmeraldPrimary else EmeraldMidnight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                if (onToggleCompleted != null) {
                    IconButton(
                        onClick = onToggleCompleted,
                        modifier = Modifier.testTag("wudhu_check_${step.number}"),
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.CheckCircleOutline,
                            contentDescription = if (isCompleted) "Batalkan selesai" else "Tandai selesai",
                            tint = if (isCompleted) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            if (step.illustration != GuideIllustration.NONE) {
                GuideIllustrationCard(
                    illustration = step.illustration,
                    caption = step.illustrationCaption,
                )
            }

            Text(
                text = step.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (step.arabic.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Bacaan",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                            if (onPlayAudio != null) {
                                IbadahAudioIconButton(
                                    isActive = isAudioActive,
                                    isPlaying = isAudioPlaying,
                                    isPreparing = isAudioPreparing,
                                    contentDescription = "Putar audio ${step.title}",
                                    onClick = onPlayAudio,
                                    testTag = "play_guide_${step.number}_${step.title.take(8)}",
                                )
                            }
                            if (onCopy != null) {
                                IconButton(onClick = onCopy) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = stringResource(R.string.cd_copy),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                        Column(
                            modifier = Modifier.padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = step.arabic,
                                fontFamily = AmiriArabic,
                                fontSize = 23.sp,
                                lineHeight = 38.sp,
                                textAlign = TextAlign.End,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (step.latin.isNotBlank()) {
                                Text(
                                    text = step.latin,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            if (step.translation.isNotBlank()) {
                                Text(
                                    text = "\"${step.translation}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun wudhuAudioRes(stepNumber: Int): Int? = when (stepNumber) {
    1 -> R.raw.guide_wudhu_basmalah
    3 -> R.raw.guide_wudhu_niat
    8 -> R.raw.guide_wudhu_doa
    else -> null
}

private fun niatWajibAudioRes(stepNumber: Int): Int? = when (stepNumber) {
    1 -> R.raw.guide_niat_subuh
    2 -> R.raw.guide_niat_dzuhur
    3 -> R.raw.guide_niat_ashar
    4 -> R.raw.guide_niat_maghrib
    5 -> R.raw.guide_niat_isya
    else -> null
}

private fun sholatMoveAudioRes(stepNumber: Int): Int? = when (stepNumber) {
    1 -> R.raw.guide_sholat_takbir
    2 -> R.raw.guide_sholat_fatihah
    3 -> R.raw.guide_sholat_ruku
    4 -> R.raw.guide_sholat_itidal
    5 -> R.raw.guide_sholat_sujud
    6 -> R.raw.guide_sholat_duduk
    7 -> R.raw.guide_sholat_tasyahud
    8 -> R.raw.guide_sholat_salam
    else -> null
}
