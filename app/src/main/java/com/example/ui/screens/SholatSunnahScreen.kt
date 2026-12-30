package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.content.SunnahDuaGuides
import com.example.data.model.SunnahGuideItem
import com.example.data.model.SunnahPrayerScheduleItem
import com.example.notifications.IbadahAudioManager
import com.example.notifications.IbadahAudioTrack
import com.example.ui.components.IbadahAudioIconButton
import com.example.ui.components.IbadahAudioPlayerBar
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.viewmodel.PrayerUiState
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class SunnahFilter(val label: String) {
    TODAY("Hari Ini (4)"),
    MUAKKAD("Sunnah Muakkad"),
    ALL("Semua Sunnah (8)"),
}

private data class CombinedSunnahEntry(
    val guide: SunnahGuideItem,
    val liveSchedule: SunnahPrayerScheduleItem?,
    val audioResId: Int,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SholatSunnahScreen(
    uiState: PrayerUiState,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val audioManager = remember { IbadahAudioManager() }
    val audioState by audioManager.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { audioManager.release() }
    }

    BackHandler {
        audioManager.stop()
        onBack()
    }

    val schedule = uiState.todaySchedule
    val localeId = remember { Locale.forLanguageTag("id-ID") }
    val dateFormatted = remember(schedule.date) {
        schedule.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", localeId))
    }

    val liveById = remember(uiState.sunnahItems) {
        uiState.sunnahItems.associateBy { it.id }
    }
    val allEntries = remember(liveById) {
        SunnahDuaGuides.sunnahGuides.map { guide ->
            CombinedSunnahEntry(
                guide = guide,
                liveSchedule = liveById[guide.id],
                audioResId = sunnahAudioRes(guide.id),
            )
        }
    }

    var selectedFilter by remember { mutableStateOf(SunnahFilter.TODAY) }
    var expandedStepsId by remember { mutableStateOf<String?>(null) }

    val visibleEntries = remember(selectedFilter, allEntries) {
        when (selectedFilter) {
            SunnahFilter.TODAY -> allEntries.filter { it.liveSchedule != null }
            SunnahFilter.MUAKKAD -> allEntries.filter { it.guide.hukum.contains("Muakkad", ignoreCase = true) }
            SunnahFilter.ALL -> allEntries
        }
    }
    val activeNowItems = remember(uiState.sunnahItems) {
        uiState.sunnahItems.filter { it.isActiveNow }
    }
    val doaDhuha = remember {
        SunnahDuaGuides.duaList.find { it.id == "doa_dhuha" }
    }

    val playlistTracks = remember(visibleEntries) {
        visibleEntries.map { entry ->
            IbadahAudioTrack(
                id = "sunnah_${entry.guide.id}",
                title = "Niat ${entry.guide.name}",
                rawResId = entry.audioResId,
                ttsArabicText = entry.guide.niatArabic,
                ttsIndonesianText = entry.guide.niatTranslation,
                preferArabicTts = true,
            )
        }
    }
    val isPlaylistPlaying = audioState.isActive && audioState.isPlaylistMode

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.nav_sholat_sunnah),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Jadwal, Niat & Audio • ${uiState.city.name} (${uiState.city.timeZone.label})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            audioManager.stop()
                            onBack()
                        },
                        modifier = Modifier.testTag("sholat_sunnah_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        bottomBar = {
            IbadahAudioPlayerBar(
                audioState = audioState,
                subtitleFallback = "Audio Niat & Doa Sholat Sunnah",
                onTogglePauseResume = audioManager::togglePauseResume,
                onPrevious = audioManager::previousTrack,
                onNext = audioManager::nextTrack,
                onStop = audioManager::stop,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Emerald Hero Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = EmeraldMidnight,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.34f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            val isPreview = LocalInspectionMode.current
                            if (isPreview) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(Brush.horizontalGradient(listOf(EmeraldMidnight, EmeraldPrimary))),
                                )
                            } else {
                                AsyncImage(
                                    model = R.drawable.img_menu_sholawat,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .matchParentSize()
                                        .alpha(0.28f),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                EmeraldMidnight.copy(alpha = 0.94f),
                                                EmeraldPrimary.copy(alpha = 0.72f),
                                            )
                                        )
                                    ),
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color.Transparent, GoldAccent.copy(alpha = 0.8f), Color.Transparent)
                                        )
                                    ),
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dateFormatted,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White.copy(alpha = 0.88f),
                                        )
                                        if (schedule.hijriDate.isNotBlank()) {
                                            Text(
                                                text = schedule.hijriDate,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = GoldLight,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }
                                    Text(
                                        text = "صَلَاةُ السُّنَّةِ",
                                        fontFamily = AmiriArabic,
                                        fontSize = 24.sp,
                                        color = GoldLight,
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (activeNowItems.isNotEmpty()) {
                                        GoldAccent.copy(alpha = 0.22f)
                                    } else {
                                        Color.White.copy(alpha = 0.12f)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (activeNowItems.isNotEmpty()) GoldAccent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.2f),
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = GoldLight,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        val statusText = if (activeNowItems.isNotEmpty()) {
                                            "Sedang berlangsung: ${activeNowItems.joinToString(", ") { it.title }}"
                                        } else {
                                            "Utama hari ini: Tahajud, Dhuha, Rawatib & Witir"
                                        }
                                        Text(
                                            text = statusText,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }

                                Text(
                                    text = "Sempurnakan sholat fardhu dengan amalan sunnah beserta waktu pelaksanaan, bacaan niat, keutamaan, dan audio offline.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.84f),
                                )

                                Button(
                                    onClick = {
                                        if (isPlaylistPlaying) {
                                            audioManager.stop()
                                        } else {
                                            audioManager.startPlaylist(
                                                context = context,
                                                tracks = playlistTracks,
                                                onUnavailable = { onShowMessage("Audio niat belum tersedia saat ini") },
                                            )
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldAccent,
                                        contentColor = EmeraldMidnight,
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("sholat_sunnah_play_all_button"),
                                ) {
                                    Icon(
                                        imageVector = if (isPlaylistPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (isPlaylistPlaying) "Hentikan Putar Berurutan" else "Putar Semua Niat Sholat Sunnah",
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }

                // Filter Chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SunnahFilter.entries, key = { it.name }) { filter ->
                            val selected = selectedFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = { selectedFilter = filter },
                                label = {
                                    Text(
                                        text = filter.label,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sholat_sunnah_filter_${filter.name.lowercase()}"),
                            )
                        }
                    }
                }

                // Sunnah Prayer Cards
                items(visibleEntries, key = { it.guide.id }) { entry ->
                    val guide = entry.guide
                    val live = entry.liveSchedule
                    val isActiveNow = live?.isActiveNow == true
                    val trackId = "sunnah_${guide.id}"
                    val isTrackActive = audioState.currentTrackId == trackId
                    val isTrackPlaying = isTrackActive && audioState.isPlaying
                    val isTrackPreparing = isTrackActive && audioState.isPreparing
                    val isExpanded = expandedStepsId == guide.id

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isActiveNow) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.34f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        tonalElevation = if (isActiveNow) 2.dp else 0.5.dp,
                        border = BorderStroke(
                            width = if (isActiveNow) 1.5.dp else 1.dp,
                            color = if (isActiveNow) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sunnah_card_${guide.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            // Header row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = guide.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                                        ) {
                                            Text(
                                                text = guide.hukum,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                        if (isActiveNow) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = GoldAccent,
                                            ) {
                                                Text(
                                                    text = "Sedang Berlangsung",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = EmeraldMidnight,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = guide.arabicName,
                                    fontFamily = AmiriArabic,
                                    fontSize = 22.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(start = 8.dp),
                                )
                            }

                            // Live Calculated Time Window Pill
                            if (live != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "Waktu Hari Ini: ${live.timeWindow} • ${live.rakaat}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "Waktu: ${guide.time}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium,
                                )
                            }

                            Text(
                                text = "Rakaat: ${guide.rakaat}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium,
                            )

                            Text(
                                text = "Keutamaan: ${guide.keutamaan}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            // Tinted Reading Surface for Niat
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "Bacaan Niat",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = guide.niatArabic,
                                        fontFamily = AmiriArabic,
                                        fontSize = 23.sp,
                                        lineHeight = 38.sp,
                                        textAlign = TextAlign.End,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Text(
                                        text = guide.niatLatin,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = guide.niatTranslation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            // Expandable Tata Cara
                            AnimatedVisibility(visible = isExpanded) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "Ringkasan Tata Cara",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = guide.stepsSummary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            // Action Bar: Audio, Salin, Tata Cara
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                IbadahAudioIconButton(
                                    isActive = isTrackActive,
                                    isPlaying = isTrackPlaying,
                                    isPreparing = isTrackPreparing,
                                    contentDescription = if (isTrackPlaying) "Jeda audio ${guide.name}" else "Putar audio niat ${guide.name}",
                                    onClick = {
                                        audioManager.toggleSingle(
                                            context = context,
                                            track = IbadahAudioTrack(
                                                id = trackId,
                                                title = "Niat ${guide.name}",
                                                rawResId = entry.audioResId,
                                                ttsArabicText = guide.niatArabic,
                                                ttsIndonesianText = guide.niatTranslation,
                                                preferArabicTts = true,
                                            ),
                                            onUnavailable = { onShowMessage("Audio niat ${guide.name} tidak tersedia") },
                                        )
                                    },
                                    testTag = "play_sunnah_${guide.id}",
                                )

                                OutlinedButton(
                                    onClick = {
                                        val copyText = "${guide.name}\n\n${guide.niatArabic}\n${guide.niatLatin}\nArtinya: ${guide.niatTranslation}"
                                        clipboard.setText(AnnotatedString(copyText))
                                        onShowMessage("Niat ${guide.name} disalin")
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("copy_sunnah_${guide.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Salin", style = MaterialTheme.typography.labelLarge)
                                }

                                Spacer(Modifier.weight(1f))

                                OutlinedButton(
                                    onClick = {
                                        expandedStepsId = if (isExpanded) null else guide.id
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("steps_sunnah_${guide.id}"),
                                ) {
                                    Text(
                                        text = if (isExpanded) "Tutup" else "Tata Cara",
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Featured Doa Setelah Sholat Dhuha Card
                if (doaDhuha != null) {
                    item {
                        val duaTrackId = "dua_after_dhuha"
                        val isDuaActive = audioState.currentTrackId == duaTrackId
                        val isDuaPlaying = isDuaActive && audioState.isPlaying
                        val isDuaPreparing = isDuaActive && audioState.isPreparing

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .testTag("featured_doa_dhuha_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = GoldAccent.copy(alpha = 0.22f),
                                        ) {
                                            Text(
                                                text = "Doa Pelengkap",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = doaDhuha.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    IbadahAudioIconButton(
                                        isActive = isDuaActive,
                                        isPlaying = isDuaPlaying,
                                        isPreparing = isDuaPreparing,
                                        contentDescription = "Putar audio Doa Setelah Sholat Dhuha",
                                        onClick = {
                                            audioManager.toggleSingle(
                                                context = context,
                                                track = IbadahAudioTrack(
                                                    id = duaTrackId,
                                                    title = doaDhuha.title,
                                                    rawResId = R.raw.dua_dhuha,
                                                    ttsArabicText = doaDhuha.arabic,
                                                    ttsIndonesianText = doaDhuha.translation,
                                                    preferArabicTts = true,
                                                ),
                                                onUnavailable = { onShowMessage("Audio Doa Dhuha tidak tersedia") },
                                            )
                                        },
                                        testTag = "play_dua_after_dhuha",
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = doaDhuha.arabic,
                                            fontFamily = AmiriArabic,
                                            fontSize = 22.sp,
                                            lineHeight = 36.sp,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                        Text(
                                            text = doaDhuha.latin,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontStyle = FontStyle.Italic,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = doaDhuha.translation,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        val txt = "${doaDhuha.title}\n\n${doaDhuha.arabic}\n${doaDhuha.latin}\nArtinya: ${doaDhuha.translation}"
                                        clipboard.setText(AnnotatedString(txt))
                                        onShowMessage("Doa Setelah Sholat Dhuha disalin")
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("copy_dua_after_dhuha"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Salin Doa Dhuha")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun sunnahAudioRes(guideId: String): Int = when (guideId) {
    "tahajud" -> R.raw.guide_sunnah_tahajud
    "dhuha" -> R.raw.guide_sunnah_dhuha
    "rawatib" -> R.raw.guide_sunnah_rawatib
    "witir" -> R.raw.guide_sunnah_witir
    "istikharah" -> R.raw.guide_sunnah_istikharah
    "hajat" -> R.raw.guide_sunnah_hajat
    "taubat" -> R.raw.guide_sunnah_taubat
    "tarawih" -> R.raw.guide_sunnah_tarawih
    else -> R.raw.guide_sunnah_dhuha
}
