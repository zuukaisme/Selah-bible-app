package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.NarrationState
import com.example.data.content.BibleCatalog
import com.example.data.content.ReadingPlan
import com.example.data.local.ReaderSettings
import com.example.data.local.SelahRepository
import com.example.data.local.StreakSummary
import com.example.ui.theme.LoraFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TodayScreen(
  streak: StreakSummary,
  settings: ReaderSettings,
  readChapterKeys: Set<String>,
  narrationState: NarrationState,
  isBibleLoaded: Boolean,
  onStreakClick: () -> Unit,
  onOpenChapter: (String, Int) -> Unit,
  onTogglePlanStepRead: (String, String, Int, Boolean) -> Unit,
  onSaveVerseAsPrayer: (String, String) -> Unit,
  onToggleListen: (String, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val dayIndex = remember { SelahRepository.currentLocalDayIndex() }
  val verseOfDay = remember(dayIndex) { BibleCatalog.todayVerse(dayIndex) }
  val lastBook = remember(settings.lastBookId, isBibleLoaded) { BibleCatalog.findBook(settings.lastBookId) }
  val lastChapter = remember(settings.lastBookId, settings.lastChapter, isBibleLoaded) {
    BibleCatalog.findChapter(settings.lastBookId, settings.lastChapter)
  }
  val formattedDate = remember {
    SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = formattedDate.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = "Grace & Peace",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Pause, breathe, and dwell in Scripture today.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        MinimalCornerStreakBadge(
          streakDays = streak.currentStreakDays,
          openedToday = streak.openedToday,
          onClick = onStreakClick,
          modifier = Modifier.padding(top = 2.dp),
        )
      }
    }

    item {
      VerseOfTheDayCard(
        verseRef = "${verseOfDay.bookName} ${verseOfDay.chapter}:${verseOfDay.verse}",
        verseText = verseOfDay.text,
        reflection = verseOfDay.reflection,
        isSpeaking = narrationState.isSpeaking && narrationState.activeContentId == "votd",
        onToggleSpeak = {
          onToggleListen("votd", "${verseOfDay.bookName} ${verseOfDay.chapter} verse ${verseOfDay.verse}. ${verseOfDay.text}")
        },
        onReadChapter = { onOpenChapter(verseOfDay.bookId, verseOfDay.chapter) },
        onSavePrayer = {
          onSaveVerseAsPrayer(
            "Prayer on ${verseOfDay.bookName} ${verseOfDay.chapter}:${verseOfDay.verse}",
            verseOfDay.text,
          )
        },
        onShare = {
          val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
              Intent.EXTRA_TEXT,
              "\"${verseOfDay.text}\" — ${verseOfDay.bookName} ${verseOfDay.chapter}:${verseOfDay.verse} (Selah Bible)",
            )
          }
          context.startActivity(Intent.createChooser(shareIntent, "Share Verse"))
        },
      )
    }

    item {
      ContinueReadingCard(
        bookName = lastBook.name,
        chapterNumber = lastChapter.chapter,
        chapterTitle = lastChapter.title,
        isRead = "${lastBook.id}_${lastChapter.chapter}" in readChapterKeys,
        onContinue = { onOpenChapter(lastBook.id, lastChapter.chapter) },
      )
    }

    item {
      Text(
        text = "Reading Plans",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 4.dp),
      )
    }

    items(BibleCatalog.readingPlans, key = { it.id }) { plan ->
      ReadingPlanCard(
        plan = plan,
        readChapterKeys = readChapterKeys,
        onOpenStep = { bookId, chapter -> onOpenChapter(bookId, chapter) },
        onToggleStepRead = onTogglePlanStepRead,
      )
    }
  }
}

@Composable
private fun VerseOfTheDayCard(
  verseRef: String,
  verseText: String,
  reflection: String,
  isSpeaking: Boolean,
  onToggleSpeak: () -> Unit,
  onReadChapter: () -> Unit,
  onSavePrayer: () -> Unit,
  onShare: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(155.dp)
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_verse_of_day_banner),
          contentDescription = "Verse of the day golden olive hills artwork",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Black.copy(alpha = 0.1f), Color.Black.copy(alpha = 0.62f))
              )
            )
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomStart)
            .padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Column {
            Text(
              text = "VERSE OF THE DAY",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.85f),
            )
            Text(
              text = verseRef,
              style = MaterialTheme.typography.headlineMedium,
              color = Color.White,
            )
          }
          IconButton(
            onClick = onToggleSpeak,
            modifier = Modifier
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.35f)),
          ) {
            Icon(
              painter = painterResource(
                id = if (isSpeaking) R.drawable.ic_stop else R.drawable.ic_volume
              ),
              contentDescription = if (isSpeaking) "Stop listening" else "Listen to verse",
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }

      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "\"$verseText\"",
          style = MaterialTheme.typography.titleLarge.copy(
            fontFamily = LoraFamily,
            fontWeight = FontWeight.Normal,
          ),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = reflection,
          style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Button(
            onClick = onReadChapter,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("votd_read_chapter_button"),
          ) {
            Text("Read Chapter")
            Spacer(Modifier.width(6.dp))
            Icon(
              painter = painterResource(id = R.drawable.ic_arrow_forward),
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(onClick = onSavePrayer) {
            Icon(
              painter = painterResource(id = R.drawable.ic_heart_outline),
              contentDescription = "Save verse to prayers",
              modifier = Modifier.size(22.dp),
            )
          }
          IconButton(onClick = onShare) {
            Icon(
              painter = painterResource(id = R.drawable.ic_share),
              contentDescription = "Share verse",
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ContinueReadingCard(
  bookName: String,
  chapterNumber: Int,
  chapterTitle: String,
  isRead: Boolean,
  onContinue: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onContinue)
      .testTag("continue_reading_card"),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(46.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            painter = painterResource(id = R.drawable.ic_menu_book),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = if (isRead) "LAST COMPLETED" else "CONTINUE READING",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
        )
        Text(
          text = "$bookName $chapterNumber",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        Text(
          text = chapterTitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
        )
      }
      FilledTonalButton(
        onClick = onContinue,
        colors = ButtonDefaults.filledTonalButtonColors(
          containerColor = MaterialTheme.colorScheme.surface,
        ),
        modifier = Modifier.heightIn(min = 48.dp),
      ) {
        Text("Open")
      }
    }
  }
}

@Composable
private fun ReadingPlanCard(
  plan: ReadingPlan,
  readChapterKeys: Set<String>,
  onOpenStep: (String, Int) -> Unit,
  onToggleStepRead: (String, String, Int, Boolean) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }
  val completedSteps = plan.steps.count { it.chapterKey in readChapterKeys }
  val progress = completedSteps.toFloat() / plan.steps.size.coerceAtLeast(1)

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clickable { expanded = !expanded }
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = plan.durationLabel.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = plan.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        IconButton(onClick = { expanded = !expanded }) {
          Icon(
            painter = painterResource(
              id = if (expanded) R.drawable.ic_chevron_up else R.drawable.ic_chevron_down
            ),
            contentDescription = if (expanded) "Collapse plan" else "Expand plan",
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Text(
        text = plan.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier
            .weight(1f)
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp)),
        )
        Text(
          text = "$completedSteps/${plan.steps.size}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      AnimatedVisibility(
        visible = expanded,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        Column(
          modifier = Modifier.padding(top = 6.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          plan.steps.forEach { step ->
            val isDone = step.chapterKey in readChapterKeys
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpenStep(step.bookId, step.chapter) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${step.bookName} ${step.chapter}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = step.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                IconButton(
                  onClick = {
                    onToggleStepRead(step.bookId, step.bookName, step.chapter, isDone)
                  },
                ) {
                  Box(
                    modifier = Modifier
                      .size(26.dp)
                      .clip(CircleShape)
                      .background(
                        if (isDone) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surface
                      ),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (isDone) {
                      Icon(
                        painter = painterResource(id = R.drawable.ic_check),
                        contentDescription = "Completed",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp),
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
