package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.RawRes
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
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

private data class SholawatEntry(
    val id: String,
    val title: String,
    val virtue: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    @RawRes val audioResId: Int? = null,
)

private val sholawatList = listOf(
    SholawatEntry(
        id = "ibrahimiyah",
        title = "Shalawat Ibrahimiyah (Paling Utama)",
        virtue = "Bacaan shalawat paling shahih yang diajarkan langsung Rasulullah SAW di tasyahud sholat.",
        arabic = "اَللّٰهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيْمَ وَعَلَى آلِ إِبْرَاهِيْمَ، إِنَّكَ حَمِيْدٌ مَجِيْدٌ",
        latin = "Allāhumma ṣalli 'alā Muḥammadin wa 'alā āli Muḥammad, kamā ṣallaita 'alā Ibrāhīma wa 'alā āli Ibrāhīm, innaka ḥamīdum majīd.",
        translation = "Ya Allah, limpahkanlah rahmat kepada Nabi Muhammad dan keluarga beliau, sebagaimana Engkau melimpahkan rahmat kepada Nabi Ibrahim dan keluarga beliau. Sesungguhnya Engkau Maha Terpuji lagi Maha Mulia.",
        audioResId = R.raw.sholawat_ibrahimiyah,
    ),
    SholawatEntry(
        id = "nariyah",
        title = "Shalawat Kamilah / Nariyah",
        virtue = "Dibaca sebagai tawassul doa kelapangan urusan, terlepas dari kesempitan, dan kemudahan hajat.",
        arabic = "اَللّٰهُمَّ صَلِّ صَلَاةً كَامِلَةً وَسَلِّمْ سَلَامًا تَامًّا عَلَى سَيِّدِنَا مُحَمَّدٍ الَّذِيْ تَنْحَلُّ بِهِ الْعُقَدُ وَتَنْفَرِجُ بِهِ الْكُرَبُ",
        latin = "Allāhumma ṣalli ṣalātan kāmilatan wa sallim salāman tāmmān 'alā sayyidinā Muḥammadinillażī tanḥallu bihil-'uqadu wa tanfariju bihil-kurab.",
        translation = "Ya Allah, limpahkanlah shalawat yang sempurna dan salam yang utuh kepada junjungan kami Nabi Muhammad, yang dengannya terurai segala ikatan kesulitan dan terlepas segala kesusahan.",
        audioResId = R.raw.sholawat_nariyah,
    ),
    SholawatEntry(
        id = "tibbil_qulub",
        title = "Shalawat Tibbil Qulub (Penawar Hati)",
        virtue = "Memohon kesembuhan rohani dan jasmani dengan keberkahan bershalawat kepada Nabi SAW.",
        arabic = "اَللّٰهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ طِبِّ الْقُلُوْبِ وَدَوَائِهَا، وَعَافِيَةِ الْأَبْدَانِ وَشِفَائِهَا، وَنُوْرِ الْأَبْصَارِ وَضِيَائِهَا",
        latin = "Allāhumma ṣalli 'alā sayyidinā Muḥammadin ṭibbil-qulūbi wa dawā'ihā, wa 'āfiyatil-abdāni wa syifā'ihā, wa nūril-abṣāri wa ḍiyā'ihā.",
        translation = "Ya Allah, limpahkanlah rahmat kepada junjungan kami Nabi Muhammad, penyembuh hati dan obatnya, penyehat badan dan kesembuhannya, serta cahaya penglihatan dan sinarnya.",
        audioResId = R.raw.sholawat_tibbil_qulub,
    ),
    SholawatEntry(
        id = "jibril",
        title = "Shalawat Jibril (Ringkas & Penuh Berkah)",
        virtue = "Mudah diamalkan 100× setiap hari Jum'at untuk mengundang rahmat Allah dan kecintaan Rasulullah SAW.",
        arabic = "صَلَّى اللّٰهُ عَلَى مُحَمَّدٍ",
        latin = "Ṣallallāhu 'alā Muḥammad.",
        translation = "Semoga Allah melimpahkan rahmat atas Nabi Muhammad.",
        audioResId = R.raw.sholawat_jibril,
    ),
)

private val sunnahJumatChecklist = listOf(
    "jumat_mandi" to "Mandi Sunnah Jum'at & Memakai Pakaian Terbaik",
    "jumat_siwak" to "Memotong Kuku, Bersiwak & Memakai Wewangian",
    "jumat_kahfi" to "Membaca Surah Al-Kahfi (Malam/Hari Jum'at)",
    "jumat_sholawat" to "Memperbanyak Shalawat kepada Nabi SAW",
    "jumat_bersegera" to "Bersegera Menuju Masjid & Mendengarkan Khutbah",
    "jumat_doa_sore" to "Memperbanyak Doa Menjelang Maghrib (Waktu Mustajab)",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SholawatJumatScreen(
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

    BackHandler(
        onBack = {
            audioManager.stop()
            onBack()
        }
    )

    val checklistState = remember { mutableStateMapOf<String, Boolean>() }
    val doneCount = sunnahJumatChecklist.count { checklistState[it.first] == true }

    val playlistTracks = remember {
        sholawatList.map { s ->
            IbadahAudioTrack(
                id = "sholawat_${s.id}",
                title = s.title,
                rawResId = s.audioResId,
                ttsArabicText = s.arabic,
                ttsIndonesianText = "${s.title}. ${s.translation}",
                preferArabicTts = true,
            )
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = stringResource(R.string.nav_sholawat_jumat),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Kumpulan Shalawat Nabi & Amalan Hari Jum'at",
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
                    modifier = Modifier.testTag("sholawat_back_button"),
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
                                    Brush.verticalGradient(
                                        listOf(EmeraldMidnight, EmeraldPrimary.copy(alpha = 0.88f))
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "إِنَّ اللَّهَ وَمَلَائِكَتَهُ يُصَلُّونَ عَلَى النَّبِيِّ",
                                fontFamily = AmiriArabic,
                                fontSize = 24.sp,
                                color = GoldLight,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = "QS. Al-Ahzab: 56 — Perbanyak shalawat di setiap waktu, terutama di hari Jum'at sayyidul ayyam.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center,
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
                                            onUnavailable = { onShowMessage("Audio shalawat tidak dapat diputar saat ini") },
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
                                    .testTag("sholawat_play_all_button"),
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
                                        "Jeda Shalawat Berurutan"
                                    } else {
                                        "Putar Semua Shalawat Berurutan"
                                    },
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                // Sunnah Hari Jum'at Checklist Card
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Checklist Sunnah Hari Jum'at",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "$doneCount/${sunnahJumatChecklist.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { doneCount.toFloat() / sunnahJumatChecklist.size.toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                            )
                            sunnahJumatChecklist.forEach { (id, label) ->
                                val checked = checklistState[id] == true
                                Surface(
                                    onClick = { checklistState[id] = !checked },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (checked) EmeraldPrimary else MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Bacaan Shalawat Nabi Lengkap dengan Audio",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }

                items(sholawatList, key = { it.id }) { item ->
                    val trackId = "sholawat_${item.id}"
                    val isActive = audioState.currentTrackId == trackId
                    val isPlaying = isActive && audioState.isPlaying

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isActive) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isActive) 1.5.dp else 1.dp,
                            color = if (isActive) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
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
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                )
                                IbadahAudioIconButton(
                                    isActive = isActive,
                                    isPlaying = isPlaying,
                                    isPreparing = isActive && audioState.isPreparing,
                                    contentDescription = "Putar audio ${item.title}",
                                    onClick = {
                                        audioManager.toggleSingle(
                                            context,
                                            IbadahAudioTrack(
                                                id = trackId,
                                                title = item.title,
                                                rawResId = item.audioResId,
                                                ttsArabicText = item.arabic,
                                                ttsIndonesianText = "${item.title}. ${item.translation}",
                                                preferArabicTts = true,
                                            ),
                                            onUnavailable = { onShowMessage("Audio shalawat tidak dapat diputar saat ini") },
                                        )
                                    },
                                    testTag = "play_sholawat_${item.id}",
                                )
                                IconButton(
                                    onClick = {
                                        clipboard.setText(
                                            AnnotatedString("${item.title}\n${item.arabic}\n${item.latin}\n\"${item.translation}\"")
                                        )
                                        onShowMessage("${item.title} disalin")
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = stringResource(R.string.cd_copy),
                                        tint = EmeraldPrimary,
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
                                        text = item.arabic,
                                        fontFamily = AmiriArabic,
                                        fontSize = 23.sp,
                                        lineHeight = 38.sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Text(
                                        text = item.latin,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = EmeraldPrimary,
                                    )
                                    Text(
                                        text = "\"${item.translation}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }

                            Text(
                                text = item.virtue,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }

        IbadahAudioPlayerBar(
            audioState = audioState,
            subtitleFallback = "Audio Shalawat Nabi",
            onTogglePauseResume = audioManager::togglePauseResume,
            onPrevious = audioManager::previousTrack,
            onNext = audioManager::nextTrack,
            onStop = audioManager::stop,
        )
    }
}
