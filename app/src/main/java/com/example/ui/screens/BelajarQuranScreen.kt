package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.notifications.IbadahAudioManager
import com.example.notifications.IbadahAudioState
import com.example.notifications.IbadahAudioTrack
import com.example.ui.components.IbadahAudioIconButton
import com.example.ui.components.IbadahAudioPlayerBar
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight

private enum class BelajarQuranTab(val label: String) {
    HIJAIYAH("Hijaiyah"),
    HARAKAT("Harakat"),
    TAJWID("Tajwid"),
    IQRO("Iqro Dasar"),
}

private enum class HarakatMode(val label: String, val mark: String, val suffix: String) {
    POLOS("Polos", "", ""),
    FATHAH("Fathah", "\u064E", "a"),
    KASRAH("Kasrah", "\u0650", "i"),
    DHAMMAH("Dhammah", "\u064F", "u"),
}

private data class HijaiyahLetter(
    val char: String,
    val arabicName: String,
    val name: String,
    val soundBase: String,
    val makhraj: String,
)

private data class QuranRuleLesson(
    val id: String,
    val badge: String,
    val title: String,
    val description: String,
    val exampleArabic: String,
    val speechArabic: String,
    val exampleLatin: String,
)

private data class IqroDrill(
    val id: String,
    val level: String,
    val arabic: String,
    val speechArabic: String,
    val latin: String,
    val tip: String,
)

private val hijaiyahLetters = listOf(
    HijaiyahLetter("ا", "أَلِفْ", "Alif", "a", "Rongga mulut (Al-Jauf) / hamzah di pangkal tenggorokan"),
    HijaiyahLetter("ب", "بَاءْ", "Ba", "b", "Menempelkan kedua bibir (Asy-Syafatan)"),
    HijaiyahLetter("ت", "تَاءْ", "Ta", "t", "Ujung lidah mengenai pangkal gigi seri atas"),
    HijaiyahLetter("ث", "ثَاءْ", "Tsa", "ts", "Ujung lidah mengenai ujung gigi seri atas (lembut)"),
    HijaiyahLetter("ج", "جِيْمْ", "Jim", "j", "Tengah lidah mengenai langit-langit atas"),
    HijaiyahLetter("ح", "حَاءْ", "Ha", "ḥ", "Tengah tenggorokan (jernih & bersih)"),
    HijaiyahLetter("خ", "خَاءْ", "Kha", "kh", "Ujung tenggorokan bagian atas (sedikit tebal)"),
    HijaiyahLetter("د", "دَالْ", "Dal", "d", "Ujung lidah mengenai pangkal gigi seri atas"),
    HijaiyahLetter("ذ", "ذَالْ", "Dzal", "dz", "Ujung lidah mengenai ujung gigi seri atas"),
    HijaiyahLetter("ر", "رَاءْ", "Ra", "r", "Ujung lidah dekat gusi atas (bergetar lembut)"),
    HijaiyahLetter("ز", "زَايْ", "Zai", "z", "Ujung lidah dekat gigi seri bawah (mendesis)"),
    HijaiyahLetter("س", "سِيْنْ", "Sin", "s", "Ujung lidah dekat gigi seri bawah (ringan)"),
    HijaiyahLetter("ش", "شِيْنْ", "Syin", "sy", "Tengah lidah menghadap langit-langit (menyebar)"),
    HijaiyahLetter("ص", "صَادْ", "Shad", "ṣ", "Ujung lidah + pangkal lidah terangkat (tebal)"),
    HijaiyahLetter("ض", "ضَادْ", "Dhad", "ḍ", "Sisi lidah menempel geraham atas (tebal)"),
    HijaiyahLetter("ط", "طَاءْ", "Tha", "ṭ", "Ujung lidah ke pangkal gigi atas (tebal & kuat)"),
    HijaiyahLetter("ظ", "ظَاءْ", "Zha", "ẓ", "Ujung lidah ke ujung gigi seri atas (tebal)"),
    HijaiyahLetter("ع", "عَيْنْ", "Ain", "'", "Tengah tenggorokan (tekanan lembut)"),
    HijaiyahLetter("غ", "غَيْنْ", "Ghain", "gh", "Ujung tenggorokan bagian atas"),
    HijaiyahLetter("ف", "فَاءْ", "Fa", "f", "Ujung gigi seri atas mengenai bibir bawah dalam"),
    HijaiyahLetter("ق", "قَافْ", "Qaf", "q", "Pangkal lidah mengenai langit-langit lunak"),
    HijaiyahLetter("ك", "كَافْ", "Kaf", "k", "Pangkal lidah sedikit di depan Qaf"),
    HijaiyahLetter("ل", "لَامْ", "Lam", "l", "Tepi lidah mengenai gusi atas"),
    HijaiyahLetter("م", "مِيْمْ", "Mim", "m", "Menempelkan kedua bibir dengan lembut"),
    HijaiyahLetter("ن", "نُوْنْ", "Nun", "n", "Ujung lidah mengenai gusi atas"),
    HijaiyahLetter("و", "وَاوْ", "Wawu", "w", "Membulatkan kedua bibir"),
    HijaiyahLetter("ه", "هَاءْ", "Ha Besar", "h", "Pangkal tenggorokan (dada)"),
    HijaiyahLetter("ء", "هَمْزَةْ", "Hamzah", "'", "Pangkal tenggorokan (tegas)"),
    HijaiyahLetter("ي", "يَاءْ", "Ya", "y", "Tengah lidah mengenai langit-langit"),
)

private fun displayHijaiyahArabic(letter: HijaiyahLetter, mode: HarakatMode): String {
    if (mode == HarakatMode.POLOS) return letter.char
    return when (letter.char) {
        "ا" -> when (mode) {
            HarakatMode.FATHAH -> "أَ"
            HarakatMode.KASRAH -> "إِ"
            HarakatMode.DHAMMAH -> "أُ"
            HarakatMode.POLOS -> "ا"
        }
        "ء" -> when (mode) {
            HarakatMode.FATHAH -> "أَ"
            HarakatMode.KASRAH -> "إِ"
            HarakatMode.DHAMMAH -> "أُ"
            HarakatMode.POLOS -> "ء"
        }
        else -> letter.char + mode.mark
    }
}

private fun hijaiyahSpeechArabic(letter: HijaiyahLetter, mode: HarakatMode): String {
    return if (mode == HarakatMode.POLOS) {
        letter.arabicName
    } else {
        // Combine letter name with its vocalized form so Arabic TTS pronounces clearly
        val form = displayHijaiyahArabic(letter, mode)
        "$form، ${form}"
    }
}

private fun hijaiyahReadLatin(letter: HijaiyahLetter, mode: HarakatMode): String {
    if (mode == HarakatMode.POLOS) return letter.name
    if (letter.char == "ا" || letter.char == "ء") return mode.suffix
    return "${letter.soundBase}${mode.suffix}"
}

private val harakatLessons = listOf(
    QuranRuleLesson("h_fathah", "ـَ", "Fathah", "Garis di atas huruf — dibaca vokal 'a' dengan mulut terbuka.", "بَ   تَ   ثَ", "بَ، تَ، ثَ", "Ba - Ta - Tsa"),
    QuranRuleLesson("h_kasrah", "ـِ", "Kasrah", "Garis di bawah huruf — dibaca vokal 'i' dengan rahang turun sedikit.", "بِ   تِ   ثِ", "بِ، تِ، ثِ", "Bi - Ti - Tsi"),
    QuranRuleLesson("h_dhammah", "ـُ", "Dhammah", "Tanda seperti wawu kecil di atas — dibaca vokal 'u' dengan bibir membulat.", "بُ   تُ   ثُ", "بُ، تُ، ثُ", "Bu - Tu - Tsu"),
    QuranRuleLesson("h_tanwin", "ـً ـٍ ـٌ", "Tanwin (An / In / Un)", "Garis ganda yang menambah bunyi 'n' mati di akhir huruf.", "بًا   بٍ   بٌ", "بًا، بٍ، بٌ", "Ban - Bin - Bun"),
    QuranRuleLesson("h_sukun", "ـْ", "Sukun (Mati)", "Tanda bulat/setengah lingkaran di atas — huruf dibaca mati.", "أَبْ   أَتْ   أَجْ", "أَبْ، أَتْ، أَجْ", "Ab - At - Aj"),
    QuranRuleLesson("h_tasydid", "ـّ", "Tasydid (Ganda)", "Menekankan huruf seolah ganda (huruf mati + huruf berharakat).", "أَبَّ   أَتَّ", "أَبَّ، أَتَّ", "Abba - Atta"),
    QuranRuleLesson("h_mad", "ـَا ـِيْ ـُوْ", "Mad Thabi'i (Panjang 2 Harakat)", "Alif setelah fathah, Ya sukun setelah kasrah, Wawu sukun setelah dhammah.", "قَالَ   قِيْلَ   يَقُوْلُ", "قَالَ، قِيْلَ، يَقُوْلُ", "Qāla - Qīla - Yaqūlu"),
)

private val tajwidLessons = listOf(
    QuranRuleLesson("t_izhar", "Nun Sukun / Tanwin", "Izhar Halqi", "Dibaca jelas tanpa dengung bila bertemu huruf tenggorokan (ء ه ع ح غ خ).", "مِنْ خَوْفٍ", "مِنْ خَوْفٍ", "Min khaufin"),
    QuranRuleLesson("t_idgham_bighunnah", "Nun Sukun / Tanwin", "Idgham Bighunnah", "Dimasukkan dengan dengung 2 harakat bila bertemu huruf ي ن م و.", "مَنْ يَعْمَلْ", "مَنْ يَعْمَلْ", "May ya'mal"),
    QuranRuleLesson("t_idgham_bilaghunnah", "Nun Sukun / Tanwin", "Idgham Bilaghunnah", "Dimasukkan tanpa dengung bila bertemu huruf ل atau ر.", "مِنْ رَبِّهِمْ", "مِنْ رَبِّهِمْ", "Mir rabbihim"),
    QuranRuleLesson("t_iqlab", "Nun Sukun / Tanwin", "Iqlab", "Berubah menjadi bunyi Mim berdengung bila bertemu huruf ب.", "مِنْ بَعْدِ", "مِنْ بَعْدِ", "Mim ba'di"),
    QuranRuleLesson("t_ikhfa", "Nun Sukun / Tanwin", "Ikhfa Haqiqi", "Dibaca samar berdengung 2 harakat bila bertemu 15 huruf ikhfa.", "مِنْ شَرِّ", "مِنْ شَرِّ", "Min syarri"),
    QuranRuleLesson("t_mim_sukun", "Mim Sukun", "Ikhfa Syafawi & Idgham Mimi", "Mim mati bertemu ب dibaca samar berdengung; bertemu م dilebur berdengung.", "لَهُمْ مَغْفِرَةٌ", "لَهُمْ مَغْفِرَةٌ", "Lahum maghfirah"),
    QuranRuleLesson("t_qalqalah", "Pantulan", "Qalqalah (ب ج د ط ق)", "Huruf dipantulkan saat sukun (Sughra di tengah, Kubra di akhir waqaf).", "قُلْ هُوَ اللّٰهُ أَحَدٌ", "قُلْ هُوَ اللَّهُ أَحَدٌ", "Qul huwallāhu aḥad"),
    QuranRuleLesson("t_ghunnah", "Dengung", "Ghunnah Musyaddadah", "Nun (نّ) dan Mim (مّ) bertasydid wajib didengungkan 2 harakat.", "إِنَّ اللّٰهَ", "إِنَّ اللَّهَ", "Innallāha"),
)

private val iqroDrills = listOf(
    IqroDrill("iq1", "Jilid 1 • Fathah", "أَ بَ تَ ثَ جَ حَ خَ", "أَ، بَ، تَ، ثَ، جَ، حَ، خَ", "A - Ba - Ta - Tsa - Ja - Ha - Kha", "Bacalah pendek, tegas & konsisten satu ketukan per huruf."),
    IqroDrill("iq2", "Jilid 1 • Fathah", "دَ ذَ رَ زَ سَ شَ صَ", "دَ، ذَ، رَ، زَ، سَ، شَ، صَ", "Da - Dza - Ra - Za - Sa - Sya - Sha", "Perhatikan perbedaan huruf tipis (Sin) dan tebal (Shad)."),
    IqroDrill("iq3", "Jilid 2 • Huruf Sambung", "كَتَبَ   جَعَلَ   خَلَقَ", "كَتَبَ، جَعَلَ، خَلَقَ", "Kataba — Ja'ala — Khalaqa", "Mulai merangkai 3 huruf fathah tanpa terputus."),
    IqroDrill("iq4", "Jilid 3 • Kasrah & Dhammah", "سَمِعَ   عُلِمَ   كُتِبَ", "سَمِعَ، عُلِمَ، كُتِبَ", "Sami'a — 'Ulima — Kutiba", "Jaga kejelasan vokal a, i, dan u."),
    IqroDrill("iq5", "Jilid 4 • Tanwin & Sukun", "حَسَنًا   مِنْهُ   يَكْتُبُ", "حَسَنًا، مِنْهُ، يَكْتُبُ", "Ḥasanan — Minhu — Yaktubu", "Tahan huruf sukun dengan tenang tanpa memantul (kecuali qalqalah)."),
    IqroDrill("iq6", "Jilid 5 • Tajwid & Mad", "الْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Al-ḥamdu lillāhi rabbil-'ālamīn", "Panjangkan 'ā' pada الْعَالَمِيْنَ dan tahan waqaf di akhir ayat."),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BelajarQuranScreen(
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val audioManager = remember { IbadahAudioManager() }
    val audioState by audioManager.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { audioManager.release() }
    }

    BackHandler(onBack = {
        audioManager.stop()
        onBack()
    })

    var selectedTab by remember { mutableStateOf(BelajarQuranTab.HIJAIYAH) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "Belajar Al-Quran",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Hijaiyah, Harakat, Tajwid & Iqro + Audio",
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
                    modifier = Modifier.testTag("belajar_quran_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        )

        SecondaryScrollableTabRow(
            selectedTabIndex = selectedTab.ordinal,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = EmeraldPrimary,
        ) {
            BelajarQuranTab.entries.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = {
                        Text(
                            text = tab.label,
                            fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    modifier = Modifier.testTag("belajar_quran_tab_${tab.name.lowercase()}"),
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (selectedTab) {
                BelajarQuranTab.HIJAIYAH -> HijaiyahTab(
                    audioManager = audioManager,
                    audioState = audioState,
                    onShowMessage = onShowMessage,
                    context = context,
                )

                BelajarQuranTab.HARAKAT -> RuleLessonListTab(
                    lessons = harakatLessons,
                    audioManager = audioManager,
                    audioState = audioState,
                    onShowMessage = onShowMessage,
                    context = context,
                )

                BelajarQuranTab.TAJWID -> RuleLessonListTab(
                    lessons = tajwidLessons,
                    audioManager = audioManager,
                    audioState = audioState,
                    onShowMessage = onShowMessage,
                    context = context,
                )

                BelajarQuranTab.IQRO -> IqroTab(
                    audioManager = audioManager,
                    audioState = audioState,
                    onShowMessage = onShowMessage,
                    context = context,
                )
            }
        }

        IbadahAudioPlayerBar(
            audioState = audioState,
            subtitleFallback = "Pelafalan Huruf & Tajwid",
            onTogglePauseResume = audioManager::togglePauseResume,
            onPrevious = audioManager::previousTrack,
            onNext = audioManager::nextTrack,
            onStop = audioManager::stop,
        )
    }
}

@Composable
private fun HijaiyahTab(
    audioManager: IbadahAudioManager,
    audioState: IbadahAudioState,
    onShowMessage: (String) -> Unit,
    context: Context,
) {
    var mode by remember { mutableStateOf(HarakatMode.FATHAH) }
    var selectedLetter by remember { mutableStateOf(hijaiyahLetters.first()) }

    val displayArabic = remember(selectedLetter, mode) {
        displayHijaiyahArabic(selectedLetter, mode)
    }
    val displayRead = remember(selectedLetter, mode) {
        hijaiyahReadLatin(selectedLetter, mode)
    }
    val activeTrackId = "hij_${selectedLetter.name}_${mode.name}"
    val isPreviewActive = audioState.currentTrackId == activeTrackId
    val isPreviewPreparing = isPreviewActive && audioState.isPreparing
    val isPreviewPlaying = isPreviewActive && audioState.isPlaying

    val playLetter: (HijaiyahLetter) -> Unit = { letter ->
        val trackId = "hij_${letter.name}_${mode.name}"
        val readLabel = hijaiyahReadLatin(letter, mode)
        audioManager.toggleSingle(
            context,
            IbadahAudioTrack(
                id = trackId,
                title = "${letter.name} ($readLabel)",
                ttsArabicText = hijaiyahSpeechArabic(letter, mode),
                ttsIndonesianText = readLabel,
                preferArabicTts = true,
            ),
            onUnavailable = { onShowMessage("Audio pelafalan tidak tersedia saat ini. Periksa koneksi internet.") },
        )
    }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Detail Preview Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = EmeraldMidnight,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(EmeraldMidnight, EmeraldPrimary)))
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.size(84.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = displayArabic,
                                fontFamily = AmiriArabic,
                                fontSize = 46.sp,
                                color = GoldLight,
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${selectedLetter.name}  •  Dibaca: \"$displayRead\"",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GoldLight,
                        )
                        Text(
                            text = "Makhraj: ${selectedLetter.makhraj}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoldAccent,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .clip(RoundedCornerShape(50))
                                .heightIn(min = 48.dp)
                                .clickable { playLetter(selectedLetter) }
                                .testTag("hijaiyah_listen_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                when {
                                    isPreviewPreparing -> CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = EmeraldMidnight,
                                    )
                                    isPreviewPlaying -> Icon(
                                        Icons.Default.Stop,
                                        contentDescription = null,
                                        tint = EmeraldMidnight,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    else -> Icon(
                                        Icons.Default.VolumeUp,
                                        contentDescription = null,
                                        tint = EmeraldMidnight,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Text(
                                    text = when {
                                        isPreviewPreparing -> "Memuat..."
                                        isPreviewPlaying -> "Berhenti"
                                        else -> "Dengarkan"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldMidnight,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Harakat Mode Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HarakatMode.entries.forEach { m ->
                    FilterChip(
                        selected = mode == m,
                        onClick = { mode = m },
                        label = { Text(m.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }

        // 29 Hijaiyah Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                hijaiyahLetters.chunked(5).forEach { rowLetters ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowLetters.forEach { letter ->
                            val isSelected = selectedLetter == letter
                            val isPlayingTile = audioState.currentTrackId == "hij_${letter.name}_${mode.name}" &&
                                (audioState.isPlaying || audioState.isPreparing)
                            val textArabic = displayHijaiyahArabic(letter, mode)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = when {
                                    isPlayingTile -> GoldAccent.copy(alpha = 0.24f)
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    if (isSelected || isPlayingTile) 1.5.dp else 1.dp,
                                    when {
                                        isPlayingTile -> GoldAccent
                                        isSelected -> EmeraldPrimary
                                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    },
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.95f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        selectedLetter = letter
                                        playLetter(letter)
                                    },
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(4.dp),
                                ) {
                                    Text(
                                        text = textArabic,
                                        fontFamily = AmiriArabic,
                                        fontSize = 26.sp,
                                        color = if (isSelected || isPlayingTile) EmeraldPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = letter.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                        repeat(5 - rowLetters.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleLessonListTab(
    lessons: List<QuranRuleLesson>,
    audioManager: IbadahAudioManager,
    audioState: IbadahAudioState,
    onShowMessage: (String) -> Unit,
    context: Context,
) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(lessons, key = { it.id }) { item ->
            val isActive = audioState.currentTrackId == item.id
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    if (isActive) 1.5.dp else 1.dp,
                    if (isActive) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = item.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        IbadahAudioIconButton(
                            isActive = isActive,
                            isPlaying = isActive && audioState.isPlaying,
                            isPreparing = isActive && audioState.isPreparing,
                            contentDescription = "Putar contoh ${item.title}",
                            onClick = {
                                audioManager.toggleSingle(
                                    context,
                                    IbadahAudioTrack(
                                        id = item.id,
                                        title = item.title,
                                        ttsArabicText = item.speechArabic,
                                        ttsIndonesianText = item.exampleLatin,
                                        preferArabicTts = true,
                                    ),
                                    onUnavailable = { onShowMessage("Audio tidak tersedia. Periksa koneksi internet.") },
                                )
                            },
                            testTag = "play_quran_rule_${item.id}",
                        )
                    }
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = item.exampleArabic,
                                fontFamily = AmiriArabic,
                                fontSize = 26.sp,
                                lineHeight = 40.sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = item.exampleLatin,
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IqroTab(
    audioManager: IbadahAudioManager,
    audioState: IbadahAudioState,
    onShowMessage: (String) -> Unit,
    context: Context,
) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(iqroDrills, key = { it.id }) { drill ->
            val isActive = audioState.currentTrackId == drill.id
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    if (isActive) 1.5.dp else 1.dp,
                    if (isActive) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = drill.level,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                        )
                        IbadahAudioIconButton(
                            isActive = isActive,
                            isPlaying = isActive && audioState.isPlaying,
                            isPreparing = isActive && audioState.isPreparing,
                            contentDescription = "Putar latihan ${drill.level}",
                            onClick = {
                                audioManager.toggleSingle(
                                    context,
                                    IbadahAudioTrack(
                                        id = drill.id,
                                        title = drill.level,
                                        ttsArabicText = drill.speechArabic,
                                        ttsIndonesianText = drill.latin,
                                        preferArabicTts = true,
                                    ),
                                    onUnavailable = { onShowMessage("Audio tidak tersedia. Periksa koneksi internet.") },
                                )
                            },
                            testTag = "play_iqro_${drill.id}",
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = drill.arabic,
                            fontFamily = AmiriArabic,
                            fontSize = 26.sp,
                            lineHeight = 42.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                        )
                    }
                    Text(
                        text = drill.latin,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Tip: ${drill.tip}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
