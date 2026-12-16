package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.NarrationState
import com.example.data.content.BibleCatalog
import com.example.data.content.BibleVerse
import com.example.data.local.ReaderSettings
import com.example.data.local.VerseHighlightEntity
import com.example.data.local.VerseNoteEntity
import com.example.ui.theme.HighlightPalette
import com.example.ui.theme.LoraFamily
import com.example.ui.theme.PlusJakartaSansFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleReaderScreen(
  currentBookId: String,
  currentChapterNumber: Int,
  settings: ReaderSettings,
  streakDays: Int,
  openedToday: Boolean,
  isBibleLoaded: Boolean,
  highlightsMap: Map<String, VerseHighlightEntity>,
  notesByVerseKey: Map<String, List<VerseNoteEntity>>,
  readChapterKeys: Set<String>,
  narrationState: NarrationState,
  onStreakClick: () -> Unit,
  onSelectChapter: (String, Int) -> Unit,
  onRelativeChapter: (Int) -> Unit,
  onToggleChapterRead: (String, String, Int, Boolean) -> Unit,
  onSetHighlight: (String, String, Int, Int, String, String?) -> Unit,
  onSaveNote: (Long, String, String, Int, Int, String, String) -> Unit,
  onDeleteNote: (Long) -> Unit,
  onSaveVerseToPrayer: (String, String) -> Unit,
  onSetFontSize: (Float) -> Unit,
  onSetUseSerif: (Boolean) -> Unit,
  onToggleListen: (String, String) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val book = remember(currentBookId, isBibleLoaded) { BibleCatalog.findBook(currentBookId) }
  val chapter = remember(currentBookId, currentChapterNumber, isBibleLoaded) {
    BibleCatalog.findChapter(currentBookId, currentChapterNumber)
  }
  val chapterKey = "${book.id}_${chapter.chapter}"
  val isChapterRead = chapterKey in readChapterKeys
  val isDark = isSystemInDarkTheme()

  var showPickerSheet by remember { mutableStateOf(false) }
  var showFontSheet by remember { mutableStateOf(false) }
  var showSearch by remember { mutableStateOf(false) }
  var searchQuery by remember { mutableStateOf("") }
  var selectedVerse by remember { mutableStateOf<BibleVerse?>(null) }

  if (showSearch) {
    BackHandler {
      showSearch = false
      searchQuery = ""
    }
  }

  Column(modifier = modifier.fillMaxSize()) {
    // Top Reader Bar
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 2.dp,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { showPickerSheet = true }
            .testTag("book_chapter_picker_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "${book.name} ${chapter.chapter}",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Icon(
              painter = painterResource(id = R.drawable.ic_chevron_down),
              contentDescription = "Choose book and chapter",
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          MinimalCornerStreakBadge(
            streakDays = streakDays,
            openedToday = openedToday,
            onClick = onStreakClick,
            modifier = Modifier.padding(end = 2.dp),
          )
          val listenId = "chapter_$chapterKey"
          val isSpeakingThis = narrationState.isSpeaking && narrationState.activeContentId == listenId
          IconButton(
            onClick = {
              val fullText = buildString {
                append("${book.name} chapter ${chapter.chapter}. ${chapter.title}. ")
                chapter.verses.forEach { append("${it.text} ") }
              }
              onToggleListen(listenId, fullText)
            },
            modifier = Modifier.testTag("reader_listen_button"),
          ) {
            Icon(
              painter = painterResource(
                id = if (isSpeakingThis) R.drawable.ic_stop else R.drawable.ic_volume
              ),
              contentDescription = if (isSpeakingThis) "Stop reading aloud" else "Listen to chapter",
              tint = if (isSpeakingThis) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(22.dp),
            )
          }
          IconButton(
            onClick = { showSearch = !showSearch },
            modifier = Modifier.testTag("reader_search_button"),
          ) {
            Icon(
              painter = painterResource(
                id = if (showSearch) R.drawable.ic_close else R.drawable.ic_search
              ),
              contentDescription = "Search Scripture",
              modifier = Modifier.size(22.dp),
            )
          }
          IconButton(
            onClick = { showFontSheet = true },
            modifier = Modifier.testTag("reader_typography_button"),
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_font_size),
              contentDescription = "Typography settings",
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }
    }

    AnimatedVisibility(visible = showSearch) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search verses, e.g., shepherd, peace, John 3...") },
          singleLine = true,
          leadingIcon = {
            Icon(
              painter = painterResource(id = R.drawable.ic_search),
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
          },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(
                  painter = painterResource(id = R.drawable.ic_close),
                  contentDescription = "Clear search",
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("bible_search_input"),
        )
        val searchResults = remember(searchQuery) { BibleCatalog.searchVerses(searchQuery) }
        if (searchQuery.length >= 2) {
          if (searchResults.isEmpty()) {
            Text(
              text = "No matching verses found in the bundled Scripture catalog.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            LazyColumn(
              modifier = Modifier.heightIn(max = 260.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              items(searchResults) { (resBook, resChap, resVerse) ->
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surface,
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                      onSelectChapter(resBook.id, resChap.chapter)
                      showSearch = false
                      searchQuery = ""
                    },
                ) {
                  Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                      text = "${resBook.name} ${resChap.chapter}:${resVerse.number}",
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                      text = resVerse.text,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // Animated Chapter Body
    AnimatedContent(
      targetState = chapter,
      transitionSpec = {
        (fadeIn() + slideInHorizontally { it / 8 }).togetherWith(
          fadeOut() + slideOutHorizontally { -it / 8 }
        )
      },
      label = "bible_chapter_transition",
      modifier = Modifier.weight(1f),
    ) { activeChapter ->
      val activeBook = remember(activeChapter.bookId) { BibleCatalog.findBook(activeChapter.bookId) }
      val readerFont = if (settings.useSerif) LoraFamily else PlusJakartaSansFamily

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item {
          Column(
            modifier = Modifier.padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "${activeBook.testament.label.uppercase()} • ${activeBook.category.uppercase()}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
            )
            Text(
              text = "${activeBook.name} ${activeChapter.chapter}",
              style = MaterialTheme.typography.displayLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = activeChapter.title,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "Tap any verse to highlight, add a study note, or pray.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            )
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
          Spacer(Modifier.height(6.dp))
        }

        items(activeChapter.verses, key = { "${activeChapter.bookId}_${activeChapter.chapter}_${it.number}" }) { verse ->
          val verseKey = "${activeChapter.bookId}_${activeChapter.chapter}_${verse.number}"
          val highlight = highlightsMap[verseKey]
          val verseNotes = notesByVerseKey[verseKey].orEmpty()
          val palette = HighlightPalette.fromId(highlight?.colorId)

          val targetBg by animateColorAsState(
            targetValue = when {
              palette != null -> if (isDark) palette.darkBg else palette.lightBg
              else -> Color.Transparent
            },
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "verse_highlight_bg",
          )

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = targetBg,
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .clickable { selectedVerse = verse }
              .testTag("verse_item_${verse.number}"),
          ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
              Text(
                text = buildAnnotatedString {
                  withStyle(
                    SpanStyle(
                      fontFamily = PlusJakartaSansFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = (settings.fontSizeSp * 0.68f).sp,
                      color = MaterialTheme.colorScheme.secondary,
                      baselineShift = BaselineShift.Superscript,
                    )
                  ) {
                    append("${verse.number} ")
                  }
                  withStyle(
                    SpanStyle(
                      fontFamily = readerFont,
                      fontSize = settings.fontSizeSp.sp,
                      color = MaterialTheme.colorScheme.onBackground,
                    )
                  ) {
                    append(verse.text)
                  }
                },
                lineHeight = (settings.fontSizeSp * 1.52f).sp,
              )

              if (verseNotes.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      painter = painterResource(id = R.drawable.ic_edit_note),
                      contentDescription = "Verse note",
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = verseNotes.first().noteText,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        }

        item {
          Spacer(Modifier.height(10.dp))
          val readBtnColor by animateColorAsState(
            targetValue = if (isChapterRead) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.secondaryContainer,
            label = "chapter_read_btn_bg",
          )
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = readBtnColor,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onToggleChapterRead(activeBook.id, activeBook.name, activeChapter.chapter, isChapterRead)
                }
                .padding(16.dp)
                .testTag("mark_chapter_read_button"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (isChapterRead) "Chapter Completed" else "Finished Reading?",
                  style = MaterialTheme.typography.titleMedium,
                  color = if (isChapterRead) MaterialTheme.colorScheme.onPrimary
                  else MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                  text = if (isChapterRead) "Logged toward your reading streak. Tap to undo."
                  else "Mark ${activeBook.name} ${activeChapter.chapter} as read today.",
                  style = MaterialTheme.typography.bodySmall,
                  color = if (isChapterRead) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                  else MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                )
              }
              Icon(
                painter = painterResource(
                  id = if (isChapterRead) R.drawable.ic_check_circle else R.drawable.ic_circle_outline
                ),
                contentDescription = if (isChapterRead) "Chapter marked read" else "Mark chapter read",
                tint = if (isChapterRead) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(28.dp),
              )
            }
          }

          Spacer(Modifier.height(14.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            OutlinedButton(
              onClick = { onRelativeChapter(-1) },
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("prev_chapter_button"),
            ) {
              Icon(
                painter = painterResource(id = R.drawable.ic_arrow_back),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text("Previous")
            }
            Button(
              onClick = { onRelativeChapter(1) },
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("next_chapter_button"),
            ) {
              Text("Next")
              Spacer(Modifier.width(6.dp))
              Icon(
                painter = painterResource(id = R.drawable.ic_arrow_forward),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            }
          }
          Spacer(Modifier.height(20.dp))
        }
      }
    }
  }

  if (showPickerSheet) {
    BookChapterPickerSheet(
      currentBookId = book.id,
      currentChapter = chapter.chapter,
      readChapterKeys = readChapterKeys,
      onSelect = { bId, cNum -> onSelectChapter(bId, cNum) },
      onDismiss = { showPickerSheet = false },
    )
  }

  if (showFontSheet) {
    ModalBottomSheet(
      onDismissRequest = { showFontSheet = false },
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = "Reader Typography",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "Typeface",
          style = MaterialTheme.typography.labelLarge,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          FilterChip(
            selected = settings.useSerif,
            onClick = { onSetUseSerif(true) },
            label = { Text("Editorial Serif (Lora)") },
            modifier = Modifier.heightIn(min = 48.dp),
          )
          FilterChip(
            selected = !settings.useSerif,
            onClick = { onSetUseSerif(false) },
            label = { Text("Clean Sans") },
            modifier = Modifier.heightIn(min = 48.dp),
          )
        }
        Text(
          text = "Font Size: ${settings.fontSizeSp.toInt()}sp",
          style = MaterialTheme.typography.labelLarge,
        )
        Slider(
          value = settings.fontSizeSp,
          onValueChange = onSetFontSize,
          valueRange = 14f..26f,
          steps = 5,
        )
      }
    }
  }

  val verseToEdit = selectedVerse
  if (verseToEdit != null) {
    val verseKey = "${book.id}_${chapter.chapter}_${verseToEdit.number}"
    VerseActionBottomSheet(
      bookName = book.name,
      chapter = chapter.chapter,
      verse = verseToEdit,
      existingHighlight = highlightsMap[verseKey],
      existingNotes = notesByVerseKey[verseKey].orEmpty(),
      onDismiss = { selectedVerse = null },
      onSelectHighlight = { colorId ->
        onSetHighlight(book.id, book.name, chapter.chapter, verseToEdit.number, verseToEdit.text, colorId)
      },
      onSaveNote = { existingId, noteText ->
        onSaveNote(existingId, book.id, book.name, chapter.chapter, verseToEdit.number, verseToEdit.text, noteText)
        onShowMessage("Study note saved")
      },
      onDeleteNote = { id ->
        onDeleteNote(id)
        onShowMessage("Study note removed")
      },
      onSaveToPrayer = {
        onSaveVerseToPrayer("${book.name} ${chapter.chapter}:${verseToEdit.number}", verseToEdit.text)
        selectedVerse = null
        onShowMessage("Added verse to Prayer Journal")
      },
      onCopy = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = "\"${verseToEdit.text}\" — ${book.name} ${chapter.chapter}:${verseToEdit.number}"
        clipboard.setPrimaryClip(ClipData.newPlainText("Bible Verse", text))
        selectedVerse = null
        onShowMessage("Verse copied")
      },
      onShare = {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
          type = "text/plain"
          putExtra(Intent.EXTRA_TEXT, "\"${verseToEdit.text}\" — ${book.name} ${chapter.chapter}:${verseToEdit.number} (Selah Bible)")
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Verse"))
        selectedVerse = null
      },
    )
  }
}
