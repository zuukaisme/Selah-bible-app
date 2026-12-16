package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.SermonCatalog
import com.example.data.local.PrayerEntity
import com.example.ui.theme.LoraFamily
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayersScreen(
  prayers: List<PrayerEntity>,
  onAddPrayer: (String, String, String, String?) -> Unit,
  onToggleAnswered: (PrayerEntity, String?) -> Unit,
  onDeletePrayer: (Long) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedSubTab by remember { mutableIntStateOf(0) }
  var showAddDialog by remember { mutableStateOf(false) }
  var answerTarget by remember { mutableStateOf<PrayerEntity?>(null) }

  val activePrayers = remember(prayers) { prayers.filter { !it.isAnswered } }
  val answeredPrayers = remember(prayers) { prayers.filter { it.isAnswered } }

  Box(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Prayer Sanctuary",
          style = MaterialTheme.typography.displayLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        AnimatedSegmentedTabs(
          tabs = listOf(
            "Active (${activePrayers.size})",
            "Guided",
            "Answered (${answeredPrayers.size})",
          ),
          selectedIndex = selectedSubTab,
          onSelect = { selectedSubTab = it },
        )
      }

      AnimatedContent(
        targetState = selectedSubTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "prayer_tab_transition",
        modifier = Modifier.weight(1f),
      ) { tabIdx ->
        when (tabIdx) {
          0 -> {
            LazyColumn(
              contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 92.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              item {
                MeditativePrayerTimerCard()
              }
              if (activePrayers.isEmpty()) {
                item {
                  EmptyPrayerState(
                    title = "No active prayers yet",
                    subtitle = "Tap + to lift up a prayer or add one from Guided Prayers.",
                  )
                }
              } else {
                items(activePrayers, key = { it.id }) { prayer ->
                  PrayerCard(
                    prayer = prayer,
                    onMarkAnswered = { answerTarget = prayer },
                    onDelete = { onDeletePrayer(prayer.id) },
                  )
                }
              }
            }
          }

          1 -> {
            LazyColumn(
              contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 92.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              item {
                Surface(
                  shape = RoundedCornerShape(20.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp),
                ) {
                  Box {
                    Image(
                      painter = painterResource(id = R.drawable.img_prayer_garden),
                      contentDescription = "Quiet prayer garden",
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                      modifier = Modifier
                        .fillMaxSize()
                        .background(
                          Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                          )
                        )
                    )
                    Column(
                      modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    ) {
                      Text(
                        text = "Guided Liturgies",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                      )
                      Text(
                        text = "Pray Scripture back to God when words feel scarce.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f),
                      )
                    }
                  }
                }
              }

              items(SermonCatalog.guidedPrayers, key = { it.id }) { template ->
                Card(
                  shape = RoundedCornerShape(20.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                  Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = template.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                      )
                      Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                      ) {
                        Text(
                          text = template.verseRef,
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.onSecondaryContainer,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                      }
                    }
                    Text(
                      text = template.prayerText,
                      style = MaterialTheme.typography.bodyLarge.copy(fontFamily = LoraFamily),
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    OutlinedButton(
                      onClick = {
                        onAddPrayer(template.title, template.prayerText, template.theme, template.verseRef)
                        onShowMessage("Saved to My Prayers")
                      },
                      modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                      Icon(
                        painter = painterResource(id = R.drawable.ic_add),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                      )
                      Spacer(Modifier.width(6.dp))
                      Text("Add to My Prayers")
                    }
                  }
                }
              }
            }
          }

          else -> {
            LazyColumn(
              contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 92.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              if (answeredPrayers.isEmpty()) {
                item {
                  EmptyPrayerState(
                    title = "Answered prayers appear here",
                    subtitle = "When God answers a prayer, mark it answered to build a record of faithfulness.",
                  )
                }
              } else {
                items(answeredPrayers, key = { it.id }) { prayer ->
                  PrayerCard(
                    prayer = prayer,
                    onMarkAnswered = { onToggleAnswered(prayer, null) },
                    onDelete = { onDeletePrayer(prayer.id) },
                  )
                }
              }
            }
          }
        }
      }
    }

    FloatingActionButton(
      onClick = { showAddDialog = true },
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(20.dp)
        .testTag("add_prayer_fab"),
    ) {
      Icon(
        painter = painterResource(id = R.drawable.ic_add),
        contentDescription = "Add new prayer",
        modifier = Modifier.size(24.dp),
      )
    }
  }

  if (showAddDialog) {
    val categories = listOf("Gratitude", "Guidance", "Family", "Healing", "Strength", "Praise")
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var verseRef by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Gratitude") }

    AlertDialog(
      onDismissRequest = { showAddDialog = false },
      title = { Text("New Prayer") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            placeholder = { Text("e.g., Peace for the week") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("prayer_title_input"),
          )
          OutlinedTextField(
            value = body,
            onValueChange = { body = it },
            label = { Text("Prayer") },
            minLines = 3,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("prayer_body_input"),
          )
          OutlinedTextField(
            value = verseRef,
            onValueChange = { verseRef = it },
            label = { Text("Linked Verse (optional)") },
            placeholder = { Text("e.g., Philippians 4:6") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            categories.forEach { cat ->
              FilterChip(
                selected = category == cat,
                onClick = { category = cat },
                label = { Text(cat) },
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (title.isNotBlank()) {
              onAddPrayer(title, body, category, verseRef.ifBlank { null })
              showAddDialog = false
              onShowMessage("Prayer saved")
            }
          },
          modifier = Modifier.testTag("confirm_add_prayer_button"),
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
      },
    )
  }

  val target = answerTarget
  if (target != null) {
    var note by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { answerTarget = null },
      title = { Text("Praise & Gratitude") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Record how God answered \"${target.title}\" (optional):",
            style = MaterialTheme.typography.bodyMedium,
          )
          OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            placeholder = { Text("Write a brief testimony or note of thanks...") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onToggleAnswered(target, note)
            answerTarget = null
            onShowMessage("Marked as answered!")
          }
        ) {
          Text("Mark Answered")
        }
      },
      dismissButton = {
        TextButton(onClick = { answerTarget = null }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun MeditativePrayerTimerCard() {
  var durationMinutes by remember { mutableIntStateOf(3) }
  var remainingSeconds by remember { mutableIntStateOf(180) }
  var isRunning by remember { mutableStateOf(false) }

  LaunchedEffect(isRunning, remainingSeconds) {
    if (isRunning && remainingSeconds > 0) {
      delay(1000L)
      remainingSeconds -= 1
      if (remainingSeconds == 0) {
        isRunning = false
      }
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "selah_breath")
  val pulse by infiniteTransition.animateFloat(
    initialValue = 0.94f,
    targetValue = 1.08f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "breath_scale",
  )

  val mins = remainingSeconds / 60
  val secs = remainingSeconds % 60
  val formattedTime = "%d:%02d".format(mins, secs)

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier
          .size(68.dp)
          .scale(if (isRunning) pulse else 1f)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = formattedTime,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimary,
          )
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Selah Prayer Timer",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf(1, 3, 5).forEach { m ->
            FilterChip(
              selected = durationMinutes == m,
              onClick = {
                isRunning = false
                durationMinutes = m
                remainingSeconds = m * 60
              },
              label = { Text("${m}m") },
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
          onClick = {
            if (remainingSeconds == 0) remainingSeconds = durationMinutes * 60
            isRunning = !isRunning
          },
        ) {
          Icon(
            painter = painterResource(
              id = if (isRunning) R.drawable.ic_pause else R.drawable.ic_play
            ),
            contentDescription = if (isRunning) "Pause prayer timer" else "Start prayer timer",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
        }
        IconButton(
          onClick = {
            isRunning = false
            remainingSeconds = durationMinutes * 60
          },
        ) {
          Icon(
            painter = painterResource(id = R.drawable.ic_replay),
            contentDescription = "Reset prayer timer",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun PrayerCard(
  prayer: PrayerEntity,
  onMarkAnswered: () -> Unit,
  onDelete: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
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
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
          ) {
            Text(
              text = prayer.category,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
          if (!prayer.linkedVerseRef.isNullOrBlank()) {
            Text(
              text = prayer.linkedVerseRef,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
        IconButton(onClick = onDelete) {
          Icon(
            painter = painterResource(id = R.drawable.ic_delete),
            contentDescription = "Delete prayer",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Text(
        text = prayer.title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = prayer.body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (prayer.isAnswered && !prayer.answeredNote.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_heart),
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = prayer.answeredNote,
              style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      OutlinedButton(
        onClick = onMarkAnswered,
        modifier = Modifier.heightIn(min = 48.dp),
      ) {
        Icon(
          painter = painterResource(
            id = if (prayer.isAnswered) R.drawable.ic_check_circle else R.drawable.ic_check
          ),
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(if (prayer.isAnswered) "Move to Active" else "Mark Answered")
      }
    }
  }
}

@Composable
private fun EmptyPrayerState(title: String, subtitle: String) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(text = title, style = MaterialTheme.typography.titleMedium)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
