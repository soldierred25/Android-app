package com.example.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChecklistItemEntity
import com.example.data.local.LabelEntity
import com.example.data.model.NoteColor
import com.example.data.model.NoteType
import com.example.data.repository.NotesRepository
import java.util.UUID
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DraftChecklistItem(
  val localId: String = UUID.randomUUID().toString(),
  val text: String = "",
  val isChecked: Boolean = false,
)

data class EditorUiState(
  val noteId: Long? = null,
  val title: String = "",
  val content: String = "",
  val noteType: NoteType = NoteType.TEXT,
  val colorKey: String = NoteColor.NEUTRAL.key,
  val isPinned: Boolean = false,
  val checklistItems: List<DraftChecklistItem> = emptyList(),
  val selectedLabelIds: Set<Long> = emptySet(),
  val availableLabels: List<LabelEntity> = emptyList(),
  val createdAt: Long? = null,
  val updatedAt: Long = System.currentTimeMillis(),
  val isLoaded: Boolean = false,
)

class EditorViewModel(
  private val initialNoteId: Long?,
  private val initialNoteType: NoteType,
  private val notesRepository: NotesRepository,
) : ViewModel() {

  private data class DraftState(
    val noteId: Long? = null,
    val title: String = "",
    val content: String = "",
    val noteType: NoteType = NoteType.TEXT,
    val colorKey: String = NoteColor.NEUTRAL.key,
    val isPinned: Boolean = false,
    val checklistItems: List<DraftChecklistItem> = emptyList(),
    val selectedLabelIds: Set<Long> = emptySet(),
    val createdAt: Long? = null,
    val updatedAt: Long = System.currentTimeMillis(),
    val isLoaded: Boolean = false,
  )

  private val draft = MutableStateFlow(
    DraftState(
      noteType = initialNoteType,
      checklistItems = if (initialNoteType == NoteType.CHECKLIST) {
        listOf(DraftChecklistItem())
      } else {
        emptyList()
      },
    )
  )
  private var isDeleted = false

  val uiState: StateFlow<EditorUiState> = combine(
    draft,
    notesRepository.allLabels,
  ) { d, labels ->
    EditorUiState(
      noteId = d.noteId,
      title = d.title,
      content = d.content,
      noteType = d.noteType,
      colorKey = d.colorKey,
      isPinned = d.isPinned,
      checklistItems = d.checklistItems,
      selectedLabelIds = d.selectedLabelIds,
      availableLabels = labels,
      createdAt = d.createdAt,
      updatedAt = d.updatedAt,
      isLoaded = d.isLoaded,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = EditorUiState(),
  )

  init {
    viewModelScope.launch {
      notesRepository.ensureDefaultLabels()
      if (initialNoteId != null && initialNoteId > 0L) {
        val loaded = notesRepository.getNoteById(initialNoteId)
        if (loaded != null) {
          draft.value = DraftState(
            noteId = loaded.note.id,
            title = loaded.note.title,
            content = loaded.note.content,
            noteType = loaded.note.noteType,
            colorKey = loaded.note.colorKey,
            isPinned = loaded.note.isPinned,
            checklistItems = loaded.sortedChecklistItems.map {
              DraftChecklistItem(text = it.text, isChecked = it.isChecked)
            }.ifEmpty {
              if (loaded.note.noteType == NoteType.CHECKLIST) listOf(DraftChecklistItem()) else emptyList()
            },
            selectedLabelIds = loaded.labels.map { it.id }.toSet(),
            createdAt = loaded.note.createdAt,
            updatedAt = loaded.note.updatedAt,
            isLoaded = true,
          )
          return@launch
        }
      }
      draft.update { it.copy(isLoaded = true) }
    }
  }

  fun onTitleChange(newTitle: String) {
    draft.update { it.copy(title = newTitle) }
  }

  fun onContentChange(newContent: String) {
    draft.update { it.copy(content = newContent) }
  }

  fun onAddChecklistItem() {
    draft.update {
      it.copy(checklistItems = it.checklistItems + DraftChecklistItem())
    }
  }

  fun onChecklistItemTextChange(localId: String, text: String) {
    draft.update { state ->
      state.copy(
        checklistItems = state.checklistItems.map { item ->
          if (item.localId == localId) item.copy(text = text) else item
        }
      )
    }
  }

  fun onToggleChecklistItem(localId: String) {
    draft.update { state ->
      state.copy(
        checklistItems = state.checklistItems.map { item ->
          if (item.localId == localId) item.copy(isChecked = !item.isChecked) else item
        }
      )
    }
  }

  fun onRemoveChecklistItem(localId: String) {
    draft.update { state ->
      val remaining = state.checklistItems.filterNot { it.localId == localId }
      state.copy(
        checklistItems = remaining.ifEmpty { listOf(DraftChecklistItem()) }
      )
    }
  }

  fun onConvertNoteType() {
    draft.update { state ->
      if (state.noteType == NoteType.TEXT) {
        val items = state.content
          .lines()
          .map { it.trim() }
          .filter { it.isNotEmpty() }
          .map { DraftChecklistItem(text = it) }
          .ifEmpty { listOf(DraftChecklistItem()) }
        state.copy(noteType = NoteType.CHECKLIST, checklistItems = items)
      } else {
        val text = state.checklistItems
          .map { it.text.trim() }
          .filter { it.isNotEmpty() }
          .joinToString("\n")
        state.copy(noteType = NoteType.TEXT, content = text)
      }
    }
  }

  fun onSelectColor(colorKey: String) {
    draft.update { it.copy(colorKey = colorKey) }
  }

  fun onTogglePin() {
    draft.update { it.copy(isPinned = !it.isPinned) }
  }

  fun onToggleLabel(labelId: Long) {
    draft.update { state ->
      val updated = if (labelId in state.selectedLabelIds) {
        state.selectedLabelIds - labelId
      } else {
        state.selectedLabelIds + labelId
      }
      state.copy(selectedLabelIds = updated)
    }
  }

  fun onCreateAndSelectLabel(name: String) {
    val clean = name.trim()
    if (clean.isEmpty()) return
    viewModelScope.launch {
      val newId = notesRepository.createLabel(clean)
      if (newId > 0L) {
        draft.update { it.copy(selectedLabelIds = it.selectedLabelIds + newId) }
      }
    }
  }

  suspend fun saveBeforeExit() {
    if (isDeleted) return
    val state = draft.value
    val hasChecklistContent = state.noteType == NoteType.CHECKLIST &&
      state.checklistItems.any { it.text.isNotBlank() }
    val hasTextContent = state.noteType == NoteType.TEXT && state.content.isNotBlank()
    val hasContent = state.title.isNotBlank() || hasChecklistContent || hasTextContent

    if (!hasContent && (state.noteId == null || state.noteId <= 0L)) {
      return
    }

    withContext(NonCancellable) {
      if (!hasContent && state.noteId != null && state.noteId > 0L) {
        notesRepository.deleteNote(state.noteId)
      } else {
        val savedId = notesRepository.saveNote(
          existingNoteId = state.noteId,
          title = state.title,
          content = state.content,
          noteType = state.noteType,
          colorKey = state.colorKey,
          isPinned = state.isPinned,
          checklistItems = state.checklistItems.mapIndexed { index, item ->
            ChecklistItemEntity(
              text = item.text,
              isChecked = item.isChecked,
              sortOrder = index,
            )
          },
          labelIds = state.selectedLabelIds,
          createdAt = state.createdAt,
        )
        draft.update { it.copy(noteId = savedId) }
      }
    }
  }

  suspend fun deleteCurrentNote(): com.example.data.local.NoteWithDetails? {
    isDeleted = true
    val id = draft.value.noteId
    if (id != null && id > 0L) {
      return withContext(NonCancellable) {
        val snapshot = notesRepository.getNoteById(id)
        notesRepository.deleteNote(id)
        snapshot
      }
    }
    return null
  }

  class Factory(
    private val noteId: Long?,
    private val noteType: NoteType,
    private val notesRepository: NotesRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      EditorViewModel(noteId, noteType, notesRepository) as T
  }
}
