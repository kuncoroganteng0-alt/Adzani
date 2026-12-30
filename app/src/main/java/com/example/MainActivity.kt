package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.foundation.background
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notifications.PrayerAlarmScheduler
import com.example.notifications.PrayerNotificationHelper
import com.example.notifications.PreviewSoundKind
import com.example.ui.components.CityPickerSheet
import com.example.ui.components.ImsakiyahSheet
import com.example.ui.components.LicenseDialog
import com.example.ui.screens.AsmaulHusnaScreen
import com.example.ui.screens.AyatPilihanScreen
import com.example.ui.screens.BelajarIslamScreen
import com.example.ui.screens.BelajarQuranScreen
import com.example.ui.screens.DzikirPagiPetangScreen
import com.example.ui.screens.DzikirSholatScreen
import com.example.ui.screens.FidyahScreen
import com.example.ui.screens.HadisHarianScreen
import com.example.ui.screens.InfoAplikasiScreen
import com.example.ui.screens.JadwalScreen
import com.example.ui.screens.KalenderHijriahScreen
import com.example.ui.screens.KiblatScreen
import com.example.ui.screens.KisahNabiScreen
import com.example.ui.screens.MasjidTerdekatScreen
import com.example.ui.screens.PanduanScreen
import com.example.ui.screens.PengaturanScreen
import com.example.ui.screens.ProfilScreen
import com.example.ui.screens.PuasaQadhaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.RamadanScreen
import com.example.ui.screens.SholatSunnahScreen
import com.example.ui.screens.SholawatJumatScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SurahDetailScreen
import com.example.ui.screens.TargetIbadahScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.screens.WaktuSholatScreen
import com.example.ui.screens.ZakatScreen
import com.example.ui.theme.SakinahTheme
import com.example.ui.viewmodel.IbadahViewModel
import com.example.ui.viewmodel.PrayerViewModel
import com.example.ui.viewmodel.QuranViewModel
import kotlinx.coroutines.launch

enum class AdzaniTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    JADWAL(R.string.nav_jadwal, Icons.Filled.AccessTime, Icons.Outlined.AccessTime, "nav_jadwal"),
    KIBLAT(R.string.nav_kiblat, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_kiblat"),
    QURAN(R.string.nav_quran, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_quran"),
    PANDUAN(R.string.nav_panduan, Icons.Filled.AutoStories, Icons.Outlined.AutoStories, "nav_panduan"),
    PROFIL(R.string.nav_profil, Icons.Filled.Person, Icons.Outlined.Person, "nav_profil"),
}

enum class StandalonePage {
    NONE,
    PENGATURAN,
    ZAKAT,
    ASMAUL_HUSNA,
    TASBIH,
    DZIKIR_PAGI_PETANG,
    KALENDER_HIJRIAH,
    DZIKIR_SHOLAT,
    PUASA_QADHA,
    AYAT_PILIHAN,
    TARGET_IBADAH,
    KISAH_NABI,
    HADIS_HARIAN,
    SHOLAWAT_JUMAT,
    FIDYAH,
    INFO_APLIKASI,
    WAKTU_SHOLAT,
    SHOLAT_SUNNAH,
    RAMADAN,
    BELAJAR_ISLAM,
    BELAJAR_QURAN,
    MASJID_TERDEKAT,
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PrayerNotificationHelper.ensureChannels(this)
        enableEdgeToEdge()
        setContent {
            SakinahTheme {
                AdzaniApp()
            }
        }
    }
}

@Composable
fun AdzaniApp(
    prayerViewModel: PrayerViewModel = viewModel(),
    quranViewModel: QuranViewModel = viewModel(),
    ibadahViewModel: IbadahViewModel = viewModel(),
) {
    var showSplash by remember { mutableStateOf(true) }

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(durationMillis = 420),
        label = "splash_to_main_crossfade",
    ) { isSplash ->
        if (isSplash) {
            SplashScreen(onFinished = { showSplash = false })
        } else {
            AdzaniMainContent(
                prayerViewModel = prayerViewModel,
                quranViewModel = quranViewModel,
                ibadahViewModel = ibadahViewModel,
            )
        }
    }
}

@Composable
private fun AdzaniMainContent(
    prayerViewModel: PrayerViewModel,
    quranViewModel: QuranViewModel,
    ibadahViewModel: IbadahViewModel,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val prayerState by prayerViewModel.uiState.collectAsStateWithLifecycle()
    val quranState by quranViewModel.uiState.collectAsStateWithLifecycle()
    val ibadahState by ibadahViewModel.uiState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AdzaniTab.JADWAL) }
    var standalonePage by remember { mutableStateOf(StandalonePage.NONE) }
    var showCityPicker by remember { mutableStateOf(false) }
    var showImsakiyah by remember { mutableStateOf(false) }
    var showLicenseDialog by remember { mutableStateOf(false) }
    var notifPermissionGranted by remember {
        mutableStateOf(PrayerNotificationHelper.hasNotificationPermission(context))
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            ibadahViewModel.updateProfilePhoto(uri)
            scope.launch {
                snackbarHostState.showSnackbar("Foto profil berhasil diperbarui.")
            }
        }
    }

    val launchProfilePhotoPicker: () -> Unit = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifPermissionGranted = granted || PrayerNotificationHelper.hasNotificationPermission(context)
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val fine = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fine || coarse) {
            prayerViewModel.refreshGpsLocation()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Izin lokasi ditolak. Anda dapat memilih kota secara manual.")
            }
        }
    }

    val requestGpsWithPermission: () -> Unit = {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            prayerViewModel.refreshGpsLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                )
            )
        }
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            notifPermissionGranted = PrayerNotificationHelper.hasNotificationPermission(context)
        }
    }

    val openExactAlarmSettings: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                Uri.parse("package:${context.packageName}"),
            )
            runCatching { context.startActivity(intent) }
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !PrayerNotificationHelper.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(prayerState.statusMessage) {
        val msg = prayerState.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        prayerViewModel.clearStatusMessage()
    }

    val isReadingSurah = standalonePage == StandalonePage.NONE &&
        currentTab == AdzaniTab.QURAN &&
        (quranState.activeDetail != null || quranState.isLoadingDetail || quranState.detailError != null)

    val hideBottomNav = standalonePage != StandalonePage.NONE || isReadingSurah

    val isAnyAudioPlaying = prayerState.serviceAudioStatus != null ||
        prayerState.activeSoundPreview != PreviewSoundKind.NONE

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && !hideBottomNav) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                        ) {
                            AdzaniTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        standalonePage = StandalonePage.NONE
                                        currentTab = tab
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail && !hideBottomNav) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        Spacer(Modifier.height(12.dp))
                        AdzaniTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    standalonePage = StandalonePage.NONE
                                    currentTab = tab
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    AnimatedVisibility(visible = isAnyAudioPlaying) {
                        Surface(
                            color = EmeraldMidnight,
                            tonalElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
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
                                        Text(
                                            text = prayerState.serviceAudioStatus?.let { "Memutar: ${it.title}" }
                                                ?: when (prayerState.activeSoundPreview) {
                                                    PreviewSoundKind.ADZAN -> "Memutar: ${prayerState.settings.adzanSound.label}"
                                                    PreviewSoundKind.ADZAN_SUBUH -> "Memutar: ${prayerState.settings.adzanSubuhSound.label}"
                                                    PreviewSoundKind.PRE_REMINDER -> "Memutar: ${prayerState.settings.preReminderSound.label}"
                                                    PreviewSoundKind.NONE -> ""
                                                },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    TextButton(
                                        onClick = prayerViewModel::stopSoundPreview,
                                        modifier = Modifier.testTag("top_stop_audio_button"),
                                    ) {
                                        Icon(Icons.Default.Stop, contentDescription = null, tint = Color(0xFFFF8A80))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Hentikan", color = GoldLight)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.5.dp)
                                        .background(GoldAccent.copy(alpha = 0.65f)),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (standalonePage) {
                            StandalonePage.PENGATURAN -> PengaturanScreen(
                                prayerState = prayerState,
                                hasNotificationPermission = notifPermissionGranted,
                                canScheduleExact = PrayerAlarmScheduler.canScheduleExact(context),
                                onBack = { standalonePage = StandalonePage.NONE },
                                onSetPreReminder = prayerViewModel::setPreAdzanReminder,
                                onSetPlaySound = prayerViewModel::setPlaySound,
                                onSetVibrate = prayerViewModel::setVibrate,
                                onSetIhtiyat = prayerViewModel::setIhtiyatMinutes,
                                onSetMazhab = prayerViewModel::setMazhab,
                                onSetAdzanSound = prayerViewModel::setAdzanSound,
                                onSetAdzanSubuhSound = prayerViewModel::setAdzanSubuhSound,
                                onSetPreReminderSound = prayerViewModel::setPreReminderSound,
                                onToggleAdzanPreview = prayerViewModel::toggleAdzanPreview,
                                onToggleSubuhAdzanPreview = prayerViewModel::toggleSubuhAdzanPreview,
                                onToggleReminderPreview = prayerViewModel::toggleReminderPreview,
                                onStopAudio = prayerViewModel::stopSoundPreview,
                                onTestNotification = prayerViewModel::sendTestNotification,
                                onTestSubuhNotification = prayerViewModel::sendTestSubuhNotification,
                                onTestPreReminderNotification = prayerViewModel::sendTestPreReminderNotification,
                                onRequestNotificationPermission = requestNotificationPermission,
                                onOpenExactAlarmSettings = openExactAlarmSettings,
                                onOpenInfoAplikasi = { standalonePage = StandalonePage.INFO_APLIKASI },
                                onOpenLicenseDialog = { showLicenseDialog = true },
                            )

                            StandalonePage.ZAKAT -> ZakatScreen(
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                savedRecords = ibadahState.zakatHistory,
                                onSaveRecord = ibadahViewModel::saveZakatRecord,
                                onDeleteRecord = ibadahViewModel::deleteZakatRecord,
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.ASMAUL_HUSNA -> AsmaulHusnaScreen(
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.TASBIH -> TasbihScreen(
                                uiState = ibadahState,
                                onIncrement = ibadahViewModel::incrementTasbih,
                                onDecrement = ibadahViewModel::decrementTasbih,
                                onReset = ibadahViewModel::resetTasbihCount,
                                onSelectPreset = ibadahViewModel::selectTasbihPreset,
                                onSelectTarget = ibadahViewModel::setTasbihTarget,
                                onToggleVibrate = ibadahViewModel::setTasbihVibrate,
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.DZIKIR_PAGI_PETANG -> DzikirPagiPetangScreen(
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.KALENDER_HIJRIAH -> KalenderHijriahScreen(
                                prayerState = prayerState,
                                ibadahState = ibadahState,
                                onToggleIslamicReminder = ibadahViewModel::setIslamicEventReminder,
                                onOpenRamadan = { standalonePage = StandalonePage.RAMADAN },
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.DZIKIR_SHOLAT -> DzikirSholatScreen(
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.PUASA_QADHA -> PuasaQadhaScreen(
                                ibadahState = ibadahState,
                                onAddDebt = ibadahViewModel::addQadhaDebt,
                                onMarkDayPaid = ibadahViewModel::markQadhaDayPaid,
                                onResetQadha = ibadahViewModel::resetQadhaCounters,
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.AYAT_PILIHAN -> AyatPilihanScreen(
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.TARGET_IBADAH -> TargetIbadahScreen(
                                ibadahState = ibadahState,
                                onToggleTarget = ibadahViewModel::toggleDailyTargetItem,
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.KISAH_NABI -> KisahNabiScreen(
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.HADIS_HARIAN -> HadisHarianScreen(
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.SHOLAWAT_JUMAT -> SholawatJumatScreen(
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.FIDYAH -> FidyahScreen(
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.INFO_APLIKASI -> InfoAplikasiScreen(
                                onOpenLicenseDialog = { showLicenseDialog = true },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.WAKTU_SHOLAT -> WaktuSholatScreen(
                                uiState = prayerState,
                                ibadahState = ibadahState,
                                onBack = { standalonePage = StandalonePage.NONE },
                                onOpenCityPicker = { showCityPicker = true },
                                onRefreshGps = requestGpsWithPermission,
                                onOpenImsakiyah = { showImsakiyah = true },
                                onOpenSettings = { standalonePage = StandalonePage.PENGATURAN },
                                onOpenSholatSunnah = { standalonePage = StandalonePage.SHOLAT_SUNNAH },
                                onTogglePrayerNotification = prayerViewModel::togglePrayerNotification,
                                onToggleCompletedPrayer = ibadahViewModel::toggleCompletedPrayer,
                            )

                            StandalonePage.SHOLAT_SUNNAH -> SholatSunnahScreen(
                                uiState = prayerState,
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.RAMADAN -> RamadanScreen(
                                prayerState = prayerState,
                                ibadahState = ibadahState,
                                onToggleFastedDay = ibadahViewModel::toggleRamadanFastedDay,
                                onToggleKhatamJuz = ibadahViewModel::toggleRamadanKhatamJuz,
                                onResetProgress = ibadahViewModel::resetRamadanProgress,
                                onSaveJournal = ibadahViewModel::saveRamadanJournalEntry,
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.BELAJAR_ISLAM -> BelajarIslamScreen(
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.BELAJAR_QURAN -> BelajarQuranScreen(
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.MASJID_TERDEKAT -> MasjidTerdekatScreen(
                                prayerState = prayerState,
                                onRefreshGps = requestGpsWithPermission,
                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onBack = { standalonePage = StandalonePage.NONE },
                            )

                            StandalonePage.NONE -> {
                                when (currentTab) {
                                    AdzaniTab.JADWAL -> JadwalScreen(
                                        uiState = prayerState,
                                        ibadahState = ibadahState,
                                        onOpenProfile = { currentTab = AdzaniTab.PROFIL },
                                        onPickProfilePhoto = launchProfilePhotoPicker,
                                        onOpenCityPicker = { showCityPicker = true },
                                        onRefreshGps = requestGpsWithPermission,
                                        onOpenWaktuSholat = { standalonePage = StandalonePage.WAKTU_SHOLAT },
                                        onOpenSholatSunnah = { standalonePage = StandalonePage.SHOLAT_SUNNAH },
                                        onOpenImsakiyah = { showImsakiyah = true },
                                        onOpenKiblat = { currentTab = AdzaniTab.KIBLAT },
                                        onOpenTasbih = { standalonePage = StandalonePage.TASBIH },
                                        onOpenZakat = { standalonePage = StandalonePage.ZAKAT },
                                        onOpenAsmaulHusna = { standalonePage = StandalonePage.ASMAUL_HUSNA },
                                        onOpenDzikirPagiPetang = { standalonePage = StandalonePage.DZIKIR_PAGI_PETANG },
                                        onOpenKalenderHijriah = { standalonePage = StandalonePage.KALENDER_HIJRIAH },
                                        onOpenDzikirSholat = { standalonePage = StandalonePage.DZIKIR_SHOLAT },
                                        onOpenPuasaQadha = { standalonePage = StandalonePage.PUASA_QADHA },
                                        onOpenAyatPilihan = { standalonePage = StandalonePage.AYAT_PILIHAN },
                                        onOpenTargetIbadah = { standalonePage = StandalonePage.TARGET_IBADAH },
                                        onOpenKisahNabi = { standalonePage = StandalonePage.KISAH_NABI },
                                        onOpenHadisHarian = { standalonePage = StandalonePage.HADIS_HARIAN },
                                        onOpenSholawatJumat = { standalonePage = StandalonePage.SHOLAWAT_JUMAT },
                                        onOpenFidyah = { standalonePage = StandalonePage.FIDYAH },
                                        onOpenRamadan = { standalonePage = StandalonePage.RAMADAN },
                                        onOpenBelajarIslam = { standalonePage = StandalonePage.BELAJAR_ISLAM },
                                        onOpenBelajarQuran = { standalonePage = StandalonePage.BELAJAR_QURAN },
                                        onOpenMasjidTerdekat = { standalonePage = StandalonePage.MASJID_TERDEKAT },
                                        onOpenInfoAplikasi = { standalonePage = StandalonePage.INFO_APLIKASI },
                                        onOpenPanduan = { currentTab = AdzaniTab.PANDUAN },
                                        onOpenSettings = { standalonePage = StandalonePage.PENGATURAN },
                                        onOpenLicense = { showLicenseDialog = true },
                                    )

                                    AdzaniTab.KIBLAT -> KiblatScreen(
                                        uiState = prayerState,
                                        onOpenCityPicker = { showCityPicker = true },
                                        onRefreshGps = requestGpsWithPermission,
                                    )

                                    AdzaniTab.QURAN -> {
                                        if (isReadingSurah) {
                                            SurahDetailScreen(
                                                uiState = quranState,
                                                onBack = quranViewModel::closeSurah,
                                                onRetry = quranViewModel::openSurah,
                                                onToggleSurahBookmark = quranViewModel::toggleSurahBookmark,
                                                onToggleAyahBookmark = quranViewModel::toggleAyahBookmark,
                                                onMarkLastRead = quranViewModel::markLastRead,
                                                onUpdateReaderPrefs = quranViewModel::updateReaderPrefs,
                                                onSetReaderMode = quranViewModel::setReaderMode,
                                                onToggleAudio = quranViewModel::toggleAudio,
                                                onNextAyah = quranViewModel::playNextAyah,
                                                onPreviousAyah = quranViewModel::playPreviousAyah,
                                                onPreviousSurah = quranViewModel::openPreviousSurah,
                                                onNextSurah = quranViewModel::openNextSurah,
                                                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                            )
                                        } else {
                                            QuranScreen(
                                                uiState = quranState,
                                                onSearchChange = quranViewModel::setSearchQuery,
                                                onFilterChange = quranViewModel::setFilter,
                                                onOpenSurah = quranViewModel::openSurah,
                                                onToggleSurahBookmark = quranViewModel::toggleSurahBookmark,
                                                onRefreshList = { quranViewModel.loadSurahs(forceRefresh = true) },
                                            )
                                        }
                                    }

                                    AdzaniTab.PANDUAN -> PanduanScreen(
                                        onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                    )

                                    AdzaniTab.PROFIL -> ProfilScreen(
                                        ibadahState = ibadahState,
                                        prayerState = prayerState,
                                        quranState = quranState,
                                        onSaveProfile = ibadahViewModel::saveProfile,
                                        onPickProfilePhoto = launchProfilePhotoPicker,
                                        onRemoveProfilePhoto = ibadahViewModel::removeProfilePhoto,
                                        onToggleCompletedPrayer = ibadahViewModel::toggleCompletedPrayer,
                                        onOpenCityPicker = { showCityPicker = true },
                                        onOpenSettings = { standalonePage = StandalonePage.PENGATURAN },
                                        onOpenInfoAplikasi = { standalonePage = StandalonePage.INFO_APLIKASI },
                                        onOpenLicenseDialog = { showLicenseDialog = true },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCityPicker) {
        CityPickerSheet(
            currentCity = prayerState.city,
            isLocatingGps = prayerState.isLocatingGps,
            onSelectCity = prayerViewModel::selectCity,
            onRequestGps = requestGpsWithPermission,
            onDismiss = { showCityPicker = false },
        )
    }

    if (showImsakiyah) {
        ImsakiyahSheet(
            city = prayerState.city,
            month = prayerState.imsakiyahMonth,
            schedules = prayerState.monthlyImsakiyah,
            onChangeMonth = prayerViewModel::changeImsakiyahMonth,
            onDismiss = { showImsakiyah = false },
        )
    }

    if (showLicenseDialog) {
        LicenseDialog(onDismiss = { showLicenseDialog = false })
    }
}
