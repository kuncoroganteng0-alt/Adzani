package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.calc.PrayerTimeCalculator
import com.example.data.calc.QiblaCalculator
import com.example.data.local.AppPreferences
import com.example.data.model.AdzanSettings
import com.example.data.model.AdzanSoundType
import com.example.data.model.AsrMazhab
import com.example.data.model.CityLocation
import com.example.data.model.DailyPrayerSchedule
import com.example.data.model.IndonesiaCities
import com.example.data.model.NextPrayerInfo
import com.example.data.model.PrayerKey
import com.example.data.model.PreReminderSoundType
import com.example.data.model.SubuhAdzanSoundType
import com.example.data.model.SunnahPrayerScheduleItem
import com.example.data.repo.PrayerRepository
import com.example.location.LocationProvider
import com.example.notifications.AdzanSoundPlayer
import com.example.notifications.PrayerAlarmScheduler
import com.example.notifications.PrayerAudioService
import com.example.notifications.PrayerNotificationHelper
import com.example.notifications.PreviewSoundKind
import com.example.notifications.ServiceAudioStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId

data class PrayerUiState(
    val city: CityLocation = IndonesiaCities.defaultCity,
    val settings: AdzanSettings = AdzanSettings(),
    val todaySchedule: DailyPrayerSchedule = PrayerTimeCalculator.calculateDay(
        LocalDate.now(),
        IndonesiaCities.defaultCity,
    ),
    val nextPrayer: NextPrayerInfo? = null,
    val sunnahItems: List<SunnahPrayerScheduleItem> = emptyList(),
    val monthlyImsakiyah: List<DailyPrayerSchedule> = emptyList(),
    val imsakiyahMonth: YearMonth = YearMonth.now(),
    val qiblaBearing: Double = QiblaCalculator.calculateBearing(
        IndonesiaCities.defaultCity.latitude,
        IndonesiaCities.defaultCity.longitude,
    ),
    val qiblaDistanceKm: Double = QiblaCalculator.calculateDistanceKm(
        IndonesiaCities.defaultCity.latitude,
        IndonesiaCities.defaultCity.longitude,
    ),
    val isLocatingGps: Boolean = false,
    val isRefreshingOnline: Boolean = false,
    val activeSoundPreview: PreviewSoundKind = PreviewSoundKind.NONE,
    val serviceAudioStatus: ServiceAudioStatus? = null,
    val statusMessage: String? = null,
)

class PrayerViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = AppPreferences(application)
    private val repo = PrayerRepository()
    private val locationProvider = LocationProvider(application)
    private val soundPlayer = AdzanSoundPlayer()

    private val _uiState = MutableStateFlow(PrayerUiState())
    val uiState: StateFlow<PrayerUiState> = _uiState.asStateFlow()

    private var cachedTomorrowSchedule: DailyPrayerSchedule =
        PrayerTimeCalculator.calculateDay(LocalDate.now().plusDays(1), IndonesiaCities.defaultCity)

    init {
        viewModelScope.launch {
            combine(prefs.selectedCityFlow, prefs.adzanSettingsFlow) { city, settings ->
                city to settings
            }.collect { (city, settings) ->
                recalculateFor(city, settings, fetchNetwork = true)
            }
        }
        viewModelScope.launch {
            soundPlayer.activePreview.collect { kind ->
                _uiState.update { it.copy(activeSoundPreview = kind) }
            }
        }
        viewModelScope.launch {
            PrayerAudioService.audioStatus.collect { status ->
                _uiState.update { it.copy(serviceAudioStatus = status) }
            }
        }
        startCountdownTicker()
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                val state = _uiState.value
                val zoneId = ZoneId.of(state.city.timeZone.zoneId)
                val now = LocalDateTime.now(zoneId)
                val todayInZone = now.toLocalDate()
                if (todayInZone != state.todaySchedule.date) {
                    recalculateFor(state.city, state.settings, fetchNetwork = true)
                } else {
                    val next = PrayerTimeCalculator.computeNextPrayer(
                        state.todaySchedule,
                        cachedTomorrowSchedule,
                        now,
                    )
                    val sunnah = PrayerTimeCalculator.buildSunnahList(
                        state.todaySchedule,
                        LocalTime.now(zoneId),
                    )
                    _uiState.update { it.copy(nextPrayer = next, sunnahItems = sunnah) }
                }
                delay(1000L)
            }
        }
    }

    private suspend fun recalculateFor(
        city: CityLocation,
        settings: AdzanSettings,
        fetchNetwork: Boolean,
    ) {
        val zoneId = ZoneId.of(city.timeZone.zoneId)
        val today = LocalDate.now(zoneId)
        val month = _uiState.value.imsakiyahMonth
        val offlineToday = repo.getOfflineDay(today, city, settings)
        val offlineTomorrow = repo.getOfflineDay(today.plusDays(1), city, settings)
        cachedTomorrowSchedule = offlineTomorrow
        val monthly = repo.getOfflineMonth(month.year, month.monthValue, city, settings)
        val now = LocalDateTime.now(zoneId)

        _uiState.update {
            it.copy(
                city = city,
                settings = settings,
                todaySchedule = offlineToday,
                nextPrayer = PrayerTimeCalculator.computeNextPrayer(offlineToday, offlineTomorrow, now),
                sunnahItems = PrayerTimeCalculator.buildSunnahList(offlineToday, now.toLocalTime()),
                monthlyImsakiyah = monthly,
                qiblaBearing = QiblaCalculator.calculateBearing(city.latitude, city.longitude),
                qiblaDistanceKm = QiblaCalculator.calculateDistanceKm(city.latitude, city.longitude),
            )
        }

        // Schedule exact/inexact alarms immediately with accurate offline data
        PrayerAlarmScheduler.scheduleAllForCity(getApplication(), city, settings, offlineToday)

        if (fetchNetwork) {
            _uiState.update { it.copy(isRefreshingOnline = true) }
            val online = repo.fetchOnlineDayOrFallback(today, city, settings)
            _uiState.update { state ->
                val updatedNext = PrayerTimeCalculator.computeNextPrayer(
                    online,
                    cachedTomorrowSchedule,
                    LocalDateTime.now(zoneId),
                )
                state.copy(
                    todaySchedule = online,
                    nextPrayer = updatedNext,
                    isRefreshingOnline = false,
                )
            }
            if (online.isFromNetwork) {
                PrayerAlarmScheduler.scheduleAllForCity(getApplication(), city, settings, online)
            }
        }
    }

    fun selectCity(city: CityLocation) {
        viewModelScope.launch {
            prefs.saveSelectedCity(city)
            _uiState.update { it.copy(statusMessage = "Lokasi diperbarui ke ${city.name}") }
        }
    }

    fun refreshGpsLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLocatingGps = true, statusMessage = null) }
            val result = locationProvider.getCurrentCity()
            result.onSuccess { gpsCity ->
                prefs.saveSelectedCity(gpsCity)
                val areaLabel = listOf(gpsCity.district, gpsCity.name)
                    .filter { it.isNotBlank() }
                    .joinToString(", ")
                val accLabel = gpsCity.accuracyMeters?.let { " • ±${it.toInt()} m" }.orEmpty()
                _uiState.update {
                    it.copy(
                        isLocatingGps = false,
                        statusMessage = "GPS aktif: $areaLabel (${gpsCity.timeZone.label}$accLabel)",
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLocatingGps = false,
                        statusMessage = err.message ?: "Gagal mendeteksi lokasi GPS.",
                    )
                }
            }
        }
    }

    fun changeImsakiyahMonth(delta: Long) {
        val current = _uiState.value
        val nextMonth = current.imsakiyahMonth.plusMonths(delta)
        val monthly = repo.getOfflineMonth(nextMonth.year, nextMonth.monthValue, current.city, current.settings)
        _uiState.update { it.copy(imsakiyahMonth = nextMonth, monthlyImsakiyah = monthly) }
    }

    fun togglePrayerNotification(key: PrayerKey) {
        viewModelScope.launch {
            val current = _uiState.value.settings
            val updated = current.enabledPrayers.toMutableSet().apply {
                if (!add(key)) remove(key)
            }
            prefs.saveAdzanSettings(current.copy(enabledPrayers = updated))
        }
    }

    fun setPreAdzanReminder(enabled: Boolean) {
        viewModelScope.launch {
            prefs.saveAdzanSettings(_uiState.value.settings.copy(preAdzanReminder = enabled))
        }
    }

    fun setPlaySound(enabled: Boolean) {
        viewModelScope.launch {
            prefs.saveAdzanSettings(_uiState.value.settings.copy(playSound = enabled))
        }
    }

    fun setVibrate(enabled: Boolean) {
        viewModelScope.launch {
            prefs.saveAdzanSettings(_uiState.value.settings.copy(vibrate = enabled))
        }
    }

    fun setIhtiyatMinutes(minutes: Int) {
        viewModelScope.launch {
            prefs.saveAdzanSettings(_uiState.value.settings.copy(ihtiyatMinutes = minutes.coerceIn(0, 5)))
        }
    }

    fun setMazhab(mazhab: AsrMazhab) {
        viewModelScope.launch {
            prefs.saveAdzanSettings(_uiState.value.settings.copy(mazhab = mazhab))
        }
    }

    fun setAdzanSound(sound: AdzanSoundType) {
        viewModelScope.launch {
            prefs.saveAdzanSettings(_uiState.value.settings.copy(adzanSound = sound))
        }
    }

    fun setAdzanSubuhSound(sound: SubuhAdzanSoundType) {
        viewModelScope.launch {
            prefs.saveAdzanSettings(_uiState.value.settings.copy(adzanSubuhSound = sound))
        }
    }

    fun setPreReminderSound(sound: PreReminderSoundType) {
        viewModelScope.launch {
            prefs.saveAdzanSettings(_uiState.value.settings.copy(preReminderSound = sound))
        }
    }

    fun toggleAdzanPreview() {
        PrayerAudioService.stopPlayback(getApplication())
        soundPlayer.toggleAdzanPreview(getApplication(), _uiState.value.settings.adzanSound)
    }

    fun toggleSubuhAdzanPreview() {
        PrayerAudioService.stopPlayback(getApplication())
        val settings = _uiState.value.settings
        soundPlayer.toggleSubuhAdzanPreview(getApplication(), settings.adzanSound, settings.adzanSubuhSound)
    }

    fun toggleReminderPreview() {
        PrayerAudioService.stopPlayback(getApplication())
        val state = _uiState.value
        val targetKey = state.nextPrayer?.key ?: PrayerKey.DZUHUR
        soundPlayer.toggleReminderPreview(
            context = getApplication(),
            reminderSound = state.settings.preReminderSound,
            prayerKey = targetKey,
        )
    }

    fun stopSoundPreview() {
        soundPlayer.stop(getApplication())
        PrayerAudioService.stopPlayback(getApplication())
    }

    fun sendTestNotification() {
        soundPlayer.stop(getApplication())
        val state = _uiState.value
        val targetKey = state.nextPrayer?.key ?: PrayerKey.DZUHUR
        val targetTime = state.nextPrayer?.targetTime ?: state.todaySchedule.dzuhur
        val started = PrayerAudioService.startOrFallback(
            context = getApplication(),
            prayerKey = targetKey,
            cityName = state.city.name,
            prayerTime = targetTime,
            isPreReminder = false,
            playSound = state.settings.playSound,
            vibrate = state.settings.vibrate,
            adzanSound = state.settings.adzanSound,
            adzanSubuhSound = state.settings.adzanSubuhSound,
            preReminderSound = state.settings.preReminderSound,
        )
        if (!started && state.settings.playSound) {
            if (targetKey == PrayerKey.SUBUH) {
                soundPlayer.toggleSubuhAdzanPreview(
                    getApplication(),
                    state.settings.adzanSound,
                    state.settings.adzanSubuhSound,
                )
            } else {
                soundPlayer.toggleAdzanPreview(getApplication(), state.settings.adzanSound)
            }
        }
        val activeLabel = PrayerNotificationHelper.effectiveAdzanLabel(
            targetKey,
            state.settings.adzanSound,
            state.settings.adzanSubuhSound,
        )
        val soundNote = if (state.settings.playSound) {
            "Notifikasi & audio $activeLabel diputar otomatis."
        } else {
            "Notifikasi uji dikirim (suara sedang dimatikan di Pengaturan)."
        }
        _uiState.update { it.copy(statusMessage = soundNote) }
    }

    fun sendTestSubuhNotification() {
        soundPlayer.stop(getApplication())
        val state = _uiState.value
        val started = PrayerAudioService.startOrFallback(
            context = getApplication(),
            prayerKey = PrayerKey.SUBUH,
            cityName = state.city.name,
            prayerTime = state.todaySchedule.subuh,
            isPreReminder = false,
            playSound = state.settings.playSound,
            vibrate = state.settings.vibrate,
            adzanSound = state.settings.adzanSound,
            adzanSubuhSound = state.settings.adzanSubuhSound,
            preReminderSound = state.settings.preReminderSound,
        )
        if (!started && state.settings.playSound) {
            soundPlayer.toggleSubuhAdzanPreview(
                getApplication(),
                state.settings.adzanSound,
                state.settings.adzanSubuhSound,
            )
        }
        val activeLabel = PrayerNotificationHelper.effectiveAdzanLabel(
            PrayerKey.SUBUH,
            state.settings.adzanSound,
            state.settings.adzanSubuhSound,
        )
        val soundNote = if (state.settings.playSound) {
            "Notifikasi Subuh & audio $activeLabel diputar otomatis."
        } else {
            "Notifikasi Subuh uji dikirim (suara sedang dimatikan)."
        }
        _uiState.update { it.copy(statusMessage = soundNote) }
    }

    fun sendTestPreReminderNotification() {
        soundPlayer.stop(getApplication())
        val state = _uiState.value
        val targetKey = state.nextPrayer?.key ?: PrayerKey.DZUHUR
        val targetTime = state.nextPrayer?.targetTime ?: state.todaySchedule.dzuhur
        val started = PrayerAudioService.startOrFallback(
            context = getApplication(),
            prayerKey = targetKey,
            cityName = state.city.name,
            prayerTime = targetTime,
            isPreReminder = true,
            playSound = state.settings.playSound,
            vibrate = state.settings.vibrate,
            adzanSound = state.settings.adzanSound,
            adzanSubuhSound = state.settings.adzanSubuhSound,
            preReminderSound = state.settings.preReminderSound,
        )
        if (!started && state.settings.playSound) {
            soundPlayer.toggleReminderPreview(
                context = getApplication(),
                reminderSound = state.settings.preReminderSound,
                prayerKey = targetKey,
            )
        }
        val soundNote = if (state.settings.playSound) {
            "Notifikasi & Voice Over pengingat sebelum sholat diputar otomatis."
        } else {
            "Notifikasi pengingat uji dikirim (suara sedang dimatikan di Pengaturan)."
        }
        _uiState.update { it.copy(statusMessage = soundNote) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        soundPlayer.stop(getApplication())
    }
}
