package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.RawRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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

private data class QuranPrayerEntry(
    val id: String,
    val title: String,
    val category: String,
    val surahRef: String,
    @RawRes val audioResId: Int,
    val arabic: String,
    val latin: String,
    val translation: String,
    val virtue: String,
)

private val curatedQuranPrayers = listOf(
    QuranPrayerEntry(
        id = "seribu_dinar",
        title = "Ayat Seribu Dinar (Kunci Rezeki & Takwa)",
        category = "Rezeki",
        surahRef = "QS. At-Talaq: 2–3",
        audioResId = R.raw.ayat_seribu_dinar,
        arabic = "وَمَنْ يَّتَّقِ اللّٰهَ يَجْعَلْ لَّهٗ مَخْرَجًا ۙ وَّيَرْزُقْهُ مِنْ حَيْثُ لَا يَحْتَسِبُۗ وَمَنْ يَّتَوَكَّلْ عَلَى اللّٰهِ فَهُوَ حَسْبُهٗ ۗ",
        latin = "Wa may yattaqillāha yaj'al lahū makhrajan, wa yarzuq-hu min ḥaiṡu lā yaḥtasib, wa may yatawakkal 'alallāhi fahuwa ḥasbuh.",
        translation = "Barang siapa bertakwa kepada Allah niscaya Dia akan membukakan jalan keluar baginya, dan memberinya rezeki dari arah yang tidak disangka-sangka. Dan barang siapa bertawakal kepada Allah, niscaya Allah akan mencukupkan keperluannya.",
        virtue = "Mengajarkan pentingnya takwa dan tawakal penuh sebagai kunci datangnya pertolongan Allah.",
    ),
    QuranPrayerEntry(
        id = "ketenangan_hati",
        title = "Ayat Ketenangan Hati",
        category = "Ketenangan",
        surahRef = "QS. Ar-Ra'd: 28",
        audioResId = R.raw.ayat_ketenangan_hati,
        arabic = "اَلَّذِيْنَ اٰمَنُوْا وَتَطْمَىِٕنُّ قُلُوْبُهُمْ بِذِكْرِ اللّٰهِ ۗ اَلَا بِذِكْرِ اللّٰهِ تَطْمَىِٕنُّ الْقُلُوْبُ ۗ",
        latin = "Allażīna āmanū wa taṭma'innu qulūbuhum biżikrillāh, alā biżikrillāhi taṭma'innul-qulūb.",
        translation = "Orang-orang yang beriman dan hati mereka menjadi tenteram dengan mengingat Allah. Ingatlah, hanya dengan mengingat Allah hati menjadi tenteram.",
        virtue = "Pengingat ketika hati gelisah agar kembali berdzikir dan mendekat kepada Allah.",
    ),
    QuranPrayerEntry(
        id = "doa_yunus",
        title = "Doa Nabi Yunus AS (Keluar dari Kesulitan)",
        category = "Doa Para Nabi",
        surahRef = "QS. Al-Anbiya: 87",
        audioResId = R.raw.doa_nabi_yunus,
        arabic = "لَآ اِلٰهَ اِلَّآ اَنْتَ سُبْحٰنَكَ اِنِّيْ كُنْتُ مِنَ الظّٰلِمِيْنَ ۚ",
        latin = "Lā ilāha illā anta subḥānaka innī kuntu minaẓ-ẓālimīn.",
        translation = "Tidak ada tuhan selain Engkau, Maha Suci Engkau. Sungguh, aku termasuk orang-orang yang zalim.",
        virtue = "HR. Tirmidzi: Tidaklah seorang muslim berdoa dengan kalimat ini dalam urusan apa pun melainkan Allah kabulkan.",
    ),
    QuranPrayerEntry(
        id = "doa_musa",
        title = "Doa Nabi Musa AS (Kelapangan Hati & Kelancaran Lisan)",
        category = "Doa Para Nabi",
        surahRef = "QS. Taha: 25–28",
        audioResId = R.raw.doa_nabi_musa,
        arabic = "رَبِّ اشْرَحْ لِيْ صَدْرِيْ ۙ وَيَسِّرْ لِيْٓ اَمْرِيْ ۙ وَاحْلُلْ عُقْدَةً مِّنْ لِّسَانِيْ ۙ يَفْقَهُوْا قَوْلِيْ",
        latin = "Rabbisyraḥ lī ṣadrī, wa yassir lī amrī, waḥlul 'uqdatam mil lisānī, yafqahū qaulī.",
        translation = "Ya Tuhanku, lapangkanlah dadaku, mudahkanlah urusanku, dan lepaskanlah kekakuan dari lidahku agar mereka mengerti perkataanku.",
        virtue = "Sangat utama dibaca sebelum belajar, bekerja, ujian, atau menyampaikan kebaikan.",
    ),
    QuranPrayerEntry(
        id = "doa_ibrahim",
        title = "Doa Nabi Ibrahim AS (Keluarga Penjaga Sholat)",
        category = "Keluarga",
        surahRef = "QS. Ibrahim: 40–41",
        audioResId = R.raw.doa_nabi_ibrahim,
        arabic = "رَبِّ اجْعَلْنِيْ مُقِيْمَ الصَّلٰوةِ وَمِنْ ذُرِّيَّتِيْۖ رَبَّنَا وَتَقَبَّلْ دُعَاۤءِ ۝ رَبَّنَا اغْفِرْ لِيْ وَلِوَالِدَيَّ وَلِلْمُؤْمِنِيْنَ يَوْمَ يَقُوْمُ الْحِسَابُ",
        latin = "Rabbij'alnī muqīmaṣ-ṣalāti wa min żurriyyatī rabbanā wa taqabbal du'ā'. Rabbanagfir lī wa liwālidayya wa lil-mu'minīna yauma yaqūmul-ḥisāb.",
        translation = "Ya Tuhanku, jadikanlah aku dan anak cucuku orang yang tetap melaksanakan sholat, ya Tuhan kami perkenankanlah doaku. Ya Tuhan kami, ampunilah aku, kedua orang tuaku, dan seluruh orang mukmin pada hari hisab.",
        virtue = "Doa keteguhan ibadah bagi diri sendiri, orang tua, dan keturunan.",
    ),
    QuranPrayerEntry(
        id = "doa_rahmat_ashabul_kahfi",
        title = "Doa Pemuda Ashabul Kahfi (Petunjuk & Rahmat)",
        category = "Ketenangan",
        surahRef = "QS. Al-Kahfi: 10",
        audioResId = R.raw.doa_ashabul_kahfi,
        arabic = "رَبَّنَآ اٰتِنَا مِنْ لَّدُنْكَ رَحْمَةً وَّهَيِّئْ لَنَا مِنْ اَمْرِنَا رَشَدًا",
        latin = "Rabbanā ātinā mil ladunka raḥmataw wa hayyi' lanā min amrinā rasyadā.",
        translation = "Ya Tuhan kami, berikanlah rahmat kepada kami dari sisi-Mu dan sempurnakanlah petunjuk yang lurus bagi kami dalam urusan kami.",
        virtue = "Dibaca memohon bimbingan lurus dan perlindungan di setiap langkah.",
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyatPilihanScreen(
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

    val categories = listOf("Semua", "Doa Para Nabi", "Ketenangan", "Rezeki", "Keluarga")
    var selectedCategory by remember { mutableStateOf("Semua") }

    val filtered = remember(selectedCategory) {
        if (selectedCategory == "Semua") curatedQuranPrayers
        else curatedQuranPrayers.filter { it.category == selectedCategory }
    }

    val playlistTracks = remember(filtered) {
        filtered.map { item ->
            IbadahAudioTrack(
                id = item.id,
                title = item.title,
                rawResId = item.audioResId,
                ttsArabicText = item.arabic,
                ttsIndonesianText = item.translation,
            )
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = stringResource(R.string.nav_ayat_pilihan),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Ayat Pilihan, Murottal & Doa Para Nabi",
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
                    modifier = Modifier.testTag("ayat_pilihan_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        )

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = EmeraldMidnight,
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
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
                                model = R.drawable.img_menu_ayat_doa,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .matchParentSize()
                                    .alpha(0.32f),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            EmeraldMidnight.copy(alpha = 0.72f),
                                            EmeraldMidnight.copy(alpha = 0.94f),
                                        )
                                    )
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً",
                                fontFamily = AmiriArabic,
                                fontSize = 22.sp,
                                color = androidx.compose.ui.graphics.Color(0xFFF3DE9A),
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
                                            onUnavailable = { onShowMessage("Audio ayat tidak dapat diputar saat ini") },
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
                                    .testTag("ayat_pilihan_play_all"),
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
                                        "Jeda Murottal Ayat Pilihan"
                                    } else {
                                        "Putar Murottal Asli Ayat Pilihan"
                                    },
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                        )
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(filtered, key = { it.id }) { item ->
                        val isAudioActive = audioState.currentTrackId == item.id
                        val isAudioPlaying = isAudioActive && audioState.isPlaying
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isAudioActive) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isAudioActive) 1.5.dp else 1.dp,
                                color = if (isAudioActive) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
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
                                                text = "${item.surahRef} • ${item.category}",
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
                                            isPreparing = isAudioActive && audioState.isPreparing,
                                            contentDescription = "Putar audio ${item.title}",
                                            onClick = {
                                                audioManager.toggleSingle(
                                                    context,
                                                    IbadahAudioTrack(
                                                        id = item.id,
                                                        title = item.title,
                                                        rawResId = item.audioResId,
                                                        ttsArabicText = item.arabic,
                                                        ttsIndonesianText = item.translation,
                                                    ),
                                                    onUnavailable = { onShowMessage("Audio ayat tidak dapat diputar saat ini") },
                                                )
                                            },
                                            testTag = "play_ayat_${item.id}",
                                        )
                                        IconButton(
                                            onClick = {
                                                clipboard.setText(
                                                    AnnotatedString("${item.title} (${item.surahRef})\n${item.arabic}\n${item.latin}\n\"${item.translation}\"")
                                                )
                                                onShowMessage("Ayat pilihan disalin")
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
                }
            }
        }

        IbadahAudioPlayerBar(
            audioState = audioState,
            subtitleFallback = "Murottal Ayat Pilihan",
            onTogglePauseResume = audioManager::togglePauseResume,
            onPrevious = audioManager::previousTrack,
            onNext = audioManager::nextTrack,
            onStop = audioManager::stop,
        )
    }
}
