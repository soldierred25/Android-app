package com.example.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.LabelEntity
import com.example.data.model.AppLanguage
import com.example.data.model.NoteColor
import com.example.data.model.NoteType
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.resolvePalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditorScreen(
  uiState: EditorUiState,
  language: AppLanguage,
  onTitleChange: (String) -> Unit,
  onContentChange: (String) -> Unit,
  onAddChecklistItem: () -> Unit,
  onChecklistItemTextChange: (String, String) -> Unit,
  onToggleChecklistItem: (String) -> Unit,
  onRemoveChecklistItem: (String) -> Unit,
  onConvertNoteType: () -> Unit,
  onSelectColor: (String) -> Unit,
  onTogglePin: () -> Unit,
  onToggleLabel: (Long) -> Unit,
  onCreateAndSelectLabel: (String) -> Unit,
  onSaveAndExit: suspend () -> Unit,
  onDeleteAndExit: suspend () -> Unit,
) {
  val strings = LocalAppStrings.current
  val darkTheme = LocalIsDarkTheme.current
  val palette = NoteColor.fromKey(uiState.colorKey).resolvePalette(darkTheme)
  val animatedBg by animateColorAsState(
    targetValue = palette.container,
    animationSpec = tween(durationMillis = 250),
    label = "editor_bg_color",
  )

  val scope = rememberCoroutineScope()
  var showLabelsSheet by remember { mutableStateOf(false) }

  val handleBack: () -> Unit = {
    scope.launch {
      onSaveAndExit()
    }
  }

  BackHandler(enabled = true) {
    handleBack()
  }

  Scaffold(
    containerColor = animatedBg,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = Color.Transparent,
          navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
          actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        navigationIcon = {
          IconButton(
            onClick = handleBack,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("editor_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = strings.backDescription,
            )
          }
        },
        title = {},
        actions = {
          IconButton(
            onClick = onConvertNoteType,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("editor_convert_type_button"),
          ) {
            Icon(
              imageVector = if (uiState.noteType == NoteType.TEXT) {
                Icons.Outlined.Checklist
              } else {
                Icons.Outlined.Description
              },
              contentDescription = if (uiState.noteType == NoteType.TEXT) {
                strings.convertToChecklist
              } else {
                strings.convertToText
              },
            )
          }
          IconButton(
            onClick = onTogglePin,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("editor_pin_button"),
          ) {
            Icon(
              imageVector = if (uiState.isPinned) {
                Icons.Filled.PushPin
              } else {
                Icons.Outlined.PushPin
              },
              contentDescription = if (uiState.isPinned) strings.unpinNote else strings.pinNote,
              tint = if (uiState.isPinned) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
            )
          }
          IconButton(
            onClick = {
              scope.launch {
                onDeleteAndExit()
              }
            },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("editor_delete_button"),
          ) {
            Icon(
              imageVector = Icons.Default.DeleteOutline,
              contentDescription = strings.deleteNote,
            )
          }
        },
      )
    },
    bottomBar = {
      EditorBottomToolbar(
        selectedColorKey = uiState.colorKey,
        selectedLabelsCount = uiState.selectedLabelIds.size,
        onSelectColor = onSelectColor,
        onOpenLabels = { showLabelsSheet = true },
      )
    },
  ) { innerPadding ->
    Box(
      contentAlignment = Alignment.TopCenter,
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      LazyColumn(
        contentPadding = PaddingValues(
          start = 20.dp,
          end = 20.dp,
          top = 4.dp,
          bottom = 32.dp,
        ),
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 720.dp),
      ) {
        item(key = "title_field") {
          Box(modifier = Modifier.fillMaxWidth()) {
            if (uiState.title.isEmpty()) {
              Text(
                text = strings.noteTitlePlaceholder,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
              )
            }
            BasicTextField(
              value = uiState.title,
              onValueChange = onTitleChange,
              textStyle = MaterialTheme.typography.headlineMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
              ),
              cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("note_title_input"),
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
        }

        val activeLabels = uiState.availableLabels.filter { it.id in uiState.selectedLabelIds }
        if (activeLabels.isNotEmpty()) {
          item(key = "selected_labels_row") {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              activeLabels.forEach { label ->
                Surface(
                  color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showLabelsSheet = true },
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Label,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                      text = label.displayName(language),
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
            Spacer(modifier = Modifier.height(14.dp))
          }
        }

        if (uiState.noteType == NoteType.TEXT) {
          item(key = "body_field") {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(420.dp),
            ) {
              if (uiState.content.isEmpty()) {
                Text(
                  text = strings.noteBodyPlaceholder,
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                )
              }
              BasicTextField(
                value = uiState.content,
                onValueChange = onContentChange,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                  color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                  .fillMaxSize()
                  .testTag("note_body_input"),
              )
            }
          }
        } else {
          item(key = "checklist_progress") {
            val nonBlank = uiState.checklistItems.filter { it.text.isNotBlank() }
            val total = nonBlank.size
            val done = nonBlank.count { it.isChecked }
            if (total > 0) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(bottom = 12.dp),
              ) {
                LinearProgressIndicator(
                  progress = { done.toFloat() / total.toFloat() },
                  color = MaterialTheme.colorScheme.primary,
                  trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                  modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape),
                )
                Text(
                  text = strings.checklistProgressFormat(done, total),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          items(uiState.checklistItems, key = { it.localId }) { item ->
            ChecklistEditorRow(
              item = item,
              placeholder = strings.addChecklistItemPlaceholder,
              onToggle = { onToggleChecklistItem(item.localId) },
              onTextChange = { onChecklistItemTextChange(item.localId, it) },
              onRemove = { onRemoveChecklistItem(item.localId) },
              onNextItem = onAddChecklistItem,
            )
          }

          item(key = "add_checklist_item_row") {
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
              onClick = onAddChecklistItem,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("add_checklist_item_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(strings.addItemButton)
            }
          }
        }
      }
    }
  }

  if (showLabelsSheet) {
    LabelsBottomSheet(
      availableLabels = uiState.availableLabels,
      selectedLabelIds = uiState.selectedLabelIds,
      language = language,
      onToggleLabel = onToggleLabel,
      onCreateLabel = onCreateAndSelectLabel,
      onDismiss = { showLabelsSheet = false },
    )
  }
}

@Composable
private fun ChecklistEditorRow(
  item: DraftChecklistItem,
  placeholder: String,
  onToggle: () -> Unit,
  onTextChange: (String) -> Unit,
  onRemove: () -> Unit,
  onNextItem: () -> Unit,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 3.dp),
  ) {
    Checkbox(
      checked = item.isChecked,
      onCheckedChange = { onToggle() },
      modifier = Modifier.testTag("checklist_checkbox_${item.localId}"),
    )
    Box(
      contentAlignment = Alignment.CenterStart,
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 4.dp),
    ) {
      if (item.text.isEmpty()) {
        Text(
          text = placeholder,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
      }
      BasicTextField(
        value = item.text,
        onValueChange = onTextChange,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
          color = if (item.isChecked) {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
          } else {
            MaterialTheme.colorScheme.onSurface
          },
          textDecoration = if (item.isChecked) TextDecoration.LineThrough else null,
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { onNextItem() }),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("checklist_input_${item.localId}"),
      )
    }
    IconButton(
      onClick = onRemove,
      modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
      Icon(
        imageVector = Icons.Default.Close,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun EditorBottomToolbar(
  selectedColorKey: String,
  selectedLabelsCount: Int,
  onSelectColor: (String) -> Unit,
  onOpenLabels: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val darkTheme = LocalIsDarkTheme.current

  Surface(
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
    tonalElevation = 2.dp,
    modifier = Modifier
      .fillMaxWidth()
      .imePadding()
      .navigationBarsPadding(),
  ) {
    Column {
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp),
      ) {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          items(NoteColor.entries, key = { it.key }) { color ->
            val palette = color.resolvePalette(darkTheme)
            val isSelected = color.key == selectedColorKey
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(34.dp)
                .clip(CircleShape)
                .background(palette.swatch)
                .border(
                  width = if (isSelected) 2.5.dp else 1.dp,
                  color = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.outline
                  },
                  shape = CircleShape,
                )
                .clickable { onSelectColor(color.key) }
                .testTag("color_swatch_${color.key}"),
            ) {
              if (isSelected) {
                Icon(
                  imageVector = Icons.Default.Check,
                  contentDescription = strings.colorName(color),
                  tint = if (darkTheme) Color.White else Color(0xFF181A20),
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
          color = if (selectedLabelsCount > 0) {
            MaterialTheme.colorScheme.primaryContainer
          } else {
            MaterialTheme.colorScheme.surfaceVariant
          },
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
          modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenLabels)
            .testTag("editor_label_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Label,
              contentDescription = strings.manageLabelsDescription,
              tint = if (selectedLabelsCount > 0) {
                MaterialTheme.colorScheme.onPrimaryContainer
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = strings.labelsTitle,
              style = MaterialTheme.typography.labelLarge,
              color = if (selectedLabelsCount > 0) {
                MaterialTheme.colorScheme.onPrimaryContainer
              } else {
                MaterialTheme.colorScheme.onSurface
              },
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun LabelsBottomSheet(
  availableLabels: List<LabelEntity>,
  selectedLabelIds: Set<Long>,
  language: AppLanguage,
  onToggleLabel: (Long) -> Unit,
  onCreateLabel: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val strings = LocalAppStrings.current
  var newLabelText by remember { mutableStateOf("") }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    ) {
      Text(
        text = strings.labelsTitle,
        style = MaterialTheme.typography.titleLarge,
      )
      Spacer(modifier = Modifier.height(14.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        OutlinedTextField(
          value = newLabelText,
          onValueChange = { newLabelText = it },
          placeholder = { Text(strings.newLabelPlaceholder) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("new_label_input"),
        )
        Button(
          onClick = {
            if (newLabelText.isNotBlank()) {
              onCreateLabel(newLabelText)
              newLabelText = ""
            }
          },
          enabled = newLabelText.isNotBlank(),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .height(54.dp)
            .testTag("create_label_button"),
        ) {
          Text(strings.addLabelButton)
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        availableLabels.forEach { label ->
          val selected = label.id in selectedLabelIds
          FilterChip(
            selected = selected,
            onClick = { onToggleLabel(label.id) },
            leadingIcon = if (selected) {
              {
                Icon(
                  imageVector = Icons.Default.Check,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              }
            } else null,
            label = { Text(label.displayName(language)) },
            modifier = Modifier.testTag("sheet_label_${label.id}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))
      Row(
        horizontalArrangement = Arrangement.End,
        modifier = Modifier.fillMaxWidth(),
      ) {
        TextButton(onClick = onDismiss) {
          Text(strings.doneButton)
        }
      }
    }
  }
}
