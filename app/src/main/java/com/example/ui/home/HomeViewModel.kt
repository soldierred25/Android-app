package com.example.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.LabelEntity
import com.example.data.local.NoteEntity
import com.example.data.local.NoteWithDetails
import com.example.data.model.AppLanguage
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.NotesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
  val pinnedNotes: List<NoteWithDetails> = emptyList(),
  val otherNotes: List<NoteWithDetails> = emptyList(),
  val totalNotesCount: Int = 0,
  val allLabels: List<LabelEntity> = emptyList(),
  val searchQuery: String = "",
  val selectedLabelId: Long? = null,
  val isGridLayout: Boolean = true,
  val language: AppLanguage = AppLanguage.PERSIAN,
  val isLoading: Boolean = true,
)

class HomeViewModel(
  private val notesRepository: NotesRepository,
  private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

  private val searchQuery = MutableStateFlow("")
  private val selectedLabelId = MutableStateFlow<Long?>(null)
  private var lastDeletedNote: NoteWithDetails? = null

  init {
    viewModelScope.launch {
      notesRepository.ensureDefaultLabels()
    }
  }

  val uiState: StateFlow<HomeUiState> = combine(
    notesRepository.allNotes,
    notesRepository.allLabels,
    preferencesRepository.preferencesFlow,
    searchQuery,
    selectedLabelId,
  ) { notes, labels, prefs, query, labelId ->
    val trimmedQuery = query.trim()
    val filtered = notes.filter { details ->
      val matchesLabel = labelId == null || details.labels.any { it.id == labelId }
      val matchesQuery = if (trimmedQuery.isEmpty()) {
        true
      } else {
        details.note.title.contains(trimmedQuery, ignoreCase = true) ||
          details.note.content.contains(trimmedQuery, ignoreCase = true) ||
          details.checklistItems.any { it.text.contains(trimmedQuery, ignoreCase = true) } ||
          details.labels.any {
            it.nameFa.contains(trimmedQuery, ignoreCase = true) ||
              it.nameEn.contains(trimmedQuery, ignoreCase = true)
          }
      }
      matchesLabel && matchesQuery
    }

    HomeUiState(
      pinnedNotes = filtered.filter { it.note.isPinned },
      otherNotes = filtered.filter { !it.note.isPinned },
      totalNotesCount = notes.size,
      allLabels = labels,
      searchQuery = query,
      selectedLabelId = labelId,
      isGridLayout = prefs.isGridLayout,
      language = prefs.language,
      isLoading = false,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = HomeUiState(),
  )

  fun onSearchQueryChange(query: String) {
    searchQuery.value = query
  }

  fun onSelectLabel(labelId: Long?) {
    selectedLabelId.value = if (selectedLabelId.value == labelId) null else labelId
  }

  fun onToggleLayout() {
    val current = uiState.value.isGridLayout
    viewModelScope.launch {
      preferencesRepository.setGridLayout(!current)
    }
  }

  fun onTogglePin(note: NoteEntity) {
    viewModelScope.launch {
      notesRepository.togglePin(note)
    }
  }

  fun onToggleChecklistItem(itemId: Long, isChecked: Boolean) {
    viewModelScope.launch {
      notesRepository.toggleChecklistItem(itemId, isChecked)
    }
  }

  fun onDeleteNote(details: NoteWithDetails) {
    lastDeletedNote = details
    viewModelScope.launch {
      notesRepository.deleteNote(details.note.id)
    }
  }

  fun rememberDeletedNote(details: NoteWithDetails) {
    lastDeletedNote = details
  }

  fun onUndoDelete() {
    val toRestore = lastDeletedNote ?: return
    lastDeletedNote = null
    viewModelScope.launch {
      notesRepository.restoreDeletedNote(toRestore)
    }
  }

  class Factory(
    private val notesRepository: NotesRepository,
    private val preferencesRepository: PreferencesRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      HomeViewModel(notesRepository, preferencesRepository) as T
  }
}
