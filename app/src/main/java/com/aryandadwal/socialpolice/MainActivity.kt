package com.aryandadwal.socialpolice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aryandadwal.socialpolice.data.FilterControl
import com.aryandadwal.socialpolice.data.ModePreset
import com.aryandadwal.socialpolice.data.SettingsRepository
import com.aryandadwal.socialpolice.service.FilterDiagnostics
import com.aryandadwal.socialpolice.service.FilterDiagnosticsSnapshot
import com.aryandadwal.socialpolice.service.InstagramFilterAccessibilityService
import com.aryandadwal.socialpolice.ui.SocialPoliceApp
import com.aryandadwal.socialpolice.ui.theme.SocialPoliceTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val settingsRepository by lazy { SettingsRepository(applicationContext) }

    private val socialPoliceViewModel: SocialPoliceViewModel by viewModels {
        SocialPoliceViewModel.Factory(applicationContext, settingsRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SocialPoliceTheme {
                SocialPoliceApp(
                    viewModel = socialPoliceViewModel,
                    onEnableFiltering = ::openAccessibilitySettings
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        socialPoliceViewModel.refreshRuntimeStatus()
    }

    private fun openAccessibilitySettings() {
        // This button appears directly beside the accessibility disclosure.
        socialPoliceViewModel.recordAccessibilityDisclosureConsent()
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }
}

class SocialPoliceViewModel(
    private val appContext: Context,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings = settingsRepository.settings

    private val _accessibilityEnabled = MutableStateFlow(false)
    val accessibilityEnabled: StateFlow<Boolean> = _accessibilityEnabled

    private val _diagnostics = MutableStateFlow(FilterDiagnosticsSnapshot())
    val diagnostics: StateFlow<FilterDiagnosticsSnapshot> = _diagnostics

    fun refreshRuntimeStatus() {
        _accessibilityEnabled.value = InstagramFilterAccessibilityService.isEnabled(appContext)
        _diagnostics.value = FilterDiagnostics.snapshot(appContext)
    }

    fun recordAccessibilityDisclosureConsent() {
        appContext.getSharedPreferences("socialpolice_consent", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("instagram_accessibility_disclosure_accepted", true)
            .putLong("accepted_at", System.currentTimeMillis())
            .apply()
    }

    fun selectPreset(preset: ModePreset) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsRepository.selectPreset(preset)
        }
    }

    fun setFilter(control: FilterControl, enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsRepository.setFilter(control, enabled)
        }
    }

    class Factory(
        private val appContext: Context,
        private val repository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SocialPoliceViewModel::class.java)) {
                return SocialPoliceViewModel(appContext, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: " + modelClass.name)
        }
    }
}
