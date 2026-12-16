package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.NarrationState
import com.example.data.content.SermonCatalog
import com.example.data.content.SermonItem
import com.example.data.local.SermonProgressEntity
import com.example.ui.theme.LoraFamily

@Composable
fun SermonsScreen(
  selectedSermonId: String?,
  sermonProgressMap: Map<String, SermonProgressEntity>,
  narrationState: NarrationState,
  onOpenSermon: (String?) -> Unit,
  onToggleBookmark: (String) -> Unit,
  onToggleCompleted: (String) -> Unit,
  onSaveSermonNotes: (String, String) -> Unit,
  onOpenScripture: (String, Int) -> Unit,
  onToggleListen: (String, String) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedSermon = remember(selectedSermonId) {
    SermonCatalog.sermons.firstOrNull { it.id == selectedSermonId }
  }

  if (selectedSermon != null) {
    BackHandler { onOpenSermon(null) }
    SermonDetailView(
      sermon = selectedSermon,
      progress = sermonProgressMap[selectedSermon.id],
      narrationState = narrationState,
      onBack = { onOpenSermon(null) },
      onToggleBookmark = { onToggleBookmark(selectedSermon.id) },
      onToggleCompleted = { onToggleCompleted(selectedSermon.id) },
      onSaveNotes = { notes ->
        onSaveSermonNotes(selectedSermon.id, notes)
        onShowMessage("Sermon notes saved")
      },
      onOpenScripture = onOpenScripture,
      onToggleListen = onToggleListen,
      modifier = modifier,
    )
  } else {
    SermonCatalogList(
      sermonProgressMap = sermonProgressMap,
      onSelectSermon = { onOpenSermon(it) },
      onToggleBookmark = onToggleBookmark,
      modifier = modifier,
    )
  }
}

@Composable
private fun SermonCatalogList(
  sermonProgressMap: Map<String, SermonProgressEntity>,
  onSelectSermon: (String) -> Unit,
  onToggleBookmark: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val filters = remember { listOf("All", "Grace", "Peace", "Wisdom", "Saved") }
  val filterSeriesKeys = remember { listOf("All", "Grace & Faith", "Prayer & Peace", "Wisdom", "Saved") }
  var selectedIndex by remember { mutableStateOf(0) }
  val selectedFilter = filterSeriesKeys[selectedIndex]

  val filteredSermons = remember(selectedFilter, sermonProgressMap) {
    when (selectedFilter) {
      "All" -> SermonCatalog.sermons
      "Saved" -> SermonCatalog.sermons.filter { sermonProgressMap[it.id]?.isBookmarked == true }
      else -> SermonCatalog.sermons.filter { it.series == selectedFilter }
    }
  }

  Column(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "Sermons & Teaching",
        style = MaterialTheme.typography.displayLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = "Listen, read transcripts, take notes, and jump straight to referenced Scripture.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      AnimatedSegmentedTabs(
        tabs = filters,
        selectedIndex = selectedIndex,
        onSelect = { selectedIndex = it },
      )
    }

    AnimatedContent(
      targetState = filteredSermons,
      transitionSpec = { fadeIn() togetherWith fadeOut() },
      label = "sermon_list_transition",
      modifier = Modifier.weight(1f),
    ) { sermons ->
      if (sermons.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_bookmark_outline),
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(44.dp),
            )
            Text(
              text = "No saved sermons yet",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "Tap the bookmark icon on any sermon to keep it close for study.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          items(sermons, key = { it.id }) { sermon ->
            val progress = sermonProgressMap[sermon.id]
            val isBookmarked = progress?.isBookmarked == true
            val isCompleted = progress?.isCompleted == true

            Card(
              shape = RoundedCornerShape(22.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .clickable { onSelectSermon(sermon.id) }
                .testTag("sermon_card_${sermon.id}"),
            ) {
              Column {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                ) {
                  Image(
                    painter = painterResource(id = sermon.imageRes),
                    contentDescription = sermon.title,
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
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                  ) {
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = Color.Black.copy(alpha = 0.55f),
                    ) {
                      Text(
                        text = "${sermon.series} • ${sermon.readMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                      )
                    }
                    IconButton(
                      onClick = { onToggleBookmark(sermon.id) },
                      modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f)),
                    ) {
                      Icon(
                        painter = painterResource(
                          id = if (isBookmarked) R.drawable.ic_bookmark else R.drawable.ic_bookmark_outline
                        ),
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark sermon",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else Color.White,
                        modifier = Modifier.size(22.dp),
                      )
                    }
                  }
                  Column(
                    modifier = Modifier
                      .align(Alignment.BottomStart)
                      .padding(14.dp),
                  ) {
                    Text(
                      text = sermon.title,
                      style = MaterialTheme.typography.headlineMedium,
                      color = Color.White,
                    )
                    Text(
                      text = sermon.speaker,
                      style = MaterialTheme.typography.bodySmall,
                      color = Color.White.copy(alpha = 0.85f),
                    )
                  }
                }

                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Text(
                    text = sermon.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = sermon.scriptureLinks.joinToString(" • ") { it.label },
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    if (isCompleted) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                      ) {
                        Icon(
                          painter = painterResource(id = R.drawable.ic_check_circle),
                          contentDescription = "Studied",
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(16.dp),
                        )
                        Text(
                          text = "Studied",
                          style = MaterialTheme.typography.labelMedium,
                          color = MaterialTheme.colorScheme.primary,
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
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SermonDetailView(
  sermon: SermonItem,
  progress: SermonProgressEntity?,
  narrationState: NarrationState,
  onBack: () -> Unit,
  onToggleBookmark: () -> Unit,
  onToggleCompleted: () -> Unit,
  onSaveNotes: (String) -> Unit,
  onOpenScripture: (String, Int) -> Unit,
  onToggleListen: (String, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var notesDraft by remember(sermon.id, progress?.personalNotes) {
    mutableStateOf(progress?.personalNotes.orEmpty())
  }
  val isBookmarked = progress?.isBookmarked == true
  val isCompleted = progress?.isCompleted == true
  val isSpeakingThis = narrationState.isSpeaking && narrationState.activeContentId == sermon.id

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(220.dp)
      ) {
        Image(
          painter = painterResource(id = sermon.imageRes),
          contentDescription = sermon.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Black.copy(alpha = 0.3f), Color.Black.copy(alpha = 0.72f))
              )
            )
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.45f))
              .testTag("sermon_back_button"),
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_arrow_back),
              contentDescription = "Back to sermons",
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
          }
          IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.45f)),
          ) {
            Icon(
              painter = painterResource(
                id = if (isBookmarked) R.drawable.ic_bookmark else R.drawable.ic_bookmark_outline
              ),
              contentDescription = "Bookmark sermon",
              tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else Color.White,
              modifier = Modifier.size(22.dp),
            )
          }
        }
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "${sermon.series.uppercase()} • ${sermon.readMinutes} MIN STUDY",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f),
          )
          Text(
            text = sermon.title,
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
          )
          Text(
            text = sermon.speaker,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.9f),
          )
        }
      }
    }

    item {
      Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = {
              val spoken = buildString {
                append("${sermon.title}, by ${sermon.speaker}. ")
                sermon.paragraphs.forEach { append("$it ") }
              }
              onToggleListen(sermon.id, spoken)
            },
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("sermon_listen_button"),
          ) {
            Icon(
              painter = painterResource(
                id = if (isSpeakingThis) R.drawable.ic_stop else R.drawable.ic_volume
              ),
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(if (isSpeakingThis) "Stop Audio" else "Listen")
          }
          OutlinedButton(
            onClick = onToggleCompleted,
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("sermon_complete_button"),
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_check),
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(if (isCompleted) "Studied" else "Mark Studied")
          }
        }

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          sermon.scriptureLinks.forEach { link ->
            AssistChip(
              onClick = { onOpenScripture(link.bookId, link.chapter) },
              leadingIcon = {
                Icon(
                  painter = painterResource(id = R.drawable.ic_menu_book),
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
              label = { Text("Read ${link.label}") },
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }

        sermon.paragraphs.forEach { para ->
          Text(
            text = para,
            style = MaterialTheme.typography.bodyLarge.copy(
              fontFamily = LoraFamily,
              lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.15f,
            ),
            color = MaterialTheme.colorScheme.onBackground,
          )
        }

        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "Key Takeaways",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            sermon.takeaways.forEach { point ->
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Text("•", color = MaterialTheme.colorScheme.secondary)
                Text(
                  text = point,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "Reflection Prompt",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.secondary,
            )
            Text(
              text = sermon.reflectionQuestion,
              style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        Text(
          text = "Your Sermon Notes",
          style = MaterialTheme.typography.titleMedium,
        )
        OutlinedTextField(
          value = notesDraft,
          onValueChange = { notesDraft = it },
          placeholder = { Text("Capture what stood out to you...") },
          minLines = 3,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("sermon_notes_input"),
        )
        Button(
          onClick = { onSaveNotes(notesDraft) },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("save_sermon_notes_button"),
        ) {
          Text("Save Sermon Notes")
        }
      }
    }
  }
}
