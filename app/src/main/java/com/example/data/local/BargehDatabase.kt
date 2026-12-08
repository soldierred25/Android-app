package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
  entities = [
    NoteEntity::class,
    ChecklistItemEntity::class,
    LabelEntity::class,
    NoteLabelCrossRef::class,
  ],
  version = 1,
  exportSchema = false,
)
@TypeConverters(RoomConverters::class)
abstract class BargehDatabase : RoomDatabase() {
  abstract fun noteDao(): NoteDao

  companion object {
    @Volatile
    private var INSTANCE: BargehDatabase? = null

    fun getInstance(context: Context): BargehDatabase =
      INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          BargehDatabase::class.java,
          "bargeh_notes.db",
        ).build().also { INSTANCE = it }
      }
  }
}
