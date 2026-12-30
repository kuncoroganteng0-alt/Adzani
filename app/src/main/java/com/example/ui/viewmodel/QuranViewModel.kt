package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.QuranAudioPlayer
import com.example.data.local.AppPreferences
import com.example.data.local.QuranDatabase
import com.example.data.model.LastReadPosition
import com.example.data.model.QuranReaderMode
import com.example.data.model.SurahDetail
import com.example.data.model.SurahSummary
import com.example.data.repo.QuranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class QuranFilter(val label: String) {
    ALL("Semua"),
    MAKKIYAH("Makkiyah"),
    MADANIYAH("Madaniyah"),
    BOOKMARK("Bookmark"),
}

data class QuranUiState(
    val surahs: List<SurahSummary> = emptyList(),
    val isLoadingList: Boolean = false,
    val isOfflineList: Boolean = false,
    val searchQuery: String = "",
    val filter: QuranFilter = QuranFilter.ALL,
    val bookmarkedSurahs: Set<Int> = emptySet(),
    val bookmarkedAyahs: Set<String> = emptySet(),
    val lastRead: LastReadPosition? = null,
    val arabicFontSp: Float = 28f,
    val showLatin: Boolean = true,
    val showTranslation: Boolean = true,
    val readerMode: QuranReaderMode = QuranReaderMode.MUSHAF,
    val activeDetail: SurahDetail? = null,
    val isLoadingDetail: Boolean = false,
    val detailError: String? = null,
    val audioState: AudioPlaybackState = AudioPlaybackState(),
)

class QuranViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = AppPreferences(application)
    private val repo = QuranRepository(QuranDatabase.getInstance(application).quranDao())
    private val audioPlayer = QuranAudioPlayer()

    private val _uiState = MutableStateFlow(QuranUiState())
    val uiState: StateFlow<QuranUiState> = _uiState.asStateFlow()

    init {
        loadSurahs(forceRefresh = false)

        viewModelScope.launch {
            combine(
                prefs.bookmarkedSurahsFlow,
                prefs.bookmarkedAyahsFlow,
                prefs.lastReadFlow,
                prefs.arabicFontSizeFlow,
                prefs.showLatinFlow,
            ) { bmSurahs, bmAyahs, lastRead, fontSp, showLatin ->
                FivePrefs(bmSurahs, bmAyahs, lastRead, fontSp, showLatin)
            }.combine(prefs.showTranslationFlow) { p, showTranslation ->
                p to showTranslation
            }.combine(prefs.readerModeFlow) { (p, showTranslation), mode ->
                Triple(p, showTranslation, mode)
            }.collect { (p, showTranslation, mode) ->
                _uiState.update {
                    it.copy(
                        bookmarkedSurahs = p.bmSurahs,
                        bookmarkedAyahs = p.bmAyahs,
                        lastRead = p.lastRead,
                        arabicFontSp = p.fontSp,
                        showLatin = p.showLatin,
                        showTranslation = showTranslation,
                        readerMode = mode,
                    )
                }
            }
        }

        viewModelScope.launch {
            audioPlayer.state.collect { audio ->
                _uiState.update { it.copy(audioState = audio) }
            }
        }
    }

    private data class FivePrefs(
        val bmSurahs: Set<Int>,
        val bmAyahs: Set<String>,
        val lastRead: LastReadPosition?,
        val fontSp: Float,
        val showLatin: Boolean,
    )

    fun loadSurahs(forceRefresh: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingList = true) }
            val (list, offline) = repo.loadSurahList(forceRefresh)
            _uiState.update {
                it.copy(
                    surahs = list,
                    isLoadingList = false,
                    isOfflineList = offline,
                )
            }
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setFilter(filter: QuranFilter) {
        _uiState.update { it.copy(filter = filter) }
    }

    fun openSurah(surahNumber: Int) {
        val target = surahNumber.coerceIn(1, 114)
        audioPlayer.stop()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDetail = true, detailError = null, activeDetail = null) }
            val result = repo.loadSurahDetail(target)
            result.onSuccess { detail ->
                _uiState.update {
                    it.copy(activeDetail = detail, isLoadingDetail = false, detailError = null)
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingDetail = false,
                        detailError = err.message ?: "Gagal memuat surah.",
                    )
                }
            }
        }
    }

    fun openNextSurah() {
        val current = _uiState.value.activeDetail?.summary?.number ?: return
        if (current < 114) {
            openSurah(current + 1)
        }
    }

    fun openPreviousSurah() {
        val current = _uiState.value.activeDetail?.summary?.number ?: return
        if (current > 1) {
            openSurah(current - 1)
        }
    }

    fun closeSurah() {
        audioPlayer.stop()
        _uiState.update { it.copy(activeDetail = null, detailError = null) }
    }

    fun toggleSurahBookmark(surahNumber: Int) {
        viewModelScope.launch { prefs.toggleSurahBookmark(surahNumber) }
    }

    fun toggleAyahBookmark(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch { prefs.toggleAyahBookmark(surahNumber, ayahNumber) }
    }

    fun markLastRead(surahNumber: Int, surahName: String, ayahNumber: Int) {
        viewModelScope.launch { prefs.saveLastRead(surahNumber, surahName, ayahNumber) }
    }

    fun updateReaderPrefs(fontSp: Float, showLatin: Boolean, showTranslation: Boolean) {
        viewModelScope.launch { prefs.saveQuranReaderPrefs(fontSp, showLatin, showTranslation) }
    }

    fun setReaderMode(mode: QuranReaderMode) {
        viewModelScope.launch { prefs.saveReaderMode(mode) }
    }

    fun toggleAudio(url: String, label: String, ayahNumber: Int? = null) {
        val detail = _uiState.value.activeDetail
        val onComplete: (() -> Unit)? = if (ayahNumber != null && detail != null) {
            {
                val nextAyah = detail.ayahs.firstOrNull { it.numberInSurah == ayahNumber + 1 }
                if (nextAyah != null && nextAyah.audioUrl.isNotBlank()) {
                    playAyahForced(nextAyah.numberInSurah)
                } else {
                    audioPlayer.stop()
                }
            }
        } else {
            null
        }
        audioPlayer.togglePlay(getApplication(), url, label, ayahNumber, onComplete)
    }

    fun playAyahForced(ayahNumber: Int) {
        val detail = _uiState.value.activeDetail ?: return
        val ayah = detail.ayahs.firstOrNull { it.numberInSurah == ayahNumber } ?: return
        if (ayah.audioUrl.isBlank()) return
        audioPlayer.playForced(
            context = getApplication(),
            url = ayah.audioUrl,
            label = "${detail.summary.nameLatin} Ayat ${ayah.numberInSurah}",
            ayahNumber = ayah.numberInSurah,
            onCompleted = {
                val nextAyah = detail.ayahs.firstOrNull { it.numberInSurah == ayahNumber + 1 }
                if (nextAyah != null && nextAyah.audioUrl.isNotBlank()) {
                    playAyahForced(nextAyah.numberInSurah)
                } else {
                    audioPlayer.stop()
                }
            },
        )
    }

    fun playNextAyah() {
        val detail = _uiState.value.activeDetail ?: return
        val cur = _uiState.value.audioState.activeAyahNumber ?: 0
        val next = detail.ayahs.firstOrNull { it.numberInSurah == cur + 1 }
            ?: return
        playAyahForced(next.numberInSurah)
    }

    fun playPreviousAyah() {
        val detail = _uiState.value.activeDetail ?: return
        val cur = _uiState.value.audioState.activeAyahNumber ?: 1
        val prev = detail.ayahs.firstOrNull { it.numberInSurah == (cur - 1).coerceAtLeast(1) }
            ?: return
        playAyahForced(prev.numberInSurah)
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
