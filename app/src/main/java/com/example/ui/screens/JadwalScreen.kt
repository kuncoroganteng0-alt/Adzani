package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.ui.components.ProfileAvatar
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.viewmodel.IbadahUiState
import com.example.ui.viewmodel.PrayerUiState
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun JadwalScreen(
    uiState: PrayerUiState,
    ibadahState: IbadahUiState,
    onOpenProfile: () -> Unit,
    onPickProfilePhoto: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onRefreshGps: () -> Unit,
    onOpenWaktuSholat: () -> Unit,
    onOpenSholatSunnah: () -> Unit,
    onOpenImsakiyah: () -> Unit,
    onOpenKiblat: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenZakat: () -> Unit,
    onOpenAsmaulHusna: () -> Unit,
    onOpenDzikirPagiPetang: () -> Unit,
    onOpenKalenderHijriah: () -> Unit,
    onOpenDzikirSholat: () -> Unit,
    onOpenPuasaQadha: () -> Unit,
    onOpenAyatPilihan: () -> Unit,
    onOpenTargetIbadah: () -> Unit,
    onOpenKisahNabi: () -> Unit,
    onOpenHadisHarian: () -> Unit,
    onOpenSholawatJumat: () -> Unit,
    onOpenFidyah: () -> Unit,
    onOpenRamadan: () -> Unit,
    onOpenBelajarIslam: () -> Unit,
    onOpenBelajarQuran: () -> Unit,
    onOpenMasjidTerdekat: () -> Unit,
    onOpenInfoAplikasi: () -> Unit,
    onOpenPanduan: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLicense: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val schedule = uiState.todaySchedule
    val nextPrayer = uiState.nextPrayer
    val localeId = remember { Locale.forLanguageTag("id-ID") }
    val dateFormatted = remember(schedule.date) {
        val fmt = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", localeId)
        schedule.date.format(fmt)
    }
    val fardhuKeys = remember {
        listOf(
            PrayerKey.SUBUH,
            PrayerKey.DZUHUR,
            PrayerKey.ASHAR,
            PrayerKey.MAGHRIB,
            PrayerKey.ISYA,
        )
    }
    val completedCount = remember(ibadahState.completedPrayersToday) {
        ibadahState.completedPrayersToday.count { it.isObligatory }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Profile Greeting Card
            item {
                Surface(
                    onClick = onOpenProfile,
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.28f)),
                    shadowElevation = 0.5.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 68.dp)
                        .testTag("jadwal_profile_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ProfileAvatar(
                            name = ibadahState.profileName,
                            avatarPath = ibadahState.profileAvatarPath,
                            size = 48.dp,
                            showCameraBadge = true,
                            onClick = onPickProfilePhoto,
                            modifier = Modifier.testTag("jadwal_profile_avatar"),
                        )

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Assalamu'alaikum, ${ibadahState.profileName}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = ibadahState.profileNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                        ) {
                            Text(
                                text = "$completedCount/5 Sholat",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Buka profil",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Location selector + GPS + Settings
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = onOpenCityPicker,
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("select_city_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = uiState.city.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    if (uiState.city.isGps) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                        ) {
                                            Text(
                                                text = uiState.city.accuracyMeters?.let { "GPS ±${it.toInt()}m" } ?: "GPS",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                }
                                val detailLine = buildList {
                                    if (uiState.city.district.isNotBlank()) add(uiState.city.district)
                                    add(uiState.city.province)
                                    add(uiState.city.timeZone.label)
                                }.joinToString(" • ")
                                Text(
                                    text = detailLine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (uiState.city.isGps) {
                                    Text(
                                        text = uiState.city.fullAddress.ifBlank { uiState.city.formattedCoords() },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.38f)),
                    ) {
                        IconButton(
                            onClick = onRefreshGps,
                            enabled = !uiState.isLocatingGps,
                            modifier = Modifier.testTag("refresh_gps_button"),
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
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.38f)),
                    ) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("open_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = stringResource(R.string.cd_settings),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // Hero Next-Prayer Countdown Card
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
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.28f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 188.dp),
                    ) {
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
                                    .alpha(0.36f),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            EmeraldMidnight.copy(alpha = 0.92f),
                                            EmeraldPrimary.copy(alpha = 0.62f),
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
                                        listOf(Color.Transparent, GoldAccent.copy(alpha = 0.72f), Color.Transparent)
                                    )
                                ),
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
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
                                        color = Color.White.copy(alpha = 0.85f),
                                    )
                                    if (schedule.hijriDate.isNotBlank()) {
                                        Text(
                                            text = schedule.hijriDate,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = GoldLight,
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

                            Spacer(Modifier.height(2.dp))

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
                                        text = formatCountdown(nextPrayer.remainingMillis),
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
                        }
                    }
                }
            }

            // Compact Summary Card: Waktu Sholat Hari Ini -> Dedicated Standalone Page
            item {
                Surface(
                    onClick = onOpenWaktuSholat,
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .testTag("open_waktu_sholat_summary_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmeraldMidnight,
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.48f)),
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Brush.linearGradient(listOf(EmeraldMidnight, EmeraldPrimary))),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = GoldLight,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.nav_waktu_sholat),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "9 waktu lengkap • $completedCount/5 selesai",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Lihat Semua",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            fardhuKeys.forEach { key ->
                                val isNext = nextPrayer?.key == key && !nextPrayer.isTomorrow
                                val isDone = ibadahState.completedPrayersToday.contains(key)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isNext -> MaterialTheme.colorScheme.primary
                                        isDone -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    },
                                    border = when {
                                        isNext -> BorderStroke(1.dp, GoldAccent)
                                        isDone -> BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f))
                                        else -> null
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            if (isDone && !isNext) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = EmeraldPrimary,
                                                    modifier = Modifier.size(10.dp),
                                                )
                                            }
                                            Text(
                                                text = key.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isNext) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Text(
                                            text = schedule.timeFor(key),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isNext) GoldLight else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Compact Summary Card: Sholat Sunnah Hari Ini -> Dedicated Standalone Page
            item {
                val activeSunnah = uiState.sunnahItems.filter { it.isActiveNow }
                Surface(
                    onClick = onOpenSholatSunnah,
                    shape = RoundedCornerShape(20.dp),
                    color = if (activeSunnah.isNotEmpty()) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    tonalElevation = 1.dp,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (activeSunnah.isNotEmpty()) GoldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.32f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_sholat_sunnah_summary_card"),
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
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmeraldMidnight,
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.48f)),
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Brush.linearGradient(listOf(EmeraldMidnight, EmeraldPrimary))),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.WbTwilight,
                                            contentDescription = null,
                                            tint = GoldLight,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.label_sunnah_prayers),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = if (activeSunnah.isNotEmpty()) {
                                            "Berlangsung: ${activeSunnah.joinToString(", ") { it.title }}"
                                        } else {
                                            "Jadwal, niat, keutamaan & audio"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Buka",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            uiState.sunnahItems.forEach { sunnah ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (sunnah.isActiveNow) {
                                        GoldAccent.copy(alpha = 0.25f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    },
                                    border = if (sunnah.isActiveNow) BorderStroke(1.dp, GoldAccent) else null,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = if (sunnah.isActiveNow) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = sunnah.title.removePrefix("Sholat "),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (sunnah.isActiveNow) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Unified Icon-Backed Ibadah & Services Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Layanan & Ibadah",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Akses cepat ibadah, ilmu & panduan harian",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f)),
                        ) {
                            Text(
                                text = "20 Fitur",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    ServiceGroupLabel("Ramadhan, Belajar & Masjid")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionIconTile(
                            title = "Hub Ramadhan",
                            subtitle = "Imsakiyah, Khatam & Jurnal",
                            icon = Icons.Default.Bedtime,
                            testTag = "open_ramadan_quick_button",
                            onClick = onOpenRamadan,
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionIconTile(
                            title = "Masjid Terdekat",
                            subtitle = "Cari via GPS & Peta",
                            icon = Icons.Default.Mosque,
                            testTag = "open_masjid_quick_button",
                            onClick = onOpenMasjidTerdekat,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionIconTile(
                            title = "Belajar Islam",
                            subtitle = "Materi & Kuis Kilat",
                            icon = Icons.Default.School,
                            testTag = "open_belajar_islam_quick_button",
                            onClick = onOpenBelajarIslam,
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionIconTile(
                            title = "Belajar Al-Quran",
                            subtitle = "Hijaiyah, Tajwid & Iqro",
                            icon = Icons.Default.MenuBook,
                            testTag = "open_belajar_quran_quick_button",
                            onClick = onOpenBelajarQuran,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    ServiceGroupLabel("Jadwal & Arah")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionIconTile(
                            title = "Imsakiyah",
                            subtitle = "Jadwal Bulanan",
                            icon = Icons.Default.AccessTime,
                            testTag = "open_imsakiyah_button",
                            onClick = onOpenImsakiyah,
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionIconTile(
                            title = "Arah Kiblat",
                            subtitle = "${"%.1f".format(uiState.qiblaBearing)}° ke Ka'bah",
                            icon = Icons.Default.Explore,
                            testTag = "open_kiblat_quick_button",
                            onClick = onOpenKiblat,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionIconTile(
                            title = "Kalender Hijriah",
                            subtitle = "Ayyamul Bidh",
                            icon = Icons.Default.CalendarMonth,
                            testTag = "open_hijri_calendar_quick_button",
                            onClick = onOpenKalenderHijriah,
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionIconTile(
                            title = "Target Ibadah",
                            subtitle = "${ibadahState.dailyTargetItems.size}/7 sunnah hari ini",
                            icon = Icons.Default.TaskAlt,
                            testTag = "open_target_ibadah_quick_button",
                            onClick = onOpenTargetIbadah,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    ServiceGroupLabel("Dzikir, Doa & Ilmu")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionIconTile(
                            title = "Ayat & Doa Nabi",
                            subtitle = "Audio Ayat Pilihan",
                            icon = Icons.Default.AutoStories,
                            testTag = "open_ayat_pilihan_quick_button",
                            onClick = onOpenAyatPilihan,
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionIconTile(
                            title = "Dzikir Pagi Petang",
                            subtitle = "Al-Ma'tsurat & Audio",
                            icon = Icons.Default.WbTwilight,
                            testTag = "open_dzikir_quick_button",
                            onClick = onOpenDzikirPagiPetang,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionIconTile(
                            title = "Wirid Ba'da Sholat",
                            subtitle = "Dzikir & Doa Fardhu",
                            icon = Icons.Default.VolunteerActivism,
                            testTag = "open_dzikir_sholat_quick_button",
                            onClick = onOpenDzikirSholat,
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionIconTile(
                            title = "Tasbih Digital",
                            subtitle = "${"%,d".format(localeId, ibadahState.tasbihTotalLifetime)}× Dzikir",
                            icon = Icons.Default.Adjust,
                            testTag = "open_tasbih_quick_button",
                            onClick = onOpenTasbih,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionIconTile(
                            title = "Kisah 25 Nabi",
                            subtitle = "Siroh & Ilustrasi",
                            icon = Icons.Default.HistoryEdu,
                            testTag = "open_kisah_nabi_quick_button",
                            onClick = onOpenKisahNabi,
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionIconTile(
                            title = "Hadis Harian",
                            subtitle = "Shahih & Hikmah",
                            icon = Icons.Default.FormatQuote,
                            testTag = "open_hadis_harian_quick_button",
                            onClick = onOpenHadisHarian,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionIconTile(
                            title = "Shalawat & Jum'at",
                            subtitle = "Amalan & Audio",
                            icon = Icons.Default.AutoAwesome,
                            testTag = "open_sholawat_jumat_quick_button",
                            onClick = onOpenSholawatJumat,
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionIconTile(
                            title = "Asmaul Husna",
                            subtitle = "99 Nama Indah Allah",
                            icon = Icons.Default.Star,
                            testTag = "open_asmaul_husna_quick_button",
                            onClick = onOpenAsmaulHusna,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    ServiceGroupLabel("Zakat, Puasa & Panduan")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionIconTile(
                            title = "Kalkulator Zakat",
                            subtitle = "Fitrah, Profesi & Maal",
                            icon = Icons.Default.AccountBalanceWallet,
                            testTag = "open_zakat_quick_button",
                            onClick = onOpenZakat,
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionIconTile(
                            title = "Kalkulator Fidyah",
                            subtitle = "BAZNAS & Beras",
                            icon = Icons.Default.ReceiptLong,
                            testTag = "open_fidyah_quick_button",
                            onClick = onOpenFidyah,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionIconTile(
                            title = "Puasa & Qadha",
                            subtitle = if (ibadahState.qadhaDebtDays > 0) "${ibadahState.qadhaDebtDays} hari hutang" else "Sunnah, Catatan & Niat",
                            icon = Icons.Default.EventAvailable,
                            testTag = "open_puasa_qadha_quick_button",
                            onClick = onOpenPuasaQadha,
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionIconTile(
                            title = "Panduan Ibadah",
                            subtitle = "Wudhu, Sholat & Doa",
                            icon = Icons.Default.FactCheck,
                            testTag = "open_panduan_quick_button",
                            onClick = onOpenPanduan,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    Surface(
                        onClick = onOpenInfoAplikasi,
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        shadowElevation = 0.5.dp,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.36f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .testTag("open_info_aplikasi_quick_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                                color = EmeraldMidnight,
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.linearGradient(
                                                listOf(EmeraldMidnight, EmeraldPrimary)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "Info Aplikasi",
                                        tint = GoldLight,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Info Aplikasi & Metodologi Hisab",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Versi aplikasi, referensi Kemenag/BAZNAS & lisensi",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // License Footer Card
            item {
                Surface(
                    onClick = onOpenLicense,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(top = 4.dp, bottom = 16.dp)
                        .testTag("license_footer_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Adzani • ${stringResource(R.string.license_badge_text)}",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                text = stringResource(R.string.license_summary),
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

@Composable
private fun ServiceGroupLabel(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(start = 2.dp, top = 8.dp, bottom = 1.dp),
    ) {
        Box(
            modifier = Modifier
                .width(14.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(GoldAccent),
        )
        Text(
            text = text.uppercase(Locale.getDefault()),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.85.sp,
        )
    }
}

@Composable
private fun QuickActionIconTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 0.5.dp,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.28f)),
        modifier = modifier
            .heightIn(min = 70.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(13.dp),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.48f)),
                color = EmeraldMidnight,
                modifier = Modifier.size(44.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(EmeraldMidnight, EmeraldPrimary))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = GoldLight,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun formatCountdown(millis: Long): String {
    val totalSec = (millis / 1000L).coerceAtLeast(0L)
    val hrs = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    return "%02d:%02d:%02d".format(hrs, mins, secs)
}
