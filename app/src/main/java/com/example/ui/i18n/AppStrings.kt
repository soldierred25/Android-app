package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AppLanguage
import com.example.data.model.NoteColor
import com.example.data.model.ThemeMode

data class AppStrings(
  val appName: String,
  val searchHint: String,
  val allNotesChip: String,
  val pinnedSectionTitle: String,
  val otherNotesSectionTitle: String,
  val emptyTitle: String,
  val emptySubtitle: String,
  val emptySearchTitle: String,
  val emptySearchSubtitle: String,
  val newTextNote: String,
  val newChecklist: String,
  val createNoteMenu: String,
  val gridViewDescription: String,
  val listViewDescription: String,
  val settingsDescription: String,
  val backDescription: String,
  val noteTitlePlaceholder: String,
  val noteBodyPlaceholder: String,
  val addChecklistItemPlaceholder: String,
  val addItemButton: String,
  val convertToChecklist: String,
  val convertToText: String,
  val pinNote: String,
  val unpinNote: String,
  val deleteNote: String,
  val noteDeletedMessage: String,
  val undoAction: String,
  val pickColorTitle: String,
  val labelsTitle: String,
  val manageLabelsDescription: String,
  val newLabelPlaceholder: String,
  val addLabelButton: String,
  val doneButton: String,
  val cancelButton: String,
  val settingsTitle: String,
  val languageSectionTitle: String,
  val languageSubtitle: String,
  val persianLabel: String,
  val englishLabel: String,
  val appearanceSectionTitle: String,
  val themeSystem: String,
  val themeLight: String,
  val themeDark: String,
  val layoutSectionTitle: String,
  val layoutGrid: String,
  val layoutList: String,
  val customLabelsSectionTitle: String,
  val noCustomLabelsHint: String,
  val deleteLabelDescription: String,
  val checklistProgressFormat: (done: Int, total: Int) -> String,
  val noteCountLabel: (count: Int) -> String,
  val untitledNote: String,
  val emptyChecklistSnippet: String,
  val colorName: (NoteColor) -> String,
  val themeName: (ThemeMode) -> String,
)

val PersianStrings = AppStrings(
  appName = "برگه",
  searchHint = "جستجو در یادداشت‌ها و برچسب‌ها...",
  allNotesChip = "همه",
  pinnedSectionTitle = "سنجاق‌شده‌ها",
  otherNotesSectionTitle = "سایر یادداشت‌ها",
  emptyTitle = "هنوز یادداشتی ندارید",
  emptySubtitle = "اولین یادداشت یا چک‌لیست روزانه خود را با دکمه + بسازید.",
  emptySearchTitle = "موردی پیدا نشد",
  emptySearchSubtitle = "عبارت جستجو یا برچسب انتخاب‌شده را تغییر دهید.",
  newTextNote = "یادداشت متنی",
  newChecklist = "چک‌لیست روزانه",
  createNoteMenu = "افزودن یادداشت جدید",
  gridViewDescription = "نمایش شبکه‌ای",
  listViewDescription = "نمایش لیستی",
  settingsDescription = "تنظیمات",
  backDescription = "بازگشت",
  noteTitlePlaceholder = "عنوان یادداشت...",
  noteBodyPlaceholder = "اینجا بنویسید...",
  addChecklistItemPlaceholder = "مورد جدید...",
  addItemButton = "افزودن مورد",
  convertToChecklist = "تبدیل به چک‌لیست",
  convertToText = "تبدیل به متن ساده",
  pinNote = "سنجاق کردن",
  unpinNote = "برداشتن سنجاق",
  deleteNote = "حذف یادداشت",
  noteDeletedMessage = "یادداشت حذف شد",
  undoAction = "بازگردانی",
  pickColorTitle = "رنگ پس‌زمینه کارت",
  labelsTitle = "برچسب‌ها",
  manageLabelsDescription = "انتخاب یا ساخت برچسب",
  newLabelPlaceholder = "نام برچسب جدید...",
  addLabelButton = "افزودن",
  doneButton = "تایید",
  cancelButton = "لغو",
  settingsTitle = "تنظیمات",
  languageSectionTitle = "زبان برنامه",
  languageSubtitle = "تغییر آنی زبان و چیدمان راست‌به‌چپ یا چپ‌به‌چپ",
  persianLabel = "فارسی",
  englishLabel = "English (انگلیسی)",
  appearanceSectionTitle = "تم ظاهری",
  themeSystem = "همگام با سیستم",
  themeLight = "روشن",
  themeDark = "تیره",
  layoutSectionTitle = "نمای پیش‌فرض",
  layoutGrid = "کارت‌های شبکه‌ای",
  layoutList = "فهرست تکی",
  customLabelsSectionTitle = "مدیریت برچسب‌ها",
  noCustomLabelsHint = "هنوز برچسب جدیدی اضافه نکرده‌اید.",
  deleteLabelDescription = "حذف برچسب",
  checklistProgressFormat = { done, total -> "${toPersianDigits(done)} از ${toPersianDigits(total)}" },
  noteCountLabel = { count -> "${toPersianDigits(count)} یادداشت" },
  untitledNote = "بدون عنوان",
  emptyChecklistSnippet = "چک‌لیست خالی",
  colorName = { color ->
    when (color) {
      NoteColor.NEUTRAL -> "خنثی"
      NoteColor.MINT -> "نعنایی"
      NoteColor.AMBER -> "کهربایی"
      NoteColor.SKY -> "آسمانی"
      NoteColor.LAVENDER -> "یاسی"
      NoteColor.CORAL -> "مرجانی"
    }
  },
  themeName = { mode ->
    when (mode) {
      ThemeMode.SYSTEM -> "همگام با سیستم"
      ThemeMode.LIGHT -> "روشن"
      ThemeMode.DARK -> "تیره"
    }
  },
)

val EnglishStrings = AppStrings(
  appName = "Bargeh",
  searchHint = "Search notes and labels...",
  allNotesChip = "All",
  pinnedSectionTitle = "Pinned",
  otherNotesSectionTitle = "Notes",
  emptyTitle = "No notes yet",
  emptySubtitle = "Tap + to jot down a quick note or create a daily checklist.",
  emptySearchTitle = "No matching notes",
  emptySearchSubtitle = "Try a different search phrase or clear the active label filter.",
  newTextNote = "Text Note",
  newChecklist = "Checklist",
  createNoteMenu = "Create new note",
  gridViewDescription = "Grid layout",
  listViewDescription = "List layout",
  settingsDescription = "Settings",
  backDescription = "Back",
  noteTitlePlaceholder = "Title...",
  noteBodyPlaceholder = "Start writing...",
  addChecklistItemPlaceholder = "New task...",
  addItemButton = "Add item",
  convertToChecklist = "Convert to checklist",
  convertToText = "Convert to text note",
  pinNote = "Pin note",
  unpinNote = "Unpin note",
  deleteNote = "Delete note",
  noteDeletedMessage = "Note deleted",
  undoAction = "Undo",
  pickColorTitle = "Card color",
  labelsTitle = "Labels",
  manageLabelsDescription = "Choose or create labels",
  newLabelPlaceholder = "New label name...",
  addLabelButton = "Add",
  doneButton = "Done",
  cancelButton = "Cancel",
  settingsTitle = "Settings",
  languageSectionTitle = "App Language",
  languageSubtitle = "Instantly switches labels and RTL / LTR direction",
  persianLabel = "فارسی (Persian)",
  englishLabel = "English",
  appearanceSectionTitle = "Appearance",
  themeSystem = "System",
  themeLight = "Light",
  themeDark = "Dark",
  layoutSectionTitle = "Default View",
  layoutGrid = "Grid Cards",
  layoutList = "Single List",
  customLabelsSectionTitle = "Manage Labels",
  noCustomLabelsHint = "No labels available yet.",
  deleteLabelDescription = "Delete label",
  checklistProgressFormat = { done, total -> "$done of $total" },
  noteCountLabel = { count -> if (count == 1) "1 note" else "$count notes" },
  untitledNote = "Untitled",
  emptyChecklistSnippet = "Empty checklist",
  colorName = { color ->
    when (color) {
      NoteColor.NEUTRAL -> "Neutral"
      NoteColor.MINT -> "Mint"
      NoteColor.AMBER -> "Amber"
      NoteColor.SKY -> "Sky"
      NoteColor.LAVENDER -> "Lavender"
      NoteColor.CORAL -> "Coral"
    }
  },
  themeName = { mode ->
    when (mode) {
      ThemeMode.SYSTEM -> "System"
      ThemeMode.LIGHT -> "Light"
      ThemeMode.DARK -> "Dark"
    }
  },
)

fun stringsFor(language: AppLanguage): AppStrings =
  if (language == AppLanguage.PERSIAN) PersianStrings else EnglishStrings

fun toPersianDigits(number: Int): String {
  val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
  return number.toString().map { ch ->
    if (ch in '0'..'9') persianDigits[ch - '0'] else ch
  }.joinToString("")
}

val LocalAppStrings = staticCompositionLocalOf { PersianStrings }
