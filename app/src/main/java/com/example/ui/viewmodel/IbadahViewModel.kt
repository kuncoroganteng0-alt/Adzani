package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferences
import com.example.data.local.ZakatSavedRecord
import com.example.data.model.PrayerKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class DzikirPreset(
    val id: String,
    val title: String,
    val arabic: String,
    val latin: String,
    val meaning: String,
    val defaultTarget: Int = 33,
)

object DzikirPresets {
    val all: List<DzikirPreset> = listOf(
        DzikirPreset(
            id = "subhanallah",
            title = "Tasbih",
            arabic = "سُبْحَانَ اللّٰهِ",
            latin = "Subḥānallāh",
            meaning = "Maha Suci Allah",
            defaultTarget = 33,
        ),
        DzikirPreset(
            id = "alhamdulillah",
            title = "Tahmid",
            arabic = "اَلْحَمْدُ لِلّٰهِ",
            latin = "Alḥamdulillāh",
            meaning = "Segala puji bagi Allah",
            defaultTarget = 33,
        ),
        DzikirPreset(
            id = "allahuakbar",
            title = "Takbir",
            arabic = "اَللّٰهُ اَكْبَرُ",
            latin = "Allāhu Akbar",
            meaning = "Allah Maha Besar",
            defaultTarget = 33,
        ),
        DzikirPreset(
            id = "tahlil",
            title = "Tahlil",
            arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ",
            latin = "Lā ilāha illallāh",
            meaning = "Tiada Tuhan selain Allah",
            defaultTarget = 100,
        ),
        DzikirPreset(
            id = "istighfar",
            title = "Istighfar",
            arabic = "أَسْتَغْفِرُ اللّٰهَ الْعَظِيْمَ",
            latin = "Astaghfirullāhal-'aẓīm",
            meaning = "Aku memohon ampun kepada Allah Yang Maha Agung",
            defaultTarget = 100,
        ),
        DzikirPreset(
            id = "shalawat",
            title = "Shalawat",
            arabic = "اَللّٰهُمَّ صَلِّ عَلَى مُحَمَّدٍ",
            latin = "Allāhumma ṣalli 'alā Muḥammad",
            meaning = "Ya Allah, limpahkanlah rahmat atas Nabi Muhammad",
            defaultTarget = 100,
        ),
    )

    fun byId(id: String): DzikirPreset = all.find { it.id == id } ?: all.first()
}

data class IbadahUiState(
    val profileName: String = "Hamba Allah",
    val profileNote: String = "Istiqomah menjaga sholat & dzikir harian",
    val profileAvatarPath: String? = null,
    val completedPrayersToday: Set<PrayerKey> = emptySet(),
    val tasbihPresetId: String = "subhanallah",
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihTotalLifetime: Long = 0L,
    val tasbihVibrate: Boolean = true,
    val zakatHistory: List<ZakatSavedRecord> = emptyList(),
    val qadhaDebtDays: Int = 0,
    val qadhaPaidDays: Int = 0,
    val dailyTargetItems: Set<String> = emptySet(),
    val islamicEventReminderEnabled: Boolean = true,
    val ramadanFastedDays: Set<Int> = emptySet(),
    val ramadanKhatamJuz: Set<Int> = emptySet(),
    val ramadanJournal: Map<Int, String> = emptyMap(),
) {
    val activePreset: DzikirPreset
        get() = DzikirPresets.byId(tasbihPresetId)
}

class IbadahViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = AppPreferences(application)

    private val _uiState = MutableStateFlow(IbadahUiState())
    val uiState: StateFlow<IbadahUiState> = _uiState.asStateFlow()

    private data class ProfilePart(
        val name: String,
        val note: String,
        val avatarPath: String?,
        val completed: Set<PrayerKey>,
    )

    private data class TasbihPart(
        val presetId: String,
        val count: Int,
        val target: Int,
        val total: Long,
        val vibrate: Boolean,
    )

    private data class ExtraPart(
        val zakatHistory: List<ZakatSavedRecord>,
        val qadhaDebtDays: Int,
        val qadhaPaidDays: Int,
        val dailyTargetItems: Set<String>,
    )

    private data class RamadanPart(
        val islamicEventReminderEnabled: Boolean,
        val ramadanFastedDays: Set<Int>,
        val ramadanKhatamJuz: Set<Int>,
        val ramadanJournal: Map<Int, String>,
    )

    init {
        viewModelScope.launch {
            val profileFlow = combine(
                prefs.profileNameFlow,
                prefs.profileNoteFlow,
                prefs.profileAvatarPathFlow,
                prefs.dailyCompletedPrayersFlow,
            ) { name, note, avatarPath, completed ->
                ProfilePart(name, note, avatarPath, completed)
            }

            val tasbihFlow = combine(
                prefs.tasbihPresetFlow,
                prefs.tasbihCountFlow,
                prefs.tasbihTargetFlow,
                prefs.tasbihTotalFlow,
                prefs.tasbihVibrateFlow,
            ) { presetId, count, target, total, vibrate ->
                TasbihPart(presetId, count, target, total, vibrate)
            }

            val extraFlow = combine(
                prefs.zakatHistoryFlow,
                prefs.qadhaDebtDaysFlow,
                prefs.qadhaPaidDaysFlow,
                prefs.dailyTargetItemsFlow,
            ) { zakatHist, qDebt, qPaid, targets ->
                ExtraPart(zakatHist, qDebt, qPaid, targets)
            }

            val ramadanFlow = combine(
                prefs.islamicEventReminderFlow,
                prefs.ramadanFastedDaysFlow,
                prefs.ramadanKhatamJuzFlow,
                prefs.ramadanJournalFlow,
            ) { reminder, fasted, juz, journal ->
                RamadanPart(reminder, fasted, juz, journal)
            }

            combine(profileFlow, tasbihFlow, extraFlow, ramadanFlow) { p, t, extra, r ->
                IbadahUiState(
                    profileName = p.name,
                    profileNote = p.note,
                    profileAvatarPath = p.avatarPath,
                    completedPrayersToday = p.completed,
                    tasbihPresetId = t.presetId,
                    tasbihCount = t.count,
                    tasbihTarget = t.target,
                    tasbihTotalLifetime = t.total,
                    tasbihVibrate = t.vibrate,
                    zakatHistory = extra.zakatHistory,
                    qadhaDebtDays = extra.qadhaDebtDays,
                    qadhaPaidDays = extra.qadhaPaidDays,
                    dailyTargetItems = extra.dailyTargetItems,
                    islamicEventReminderEnabled = r.islamicEventReminderEnabled,
                    ramadanFastedDays = r.ramadanFastedDays,
                    ramadanKhatamJuz = r.ramadanKhatamJuz,
                    ramadanJournal = r.ramadanJournal,
                )
            }.collect { loaded ->
                _uiState.value = loaded
            }
        }
    }

    fun saveProfile(name: String, note: String) {
        viewModelScope.launch {
            prefs.saveProfile(name, note)
        }
    }

    fun updateProfilePhoto(uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val app = getApplication<Application>()
                    val destFile = File(app.filesDir, "adzani_profile_avatar_${System.currentTimeMillis()}.jpg")
                    // Clean up older avatar files
                    app.filesDir.listFiles { f ->
                        f.name.startsWith("adzani_profile_avatar_") && f.name != destFile.name
                    }?.forEach { it.delete() }

                    app.contentResolver.openInputStream(uri)?.use { input ->
                        destFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    } ?: return@withContext null
                    destFile.absolutePath
                }.getOrNull()
            }
            if (savedPath != null) {
                prefs.saveProfileAvatarPath(savedPath)
            }
        }
    }

    fun removeProfilePhoto() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val app = getApplication<Application>()
                app.filesDir.listFiles { f -> f.name.startsWith("adzani_profile_avatar_") }
                    ?.forEach { it.delete() }
            }
            prefs.saveProfileAvatarPath(null)
        }
    }

    fun toggleCompletedPrayer(key: PrayerKey) {
        if (!key.isObligatory) return
        viewModelScope.launch {
            prefs.toggleDailyCompletedPrayer(key)
        }
    }

    fun incrementTasbih() {
        val cur = _uiState.value
        val nextCount = if (cur.tasbihCount >= cur.tasbihTarget) 1 else cur.tasbihCount + 1
        val nextTotal = cur.tasbihTotalLifetime + 1L
        persistTasbih(cur.copy(tasbihCount = nextCount, tasbihTotalLifetime = nextTotal))
    }

    fun decrementTasbih() {
        val cur = _uiState.value
        if (cur.tasbihCount <= 0) return
        val nextCount = cur.tasbihCount - 1
        val nextTotal = (cur.tasbihTotalLifetime - 1L).coerceAtLeast(0L)
        persistTasbih(cur.copy(tasbihCount = nextCount, tasbihTotalLifetime = nextTotal))
    }

    fun resetTasbihCount() {
        val cur = _uiState.value
        persistTasbih(cur.copy(tasbihCount = 0))
    }

    fun selectTasbihPreset(preset: DzikirPreset) {
        val cur = _uiState.value
        persistTasbih(
            cur.copy(
                tasbihPresetId = preset.id,
                tasbihCount = 0,
                tasbihTarget = preset.defaultTarget,
            )
        )
    }

    fun setTasbihTarget(target: Int) {
        val cur = _uiState.value
        persistTasbih(cur.copy(tasbihTarget = target.coerceAtLeast(1)))
    }

    fun setTasbihVibrate(enabled: Boolean) {
        val cur = _uiState.value
        persistTasbih(cur.copy(tasbihVibrate = enabled))
    }

    private fun persistTasbih(next: IbadahUiState) {
        _uiState.value = next
        viewModelScope.launch {
            prefs.saveTasbihState(
                presetId = next.tasbihPresetId,
                count = next.tasbihCount,
                target = next.tasbihTarget,
                totalLifetime = next.tasbihTotalLifetime,
                vibrate = next.tasbihVibrate,
            )
        }
    }

    fun saveZakatRecord(record: ZakatSavedRecord) {
        viewModelScope.launch {
            prefs.saveZakatRecord(record)
        }
    }

    fun deleteZakatRecord(id: String) {
        viewModelScope.launch {
            prefs.deleteZakatRecord(id)
        }
    }

    fun addQadhaDebt(delta: Int) {
        val cur = _uiState.value
        val nextDebt = (cur.qadhaDebtDays + delta).coerceAtLeast(0)
        viewModelScope.launch {
            prefs.updateQadhaCounters(nextDebt, cur.qadhaPaidDays)
        }
    }

    fun markQadhaDayPaid() {
        val cur = _uiState.value
        if (cur.qadhaDebtDays <= 0) return
        viewModelScope.launch {
            prefs.updateQadhaCounters(
                debtDays = (cur.qadhaDebtDays - 1).coerceAtLeast(0),
                paidDays = cur.qadhaPaidDays + 1,
            )
        }
    }

    fun resetQadhaCounters() {
        viewModelScope.launch {
            prefs.updateQadhaCounters(0, 0)
        }
    }

    fun toggleDailyTargetItem(itemId: String) {
        viewModelScope.launch {
            prefs.toggleDailyTargetItem(itemId)
        }
    }

    fun setIslamicEventReminder(enabled: Boolean) {
        viewModelScope.launch {
            prefs.saveIslamicEventReminder(enabled)
        }
    }

    fun toggleRamadanFastedDay(day: Int) {
        viewModelScope.launch {
            prefs.toggleRamadanFastedDay(day)
        }
    }

    fun toggleRamadanKhatamJuz(juz: Int) {
        viewModelScope.launch {
            prefs.toggleRamadanKhatamJuz(juz)
        }
    }

    fun resetRamadanProgress() {
        viewModelScope.launch {
            prefs.resetRamadanProgress()
        }
    }

    fun saveRamadanJournalEntry(day: Int, note: String) {
        viewModelScope.launch {
            prefs.saveRamadanJournalEntry(day, note)
        }
    }
}
