package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
  @Transaction
  @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC")
  fun observeAllNotesWithDetails(): Flow<List<NoteWithDetails>>

  @Transaction
  @Query("SELECT * FROM notes WHERE id = :noteId")
  suspend fun getNoteWithDetails(noteId: Long): NoteWithDetails?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertNote(note: NoteEntity): Long

  @Update
  suspend fun updateNote(note: NoteEntity)

  @Query("DELETE FROM notes WHERE id = :noteId")
  suspend fun deleteNoteById(noteId: Long)

  @Query("DELETE FROM checklist_items WHERE noteId = :noteId")
  suspend fun deleteChecklistItemsForNote(noteId: Long)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertChecklistItems(items: List<ChecklistItemEntity>)

  @Query("UPDATE checklist_items SET isChecked = :isChecked WHERE id = :itemId")
  suspend fun updateChecklistItemChecked(itemId: Long, isChecked: Boolean)

  @Query("SELECT * FROM labels ORDER BY isDefault DESC, id ASC")
  fun observeAllLabels(): Flow<List<LabelEntity>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertLabel(label: LabelEntity): Long

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertLabels(labels: List<LabelEntity>)

  @Query("SELECT COUNT(*) FROM labels")
  suspend fun getLabelCount(): Int

  @Query("DELETE FROM labels WHERE id = :labelId")
  suspend fun deleteLabelById(labelId: Long)

  @Query("DELETE FROM note_label_cross_ref WHERE noteId = :noteId")
  suspend fun clearLabelsForNote(noteId: Long)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertNoteLabelRefs(refs: List<NoteLabelCrossRef>)
}
