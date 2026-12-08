package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.BargehDatabase
import com.example.data.local.ChecklistItemEntity
import com.example.data.local.LabelEntity
import com.example.data.local.NoteEntity
import com.example.data.local.NoteLabelCrossRef
import com.example.data.local.NoteWithDetails
import com.example.data.model.NoteType
import kotlinx.coroutines.flow.Flow

class NotesRepository(
  private val database: BargehDatabase,
) {
  private val noteDao = database.noteDao()

  val allNotes: Flow<List<NoteWithDetails>> = noteDao.observeAllNotesWithDetails()
  val allLabels: Flow<List<LabelEntity>> = noteDao.observeAllLabels()

  suspend fun ensureDefaultLabels() {
    if (noteDao.getLabelCount() == 0) {
      noteDao.insertLabels(
        listOf(
          LabelEntity(nameFa = "شخصی", nameEn = "Personal", isDefault = true),
          LabelEntity(nameFa = "کار", nameEn = "Work", isDefault = true),
          LabelEntity(nameFa = "خرید", nameEn = "Shopping", isDefault = true),
          LabelEntity(nameFa = "ایده‌ها", nameEn = "Ideas", isDefault = true),
        )
      )
    }
  }

  suspend fun getNoteById(noteId: Long): NoteWithDetails? = noteDao.getNoteWithDetails(noteId)

  suspend fun saveNote(
    existingNoteId: Long?,
    title: String,
    content: String,
    noteType: NoteType,
    colorKey: String,
    isPinned: Boolean,
    checklistItems: List<ChecklistItemEntity>,
    labelIds: Set<Long>,
    createdAt: Long? = null,
  ): Long = database.withTransaction {
    val now = System.currentTimeMillis()
    val entity = NoteEntity(
      id = existingNoteId ?: 0L,
      title = title.trim(),
      content = content.trimEnd(),
      noteType = noteType,
      colorKey = colorKey,
      isPinned = isPinned,
      createdAt = createdAt ?: now,
      updatedAt = now,
    )
    val savedId = if (existingNoteId != null && existingNoteId > 0L) {
      noteDao.updateNote(entity)
      existingNoteId
    } else {
      noteDao.insertNote(entity)
    }

    noteDao.deleteChecklistItemsForNote(savedId)
    if (noteType == NoteType.CHECKLIST && checklistItems.isNotEmpty()) {
      val normalized = checklistItems
        .filter { it.text.isNotBlank() }
        .mapIndexed { index, item ->
          ChecklistItemEntity(
            id = 0L,
            noteId = savedId,
            text = item.text.trim(),
            isChecked = item.isChecked,
            sortOrder = index,
          )
        }
      if (normalized.isNotEmpty()) {
        noteDao.insertChecklistItems(normalized)
      }
    }

    noteDao.clearLabelsForNote(savedId)
    if (labelIds.isNotEmpty()) {
      noteDao.insertNoteLabelRefs(
        labelIds.map { labelId -> NoteLabelCrossRef(noteId = savedId, labelId = labelId) }
      )
    }

    savedId
  }

  suspend fun restoreDeletedNote(details: NoteWithDetails): Long = database.withTransaction {
    val savedId = noteDao.insertNote(details.note.copy(id = 0L))
    if (details.checklistItems.isNotEmpty()) {
      noteDao.insertChecklistItems(
        details.checklistItems.mapIndexed { index, item ->
          item.copy(id = 0L, noteId = savedId, sortOrder = index)
        }
      )
    }
    if (details.labels.isNotEmpty()) {
      noteDao.insertNoteLabelRefs(
        details.labels.map { label -> NoteLabelCrossRef(noteId = savedId, labelId = label.id) }
      )
    }
    savedId
  }

  suspend fun toggleChecklistItem(itemId: Long, isChecked: Boolean) {
    noteDao.updateChecklistItemChecked(itemId, isChecked)
  }

  suspend fun togglePin(note: NoteEntity) {
    noteDao.updateNote(note.copy(isPinned = !note.isPinned))
  }

  suspend fun deleteNote(noteId: Long) {
    noteDao.deleteNoteById(noteId)
  }

  suspend fun createLabel(name: String): Long {
    val clean = name.trim()
    if (clean.isEmpty()) return 0L
    return noteDao.insertLabel(
      LabelEntity(nameFa = clean, nameEn = clean, isDefault = false)
    )
  }

  suspend fun deleteLabel(labelId: Long) {
    noteDao.deleteLabelById(labelId)
  }
}
