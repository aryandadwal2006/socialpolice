package com.aryandadwal.socialpolice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.aryandadwal.socialpolice.data.SettingsRepository
import com.aryandadwal.socialpolice.ui.SocialPoliceApp
import com.aryandadwal.socialpolice.ui.theme.SocialPoliceTheme

class MainActivity : ComponentActivity() {
    private val settingsRepository by lazy { SettingsRepository(applicationContext) }

    private val socialPoliceViewModel: SocialPoliceViewModel by viewModels {
        SocialPoliceViewModel.Factory(settingsRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SocialPoliceTheme {
                SocialPoliceApp(viewModel = socialPoliceViewModel)
            }
        }
    }
}

class SocialPoliceViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings = settingsRepository.settings

    fun selectPreset(preset: com.aryandadwal.socialpolice.data.ModePreset) {
        settingsRepository.selectPresetInBackground(viewModelScope, preset)
    }

    fun setFilter(control: com.aryandadwal.socialpolice.data.FilterControl, enabled: Boolean) {
        settingsRepository.setFilterInBackground(viewModelScope, control, enabled)
    }

    class Factory(
        private val repository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>,
            extras: CreationExtras
        ): T {
            if (modelClass.isAssignableFrom(SocialPoliceViewModel::class.java)) {
                return SocialPoliceViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
