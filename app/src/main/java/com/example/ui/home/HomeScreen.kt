package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.NoteWithDetails
import com.example.data.model.AppLanguage
import com.example.data.model.NoteColor
import com.example.data.model.NoteType
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.toPersianDigits
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.resolvePalette
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
  uiState: HomeUiState,
  onSearchQueryChange: (String) -> Unit,
  onSelectLabel: (Long?) -> Unit,
  onToggleLayout: () -> Unit,
  onTogglePin: (NoteWithDetails) -> Unit,
  onToggleChecklistItem: (Long, Boolean) -> Unit,
  onOpenNote: (Long) -> Unit,
  onCreateNewNote: (NoteType) -> Unit,
  onOpenSettings: () -> Unit,
  onUndoDelete: () -> Unit,
  snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
  val strings = LocalAppStrings.current
  var isFabExpanded by remember { mutableStateOf(false) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.navigationBarsPadding(),
      )
    },
    floatingActionButton = {
      Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
          .navigationBarsPadding()
          .padding(bottom = 4.dp),
      ) {
        AnimatedVisibility(
          visible = isFabExpanded,
          enter = fadeIn() + scaleIn(initialScale = 0.85f),
          exit = fadeOut() + scaleOut(targetScale = 0.85f),
        ) {
          Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            FabMenuPill(
              label = strings.newChecklist,
              icon = {
                Icon(
                  imageVector = Icons.Outlined.Checklist,
                  contentDescription = strings.newChecklist,
                )
              },
              testTag = "fab_new_checklist",
              onClick = {
                isFabExpanded = false
                onCreateNewNote(NoteType.CHECKLIST)
              },
            )
            FabMenuPill(
              label = strings.newTextNote,
              icon = {
                Icon(
                  imageVector = Icons.Outlined.Description,
                  contentDescription = strings.newTextNote,
                )
              },
              testTag = "fab_new_text_note",
              onClick = {
                isFabExpanded = false
                onCreateNewNote(NoteType.TEXT)
              },
            )
          }
        }

        FloatingActionButton(
          onClick = { isFabExpanded = !isFabExpanded },
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
          shape = RoundedCornerShape(18.dp),
          elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
          modifier = Modifier.testTag("fab_create_note"),
        ) {
          Icon(
            imageVector = if (isFabExpanded) Icons.Default.Close else Icons.Default.Add,
            contentDescription = strings.createNoteMenu,
          )
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .statusBarsPadding(),
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
      ) {
        HomeTopHeader(
          appName = strings.appName,
          totalCountLabel = strings.noteCountLabel(uiState.totalNotesCount),
          isGridLayout = uiState.isGridLayout,
          onToggleLayout = onToggleLayout,
          onOpenSettings = onOpenSettings,
        )

        SearchBarPill(
          query = uiState.searchQuery,
          placeholder = strings.searchHint,
          onQueryChange = onSearchQueryChange,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (uiState.allLabels.isNotEmpty()) {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            item(key = "all_chip") {
              FilterChip(
                selected = uiState.selectedLabelId == null,
                onClick = { onSelectLabel(null) },
                label = { Text(strings.allNotesChip) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                modifier = Modifier.testTag("filter_chip_all"),
              )
            }
            items(uiState.allLabels, key = { it.id }) { label ->
              FilterChip(
                selected = uiState.selectedLabelId == label.id,
                onClick = { onSelectLabel(label.id) },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Outlined.Label,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
                label = { Text(label.displayName(uiState.language)) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                modifier = Modifier.testTag("filter_chip_${label.id}"),
              )
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
        }

        val hasNotes = uiState.pinnedNotes.isNotEmpty() || uiState.otherNotes.isNotEmpty()
        if (!uiState.isLoading && !hasNotes) {
          val isFiltered = uiState.searchQuery.isNotBlank() || uiState.selectedLabelId != null
          EmptyNotesState(
            isFiltered = isFiltered,
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 24.dp),
          )
        } else {
          BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val columnCount = when {
              !uiState.isGridLayout -> 1
              maxWidth >= 720.dp -> 3
              else -> 2
            }

            LazyVerticalStaggeredGrid(
              columns = StaggeredGridCells.Fixed(columnCount),
              contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 104.dp,
              ),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalItemSpacing = 12.dp,
              modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            ) {
              if (uiState.pinnedNotes.isNotEmpty()) {
                item(span = StaggeredGridItemSpan.FullLine, key = "pinned_header") {
                  SectionHeader(title = strings.pinnedSectionTitle)
                }
                items(uiState.pinnedNotes, key = { "pinned_${it.note.id}" }) { details ->
                  NoteCard(
                    details = details,
                    language = uiState.language,
                    onClick = { onOpenNote(details.note.id) },
                    onTogglePin = { onTogglePin(details) },
                    onToggleChecklistItem = onToggleChecklistItem,
                  )
                }
              }

              if (uiState.otherNotes.isNotEmpty()) {
                if (uiState.pinnedNotes.isNotEmpty()) {
                  item(span = StaggeredGridItemSpan.FullLine, key = "other_header") {
                    SectionHeader(
                      title = strings.otherNotesSectionTitle,
                      modifier = Modifier.padding(top = 8.dp),
                    )
                  }
                }
                items(uiState.otherNotes, key = { "note_${it.note.id}" }) { details ->
                  NoteCard(
                    details = details,
                    language = uiState.language,
                    onClick = { onOpenNote(details.note.id) },
                    onTogglePin = { onTogglePin(details) },
                    onToggleChecklistItem = onToggleChecklistItem,
                  )
                }
              }
            }
          }
        }
      }

      if (isFabExpanded) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.22f))
            .clickable { isFabExpanded = false },
        )
      }
    }
  }
}

@Composable
private fun HomeTopHeader(
  appName: String,
  totalCountLabel: String,
  isGridLayout: Boolean,
  onToggleLayout: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val strings = LocalAppStrings.current
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 10.dp),
  ) {
    Surface(
      color = MaterialTheme.colorScheme.primaryContainer,
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.size(40.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Default.EditNote,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(22.dp),
        )
      }
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = appName,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = totalCountLabel,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    IconButton(
      onClick = onToggleLayout,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("layout_toggle_button"),
    ) {
      Icon(
        imageVector = if (isGridLayout) {
          Icons.AutoMirrored.Filled.ViewList
        } else {
          Icons.Default.GridView
        },
        contentDescription = if (isGridLayout) strings.listViewDescription else strings.gridViewDescription,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    IconButton(
      onClick = onOpenSettings,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("settings_button"),
    ) {
      Icon(
        imageVector = Icons.Default.Settings,
        contentDescription = strings.settingsDescription,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun SearchBarPill(
  query: String,
  placeholder: String,
  onQueryChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
    shape = RoundedCornerShape(24.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    modifier = modifier.height(50.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
    ) {
      Icon(
        imageVector = Icons.Default.Search,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier.weight(1f),
      ) {
        if (query.isEmpty()) {
          Text(
            text = placeholder,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        BasicTextField(
          value = query,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = MaterialTheme.colorScheme.onSurface,
          ),
          cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("search_input"),
        )
      }
      if (query.isNotEmpty()) {
        IconButton(
          onClick = { onQueryChange("") },
          modifier = Modifier.size(36.dp),
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun SectionHeader(
  title: String,
  modifier: Modifier = Modifier,
) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
  )
}

@Composable
private fun NoteCard(
  details: NoteWithDetails,
  language: AppLanguage,
  onClick: () -> Unit,
  onTogglePin: () -> Unit,
  onToggleChecklistItem: (Long, Boolean) -> Unit,
) {
  val strings = LocalAppStrings.current
  val darkTheme = LocalIsDarkTheme.current
  val palette = NoteColor.fromKey(details.note.colorKey).resolvePalette(darkTheme)

  Surface(
    color = palette.container,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, palette.border),
    tonalElevation = 0.dp,
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag("note_card_${details.note.id}"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = details.note.title.ifBlank { strings.untitledNote },
          style = MaterialTheme.typography.titleMedium,
          color = if (details.note.title.isBlank()) {
            MaterialTheme.colorScheme.onSurfaceVariant
          } else {
            MaterialTheme.colorScheme.onSurface
          },
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        IconButton(
          onClick = onTogglePin,
          modifier = Modifier
            .size(32.dp)
            .testTag("pin_card_${details.note.id}"),
        ) {
          Icon(
            imageVector = if (details.note.isPinned) {
              Icons.Filled.PushPin
            } else {
              Icons.Outlined.PushPin
            },
            contentDescription = if (details.note.isPinned) strings.unpinNote else strings.pinNote,
            tint = if (details.note.isPinned) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
            },
            modifier = Modifier.size(16.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      if (details.note.noteType == NoteType.CHECKLIST) {
        val items = details.sortedChecklistItems
        if (items.isEmpty()) {
          Text(
            text = strings.emptyChecklistSnippet,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          val doneCount = items.count { it.isChecked }
          val totalCount = items.size
          val progress = doneCount.toFloat() / totalCount.toFloat()

          Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            items.take(4).forEach { item ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { onToggleChecklistItem(item.id, !item.isChecked) }
                  .padding(vertical = 2.dp),
              ) {
                Icon(
                  imageVector = if (item.isChecked) {
                    Icons.Filled.CheckBox
                  } else {
                    Icons.Filled.CheckBoxOutlineBlank
                  },
                  contentDescription = null,
                  tint = if (item.isChecked) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  },
                  modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = item.text,
                  style = MaterialTheme.typography.bodyMedium.copy(
                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else null,
                  ),
                  color = if (item.isChecked) {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                  } else {
                    MaterialTheme.colorScheme.onSurface
                  },
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            if (items.size > 4) {
              val extra = items.size - 4
              val extraText = if (language == AppLanguage.PERSIAN) {
                "+ ${toPersianDigits(extra)} مورد دیگر"
              } else {
                "+ $extra more"
              }
              Text(
                text = extraText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 2.dp),
              )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              LinearProgressIndicator(
                progress = { progress },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                modifier = Modifier
                  .weight(1f)
                  .height(5.dp)
                  .clip(CircleShape),
              )
              Text(
                text = strings.checklistProgressFormat(doneCount, totalCount),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else if (details.note.content.isNotBlank()) {
        Text(
          text = details.note.content,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f),
          maxLines = 6,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (details.labels.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          details.labels.take(2).forEach { label ->
            Surface(
              color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f),
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = label.displayName(language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          if (details.labels.size > 2) {
            val rest = details.labels.size - 2
            val restText = if (language == AppLanguage.PERSIAN) "+${toPersianDigits(rest)}" else "+$rest"
            Text(
              text = restText,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun FabMenuPill(
  label: String,
  icon: @Composable () -> Unit,
  testTag: String,
  onClick: () -> Unit,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(14.dp),
      shadowElevation = 3.dp,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
      modifier = Modifier
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      )
    }
    SmallFloatingActionButton(
      onClick = onClick,
      containerColor = MaterialTheme.colorScheme.primaryContainer,
      contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
      shape = RoundedCornerShape(14.dp),
    ) {
      icon()
    }
  }
}

@Composable
private fun EmptyNotesState(
  isFiltered: Boolean,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = modifier,
  ) {
    if (!isFiltered) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier
          .widthIn(max = 260.dp)
          .height(180.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_empty_notes),
          contentDescription = strings.emptyTitle,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
    } else {
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = CircleShape,
        modifier = Modifier.size(72.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(32.dp),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(20.dp))
    Text(
      text = if (isFiltered) strings.emptySearchTitle else strings.emptyTitle,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = if (isFiltered) strings.emptySearchSubtitle else strings.emptySubtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      modifier = Modifier.widthIn(max = 300.dp),
    )
  }
}
