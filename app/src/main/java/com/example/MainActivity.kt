package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.navigation.BargehNavGraph
import com.example.ui.theme.BargehTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val appContainer = (application as BargehApplication).container

    setContent {
      val prefs by appContainer.preferencesRepository.preferencesFlow
        .collectAsStateWithLifecycle(initialValue = UserPreferences())

      val darkTheme = when (prefs.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
      }

      DisposableEffect(darkTheme) {
        enableEdgeToEdge(
          statusBarStyle = if (darkTheme) {
            SystemBarStyle.dark(Color.Transparent.toArgb())
          } else {
            SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
          },
          navigationBarStyle = if (darkTheme) {
            SystemBarStyle.dark(Color.Transparent.toArgb())
          } else {
            SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
          },
        )
        onDispose {}
      }

      val layoutDirection = if (prefs.language == AppLanguage.PERSIAN) {
        LayoutDirection.Rtl
      } else {
        LayoutDirection.Ltr
      }
      val strings = stringsFor(prefs.language)

      CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAppStrings provides strings,
      ) {
        BargehTheme(darkTheme = darkTheme) {
          BargehNavGraph(
            appContainer = appContainer,
            currentLanguage = prefs.language,
          )
        }
      }
    }
  }
}
