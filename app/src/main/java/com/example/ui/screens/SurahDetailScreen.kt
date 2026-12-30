package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.QuranReaderMode
import com.example.data.model.SurahDetail
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.viewmodel.QuranUiState

@Composable
fun SurahDetailScreen(
    uiState: QuranUiState,
    onBack: () -> Unit,
    onRetry: (Int) -> Unit,
    onToggleSurahBookmark: (Int) -> Unit,
    onToggleAyahBookmark: (Int, Int) -> Unit,
    onMarkLastRead: (Int, String, Int) -> Unit,
    onUpdateReaderPrefs: (Float, Boolean, Boolean) -> Unit,
    onSetReaderMode: (QuranReaderMode) -> Unit,
    onToggleAudio: (String, String, Int?) -> Unit,
    onNextAyah: () -> Unit,
    onPreviousAyah: () -> Unit,
    onPreviousSurah: () -> Unit,
    onNextSurah: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val detail = uiState.activeDetail
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
        ) {
            // Top bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("surah_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = detail?.summary?.nameLatin ?: "Memuat Surah...",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (detail != null) {
                            Text(
                                text = "${detail.summary.meaning} • ${detail.summary.totalAyah} Ayat",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (detail != null) {
                        val fullUrl = detail.fullAudioUrl
                        val isPlayingFull = uiState.audioState.activeUrl == fullUrl &&
                            (uiState.audioState.isPlaying || uiState.audioState.isPreparing)

                        if (fullUrl.isNotBlank()) {
                            IconButton(
                                onClick = { onToggleAudio(fullUrl, "Murottal ${detail.summary.nameLatin}", null) },
                                modifier = Modifier.testTag("play_full_surah_audio_button"),
                            ) {
                                if (uiState.audioState.activeUrl == fullUrl && uiState.audioState.isPreparing) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        imageVector = if (isPlayingFull) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = stringResource(
                                            if (isPlayingFull) R.string.cd_pause_audio else R.string.cd_play_audio
                                        ),
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }

                        val bookmarked = uiState.bookmarkedSurahs.contains(detail.summary.number)
                        IconButton(
                            onClick = { onToggleSurahBookmark(detail.summary.number) },
                            modifier = Modifier.testTag("detail_bookmark_surah_button"),
                        ) {
                            Icon(
                                imageVector = if (bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = stringResource(R.string.cd_bookmark),
                                tint = if (bookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
            )

            if (uiState.isLoadingDetail) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            } else if (uiState.detailError != null && detail == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = uiState.detailError,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                        Button(onClick = { onRetry(uiState.lastRead?.surahNumber ?: 1) }) {
                            Text("Coba Lagi")
                        }
                    }
                }
            } else if (detail != null) {
                // Active Audio Banner with Previous / Pause / Next Ayah controls
                if (uiState.audioState.isPlaying || uiState.audioState.isPreparing || uiState.audioState.error != null) {
                    val activeAyah = uiState.audioState.activeAyahNumber
                    Surface(
                        color = if (uiState.audioState.error != null) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                                Text(
                                    text = uiState.audioState.error
                                        ?: if (uiState.audioState.isPreparing) "Menyiapkan ${uiState.audioState.activeLabel}..."
                                        else uiState.audioState.activeLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (uiState.audioState.error != null) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (activeAyah != null && uiState.audioState.error == null) {
                                    Text(
                                        text = "Otomatis lanjut ke ayat berikutnya",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (activeAyah != null) {
                                    IconButton(
                                        onClick = onPreviousAyah,
                                        enabled = activeAyah > 1,
                                        modifier = Modifier.testTag("quran_audio_prev_ayah"),
                                    ) {
                                        Icon(Icons.Default.SkipPrevious, contentDescription = "Ayat sebelumnya")
                                    }
                                }
                                uiState.audioState.activeUrl?.let { url ->
                                    IconButton(
                                        onClick = { onToggleAudio(url, uiState.audioState.activeLabel, activeAyah) },
                                        modifier = Modifier.testTag("quran_audio_pause_resume"),
                                    ) {
                                        Icon(Icons.Default.Pause, contentDescription = stringResource(R.string.cd_pause_audio))
                                    }
                                }
                                if (activeAyah != null) {
                                    IconButton(
                                        onClick = onNextAyah,
                                        enabled = activeAyah < detail.summary.totalAyah,
                                        modifier = Modifier.testTag("quran_audio_next_ayah"),
                                    ) {
                                        Icon(Icons.Default.SkipNext, contentDescription = "Ayat berikutnya")
                                    }
                                }
                            }
                        }
                    }
                }

                // Reader Controls Bar
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            QuranReaderMode.entries.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    selected = uiState.readerMode == mode,
                                    onClick = { onSetReaderMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(index, QuranReaderMode.entries.size),
                                    modifier = Modifier.testTag("reader_mode_${mode.name.lowercase()}"),
                                ) {
                                    Text(mode.label)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (uiState.readerMode == QuranReaderMode.AYAT) {
                                    FilterChip(
                                        selected = uiState.showLatin,
                                        onClick = {
                                            onUpdateReaderPrefs(
                                                uiState.arabicFontSp,
                                                !uiState.showLatin,
                                                uiState.showTranslation,
                                            )
                                        },
                                        label = { Text("Latin") },
                                        modifier = Modifier.testTag("toggle_latin_chip"),
                                    )
                                    FilterChip(
                                        selected = uiState.showTranslation,
                                        onClick = {
                                            onUpdateReaderPrefs(
                                                uiState.arabicFontSp,
                                                uiState.showLatin,
                                                !uiState.showTranslation,
                                            )
                                        },
                                        label = { Text("Terjemahan") },
                                        modifier = Modifier.testTag("toggle_translation_chip"),
                                    )
                                } else {
                                    Text(
                                        text = "Ukuran Teks Mushaf",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        onUpdateReaderPrefs(
                                            (uiState.arabicFontSp - 2f).coerceAtLeast(22f),
                                            uiState.showLatin,
                                            uiState.showTranslation,
                                        )
                                    },
                                    modifier = Modifier.testTag("decrease_arabic_font_button"),
                                ) {
                                    Icon(Icons.Default.TextDecrease, contentDescription = "Perkecil huruf Arab")
                                }
                                Text(
                                    text = "${uiState.arabicFontSp.toInt()}",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                                IconButton(
                                    onClick = {
                                        onUpdateReaderPrefs(
                                            (uiState.arabicFontSp + 2f).coerceAtMost(42f),
                                            uiState.showLatin,
                                            uiState.showTranslation,
                                        )
                                    },
                                    modifier = Modifier.testTag("increase_arabic_font_button"),
                                ) {
                                    Icon(Icons.Default.TextIncrease, contentDescription = "Perbesar huruf Arab")
                                }
                            }
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                ) {
                    // Refined Emerald-Gold Surah Header Banner
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = EmeraldMidnight,
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(listOf(EmeraldMidnight, EmeraldPrimary))
                                    )
                                    .padding(horizontal = 20.dp, vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = detail.summary.nameArabic,
                                    fontFamily = AmiriArabic,
                                    fontSize = 30.sp,
                                    color = GoldLight,
                                )
                                Text(
                                    text = detail.summary.nameLatin,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = "${detail.summary.meaning}  •  ${detail.summary.revelationPlace}  •  ${detail.summary.totalAyah} Ayat",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                                if (detail.summary.number != 9 && detail.summary.number != 1) {
                                    HorizontalDivider(
                                        thickness = 0.8.dp,
                                        color = GoldAccent.copy(alpha = 0.45f),
                                        modifier = Modifier
                                            .fillMaxWidth(0.7f)
                                            .padding(vertical = 8.dp),
                                    )
                                    Text(
                                        text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                                        fontFamily = AmiriArabic,
                                        fontSize = 26.sp,
                                        textAlign = TextAlign.Center,
                                        color = GoldLight,
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.readerMode == QuranReaderMode.MUSHAF) {
                        item {
                            MushafPageCard(
                                detail = detail,
                                arabicFontSp = uiState.arabicFontSp,
                            )
                        }
                    } else {
                        items(detail.ayahs, key = { it.numberInSurah }) { ayah ->
                            val isBookmarked = uiState.bookmarkedAyahs.contains("${detail.summary.number}:${ayah.numberInSurah}")
                            val isLastRead = uiState.lastRead?.surahNumber == detail.summary.number &&
                                uiState.lastRead.ayahNumber == ayah.numberInSurah
                            val isPlayingAyah = uiState.audioState.activeUrl == ayah.audioUrl &&
                                ayah.audioUrl.isNotBlank() &&
                                (uiState.audioState.isPlaying || uiState.audioState.isPreparing)

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isLastRead) 1.5.dp else 1.dp,
                                    color = if (isLastRead) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ayah_card_${ayah.numberInSurah}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = ayah.numberInSurah.toString(),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (ayah.audioUrl.isNotBlank()) {
                                                IconButton(
                                                    onClick = {
                                                        onToggleAudio(
                                                            ayah.audioUrl,
                                                            "${detail.summary.nameLatin} Ayat ${ayah.numberInSurah}",
                                                            ayah.numberInSurah,
                                                        )
                                                    },
                                                    modifier = Modifier.testTag("play_ayah_${ayah.numberInSurah}"),
                                                ) {
                                                    Icon(
                                                        imageVector = if (isPlayingAyah) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                        contentDescription = stringResource(
                                                            if (isPlayingAyah) R.string.cd_pause_audio else R.string.cd_play_audio
                                                        ),
                                                        tint = MaterialTheme.colorScheme.primary,
                                                    )
                                                }
                                            }
                                            IconButton(
                                                onClick = {
                                                    onMarkLastRead(
                                                        detail.summary.number,
                                                        detail.summary.nameLatin,
                                                        ayah.numberInSurah,
                                                    )
                                                    onShowMessage("Ditandai terakhir dibaca: ${detail.summary.nameLatin} Ayat ${ayah.numberInSurah}")
                                                },
                                                modifier = Modifier.testTag("last_read_ayah_${ayah.numberInSurah}"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Tandai terakhir dibaca",
                                                    tint = if (isLastRead) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    onToggleAyahBookmark(detail.summary.number, ayah.numberInSurah)
                                                },
                                                modifier = Modifier.testTag("bookmark_ayah_${ayah.numberInSurah}"),
                                            ) {
                                                Icon(
                                                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                    contentDescription = stringResource(R.string.cd_bookmark),
                                                    tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    val text = "${detail.summary.nameLatin} Ayat ${ayah.numberInSurah}\n${ayah.arabic}\n${ayah.translationId}"
                                                    clipboard.setText(AnnotatedString(text))
                                                    onShowMessage("Ayat disalin ke papan klip")
                                                },
                                                modifier = Modifier.testTag("copy_ayah_${ayah.numberInSurah}"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ContentCopy,
                                                    contentDescription = stringResource(R.string.cd_copy),
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    val shareBody = "${detail.summary.nameLatin} (${detail.summary.number}:${ayah.numberInSurah})\n\n${ayah.arabic}\n\n\"${ayah.translationId}\"\n\n— Al-Quran Digital Adzani"
                                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                        action = Intent.ACTION_SEND
                                                        putExtra(Intent.EXTRA_TEXT, shareBody)
                                                        type = "text/plain"
                                                    }
                                                    context.startActivity(Intent.createChooser(sendIntent, "Bagikan Ayat"))
                                                },
                                                modifier = Modifier.testTag("share_ayah_${ayah.numberInSurah}"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Share,
                                                    contentDescription = stringResource(R.string.cd_share),
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = ayah.arabic,
                                        fontFamily = AmiriArabic,
                                        fontSize = uiState.arabicFontSp.sp,
                                        lineHeight = (uiState.arabicFontSp * 1.75f).sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth(),
                                    )

                                    if (uiState.showLatin && ayah.latin.isNotBlank()) {
                                        Text(
                                            text = ayah.latin,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontStyle = FontStyle.Italic,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }

                                    if (uiState.showTranslation && ayah.translationId.isNotBlank()) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                        Text(
                                            text = ayah.translationId,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Surah spacer
                    item { Spacer(Modifier.height(8.dp)) }
                }

                // Bottom Previous / Next Surah Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = onPreviousSurah,
                            enabled = detail.summary.number > 1,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("surah_prev_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Sebelumnya")
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        ) {
                            Text(
                                text = "${detail.summary.number} / 114",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }

                        Button(
                            onClick = onNextSurah,
                            enabled = detail.summary.number < 114,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("surah_next_button"),
                        ) {
                            Text("Berikutnya")
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MushafPageCard(
    detail: SurahDetail,
    arabicFontSp: Float,
) {
    val accentColor = GoldAccent
    val mushafText = remember(detail) {
        buildAnnotatedString {
            detail.ayahs.forEachIndexed { idx, ayah ->
                append(ayah.arabic.trim())
                append(" ")
                withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Bold)) {
                    append("﴿${toArabicDigits(ayah.numberInSurah)}﴾")
                }
                if (idx < detail.ayahs.lastIndex) append(" ")
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = mushafText,
                fontFamily = AmiriArabic,
                fontSize = arabicFontSp.sp,
                lineHeight = (arabicFontSp * 1.9f).sp,
                textAlign = TextAlign.Justify,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
            )
        }
    }
}

private fun toArabicDigits(number: Int): String {
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
    }.joinToString("")
}
