package com.recipescaler.presentation.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipescaler.data.datastore.SettingsDataStore
import com.recipescaler.domain.model.UnitSystem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    val userPreferences = settingsDataStore.userPreferences

    fun setTheme(theme: Int) {
        viewModelScope.launch {
            settingsDataStore.setTheme(theme)
        }
    }

    fun setUnitSystem(system: UnitSystem) {
        viewModelScope.launch {
            settingsDataStore.setUnitSystem(system)
        }
    }
}