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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.PrayerKey
import com.example.notifications.PrayerNotificationHelper
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.viewmodel.IbadahUiState
import com.example.ui.viewmodel.PrayerUiState
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class PrayerFilter(val label: String) {
    ALL("Semua (9)"),
    OBLIGATORY("Sholat Wajib (5)"),
    OTHER("Waktu Utama (4)"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaktuSholatScreen(
    uiState: PrayerUiState,
    ibadahState: IbadahUiState,
    onBack: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onRefreshGps: () -> Unit,
    onOpenImsakiyah: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSholatSunnah: () -> Unit,
    onTogglePrayerNotification: (PrayerKey) -> Unit,
    onToggleCompletedPrayer: (PrayerKey) -> Unit,
) {
    BackHandler(onBack = onBack)

    val schedule = uiState.todaySchedule
    val nextPrayer = uiState.nextPrayer
    val localeId = remember { Locale.forLanguageTag("id-ID") }
    val dateFormatted = remember(schedule.date) {
        val fmt = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", localeId)
        schedule.date.format(fmt)
    }

    val allOrderedKeys = remember {
        listOf(
            PrayerKey.IMSAK,
            PrayerKey.SUBUH,
            PrayerKey.TERBIT,
            PrayerKey.DHUHA,
            PrayerKey.DZUHUR,
            PrayerKey.ASHAR,
            PrayerKey.MAGHRIB,
            PrayerKey.ISYA,
            PrayerKey.TAHAJUD,
        )
    }
    var selectedFilter by remember { mutableStateOf(PrayerFilter.ALL) }
    val visibleKeys = remember(selectedFilter) {
        when (selectedFilter) {
            PrayerFilter.ALL -> allOrderedKeys
            PrayerFilter.OBLIGATORY -> allOrderedKeys.filter { it.isObligatory }
            PrayerFilter.OTHER -> allOrderedKeys.filter { !it.isObligatory }
        }
    }
    val completedCount = remember(ibadahState.completedPrayersToday) {
        ibadahState.completedPrayersToday.count { it.isObligatory }
    }
    val citySubtitle = remember(uiState.city) {
        buildList {
            add(uiState.city.name)
            if (uiState.city.district.isNotBlank()) add(uiState.city.district)
            add(uiState.city.timeZone.label)
        }.joinToString(" • ")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.nav_waktu_sholat),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = citySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("waktu_sholat_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefreshGps,
                        enabled = !uiState.isLocatingGps,
                        modifier = Modifier.testTag("waktu_sholat_gps_button"),
                    ) {
                        if (uiState.isLocatingGps) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = stringResource(R.string.cd_location_gps),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("waktu_sholat_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Hero Countdown + Progress Card
                item {
                    val nextAdzanLabel = nextPrayer?.let {
                        PrayerNotificationHelper.effectiveAdzanLabel(
                            it.key,
                            uiState.settings.adzanSound,
                            uiState.settings.adzanSubuhSound,
                        )
                    } ?: uiState.settings.adzanSound.label

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = EmeraldMidnight,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.34f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            val isPreview = LocalInspectionMode.current
                            if (isPreview) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(Brush.horizontalGradient(listOf(EmeraldMidnight, EmeraldPrimary))),
                                )
                            } else {
                                AsyncImage(
                                    model = R.drawable.img_mosque_hero,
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
                                        Brush.horizontalGradient(
                                            listOf(
                                                EmeraldMidnight.copy(alpha = 0.94f),
                                                EmeraldPrimary.copy(alpha = 0.68f),
                                            )
                                        )
                                    ),
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color.Transparent, GoldAccent.copy(alpha = 0.8f), Color.Transparent)
                                        )
                                    ),
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dateFormatted,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White.copy(alpha = 0.88f),
                                        )
                                        if (schedule.hijriDate.isNotBlank()) {
                                            Text(
                                                text = schedule.hijriDate,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = GoldLight,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.14f),
                                    ) {
                                        Text(
                                            text = schedule.sourceLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                }

                                if (nextPrayer != null) {
                                    Text(
                                        text = "${stringResource(R.string.label_next_prayer)} ${nextPrayer.key.displayName}${if (nextPrayer.isTomorrow) " (Besok)" else ""}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White.copy(alpha = 0.92f),
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom,
                                    ) {
                                        Text(
                                            text = formatPrayerCountdown(nextPrayer.remainingMillis),
                                            style = MaterialTheme.typography.displayLarge,
                                            color = Color.White,
                                        )
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = nextPrayer.key.arabicName,
                                                fontFamily = AmiriArabic,
                                                fontSize = 24.sp,
                                                color = GoldLight,
                                            )
                                            Text(
                                                text = "Pukul ${nextPrayer.targetTime} ${uiState.city.timeZone.label}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White.copy(alpha = 0.9f),
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "Adzan: $nextAdzanLabel • Pra-Adzan: ${uiState.settings.preReminderSound.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.82f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )

                                // Fardhu Progress Bar
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Progres Sholat Wajib Hari Ini",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldLight,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = "$completedCount / 5 selesai",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { completedCount / 5f },
                                        color = GoldAccent,
                                        trackColor = Color.White.copy(alpha = 0.2f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50)),
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick Actions Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        QuickShortcutChip(
                            label = "Imsakiyah",
                            icon = Icons.Default.CalendarMonth,
                            onClick = onOpenImsakiyah,
                            testTag = "waktu_sholat_imsakiyah_button",
                            modifier = Modifier.weight(1f),
                        )
                        QuickShortcutChip(
                            label = "Ubah Kota",
                            icon = Icons.Default.LocationOn,
                            onClick = onOpenCityPicker,
                            testTag = "waktu_sholat_city_button",
                            modifier = Modifier.weight(1f),
                        )
                        QuickShortcutChip(
                            label = "Atur Adzan",
                            icon = Icons.Default.Tune,
                            onClick = onOpenSettings,
                            testTag = "waktu_sholat_adzan_settings_button",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Filter Chips
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(PrayerFilter.entries, key = { it.name }) { filter ->
                            val selected = selectedFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = { selectedFilter = filter },
                                label = {
                                    Text(
                                        text = filter.label,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("waktu_sholat_filter_${filter.name.lowercase()}"),
                            )
                        }
                    }
                }

                // Detailed Prayer Time Cards
                items(visibleKeys, key = { it.name }) { key ->
                    val isNext = nextPrayer?.key == key && !nextPrayer.isTomorrow
                    val notifEnabled = uiState.settings.enabledPrayers.contains(key)
                    val isChecked = ibadahState.completedPrayersToday.contains(key)
                    val timeStr = schedule.timeFor(key)

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isNext) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        tonalElevation = if (isNext) 2.dp else 0.5.dp,
                        border = BorderStroke(
                            width = if (isNext) 1.5.dp else 1.dp,
                            color = if (isNext) GoldAccent.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 8.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (key.isObligatory) {
                                IconButton(
                                    onClick = { onToggleCompletedPrayer(key) },
                                    modifier = Modifier.testTag("check_prayer_${key.name.lowercase()}"),
                                ) {
                                    Icon(
                                        imageVector = if (isChecked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = if (isChecked) "Sholat ${key.displayName} selesai" else "Tandai sholat ${key.displayName}",
                                        tint = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    )
                                }
                            } else {
                                Spacer(Modifier.width(12.dp))
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = key.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = key.arabicName,
                                        fontFamily = AmiriArabic,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    if (isNext) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primary,
                                        ) {
                                            Text(
                                                text = "Berikutnya",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                                val subtitleText = when {
                                    key == PrayerKey.SUBUH && notifEnabled ->
                                        "Khusus: ${PrayerNotificationHelper.effectiveAdzanLabel(key, uiState.settings.adzanSound, uiState.settings.adzanSubuhSound)}"
                                    key.isObligatory && uiState.settings.preAdzanReminder && notifEnabled ->
                                        "Pra-adzan 10 menit & ${uiState.settings.adzanSound.label}"
                                    key.isObligatory -> "Sholat Fardhu"
                                    key == PrayerKey.IMSAK -> "Batas akhir sahur (10 mnt sebelum Subuh)"
                                    key == PrayerKey.TERBIT -> "Awal waktu matahari terbit"
                                    key == PrayerKey.DHUHA -> "Awal waktu sholat sunnah Dhuha"
                                    key == PrayerKey.TAHAJUD -> "Awal sepertiga malam terakhir"
                                    else -> "Waktu Utama"
                                }
                                Text(
                                    text = subtitleText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = timeStr,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = uiState.city.timeZone.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Spacer(Modifier.width(2.dp))

                            IconButton(
                                onClick = { onTogglePrayerNotification(key) },
                                modifier = Modifier.testTag("toggle_prayer_${key.name.lowercase()}"),
                            ) {
                                Icon(
                                    imageVector = if (notifEnabled) {
                                        Icons.Default.NotificationsActive
                                    } else {
                                        Icons.Default.NotificationsOff
                                    },
                                    contentDescription = if (notifEnabled) "Nonaktifkan adzan ${key.displayName}" else "Aktifkan adzan ${key.displayName}",
                                    tint = if (notifEnabled) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    },
                                )
                            }
                        }
                    }
                }

                // Shortcut Banner to Sholat Sunnah Page
                item {
                    Surface(
                        onClick = onOpenSholatSunnah,
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .testTag("waktu_sholat_to_sunnah_button"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Lihat Sholat Sunnah Hari Ini",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Tahajud, Dhuha, Rawatib, Witir lengkap dengan niat & audio",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary,
                            ) {
                                Text(
                                    text = "Buka",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                // Methodology & GPS Info Footer
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "Metode Hisab & Ketelitian Lokasi",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Sumber: ${schedule.sourceLabel} • Mazhab Ashar: ${uiState.settings.mazhab.label} • Ihtiyat: +${uiState.settings.ihtiyatMinutes} menit.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "Koordinat: ${uiState.city.formattedCoords()}${if (uiState.city.isGps && uiState.city.accuracyMeters != null) " • Akurasi ±${uiState.city.accuracyMeters.toInt()}m" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (uiState.city.fullAddress.isNotBlank()) {
                                    Text(
                                        text = uiState.city.fullAddress,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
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

@Composable
private fun QuickShortcutChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        tonalElevation = 1.dp,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun formatPrayerCountdown(millis: Long): String {
    val totalSec = (millis / 1000L).coerceAtLeast(0L)
    val hrs = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    return "%02d:%02d:%02d".format(hrs, mins, secs)
}
