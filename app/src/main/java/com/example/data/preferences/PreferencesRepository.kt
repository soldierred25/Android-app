package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "bargeh_preferences")

data class UserPreferences(
  val language: AppLanguage = AppLanguage.PERSIAN,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val isGridLayout: Boolean = true,
)

class PreferencesRepository(private val context: Context) {

  private object Keys {
    val LANGUAGE = stringPreferencesKey("app_language")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val IS_GRID_LAYOUT = booleanPreferencesKey("is_grid_layout")
  }

  val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
    UserPreferences(
      language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
      themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
      isGridLayout = prefs[Keys.IS_GRID_LAYOUT] ?: true,
    )
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { prefs ->
      prefs[Keys.LANGUAGE] = language.code
    }
  }

  suspend fun setThemeMode(themeMode: ThemeMode) {
    context.dataStore.edit { prefs ->
      prefs[Keys.THEME_MODE] = themeMode.key
    }
  }

  suspend fun setGridLayout(isGrid: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.IS_GRID_LAYOUT] = isGrid
    }
  }
}
