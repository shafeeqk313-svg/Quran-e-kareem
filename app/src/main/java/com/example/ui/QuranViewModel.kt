package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FIRST_MUSHAF_PDF_PAGE
import com.example.data.PDF_PAGE_COVER
import com.example.data.PDF_PAGE_SURAH_INDEX
import com.example.data.PDF_PAGE_WAQF_SIGNS
import com.example.data.ParaInfo
import com.example.data.PdfMushafRenderer
import com.example.data.PreferencesManager
import com.example.data.QuranParas
import com.example.data.TOTAL_PDF_PAGES
import com.example.data.UserPreferences
import com.example.data.displayPageTitleUrdu
import com.example.data.paraForPdfPage
import com.example.data.printedMushafPage
import com.example.notifications.ReminderScheduler
import com.example.ui.theme.AppColorTheme
import com.example.util.normalizeDigitsToAscii
import com.example.util.toUrduDigits
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Home : AppScreen
    data class Reader(val initialPage: Int) : AppScreen
}

sealed interface VolumeKeyEvent {
    data object NextPage : VolumeKeyEvent
    data object PreviousPage : VolumeKeyEvent
}

class QuranViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesManager = PreferencesManager(application)
    private val pdfRenderer = PdfMushafRenderer(application)

    val preferences: StateFlow<UserPreferences> = preferencesManager.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences(),
        )

    private val _totalPdfPages = MutableStateFlow(TOTAL_PDF_PAGES)
    val totalPdfPages: StateFlow<Int> = _totalPdfPages.asStateFlow()

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredParas: StateFlow<List<ParaInfo>> = _searchQuery
        .combine(MutableStateFlow(QuranParas.ALL_30_PARAS)) { query, allParas ->
            val trimmed = query.trim()
            if (trimmed.isEmpty()) {
                allParas
            } else {
                val asciiNum = trimmed.normalizeDigitsToAscii()
                allParas.filter { para ->
                    para.number.toString() == asciiNum ||
                        para.number.toUrduDigits().contains(trimmed) ||
                        para.nameArabic.contains(trimmed, ignoreCase = true) ||
                        para.nameUrdu.contains(trimmed, ignoreCase = true) ||
                        para.startingSurahUrdu.contains(trimmed, ignoreCase = true)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = QuranParas.ALL_30_PARAS,
        )

    private val _activeReaderPage = MutableStateFlow(FIRST_MUSHAF_PDF_PAGE)
    val activeReaderPage: StateFlow<Int> = _activeReaderPage.asStateFlow()

    private val _volumeEvents = MutableSharedFlow<VolumeKeyEvent>(extraBufferCapacity = 8)
    val volumeEvents: SharedFlow<VolumeKeyEvent> = _volumeEvents.asSharedFlow()

    private val _showThemeSheet = MutableStateFlow(false)
    val showThemeSheet: StateFlow<Boolean> = _showThemeSheet.asStateFlow()

    private val _showReminderSheet = MutableStateFlow(false)
    val showReminderSheet: StateFlow<Boolean> = _showReminderSheet.asStateFlow()

    private val _showSettingsSheet = MutableStateFlow(false)
    val showSettingsSheet: StateFlow<Boolean> = _showSettingsSheet.asStateFlow()

    init {
        ReminderScheduler.createNotificationChannel(application)
        // Warm up the bundled Quran PDF once in the background so opening Reader is instant
        viewModelScope.launch {
            runCatching {
                val count = pdfRenderer.ensureInitialized()
                _totalPdfPages.value = count
                pdfRenderer.prefetchAround(preferences.value.lastReadPage)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun getCachedPdfPage(pdfPage: Int): Bitmap? = pdfRenderer.getCachedPage(pdfPage)

    suspend fun loadPdfPage(pdfPage: Int): Bitmap? = runCatching {
        pdfRenderer.renderPage(pdfPage)
    }.getOrNull()

    fun openReader(pdfPage: Int) {
        val safePage = pdfPage.coerceIn(1, _totalPdfPages.value)
        _activeReaderPage.value = safePage
        _currentScreen.value = AppScreen.Reader(safePage)
        pdfRenderer.prefetchAround(safePage)
    }

    fun openLastReadPage() {
        openReader(preferences.value.lastReadPage)
    }

    fun openCoverPage() {
        openReader(PDF_PAGE_COVER)
    }

    fun openSurahIndexPage() {
        openReader(PDF_PAGE_SURAH_INDEX)
    }

    fun openWaqfSignsPage() {
        openReader(PDF_PAGE_WAQF_SIGNS)
    }

    fun navigateHome() {
        _currentScreen.value = AppScreen.Home
    }

    fun onPageChanged(pdfPage: Int) {
        val safePage = pdfPage.coerceIn(1, _totalPdfPages.value)
        _activeReaderPage.value = safePage
        pdfRenderer.prefetchAround(safePage)

        val label = if (printedMushafPage(safePage) != null) {
            paraForPdfPage(safePage).startingSurahUrdu
        } else {
            displayPageTitleUrdu(safePage)
        }

        viewModelScope.launch {
            preferencesManager.saveLastRead(safePage, label)
        }
    }

    fun saveCurrentBookmark(pdfPage: Int) {
        val safePage = pdfPage.coerceIn(1, _totalPdfPages.value)
        val label = if (printedMushafPage(safePage) != null) {
            paraForPdfPage(safePage).startingSurahUrdu
        } else {
            displayPageTitleUrdu(safePage)
        }
        viewModelScope.launch {
            preferencesManager.saveLastRead(safePage, label)
        }
    }

    fun handleHardwareVolumeKey(isVolumeDown: Boolean): Boolean {
        if (_currentScreen.value !is AppScreen.Reader) return false
        val prefs = preferences.value
        if (!prefs.volumeNavEnabled) return false

        val goNext = if (prefs.volumeNavInverted) !isVolumeDown else isVolumeDown
        val event = if (goNext) VolumeKeyEvent.NextPage else VolumeKeyEvent.PreviousPage
        _volumeEvents.tryEmit(event)
        return true
    }

    fun setColorTheme(theme: AppColorTheme) {
        viewModelScope.launch {
            preferencesManager.setColorTheme(theme)
        }
    }

    fun setVolumeNavEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setVolumeNavEnabled(enabled)
        }
    }

    fun setVolumeNavInverted(inverted: Boolean) {
        viewModelScope.launch {
            preferencesManager.setVolumeNavInverted(inverted)
        }
    }

    fun setKeepScreenOn(keepOn: Boolean) {
        viewModelScope.launch {
            preferencesManager.setKeepScreenOn(keepOn)
        }
    }

    fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
        val context = getApplication<Application>()
        viewModelScope.launch {
            preferencesManager.setReminderSettings(enabled, hour, minute)
            if (enabled) {
                ReminderScheduler.scheduleDailyReminder(context, hour, minute)
            } else {
                ReminderScheduler.cancelDailyReminder(context)
            }
        }
    }

    fun sendTestNotification() {
        ReminderScheduler.showReminderNotification(getApplication<Application>())
    }

    fun openThemeSheet() {
        _showThemeSheet.value = true
    }

    fun dismissThemeSheet() {
        _showThemeSheet.value = false
    }

    fun openReminderSheet() {
        _showReminderSheet.value = true
    }

    fun dismissReminderSheet() {
        _showReminderSheet.value = false
    }

    fun openSettingsSheet() {
        _showSettingsSheet.value = true
    }

    fun dismissSettingsSheet() {
        _showSettingsSheet.value = false
    }

    override fun onCleared() {
        super.onCleared()
        pdfRenderer.close()
    }
}
