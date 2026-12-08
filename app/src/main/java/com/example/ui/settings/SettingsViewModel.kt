package com.example.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.LabelEntity
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.UserPreferences
import com.example.data.repository.NotesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
  private val preferencesRepository: PreferencesRepository,
  private val notesRepository: NotesRepository,
) : ViewModel() {

  val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = UserPreferences(),
    )

  val labels: StateFlow<List<LabelEntity>> = notesRepository.allLabels
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch {
      preferencesRepository.setLanguage(language)
    }
  }

  fun setThemeMode(themeMode: ThemeMode) {
    viewModelScope.launch {
      preferencesRepository.setThemeMode(themeMode)
    }
  }

  fun setGridLayout(isGrid: Boolean) {
    viewModelScope.launch {
      preferencesRepository.setGridLayout(isGrid)
    }
  }

  fun createLabel(name: String) {
    viewModelScope.launch {
      notesRepository.createLabel(name)
    }
  }

  fun deleteLabel(labelId: Long) {
    viewModelScope.launch {
      notesRepository.deleteLabel(labelId)
    }
  }

  class Factory(
    private val preferencesRepository: PreferencesRepository,
    private val notesRepository: NotesRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      SettingsViewModel(preferencesRepository, notesRepository) as T
  }
}
