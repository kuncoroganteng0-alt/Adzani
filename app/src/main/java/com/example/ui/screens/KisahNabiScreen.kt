package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.content.KisahIllustration
import com.example.data.content.KisahNabiData
import com.example.data.content.KisahNabiEntry
import com.example.notifications.IbadahAudioManager
import com.example.notifications.IbadahAudioTrack
import com.example.ui.components.IbadahAudioIconButton
import com.example.ui.components.IbadahAudioMiniChip
import com.example.ui.components.IbadahAudioPlayerBar
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KisahNabiScreen(
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val audioManager = remember { IbadahAudioManager() }
    val audioState by audioManager.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { audioManager.release() }
    }

    var selectedProphet by remember { mutableStateOf<KisahNabiEntry?>(null) }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var query by remember { mutableStateOf("") }

    BackHandler(
        onBack = {
            audioManager.stop()
            if (selectedProphet != null) {
                selectedProphet = null
            } else {
                onBack()
            }
        }
    )

    val filtered = remember(selectedCategory, query) {
        val q = query.trim().lowercase()
        KisahNabiData.all.filter { item ->
            val catOk = when (selectedCategory) {
                "Semua" -> true
                "Akhir Zaman" -> item.order >= 22 || item.category == "Ulul Azmi"
                else -> item.category == selectedCategory
            }
            val queryOk = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.summary.lowercase().contains(q) ||
                item.eraLocation.lowercase().contains(q)
            catOk && queryOk
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = selectedProphet?.name ?: stringResource(R.string.nav_kisah_nabi),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = selectedProphet?.eraLocation ?: "25 Nabi & Rasul • Ilustrasi, Hikmah & Audio Doa",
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
                        if (selectedProphet != null) {
                            selectedProphet = null
                        } else {
                            onBack()
                        }
                    },
                    modifier = Modifier.testTag("kisah_nabi_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val detail = selectedProphet
            if (detail != null) {
                KisahNabiDetailContent(
                    item = detail,
                    audioManager = audioManager,
                    audioState = audioState,
                    onCopyStory = {
                        clipboard.setText(
                            AnnotatedString("${detail.name} (${detail.quranRef})\n\n${detail.fullStory}\n\n${detail.duaTitle}:\n${detail.duaArabic}\n${detail.duaLatin}\n\"${detail.duaTranslation}\"")
                        )
                        onShowMessage("Kisah & doa ${detail.name} disalin")
                    },
                    onShowMessage = onShowMessage,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxSize(),
                )
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxSize(),
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        // Hero Banner
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = EmeraldMidnight,
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column {
                                    KisahArtworkBanner(
                                        illustration = KisahIllustration.CARAVAN,
                                        badgeText = "Siroh 25 Nabi & Rasul",
                                        titleText = "Teladan Keteguhan Tauhid Sepanjang Zaman",
                                        height = 176.dp,
                                    )
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(EmeraldMidnight, EmeraldPrimary.copy(alpha = 0.88f))
                                                )
                                            )
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "Dilengkapi ilustrasi islami, hikmah keteladanan, doa para nabi, serta pembacaan audio kisah dan doa.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.88f),
                                        )
                                    }
                                }
                            }
                        }

                        // Search Input
                        item {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                placeholder = { Text("Cari nabi atau rasul (contoh: Ibrahim, Yunus, Musa)") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (query.isNotEmpty()) {
                                        IconButton(onClick = { query = "" }) {
                                            Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("kisah_search_input"),
                            )
                        }

                        // Category Filter Chips
                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                items(KisahNabiData.categories) { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat) },
                                        modifier = Modifier.testTag("kisah_cat_${cat.lowercase().replace(" ", "_")}"),
                                    )
                                }
                            }
                        }

                        items(filtered, key = { it.id }) { entry ->
                            val storyTrackId = "kisah_story_${entry.id}"
                            val isPlayingThis = audioState.currentTrackId == storyTrackId && audioState.isPlaying
                            val isActiveThis = audioState.currentTrackId == storyTrackId

                            Surface(
                                onClick = {
                                    audioManager.stop()
                                    selectedProphet = entry
                                },
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isActiveThis) 1.5.dp else 1.dp,
                                    color = if (isActiveThis) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("kisah_card_${entry.id}"),
                            ) {
                                Column {
                                    // Featured artwork header on key prophets / Ulul Azmi / every 5th card for lively gallery rhythm
                                    if (entry.category == "Ulul Azmi" || entry.order == 1 || entry.order == 11 || entry.order == 21) {
                                        KisahArtworkBanner(
                                            illustration = entry.illustration,
                                            badgeText = "Nabi ke-${entry.order} • ${entry.category}",
                                            titleText = entry.name,
                                            height = 148.dp,
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (entry.category == "Ulul Azmi") GoldAccent
                                                        else EmeraldPrimary
                                                    ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = "${entry.order}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = entry.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                                Text(
                                                    text = entry.eraLocation,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            IbadahAudioIconButton(
                                                isActive = isActiveThis,
                                                isPlaying = isPlayingThis,
                                                isPreparing = isActiveThis && audioState.isPreparing,
                                                contentDescription = "Dengarkan ringkasan kisah ${entry.name}",
                                                onClick = {
                                                    audioManager.toggleSingle(
                                                        context,
                                                        IbadahAudioTrack(
                                                            id = storyTrackId,
                                                            title = "Kisah ${entry.name}",
                                                            ttsIndonesianText = "${entry.name}. ${entry.summary} ${entry.fullStory}",
                                                            preferArabicTts = false,
                                                        ),
                                                        onUnavailable = {
                                                            onShowMessage("Audio kisah tidak dapat diputar saat ini")
                                                        },
                                                    )
                                                },
                                                testTag = "kisah_audio_${entry.id}",
                                            )
                                        }

                                        Text(
                                            text = entry.arabicName,
                                            fontFamily = AmiriArabic,
                                            fontSize = 20.sp,
                                            color = EmeraldPrimary,
                                        )

                                        Text(
                                            text = entry.summary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis,
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                            ) {
                                                Text(
                                                    text = entry.quranRef,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = EmeraldPrimary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "Baca Selengkapnya",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = EmeraldPrimary,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                    contentDescription = null,
                                                    tint = EmeraldPrimary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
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

        IbadahAudioPlayerBar(
            audioState = audioState,
            subtitleFallback = "Narasi & Doa Nabi",
            onTogglePauseResume = audioManager::togglePauseResume,
            onPrevious = audioManager::previousTrack,
            onNext = audioManager::nextTrack,
            onStop = audioManager::stop,
        )
    }
}

@Composable
private fun KisahNabiDetailContent(
    item: KisahNabiEntry,
    audioManager: IbadahAudioManager,
    audioState: com.example.notifications.IbadahAudioState,
    onCopyStory: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val storyTrackId = "detail_story_${item.id}"
    val duaTrackId = "detail_dua_${item.id}"
    val isStoryPlaying = audioState.currentTrackId == storyTrackId && audioState.isPlaying
    val isDuaPlaying = audioState.currentTrackId == duaTrackId && audioState.isPlaying

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = EmeraldMidnight,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    KisahArtworkBanner(
                        illustration = item.illustration,
                        badgeText = "Kisah ke-${item.order} • ${item.category}",
                        titleText = item.name,
                        height = 196.dp,
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(EmeraldMidnight, EmeraldPrimary.copy(alpha = 0.88f))
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = item.arabicName,
                                fontFamily = AmiriArabic,
                                fontSize = 24.sp,
                                color = GoldLight,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.14f),
                            ) {
                                Text(
                                    text = item.quranRef,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Text(
                            text = item.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                }
            }
        }

        // Action Bar: Play Story Audio & Copy
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                IbadahAudioMiniChip(
                    isActive = audioState.currentTrackId == storyTrackId,
                    isPlaying = isStoryPlaying,
                    isPreparing = audioState.currentTrackId == storyTrackId && audioState.isPreparing,
                    playLabel = "Dengarkan Kisah",
                    stopLabel = "Hentikan Kisah",
                    onClick = {
                        audioManager.toggleSingle(
                            context,
                            IbadahAudioTrack(
                                id = storyTrackId,
                                title = "Narasi ${item.name}",
                                ttsIndonesianText = "${item.name}. ${item.fullStory}",
                                preferArabicTts = false,
                            ),
                            onUnavailable = { onShowMessage("Audio kisah tidak dapat diputar saat ini") },
                        )
                    },
                    testTag = "kisah_detail_play_story",
                    modifier = Modifier.weight(1f),
                )

                Surface(
                    onClick = onCopyStory,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.38f)),
                    modifier = Modifier.weight(0.75f).heightIn(min = 48.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Salin Kisah",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        // Full Story Card
        item {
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
                    Text(
                        text = "Riwayat & Perjuangan Dakwah",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = item.fullStory,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 23.sp,
                    )
                }
            }
        }

        // Prophetic Dua Card with Audio
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = item.duaTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        IbadahAudioIconButton(
                            isActive = audioState.currentTrackId == duaTrackId,
                            isPlaying = isDuaPlaying,
                            isPreparing = audioState.currentTrackId == duaTrackId && audioState.isPreparing,
                            contentDescription = "Putar suara ${item.duaTitle}",
                            onClick = {
                                audioManager.toggleSingle(
                                    context,
                                    IbadahAudioTrack(
                                        id = duaTrackId,
                                        title = item.duaTitle,
                                        rawResId = item.duaAudioRes,
                                        ttsArabicText = item.duaArabic,
                                        ttsIndonesianText = "${item.duaTitle}. ${item.duaTranslation}",
                                        preferArabicTts = true,
                                    ),
                                    onUnavailable = { onShowMessage("Audio doa tidak dapat diputar saat ini") },
                                )
                            },
                            testTag = "kisah_detail_play_dua",
                        )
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
                                text = item.duaArabic,
                                fontFamily = AmiriArabic,
                                fontSize = 23.sp,
                                lineHeight = 38.sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = item.duaLatin,
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = EmeraldPrimary,
                            )
                            Text(
                                text = "\"${item.duaTranslation}\"",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }

        // Hikmah & Keteladanan Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Hikmah & Keteladanan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary,
                    )
                    HorizontalDivider(color = EmeraldPrimary.copy(alpha = 0.2f))
                    item.lessons.forEach { lesson ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier
                                    .size(18.dp)
                                    .padding(top = 2.dp),
                            )
                            Text(
                                text = lesson,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun KisahArtworkBanner(
    illustration: KisahIllustration,
    badgeText: String,
    titleText: String,
    height: androidx.compose.ui.unit.Dp,
) {
    val isPreview = LocalInspectionMode.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (height > 0.dp) it.height(height) else it.aspectRatio(16f / 9f) },
    ) {
        if (isPreview) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(listOf(EmeraldMidnight, EmeraldPrimary))
                    )
            )
        } else {
            AsyncImage(
                model = illustration.drawableRes,
                contentDescription = illustration.subtitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.12f),
                            EmeraldMidnight.copy(alpha = 0.84f),
                        )
                    )
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = GoldAccent.copy(alpha = 0.92f),
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldMidnight,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
    }
}
