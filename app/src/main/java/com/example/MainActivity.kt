package com.example

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notifications.ReminderScheduler
import com.example.ui.AppScreen
import com.example.ui.QuranViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.ReminderSheet
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.ThemeSelectionSheet
import com.example.ui.theme.QuranKareemTheme

class MainActivity : ComponentActivity() {

    private val viewModel: QuranViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (intent?.getBooleanExtra(ReminderScheduler.EXTRA_OPEN_LAST_READ, false) == true) {
            viewModel.openLastReadPage()
        }

        setContent {
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            val totalPdfPages by viewModel.totalPdfPages.collectAsStateWithLifecycle()
            val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
            val filteredParas by viewModel.filteredParas.collectAsStateWithLifecycle()
            val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
            val showThemeSheet by viewModel.showThemeSheet.collectAsStateWithLifecycle()
            val showReminderSheet by viewModel.showReminderSheet.collectAsStateWithLifecycle()
            val showSettingsSheet by viewModel.showSettingsSheet.collectAsStateWithLifecycle()

            QuranKareemTheme(colorTheme = preferences.colorTheme) {
                Crossfade(
                    targetState = currentScreen,
                    animationSpec = tween(durationMillis = 250),
                    label = "screen_transition",
                ) { screen ->
                    when (screen) {
                        is AppScreen.Home -> {
                            HomeScreen(
                                preferences = preferences,
                                paras = filteredParas,
                                searchQuery = searchQuery,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onContinueReading = viewModel::openLastReadPage,
                                onOpenPara = { para -> viewModel.openReader(para.pdfStartPage) },
                                onOpenCover = viewModel::openCoverPage,
                                onOpenSurahIndex = viewModel::openSurahIndexPage,
                                onOpenWaqfSigns = viewModel::openWaqfSignsPage,
                                onOpenThemes = viewModel::openThemeSheet,
                                onOpenReminder = viewModel::openReminderSheet,
                                onOpenSettings = viewModel::openSettingsSheet,
                            )
                        }

                        is AppScreen.Reader -> {
                            ReaderScreen(
                                initialPage = screen.initialPage,
                                totalPdfPages = totalPdfPages,
                                preferences = preferences,
                                volumeEvents = viewModel.volumeEvents,
                                getCachedPdfPage = viewModel::getCachedPdfPage,
                                loadPdfPage = viewModel::loadPdfPage,
                                onPageChanged = viewModel::onPageChanged,
                                onBookmarkPage = viewModel::saveCurrentBookmark,
                                onOpenThemes = viewModel::openThemeSheet,
                                onOpenSettings = viewModel::openSettingsSheet,
                                onBack = viewModel::navigateHome,
                            )
                        }
                    }
                }

                if (showThemeSheet) {
                    ThemeSelectionSheet(
                        selectedTheme = preferences.colorTheme,
                        onSelectTheme = { theme ->
                            viewModel.setColorTheme(theme)
                        },
                        onDismiss = viewModel::dismissThemeSheet,
                    )
                }

                if (showReminderSheet) {
                    ReminderSheet(
                        preferences = preferences,
                        onUpdateReminder = viewModel::updateReminder,
                        onSendTestNotification = viewModel::sendTestNotification,
                        onDismiss = viewModel::dismissReminderSheet,
                    )
                }

                if (showSettingsSheet) {
                    SettingsSheet(
                        preferences = preferences,
                        onVolumeNavToggle = viewModel::setVolumeNavEnabled,
                        onVolumeInvertToggle = viewModel::setVolumeNavInverted,
                        onKeepScreenOnToggle = viewModel::setKeepScreenOn,
                        onOpenThemes = viewModel::openThemeSheet,
                        onOpenReminder = viewModel::openReminderSheet,
                        onDismiss = viewModel::dismissSettingsSheet,
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(ReminderScheduler.EXTRA_OPEN_LAST_READ, false)) {
            viewModel.openLastReadPage()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (viewModel.handleHardwareVolumeKey(isVolumeDown = true)) {
                return true
            }
        } else if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            if (viewModel.handleHardwareVolumeKey(isVolumeDown = false)) {
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if ((keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_VOLUME_UP) &&
            viewModel.currentScreen.value is AppScreen.Reader &&
            viewModel.preferences.value.volumeNavEnabled
        ) {
            // Suppress system volume beep/release handling while volume-page-turn is active
            return true
        }
        return super.onKeyUp(keyCode, event)
    }
}
