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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.content.AsmaulHusnaData
import com.example.notifications.IbadahAudioManager
import com.example.notifications.IbadahAudioTrack
import com.example.ui.components.IbadahAudioIconButton
import com.example.ui.components.IbadahAudioPlayerBar
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsmaulHusnaScreen(
    onShowMessage: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val audioManager = remember { IbadahAudioManager() }
    val audioState by audioManager.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { audioManager.release() }
    }

    if (onBack != null) {
        BackHandler(
            onBack = {
                audioManager.stop()
                onBack()
            }
        )
    }

    val clipboard = LocalClipboardManager.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) AsmaulHusnaData.all
        else AsmaulHusnaData.all.filter {
            it.latin.lowercase().contains(q) ||
                it.meaning.lowercase().contains(q) ||
                it.number.toString() == q
        }
    }

    val playlistTracks = remember(filtered) {
        filtered.map { item ->
            IbadahAudioTrack(
                id = "asma_${item.number}",
                title = "${item.number}. ${item.latin}",
                ttsArabicText = item.arabic,
                ttsIndonesianText = "${item.latin}, artinya ${item.meaning}",
                preferArabicTts = true,
            )
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (onBack != null) {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.nav_asmaul_husna),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "99 Nama Indah Allah, Arti & Pembacaan Suara",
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
                        modifier = Modifier.testTag("asmaul_husna_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        }

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = EmeraldMidnight,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(EmeraldMidnight, EmeraldPrimary.copy(alpha = 0.88f))
                                    )
                                )
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "وَلِلَّهِ الْأَسْمَاءُ الْحُسْنَىٰ فَادْعُوهُ بِهَا",
                                fontFamily = AmiriArabic,
                                fontSize = 24.sp,
                                color = GoldLight,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Hanya milik Allah Asmaul Husna, maka bermohonlah kepada-Nya dengan menyebut Asmaul Husna itu (QS. Al-A'raf: 180)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center,
                            )
                            Button(
                                onClick = {
                                    audioManager.toggleSingle(
                                        context,
                                        IbadahAudioTrack(
                                            id = "asmaul_husna_mishary_full",
                                            title = "99 Asmaul Husna • Mishary Rashid Alafasy",
                                            rawResId = R.raw.asmaul_husna_mishary,
                                        ),
                                        onUnavailable = { onShowMessage("Audio tidak dapat diputar saat ini") },
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = EmeraldMidnight,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("asmaul_husna_play_all"),
                            ) {
                                val isFullPlaying = audioState.currentTrackId == "asmaul_husna_mishary_full" && audioState.isPlaying
                                Icon(
                                    imageVector = if (isFullPlaying) {
                                        Icons.Default.Pause
                                    } else {
                                        Icons.Default.PlaylistPlay
                                    },
                                    contentDescription = null,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isFullPlaying) {
                                        "Jeda Lantunan 99 Asmaul Husna"
                                    } else {
                                        "Putar Lantunan Asli 99 Asmaul Husna"
                                    },
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Cari nama atau arti (contoh: Rahman, 99)") },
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
                            .testTag("asmaul_husna_search_input"),
                    )
                }

                items(filtered, key = { it.number }) { item ->
                    val trackId = "asma_${item.number}"
                    val isAudioActive = audioState.currentTrackId == trackId
                    val isAudioPlaying = isAudioActive && audioState.isPlaying
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isAudioActive) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isAudioActive) 1.5.dp else 1.dp,
                            color = if (isAudioActive) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = item.number.toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.latin,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = item.meaning,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Spacer(Modifier.width(8.dp))

                            Text(
                                text = item.arabic,
                                fontFamily = AmiriArabic,
                                fontSize = 24.sp,
                                color = MaterialTheme.colorScheme.primary,
                            )

                            IbadahAudioIconButton(
                                isActive = isAudioActive,
                                isPlaying = isAudioPlaying,
                                isPreparing = isAudioActive && audioState.isPreparing,
                                contentDescription = "Dengarkan ${item.latin}",
                                onClick = {
                                    audioManager.toggleSingle(
                                        context,
                                        IbadahAudioTrack(
                                            id = trackId,
                                            title = "${item.number}. ${item.latin}",
                                            ttsArabicText = item.arabic,
                                            ttsIndonesianText = "${item.latin}, artinya ${item.meaning}",
                                            preferArabicTts = true,
                                        ),
                                        onUnavailable = { onShowMessage("Audio tidak dapat diputar saat ini") },
                                    )
                                },
                                testTag = "play_asma_${item.number}",
                            )

                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString("${item.number}. ${item.arabic} (${item.latin}) — ${item.meaning}"))
                                    onShowMessage("${item.latin} disalin ke papan klip")
                                },
                                modifier = Modifier.testTag("copy_asma_${item.number}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Salin ${item.latin}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        IbadahAudioPlayerBar(
            audioState = audioState,
            subtitleFallback = "Asmaul Husna",
            onTogglePauseResume = audioManager::togglePauseResume,
            onPrevious = audioManager::previousTrack,
            onNext = audioManager::nextTrack,
            onStop = audioManager::stop,
        )
    }
}
