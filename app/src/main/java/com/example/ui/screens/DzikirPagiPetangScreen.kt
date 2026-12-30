package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.RawRes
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WbSunny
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.notifications.DzikirAudioPlayer
import com.example.notifications.DzikirAudioTrack
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import java.time.LocalTime

private enum class DzikirSession(val label: String, val timeNote: String) {
    PAGI("Dzikir Pagi", "Dibaca setelah Subuh hingga terbit matahari"),
    PETANG("Dzikir Petang", "Dibaca setelah Ashar hingga terbenam matahari"),
}

private data class DzikirItem(
    val id: String,
    val title: String,
    val targetCount: Int,
    @RawRes val audioMorningRes: Int,
    @RawRes val audioEveningRes: Int = audioMorningRes,
    val arabicMorning: String,
    val arabicEvening: String = arabicMorning,
    val latinMorning: String,
    val latinEvening: String = latinMorning,
    val translationMorning: String,
    val translationEvening: String = translationMorning,
    val virtue: String,
)

private val dzikirPagiPetangItems = listOf(
    DzikirItem(
        id = "ayat_kursi",
        title = "Ayat Kursi (QS. Al-Baqarah: 255)",
        targetCount = 1,
        audioMorningRes = R.raw.dzikir_ayat_kursi,
        arabicMorning = "اَللّٰهُ لَآ اِلٰهَ اِلَّا هُوَ الْحَيُّ الْقَيُّوْمُۚ لَا تَأْخُذُهٗ سِنَةٌ وَّلَا نَوْمٌۗ لَهٗ مَا فِى السَّمٰوٰتِ وَمَا فِى الْاَرْضِۗ مَنْ ذَا الَّذِيْ يَشْفَعُ عِنْدَهٗٓ اِلَّا بِاِذْنِهٖۗ يَعْلَمُ مَا بَيْنَ اَيْدِيْهِمْ وَمَا خَلْفَهُمْۚ وَلَا يُحِيْطُوْنَ بِشَيْءٍ مِّنْ عِلْمِهٖٓ اِلَّا بِمَا شَاۤءَۚ وَسِعَ كُرْسِيُّهُ السَّمٰوٰتِ وَالْاَرْضَۚ وَلَا يَـُٔوْدُهٗ حِفْظُهُمَاۚ وَهُوَ الْعَلِيُّ الْعَظِيْمُ",
        latinMorning = "Allāhu lā ilāha illā huwal-ḥayyul-qayyūm, lā ta'khużuhū sinatuw wa lā naum, lahū mā fis-samāwāti wa mā fil-arḍ...",
        translationMorning = "Allah, tidak ada tuhan selain Dia. Yang Mahahidup, yang terus-menerus mengurus (makhluk-Nya), tidak mengantuk dan tidak tidur...",
        virtue = "HR. Al-Hakim: Penjagaan Allah dari gangguan jin dan setan hingga petang/pagi berikutnya.",
    ),
    DzikirItem(
        id = "muawwidzat",
        title = "Al-Ikhlas, Al-Falaq & An-Naas",
        targetCount = 3,
        audioMorningRes = R.raw.dzikir_muawwidzat,
        arabicMorning = "قُلْ هُوَ اللّٰهُ اَحَدٌ ۝ قُلْ اَعُوْذُ بِرَبِّ الْفَلَقِ ۝ قُلْ اَعُوْذُ بِرَبِّ النَّاسِ",
        latinMorning = "Qul huwallāhu aḥad... • Qul a'ūżu birabbil-falaq... • Qul a'ūżu birabbin-nās...",
        translationMorning = "Bacalah Surah Al-Ikhlas, Al-Falaq, dan An-Naas masing-masing sebanyak 3 kali.",
        virtue = "HR. Abu Dawud & Tirmidzi: Mencukupi dan melindungi pembacanya dari segala keburukan.",
    ),
    DzikirItem(
        id = "sayyidul_istighfar",
        title = "Sayyidul Istighfar",
        targetCount = 1,
        audioMorningRes = R.raw.dzikir_sayyidul_istighfar,
        arabicMorning = "اَللّٰهُمَّ أَنْتَ رَبِّيْ لَا إِلٰهَ إِلَّا أَنْتَ خَلَقْتَنِيْ وَأَنَا عَبْدُكَ وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوْذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوْءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوْءُ بِذَنْبِيْ فَاغْفِرْ لِيْ فَإِنَّهُ لَا يَغْفِرُ الذُّنُوْبَ إِلَّا أَنْتَ",
        latinMorning = "Allāhumma anta rabbī lā ilāha illā anta khalaqtanī wa ana 'abduka wa ana 'alā 'ahdika wa wa'dika mastaṭa'tu, a'ūżu bika min syarri mā ṣana'tu, abū'u laka bini'matika 'alayya wa abū'u biżanbī fagfir lī fa innahū lā yagfiruż-żunūba illā anta.",
        translationMorning = "Ya Allah, Engkau adalah Tuhanku, tidak ada Tuhan yang berhak disembah selain Engkau. Engkau menciptakanku dan aku hamba-Mu...",
        virtue = "HR. Bukhari: Siapa membacanya dengan yakin lalu wafat di hari/malam itu, ia termasuk penghuni surga.",
    ),
    DzikirItem(
        id = "pembuka_waktu",
        title = "Dzikir Memasuki Waktu",
        targetCount = 1,
        audioMorningRes = R.raw.dzikir_pagi_pembuka,
        audioEveningRes = R.raw.dzikir_petang_pembuka,
        arabicMorning = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلّٰهِ وَالْحَمْدُ لِلّٰهِ، لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيْكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيْرٌ",
        arabicEvening = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلّٰهِ وَالْحَمْدُ لِلّٰهِ، لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيْكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيْرٌ",
        latinMorning = "Aṣbaḥnā wa aṣbaḥal-mulku lillāhi wal-ḥamdu lillāh, lā ilāha illallāhu waḥdahū lā syarīka lah, lahul-mulku wa lahul-ḥamdu wa huwa 'alā kulli syai'in qadīr.",
        latinEvening = "Amsainā wa amsal-mulku lillāhi wal-ḥamdu lillāh, lā ilāha illallāhu waḥdahū lā syarīka lah, lahul-mulku wa lahul-ḥamdu wa huwa 'alā kulli syai'in qadīr.",
        translationMorning = "Kami memasuki waktu pagi dan kerajaan hanya milik Allah, segala puji bagi Allah...",
        translationEvening = "Kami memasuki waktu petang dan kerajaan hanya milik Allah, segala puji bagi Allah...",
        virtue = "HR. Muslim: Memohon keberkahan hari serta berlindung dari kemalasan dan keburukan waktu.",
    ),
    DzikirItem(
        id = "radhitu",
        title = "Ikrar Ridha kepada Allah",
        targetCount = 3,
        audioMorningRes = R.raw.dzikir_radhitu,
        arabicMorning = "رَضِيْتُ بِاللّٰهِ رَبًّا، وَبِالْإِسْلَامِ دِيْنًا، وَبِمُحَمَّدٍ صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
        latinMorning = "Raḍītu billāhi rabbā, wa bil-islāmi dīnā, wa bi-Muḥammadin ṣallallāhu 'alaihi wa sallama nabiyyā.",
        translationMorning = "Aku ridha Allah sebagai Tuhanku, Islam sebagai agamaku, dan Muhammad SAW sebagai nabiku.",
        virtue = "HR. Ahmad & Abu Dawud: Allah berhak meridhainya di hari kiamat.",
    ),
    DzikirItem(
        id = "bismillah_ladzi",
        title = "Doa Perlindungan dari Bahaya",
        targetCount = 3,
        audioMorningRes = R.raw.dzikir_bismillah_ladzi,
        arabicMorning = "بِسْمِ اللّٰهِ الَّذِيْ لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيْعُ الْعَلِيْمُ",
        latinMorning = "Bismillāhillażī lā yaḍurru ma'asmihī syai'un fil-arḍi wa lā fis-samā'i wa huwas-samī'ul-'alīm.",
        translationMorning = "Dengan nama Allah yang bila disebut, segala sesuatu di bumi dan langit tidak akan berbahaya. Dialah Yang Maha Mendengar lagi Maha Mengetahui.",
        virtue = "HR. Abu Dawud & Tirmidzi: Terhindar dari musibah mendadak.",
    ),
    DzikirItem(
        id = "hasbiyallah",
        title = "Tawakal (Hasbiyallah)",
        targetCount = 7,
        audioMorningRes = R.raw.dzikir_hasbiyallah,
        arabicMorning = "حَسْبِيَ اللّٰهُ لَا إِلٰهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيْمِ",
        latinMorning = "Ḥasbiyallāhu lā ilāha illā huwa 'alaihi tawakkaltu wa huwa rabbul-'arsyil-'aẓīm.",
        translationMorning = "Cukuplah Allah bagiku; tidak ada tuhan selain Dia. Hanya kepada-Nya aku bertawakal dan Dia adalah Tuhan pemilik 'Arsy yang agung.",
        virtue = "HR. Abu Dawud: Allah mencukupi segala urusan dunia dan akhiratnya.",
    ),
    DzikirItem(
        id = "ya_hayyu",
        title = "Permohonan Pertolongan (Ya Hayyu)",
        targetCount = 1,
        audioMorningRes = R.raw.dzikir_ya_hayyu,
        arabicMorning = "يَا حَيُّ يَا قَيُّوْمُ بِرَحْمَتِكَ أَسْتَغِيْثُ، أَصْلِحْ لِيْ شَأْنِيْ كُلَّهُ وَلَا تَكِلْنِيْ إِلَى نَفْسِيْ طَرْفَةَ عَيْنٍ",
        latinMorning = "Yā Ḥayyu yā Qayyūm biraḥmatika astagīṡ, aṣliḥ lī sya'nī kullahū wa lā takilnī ilā nafsī ṭarfata 'ain.",
        translationMorning = "Wahai Tuhan Yang Maha Hidup lagi Maha Mengurus makhluk, dengan rahmat-Mu aku memohon pertolongan. Perbaikilah seluruh urusanku dan jangan serahkan diriku kepada hawa nafsuku sekejap mata pun.",
        virtue = "HR. Hakim: Wasiat Nabi kepada Fatimah RA untuk dibaca pagi dan petang.",
    ),
    DzikirItem(
        id = "tasbih_bihamdih",
        title = "Tasbih & Pujian (100×)",
        targetCount = 100,
        audioMorningRes = R.raw.dzikir_tasbih_bihamdih,
        arabicMorning = "سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ",
        latinMorning = "Subḥānallāhi wa biḥamdih.",
        translationMorning = "Maha Suci Allah dan segala puji bagi-Nya.",
        virtue = "HR. Muslim: Diampuni dosa-dosanya meski sebanyak buih di lautan dan tidak ada yang lebih utama darinya di hari kiamat.",
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DzikirPagiPetangScreen(
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptics = LocalHapticFeedback.current
    val audioPlayer = remember { DzikirAudioPlayer() }
    val audioState by audioPlayer.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose {
            audioPlayer.release()
        }
    }

    val defaultSession = remember {
        if (LocalTime.now().hour < 13) DzikirSession.PAGI else DzikirSession.PETANG
    }
    var selectedSession by remember { mutableStateOf(defaultSession) }
    val morningCounts = remember { mutableStateMapOf<String, Int>() }
    val eveningCounts = remember { mutableStateMapOf<String, Int>() }
    val activeCounts = if (selectedSession == DzikirSession.PAGI) morningCounts else eveningCounts

    val completedItems = dzikirPagiPetangItems.count { item ->
        (activeCounts[item.id] ?: 0) >= item.targetCount
    }
    val overallProgress = completedItems.toFloat() / dzikirPagiPetangItems.size.toFloat()

    val currentPlaylistTracks = remember(selectedSession) {
        dzikirPagiPetangItems.map { item ->
            DzikirAudioTrack(
                id = item.id,
                title = item.title,
                rawResId = if (selectedSession == DzikirSession.PAGI) item.audioMorningRes else item.audioEveningRes,
            )
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = stringResource(R.string.nav_dzikir_pagi_petang),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Bacaan Sunnah & Audio Dzikir Offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = {
                        audioPlayer.stop()
                        onBack()
                    },
                    modifier = Modifier.testTag("dzikir_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
            },
            actions = {
                TextButton(
                    onClick = { activeCounts.clear() },
                    modifier = Modifier.testTag("dzikir_reset_button"),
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
                // Session Switcher, Playlist Audio Button & Progress Header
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
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                DzikirSession.entries.forEach { session ->
                                    val selected = selectedSession == session
                                    Surface(
                                        onClick = {
                                            if (selectedSession != session) {
                                                audioPlayer.stop()
                                                selectedSession = session
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) GoldAccent else Color.White.copy(alpha = 0.12f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("dzikir_session_${session.name.lowercase()}"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            Icon(
                                                imageVector = if (session == DzikirSession.PAGI) {
                                                    Icons.Default.WbSunny
                                                } else {
                                                    Icons.Default.NightsStay
                                                },
                                                contentDescription = null,
                                                tint = if (selected) EmeraldMidnight else Color.White,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = session.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) EmeraldMidnight else Color.White,
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = selectedSession.timeNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldLight,
                            )

                            // Play All Sequential Audio Button
                            Button(
                                onClick = {
                                    if (audioState.isPlaylistMode && audioState.isActive) {
                                        audioPlayer.togglePauseResume()
                                    } else {
                                        audioPlayer.startPlaylist(
                                            context,
                                            currentPlaylistTracks,
                                            0,
                                            onError = { onShowMessage("Audio dzikir tidak dapat diputar saat ini") },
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
                                    .testTag("dzikir_play_all_button"),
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
                                    text = when {
                                        audioState.isPlaylistMode && audioState.isPlaying -> "Jeda Putar Semua (${selectedSession.label})"
                                        audioState.isPlaylistMode && audioState.isPaused -> "Lanjutkan Audio ${selectedSession.label}"
                                        else -> "Putar Audio ${selectedSession.label} Berurutan"
                                    },
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Progres ${selectedSession.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = "$completedItems dari ${dzikirPagiPetangItems.size} bacaan",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldLight,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { overallProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = GoldLight,
                                    trackColor = Color.White.copy(alpha = 0.2f),
                                )
                            }
                        }
                    }
                }

                items(dzikirPagiPetangItems, key = { it.id }) { item ->
                    val currentCount = activeCounts[item.id] ?: 0
                    val isDone = currentCount >= item.targetCount
                    val isThisAudioActive = audioState.currentTrackId == item.id
                    val isThisPlaying = isThisAudioActive && audioState.isPlaying
                    val arabicText = if (selectedSession == DzikirSession.PAGI) item.arabicMorning else item.arabicEvening
                    val latinText = if (selectedSession == DzikirSession.PAGI) item.latinMorning else item.latinEvening
                    val translationText = if (selectedSession == DzikirSession.PAGI) item.translationMorning else item.translationEvening
                    val trackRes = if (selectedSession == DzikirSession.PAGI) item.audioMorningRes else item.audioEveningRes

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = when {
                            isThisAudioActive -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
                            isDone -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (isThisAudioActive || isDone) 1.5.dp else 1.dp,
                            color = when {
                                isThisAudioActive -> GoldAccent
                                isDone -> EmeraldPrimary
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
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (isThisAudioActive) {
                                        Text(
                                            text = if (isThisPlaying) "Sedang memutar suara dzikir..." else "Audio dzikir dijeda",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            audioPlayer.toggleSingle(
                                                context,
                                                DzikirAudioTrack(
                                                    id = item.id,
                                                    title = item.title,
                                                    rawResId = trackRes,
                                                ),
                                                onError = { onShowMessage("Audio dzikir tidak dapat diputar saat ini") },
                                            )
                                        },
                                        modifier = Modifier.testTag("play_dzikir_${item.id}"),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isThisAudioActive) GoldAccent else MaterialTheme.colorScheme.primaryContainer
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = if (isThisPlaying) Icons.Default.Pause else Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = if (isThisPlaying) "Jeda audio ${item.title}" else "Putar audio ${item.title}",
                                                tint = if (isThisAudioActive) EmeraldMidnight else EmeraldPrimary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            clipboard.setText(
                                                AnnotatedString("${item.title}\n$arabicText\n$latinText\n\"$translationText\"")
                                            )
                                            onShowMessage("Bacaan dzikir disalin")
                                        },
                                        modifier = Modifier.testTag("copy_dzikir_${item.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = stringResource(R.string.cd_copy),
                                            tint = MaterialTheme.colorScheme.primary,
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
                                        text = arabicText,
                                        fontFamily = AmiriArabic,
                                        fontSize = 23.sp,
                                        lineHeight = 38.sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Text(
                                        text = latinText,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = "\"$translationText\"",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }

                            Text(
                                text = item.virtue,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            // Interactive Tap-to-Count Badge
                            Surface(
                                onClick = {
                                    val next = (currentCount + 1).coerceAtMost(item.targetCount)
                                    activeCounts[item.id] = next
                                    haptics.performHapticFeedback(
                                        if (next >= item.targetCount) HapticFeedbackType.LongPress
                                        else HapticFeedbackType.TextHandleMove
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDone) EmeraldPrimary else MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("dzikir_tap_${item.id}"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.TouchApp,
                                        contentDescription = null,
                                        tint = if (isDone) Color.White else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isDone) {
                                            "Selesai (${item.targetCount}/${item.targetCount}×)"
                                        } else {
                                            "Ketuk Hitung: $currentCount / ${item.targetCount}×"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDone) Color.White else MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Mini Audio Player Bar
        AnimatedVisibility(visible = audioState.isActive) {
            Surface(
                color = EmeraldMidnight,
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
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
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = GoldLight,
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = audioState.currentTitle ?: "Audio Dzikir",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (audioState.isPlaylistMode) {
                                    "Putar berurutan ${audioState.currentIndex + 1}/${audioState.totalTracks}"
                                } else {
                                    selectedSession.label
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldLight,
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (audioState.isPlaylistMode) {
                            IconButton(
                                onClick = audioPlayer::previousTrack,
                                modifier = Modifier.testTag("dzikir_audio_prev"),
                            ) {
                                Icon(Icons.Default.SkipPrevious, contentDescription = "Sebelumnya", tint = Color.White)
                            }
                        }
                        IconButton(
                            onClick = audioPlayer::togglePauseResume,
                            modifier = Modifier.testTag("dzikir_audio_play_pause"),
                        ) {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (audioState.isPlaying) "Jeda" else "Putar",
                                tint = GoldLight,
                            )
                        }
                        if (audioState.isPlaylistMode) {
                            IconButton(
                                onClick = audioPlayer::nextTrack,
                                modifier = Modifier.testTag("dzikir_audio_next"),
                            ) {
                                Icon(Icons.Default.SkipNext, contentDescription = "Berikutnya", tint = Color.White)
                            }
                        }
                        IconButton(
                            onClick = audioPlayer::stop,
                            modifier = Modifier.testTag("dzikir_audio_stop"),
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = "Hentikan", tint = Color(0xFFFF8A80))
                        }
                    }
                }
            }
        }
    }
}
