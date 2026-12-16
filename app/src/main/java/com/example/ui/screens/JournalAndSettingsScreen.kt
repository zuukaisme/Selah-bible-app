package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.R
import com.example.data.local.ReaderSettings
import com.example.data.local.ReminderEntity
import com.example.data.local.ThemeMode
import com.example.data.local.VerseHighlightEntity
import com.example.data.local.VerseNoteEntity
import com.example.ui.theme.HighlightPalette
import com.example.ui.theme.LoraFamily

@Composable
fun JournalAndSettingsScreen(
  highlights: List<VerseHighlightEntity>,
  notes: List<VerseNoteEntity>,
  reminders: List<ReminderEntity>,
  settings: ReaderSettings,
  onOpenVerseChapter: (String, Int) -> Unit,
  onRemoveHighlight: (VerseHighlightEntity) -> Unit,
  onDeleteNote: (Long) -> Unit,
  onToggleReminder: (ReminderEntity) -> Unit,
  onSaveReminder: (ReminderEntity?, String, String, Int, Int, String, Boolean) -> Unit,
  onDeleteReminder: (ReminderEntity) -> Unit,
  onTestReminder: (ReminderEntity) -> Unit,
  onSetThemeMode: (ThemeMode) -> Unit,
  onSetDailyGoal: (Int) -> Unit,
  onSetFontSize: (Float) -> Unit,
  onSetUseSerif: (Boolean) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedSubTab by remember { mutableIntStateOf(0) }

  Column(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Journal & Settings",
        style = MaterialTheme.typography.displayLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      AnimatedSegmentedTabs(
        tabs = listOf("Notes", "Reminders", "Settings"),
        selectedIndex = selectedSubTab,
        onSelect = { selectedSubTab = it },
      )
    }

    AnimatedContent(
      targetState = selectedSubTab,
      transitionSpec = { fadeIn() togetherWith fadeOut() },
      label = "journal_tab_transition",
      modifier = Modifier.weight(1f),
    ) { tabIdx ->
      when (tabIdx) {
        0 -> NotesAndHighlightsTab(
          highlights = highlights,
          notes = notes,
          onOpenVerseChapter = onOpenVerseChapter,
          onRemoveHighlight = onRemoveHighlight,
          onDeleteNote = onDeleteNote,
        )

        1 -> RemindersTab(
          reminders = reminders,
          onToggleReminder = onToggleReminder,
          onSaveReminder = onSaveReminder,
          onDeleteReminder = onDeleteReminder,
          onTestReminder = onTestReminder,
          onShowMessage = onShowMessage,
        )

        else -> SettingsAndAboutTab(
          settings = settings,
          onSetThemeMode = onSetThemeMode,
          onSetDailyGoal = onSetDailyGoal,
          onSetFontSize = onSetFontSize,
          onSetUseSerif = onSetUseSerif,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotesAndHighlightsTab(
  highlights: List<VerseHighlightEntity>,
  notes: List<VerseNoteEntity>,
  onOpenVerseChapter: (String, Int) -> Unit,
  onRemoveHighlight: (VerseHighlightEntity) -> Unit,
  onDeleteNote: (Long) -> Unit,
) {
  val isDark = isSystemInDarkTheme()
  var selectedFilter by remember { mutableStateOf("All") }

  val showHighlights = selectedFilter == "All" || selectedFilter == "Highlights"
  val showNotes = selectedFilter == "All" || selectedFilter == "Notes"

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf("All", "Highlights", "Notes").forEach { filter ->
          FilterChip(
            selected = selectedFilter == filter,
            onClick = { selectedFilter = filter },
            label = { Text(filter) },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
      }
    }

    if (highlights.isEmpty() && notes.isEmpty()) {
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_edit_note),
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(40.dp),
            )
            Text("Your study journal is ready", style = MaterialTheme.typography.titleMedium)
            Text(
              text = "Tap any verse in the Bible tab to highlight it in warm ink or attach a personal study note.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    if (showNotes && notes.isNotEmpty()) {
      item {
        Text(
          text = "Study Notes (${notes.size})",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      items(notes, key = { "note_${it.id}" }) { note ->
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onOpenVerseChapter(note.bookId, note.chapter) },
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${note.bookName} ${note.chapter}:${note.verse}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              IconButton(onClick = { onDeleteNote(note.id) }) {
                Icon(
                  painter = painterResource(id = R.drawable.ic_delete),
                  contentDescription = "Delete note",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Text(
              text = note.noteText,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "\"${note.verseText}\"",
              style = MaterialTheme.typography.bodySmall.copy(fontFamily = LoraFamily),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    if (showHighlights && highlights.isNotEmpty()) {
      item {
        Text(
          text = "Highlighted Verses (${highlights.size})",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(top = 6.dp),
        )
      }
      items(highlights, key = { "hl_${it.verseKey}" }) { hl ->
        val palette = HighlightPalette.fromId(hl.colorId) ?: HighlightPalette.GOLD
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = if (isDark) palette.darkBg else palette.lightBg,
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onOpenVerseChapter(hl.bookId, hl.chapter) },
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(palette.swatch)
                )
                Text(
                  text = "${hl.bookName} ${hl.chapter}:${hl.verse}",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              IconButton(onClick = { onRemoveHighlight(hl) }) {
                Icon(
                  painter = painterResource(id = R.drawable.ic_delete),
                  contentDescription = "Remove highlight",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Text(
              text = "\"${hl.verseText}\"",
              style = MaterialTheme.typography.bodyMedium.copy(fontFamily = LoraFamily),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RemindersTab(
  reminders: List<ReminderEntity>,
  onToggleReminder: (ReminderEntity) -> Unit,
  onSaveReminder: (ReminderEntity?, String, String, Int, Int, String, Boolean) -> Unit,
  onDeleteReminder: (ReminderEntity) -> Unit,
  onTestReminder: (ReminderEntity) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  var showDialog by remember { mutableStateOf(false) }
  var editingReminder by remember { mutableStateOf<ReminderEntity?>(null) }
  var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      pendingAction?.invoke()
    } else {
      onShowMessage("Notification permission denied. Enable notifications in Android Settings.")
    }
    pendingAction = null
  }

  fun withNotificationPermission(action: () -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
      if (granted) {
        action()
      } else {
        pendingAction = action
        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    } else {
      action()
    }
  }

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Daily Reminders", style = MaterialTheme.typography.titleLarge)
          Text(
            text = "Gentle prompts to read Scripture and pray.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Button(
          onClick = {
            editingReminder = null
            showDialog = true
          },
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("add_reminder_button"),
        ) {
          Icon(
            painter = painterResource(id = R.drawable.ic_add),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text("New")
        }
      }
    }

    items(reminders, key = { it.id }) { reminder ->
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                painter = painterResource(id = R.drawable.ic_clock),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(22.dp),
              )
              Column {
                Text(
                  text = formatTime(reminder.hour, reminder.minute),
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = reminder.title,
                  style = MaterialTheme.typography.titleSmall,
                )
              }
            }
            Switch(
              checked = reminder.isEnabled,
              onCheckedChange = {
                if (!reminder.isEnabled) {
                  withNotificationPermission {
                    onToggleReminder(reminder)
                    onShowMessage("Reminder scheduled for ${formatTime(reminder.hour, reminder.minute)}")
                  }
                } else {
                  onToggleReminder(reminder)
                  onShowMessage("Reminder paused")
                }
              },
            )
          }

          Text(
            text = reminder.message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedButton(
              onClick = {
                withNotificationPermission {
                  onTestReminder(reminder)
                  onShowMessage("Preview notification sent")
                }
              },
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Icon(
                painter = painterResource(id = R.drawable.ic_bell),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text("Test")
            }
            OutlinedButton(
              onClick = {
                editingReminder = reminder
                showDialog = true
              },
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Text("Edit")
            }
            IconButton(onClick = { onDeleteReminder(reminder) }) {
              Icon(
                painter = painterResource(id = R.drawable.ic_delete),
                contentDescription = "Delete reminder",
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }
      }
    }
  }

  if (showDialog) {
    val existing = editingReminder
    var title by remember(existing?.id) { mutableStateOf(existing?.title ?: "Midday Selah") }
    var message by remember(existing?.id) {
      mutableStateOf(existing?.message ?: "Pause for a chapter and a quiet prayer.")
    }
    val timeState = rememberTimePickerState(
      initialHour = existing?.hour ?: 8,
      initialMinute = existing?.minute ?: 0,
      is24Hour = false,
    )

    AlertDialog(
      onDismissRequest = { showDialog = false },
      title = { Text(if (existing == null) "Create Reminder" else "Edit Reminder") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Message") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
          )
          TimePicker(state = timeState)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            withNotificationPermission {
              onSaveReminder(
                existing,
                title,
                message,
                timeState.hour,
                timeState.minute,
                existing?.category ?: "Scripture",
                true,
              )
              showDialog = false
              onShowMessage("Reminder saved")
            }
          }
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsAndAboutTab(
  settings: ReaderSettings,
  onSetThemeMode: (ThemeMode) -> Unit,
  onSetDailyGoal: (Int) -> Unit,
  onSetFontSize: (Float) -> Unit,
  onSetUseSerif: (Boolean) -> Unit,
) {
  LazyColumn(
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text("Appearance", style = MaterialTheme.typography.titleLarge)
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ThemeMode.entries.forEach { mode ->
              FilterChip(
                selected = settings.themeMode == mode,
                onClick = { onSetThemeMode(mode) },
                label = { Text(mode.label) },
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("theme_mode_${mode.name.lowercase()}"),
              )
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Daily Reading Goal", style = MaterialTheme.typography.titleMedium)
              Text(
                text = "${settings.dailyGoalChapters} chapters per day",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = { onSetDailyGoal((settings.dailyGoalChapters - 1).coerceAtLeast(1)) },
              ) {
                Icon(
                  painter = painterResource(id = R.drawable.ic_minus),
                  contentDescription = "Decrease daily goal",
                  modifier = Modifier.size(22.dp),
                )
              }
              Text(
                text = "${settings.dailyGoalChapters}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 8.dp),
              )
              IconButton(
                onClick = { onSetDailyGoal((settings.dailyGoalChapters + 1).coerceAtMost(10)) },
              ) {
                Icon(
                  painter = painterResource(id = R.drawable.ic_add),
                  contentDescription = "Increase daily goal",
                  modifier = Modifier.size(22.dp),
                )
              }
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

          Text("Reader Font Size: ${settings.fontSizeSp.toInt()}sp", style = MaterialTheme.typography.titleSmall)
          Slider(
            value = settings.fontSizeSp,
            onValueChange = onSetFontSize,
            valueRange = 14f..26f,
            steps = 5,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = settings.useSerif,
              onClick = { onSetUseSerif(true) },
              label = { Text("Editorial Serif") },
              modifier = Modifier.heightIn(min = 48.dp),
            )
            FilterChip(
              selected = !settings.useSerif,
              onClick = { onSetUseSerif(false) },
              label = { Text("Modern Sans") },
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }
      }
    }

    item {
      Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("about_build_card"),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.ic_launcher_art),
            contentDescription = "Selah Bible Crest",
            modifier = Modifier
              .size(56.dp)
              .clip(RoundedCornerShape(14.dp)),
          )
          Text(
            text = stringResource(id = R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(
              id = R.string.build_version_label,
              BuildConfig.VERSION_NAME,
              BuildConfig.VERSION_CODE,
            ),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("build_version_text"),
          )
          Text(
            text = stringResource(id = R.string.built_by_credit),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("built_by_text"),
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = stringResource(id = R.string.local_storage_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

private fun formatTime(hour: Int, minute: Int): String {
  val amPm = if (hour < 12) "AM" else "PM"
  val displayHour = when {
    hour == 0 -> 12
    hour > 12 -> hour - 12
    else -> hour
  }
  return "%d:%02d %s".format(displayHour, minute, amPm)
}
