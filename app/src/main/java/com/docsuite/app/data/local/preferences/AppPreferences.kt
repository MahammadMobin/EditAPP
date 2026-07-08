package com.docsuite.app.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "docsuite_prefs")

/**
 * Centralized DataStore-backed preferences for app-wide settings.
 * All reads return Flows for reactive UI updates.
 */
@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    private object PreferencesKeys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val TRUE_BLACK = booleanPreferencesKey("true_black")
        val READING_BRIGHTNESS = floatPreferencesKey("reading_brightness")
        val SORT_ORDER = intPreferencesKey("sort_order")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val PDF_VIEW_MODE = stringPreferencesKey("pdf_view_mode") // "continuous", "page"
        val GRID_VIEW = booleanPreferencesKey("grid_view")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    // ── Theme ───────────────────────────────────────────────────────────────

    /** "light", "dark", or "system" */
    val themeMode: Flow<String> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.THEME_MODE] ?: "system"
    }

    suspend fun setThemeMode(mode: String) {
        dataStore.edit { prefs -> prefs[PreferencesKeys.THEME_MODE] = mode }
    }

    // ── True Black ──────────────────────────────────────────────────────────

    val trueBlackEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.TRUE_BLACK] ?: false
    }

    suspend fun setTrueBlack(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[PreferencesKeys.TRUE_BLACK] = enabled }
    }

    // ── PDF View Mode ───────────────────────────────────────────────────────

    /** "continuous" or "page_by_page" */
    val pdfViewMode: Flow<String> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.PDF_VIEW_MODE] ?: "continuous"
    }

    suspend fun setPdfViewMode(mode: String) {
        dataStore.edit { prefs -> prefs[PreferencesKeys.PDF_VIEW_MODE] = mode }
    }

    // ── Reading brightness ──────────────────────────────────────────────────

    val readingBrightness: Flow<Float> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.READING_BRIGHTNESS] ?: -1f // -1 = system default
    }

    suspend fun setReadingBrightness(brightness: Float) {
        dataStore.edit { prefs -> prefs[PreferencesKeys.READING_BRIGHTNESS] = brightness }
    }

    // ── App Lock ────────────────────────────────────────────────────────────

    val appLockEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.APP_LOCK_ENABLED] ?: false
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[PreferencesKeys.APP_LOCK_ENABLED] = enabled }
    }

    // ── Sort Order ──────────────────────────────────────────────────────────

    val sortOrder: Flow<Int> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.SORT_ORDER] ?: 0 // 0 = name, 1 = date, 2 = size, 3 = type
    }

    suspend fun setSortOrder(order: Int) {
        dataStore.edit { prefs -> prefs[PreferencesKeys.SORT_ORDER] = order }
    }

    // ── Grid/List View ──────────────────────────────────────────────────────

    val gridView: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.GRID_VIEW] ?: false
    }

    suspend fun setGridView(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.GRID_VIEW] = enabled
        }
    }

    // ── Onboarding ──────────────────────────────────────────────────────────

    val onboardingCompleted: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETED] = completed
        }
    }
}
