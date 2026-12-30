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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.content.HadisEntry
import com.example.data.content.HadisHarianData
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
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HadisHarianScreen(
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isPreview = LocalInspectionMode.current
    val audioManager = remember { IbadahAudioManager() }
    val audioState by audioManager.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { audioManager.release() }
    }

    BackHandler(
        onBack = {
            audioManager.stop()
            onBack()
        }
    )

    var selectedCategory by remember { mutableStateOf("Semua") }
    var query by remember { mutableStateOf("") }

    val dailyHighlight = remember {
        val index = (LocalDate.now().dayOfYear - 1).coerceAtLeast(0) % HadisHarianData.all.size
        HadisHarianData.all[index]
    }

    val filtered = remember(selectedCategory, query) {
        val q = query.trim().lowercase()
        HadisHarianData.all.filter { item ->
            val catOk = selectedCategory == "Semua" || item.category == selectedCategory
            val qOk = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.translation.lowercase().contains(q) ||
                item.sourceRef.lowercase().contains(q)
            catOk && qOk
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = stringResource(R.string.nav_hadis_harian),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Hadis Pilihan Shahih & Hikmah Amaliah",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = {
                        audioManager.stop()
                        onBack()
                    },
                    modifier = Modifier.testTag("hadis_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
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
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Daily Spotlight Hadith Hero Card with Custom Pustaka Artwork
                item {
                    val dailyAudioId = "hadis_daily_${dailyHighlight.id}"
                    val isDailyPlaying = audioState.currentTrackId == dailyAudioId && audioState.isPlaying

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = EmeraldMidnight,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(152.dp),
                            ) {
                                if (isPreview) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Brush.linearGradient(listOf(EmeraldMidnight, EmeraldPrimary)))
                                    )
                                } else {
                                    AsyncImage(
                                        model = R.drawable.img_hadis_pustaka,
                                        contentDescription = "Ilustrasi Pustaka Hadis Nabi",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Black.copy(alpha = 0.1f), EmeraldMidnight.copy(alpha = 0.88f))
                                            )
                                        ),
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = GoldAccent,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = EmeraldMidnight,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = "Hadis Pilihan Hari Ini",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldMidnight,
                                            )
                                        }
                                    }
                                    Text(
                                        text = dailyHighlight.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(EmeraldMidnight, EmeraldPrimary.copy(alpha = 0.88f))
                                        )
                                    )
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = dailyHighlight.arabic,
                                    fontFamily = AmiriArabic,
                                    fontSize = 23.sp,
                                    lineHeight = 38.sp,
                                    color = GoldLight,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Text(
                                    text = "\"${dailyHighlight.translation}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                )
                                Text(
                                    text = "Diriwayatkan oleh ${dailyHighlight.narrator} • ${dailyHighlight.sourceRef}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldLight.copy(alpha = 0.9f),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    IbadahAudioMiniChip(
                                        isActive = audioState.currentTrackId == dailyAudioId,
                                        isPlaying = isDailyPlaying,
                                        isPreparing = audioState.currentTrackId == dailyAudioId && audioState.isPreparing,
                                        playLabel = "Dengarkan Hadis",
                                        stopLabel = "Hentikan Audio",
                                        onClick = {
                                            audioManager.toggleSingle(
                                                context,
                                                IbadahAudioTrack(
                                                    id = dailyAudioId,
                                                    title = dailyHighlight.title,
                                                    ttsIndonesianText = "${dailyHighlight.title}. ${dailyHighlight.translation} Hikmahnya: ${dailyHighlight.hikmah}",
                                                    preferArabicTts = false,
                                                ),
                                                onUnavailable = { onShowMessage("Audio hadis tidak dapat diputar saat ini") },
                                            )
                                        },
                                        testTag = "hadis_daily_play_button",
                                        modifier = Modifier.weight(1f),
                                    )

                                    Surface(
                                        onClick = {
                                            clipboard.setText(
                                                AnnotatedString("${dailyHighlight.title}\n${dailyHighlight.arabic}\n\"${dailyHighlight.translation}\"\n(${dailyHighlight.sourceRef})")
                                            )
                                            onShowMessage("Hadis hari ini disalin")
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.14f),
                                        modifier = Modifier.weight(0.65f).heightIn(min = 48.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Salin", color = Color.White, style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Search Bar
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Cari hadis, perawi, atau tema (contoh: sedekah, niat, sabar)") },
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
                            .testTag("hadis_search_input"),
                    )
                }

                // Category Chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HadisHarianData.categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) },
                                modifier = Modifier.testTag("hadis_cat_${cat.lowercase().replace(" ", "_")}"),
                            )
                        }
                    }
                }

                items(filtered, key = { it.id }) { item ->
                    val idTrackId = "hadis_${item.id}"
                    val arTrackId = "hadis_ar_${item.id}"
                    HadisCard(
                        item = item,
                        isAudioActive = audioState.currentTrackId == idTrackId,
                        isAudioPlaying = audioState.currentTrackId == idTrackId && audioState.isPlaying,
                        isAudioPreparing = audioState.currentTrackId == idTrackId && audioState.isPreparing,
                        isArabicActive = audioState.currentTrackId == arTrackId,
                        isArabicPlaying = audioState.currentTrackId == arTrackId && audioState.isPlaying,
                        isArabicPreparing = audioState.currentTrackId == arTrackId && audioState.isPreparing,
                        onPlayAudio = {
                            audioManager.toggleSingle(
                                context,
                                IbadahAudioTrack(
                                    id = idTrackId,
                                    title = item.title,
                                    ttsIndonesianText = "${item.title}. ${item.translation} Hikmah: ${item.hikmah}",
                                    preferArabicTts = false,
                                ),
                                onUnavailable = { onShowMessage("Audio hadis tidak dapat diputar saat ini") },
                            )
                        },
                        onPlayArabicAudio = {
                            audioManager.toggleSingle(
                                context,
                                IbadahAudioTrack(
                                    id = arTrackId,
                                    title = "Lafaz Arab • ${item.title}",
                                    ttsArabicText = item.arabic,
                                    ttsIndonesianText = item.translation,
                                    preferArabicTts = true,
                                ),
                                onUnavailable = { onShowMessage("Audio lafaz Arab tidak dapat diputar saat ini") },
                            )
                        },
                        onCopy = {
                            clipboard.setText(
                                AnnotatedString("${item.title}\n${item.arabic}\n\"${item.translation}\"\n(${item.sourceRef})")
                            )
                            onShowMessage("Hadis disalin ke papan klip")
                        },
                    )
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }

        IbadahAudioPlayerBar(
            audioState = audioState,
            subtitleFallback = "Pembacaan Hadis Harian",
            onTogglePauseResume = audioManager::togglePauseResume,
            onPrevious = audioManager::previousTrack,
            onNext = audioManager::nextTrack,
            onStop = audioManager::stop,
        )
    }
}

@Composable
private fun HadisCard(
    item: HadisEntry,
    isAudioActive: Boolean,
    isAudioPlaying: Boolean,
    isAudioPreparing: Boolean,
    isArabicActive: Boolean,
    isArabicPlaying: Boolean,
    isArabicPreparing: Boolean,
    onPlayAudio: () -> Unit,
    onPlayArabicAudio: () -> Unit,
    onCopy: () -> Unit,
) {
    val anyActive = isAudioActive || isArabicActive
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (anyActive) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (anyActive) 1.5.dp else 1.dp,
            color = if (anyActive) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldAccent.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = "${item.sourceRef} • ${item.category}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldAccent,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IbadahAudioIconButton(
                        isActive = isAudioActive,
                        isPlaying = isAudioPlaying,
                        isPreparing = isAudioPreparing,
                        contentDescription = "Dengarkan hadis ${item.title}",
                        onClick = onPlayAudio,
                        testTag = "play_hadis_${item.id}",
                    )
                    IconButton(onClick = onCopy) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy),
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(18.dp),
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
                        text = item.arabic,
                        fontFamily = AmiriArabic,
                        fontSize = 23.sp,
                        lineHeight = 38.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = "\"${item.translation}\"",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Perawi: ${item.narrator}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Surface(
                            onClick = onPlayArabicAudio,
                            shape = RoundedCornerShape(50),
                            color = if (isArabicActive) GoldAccent else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Text(
                                text = when {
                                    isArabicPreparing -> "Menyiapkan..."
                                    isArabicPlaying -> "Hentikan Arab"
                                    else -> "Lafaz Arab"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isArabicActive) EmeraldMidnight else EmeraldPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            Text(
                text = "Hikmah: ${item.hikmah}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
