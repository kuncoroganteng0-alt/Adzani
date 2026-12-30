package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AdzanSettings
import com.example.data.model.AdzanSoundType
import com.example.data.model.AsrMazhab
import com.example.data.model.CityLocation
import com.example.data.model.IndonesiaCities
import com.example.data.model.IndonesiaTimeZone
import com.example.data.model.LastReadPosition
import com.example.data.model.PrayerKey
import com.example.data.model.PreReminderSoundType
import com.example.data.model.QuranReaderMode
import com.example.data.model.SubuhAdzanSoundType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class ZakatSavedRecord(
    val id: String,
    val typeLabel: String,
    val headline: String,
    val amountRp: Long,
    val detail: String,
    val dateLabel: String,
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sakinah_prefs")

class AppPreferences(private val context: Context) {

    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val CITY_NAME = stringPreferencesKey("city_name")
        val CITY_PROVINCE = stringPreferencesKey("city_province")
        val CITY_LAT = stringPreferencesKey("city_lat")
        val CITY_LON = stringPreferencesKey("city_lon")
        val CITY_TZ = stringPreferencesKey("city_tz")
        val CITY_IS_GPS = booleanPreferencesKey("city_is_gps")
        val CITY_DISTRICT = stringPreferencesKey("city_district")
        val CITY_FULL_ADDRESS = stringPreferencesKey("city_full_address")
        val CITY_ACCURACY = floatPreferencesKey("city_accuracy")
        val CITY_ALTITUDE = stringPreferencesKey("city_altitude")
        val CITY_PROVIDER = stringPreferencesKey("city_provider")

        val ENABLED_PRAYERS = stringSetPreferencesKey("enabled_prayers")
        val PRE_ADZAN_REMINDER = booleanPreferencesKey("pre_adzan_reminder")
        val IHTIYAT_MINUTES = intPreferencesKey("ihtiyat_minutes")
        val MAZHAB = stringPreferencesKey("mazhab")
        val PLAY_SOUND = booleanPreferencesKey("play_sound")
        val VIBRATE = booleanPreferencesKey("vibrate")
        val ADZAN_SOUND = stringPreferencesKey("adzan_sound")
        val ADZAN_SUBUH_SOUND = stringPreferencesKey("adzan_subuh_sound")
        val PRE_REMINDER_SOUND = stringPreferencesKey("pre_reminder_sound")

        val BOOKMARKED_SURAHS = stringSetPreferencesKey("bookmarked_surahs")
        val BOOKMARKED_AYAHS = stringSetPreferencesKey("bookmarked_ayahs")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_NAME = stringPreferencesKey("last_read_name")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val ARABIC_FONT_SP = floatPreferencesKey("arabic_font_sp")
        val SHOW_LATIN = booleanPreferencesKey("show_latin")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val QURAN_READER_MODE = stringPreferencesKey("quran_reader_mode")

        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_NOTE = stringPreferencesKey("profile_note")
        val PROFILE_AVATAR_PATH = stringPreferencesKey("profile_avatar_path")
        val DAILY_CHECK_DATE = stringPreferencesKey("daily_check_date")
        val DAILY_CHECK_PRAYERS = stringSetPreferencesKey("daily_check_prayers")
        val TASBIH_PRESET_ID = stringPreferencesKey("tasbih_preset_id")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val TASBIH_TOTAL = longPreferencesKey("tasbih_total")
        val TASBIH_VIBRATE = booleanPreferencesKey("tasbih_vibrate")

        val ZAKAT_HISTORY_JSON = stringPreferencesKey("zakat_history_json")
        val QADHA_DEBT_DAYS = intPreferencesKey("qadha_debt_days")
        val QADHA_PAID_DAYS = intPreferencesKey("qadha_paid_days")
        val DAILY_TARGET_DATE = stringPreferencesKey("daily_target_date")
        val DAILY_TARGET_ITEMS = stringSetPreferencesKey("daily_target_items")

        val ISLAMIC_EVENT_REMINDER = booleanPreferencesKey("islamic_event_reminder")
        val RAMADAN_FASTED_DAYS = stringSetPreferencesKey("ramadan_fasted_days")
        val RAMADAN_KHATAM_JUZ = stringSetPreferencesKey("ramadan_khatam_juz")
        val RAMADAN_JOURNAL_JSON = stringPreferencesKey("ramadan_journal_json")
    }

    val selectedCityFlow: Flow<CityLocation> = context.dataStore.data.map { prefs ->
        val lat = prefs[Keys.CITY_LAT]?.toDoubleOrNull()
        val lon = prefs[Keys.CITY_LON]?.toDoubleOrNull()
        val name = prefs[Keys.CITY_NAME]
        if (lat != null && lon != null && !name.isNullOrBlank()) {
            val tzName = prefs[Keys.CITY_TZ]
            val tz = IndonesiaTimeZone.entries.find { it.name == tzName }
                ?: IndonesiaTimeZone.fromLongitude(lon)
            CityLocation(
                id = prefs[Keys.CITY_ID] ?: "custom",
                name = name,
                province = prefs[Keys.CITY_PROVINCE] ?: "Indonesia",
                latitude = lat,
                longitude = lon,
                timeZone = tz,
                isGps = prefs[Keys.CITY_IS_GPS] ?: false,
                district = prefs[Keys.CITY_DISTRICT] ?: "",
                fullAddress = prefs[Keys.CITY_FULL_ADDRESS] ?: "",
                accuracyMeters = prefs[Keys.CITY_ACCURACY],
                altitudeMeters = prefs[Keys.CITY_ALTITUDE]?.toDoubleOrNull(),
                providerLabel = prefs[Keys.CITY_PROVIDER] ?: "",
            )
        } else {
            IndonesiaCities.defaultCity
        }
    }

    val adzanSettingsFlow: Flow<AdzanSettings> = context.dataStore.data.map { prefs ->
        val enabledSet = prefs[Keys.ENABLED_PRAYERS]?.mapNotNull { keyName ->
            PrayerKey.entries.find { it.name == keyName }
        }?.toSet() ?: setOf(
            PrayerKey.IMSAK,
            PrayerKey.SUBUH,
            PrayerKey.DZUHUR,
            PrayerKey.ASHAR,
            PrayerKey.MAGHRIB,
            PrayerKey.ISYA,
        )
        val mazhab = AsrMazhab.entries.find { it.name == prefs[Keys.MAZHAB] } ?: AsrMazhab.SYAFII
        val adzanSound = AdzanSoundType.fromStoredName(prefs[Keys.ADZAN_SOUND])
        val adzanSubuhSound = SubuhAdzanSoundType.fromStoredName(prefs[Keys.ADZAN_SUBUH_SOUND])
        val preReminderSound = PreReminderSoundType.entries.find { it.name == prefs[Keys.PRE_REMINDER_SOUND] }
            ?: PreReminderSoundType.VOICE_REMINDER
        AdzanSettings(
            enabledPrayers = enabledSet,
            preAdzanReminder = prefs[Keys.PRE_ADZAN_REMINDER] ?: true,
            ihtiyatMinutes = (prefs[Keys.IHTIYAT_MINUTES] ?: 2).coerceIn(0, 5),
            mazhab = mazhab,
            playSound = prefs[Keys.PLAY_SOUND] ?: true,
            vibrate = prefs[Keys.VIBRATE] ?: true,
            adzanSound = adzanSound,
            adzanSubuhSound = adzanSubuhSound,
            preReminderSound = preReminderSound,
        )
    }

    val bookmarkedSurahsFlow: Flow<Set<Int>> = context.dataStore.data.map { prefs ->
        prefs[Keys.BOOKMARKED_SURAHS]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
    }

    val bookmarkedAyahsFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.BOOKMARKED_AYAHS] ?: emptySet()
    }

    val lastReadFlow: Flow<LastReadPosition?> = context.dataStore.data.map { prefs ->
        val num = prefs[Keys.LAST_READ_SURAH] ?: return@map null
        val name = prefs[Keys.LAST_READ_NAME] ?: return@map null
        val ayah = prefs[Keys.LAST_READ_AYAH] ?: 1
        LastReadPosition(num, name, ayah)
    }

    val arabicFontSizeFlow: Flow<Float> = context.dataStore.data.map { prefs ->
        (prefs[Keys.ARABIC_FONT_SP] ?: 28f).coerceIn(20f, 42f)
    }

    val showLatinFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.SHOW_LATIN] ?: true }
    val showTranslationFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.SHOW_TRANSLATION] ?: true }
    val readerModeFlow: Flow<QuranReaderMode> = context.dataStore.data.map { prefs ->
        QuranReaderMode.entries.find { it.name == prefs[Keys.QURAN_READER_MODE] }
            ?: QuranReaderMode.MUSHAF
    }

    suspend fun saveSelectedCity(city: CityLocation) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CITY_ID] = city.id
            prefs[Keys.CITY_NAME] = city.name
            prefs[Keys.CITY_PROVINCE] = city.province
            prefs[Keys.CITY_LAT] = city.latitude.toString()
            prefs[Keys.CITY_LON] = city.longitude.toString()
            prefs[Keys.CITY_TZ] = city.timeZone.name
            prefs[Keys.CITY_IS_GPS] = city.isGps
            prefs[Keys.CITY_DISTRICT] = city.district
            prefs[Keys.CITY_FULL_ADDRESS] = city.fullAddress
            if (city.accuracyMeters != null) {
                prefs[Keys.CITY_ACCURACY] = city.accuracyMeters
            } else {
                prefs.remove(Keys.CITY_ACCURACY)
            }
            if (city.altitudeMeters != null) {
                prefs[Keys.CITY_ALTITUDE] = city.altitudeMeters.toString()
            } else {
                prefs.remove(Keys.CITY_ALTITUDE)
            }
            prefs[Keys.CITY_PROVIDER] = city.providerLabel
        }
    }

    suspend fun saveAdzanSettings(settings: AdzanSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ENABLED_PRAYERS] = settings.enabledPrayers.map { it.name }.toSet()
            prefs[Keys.PRE_ADZAN_REMINDER] = settings.preAdzanReminder
            prefs[Keys.IHTIYAT_MINUTES] = settings.ihtiyatMinutes.coerceIn(0, 5)
            prefs[Keys.MAZHAB] = settings.mazhab.name
            prefs[Keys.PLAY_SOUND] = settings.playSound
            prefs[Keys.VIBRATE] = settings.vibrate
            prefs[Keys.ADZAN_SOUND] = settings.adzanSound.name
            prefs[Keys.ADZAN_SUBUH_SOUND] = settings.adzanSubuhSound.name
            prefs[Keys.PRE_REMINDER_SOUND] = settings.preReminderSound.name
        }
    }

    suspend fun toggleSurahBookmark(surahNumber: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_SURAHS]?.toMutableSet() ?: mutableSetOf()
            val key = surahNumber.toString()
            if (!current.add(key)) current.remove(key)
            prefs[Keys.BOOKMARKED_SURAHS] = current
        }
    }

    suspend fun toggleAyahBookmark(surahNumber: Int, ayahNumber: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_AYAHS]?.toMutableSet() ?: mutableSetOf()
            val key = "$surahNumber:$ayahNumber"
            if (!current.add(key)) current.remove(key)
            prefs[Keys.BOOKMARKED_AYAHS] = current
        }
    }

    suspend fun saveLastRead(surahNumber: Int, surahName: String, ayahNumber: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_READ_SURAH] = surahNumber
            prefs[Keys.LAST_READ_NAME] = surahName
            prefs[Keys.LAST_READ_AYAH] = ayahNumber
        }
    }

    suspend fun saveQuranReaderPrefs(fontSp: Float, showLatin: Boolean, showTranslation: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ARABIC_FONT_SP] = fontSp.coerceIn(20f, 42f)
            prefs[Keys.SHOW_LATIN] = showLatin
            prefs[Keys.SHOW_TRANSLATION] = showTranslation
        }
    }

    val profileNameFlow: Flow<String> = context.dataStore.data.map {
        it[Keys.PROFILE_NAME]?.takeIf { s -> s.isNotBlank() } ?: "Hamba Allah"
    }
    val profileNoteFlow: Flow<String> = context.dataStore.data.map {
        it[Keys.PROFILE_NOTE]?.takeIf { s -> s.isNotBlank() } ?: "Istiqomah menjaga sholat & dzikir harian"
    }
    val profileAvatarPathFlow: Flow<String?> = context.dataStore.data.map {
        it[Keys.PROFILE_AVATAR_PATH]?.takeIf { s -> s.isNotBlank() }
    }
    val dailyCompletedPrayersFlow: Flow<Set<PrayerKey>> = context.dataStore.data.map { prefs ->
        val todayStr = LocalDate.now().toString()
        if (prefs[Keys.DAILY_CHECK_DATE] != todayStr) {
            emptySet()
        } else {
            prefs[Keys.DAILY_CHECK_PRAYERS]?.mapNotNull { name ->
                PrayerKey.entries.find { it.name == name }
            }?.toSet() ?: emptySet()
        }
    }
    val tasbihPresetFlow: Flow<String> = context.dataStore.data.map { it[Keys.TASBIH_PRESET_ID] ?: "subhanallah" }
    val tasbihCountFlow: Flow<Int> = context.dataStore.data.map { (it[Keys.TASBIH_COUNT] ?: 0).coerceAtLeast(0) }
    val tasbihTargetFlow: Flow<Int> = context.dataStore.data.map { (it[Keys.TASBIH_TARGET] ?: 33).coerceAtLeast(1) }
    val tasbihTotalFlow: Flow<Long> = context.dataStore.data.map { (it[Keys.TASBIH_TOTAL] ?: 0L).coerceAtLeast(0L) }
    val tasbihVibrateFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.TASBIH_VIBRATE] ?: true }

    suspend fun saveReaderMode(mode: QuranReaderMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.QURAN_READER_MODE] = mode.name
        }
    }

    suspend fun saveProfile(name: String, note: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PROFILE_NAME] = name.trim().ifBlank { "Hamba Allah" }
            prefs[Keys.PROFILE_NOTE] = note.trim().ifBlank { "Istiqomah menjaga sholat & dzikir harian" }
        }
    }

    suspend fun saveProfileAvatarPath(path: String?) {
        context.dataStore.edit { prefs ->
            if (path.isNullOrBlank()) prefs.remove(Keys.PROFILE_AVATAR_PATH)
            else prefs[Keys.PROFILE_AVATAR_PATH] = path
        }
    }

    suspend fun toggleDailyCompletedPrayer(key: PrayerKey) {
        val todayStr = LocalDate.now().toString()
        context.dataStore.edit { prefs ->
            val current = if (prefs[Keys.DAILY_CHECK_DATE] == todayStr) {
                prefs[Keys.DAILY_CHECK_PRAYERS]?.toMutableSet() ?: mutableSetOf()
            } else {
                mutableSetOf()
            }
            if (!current.add(key.name)) current.remove(key.name)
            prefs[Keys.DAILY_CHECK_DATE] = todayStr
            prefs[Keys.DAILY_CHECK_PRAYERS] = current
        }
    }

    suspend fun saveTasbihState(
        presetId: String,
        count: Int,
        target: Int,
        totalLifetime: Long,
        vibrate: Boolean,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TASBIH_PRESET_ID] = presetId
            prefs[Keys.TASBIH_COUNT] = count.coerceAtLeast(0)
            prefs[Keys.TASBIH_TARGET] = target.coerceAtLeast(1)
            prefs[Keys.TASBIH_TOTAL] = totalLifetime.coerceAtLeast(0L)
            prefs[Keys.TASBIH_VIBRATE] = vibrate
        }
    }

    val zakatHistoryFlow: Flow<List<ZakatSavedRecord>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.ZAKAT_HISTORY_JSON] ?: return@map emptyList()
        runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        ZakatSavedRecord(
                            id = obj.optString("id"),
                            typeLabel = obj.optString("typeLabel"),
                            headline = obj.optString("headline"),
                            amountRp = obj.optLong("amountRp"),
                            detail = obj.optString("detail"),
                            dateLabel = obj.optString("dateLabel"),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    suspend fun saveZakatRecord(record: ZakatSavedRecord) {
        context.dataStore.edit { prefs ->
            val currentArr = runCatching { JSONArray(prefs[Keys.ZAKAT_HISTORY_JSON] ?: "[]") }
                .getOrDefault(JSONArray())
            val newArr = JSONArray()
            newArr.put(
                JSONObject().apply {
                    put("id", record.id)
                    put("typeLabel", record.typeLabel)
                    put("headline", record.headline)
                    put("amountRp", record.amountRp)
                    put("detail", record.detail)
                    put("dateLabel", record.dateLabel)
                }
            )
            for (i in 0 until currentArr.length().coerceAtMost(24)) {
                newArr.put(currentArr.getJSONObject(i))
            }
            prefs[Keys.ZAKAT_HISTORY_JSON] = newArr.toString()
        }
    }

    suspend fun deleteZakatRecord(id: String) {
        context.dataStore.edit { prefs ->
            val currentArr = runCatching { JSONArray(prefs[Keys.ZAKAT_HISTORY_JSON] ?: "[]") }
                .getOrDefault(JSONArray())
            val newArr = JSONArray()
            for (i in 0 until currentArr.length()) {
                val obj = currentArr.getJSONObject(i)
                if (obj.optString("id") != id) {
                    newArr.put(obj)
                }
            }
            prefs[Keys.ZAKAT_HISTORY_JSON] = newArr.toString()
        }
    }

    val qadhaDebtDaysFlow: Flow<Int> = context.dataStore.data.map { (it[Keys.QADHA_DEBT_DAYS] ?: 0).coerceAtLeast(0) }
    val qadhaPaidDaysFlow: Flow<Int> = context.dataStore.data.map { (it[Keys.QADHA_PAID_DAYS] ?: 0).coerceAtLeast(0) }

    suspend fun updateQadhaCounters(debtDays: Int, paidDays: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.QADHA_DEBT_DAYS] = debtDays.coerceAtLeast(0)
            prefs[Keys.QADHA_PAID_DAYS] = paidDays.coerceAtLeast(0)
        }
    }

    val dailyTargetItemsFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        val todayStr = LocalDate.now().toString()
        if (prefs[Keys.DAILY_TARGET_DATE] != todayStr) emptySet()
        else prefs[Keys.DAILY_TARGET_ITEMS] ?: emptySet()
    }

    suspend fun toggleDailyTargetItem(itemId: String) {
        val todayStr = LocalDate.now().toString()
        context.dataStore.edit { prefs ->
            val current = if (prefs[Keys.DAILY_TARGET_DATE] == todayStr) {
                prefs[Keys.DAILY_TARGET_ITEMS]?.toMutableSet() ?: mutableSetOf()
            } else {
                mutableSetOf()
            }
            if (!current.add(itemId)) current.remove(itemId)
            prefs[Keys.DAILY_TARGET_DATE] = todayStr
            prefs[Keys.DAILY_TARGET_ITEMS] = current
        }
    }

    val islamicEventReminderFlow: Flow<Boolean> = context.dataStore.data.map {
        it[Keys.ISLAMIC_EVENT_REMINDER] ?: true
    }

    suspend fun saveIslamicEventReminder(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ISLAMIC_EVENT_REMINDER] = enabled
        }
    }

    val ramadanFastedDaysFlow: Flow<Set<Int>> = context.dataStore.data.map { prefs ->
        prefs[Keys.RAMADAN_FASTED_DAYS]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
    }

    suspend fun toggleRamadanFastedDay(day: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RAMADAN_FASTED_DAYS]?.toMutableSet() ?: mutableSetOf()
            val key = day.coerceIn(1, 30).toString()
            if (!current.add(key)) current.remove(key)
            prefs[Keys.RAMADAN_FASTED_DAYS] = current
        }
    }

    val ramadanKhatamJuzFlow: Flow<Set<Int>> = context.dataStore.data.map { prefs ->
        prefs[Keys.RAMADAN_KHATAM_JUZ]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
    }

    suspend fun toggleRamadanKhatamJuz(juz: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RAMADAN_KHATAM_JUZ]?.toMutableSet() ?: mutableSetOf()
            val key = juz.coerceIn(1, 30).toString()
            if (!current.add(key)) current.remove(key)
            prefs[Keys.RAMADAN_KHATAM_JUZ] = current
        }
    }

    suspend fun resetRamadanProgress() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.RAMADAN_FASTED_DAYS)
            prefs.remove(Keys.RAMADAN_KHATAM_JUZ)
        }
    }

    val ramadanJournalFlow: Flow<Map<Int, String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.RAMADAN_JOURNAL_JSON] ?: return@map emptyMap()
        runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val day = k.toIntOrNull() ?: continue
                    val value = obj.optString(k)
                    if (value.isNotBlank()) put(day, value)
                }
            }
        }.getOrDefault(emptyMap())
    }

    suspend fun saveRamadanJournalEntry(day: Int, note: String) {
        context.dataStore.edit { prefs ->
            val obj = runCatching { JSONObject(prefs[Keys.RAMADAN_JOURNAL_JSON] ?: "{}") }
                .getOrDefault(JSONObject())
            val key = day.coerceIn(1, 30).toString()
            if (note.isBlank()) obj.remove(key) else obj.put(key, note.trim())
            prefs[Keys.RAMADAN_JOURNAL_JSON] = obj.toString()
        }
    }
}
