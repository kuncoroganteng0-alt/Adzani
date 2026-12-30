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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.calc.HijriDateConverter
import com.example.data.calc.HijriDateParts
import com.example.data.calc.IslamicMilestone
import com.example.data.calc.PrayerTimeCalculator
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.viewmodel.IbadahUiState
import com.example.ui.viewmodel.PrayerUiState
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private data class IslamicCalendarEvent(
    val date: LocalDate,
    val hijri: HijriDateParts,
    val milestone: IslamicMilestone,
    val daysAway: Long,
)

private enum class KalenderTab(val label: String) {
    BULANAN("Bulanan"),
    KONVERSI("Konversi"),
    RAMADHAN("Ramadhan"),
    HARI_BESAR("Hari Besar"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KalenderHijriahScreen(
    prayerState: PrayerUiState,
    ibadahState: IbadahUiState,
    onToggleIslamicReminder: (Boolean) -> Unit,
    onOpenRamadan: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val today = remember { LocalDate.now() }
    val todayHijri = remember(today) { HijriDateConverter.toHijriParts(today) }
    var selectedTab by remember { mutableStateOf(KalenderTab.BULANAN) }
    var visibleMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDate by remember { mutableStateOf(today) }

    val localeId = remember { Locale.forLanguageTag("id-ID") }
    val monthHeaderFmt = remember { DateTimeFormatter.ofPattern("MMMM yyyy", localeId) }
    val fullDateFmt = remember { DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", localeId) }
    val shortDateFmt = remember { DateTimeFormatter.ofPattern("d MMM yyyy", localeId) }

    val upcomingEvents = remember(today) {
        buildList {
            for (offset in 0L..380L) {
                val d = today.plusDays(offset)
                val h = HijriDateConverter.toHijriParts(d) ?: continue
                val milestone = HijriDateConverter.milestoneFor(h) ?: continue
                if (milestone.title.startsWith("Malam Ganjil")) continue
                add(
                    IslamicCalendarEvent(
                        date = d,
                        hijri = h,
                        milestone = milestone,
                        daysAway = offset,
                    )
                )
                if (size >= 16) break
            }
        }
    }

    val ramadanInfo = remember(today) { HijriDateConverter.currentOrNextRamadan(today) }
    val ramadanRows = remember(ramadanInfo, prayerState.city, prayerState.settings) {
        val year = ramadanInfo?.first ?: (todayHijri?.year ?: 1447)
        HijriDateConverter.gregorianDatesForHijriMonth(year, 8).map { (h, gDate) ->
            val sched = PrayerTimeCalculator.calculateDay(
                date = gDate,
                city = prayerState.city,
                mazhab = prayerState.settings.mazhab,
                ihtiyatMinutes = prayerState.settings.ihtiyatMinutes,
            )
            Triple(h, gDate, sched)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = stringResource(R.string.nav_kalender_hijriah),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = todayHijri?.formatted ?: "Kalender Islam & Jadwal Puasa",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("hijri_back_button"),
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
            KalenderTab.entries.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = {
                        Text(
                            text = tab.label,
                            fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    modifier = Modifier.testTag("hijri_tab_${tab.name.lowercase()}"),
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
                KalenderTab.BULANAN -> BulananTabContent(
                    today = today,
                    todayHijri = todayHijri,
                    visibleMonth = visibleMonth,
                    selectedDate = selectedDate,
                    monthHeaderFmt = monthHeaderFmt,
                    fullDateFmt = fullDateFmt,
                    prayerState = prayerState,
                    onPrevMonth = { visibleMonth = visibleMonth.minusMonths(1) },
                    onNextMonth = { visibleMonth = visibleMonth.plusMonths(1) },
                    onSelectDate = { selectedDate = it },
                    onJumpToday = {
                        visibleMonth = YearMonth.from(today)
                        selectedDate = today
                    },
                    onOpenRamadan = onOpenRamadan,
                )

                KalenderTab.KONVERSI -> KonversiTabContent(
                    today = today,
                    todayHijri = todayHijri,
                    fullDateFmt = fullDateFmt,
                )

                KalenderTab.RAMADHAN -> RamadhanCalendarTabContent(
                    today = today,
                    ramadanYear = ramadanInfo?.first,
                    ramadanStart = ramadanInfo?.second,
                    rows = ramadanRows,
                    cityLabel = prayerState.city.name,
                    shortDateFmt = shortDateFmt,
                    onOpenRamadanHub = onOpenRamadan,
                )

                KalenderTab.HARI_BESAR -> HariBesarTabContent(
                    events = upcomingEvents,
                    reminderEnabled = ibadahState.islamicEventReminderEnabled,
                    fullDateFmt = fullDateFmt,
                    onToggleReminder = { enabled ->
                        onToggleIslamicReminder(enabled)
                        onShowMessage(
                            if (enabled) "Pengingat hari-hari penting Islam diaktifkan."
                            else "Pengingat hari-hari penting Islam dinonaktifkan."
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun BulananTabContent(
    today: LocalDate,
    todayHijri: HijriDateParts?,
    visibleMonth: YearMonth,
    selectedDate: LocalDate,
    monthHeaderFmt: DateTimeFormatter,
    fullDateFmt: DateTimeFormatter,
    prayerState: PrayerUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onJumpToday: () -> Unit,
    onOpenRamadan: () -> Unit,
) {
    val selectedHijri = remember(selectedDate) { HijriDateConverter.toHijriParts(selectedDate) }
    val selectedLabels = remember(selectedDate, selectedHijri) {
        describeSunnahForDay(selectedDate, selectedHijri)
    }
    val selectedSchedule = remember(selectedDate, prayerState.city, prayerState.settings) {
        PrayerTimeCalculator.calculateDay(
            date = selectedDate,
            city = prayerState.city,
            mazhab = prayerState.settings.mazhab,
            ihtiyatMinutes = prayerState.settings.ihtiyatMinutes,
        )
    }
    val ramadanInfo = remember(today) { HijriDateConverter.currentOrNextRamadan(today) }
    val daysToRamadan = remember(ramadanInfo, today) {
        ramadanInfo?.second?.let { ChronoUnit.DAYS.between(today, it) }
    }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Today Hijri Hero Card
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
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tanggal Hijriah Hari Ini",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                            Text(
                                text = todayHijri?.formatted ?: "-",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight,
                            )
                            Text(
                                text = today.format(fullDateFmt),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                            )
                        }
                        if (selectedDate != today || visibleMonth != YearMonth.from(today)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onJumpToday),
                            ) {
                                Text(
                                    text = "Hari Ini",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldLight,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }

                    if (daysToRamadan != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenRamadan)
                                .testTag("hijri_open_ramadan_banner"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bedtime,
                                        contentDescription = null,
                                        tint = GoldLight,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    val rYear = ramadanInfo?.first ?: (todayHijri?.year ?: 1447)
                                    Text(
                                        text = when {
                                            daysToRamadan <= 0L -> "Ramadhan $rYear H sedang berlangsung — Buka Hub"
                                            else -> "$daysToRamadan hari menuju Ramadhan $rYear H"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = GoldLight,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Interactive Monthly Calendar Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onPrevMonth,
                            modifier = Modifier.testTag("hijri_prev_month"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Bulan sebelumnya",
                            )
                        }

                        val midHijri = remember(visibleMonth) {
                            HijriDateConverter.toHijriParts(visibleMonth.atDay(15))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = visibleMonth.format(monthHeaderFmt).replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            if (midHijri != null) {
                                Text(
                                    text = "${midHijri.monthName} ${midHijri.year} H",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldPrimary,
                                )
                            }
                        }

                        IconButton(
                            onClick = onNextMonth,
                            modifier = Modifier.testTag("hijri_next_month"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Bulan berikutnya",
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min").forEach { dayName ->
                            Text(
                                text = dayName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (dayName == "Jum") EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    val firstDay = visibleMonth.atDay(1)
                    val leadingEmpty = firstDay.dayOfWeek.value - 1
                    val daysInMonth = visibleMonth.lengthOfMonth()
                    val totalCells = ((leadingEmpty + daysInMonth + 6) / 7) * 7

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (row in 0 until (totalCells / 7)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                for (col in 0 until 7) {
                                    val index = row * 7 + col
                                    val dayNum = index - leadingEmpty + 1
                                    if (dayNum in 1..daysInMonth) {
                                        val date = visibleMonth.atDay(dayNum)
                                        val hijri = remember(date) { HijriDateConverter.toHijriParts(date) }
                                        val isToday = date == today
                                        val isSelected = date == selectedDate
                                        val isRamadan = hijri?.monthIndex == 8
                                        val isAyyamulBidh = hijri != null && hijri.day in 13..15 && !isRamadan
                                        val isSeninKamis = (date.dayOfWeek == DayOfWeek.MONDAY || date.dayOfWeek == DayOfWeek.THURSDAY) && !isRamadan
                                        val milestone = hijri?.let { HijriDateConverter.milestoneFor(it) }

                                        val bgColor = when {
                                            isSelected -> EmeraldPrimary
                                            isToday -> MaterialTheme.colorScheme.primaryContainer
                                            isRamadan -> EmeraldPrimary.copy(alpha = 0.16f)
                                            isAyyamulBidh -> GoldAccent.copy(alpha = 0.22f)
                                            isSeninKamis -> EmeraldPrimary.copy(alpha = 0.08f)
                                            else -> Color.Transparent
                                        }
                                        val textColor = when {
                                            isSelected -> Color.White
                                            isToday -> EmeraldPrimary
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.92f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(bgColor)
                                                .clickable { onSelectDate(date) },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = textColor,
                                                )
                                                if (hijri != null) {
                                                    Text(
                                                        text = hijri.day.toString(),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isSelected) Color.White.copy(alpha = 0.88f) else GoldAccent,
                                                        fontWeight = FontWeight.SemiBold,
                                                    )
                                                }
                                                if (milestone != null) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (isSelected) GoldLight
                                                                else if (milestone.isMajorHoliday) Color(0xFFD32F2F)
                                                                else EmeraldPrimary
                                                            ),
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.92f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CalendarLegendItem(color = EmeraldPrimary.copy(alpha = 0.25f), label = "Ramadhan")
                        CalendarLegendItem(color = GoldAccent.copy(alpha = 0.45f), label = "Ayyamul Bidh")
                        CalendarLegendItem(color = EmeraldPrimary.copy(alpha = 0.14f), label = "Senin / Kamis")
                        CalendarLegendItem(color = Color(0xFFD32F2F), label = "Hari Besar", isDot = true)
                    }
                }
            }
        }

        // Selected Day Details + Sahur/Berbuka Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.40f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = EmeraldPrimary)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = selectedDate.format(fullDateFmt),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = selectedHijri?.formatted ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    // Sahur & Berbuka times for selected day
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    Icons.Default.Bedtime,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column {
                                    Text(
                                        text = "Imsak / Sahur",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = selectedSchedule.imsak,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    Icons.Default.WbTwilight,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column {
                                    Text(
                                        text = "Berbuka / Maghrib",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = selectedSchedule.maghrib,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }

                    selectedLabels.forEach { note ->
                        Text(
                            text = "• $note",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KonversiTabContent(
    today: LocalDate,
    todayHijri: HijriDateParts?,
    fullDateFmt: DateTimeFormatter,
) {
    var modeHijriToMasehi by remember { mutableStateOf(true) }

    // Hijri -> Masehi inputs
    var hDay by remember { mutableIntStateOf(todayHijri?.day ?: 1) }
    var hMonth by remember { mutableIntStateOf(todayHijri?.monthIndex ?: 0) }
    var hYear by remember { mutableIntStateOf(todayHijri?.year ?: 1447) }

    // Masehi -> Hijri inputs
    var gDay by remember { mutableIntStateOf(today.dayOfMonth) }
    var gMonth by remember { mutableIntStateOf(today.monthValue) }
    var gYear by remember { mutableIntStateOf(today.year) }

    val masehiMonths = remember {
        listOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember",
        )
    }

    val convertedToGregorian = remember(hYear, hMonth, hDay) {
        HijriDateConverter.toGregorian(hYear, hMonth, hDay)
    }
    val convertedToHijri = remember(gYear, gMonth, gDay) {
        runCatching {
            val maxD = YearMonth.of(gYear, gMonth).lengthOfMonth()
            val d = LocalDate.of(gYear, gMonth, gDay.coerceIn(1, maxD))
            d to HijriDateConverter.toHijriParts(d)
        }.getOrNull()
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = modeHijriToMasehi,
                    onClick = { modeHijriToMasehi = true },
                    label = { Text("Hijriah → Masehi") },
                    leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldPrimary,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = GoldLight,
                    ),
                    modifier = Modifier.weight(1f).testTag("convert_mode_h_to_m"),
                )
                FilterChip(
                    selected = !modeHijriToMasehi,
                    onClick = { modeHijriToMasehi = false },
                    label = { Text("Masehi → Hijriah") },
                    leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldPrimary,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = GoldLight,
                    ),
                    modifier = Modifier.weight(1f).testTag("convert_mode_m_to_h"),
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
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (modeHijriToMasehi) {
                        Text(
                            text = "Pilih Tanggal Hijriah",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        StepperRow(
                            label = "Tanggal",
                            valueText = hDay.toString(),
                            onMinus = { hDay = if (hDay <= 1) 30 else hDay - 1 },
                            onPlus = { hDay = if (hDay >= 30) 1 else hDay + 1 },
                        )
                        StepperRow(
                            label = "Bulan Hijriah",
                            valueText = HijriDateConverter.monthNamesId[hMonth],
                            onMinus = { hMonth = if (hMonth <= 0) 11 else hMonth - 1 },
                            onPlus = { hMonth = if (hMonth >= 11) 0 else hMonth + 1 },
                        )
                        StepperRow(
                            label = "Tahun Hijriah",
                            valueText = "$hYear H",
                            onMinus = { hYear = (hYear - 1).coerceAtLeast(1300) },
                            onPlus = { hYear = (hYear + 1).coerceAtMost(1550) },
                        )
                    } else {
                        Text(
                            text = "Pilih Tanggal Masehi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        val maxDay = YearMonth.of(gYear, gMonth).lengthOfMonth()
                        StepperRow(
                            label = "Tanggal",
                            valueText = gDay.coerceIn(1, maxDay).toString(),
                            onMinus = { gDay = if (gDay <= 1) maxDay else gDay - 1 },
                            onPlus = { gDay = if (gDay >= maxDay) 1 else gDay + 1 },
                        )
                        StepperRow(
                            label = "Bulan Masehi",
                            valueText = masehiMonths[gMonth - 1],
                            onMinus = {
                                gMonth = if (gMonth <= 1) 12 else gMonth - 1
                                gDay = gDay.coerceAtMost(YearMonth.of(gYear, gMonth).lengthOfMonth())
                            },
                            onPlus = {
                                gMonth = if (gMonth >= 12) 1 else gMonth + 1
                                gDay = gDay.coerceAtMost(YearMonth.of(gYear, gMonth).lengthOfMonth())
                            },
                        )
                        StepperRow(
                            label = "Tahun Masehi",
                            valueText = gYear.toString(),
                            onMinus = {
                                gYear = (gYear - 1).coerceAtLeast(1900)
                                gDay = gDay.coerceAtMost(YearMonth.of(gYear, gMonth).lengthOfMonth())
                            },
                            onPlus = {
                                gYear = (gYear + 1).coerceAtMost(2100)
                                gDay = gDay.coerceAtMost(YearMonth.of(gYear, gMonth).lengthOfMonth())
                            },
                        )
                    }
                }
            }
        }

        // Conversion Result Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = EmeraldMidnight,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(EmeraldMidnight, EmeraldPrimary)))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = if (modeHijriToMasehi) "Hasil Konversi Masehi" else "Hasil Konversi Hijriah",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                    if (modeHijriToMasehi) {
                        Text(
                            text = convertedToGregorian?.format(fullDateFmt) ?: "Tanggal tidak valid",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = GoldLight,
                        )
                        Text(
                            text = "Dari: $hDay ${HijriDateConverter.monthNamesId[hMonth]} $hYear H",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                        )
                        val note = convertedToGregorian?.let { d ->
                            HijriDateConverter.toHijriParts(d)?.let { HijriDateConverter.milestoneFor(it) }
                        }
                        if (note != null) {
                            Text(
                                text = "Momentum: ${note.title}",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldLight,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    } else {
                        val (gDate, hParts) = convertedToHijri ?: (null to null)
                        Text(
                            text = hParts?.formatted ?: "Tanggal tidak valid",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = GoldLight,
                        )
                        Text(
                            text = "Dari: ${gDate?.format(fullDateFmt) ?: "-"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                        )
                        val note = hParts?.let { HijriDateConverter.milestoneFor(it) }
                        if (note != null) {
                            Text(
                                text = "Momentum: ${note.title}",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldLight,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                    Text(
                        text = "Basis hisab Umm al-Qura (perbedaan ±1 hari mengikuti sidang isbat / rukyatul hilal setempat).",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun RamadhanCalendarTabContent(
    today: LocalDate,
    ramadanYear: Int?,
    ramadanStart: LocalDate?,
    rows: List<Triple<HijriDateParts, LocalDate, com.example.data.model.DailyPrayerSchedule>>,
    cityLabel: String,
    shortDateFmt: DateTimeFormatter,
    onOpenRamadanHub: () -> Unit,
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
                        .background(Brush.horizontalGradient(listOf(EmeraldMidnight, EmeraldPrimary)))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Kalender & Jadwal Puasa Ramadhan ${ramadanYear ?: ""} H",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldLight,
                    )
                    Text(
                        text = buildString {
                            append("Perkiraan mulai ")
                            append(ramadanStart?.format(shortDateFmt) ?: "-")
                            append(" • Jadwal sahur & berbuka untuk $cityLabel")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                    Button(
                        onClick = onOpenRamadanHub,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = EmeraldMidnight,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("ramadan_tab_open_hub_button"),
                    ) {
                        Text(
                            text = "Buka Hub Ramadhan (Checklist & Khatam)",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // Header Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text("Hari", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.7f))
                Text("Tanggal", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f))
                Text("Imsak", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
                Text("Subuh", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
                Text("Berbuka", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.85f), textAlign = TextAlign.End)
            }
        }

        items(rows, key = { it.second.toString() }) { (h, gDate, sched) ->
            val isToday = gDate == today
            val isSpecial = h.day == 17 || h.day in listOf(21, 23, 25, 27, 29)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when {
                    isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    isSpecial -> GoldAccent.copy(alpha = 0.12f)
                    else -> MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    1.dp,
                    if (isToday) EmeraldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${h.day}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isToday) EmeraldPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(0.7f),
                    )
                    Column(modifier = Modifier.weight(1.4f)) {
                        Text(
                            text = gDate.format(shortDateFmt),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (h.day == 17) {
                            Text("Nuzulul Qur'an", style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                        } else if (h.day in listOf(21, 23, 25, 27, 29)) {
                            Text("Malam Ganjil", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                        }
                    }
                    Text(sched.imsak, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
                    Text(sched.subuh, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
                    Text(
                        sched.maghrib,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary,
                        modifier = Modifier.weight(0.85f),
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}

@Composable
private fun HariBesarTabContent(
    events: List<IslamicCalendarEvent>,
    reminderEnabled: Boolean,
    fullDateFmt: DateTimeFormatter,
    onToggleReminder: (Boolean) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Reminder Toggle Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pengingat Hari-Hari Penting Islam",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Tandai 1 Muharram, Maulid, Isra Mi'raj, Ramadhan, Idulfitri, Iduladha & puasa sunnah utama.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = onToggleReminder,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldPrimary,
                        ),
                        modifier = Modifier.testTag("hijri_event_reminder_switch"),
                    )
                }
            }
        }

        // Key Sunnah Fasting Schedule Summary
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = GoldAccent.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Jadwal Puasa Sunnah Sepanjang Tahun",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text("• Senin & Kamis: setiap pekan di luar bulan Ramadhan & hari tasyrik.", style = MaterialTheme.typography.bodySmall)
                    Text("• Ayyamul Bidh: tanggal 13, 14, dan 15 setiap bulan Hijriah.", style = MaterialTheme.typography.bodySmall)
                    Text("• Puasa Syawal: 6 hari di bulan Syawal (mulai 2 Syawal).", style = MaterialTheme.typography.bodySmall)
                    Text("• Tasu'a & Asyura: 9 & 10 Muharram.", style = MaterialTheme.typography.bodySmall)
                    Text("• Tarwiyah & Arafah: 8 & 9 Dzulhijjah.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            Text(
                text = "Daftar Hari Besar Islam Mendatang",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        items(events, key = { "${it.date}_${it.milestone.title}" }) { event ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (event.milestone.isMajorHoliday) GoldAccent.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (event.milestone.isMajorHoliday) GoldAccent.copy(alpha = 0.22f)
                                else MaterialTheme.colorScheme.primaryContainer
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (event.milestone.isMajorHoliday) GoldAccent else EmeraldPrimary,
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = event.milestone.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${event.hijri.formatted} • ${event.date.format(fullDateFmt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = event.milestone.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (event.milestone.isMajorHoliday) GoldAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = if (event.daysAway == 0L) "Hari ini" else "${event.daysAway}h",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (event.milestone.isMajorHoliday) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepperRow(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = onMinus,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Kurangi $label")
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 104.dp),
            )
            IconButton(
                onClick = onPlus,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah $label", tint = EmeraldPrimary)
            }
        }
    }
}

@Composable
private fun CalendarLegendItem(
    color: Color,
    label: String,
    isDot: Boolean = false,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(if (isDot) 8.dp else 12.dp)
                .clip(if (isDot) CircleShape else RoundedCornerShape(3.dp))
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun describeSunnahForDay(date: LocalDate, hijri: HijriDateParts?): List<String> {
    val notes = mutableListOf<String>()
    if (hijri != null) {
        HijriDateConverter.milestoneFor(hijri)?.let { m ->
            notes += "${m.title} — ${m.description}"
        }
        if (HijriDateConverter.isForbiddenToFast(hijri)) {
            notes += "Hari Raya / Tasyrik: Diharamkan berpuasa pada hari ini."
        } else if (hijri.monthIndex == 8) {
            notes += "Bulan Ramadhan: Ibadah Puasa Fardhu, sahur, berbuka & sholat Tarawih."
        } else {
            if (hijri.day in 13..15) {
                notes += "Puasa Sunnah Ayyamul Bidh (tanggal ${hijri.day} Hijriah)."
            }
            if (date.dayOfWeek == DayOfWeek.MONDAY) {
                notes += "Disunnahkan Puasa Sunnah Senin."
            } else if (date.dayOfWeek == DayOfWeek.THURSDAY) {
                notes += "Disunnahkan Puasa Sunnah Kamis."
            }
        }
    }
    if (date.dayOfWeek == DayOfWeek.FRIDAY) {
        notes += "Hari Jum'at: Disunnahkan membaca Surah Al-Kahfi & memperbanyak shalawat."
    }
    if (notes.isEmpty()) {
        notes += "Hari biasa — tetap jaga sholat fardhu, Dhuha, dzikir pagi petang & tilawah."
    }
    return notes
}
