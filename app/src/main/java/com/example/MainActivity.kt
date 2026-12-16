package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.ThemeMode
import com.example.ui.AppTab
import com.example.ui.SelahViewModel
import com.example.ui.screens.BibleReaderScreen
import com.example.ui.screens.JournalAndSettingsScreen
import com.example.ui.screens.PrayersScreen
import com.example.ui.screens.SermonsScreen
import com.example.ui.screens.StreakHistoryDialog
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.SelahBibleTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val context = LocalContext.current
      val vm: SelahViewModel = viewModel(factory = SelahViewModel.factory(context))
      val settings by vm.settings.collectAsStateWithLifecycle()

      val lifecycleOwner = LocalLifecycleOwner.current
      DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
          if (event == Lifecycle.Event.ON_START) {
            vm.recordAppOpenToday()
          }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
      }

      val darkTheme = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
      }

      SelahBibleTheme(darkTheme = darkTheme) {
        SelahAppShell(vm = vm)
      }
    }
  }
}

@Composable
private fun SelahAppShell(vm: SelahViewModel) {
  val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
  val currentBookId by vm.currentBookId.collectAsStateWithLifecycle()
  val currentChapter by vm.currentChapter.collectAsStateWithLifecycle()
  val selectedSermonId by vm.selectedSermonId.collectAsStateWithLifecycle()
  val settings by vm.settings.collectAsStateWithLifecycle()
  val streak by vm.streakSummary.collectAsStateWithLifecycle()
  val highlights by vm.highlights.collectAsStateWithLifecycle()
  val highlightsMap by vm.highlightsMap.collectAsStateWithLifecycle()
  val notes by vm.notes.collectAsStateWithLifecycle()
  val notesByVerseKey by vm.notesByVerseKey.collectAsStateWithLifecycle()
  val readChapterKeys by vm.readChapterKeys.collectAsStateWithLifecycle()
  val prayers by vm.prayers.collectAsStateWithLifecycle()
  val sermonProgressMap by vm.sermonProgressMap.collectAsStateWithLifecycle()
  val reminders by vm.reminders.collectAsStateWithLifecycle()
  val narrationState by vm.narrationState.collectAsStateWithLifecycle()
  val isBibleLoaded by vm.isBibleLoaded.collectAsStateWithLifecycle()

  var showStreakDialog by remember { mutableStateOf(false) }

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val showMessage: (String) -> Unit = { msg ->
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(msg)
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useRail) {
          SelahEditorialBottomBar(
            selectedTab = selectedTab,
            onSelectTab = { vm.selectTab(it) },
          )
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail) {
          SelahEditorialSideRail(
            selectedTab = selectedTab,
            onSelectTab = { vm.selectTab(it) },
          )
        }

        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.TopCenter,
        ) {
          AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "main_tab_content",
            modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 760.dp),
          ) { tab ->
            when (tab) {
              AppTab.TODAY -> TodayScreen(
                streak = streak,
                settings = settings,
                readChapterKeys = readChapterKeys,
                narrationState = narrationState,
                isBibleLoaded = isBibleLoaded,
                onStreakClick = { showStreakDialog = true },
                onOpenChapter = { bId, ch -> vm.openChapter(bId, ch) },
                onTogglePlanStepRead = { bId, bName, ch, currentlyRead ->
                  vm.toggleChapterRead(bId, bName, ch, currentlyRead)
                },
                onSaveVerseAsPrayer = { title, body ->
                  vm.addPrayer(title, body, "Praise", title.removePrefix("Prayer on "))
                  showMessage("Saved verse to Prayer Journal")
                },
                onToggleListen = { id, text -> vm.toggleNarration(id, text) },
              )

              AppTab.READ -> BibleReaderScreen(
                currentBookId = currentBookId,
                currentChapterNumber = currentChapter,
                settings = settings,
                streakDays = streak.currentStreakDays,
                openedToday = streak.openedToday,
                isBibleLoaded = isBibleLoaded,
                highlightsMap = highlightsMap,
                notesByVerseKey = notesByVerseKey,
                readChapterKeys = readChapterKeys,
                narrationState = narrationState,
                onStreakClick = { showStreakDialog = true },
                onSelectChapter = { bId, ch -> vm.openChapter(bId, ch, switchToReader = false) },
                onRelativeChapter = { delta -> vm.navigateRelativeChapter(delta) },
                onToggleChapterRead = { bId, bName, ch, currentlyRead ->
                  vm.toggleChapterRead(bId, bName, ch, currentlyRead)
                  if (!currentlyRead) showMessage("Chapter logged as read!")
                },
                onSetHighlight = { bId, bName, ch, v, txt, colorId ->
                  vm.setHighlight(bId, bName, ch, v, txt, colorId)
                },
                onSaveNote = { id, bId, bName, ch, v, txt, note ->
                  vm.saveNote(id, bId, bName, ch, v, txt, note)
                },
                onDeleteNote = { id -> vm.deleteNote(id) },
                onSaveVerseToPrayer = { ref, text ->
                  vm.addPrayer("Prayer on $ref", text, "Guidance", ref)
                },
                onSetFontSize = { vm.setFontSize(it) },
                onSetUseSerif = { vm.setUseSerif(it) },
                onToggleListen = { id, text -> vm.toggleNarration(id, text) },
                onShowMessage = showMessage,
              )

              AppTab.SERMONS -> SermonsScreen(
                selectedSermonId = selectedSermonId,
                sermonProgressMap = sermonProgressMap,
                narrationState = narrationState,
                onOpenSermon = { vm.openSermon(it) },
                onToggleBookmark = { vm.toggleSermonBookmark(it) },
                onToggleCompleted = { vm.toggleSermonCompleted(it) },
                onSaveSermonNotes = { id, notesText -> vm.saveSermonNotes(id, notesText) },
                onOpenScripture = { bId, ch -> vm.openChapter(bId, ch, switchToReader = true) },
                onToggleListen = { id, text -> vm.toggleNarration(id, text) },
                onShowMessage = showMessage,
              )

              AppTab.PRAYERS -> PrayersScreen(
                prayers = prayers,
                onAddPrayer = { title, body, category, ref ->
                  vm.addPrayer(title, body, category, ref)
                },
                onToggleAnswered = { prayer, note -> vm.togglePrayerAnswered(prayer, note) },
                onDeletePrayer = { vm.deletePrayer(it) },
                onShowMessage = showMessage,
              )

              AppTab.JOURNAL -> JournalAndSettingsScreen(
                highlights = highlights,
                notes = notes,
                reminders = reminders,
                settings = settings,
                onOpenVerseChapter = { bId, ch -> vm.openChapter(bId, ch, switchToReader = true) },
                onRemoveHighlight = { hl ->
                  vm.setHighlight(hl.bookId, hl.bookName, hl.chapter, hl.verse, hl.verseText, null)
                },
                onDeleteNote = { vm.deleteNote(it) },
                onToggleReminder = { vm.toggleReminder(it) },
                onSaveReminder = { existing, title, msg, h, m, cat, enabled ->
                  vm.saveReminder(existing, title, msg, h, m, cat, enabled)
                },
                onDeleteReminder = { vm.deleteReminder(it) },
                onTestReminder = { vm.sendReminderPreview(it) },
                onSetThemeMode = { vm.setThemeMode(it) },
                onSetDailyGoal = { vm.setDailyGoal(it) },
                onSetFontSize = { vm.setFontSize(it) },
                onSetUseSerif = { vm.setUseSerif(it) },
                onShowMessage = showMessage,
              )
            }
          }
        }
      }
    }
  }

  if (showStreakDialog) {
    StreakHistoryDialog(
      streak = streak,
      highlightsCount = highlights.size,
      notesCount = notes.size,
      onDismiss = { showStreakDialog = false },
    )
  }
}

@Composable
private fun SelahEditorialBottomBar(
  selectedTab: AppTab,
  onSelectTab: (AppTab) -> Unit,
) {
  val tabs = AppTab.entries
  val selectedIdx = tabs.indexOf(selectedTab).coerceAtLeast(0)

  Surface(
    color = MaterialTheme.colorScheme.background,
    tonalElevation = 0.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
      HorizontalDivider(
        thickness = 0.75.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
      )
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp),
      ) {
        val tabWidth = maxWidth / tabs.size
        val barWidth = 22.dp
        val indicatorOffset by animateDpAsState(
          targetValue = tabWidth * selectedIdx + (tabWidth - barWidth) / 2f,
          animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
          ),
          label = "bottom_bar_rule_offset",
        )

        Box(
          modifier = Modifier
            .offset(x = indicatorOffset)
            .width(barWidth)
            .height(2.5.dp)
            .clip(RoundedCornerShape(bottomStart = 2.dp, bottomEnd = 2.dp))
            .background(MaterialTheme.colorScheme.secondary)
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          tabs.forEach { tab ->
            val selected = selectedTab == tab
            val contentColor by animateColorAsState(
              targetValue = if (selected) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
              },
              label = "bottom_tab_color",
            )

            Column(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 52.dp)
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                ) { onSelectTab(tab) }
                .padding(vertical = 4.dp)
                .testTag("nav_tab_${tab.name.lowercase()}"),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Icon(
                painter = painterResource(id = tabIconRes(tab, selected)),
                contentDescription = tab.label,
                tint = contentColor,
                modifier = Modifier.size(22.dp),
              )
              Spacer(Modifier.height(3.dp))
              Text(
                text = tab.label,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 10.5.sp,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  letterSpacing = 0.3.sp,
                ),
                color = contentColor,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SelahEditorialSideRail(
  selectedTab: AppTab,
  onSelectTab: (AppTab) -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 0.dp,
    modifier = Modifier.fillMaxHeight(),
  ) {
    Row(modifier = Modifier.fillMaxHeight()) {
      Column(
        modifier = Modifier
          .width(84.dp)
          .fillMaxHeight()
          .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        AppTab.entries.forEach { tab ->
          val selected = selectedTab == tab
          val contentColor by animateColorAsState(
            targetValue = if (selected) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
            },
            label = "side_rail_color",
          )
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 56.dp)
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
              ) { onSelectTab(tab) }
              .padding(vertical = 6.dp)
              .testTag("nav_rail_${tab.name.lowercase()}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              painter = painterResource(id = tabIconRes(tab, selected)),
              contentDescription = tab.label,
              tint = contentColor,
              modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = tab.label,
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              ),
              color = contentColor,
              maxLines = 1,
            )
          }
        }
      }
      Box(
        modifier = Modifier
          .width(0.75.dp)
          .fillMaxHeight()
          .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
      )
    }
  }
}

@DrawableRes
private fun tabIconRes(tab: AppTab, selected: Boolean): Int = when (tab) {
  AppTab.TODAY -> if (selected) R.drawable.ic_tab_today_selected else R.drawable.ic_tab_today
  AppTab.READ -> if (selected) R.drawable.ic_tab_bible_selected else R.drawable.ic_tab_bible
  AppTab.SERMONS -> if (selected) R.drawable.ic_tab_sermons_selected else R.drawable.ic_tab_sermons
  AppTab.PRAYERS -> if (selected) R.drawable.ic_tab_prayers_selected else R.drawable.ic_tab_prayers
  AppTab.JOURNAL -> if (selected) R.drawable.ic_tab_journal_selected else R.drawable.ic_tab_journal
}
