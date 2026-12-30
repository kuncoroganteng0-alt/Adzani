package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.calc.HijriDateConverter
import com.example.data.calc.HijriDateParts
import com.example.data.calc.PrayerTimeCalculator
import com.example.data.model.DailyPrayerSchedule
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.viewmodel.IbadahUiState
import com.example.ui.viewmodel.PrayerUiState
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class RamadanTab(val label: String) {
    IMSAKIYAH("Imsakiyah"),
    CHECKLIST("Checklist"),
    KHATAM("Khatam 30 Juz"),
    JURNAL("Jurnal"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RamadanScreen(
    prayerState: PrayerUiState,
    ibadahState: IbadahUiState,
    onToggleFastedDay: (Int) -> Unit,
    onToggleKhatamJuz: (Int) -> Unit,
    onResetProgress: () -> Unit,
    onSaveJournal: (Int, String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableStateOf(RamadanTab.IMSAKIYAH) }
    var showResetConfirm by remember { mutableStateOf(false) }

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1_000L)
        }
    }

    val today = now.toLocalDate()
    val todayHijri = remember(today) { HijriDateConverter.toHijriParts(today) }
    val ramadanInfo = remember(today) { HijriDateConverter.currentOrNextRamadan(today) }
    val ramadanYear = ramadanInfo?.first ?: (todayHijri?.year ?: 1447)
    val ramadanStart = ramadanInfo?.second
    val isInRamadan = todayHijri?.monthIndex == 8

    val localeId = remember { Locale.forLanguageTag("id-ID") }
    val shortDateFmt = remember { DateTimeFormatter.ofPattern("d MMM", localeId) }

    val ramadanDays = remember(ramadanYear, prayerState.city, prayerState.settings) {
        HijriDateConverter.gregorianDatesForHijriMonth(ramadanYear, 8).map { (h, gDate) ->
            val sched = PrayerTimeCalculator.calculateDay(
                date = gDate,
                city = prayerState.city,
                mazhab = prayerState.settings.mazhab,
                ihtiyatMinutes = prayerState.settings.ihtiyatMinutes,
            )
            Triple(h, gDate, sched)
        }
    }

    // Live countdown to Imsak (Sahur) or Maghrib (Berbuka)
    val todaySchedule = remember(today, prayerState.city, prayerState.settings) {
        PrayerTimeCalculator.calculateDay(
            date = today,
            city = prayerState.city,
            mazhab = prayerState.settings.mazhab,
            ihtiyatMinutes = prayerState.settings.ihtiyatMinutes,
        )
    }
    val tomorrowSchedule = remember(today, prayerState.city, prayerState.settings) {
        PrayerTimeCalculator.calculateDay(
            date = today.plusDays(1),
            city = prayerState.city,
            mazhab = prayerState.settings.mazhab,
            ihtiyatMinutes = prayerState.settings.ihtiyatMinutes,
        )
    }

    val fastingCountdown = remember(now, todaySchedule, tomorrowSchedule) {
        val imsakToday = parseTimeSafe(todaySchedule.imsak)?.let { LocalDateTime.of(today, it) }
        val maghribToday = parseTimeSafe(todaySchedule.maghrib)?.let { LocalDateTime.of(today, it) }
        val imsakTomorrow = parseTimeSafe(tomorrowSchedule.imsak)?.let { LocalDateTime.of(today.plusDays(1), it) }
        when {
            imsakToday != null && now.isBefore(imsakToday) ->
                Triple("Menuju Imsak / Sahur", Duration.between(now, imsakToday), todaySchedule.imsak)
            maghribToday != null && now.isBefore(maghribToday) ->
                Triple("Menuju Berbuka Puasa", Duration.between(now, maghribToday), todaySchedule.maghrib)
            imsakTomorrow != null ->
                Triple("Menuju Sahur Besok", Duration.between(now, imsakTomorrow), tomorrowSchedule.imsak)
            else -> Triple("Menuju Berbuka Puasa", Duration.ZERO, todaySchedule.maghrib)
        }
    }

    val ramadanCountdown = remember(now, ramadanStart, isInRamadan, todayHijri) {
        if (isInRamadan && todayHijri != null) {
            "Ramadhan Hari ke-${todayHijri.day}" to Duration.ZERO
        } else if (ramadanStart != null) {
            val target = ramadanStart.atStartOfDay()
            val d = Duration.between(now, target).let { if (it.isNegative) Duration.ZERO else it }
            "Hitung Mundur Ramadhan $ramadanYear H" to d
        } else {
            "Ramadhan $ramadanYear H" to Duration.ZERO
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "Hub Ramadhan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${prayerState.city.name} • Ramadhan $ramadanYear H",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("ramadan_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
            },
            actions = {
                if (selectedTab == RamadanTab.CHECKLIST || selectedTab == RamadanTab.KHATAM) {
                    IconButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.testTag("ramadan_reset_button"),
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset progres Ramadhan")
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        )

        // Hero Countdown Banner (Always visible above tabs for instant clarity)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = EmeraldMidnight,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(EmeraldMidnight, EmeraldPrimary))
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ramadanCountdown.first,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                            if (isInRamadan && todayHijri != null) {
                                Text(
                                    text = "${todayHijri.day} Ramadhan $ramadanYear H",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldLight,
                                )
                            } else {
                                val d = ramadanCountdown.second
                                val days = d.toDays()
                                val hrs = d.toHours() % 24
                                val mins = d.toMinutes() % 60
                                val secs = d.seconds % 60
                                Text(
                                    text = "${days}h : %02dj : %02dm : %02dd".format(hrs, mins, secs),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldLight,
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(GoldAccent.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Bedtime, contentDescription = null, tint = GoldLight)
                        }
                    }

                    // Live Berbuka / Sahur Countdown Bar
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.13f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    Icons.Default.WbTwilight,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column {
                                    Text(
                                        text = fastingCountdown.first,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f),
                                    )
                                    Text(
                                        text = "Pukul ${fastingCountdown.third}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            val fd = fastingCountdown.second
                            Text(
                                text = "%02d:%02d:%02d".format(
                                    fd.toHours(),
                                    fd.toMinutes() % 60,
                                    fd.seconds % 60,
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight,
                            )
                        }
                    }
                }
            }
        }

        SecondaryScrollableTabRow(
            selectedTabIndex = selectedTab.ordinal,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = EmeraldPrimary,
        ) {
            RamadanTab.entries.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = {
                        Text(
                            text = tab.label,
                            fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    modifier = Modifier.testTag("ramadan_tab_${tab.name.lowercase()}"),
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
                RamadanTab.IMSAKIYAH -> RamadanImsakiyahTab(
                    today = today,
                    rows = ramadanDays,
                    shortDateFmt = shortDateFmt,
                )

                RamadanTab.CHECKLIST -> RamadanChecklistTab(
                    fastedDays = ibadahState.ramadanFastedDays,
                    totalDays = ramadanDays.size.coerceAtLeast(30),
                    onToggleDay = onToggleFastedDay,
                )

                RamadanTab.KHATAM -> RamadanKhatamTab(
                    completedJuz = ibadahState.ramadanKhatamJuz,
                    onToggleJuz = onToggleKhatamJuz,
                )

                RamadanTab.JURNAL -> RamadanJournalTab(
                    defaultDay = if (isInRamadan && todayHijri != null) todayHijri.day else 1,
                    journalMap = ibadahState.ramadanJournal,
                    onSave = { day, note ->
                        onSaveJournal(day, note)
                        onShowMessage(
                            if (note.isBlank()) "Catatan hari ke-$day dihapus."
                            else "Jurnal Ramadhan hari ke-$day tersimpan."
                        )
                    },
                )
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Progres Ramadhan?") },
            text = { Text("Checklist puasa dan target khatam 30 Juz akan dikosongkan. Catatan jurnal tetap tersimpan.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                        onShowMessage("Checklist puasa & khatam berhasil direset.")
                    }
                ) {
                    Text("Reset", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Batal") }
            },
        )
    }
}

@Composable
private fun RamadanImsakiyahTab(
    today: LocalDate,
    rows: List<Triple<HijriDateParts, LocalDate, DailyPrayerSchedule>>,
    shortDateFmt: DateTimeFormatter,
) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text("H", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.5f))
                Text("Tgl", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.0f))
                Text("Imsak", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.75f), textAlign = TextAlign.Center)
                Text("Subuh", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.75f), textAlign = TextAlign.Center)
                Text("Dzuhur", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.75f), textAlign = TextAlign.Center)
                Text("Buka", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.75f), textAlign = TextAlign.Center)
                Text("Isya", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.75f), textAlign = TextAlign.End)
            }
        }

        items(rows, key = { it.second.toString() }) { (h, gDate, s) ->
            val isToday = gDate == today
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (isToday) EmeraldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${h.day}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (isToday) EmeraldPrimary else MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(0.5f))
                    Text(gDate.format(shortDateFmt), style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1.0f))
                    Text(s.imsak, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.75f), textAlign = TextAlign.Center)
                    Text(s.subuh, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.75f), textAlign = TextAlign.Center)
                    Text(s.dzuhur, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.75f), textAlign = TextAlign.Center)
                    Text(s.maghrib, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary, modifier = Modifier.weight(0.75f), textAlign = TextAlign.Center)
                    Text(s.isya, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.75f), textAlign = TextAlign.End)
                }
            }
        }
    }
}

@Composable
private fun RamadanChecklistTab(
    fastedDays: Set<Int>,
    totalDays: Int,
    onToggleDay: (Int) -> Unit,
) {
    val count = fastedDays.size
    val progress = (count.toFloat() / totalDays.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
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
                            text = "Checklist Puasa Ramadhan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "$count / $totalDays hari",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = EmeraldPrimary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                    Text(
                        text = "Ketuk nomor hari untuk menandai puasa yang telah ditunaikan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val rows = (1..30).chunked(5)
                rows.forEach { rowDays ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowDays.forEach { day ->
                            val checked = day in fastedDays
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (checked) EmeraldPrimary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (checked) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onToggleDay(day) }
                                    .testTag("ramadan_fast_day_$day"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        if (checked) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selesai",
                                                tint = GoldLight,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                        Text(
                                            text = "H-$day",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (checked) Color.White else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RamadanKhatamTab(
    completedJuz: Set<Int>,
    onToggleJuz: (Int) -> Unit,
) {
    val count = completedJuz.size
    val progress = (count / 30f).coerceIn(0f, 1f)
    val remaining = (30 - count).coerceAtLeast(0)

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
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
                            text = "Target Khatam 30 Juz",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "$count / 30 Juz",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = GoldAccent,
                        trackColor = GoldAccent.copy(alpha = 0.18f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                    Text(
                        text = if (remaining == 0) {
                            "MasyaAllah! Target khatam 30 Juz telah selesai."
                        } else {
                            "Sisa $remaining Juz. Rekomendasi ritme: 1 Juz/hari (±4 halaman setiap selesai sholat fardhu)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..30).chunked(5).forEach { rowJuz ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowJuz.forEach { juz ->
                            val done = juz in completedJuz
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (done) GoldAccent.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    if (done) 1.5.dp else 1.dp,
                                    if (done) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onToggleJuz(juz) }
                                    .testTag("ramadan_khatam_juz_$juz"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "Juz",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = "$juz",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (done) EmeraldPrimary else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RamadanJournalTab(
    defaultDay: Int,
    journalMap: Map<Int, String>,
    onSave: (Int, String) -> Unit,
) {
    var selectedDay by remember { mutableIntStateOf(defaultDay.coerceIn(1, 30)) }
    var draft by remember(selectedDay, journalMap) {
        mutableStateOf(journalMap[selectedDay] ?: "")
    }

    val sortedEntries = remember(journalMap) {
        journalMap.entries.sortedByDescending { it.key }
    }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Pilih Hari Ramadhan",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                (1..30).forEach { day ->
                    val hasEntry = !journalMap[day].isNullOrBlank()
                    FilterChip(
                        selected = selectedDay == day,
                        onClick = { selectedDay = day },
                        label = { Text(if (hasEntry) "H-$day •" else "H-$day") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Default.EditNote, contentDescription = null, tint = EmeraldPrimary)
                        Text(
                            text = "Jurnal Hari ke-$selectedDay Ramadhan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Tulis refleksi, target ibadah, doa khusus, atau amal kebaikan hari ini...") },
                        minLines = 4,
                        maxLines = 8,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ramadan_journal_input"),
                    )
                    Button(
                        onClick = { onSave(selectedDay, draft) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("ramadan_journal_save_button"),
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Simpan Catatan Hari ke-$selectedDay", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (sortedEntries.isNotEmpty()) {
            item {
                Text(
                    text = "Catatan Tersimpan (${sortedEntries.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            items(sortedEntries, key = { it.key }) { (day, note) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedDay = day },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Ramadhan Hari ke-$day",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                            )
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        IconButton(onClick = { onSave(day, "") }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus catatan hari ke-$day",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun parseTimeSafe(hhmm: String): LocalTime? {
    val clean = hhmm.trim().take(5)
    return runCatching { LocalTime.parse(clean) }.getOrNull()
}
