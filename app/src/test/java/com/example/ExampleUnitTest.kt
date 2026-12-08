package com.example

import com.example.data.local.ChecklistItemEntity
import com.example.data.local.LabelEntity
import com.example.data.local.NoteEntity
import com.example.data.local.NoteWithDetails
import com.example.data.model.AppLanguage
import com.example.data.model.NoteColor
import com.example.data.model.NoteType
import com.example.data.model.ThemeMode
import com.example.ui.i18n.stringsFor
import com.example.ui.i18n.toPersianDigits
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun `bilingual strings and persian digits format correctly`() {
    val fa = stringsFor(AppLanguage.PERSIAN)
    val en = stringsFor(AppLanguage.ENGLISH)

    assertEquals("برگه", fa.appName)
    assertEquals("Bargeh", en.appName)
    assertEquals("۲ از ۵", fa.checklistProgressFormat(2, 5))
    assertEquals("2 of 5", en.checklistProgressFormat(2, 5))
    assertEquals("۱۲۳", toPersianDigits(123))
  }

  @Test
  fun `label display name and checklist sorting work for both languages`() {
    val label = LabelEntity(id = 1L, nameFa = "کار", nameEn = "Work", isDefault = true)
    assertEquals("کار", label.displayName(AppLanguage.PERSIAN))
    assertEquals("Work", label.displayName(AppLanguage.ENGLISH))

    val details = NoteWithDetails(
      note = NoteEntity(id = 10L, title = "Plan", content = "", noteType = NoteType.CHECKLIST),
      checklistItems = listOf(
        ChecklistItemEntity(id = 2L, noteId = 10L, text = "Second", sortOrder = 1),
        ChecklistItemEntity(id = 1L, noteId = 10L, text = "First", sortOrder = 0),
      ),
      labels = listOf(label),
    )

    assertEquals(listOf("First", "Second"), details.sortedChecklistItems.map { it.text })
    assertEquals(NoteColor.MINT, NoteColor.fromKey("mint"))
    assertEquals(NoteColor.NEUTRAL, NoteColor.fromKey("unknown"))
    assertEquals(ThemeMode.DARK, ThemeMode.fromKey("dark"))
    assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
  }
}
