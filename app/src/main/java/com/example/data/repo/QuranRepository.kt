package com.example.data.repo

import com.example.data.content.OfflineQuranFallback
import com.example.data.local.AyahEntity
import com.example.data.local.QuranDao
import com.example.data.local.SurahEntity
import com.example.data.model.AyahItem
import com.example.data.model.SurahDetail
import com.example.data.model.SurahSummary
import com.example.data.remote.EquranApi
import com.example.data.remote.NetworkModule

class QuranRepository(
    private val dao: QuranDao,
    private val api: EquranApi = NetworkModule.equranApi,
) {
    /**
     * Returns (surahs, isOfflineFallback). Reads Room cache first, refreshes from Equran.id v2.
     */
    suspend fun loadSurahList(forceRefresh: Boolean = false): Pair<List<SurahSummary>, Boolean> {
        val cached = dao.getAllSurahs()
        if (cached.isNotEmpty() && !forceRefresh) {
            return cached.map { it.toSummary() } to false
        }
        return try {
            val response = api.getAllSurahs()
            if (response.data.isNotEmpty()) {
                val entities = response.data.map { dto ->
                    SurahEntity(
                        number = dto.nomor,
                        nameLatin = dto.namaLatin,
                        nameArabic = dto.nama,
                        totalAyah = dto.jumlahAyat,
                        revelationPlace = dto.tempatTurun,
                        meaning = dto.arti,
                        description = stripHtml(dto.deskripsi),
                        fullAudioUrl = preferredAudio(dto.audioFull),
                    )
                }
                dao.insertSurahs(entities)
                entities.map { it.toSummary() } to false
            } else if (cached.isNotEmpty()) {
                cached.map { it.toSummary() } to false
            } else {
                OfflineQuranFallback.coreSurahs to true
            }
        } catch (_: Exception) {
            if (cached.isNotEmpty()) cached.map { it.toSummary() } to false
            else OfflineQuranFallback.coreSurahs to true
        }
    }

    suspend fun loadSurahDetail(surahNumber: Int): Result<SurahDetail> {
        val cachedSurah = dao.getSurah(surahNumber)
        val cachedAyahs = dao.getAyahsForSurah(surahNumber)
        if (cachedSurah != null && cachedAyahs.isNotEmpty()) {
            return Result.success(
                SurahDetail(
                    summary = cachedSurah.toSummary(),
                    ayahs = cachedAyahs.map { it.toItem() },
                    fullAudioUrl = cachedSurah.fullAudioUrl,
                    isOfflineFallback = false,
                )
            )
        }

        return try {
            val response = api.getSurahDetail(surahNumber)
            val dto = response.data
                ?: return fallbackDetail(surahNumber, "Surah tidak ditemukan")
            val fullAudio = preferredAudio(dto.audioFull)
            val surahEntity = SurahEntity(
                number = dto.nomor,
                nameLatin = dto.namaLatin,
                nameArabic = dto.nama,
                totalAyah = dto.jumlahAyat,
                revelationPlace = dto.tempatTurun,
                meaning = dto.arti,
                description = stripHtml(dto.deskripsi),
                fullAudioUrl = fullAudio,
            )
            val ayahEntities = dto.ayat.map { a ->
                AyahEntity(
                    surahNumber = dto.nomor,
                    numberInSurah = a.nomorAyat,
                    arabic = a.teksArab,
                    latin = a.teksLatin,
                    translationId = a.teksIndonesia,
                    audioUrl = preferredAudio(a.audio),
                )
            }
            dao.insertSurah(surahEntity)
            dao.insertAyahs(ayahEntities)
            Result.success(
                SurahDetail(
                    summary = surahEntity.toSummary(),
                    ayahs = ayahEntities.map { it.toItem() },
                    fullAudioUrl = fullAudio,
                    isOfflineFallback = false,
                )
            )
        } catch (e: Exception) {
            fallbackDetail(
                surahNumber,
                "Tidak dapat memuat surah saat offline. Periksa koneksi internet Anda."
            )
        }
    }

    private fun fallbackDetail(surahNumber: Int, errorMsg: String): Result<SurahDetail> {
        val offline = OfflineQuranFallback.getDetailOrNull(surahNumber)
        return if (offline != null) Result.success(offline)
        else Result.failure(IllegalStateException(errorMsg))
    }

    private fun preferredAudio(map: Map<String, String>): String {
        // 05 = Misyari Rasyid Al-Afasi (clear, widely loved Indonesian preference)
        return map["05"] ?: map["01"] ?: map.values.firstOrNull().orEmpty()
    }

    private fun stripHtml(raw: String): String =
        raw.replace(Regex("<[^>]*>"), "").trim()

    private fun SurahEntity.toSummary() = SurahSummary(
        number = number,
        nameLatin = nameLatin,
        nameArabic = nameArabic,
        totalAyah = totalAyah,
        revelationPlace = revelationPlace,
        meaning = meaning,
        description = description,
    )

    private fun AyahEntity.toItem() = AyahItem(
        numberInSurah = numberInSurah,
        arabic = arabic,
        latin = latin,
        translationId = translationId,
        audioUrl = audioUrl,
    )
}
