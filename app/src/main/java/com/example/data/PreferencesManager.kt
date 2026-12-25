package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppColorTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.quranDataStore: DataStore<Preferences> by preferencesDataStore(name = "quran_kareem_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val LAST_READ_PAGE = intPreferencesKey("last_read_page")
        val LAST_READ_SURAH = stringPreferencesKey("last_read_surah")
        val COLOR_THEME = stringPreferencesKey("color_theme_v2")
        val VOLUME_NAV_ENABLED = booleanPreferencesKey("volume_nav_enabled")
        val VOLUME_NAV_INVERTED = booleanPreferencesKey("volume_nav_inverted")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val USE_MUSHAF_IMAGES = booleanPreferencesKey("use_mushaf_images")
    }

    val preferencesFlow: Flow<UserPreferences> = context.quranDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                lastReadPage = (prefs[Keys.LAST_READ_PAGE] ?: FIRST_MUSHAF_PDF_PAGE).coerceIn(1, TOTAL_PDF_PAGES),
                lastReadSurah = prefs[Keys.LAST_READ_SURAH] ?: "سورۃ الفاتحہ",
                colorTheme = AppColorTheme.fromId(prefs[Keys.COLOR_THEME]),
                volumeNavEnabled = prefs[Keys.VOLUME_NAV_ENABLED] ?: true,
                volumeNavInverted = prefs[Keys.VOLUME_NAV_INVERTED] ?: false,
                keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
                fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 26f).coerceIn(20f, 40f),
                reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
                reminderHour = (prefs[Keys.REMINDER_HOUR] ?: 6).coerceIn(0, 23),
                reminderMinute = (prefs[Keys.REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
                useMushafImages = prefs[Keys.USE_MUSHAF_IMAGES] ?: true,
            )
        }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun saveLastRead(page: Int, surahName: String) {
        context.quranDataStore.edit { prefs ->
            prefs[Keys.LAST_READ_PAGE] = page.coerceIn(1, TOTAL_PDF_PAGES)
            if (surahName.isNotBlank()) {
                prefs[Keys.LAST_READ_SURAH] = surahName
            }
        }
    }

    suspend fun setColorTheme(theme: AppColorTheme) {
        context.quranDataStore.edit { prefs ->
            prefs[Keys.COLOR_THEME] = theme.id
        }
    }

    suspend fun setVolumeNavEnabled(enabled: Boolean) {
        context.quranDataStore.edit { prefs ->
            prefs[Keys.VOLUME_NAV_ENABLED] = enabled
        }
    }

    suspend fun setVolumeNavInverted(inverted: Boolean) {
        context.quranDataStore.edit { prefs ->
            prefs[Keys.VOLUME_NAV_INVERTED] = inverted
        }
    }

    suspend fun setKeepScreenOn(keepOn: Boolean) {
        context.quranDataStore.edit { prefs ->
            prefs[Keys.KEEP_SCREEN_ON] = keepOn
        }
    }

    suspend fun setFontSizeSp(sizeSp: Float) {
        context.quranDataStore.edit { prefs ->
            prefs[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(20f, 40f)
        }
    }

    suspend fun setReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        context.quranDataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = enabled
            prefs[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setUseMushafImages(useImages: Boolean) {
        context.quranDataStore.edit { prefs ->
            prefs[Keys.USE_MUSHAF_IMAGES] = useImages
        }
    }
}
