package com.aryandadwal.socialpolice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.aryandadwal.socialpolice.data.FilterControl
import com.aryandadwal.socialpolice.data.ModePreset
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
        private val repository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SocialPoliceViewModel::class.java)) {
                return SocialPoliceViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
