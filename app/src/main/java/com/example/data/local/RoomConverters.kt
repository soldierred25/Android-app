package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.NoteType

class RoomConverters {
  @TypeConverter
  fun fromNoteType(value: NoteType): String = value.name

  @TypeConverter
  fun toNoteType(value: String): NoteType =
    runCatching { NoteType.valueOf(value) }.getOrDefault(NoteType.TEXT)
}
