package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.content.BibleBook
import com.example.data.content.BibleCatalog
import com.example.data.content.BibleVerse
import com.example.data.content.Testament
import com.example.data.local.SelahRepository
import com.example.data.local.StreakSummary
import com.example.data.local.VerseHighlightEntity
import com.example.data.local.VerseNoteEntity
import com.example.ui.theme.HighlightPalette
import com.example.ui.theme.LoraFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AnimatedSegmentedTabs(
  tabs: List<String>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (tabs.isEmpty()) return
  Column(modifier = modifier.fillMaxWidth()) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
      val tabWidth = maxWidth / tabs.size
      val underlineWidth = (tabWidth - 24.dp).coerceAtLeast(24.dp)
      val indicatorOffset by animateDpAsState(
        targetValue = tabWidth * selectedIndex + (tabWidth - underlineWidth) / 2f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioNoBouncy,
          stiffness = Spring.StiffnessMediumLow,
        ),
        label = "editorial_tab_underline",
      )

      Column {
        Row(modifier = Modifier.fillMaxWidth()) {
          tabs.forEachIndexed { index, title ->
            val selected = index == selectedIndex
            val textColor by animateColorAsState(
              targetValue = if (selected) {
                MaterialTheme.colorScheme.onBackground
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
              },
              label = "editorial_tab_text",
            )
            Box(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                ) { onSelect(index) }
                .testTag("segment_tab_${title.lowercase().replace(" ", "_")}"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        Box(modifier = Modifier.fillMaxWidth()) {
          HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
            modifier = Modifier.align(Alignment.BottomCenter),
          )
          Box(
            modifier = Modifier
              .offset(x = indicatorOffset)
              .width(underlineWidth)
              .height(2.5.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(MaterialTheme.colorScheme.secondary)
          )
        }
      }
    }
  }
}

@Composable
fun MinimalCornerStreakBadge(
  streakDays: Int,
  openedToday: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgColor by animateColorAsState(
    targetValue = if (openedToday && streakDays > 0) {
      MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
    } else {
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    },
    label = "streak_corner_bg",
  )
  val iconTint by animateColorAsState(
    targetValue = if (streakDays > 0) {
      MaterialTheme.colorScheme.secondary
    } else {
      MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    },
    label = "streak_corner_tint",
  )

  Box(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(999.dp))
      .clickable(onClick = onClick)
      .testTag("minimal_streak_badge"),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(999.dp),
      color = bgColor,
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          painter = painterResource(id = R.drawable.ic_streak_flame),
          contentDescription = "View streak history",
          tint = iconTint,
          modifier = Modifier.size(16.dp),
        )
        AnimatedContent(
          targetState = streakDays,
          transitionSpec = {
            if (targetState >= initialState) {
              (slideInVertically { -it } + fadeIn()).togetherWith(slideOutVertically { it } + fadeOut())
            } else {
              (slideInVertically { it } + fadeIn()).togetherWith(slideOutVertically { -it } + fadeOut())
            }
          },
          label = "streak_number_roll",
        ) { count ->
          Text(
            text = "$count",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Composable
fun StreakHistoryDialog(
  streak: StreakSummary,
  highlightsCount: Int,
  notesCount: Int,
  onDismiss: () -> Unit,
) {
  val todayCal = remember { Calendar.getInstance() }
  val todayDayIndex = remember { SelahRepository.currentLocalDayIndex() }
  var displayedYear by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
  var displayedMonth by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH)) }

  val monthLabel = remember(displayedYear, displayedMonth) {
    val c = Calendar.getInstance().apply {
      clear()
      set(displayedYear, displayedMonth, 1)
    }
    SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(c.time)
  }

  val calendarCells = remember(displayedYear, displayedMonth) {
    val c = Calendar.getInstance().apply {
      clear()
      set(displayedYear, displayedMonth, 1)
    }
    val firstDayOfWeekOffset = c.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY // 0..6
    val daysInMonth = c.getActualMaximum(Calendar.DAY_OF_MONTH)
    val cells = mutableListOf<Int?>()
    repeat(firstDayOfWeekOffset) { cells.add(null) }
    for (d in 1..daysInMonth) cells.add(d)
    while (cells.size % 7 != 0) cells.add(null)
    cells
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(26.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 4.dp,
      modifier = Modifier
        .fillMaxWidth(0.92f)
        .widthIn(max = 500.dp)
        .testTag("streak_history_dialog"),
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.secondaryContainer,
              modifier = Modifier.size(40.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  painter = painterResource(id = R.drawable.ic_streak_flame),
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Column {
              Text(
                text = "App Streak & Activity",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Days opened vs. days missed",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_streak_dialog_button"),
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_close),
              contentDescription = "Close streak dialog",
              modifier = Modifier.size(22.dp),
            )
          }
        }

        // 2x2 Stats Grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            StreakStatTile(
              label = "Current Streak",
              value = "${streak.currentStreakDays} ${if (streak.currentStreakDays == 1) "day" else "days"}",
              highlight = true,
              modifier = Modifier.weight(1f),
            )
            StreakStatTile(
              label = "Best Streak",
              value = "${streak.bestStreakDays} ${if (streak.bestStreakDays == 1) "day" else "days"}",
              highlight = false,
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            StreakStatTile(
              label = "Days Opened",
              value = "${streak.totalDaysOpened}",
              highlight = false,
              modifier = Modifier.weight(1f),
            )
            StreakStatTile(
              label = "Chapters Read",
              value = "${streak.totalChaptersRead}",
              highlight = false,
              modifier = Modifier.weight(1f),
            )
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

        // Monthly Calendar Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = {
              if (displayedMonth == 0) {
                displayedMonth = 11
                displayedYear -= 1
              } else {
                displayedMonth -= 1
              }
            },
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_chevron_left),
              contentDescription = "Previous month",
              modifier = Modifier.size(22.dp),
            )
          }
          Text(
            text = monthLabel,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          IconButton(
            onClick = {
              if (displayedMonth == 11) {
                displayedMonth = 0
                displayedYear += 1
              } else {
                displayedMonth += 1
              }
            },
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_chevron_right),
              contentDescription = "Next month",
              modifier = Modifier.size(22.dp),
            )
          }
        }

        // Weekday Labels
        Row(modifier = Modifier.fillMaxWidth()) {
          listOf("S", "M", "T", "W", "T", "F", "S").forEach { dayName ->
            Text(
              text = dayName,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(1f),
            )
          }
        }

        // Calendar Days Grid
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          calendarCells.chunked(7).forEach { week ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              week.forEach { dayNum ->
                if (dayNum == null) {
                  Spacer(modifier = Modifier.weight(1f).height(40.dp))
                } else {
                  val cellDayIndex = SelahRepository.dayIndexFromCalendar(
                    year = displayedYear,
                    monthZeroBased = displayedMonth,
                    dayOfMonth = dayNum,
                  )
                  val isOpened = cellDayIndex in streak.openedDayIndices
                  val isChapterRead = cellDayIndex in streak.readDayIndices
                  val isToday = cellDayIndex == todayDayIndex
                  val isPastOrToday = cellDayIndex <= todayDayIndex
                  val firstDay = streak.firstRecordedDayIndex ?: todayDayIndex
                  val isMissed = isPastOrToday && !isOpened && cellDayIndex >= firstDay

                  val circleColor = when {
                    isOpened -> MaterialTheme.colorScheme.primary
                    isMissed -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                  }
                  val textColor = when {
                    isOpened -> MaterialTheme.colorScheme.onPrimary
                    isMissed -> MaterialTheme.colorScheme.tertiary
                    isPastOrToday -> MaterialTheme.colorScheme.onSurfaceVariant
                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                  }

                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .height(40.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Box(
                      modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(circleColor)
                        .then(
                          if (isToday) {
                            Modifier.border(
                              width = 2.dp,
                              color = MaterialTheme.colorScheme.secondary,
                              shape = CircleShape,
                            )
                          } else Modifier
                        ),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = "$dayNum",
                        style = MaterialTheme.typography.labelMedium.copy(
                          fontWeight = if (isOpened || isToday) FontWeight.Bold else FontWeight.Normal,
                        ),
                        color = textColor,
                      )
                      if (isChapterRead) {
                        Box(
                          modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 3.dp)
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Legend
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          LegendItem(
            color = MaterialTheme.colorScheme.primary,
            label = "Opened",
          )
          LegendItem(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            label = "Missed",
          )
          LegendItem(
            color = MaterialTheme.colorScheme.secondary,
            label = "Read Chapter",
          )
        }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        ) {
          Text(
            text = "Highlights saved: $highlightsCount • Study notes: $notesCount. Opening Selah daily keeps your streak alive; missing a day resets the counter to 0.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(12.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun StreakStatTile(
  label: String,
  value: String,
  highlight: Boolean,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (highlight) {
      MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
    } else {
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    },
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = if (highlight) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun LegendItem(
  color: androidx.compose.ui.graphics.Color,
  label: String,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Box(
      modifier = Modifier
        .size(10.dp)
        .clip(CircleShape)
        .background(color)
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VerseActionBottomSheet(
  bookName: String,
  chapter: Int,
  verse: BibleVerse,
  existingHighlight: VerseHighlightEntity?,
  existingNotes: List<VerseNoteEntity>,
  onDismiss: () -> Unit,
  onSelectHighlight: (String?) -> Unit,
  onSaveNote: (Long, String) -> Unit,
  onDeleteNote: (Long) -> Unit,
  onSaveToPrayer: () -> Unit,
  onCopy: () -> Unit,
  onShare: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val firstNote = existingNotes.firstOrNull()
  var noteDraft by remember(verse.number, firstNote?.id) {
    mutableStateOf(firstNote?.noteText.orEmpty())
  }
  val isDark = isSystemInDarkTheme()

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "$bookName $chapter:${verse.number}",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Highlight, reflect, or save as prayer",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(
            painter = painterResource(id = R.drawable.ic_close),
            contentDescription = "Close verse actions",
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
      ) {
        Text(
          text = "\"${verse.text}\"",
          style = MaterialTheme.typography.bodyLarge.copy(fontFamily = LoraFamily),
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(14.dp),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Highlight Ink",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          HighlightPalette.entries.forEach { palette ->
            val selected = existingHighlight?.colorId == palette.id
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (isDark) palette.darkBg else palette.lightBg)
                .border(
                  width = if (selected) 2.5.dp else 1.dp,
                  color = if (selected) palette.swatch else MaterialTheme.colorScheme.outline,
                  shape = CircleShape,
                )
                .clickable { onSelectHighlight(if (selected) null else palette.id) }
                .testTag("highlight_color_${palette.id.lowercase()}"),
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                Icon(
                  painter = painterResource(id = R.drawable.ic_check),
                  contentDescription = "${palette.label} selected",
                  tint = palette.swatch,
                  modifier = Modifier.size(20.dp),
                )
              } else {
                Box(
                  modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(palette.swatch)
                )
              }
            }
          }
          if (existingHighlight != null) {
            OutlinedButton(
              onClick = { onSelectHighlight(null) },
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Text("Clear")
            }
          }
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onSaveToPrayer,
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("verse_to_prayer_button"),
        ) {
          Icon(
            painter = painterResource(id = R.drawable.ic_heart_outline),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text("Save Prayer")
        }
        OutlinedButton(
          onClick = onCopy,
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Icon(
            painter = painterResource(id = R.drawable.ic_copy),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text("Copy")
        }
        OutlinedButton(
          onClick = onShare,
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Icon(
            painter = painterResource(id = R.drawable.ic_share),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text("Share")
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Study Note",
          style = MaterialTheme.typography.labelLarge,
        )
        OutlinedTextField(
          value = noteDraft,
          onValueChange = { noteDraft = it },
          placeholder = { Text("Write a personal reflection or study insight...") },
          minLines = 3,
          maxLines = 5,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("verse_note_input"),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (firstNote != null) {
            OutlinedButton(
              onClick = {
                onDeleteNote(firstNote.id)
                onDismiss()
              },
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Text("Delete Note")
            }
          }
          Button(
            onClick = {
              onSaveNote(firstNote?.id ?: 0L, noteDraft)
              onDismiss()
            },
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("save_verse_note_button"),
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_bookmark_add),
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(if (firstNote != null) "Update Note" else "Save Note")
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookChapterPickerSheet(
  currentBookId: String,
  currentChapter: Int,
  readChapterKeys: Set<String>,
  onSelect: (String, Int) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedTestament by remember {
    mutableStateOf(BibleCatalog.findBook(currentBookId).testament)
  }
  var bookFilterQuery by remember { mutableStateOf("") }
  var pickedBookForChapters by remember { mutableStateOf<BibleBook?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 420.dp, max = 600.dp)
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      val activePickedBook = pickedBookForChapters
      if (activePickedBook == null) {
        Text(
          text = "All 66 Books",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.primary,
        )

        OutlinedTextField(
          value = bookFilterQuery,
          onValueChange = { bookFilterQuery = it },
          placeholder = { Text("Jump to book (e.g., Psalms, Isaiah, Romans)...") },
          singleLine = true,
          leadingIcon = {
            Icon(
              painter = painterResource(id = R.drawable.ic_search),
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
          },
          trailingIcon = {
            if (bookFilterQuery.isNotEmpty()) {
              IconButton(onClick = { bookFilterQuery = "" }) {
                Icon(
                  painter = painterResource(id = R.drawable.ic_close),
                  contentDescription = "Clear",
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          },
          modifier = Modifier.fillMaxWidth(),
        )

        if (bookFilterQuery.isBlank()) {
          AnimatedSegmentedTabs(
            tabs = listOf("${Testament.OLD.label} (39)", "${Testament.NEW.label} (27)"),
            selectedIndex = if (selectedTestament == Testament.OLD) 0 else 1,
            onSelect = { idx ->
              selectedTestament = if (idx == 0) Testament.OLD else Testament.NEW
            },
          )
        }

        val books = remember(selectedTestament, bookFilterQuery, BibleCatalog.books.size) {
          val q = bookFilterQuery.trim().lowercase()
          if (q.isNotEmpty()) {
            BibleCatalog.books.filter { it.name.lowercase().contains(q) }
          } else {
            BibleCatalog.books.filter { it.testament == selectedTestament }
          }
        }

        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(bottom = 16.dp),
        ) {
          items(books, key = { it.id }) { book ->
            val readCount = book.chapters.count { "${book.id}_${it.chapter}" in readChapterKeys }
            val isCurrentBook = book.id == currentBookId
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (isCurrentBook) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
              } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
              },
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { pickedBookForChapters = book },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = book.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "${book.category} • ${book.chapters.size} chapters" +
                      if (readCount > 0) " • $readCount read" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Icon(
                  painter = painterResource(id = R.drawable.ic_chevron_right),
                  contentDescription = "Open chapters",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
          }
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(onClick = { pickedBookForChapters = null }) {
            Icon(
              painter = painterResource(id = R.drawable.ic_arrow_back),
              contentDescription = "Back to books",
              modifier = Modifier.size(22.dp),
            )
          }
          Column {
            Text(
              text = activePickedBook.name,
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Select a chapter (${activePickedBook.chapters.size})",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 58.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(bottom = 16.dp),
        ) {
          items(activePickedBook.chapters, key = { it.chapter }) { chap ->
            val isRead = "${activePickedBook.id}_${chap.chapter}" in readChapterKeys
            val isCurrent = activePickedBook.id == currentBookId && chap.chapter == currentChapter
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = when {
                isCurrent -> MaterialTheme.colorScheme.primary
                isRead -> MaterialTheme.colorScheme.secondaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
              },
              modifier = Modifier
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                  onSelect(activePickedBook.id, chap.chapter)
                  onDismiss()
                },
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = "${chap.chapter}",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = when {
                    isCurrent -> MaterialTheme.colorScheme.onPrimary
                    isRead -> MaterialTheme.colorScheme.onSecondaryContainer
                    else -> MaterialTheme.colorScheme.onSurface
                  },
                )
                if (isRead && !isCurrent) {
                  Box(
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .padding(6.dp)
                      .size(6.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.secondary)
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
