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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.calc.HijriDateConverter
import com.example.notifications.IbadahAudioManager
import com.example.notifications.IbadahAudioTrack
import com.example.ui.components.IbadahAudioIconButton
import com.example.ui.components.IbadahAudioPlayerBar
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.viewmodel.IbadahUiState
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class FastingNiatItem(
    val id: String,
    val title: String,
    @RawRes val audioResId: Int? = null,
    val arabic: String,
    val latin: String,
    val translation: String,
)

private data class SunnahFastGuide(
    val title: String,
    val timing: String,
    val virtue: String,
)

private val sunnahFastGuides = listOf(
    SunnahFastGuide(
        title = "Puasa Senin & Kamis",
        timing = "Setiap hari Senin & Kamis (di luar Ramadhan & Tasyrik)",
        virtue = "Hari diangkatnya amal manusia ke hadapan Allah SWT; Rasulullah rutin mengamalkannya.",
    ),
    SunnahFastGuide(
        title = "Puasa Ayyamul Bidh",
        timing = "Tanggal 13, 14, dan 15 setiap bulan Hijriah",
        virtue = "Pahalanya setara dengan berpuasa sepanjang tahun (HR. Bukhari & Muslim).",
    ),
    SunnahFastGuide(
        title = "Puasa 6 Hari Bulan Syawal",
        timing = "6 hari di bulan Syawal (mulai 2 Syawal)",
        virtue = "Menyempurnakan puasa Ramadhan sehingga bernilai pahala puasa setahun penuh (HR. Muslim).",
    ),
    SunnahFastGuide(
        title = "Puasa Tasu'a & Asyura",
        timing = "9 & 10 Muharram",
        virtue = "Puasa Asyura menghapus dosa setahun yang telah lalu (HR. Muslim).",
    ),
    SunnahFastGuide(
        title = "Puasa Tarwiyah & Arafah",
        timing = "8 & 9 Dzulhijjah",
        virtue = "Puasa Arafah (bagi yang tidak berhaji) menghapus dosa setahun lalu & setahun akan datang.",
    ),
    SunnahFastGuide(
        title = "Puasa Daud",
        timing = "Sehari berpuasa, sehari berbuka",
        virtue = "Puasa sunnah yang paling utama dan dicintai Allah SWT (HR. Bukhari).",
    ),
    SunnahFastGuide(
        title = "Puasa Bulan Sya'ban",
        timing = "Memperbanyak puasa sebelum masuk 15 Sya'ban",
        virtue = "Rasulullah banyak berpuasa di bulan Sya'ban sebagai persiapan menyambut Ramadhan.",
    ),
)

private val fastingNiats = listOf(
    FastingNiatItem(
        id = "niat_qadha",
        title = "Niat Puasa Qadha Ramadhan",
        audioResId = R.raw.puasa_niat_qadha,
        arabic = "نَوَيْتُ صَوْمَ غَدٍ عَنْ قَضَاءِ فَرْضِ شَهْرِ رَمَضَانَ لِلّٰهِ تَعَالَى",
        latin = "Nawaitu ṣauma ghadin 'an qaḍā'i farḍi syahri Ramaḍāna lillāhi ta'ālā.",
        translation = "Aku niat berpuasa esok hari untuk mengqadha fardhu bulan Ramadhan karena Allah Ta'ala.",
    ),
    FastingNiatItem(
        id = "niat_senin",
        title = "Niat Puasa Sunnah Senin",
        audioResId = R.raw.puasa_niat_senin_kamis,
        arabic = "نَوَيْتُ صَوْمَ يَوْمِ الْإِثْنَيْنِ سُنَّةً لِلّٰهِ تَعَالَى",
        latin = "Nawaitu ṣauma yaumil-iṡnaini sunnatan lillāhi ta'ālā.",
        translation = "Aku niat puasa sunnah hari Senin karena Allah Ta'ala.",
    ),
    FastingNiatItem(
        id = "niat_kamis",
        title = "Niat Puasa Sunnah Kamis",
        audioResId = R.raw.puasa_niat_kamis,
        arabic = "نَوَيْتُ صَوْمَ يَوْمِ الْخَمِيْسِ سُنَّةً لِلّٰهِ تَعَالَى",
        latin = "Nawaitu ṣauma yaumil-khamīsi sunnatan lillāhi ta'ālā.",
        translation = "Aku niat puasa sunnah hari Kamis karena Allah Ta'ala.",
    ),
    FastingNiatItem(
        id = "niat_ayyamul_bidh",
        title = "Niat Puasa Ayyamul Bidh (13, 14, 15 Hijriah)",
        audioResId = R.raw.puasa_niat_ayyamul_bidh,
        arabic = "نَوَيْتُ صَوْمَ أَيَّامِ الْبِيْضِ سُنَّةً لِلّٰهِ تَعَالَى",
        latin = "Nawaitu ṣauma ayyāmil-bīḍi sunnatan lillāhi ta'ālā.",
        translation = "Aku niat berpuasa sunnah Ayyamul Bidh karena Allah Ta'ala.",
    ),
    FastingNiatItem(
        id = "niat_arafah",
        title = "Niat Puasa Sunnah Arafah (9 Dzulhijjah)",
        audioResId = null,
        arabic = "نَوَيْتُ صَوْمَ عَرَفَةَ سُنَّةً لِلّٰهِ تَعَالَى",
        latin = "Nawaitu ṣauma 'Arafata sunnatan lillāhi ta'ālā.",
        translation = "Aku niat puasa sunnah Arafah karena Allah Ta'ala.",
    ),
    FastingNiatItem(
        id = "niat_asyura",
        title = "Niat Puasa Sunnah Asyura (10 Muharram)",
        audioResId = null,
        arabic = "نَوَيْتُ صَوْمَ عَاشُورَاءَ سُنَّةً لِلّٰهِ تَعَالَى",
        latin = "Nawaitu ṣauma 'Āsyūrā'a sunnatan lillāhi ta'ālā.",
        translation = "Aku niat puasa sunnah Asyura karena Allah Ta'ala.",
    ),
    FastingNiatItem(
        id = "niat_syawal",
        title = "Niat Puasa Sunnah Syawal",
        audioResId = null,
        arabic = "نَوَيْتُ صَوْمَ غَدٍ عَنْ أَدَاءِ سُنَّةِ الشَّوَّالِ لِلّٰهِ تَعَالَى",
        latin = "Nawaitu ṣauma ghadin 'an adā'i sunnatisy-Syawwāli lillāhi ta'ālā.",
        translation = "Aku niat berpuasa esok hari untuk menunaikan sunnah bulan Syawal karena Allah Ta'ala.",
    ),
    FastingNiatItem(
        id = "doa_berbuka",
        title = "Doa Berbuka Puasa (Shahih)",
        audioResId = R.raw.puasa_doa_berbuka,
        arabic = "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوْقُ وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللّٰهُ",
        latin = "Żahabaẓ-ẓama'u wabtallatil-'urūqu wa ṡabatal-ajru in syā'allāh.",
        translation = "Telah hilang rasa haus, urat-urat telah basah, dan pahala telah ditetapkan insyaAllah (HR. Abu Dawud).",
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuasaQadhaScreen(
    ibadahState: IbadahUiState,
    onAddDebt: (Int) -> Unit,
    onMarkDayPaid: () -> Unit,
    onResetQadha: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val audioManager = remember { IbadahAudioManager() }
    val audioState by audioManager.state.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Puasa Sunnah, 1 = Qadha Puasa

    DisposableEffect(Unit) {
        onDispose { audioManager.release() }
    }

    BackHandler(
        onBack = {
            audioManager.stop()
            onBack()
        }
    )

    val today = remember { LocalDate.now() }
    val localeId = remember { Locale.forLanguageTag("id-ID") }
    val dateFmt = remember { DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", localeId) }

    val upcomingSunnahDates = remember(today) {
        buildList {
            for (offset in 0L..45L) {
                val d = today.plusDays(offset)
                val h = HijriDateConverter.toHijriParts(d) ?: continue
                if (HijriDateConverter.isSunnahFastDay(d, h)) {
                    val label = buildList {
                        HijriDateConverter.milestoneFor(h)?.takeIf { it.isSunnahFast }?.let { add(it.title) }
                        if (h.day in 13..15) add("Ayyamul Bidh")
                        if (d.dayOfWeek == DayOfWeek.MONDAY) add("Senin")
                        if (d.dayOfWeek == DayOfWeek.THURSDAY) add("Kamis")
                    }.distinct().joinToString(" • ")
                    add(Triple(d, h.formatted, label))
                }
                if (size >= 8) break
            }
        }
    }

    val totalDays = ibadahState.qadhaDebtDays + ibadahState.qadhaPaidDays
    val progress = if (totalDays > 0) ibadahState.qadhaPaidDays.toFloat() / totalDays.toFloat() else 0f

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "Puasa Sunnah & Qadha",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Jadwal, Panduan, Niat Audio & Catatan Qadha",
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
                    modifier = Modifier.testTag("qadha_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
            },
            actions = {
                if (selectedTab == 1) {
                    TextButton(
                        onClick = {
                            onResetQadha()
                            onShowMessage("Catatan qadha puasa direset")
                        },
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset")
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        )

        SecondaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = EmeraldPrimary,
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Puasa Sunnah", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium) },
                modifier = Modifier.testTag("puasa_tab_sunnah"),
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Qadha Puasa", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium) },
                modifier = Modifier.testTag("puasa_tab_qadha"),
            )
        }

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
                if (selectedTab == 0) {
                    item {
                        Text(
                            text = "Jadwal Puasa Sunnah Terdekat",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    items(upcomingSunnahDates, key = { it.first.toString() }) { (date, hijriStr, label) ->
                        val isToday = date == today
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isToday) EmeraldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    Icons.Default.EventAvailable,
                                    contentDescription = null,
                                    tint = if (isToday) EmeraldPrimary else GoldAccent,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isToday) "Hari Ini • $label" else label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "${date.format(dateFmt)}  •  $hijriStr",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Macam & Keutamaan Puasa Sunnah",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    items(sunnahFastGuides, key = { it.title }) { guide ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.38f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(guide.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(guide.timing, style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
                                Text(guide.virtue, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    // Qadha Counter Hero Card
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
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(
                                            text = "Sisa Hutang Qadha Puasa",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White.copy(alpha = 0.85f),
                                        )
                                        Text(
                                            text = "${ibadahState.qadhaDebtDays} Hari",
                                            style = MaterialTheme.typography.displayMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = GoldLight,
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.White.copy(alpha = 0.14f),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalAlignment = Alignment.End,
                                        ) {
                                            Text("Sudah Lunas", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.82f))
                                            Text(
                                                text = "${ibadahState.qadhaPaidDays} Hari",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                            )
                                        }
                                    }
                                }

                                if (totalDays > 0) {
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = GoldLight,
                                        trackColor = Color.White.copy(alpha = 0.2f),
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { onAddDebt(-1) },
                                        enabled = ibadahState.qadhaDebtDays > 0,
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("qadha_minus_button"),
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Kurangi")
                                    }
                                    OutlinedButton(
                                        onClick = { onAddDebt(1) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("qadha_plus_button"),
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Tambah Hari")
                                    }
                                }

                                Button(
                                    onClick = {
                                        onMarkDayPaid()
                                        onShowMessage("Alhamdulillah, 1 hari qadha puasa lunas tercatat")
                                    },
                                    enabled = ibadahState.qadhaDebtDays > 0,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldAccent,
                                        contentColor = EmeraldMidnight,
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("qadha_pay_button"),
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Tandai Lunas 1 Hari Puasa Qadha", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Bacaan Niat Puasa & Doa Berbuka",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                items(fastingNiats, key = { it.id }) { niat ->
                    val isAudioActive = audioState.currentTrackId == niat.id
                    val isAudioPlaying = isAudioActive && audioState.isPlaying
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isAudioActive) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isAudioActive) 1.5.dp else 1.dp,
                            color = if (isAudioActive) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = niat.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                )
                                IbadahAudioIconButton(
                                    isActive = isAudioActive,
                                    isPlaying = isAudioPlaying,
                                    isPreparing = isAudioActive && audioState.isPreparing,
                                    contentDescription = "Putar audio ${niat.title}",
                                    onClick = {
                                        audioManager.toggleSingle(
                                            context,
                                            IbadahAudioTrack(
                                                id = niat.id,
                                                title = niat.title,
                                                rawResId = niat.audioResId,
                                                ttsArabicText = niat.arabic,
                                                ttsIndonesianText = niat.translation,
                                            ),
                                            onUnavailable = { onShowMessage("Audio niat tidak dapat diputar saat ini") },
                                        )
                                    },
                                    testTag = "play_puasa_${niat.id}",
                                )
                                IconButton(
                                    onClick = {
                                        clipboard.setText(
                                            AnnotatedString("${niat.title}\n${niat.arabic}\n${niat.latin}\n\"${niat.translation}\"")
                                        )
                                        onShowMessage("${niat.title} disalin")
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
                                        text = niat.arabic,
                                        fontFamily = AmiriArabic,
                                        fontSize = 23.sp,
                                        lineHeight = 38.sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Text(
                                        text = niat.latin,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = "\"${niat.translation}\"",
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

        IbadahAudioPlayerBar(
            audioState = audioState,
            subtitleFallback = "Bacaan Niat & Doa Puasa",
            onTogglePauseResume = audioManager::togglePauseResume,
            onPrevious = audioManager::previousTrack,
            onNext = audioManager::nextTrack,
            onStop = audioManager::stop,
        )
    }
}
