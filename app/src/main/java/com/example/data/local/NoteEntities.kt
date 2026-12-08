package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.data.model.AppLanguage
import com.example.data.model.NoteType

@Entity(tableName = "notes")
data class NoteEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val content: String,
  val noteType: NoteType = NoteType.TEXT,
  val colorKey: String = "neutral",
  val isPinned: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "checklist_items",
  foreignKeys = [
    ForeignKey(
      entity = NoteEntity::class,
      parentColumns = ["id"],
      childColumns = ["noteId"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [Index(value = ["noteId"])],
)
data class ChecklistItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val noteId: Long = 0L,
  val text: String,
  val isChecked: Boolean = false,
  val sortOrder: Int = 0,
)

@Entity(tableName = "labels")
data class LabelEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val nameFa: String,
  val nameEn: String,
  val isDefault: Boolean = false,
) {
  fun displayName(language: AppLanguage): String =
    if (language == AppLanguage.PERSIAN) nameFa else nameEn
}

@Entity(
  tableName = "note_label_cross_ref",
  primaryKeys = ["noteId", "labelId"],
  foreignKeys = [
    ForeignKey(
      entity = NoteEntity::class,
      parentColumns = ["id"],
      childColumns = ["noteId"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = LabelEntity::class,
      parentColumns = ["id"],
      childColumns = ["labelId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [Index(value = ["noteId"]), Index(value = ["labelId"])],
)
data class NoteLabelCrossRef(
  val noteId: Long,
  val labelId: Long,
)

data class NoteWithDetails(
  @Embedded val note: NoteEntity,
  @Relation(
    parentColumn = "id",
    entityColumn = "noteId",
  )
  val checklistItems: List<ChecklistItemEntity> = emptyList(),
  @Relation(
    parentColumn = "id",
    entityColumn = "id",
    associateBy = Junction(
      value = NoteLabelCrossRef::class,
      parentColumn = "noteId",
      entityColumn = "labelId",
    ),
  )
  val labels: List<LabelEntity> = emptyList(),
) {
  val sortedChecklistItems: List<ChecklistItemEntity>
    get() = checklistItems.sortedBy { it.sortOrder }
}
