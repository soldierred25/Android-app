package com.example.data.model

enum class AppLanguage(val code: String) {
  PERSIAN("fa"),
  ENGLISH("en");

  companion object {
    fun fromCode(code: String?): AppLanguage =
      entries.firstOrNull { it.code == code } ?: PERSIAN
  }
}

enum class ThemeMode(val key: String) {
  SYSTEM("system"),
  LIGHT("light"),
  DARK("dark");

  companion object {
    fun fromKey(key: String?): ThemeMode =
      entries.firstOrNull { it.key == key } ?: SYSTEM
  }
}

enum class NoteType {
  TEXT,
  CHECKLIST,
}

enum class NoteColor(val key: String) {
  NEUTRAL("neutral"),
  MINT("mint"),
  AMBER("amber"),
  SKY("sky"),
  LAVENDER("lavender"),
  CORAL("coral");

  companion object {
    fun fromKey(key: String?): NoteColor =
      entries.firstOrNull { it.key == key } ?: NEUTRAL
  }
}
