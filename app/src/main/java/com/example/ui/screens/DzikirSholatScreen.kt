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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.annotation.RawRes
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.notifications.IbadahAudioManager
import com.example.notifications.IbadahAudioTrack
import com.example.ui.components.IbadahAudioIconButton
import com.example.ui.components.IbadahAudioPlayerBar
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight

private data class AfterPrayerStep(
    val id: String,
    val title: String,
    val target: Int,
    @RawRes val audioResId: Int,
    val arabic: String,
    val latin: String,
    val translation: String,
    val reference: String,
)

private val afterPrayerSteps = listOf(
    AfterPrayerStep(
        id = "istighfar",
        title = "Istighfar Setelah Salam",
        target = 3,
        audioResId = R.raw.wirid_istighfar,
        arabic = "أَسْتَغْفِرُ اللّٰهَ",
        latin = "Astaghfirullāh (3×)",
        translation = "Aku memohon ampun kepada Allah.",
        reference = "HR. Muslim no. 591",
    ),
    AfterPrayerStep(
        id = "antasalam",
        title = "Doa Keselamatan (Allahumma Antas-Salam)",
        target = 1,
        audioResId = R.raw.wirid_antasalam,
        arabic = "اَللّٰهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
        latin = "Allāhumma antas-salām wa minkas-salām, tabārakta yā żal-jalāli wal-ikrām.",
        translation = "Ya Allah, Engkau Maha Pemberi keselamatan dan dari-Mu keselamatan. Maha Suci Engkau wahai Pemilik keagungan dan kemuliaan.",
        reference = "HR. Muslim no. 591",
    ),
    AfterPrayerStep(
        id = "tahlil_tauhid",
        title = "Kalimat Tauhid & Keteguhan",
        target = 1,
        audioResId = R.raw.wirid_tahlil_tauhid,
        arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيْكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيْرٌ، اَللّٰهُمَّ لَا مَانِعَ لِمَا أَعْطَيْتَ وَلَا مُعْطِيَ لِمَا مَنَعْتَ وَلَا يَنْفَعُ ذَا الْجَدِّ مِنْكَ الْجَدُّ",
        latin = "Lā ilāha illallāhu waḥdahū lā syarīka lah, lahul-mulku wa lahul-ḥamdu wa huwa 'alā kulli syai'in qadīr. Allāhumma lā māni'a limā a'ṭaita wa lā mu'ṭiya limā mana'ta wa lā yanfa'u żal-jaddi minkal-jadd.",
        translation = "Tiada tuhan selain Allah Yang Maha Esa, tidak ada sekutu bagi-Nya. Milik-Nya kerajaan dan pujian, Dia Mahakuasa atas segala sesuatu...",
        reference = "HR. Bukhari & Muslim",
    ),
    AfterPrayerStep(
        id = "ayat_kursi_sholat",
        title = "Membaca Ayat Kursi",
        target = 1,
        audioResId = R.raw.dzikir_ayat_kursi,
        arabic = "اَللّٰهُ لَآ اِلٰهَ اِلَّا هُوَ الْحَيُّ الْقَيُّوْمُۚ لَا تَأْخُذُهٗ سِنَةٌ وَّلَا نَوْمٌۗ ...",
        latin = "Allāhu lā ilāha illā huwal-ḥayyul-qayyūm... (QS. Al-Baqarah: 255)",
        translation = "Siapa yang membacanya setiap selesai sholat fardhu, tidak ada yang menghalanginya masuk surga selain kematian.",
        reference = "HR. An-Nasa'i (Shahih)",
    ),
    AfterPrayerStep(
        id = "tasbih_33",
        title = "Tasbih",
        target = 33,
        audioResId = R.raw.wirid_tasbih,
        arabic = "سُبْحَانَ اللّٰهِ",
        latin = "Subḥānallāh (33×)",
        translation = "Maha Suci Allah.",
        reference = "HR. Muslim no. 597",
    ),
    AfterPrayerStep(
        id = "tahmid_33",
        title = "Tahmid",
        target = 33,
        audioResId = R.raw.wirid_tahmid,
        arabic = "اَلْحَمْدُ لِلّٰهِ",
        latin = "Alḥamdulillāh (33×)",
        translation = "Segala puji bagi Allah.",
        reference = "HR. Muslim no. 597",
    ),
    AfterPrayerStep(
        id = "takbir_33",
        title = "Takbir",
        target = 33,
        audioResId = R.raw.wirid_takbir,
        arabic = "اَللّٰهُ أَكْبَرُ",
        latin = "Allāhu Akbar (33×)",
        translation = "Allah Maha Besar.",
        reference = "HR. Muslim no. 597",
    ),
    AfterPrayerStep(
        id = "penggenap_100",
        title = "Tahlil Penggenap Ke-100",
        target = 1,
        audioResId = R.raw.wirid_penggenap_100,
        arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيْكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيْرٌ",
        latin = "Lā ilāha illallāhu waḥdahū lā syarīka lah, lahul-mulku wa lahul-ḥamdu wa huwa 'alā kulli syai'in qadīr.",
        translation = "Diampuni dosa-dosanya walaupun sebanyak buih di lautan.",
        reference = "HR. Muslim no. 597",
    ),
    AfterPrayerStep(
        id = "doa_bada_sholat",
        title = "Doa Kebaikan Dunia Akhirat & Ibadah",
        target = 1,
        audioResId = R.raw.wirid_doa_bada,
        arabic = "اَللّٰهُمَّ أَعِنِّيْ عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ ۝ رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
        latin = "Allāhumma a'innī 'alā żikrika wa syukrika wa ḥusni 'ibādatik. Rabbanā ātinā fid-dunyā ḥasanatan wa fil-ākhirati ḥasanatan wa qinā 'ażāban-nār.",
        translation = "Ya Allah, bantulah aku untuk mengingat-Mu, bersyukur kepada-Mu, dan memperbagus ibadah kepada-Mu. Ya Tuhan kami, berilah kami kebaikan di dunia dan akhirat serta lindungilah kami dari azab neraka.",
        reference = "HR. Abu Dawud & QS. Al-Baqarah: 201",
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DzikirSholatScreen(
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptics = LocalHapticFeedback.current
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

    val counts = remember { mutableStateMapOf<String, Int>() }
    val completedCount = afterPrayerSteps.count { (counts[it.id] ?: 0) >= it.target }
    val progress = completedCount.toFloat() / afterPrayerSteps.size.toFloat()

    val playlistTracks = remember {
        afterPrayerSteps.map { step ->
            IbadahAudioTrack(
                id = step.id,
                title = step.title,
                rawResId = step.audioResId,
                ttsArabicText = step.arabic,
                ttsIndonesianText = step.translation,
            )
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = stringResource(R.string.nav_dzikir_sholat),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Wirid, Audio Bacaan & Doa Setelah Sholat Fardhu",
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
                    modifier = Modifier.testTag("dzikir_sholat_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
            },
            actions = {
                TextButton(
                    onClick = { counts.clear() },
                    modifier = Modifier.testTag("dzikir_sholat_reset_button"),
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reset")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        )

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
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
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Progres Wirid Ba'da Sholat",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "$completedCount / ${afterPrayerSteps.size}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldLight,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = GoldLight,
                                trackColor = Color.White.copy(alpha = 0.2f),
                            )
                            Button(
                                onClick = {
                                    if (audioState.isPlaylistMode && audioState.isActive) {
                                        audioManager.togglePauseResume()
                                    } else {
                                        audioManager.startPlaylist(
                                            context,
                                            playlistTracks,
                                            0,
                                            onUnavailable = { onShowMessage("Audio wirid tidak dapat diputar saat ini") },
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
                                    .testTag("dzikir_sholat_play_all"),
                            ) {
                                Icon(
                                    imageVector = if (audioState.isPlaylistMode && audioState.isPlaying) {
                                        Icons.Default.Pause
                                    } else {
                                        Icons.Default.PlaylistPlay
                                    },
                                    contentDescription = null,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (audioState.isPlaylistMode && audioState.isPlaying) {
                                        "Jeda Audio Wirid Berurutan"
                                    } else {
                                        "Putar Semua Wirid Ba'da Sholat"
                                    },
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                itemsIndexed(afterPrayerSteps, key = { _, step -> step.id }) { index, step ->
                    val current = counts[step.id] ?: 0
                    val done = current >= step.target
                    val isAudioActive = audioState.currentTrackId == step.id
                    val isAudioPlaying = isAudioActive && audioState.isPlaying

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = when {
                            isAudioActive -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                            done -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (isAudioActive || done) 1.5.dp else 1.dp,
                            color = when {
                                isAudioActive -> GoldAccent
                                done -> EmeraldPrimary
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldPrimary),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(step.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(step.reference, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IbadahAudioIconButton(
                                    isActive = isAudioActive,
                                    isPlaying = isAudioPlaying,
                                    isPreparing = isAudioActive && audioState.isPreparing,
                                    contentDescription = "Putar audio ${step.title}",
                                    onClick = {
                                        audioManager.toggleSingle(
                                            context,
                                            IbadahAudioTrack(
                                                id = step.id,
                                                title = step.title,
                                                rawResId = step.audioResId,
                                                ttsArabicText = step.arabic,
                                                ttsIndonesianText = step.translation,
                                            ),
                                            onUnavailable = { onShowMessage("Audio wirid tidak dapat diputar saat ini") },
                                        )
                                    },
                                    testTag = "play_wirid_${step.id}",
                                )
                                IconButton(
                                    onClick = {
                                        clipboard.setText(
                                            AnnotatedString("${step.title}\n${step.arabic}\n${step.latin}\n\"${step.translation}\"")
                                        )
                                        onShowMessage("Bacaan wirid disalin")
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = stringResource(R.string.cd_copy),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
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
                                        text = step.arabic,
                                        fontFamily = AmiriArabic,
                                        fontSize = 23.sp,
                                        lineHeight = 38.sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Text(
                                        text = step.latin,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = "\"${step.translation}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    val next = (current + 1).coerceAtMost(step.target)
                                    counts[step.id] = next
                                    haptics.performHapticFeedback(
                                        if (next >= step.target) HapticFeedbackType.LongPress
                                        else HapticFeedbackType.TextHandleMove
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (done) EmeraldPrimary else MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("wirid_tap_${step.id}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.TouchApp,
                                        contentDescription = null,
                                        tint = if (done) Color.White else EmeraldPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (done) "Selesai (${step.target}×)" else "Ketuk Hitung: $current / ${step.target}×",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (done) Color.White else EmeraldPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        IbadahAudioPlayerBar(
            audioState = audioState,
            subtitleFallback = "Wirid Ba'da Sholat",
            onTogglePauseResume = audioManager::togglePauseResume,
            onPrevious = audioManager::previousTrack,
            onNext = audioManager::nextTrack,
            onStop = audioManager::stop,
        )
    }
}
