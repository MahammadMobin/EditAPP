package com.docsuite.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.docsuite.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val themeMode: StateFlow<String> = settingsRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "system")

    val trueBlackEnabled: StateFlow<Boolean> = settingsRepository.trueBlackEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val appLockEnabled: StateFlow<Boolean> = settingsRepository.appLockEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val onboardingCompleted: StateFlow<Boolean> = settingsRepository.onboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val pdfViewMode: StateFlow<String> = settingsRepository.pdfViewMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "continuous")

    val gridView: StateFlow<Boolean> = settingsRepository.gridView
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setThemeMode(mode: String) = viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    fun setTrueBlack(enabled: Boolean) = viewModelScope.launch { settingsRepository.setTrueBlack(enabled) }
    fun setAppLockEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepository.setAppLockEnabled(enabled) }
    fun setPdfViewMode(mode: String) = viewModelScope.launch { settingsRepository.setPdfViewMode(mode) }
    fun setGridView(enabled: Boolean) = viewModelScope.launch { settingsRepository.setGridView(enabled) }
}
