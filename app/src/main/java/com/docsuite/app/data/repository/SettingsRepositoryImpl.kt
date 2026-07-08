package com.docsuite.app.data.repository

import com.docsuite.app.data.local.preferences.AppPreferences
import com.docsuite.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val prefs: AppPreferences
) : SettingsRepository {

    override val themeMode: Flow<String> = prefs.themeMode
    override val trueBlackEnabled: Flow<Boolean> = prefs.trueBlackEnabled
    override val pdfViewMode: Flow<String> = prefs.pdfViewMode
    override val readingBrightness: Flow<Float> = prefs.readingBrightness
    override val appLockEnabled: Flow<Boolean> = prefs.appLockEnabled
    override val sortOrder: Flow<Int> = prefs.sortOrder
    override val gridView: Flow<Boolean> = prefs.gridView
    override val onboardingCompleted: Flow<Boolean> = prefs.onboardingCompleted

    override suspend fun setThemeMode(mode: String) = prefs.setThemeMode(mode)
    override suspend fun setTrueBlack(enabled: Boolean) = prefs.setTrueBlack(enabled)
    override suspend fun setPdfViewMode(mode: String) = prefs.setPdfViewMode(mode)
    override suspend fun setReadingBrightness(brightness: Float) = prefs.setReadingBrightness(brightness)
    override suspend fun setAppLockEnabled(enabled: Boolean) = prefs.setAppLockEnabled(enabled)
    override suspend fun setSortOrder(order: Int) = prefs.setSortOrder(order)
    override suspend fun setGridView(enabled: Boolean) = prefs.setGridView(enabled)
    override suspend fun setOnboardingCompleted(completed: Boolean) = prefs.setOnboardingCompleted(completed)
}
