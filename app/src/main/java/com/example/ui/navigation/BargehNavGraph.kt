package com.example.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.AppContainer
import com.example.data.model.AppLanguage
import com.example.data.model.NoteType
import com.example.ui.editor.EditorScreen
import com.example.ui.editor.EditorViewModel
import com.example.ui.home.HomeScreen
import com.example.ui.home.HomeViewModel
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.settings.SettingsScreen
import com.example.ui.settings.SettingsViewModel
import kotlinx.coroutines.launch

object BargehRoutes {
  const val HOME = "home"
  const val SETTINGS = "settings"
  const val EDITOR = "editor?noteId={noteId}&noteType={noteType}"

  fun editor(noteId: Long = -1L, noteType: NoteType = NoteType.TEXT): String =
    "editor?noteId=$noteId&noteType=${noteType.name}"
}

@Composable
fun BargehNavGraph(
  appContainer: AppContainer,
  currentLanguage: AppLanguage,
) {
  val navController = rememberNavController()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val strings = LocalAppStrings.current

  val homeViewModel: HomeViewModel = viewModel(
    factory = HomeViewModel.Factory(
      notesRepository = appContainer.notesRepository,
      preferencesRepository = appContainer.preferencesRepository,
    )
  )

  NavHost(
    navController = navController,
    startDestination = BargehRoutes.HOME,
    enterTransition = {
      slideIntoContainer(
        AnimatedContentTransitionScope.SlideDirection.Start,
        animationSpec = tween(240),
      ) + fadeIn(animationSpec = tween(200))
    },
    exitTransition = {
      fadeOut(animationSpec = tween(180))
    },
    popEnterTransition = {
      fadeIn(animationSpec = tween(200))
    },
    popExitTransition = {
      slideOutOfContainer(
        AnimatedContentTransitionScope.SlideDirection.End,
        animationSpec = tween(240),
      ) + fadeOut(animationSpec = tween(180))
    },
  ) {
    composable(route = BargehRoutes.HOME) {
      val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
      HomeScreen(
        uiState = homeState,
        onSearchQueryChange = homeViewModel::onSearchQueryChange,
        onSelectLabel = homeViewModel::onSelectLabel,
        onToggleLayout = homeViewModel::onToggleLayout,
        onTogglePin = { details -> homeViewModel.onTogglePin(details.note) },
        onToggleChecklistItem = homeViewModel::onToggleChecklistItem,
        onOpenNote = { noteId ->
          navController.navigate(BargehRoutes.editor(noteId = noteId))
        },
        onCreateNewNote = { noteType ->
          navController.navigate(BargehRoutes.editor(noteId = -1L, noteType = noteType))
        },
        onOpenSettings = {
          navController.navigate(BargehRoutes.SETTINGS)
        },
        onUndoDelete = homeViewModel::onUndoDelete,
        snackbarHostState = snackbarHostState,
      )
    }

    composable(
      route = BargehRoutes.EDITOR,
      arguments = listOf(
        navArgument("noteId") {
          type = NavType.LongType
          defaultValue = -1L
        },
        navArgument("noteType") {
          type = NavType.StringType
          defaultValue = NoteType.TEXT.name
        },
      ),
    ) { backStackEntry ->
      val noteIdArg = backStackEntry.arguments?.getLong("noteId") ?: -1L
      val noteTypeName = backStackEntry.arguments?.getString("noteType") ?: NoteType.TEXT.name
      val initialType = runCatching { NoteType.valueOf(noteTypeName) }.getOrDefault(NoteType.TEXT)

      val editorViewModel: EditorViewModel = viewModel(
        key = "editor_${noteIdArg}_${initialType.name}",
        factory = EditorViewModel.Factory(
          noteId = noteIdArg.takeIf { it > 0L },
          noteType = initialType,
          notesRepository = appContainer.notesRepository,
        ),
      )
      val editorState by editorViewModel.uiState.collectAsStateWithLifecycle()
      var isExiting by remember { mutableStateOf(false) }

      EditorScreen(
        uiState = editorState,
        language = currentLanguage,
        onTitleChange = editorViewModel::onTitleChange,
        onContentChange = editorViewModel::onContentChange,
        onAddChecklistItem = editorViewModel::onAddChecklistItem,
        onChecklistItemTextChange = editorViewModel::onChecklistItemTextChange,
        onToggleChecklistItem = editorViewModel::onToggleChecklistItem,
        onRemoveChecklistItem = editorViewModel::onRemoveChecklistItem,
        onConvertNoteType = editorViewModel::onConvertNoteType,
        onSelectColor = editorViewModel::onSelectColor,
        onTogglePin = editorViewModel::onTogglePin,
        onToggleLabel = editorViewModel::onToggleLabel,
        onCreateAndSelectLabel = editorViewModel::onCreateAndSelectLabel,
        onSaveAndExit = {
          if (!isExiting) {
            isExiting = true
            editorViewModel.saveBeforeExit()
            navController.popBackStack()
          }
        },
        onDeleteAndExit = {
          if (!isExiting) {
            isExiting = true
            val deletedSnapshot = editorViewModel.deleteCurrentNote()
            navController.popBackStack()
            if (deletedSnapshot != null) {
              homeViewModel.rememberDeletedNote(deletedSnapshot)
              scope.launch {
                val result = snackbarHostState.showSnackbar(
                  message = strings.noteDeletedMessage,
                  actionLabel = strings.undoAction,
                  duration = SnackbarDuration.Short,
                )
                if (result == SnackbarResult.ActionPerformed) {
                  homeViewModel.onUndoDelete()
                }
              }
            }
          }
        },
      )
    }

    composable(route = BargehRoutes.SETTINGS) {
      val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(
          preferencesRepository = appContainer.preferencesRepository,
          notesRepository = appContainer.notesRepository,
        )
      )
      val prefs by settingsViewModel.preferences.collectAsStateWithLifecycle()
      val labels by settingsViewModel.labels.collectAsStateWithLifecycle()

      SettingsScreen(
        preferences = prefs,
        labels = labels,
        onSelectLanguage = settingsViewModel::setLanguage,
        onSelectThemeMode = settingsViewModel::setThemeMode,
        onSelectGridLayout = settingsViewModel::setGridLayout,
        onCreateLabel = settingsViewModel::createLabel,
        onDeleteLabel = settingsViewModel::deleteLabel,
        onNavigateBack = { navController.popBackStack() },
      )
    }
  }
}
