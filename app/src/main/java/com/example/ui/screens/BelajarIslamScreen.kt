package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight

private data class IslamLesson(
    val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val points: List<String>,
    val dalil: String,
)

private data class IslamQuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

private val islamLessons = listOf(
    IslamLesson(
        id = "rukun_islam",
        category = "Dasar",
        title = "5 Rukun Islam",
        summary = "Lima pilar utama bangunan keislaman yang wajib ditegakkan setiap Muslim.",
        points = listOf(
            "1. Mengucapkan dua kalimat syahadat (Asyhadu an lā ilāha illallāh wa asyhadu anna Muḥammadan rasūlullāh).",
            "2. Mendirikan sholat fardhu lima waktu sehari semalam.",
            "3. Menunaikan zakat bagi yang memenuhi nisab & haul.",
            "4. Berpuasa wajib di bulan Ramadhan.",
            "5. Menunaikan ibadah haji ke Baitullah bagi yang mampu.",
        ),
        dalil = "HR. Bukhari & Muslim — hadis tentang lima fondasi Islam.",
    ),
    IslamLesson(
        id = "rukun_iman",
        category = "Dasar",
        title = "6 Rukun Iman",
        summary = "Enam pokok keyakinan hati yang menjadi pondasi akidah seorang Mukmin.",
        points = listOf(
            "1. Iman kepada Allah SWT.",
            "2. Iman kepada para Malaikat Allah.",
            "3. Iman kepada Kitab-Kitab Allah (Taurat, Zabur, Injil, Al-Quran).",
            "4. Iman kepada para Nabi dan Rasul.",
            "5. Iman kepada Hari Akhir (Kiamat).",
            "6. Iman kepada Qada dan Qadar (ketetapan baik & buruk dari Allah).",
        ),
        dalil = "HR. Muslim (Hadis Jibril).",
    ),
    IslamLesson(
        id = "akidah_tauhid",
        category = "Akidah",
        title = "Mengenal Tauhid & Ihsan",
        summary = "Memurnikan ibadah hanya kepada Allah serta beribadah seolah-olah melihat-Nya.",
        points = listOf(
            "Tauhid Rububiyah: meyakini Allah satu-satunya Pencipta, Pemilik & Pengatur alam semesta.",
            "Tauhid Uluhiyah: memurnikan seluruh ibadah (sholat, doa, tawakal) hanya untuk Allah.",
            "Tauhid Asma' wa Sifat: mengimani nama-nama indah (Asmaul Husna) & sifat sempurna Allah.",
            "Ihsan: beribadah kepada Allah seakan engkau melihat-Nya; jika tidak mampu, yakinlah Ia melihatmu.",
        ),
        dalil = "QS. Al-Ikhlas: 1–4 & Hadis Jibril (HR. Muslim).",
    ),
    IslamLesson(
        id = "fiqih_ibadah",
        category = "Fiqih",
        title = "Thaharah & Syarat Sah Ibadah",
        summary = "Bersuci dari hadas dan najis sebagai kunci diterimanya sholat.",
        points = listOf(
            "Hadas kecil diangkat dengan wudhu (atau tayammum jika tidak ada air/udzur).",
            "Hadas besar diangkat dengan mandi wajib (ghusl).",
            "Syarat sah sholat: suci badan, pakaian & tempat, menutup aurat, masuk waktu, menghadap kiblat.",
            "Tuma'ninah (tenang sejenak di tiap gerakan) adalah rukun yang wajib dijaga dalam sholat.",
        ),
        dalil = "QS. Al-Ma'idah: 6 tentang perintah wudhu & tayammum.",
    ),
    IslamLesson(
        id = "akhlak_adab",
        category = "Akhlak",
        title = "Akhlak Mulia & Adab Harian",
        summary = "Buah sejati dari ibadah adalah kelembutan sikap dan kejujuran dalam bermuamalah.",
        points = listOf(
            "Birrul Walidain: berbakti dan berkata lembut kepada kedua orang tua.",
            "Menjaga lisan: berkata benar, tidak ghibah, atau diam jika tidak bermanfaat.",
            "Jujur & amanah dalam bekerja, berdagang, serta menepati janji.",
            "Menyayangi sesama, ringan tangan membantu, dan mudah memaafkan.",
        ),
        dalil = "\"Sesungguhnya aku diutus hanya untuk menyempurnakan akhlak yang mulia.\" (HR. Ahmad).",
    ),
    IslamLesson(
        id = "sirah_nabawiyah",
        category = "Sirah",
        title = "Ringkasan Sirah Nabi Muhammad SAW",
        summary = "Mengenal perjalanan dakwah Rasulullah SAW dari Makkah hingga Madinah.",
        points = listOf(
            "Lahir di Makkah pada Tahun Gajah (12 Rabiul Awal) dari pasangan Abdullah dan Aminah.",
            "Menerima wahyu pertama (QS. Al-'Alaq: 1–5) di Gua Hira pada usia 40 tahun.",
            "Peristiwa Isra Mi'raj (27 Rajab) membawa perintah sholat lima waktu.",
            "Hijrah ke Madinah menjadi titik awal penanggalan Hijriah dan persaudaraan Muhajirin–Anshar.",
        ),
        dalil = "QS. Al-Ahzab: 21 — Rasulullah adalah suri teladan terbaik.",
    ),
)

private val islamQuizQuestions = listOf(
    IslamQuizQuestion(
        question = "Berapa jumlah Rukun Islam?",
        options = listOf("4 perkara", "5 perkara", "6 perkara", "7 perkara"),
        correctIndex = 1,
        explanation = "Rukun Islam ada 5: Syahadat, Sholat, Zakat, Puasa Ramadhan, dan Haji bagi yang mampu.",
    ),
    IslamQuizQuestion(
        question = "Wahyu pertama yang diturunkan kepada Nabi Muhammad SAW adalah surah...",
        options = listOf("Al-Fatihah", "Al-Ikhlas", "Al-'Alaq ayat 1–5", "Al-Baqarah"),
        correctIndex = 2,
        explanation = "Surah Al-'Alaq ayat 1–5 turun pertama kali di Gua Hira melalui Malaikat Jibril.",
    ),
    IslamQuizQuestion(
        question = "Perintah sholat wajib lima waktu diterima pada peristiwa...",
        options = listOf("Hijrah ke Madinah", "Isra Mi'raj", "Fathu Makkah", "Perang Badar"),
        correctIndex = 1,
        explanation = "Perintah sholat 5 waktu diturunkan langsung saat peristiwa Isra Mi'raj pada 27 Rajab.",
    ),
    IslamQuizQuestion(
        question = "Bulan ke-9 dalam kalender Hijriah adalah...",
        options = listOf("Sya'ban", "Rajab", "Ramadhan", "Syawal"),
        correctIndex = 2,
        explanation = "Ramadhan adalah bulan ke-9 dalam penanggalan Hijriah tempat diwajibkannya puasa.",
    ),
    IslamQuizQuestion(
        question = "Puasa sunnah Ayyamul Bidh dilaksanakan setiap tanggal Hijriah...",
        options = listOf("1, 2, 3", "9, 10, 11", "13, 14, 15", "27, 28, 29"),
        correctIndex = 2,
        explanation = "Ayyamul Bidh (hari-hari putih/bulan purnama) jatuh pada tanggal 13, 14, dan 15 setiap bulan Hijriah.",
    ),
    IslamQuizQuestion(
        question = "Rukun Iman yang ke-6 adalah iman kepada...",
        options = listOf("Hari Akhir", "Kitab-Kitab Allah", "Qada dan Qadar", "Malaikat"),
        correctIndex = 2,
        explanation = "Rukun Iman ke-6 adalah meyakini Qada dan Qadar (ketetapan Allah SWT).",
    ),
    IslamQuizQuestion(
        question = "Kitab suci yang diturunkan kepada Nabi Dawud AS adalah...",
        options = listOf("Taurat", "Zabur", "Injil", "Al-Quran"),
        correctIndex = 1,
        explanation = "Zabur diturunkan kepada Nabi Dawud AS, Taurat kepada Nabi Musa AS, dan Injil kepada Nabi Isa AS.",
    ),
    IslamQuizQuestion(
        question = "Berikut ini adalah hari yang diharamkan untuk berpuasa, kecuali...",
        options = listOf("1 Syawal (Idulfitri)", "10 Dzulhijjah (Iduladha)", "11–13 Dzulhijjah (Tasyrik)", "9 Dzulhijjah (Arafah)"),
        correctIndex = 3,
        explanation = "9 Dzulhijjah (Puasa Arafah) justru sangat disunnahkan bagi yang tidak sedang berhaji.",
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BelajarIslamScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var tabIndex by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "Belajar Islam",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Dasar Akidah, Fiqih, Akhlak, Sirah & Kuis",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("belajar_islam_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        )

        SecondaryTabRow(
            selectedTabIndex = tabIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = EmeraldPrimary,
        ) {
            Tab(
                selected = tabIndex == 0,
                onClick = { tabIndex = 0 },
                text = { Text("Materi", fontWeight = if (tabIndex == 0) FontWeight.Bold else FontWeight.Medium) },
                icon = { Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("belajar_islam_tab_materi"),
            )
            Tab(
                selected = tabIndex == 1,
                onClick = { tabIndex = 1 },
                text = { Text("Kuis Kilat", fontWeight = if (tabIndex == 1) FontWeight.Bold else FontWeight.Medium) },
                icon = { Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("belajar_islam_tab_kuis"),
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (tabIndex == 0) {
                BelajarIslamMateriTab()
            } else {
                BelajarIslamQuizTab()
            }
        }
    }
}

@Composable
private fun BelajarIslamMateriTab() {
    val categories = remember { listOf("Semua", "Dasar", "Akidah", "Fiqih", "Akhlak", "Sirah") }
    var activeCategory by remember { mutableStateOf("Semua") }
    var expandedId by remember { mutableStateOf<String?>(islamLessons.first().id) }

    val filtered = remember(activeCategory) {
        if (activeCategory == "Semua") islamLessons
        else islamLessons.filter { it.category == activeCategory }
    }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = activeCategory == cat,
                        onClick = { activeCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { lesson ->
            val expanded = expandedId == lesson.id
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (expanded) EmeraldPrimary.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { expandedId = if (expanded) null else lesson.id },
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
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = lesson.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = lesson.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                        )
                    }

                    androidx.compose.animation.AnimatedVisibility(visible = expanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            lesson.points.forEach { point ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = point,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    )
                                }
                            }
                            Text(
                                text = "Referensi: ${lesson.dalil}",
                                style = MaterialTheme.typography.labelSmall,
                                fontStyle = FontStyle.Italic,
                                color = EmeraldPrimary,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BelajarIslamQuizTab() {
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var finished by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (finished) {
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
                            .background(Brush.verticalGradient(listOf(EmeraldMidnight, EmeraldPrimary)))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = GoldLight,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                        Text(
                            text = "Kuis Selesai!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = GoldLight,
                        )
                        Text(
                            text = "Skor Anda: $score / ${islamQuizQuestions.size}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            text = when {
                                score == islamQuizQuestions.size -> "MasyaAllah, sempurna! Pertahankan semangat menuntut ilmu."
                                score >= islamQuizQuestions.size * 0.7 -> "Bagus sekali! Terus pelajari materi agar makin mantap."
                                else -> "Semangat belajar! Ulangi kuis setelah membaca tab Materi."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                        Button(
                            onClick = {
                                index = 0
                                score = 0
                                selectedOption = null
                                finished = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent,
                                contentColor = EmeraldMidnight,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Ulangi Kuis", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            val q = islamQuizQuestions[index]
            val progress = (index + 1).toFloat() / islamQuizQuestions.size.toFloat()

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Soal ${index + 1} dari ${islamQuizQuestions.size}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                        )
                        Text(
                            text = "Skor: $score",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = EmeraldPrimary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = q.question,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(18.dp),
                    )
                }
            }

            items(q.options.indices.toList(), key = { "${index}_$it" }) { optIdx ->
                val isSelected = selectedOption == optIdx
                val isCorrect = optIdx == q.correctIndex
                val revealed = selectedOption != null

                val bg = when {
                    revealed && isCorrect -> EmeraldPrimary.copy(alpha = 0.16f)
                    revealed && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    revealed && isCorrect -> EmeraldPrimary
                    revealed && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(if (revealed && (isCorrect || isSelected)) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !revealed) {
                            selectedOption = optIdx
                            if (optIdx == q.correctIndex) score++
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${('A' + optIdx)}.",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = q.options[optIdx],
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            if (selectedOption != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = GoldAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (selectedOption == q.correctIndex) "Jawaban Benar!" else "Kurang Tepat",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedOption == q.correctIndex) EmeraldPrimary else MaterialTheme.colorScheme.error,
                            )
                            Text(
                                text = q.explanation,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Button(
                                onClick = {
                                    if (index + 1 >= islamQuizQuestions.size) {
                                        finished = true
                                    } else {
                                        index++
                                        selectedOption = null
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldPrimary,
                                    contentColor = Color.White,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                            ) {
                                Text(
                                    text = if (index + 1 >= islamQuizQuestions.size) "Lihat Hasil" else "Soal Berikutnya",
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
