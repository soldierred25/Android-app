package com.example.ui.settings

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.LabelEntity
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.ui.i18n.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  preferences: UserPreferences,
  labels: List<LabelEntity>,
  onSelectLanguage: (AppLanguage) -> Unit,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onSelectGridLayout: (Boolean) -> Unit,
  onCreateLabel: (String) -> Unit,
  onDeleteLabel: (Long) -> Unit,
  onNavigateBack: () -> Unit,
) {
  val strings = LocalAppStrings.current
  var newLabelName by remember { mutableStateOf("") }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background,
        ),
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("settings_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = strings.backDescription,
            )
          }
        },
        title = {
          Text(
            text = strings.settingsTitle,
            style = MaterialTheme.typography.titleLarge,
          )
        },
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .navigationBarsPadding(),
      ) {
        item(key = "language_section") {
          SettingsCard(
            title = strings.languageSectionTitle,
            subtitle = strings.languageSubtitle,
            leadingIcon = {
              Icon(
                imageVector = Icons.Outlined.Translate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
            },
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              LanguageOptionRow(
                label = strings.persianLabel,
                selected = preferences.language == AppLanguage.PERSIAN,
                testTag = "language_persian_option",
                onClick = { onSelectLanguage(AppLanguage.PERSIAN) },
              )
              LanguageOptionRow(
                label = strings.englishLabel,
                selected = preferences.language == AppLanguage.ENGLISH,
                testTag = "language_english_option",
                onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
              )
            }
          }
        }

        item(key = "appearance_section") {
          SettingsCard(title = strings.appearanceSectionTitle) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
              ThemeMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                  selected = preferences.themeMode == mode,
                  onClick = { onSelectThemeMode(mode) },
                  shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = ThemeMode.entries.size,
                  ),
                  modifier = Modifier.testTag("theme_option_${mode.key}"),
                ) {
                  Text(
                    text = strings.themeName(mode),
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }

        item(key = "layout_section") {
          SettingsCard(title = strings.layoutSectionTitle) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              LayoutChoiceTile(
                title = strings.layoutGrid,
                icon = Icons.Default.GridView,
                selected = preferences.isGridLayout,
                testTag = "layout_grid_option",
                onClick = { onSelectGridLayout(true) },
                modifier = Modifier.weight(1f),
              )
              LayoutChoiceTile(
                title = strings.layoutList,
                icon = Icons.AutoMirrored.Filled.ViewList,
                selected = !preferences.isGridLayout,
                testTag = "layout_list_option",
                onClick = { onSelectGridLayout(false) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        item(key = "labels_section") {
          SettingsCard(
            title = strings.customLabelsSectionTitle,
            leadingIcon = {
              Icon(
                imageVector = Icons.Outlined.Label,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
            },
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                OutlinedTextField(
                  value = newLabelName,
                  onValueChange = { newLabelName = it },
                  placeholder = { Text(strings.newLabelPlaceholder) },
                  singleLine = true,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("settings_new_label_input"),
                )
                Button(
                  onClick = {
                    if (newLabelName.isNotBlank()) {
                      onCreateLabel(newLabelName)
                      newLabelName = ""
                    }
                  },
                  enabled = newLabelName.isNotBlank(),
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .height(54.dp)
                    .testTag("settings_add_label_button"),
                ) {
                  Text(strings.addLabelButton)
                }
              }

              if (labels.isEmpty()) {
                Text(
                  text = strings.noCustomLabelsHint,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              } else {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  labels.forEach { label ->
                    InputChip(
                      selected = false,
                      onClick = {},
                      label = { Text(label.displayName(preferences.language)) },
                      trailingIcon = {
                        Icon(
                          imageVector = Icons.Default.Close,
                          contentDescription = strings.deleteLabelDescription,
                          modifier = Modifier
                            .size(16.dp)
                            .clickable { onDeleteLabel(label.id) }
                            .testTag("delete_label_${label.id}"),
                        )
                      },
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SettingsCard(
  title: String,
  subtitle: String? = null,
  leadingIcon: (@Composable () -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (leadingIcon != null) {
          leadingIcon()
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (subtitle != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = subtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(14.dp))
      content()
    }
  }
}

@Composable
private fun LanguageOptionRow(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    color = if (selected) {
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
    } else {
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    },
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(
      width = if (selected) 1.5.dp else 1.dp,
      color = if (selected) {
        MaterialTheme.colorScheme.primary
      } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
      },
    ),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 14.dp),
    ) {
      Icon(
        imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
        contentDescription = null,
        tint = if (selected) {
          MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun LayoutChoiceTile(
  title: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = if (selected) {
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
    } else {
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    },
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(
      width = if (selected) 1.5.dp else 1.dp,
      color = if (selected) {
        MaterialTheme.colorScheme.primary
      } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
      },
    ),
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) {
          MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
