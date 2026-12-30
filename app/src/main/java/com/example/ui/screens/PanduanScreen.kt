package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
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
import coil.compose.AsyncImage
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.content.SunnahDuaGuides
import com.example.data.content.WudhuSholatGuides
import com.example.data.model.SunnahGuideItem
import com.example.notifications.IbadahAudioManager
import com.example.notifications.IbadahAudioTrack
import com.example.ui.components.IbadahAudioIconButton
import com.example.ui.components.IbadahAudioPlayerBar
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight

@Composable
fun PanduanScreen(
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val audioManager = remember { IbadahAudioManager() }
    val audioState by audioManager.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { audioManager.release() }
    }

    val tabs = listOf(
        stringResource(R.string.guide_tab_wudhu),
        stringResource(R.string.guide_tab_wajib),
        stringResource(R.string.guide_tab_sunnah),
        stringResource(R.string.guide_tab_doa),
    )
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedSunnahFilter by remember { mutableStateOf("Semua") }
    var selectedDuaCategory by remember { mutableStateOf("Semua") }
    val clipboard = LocalClipboardManager.current

    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
            ) {
            // Refined Emerald-Gold Header Banner
            Surface(
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                color = EmeraldMidnight,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    val isPreview = LocalInspectionMode.current
                    if (isPreview) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(Brush.verticalGradient(listOf(EmeraldMidnight, EmeraldPrimary))),
                        )
                    } else {
                        AsyncImage(
                            model = R.drawable.img_panduan_banner,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(0.58f),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        EmeraldMidnight.copy(alpha = 0.88f),
                                        EmeraldMidnight.copy(alpha = 0.62f),
                                        EmeraldMidnight.copy(alpha = 0.45f),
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
                                    listOf(Color.Transparent, GoldAccent.copy(alpha = 0.75f), Color.Transparent)
                                )
                            ),
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.guide_title),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            text = stringResource(R.string.guide_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = GoldLight,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 4.dp),
                        ) {
                            GuideHeaderPill("${WudhuSholatGuides.wudhuSteps.size} Langkah Wudhu")
                            GuideHeaderPill("${WudhuSholatGuides.sholatMovements.size} Gerakan Sholat")
                            GuideHeaderPill("${SunnahDuaGuides.duaList.size} Doa")
                        }
                    }
                }
            }

            // Clean Rounded Pill Tab Selector
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(tabs.indices.toList()) { index ->
                    val isSelected = selectedTab == index
                    Surface(
                        onClick = { selectedTab = index },
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("guide_tab_$index"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tabs[index],
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    WudhuGuideTab(
                        context = context,
                        audioManager = audioManager,
                        audioState = audioState,
                        onCopyText = { text, message ->
                            clipboard.setText(AnnotatedString(text))
                            onShowMessage(message)
                        },
                        onShowMessage = onShowMessage,
                    )
                }

                1 -> {
                    SholatWajibTab(
                        context = context,
                        audioManager = audioManager,
                        audioState = audioState,
                        onCopyText = { text, message ->
                            clipboard.setText(AnnotatedString(text))
                            onShowMessage(message)
                        },
                        onShowMessage = onShowMessage,
                    )
                }

                2 -> {
                    val sunnahFilters = remember {
                        listOf("Semua", "Sunnah Muakkad", "Sunnah")
                    }
                    val filteredSunnah = remember(selectedSunnahFilter) {
                        when (selectedSunnahFilter) {
                            "Sunnah Muakkad" -> SunnahDuaGuides.sunnahGuides.filter {
                                it.hukum.equals("Sunnah Muakkad", ignoreCase = true)
                            }
                            "Sunnah" -> SunnahDuaGuides.sunnahGuides.filter {
                                it.hukum.equals("Sunnah", ignoreCase = true)
                            }
                            else -> SunnahDuaGuides.sunnahGuides
                        }
                    }
                    val playlistTracks = remember(filteredSunnah) {
                        filteredSunnah.map { guide ->
                            IbadahAudioTrack(
                                id = "sunnah_${guide.id}",
                                title = "Niat ${guide.name}",
                                rawResId = sunnahGuideAudioRes(guide.id),
                                ttsArabicText = guide.niatArabic,
                                ttsIndonesianText = guide.niatTranslation,
                                preferArabicTts = true,
                            )
                        }
                    }
                    val isPlaylistPlaying = audioState.isActive && audioState.isPlaylistMode

                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        item {
                            GuideSectionHeading(
                                title = "Panduan Sholat Sunnah",
                                subtitle = "Waktu, jumlah rakaat, bacaan niat, audio & keutamaan",
                            )
                        }

                        // Compact filter chips
                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                items(sunnahFilters) { filter ->
                                    val count = when (filter) {
                                        "Sunnah Muakkad" -> SunnahDuaGuides.sunnahGuides.count {
                                            it.hukum.equals("Sunnah Muakkad", ignoreCase = true)
                                        }
                                        "Sunnah" -> SunnahDuaGuides.sunnahGuides.count {
                                            it.hukum.equals("Sunnah", ignoreCase = true)
                                        }
                                        else -> SunnahDuaGuides.sunnahGuides.size
                                    }
                                    val selected = selectedSunnahFilter == filter
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedSunnahFilter = filter },
                                        label = {
                                            Text(
                                                text = "$filter ($count)",
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("guide_sunnah_filter_${filter.lowercase().replace(" ", "_")}"),
                                    )
                                }
                            }
                        }

                        // Clean Play All Niat CTA Bar
                        item {
                            Surface(
                                onClick = {
                                    if (isPlaylistPlaying) {
                                        audioManager.stop()
                                    } else {
                                        audioManager.startPlaylist(
                                            context = context,
                                            tracks = playlistTracks,
                                            onUnavailable = { onShowMessage("Audio tidak dapat diputar saat ini") },
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = if (isPlaylistPlaying) GoldAccent else EmeraldPrimary,
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("guide_sunnah_play_all_button"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (isPlaylistPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = if (isPlaylistPlaying) EmeraldMidnight else Color.White,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isPlaylistPlaying) "Hentikan Putar Berurutan" else "Putar Semua Niat Sholat Sunnah",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPlaylistPlaying) EmeraldMidnight else Color.White,
                                    )
                                }
                            }
                        }

                        items(
                            items = filteredSunnah,
                            key = { it.id },
                        ) { item ->
                            val index = filteredSunnah.indexOf(item) + 1
                            val trackId = "sunnah_${item.id}"
                            val isTrackActive = audioState.currentTrackId == trackId
                            val isTrackPlaying = isTrackActive && audioState.isPlaying
                            val isTrackPreparing = isTrackActive && audioState.isPreparing

                            SunnahGuideCard(
                                number = index,
                                item = item,
                                isAudioActive = isTrackActive,
                                isAudioPlaying = isTrackPlaying,
                                isAudioPreparing = isTrackPreparing,
                                onPlayAudio = {
                                    audioManager.toggleSingle(
                                        context,
                                        IbadahAudioTrack(
                                            id = trackId,
                                            title = "Niat ${item.name}",
                                            rawResId = sunnahGuideAudioRes(item.id),
                                            ttsArabicText = item.niatArabic,
                                            ttsIndonesianText = item.niatTranslation,
                                            preferArabicTts = true,
                                        ),
                                        onUnavailable = { onShowMessage("Audio tidak dapat diputar saat ini") },
                                    )
                                },
                                onCopy = {
                                    clipboard.setText(
                                        AnnotatedString("Niat ${item.name}\n\n${item.niatArabic}\n${item.niatLatin}\nArtinya: \"${item.niatTranslation}\"")
                                    )
                                    onShowMessage("Niat ${item.name} disalin")
                                },
                            )
                        }
                        item { Spacer(Modifier.height(12.dp)) }
                    }
                }

                3 -> {
                    val filteredDuas = remember(selectedDuaCategory) {
                        if (selectedDuaCategory == "Semua") SunnahDuaGuides.duaList
                        else SunnahDuaGuides.duaList.filter { it.category == selectedDuaCategory }
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(SunnahDuaGuides.duaCategories) { cat ->
                                FilterChip(
                                    selected = selectedDuaCategory == cat,
                                    onClick = { selectedDuaCategory = cat },
                                    label = { Text(cat) },
                                    modifier = Modifier.testTag("dua_category_${cat.lowercase().replace(" ", "_")}"),
                                )
                            }
                        }

                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(filteredDuas, key = { it.id }) { dua ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth(),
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
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Text(
                                                    text = dua.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                                ) {
                                                    Text(
                                                        text = dua.category,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    )
                                                }
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IbadahAudioIconButton(
                                                    isActive = audioState.currentTrackId == "dua_${dua.id}",
                                                    isPlaying = audioState.currentTrackId == "dua_${dua.id}" && audioState.isPlaying,
                                                    contentDescription = "Putar audio ${dua.title}",
                                                    onClick = {
                                                        val duaRaw = when (dua.id) {
                                                            "sesudah_adzan" -> R.raw.dua_sesudah_adzan
                                                            "qunut_subuh" -> R.raw.dua_qunut_subuh
                                                            "doa_dhuha" -> R.raw.dua_dhuha
                                                            "niat_puasa" -> R.raw.dua_niat_puasa
                                                            "buka_puasa" -> R.raw.puasa_doa_berbuka
                                                            "masuk_masjid" -> R.raw.dua_masuk_masjid
                                                            "keluar_masjid" -> R.raw.dua_keluar_masjid
                                                            "orang_tua" -> R.raw.dua_orang_tua
                                                            "sapu_jagat" -> R.raw.dua_sapu_jagat
                                                            "sebelum_tidur" -> R.raw.dua_sebelum_tidur
                                                            "bangun_tidur" -> R.raw.dua_bangun_tidur
                                                            "sayyidul_istighfar" -> R.raw.dzikir_sayyidul_istighfar
                                                            else -> null
                                                        }
                                                        audioManager.toggleSingle(
                                                            context,
                                                            IbadahAudioTrack(
                                                                id = "dua_${dua.id}",
                                                                title = dua.title,
                                                                rawResId = duaRaw,
                                                                ttsArabicText = dua.arabic,
                                                                ttsIndonesianText = "${dua.title}. ${dua.translation}",
                                                            ),
                                                            onUnavailable = { onShowMessage("Audio tidak dapat diputar saat ini") },
                                                        )
                                                    },
                                                    testTag = "play_dua_${dua.id}",
                                                )
                                                IconButton(
                                                    onClick = {
                                                        clipboard.setText(
                                                            AnnotatedString("${dua.title}\n${dua.arabic}\n${dua.latin}\n\"${dua.translation}\"")
                                                        )
                                                        onShowMessage("Doa disalin ke papan klip")
                                                    },
                                                    modifier = Modifier.testTag("copy_dua_${dua.id}"),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.ContentCopy,
                                                        contentDescription = stringResource(R.string.cd_copy),
                                                        tint = MaterialTheme.colorScheme.primary,
                                                    )
                                                }
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = dua.arabic,
                                                    fontFamily = AmiriArabic,
                                                    fontSize = 23.sp,
                                                    lineHeight = 38.sp,
                                                    textAlign = TextAlign.End,
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                                Text(
                                                    text = dua.latin,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontStyle = FontStyle.Italic,
                                                    color = MaterialTheme.colorScheme.primary,
                                                )
                                                Text(
                                                    text = "\"${dua.translation}\"",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                )
                                            }
                                        }

                                        if (dua.note.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Text(
                                                    text = dua.note,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    modifier = Modifier.padding(10.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(12.dp)) }
                        }
                    }
                }
            }
            }
        }

        IbadahAudioPlayerBar(
            audioState = audioState,
            subtitleFallback = "Audio Tuntunan Ibadah",
            onTogglePauseResume = audioManager::togglePauseResume,
            onPrevious = audioManager::previousTrack,
            onNext = audioManager::nextTrack,
            onStop = audioManager::stop,
        )
    }
}

@Composable
private fun GuideHeaderPill(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.14f),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun GuideSectionHeading(
    title: String,
    subtitle: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Default.Mosque,
            contentDescription = null,
            tint = EmeraldPrimary,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun sunnahGuideAudioRes(id: String): Int? = when (id) {
    "tahajud" -> R.raw.guide_sunnah_tahajud
    "dhuha" -> R.raw.guide_sunnah_dhuha
    "rawatib" -> R.raw.guide_sunnah_rawatib
    "witir" -> R.raw.guide_sunnah_witir
    "istikharah" -> R.raw.guide_sunnah_istikharah
    "hajat" -> R.raw.guide_sunnah_hajat
    "taubat" -> R.raw.guide_sunnah_taubat
    "tarawih" -> R.raw.guide_sunnah_tarawih
    else -> null
}

@Composable
private fun SunnahGuideCard(
    number: Int,
    item: SunnahGuideItem,
    isAudioActive: Boolean,
    isAudioPlaying: Boolean,
    isAudioPreparing: Boolean,
    onPlayAudio: () -> Unit,
    onCopy: () -> Unit,
) {
    val isMuakkad = item.hukum.equals("Sunnah Muakkad", ignoreCase = true)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isAudioActive) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        tonalElevation = if (isAudioActive) 2.dp else 0.5.dp,
        border = BorderStroke(
            width = if (isAudioActive) 1.5.dp else 1.dp,
            color = if (isAudioActive) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.30f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header: Number badge + Title & Hukum pill + Arabic name
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(EmeraldPrimary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = number.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isMuakkad) {
                            GoldAccent.copy(alpha = 0.20f)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                        },
                        border = BorderStroke(
                            width = 0.8.dp,
                            color = if (isMuakkad) GoldAccent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                        ),
                    ) {
                        Text(
                            text = item.hukum,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isMuakkad) EmeraldMidnight else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
                        )
                    }
                }

                Text(
                    text = item.arabicName,
                    fontFamily = AmiriArabic,
                    fontSize = 21.sp,
                    color = EmeraldPrimary,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                )
            }

            // Clean Structured Info Box: Waktu & Jumlah Rakaat
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = "Waktu Pelaksanaan",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = item.time,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatListNumbered,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = "Jumlah Rakaat",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = item.rakaat,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // Polished Reading Surface for Bacaan Niat
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Bacaan Niat",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        IbadahAudioIconButton(
                            isActive = isAudioActive,
                            isPlaying = isAudioPlaying,
                            isPreparing = isAudioPreparing,
                            contentDescription = if (isAudioPlaying) "Jeda audio niat ${item.name}" else "Putar audio niat ${item.name}",
                            onClick = onPlayAudio,
                            testTag = "play_sunnah_${item.id}",
                        )
                        IconButton(
                            onClick = onCopy,
                            modifier = Modifier.testTag("copy_sunnah_${item.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(end = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = item.niatArabic,
                            fontFamily = AmiriArabic,
                            fontSize = 23.sp,
                            lineHeight = 38.sp,
                            textAlign = TextAlign.End,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = item.niatLatin,
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "\"${item.niatTranslation}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Clean Tata Cara & Keutamaan Summary Section
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircleOutline,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "Tata Cara",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                            )
                            Text(
                                text = item.stepsSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "Keutamaan",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = item.keutamaan,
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
