package com.docsuite.app.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val themeMode: Flow<String>
    val trueBlackEnabled: Flow<Boolean>
    val pdfViewMode: Flow<String>
    val readingBrightness: Flow<Float>
    val appLockEnabled: Flow<Boolean>
    val sortOrder: Flow<Int>
    val gridView: Flow<Boolean>
    val onboardingCompleted: Flow<Boolean>

    suspend fun setThemeMode(mode: String)
    suspend fun setTrueBlack(enabled: Boolean)
    suspend fun setPdfViewMode(mode: String)
    suspend fun setReadingBrightness(brightness: Float)
    suspend fun setAppLockEnabled(enabled: Boolean)
    suspend fun setSortOrder(order: Int)
    suspend fun setGridView(enabled: Boolean)
    suspend fun setOnboardingCompleted(completed: Boolean)
}
