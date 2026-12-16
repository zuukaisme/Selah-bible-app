package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioNarrationManager
import com.example.audio.NarrationState
import com.example.data.content.BibleCatalog
import com.example.data.local.PreferencesManager
import com.example.data.local.PrayerEntity
import com.example.data.local.ReaderSettings
import com.example.data.local.ReadingLogEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.SelahDatabase
import com.example.data.local.SelahRepository
import com.example.data.local.SermonProgressEntity
import com.example.data.local.StreakSummary
import com.example.data.local.ThemeMode
import com.example.data.local.VerseHighlightEntity
import com.example.data.local.VerseNoteEntity
import com.example.reminders.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
  TODAY("Today"),
  READ("Bible"),
  SERMONS("Sermons"),
  PRAYERS("Prayers"),
  JOURNAL("Journal"),
}

class SelahViewModel(
  private val repository: SelahRepository,
  private val narrationManager: AudioNarrationManager,
  private val appContext: Context,
) : ViewModel() {

  private val _selectedTab = MutableStateFlow(AppTab.TODAY)
  val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

  private val _currentBookId = MutableStateFlow("psalms")
  val currentBookId: StateFlow<String> = _currentBookId.asStateFlow()

  private val _currentChapter = MutableStateFlow(23)
  val currentChapter: StateFlow<Int> = _currentChapter.asStateFlow()

  private val _selectedSermonId = MutableStateFlow<String?>(null)
  val selectedSermonId: StateFlow<String?> = _selectedSermonId.asStateFlow()

  val settings: StateFlow<ReaderSettings> = repository.settings.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = ReaderSettings(),
  )

  val streakSummary: StateFlow<StreakSummary> = repository.streakSummary.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = StreakSummary(),
  )

  val highlights: StateFlow<List<VerseHighlightEntity>> = repository.highlights.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = emptyList(),
  )

  val highlightsMap: StateFlow<Map<String, VerseHighlightEntity>> = repository.highlights
    .map { list -> list.associateBy { it.verseKey } }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = emptyMap(),
    )

  val notes: StateFlow<List<VerseNoteEntity>> = repository.notes.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = emptyList(),
  )

  val notesByVerseKey: StateFlow<Map<String, List<VerseNoteEntity>>> = repository.notes
    .map { list -> list.groupBy { it.verseKey } }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = emptyMap(),
    )

  val readChapterKeys: StateFlow<Set<String>> = repository.readingLogs
    .map { logs -> logs.map { it.chapterKey }.toSet() }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = emptySet(),
    )

  val readingLogs: StateFlow<List<ReadingLogEntity>> = repository.readingLogs.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = emptyList(),
  )

  val prayers: StateFlow<List<PrayerEntity>> = repository.prayers.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = emptyList(),
  )

  val sermonProgressMap: StateFlow<Map<String, SermonProgressEntity>> = repository.sermonProgress
    .map { list -> list.associateBy { it.sermonId } }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = emptyMap(),
    )

  val reminders: StateFlow<List<ReminderEntity>> = repository.reminders.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = emptyList(),
  )

  val narrationState: StateFlow<NarrationState> = narrationManager.state
  val isBibleLoaded: StateFlow<Boolean> = BibleCatalog.isLoaded

  init {
    viewModelScope.launch {
      repository.seedInitialDataIfEmpty()
      repository.recordAppOpenToday()
      val initial = repository.settings.first()
      _currentBookId.value = initial.lastBookId
      _currentChapter.value = initial.lastChapter
      BibleCatalog.ensureLoaded(appContext)
    }
  }

  fun recordAppOpenToday() {
    viewModelScope.launch {
      repository.recordAppOpenToday()
    }
  }

  fun selectTab(tab: AppTab) {
    _selectedTab.value = tab
    if (tab != AppTab.SERMONS) {
      _selectedSermonId.value = null
    }
  }

  fun openChapter(bookId: String, chapter: Int, switchToReader: Boolean = true) {
    val validChapter = BibleCatalog.findChapter(bookId, chapter)
    _currentBookId.value = validChapter.bookId
    _currentChapter.value = validChapter.chapter
    narrationManager.stop()
    if (switchToReader) {
      _selectedTab.value = AppTab.READ
    }
    viewModelScope.launch {
      repository.setLastRead(validChapter.bookId, validChapter.chapter)
    }
  }

  fun navigateRelativeChapter(delta: Int) {
    val book = BibleCatalog.findBook(_currentBookId.value)
    val index = book.chapters.indexOfFirst { it.chapter == _currentChapter.value }
    if (index == -1) return
    val nextIndex = index + delta
    if (nextIndex in book.chapters.indices) {
      openChapter(book.id, book.chapters[nextIndex].chapter, switchToReader = false)
    } else {
      val bookIndex = BibleCatalog.books.indexOfFirst { it.id == book.id }
      val nextBookIndex = bookIndex + delta
      if (nextBookIndex in BibleCatalog.books.indices) {
        val nextBook = BibleCatalog.books[nextBookIndex]
        val targetChap = if (delta > 0) nextBook.chapters.first() else nextBook.chapters.last()
        openChapter(nextBook.id, targetChap.chapter, switchToReader = false)
      }
    }
  }

  fun toggleChapterRead(bookId: String, bookName: String, chapter: Int, currentlyRead: Boolean) {
    viewModelScope.launch {
      repository.toggleChapterRead(bookId, bookName, chapter, !currentlyRead)
    }
  }

  fun setHighlight(
    bookId: String,
    bookName: String,
    chapter: Int,
    verse: Int,
    verseText: String,
    colorId: String?,
  ) {
    viewModelScope.launch {
      repository.setHighlight(bookId, bookName, chapter, verse, verseText, colorId)
    }
  }

  fun saveNote(
    existingId: Long = 0L,
    bookId: String,
    bookName: String,
    chapter: Int,
    verse: Int,
    verseText: String,
    noteText: String,
  ) {
    viewModelScope.launch {
      repository.saveNote(existingId, bookId, bookName, chapter, verse, verseText, noteText)
    }
  }

  fun deleteNote(id: Long) {
    viewModelScope.launch {
      repository.deleteNote(id)
    }
  }

  fun addPrayer(title: String, body: String, category: String, linkedVerseRef: String? = null) {
    val cleanTitle = title.trim()
    val cleanBody = body.trim()
    if (cleanTitle.isEmpty()) return
    viewModelScope.launch {
      repository.savePrayer(
        PrayerEntity(
          title = cleanTitle,
          body = cleanBody.ifEmpty { cleanTitle },
          category = category,
          linkedVerseRef = linkedVerseRef?.takeIf { it.isNotBlank() },
        )
      )
    }
  }

  fun updatePrayer(prayer: PrayerEntity) {
    viewModelScope.launch {
      repository.updatePrayer(prayer)
    }
  }

  fun togglePrayerAnswered(prayer: PrayerEntity, note: String? = null) {
    viewModelScope.launch {
      val nowAnswered = !prayer.isAnswered
      repository.updatePrayer(
        prayer.copy(
          isAnswered = nowAnswered,
          answeredNote = if (nowAnswered) note?.trim()?.takeIf { it.isNotEmpty() } else null,
          answeredAt = if (nowAnswered) System.currentTimeMillis() else null,
        )
      )
    }
  }

  fun deletePrayer(id: Long) {
    viewModelScope.launch {
      repository.deletePrayer(id)
    }
  }

  fun openSermon(sermonId: String?) {
    _selectedSermonId.value = sermonId
  }

  fun toggleSermonBookmark(sermonId: String) {
    viewModelScope.launch {
      repository.toggleSermonBookmark(sermonId, sermonProgressMap.value[sermonId])
    }
  }

  fun toggleSermonCompleted(sermonId: String) {
    viewModelScope.launch {
      repository.toggleSermonCompleted(sermonId, sermonProgressMap.value[sermonId])
    }
  }

  fun saveSermonNotes(sermonId: String, notes: String) {
    viewModelScope.launch {
      repository.saveSermonNotes(sermonId, notes, sermonProgressMap.value[sermonId])
    }
  }

  fun saveReminder(
    existing: ReminderEntity? = null,
    title: String,
    message: String,
    hour: Int,
    minute: Int,
    category: String,
    isEnabled: Boolean,
  ) {
    viewModelScope.launch {
      val cleanTitle = title.trim().ifEmpty { "Daily Selah Moment" }
      val cleanMsg = message.trim().ifEmpty { "Pause for Scripture and prayer." }
      if (existing == null) {
        val insertedId = repository.insertReminder(
          ReminderEntity(
            title = cleanTitle,
            message = cleanMsg,
            hour = hour,
            minute = minute,
            isEnabled = isEnabled,
            category = category,
          )
        )
        val created = ReminderEntity(insertedId, cleanTitle, cleanMsg, hour, minute, isEnabled, category)
        ReminderScheduler.schedule(appContext, created)
      } else {
        val updated = existing.copy(
          title = cleanTitle,
          message = cleanMsg,
          hour = hour,
          minute = minute,
          category = category,
          isEnabled = isEnabled,
        )
        repository.updateReminder(updated)
        ReminderScheduler.schedule(appContext, updated)
      }
    }
  }

  fun toggleReminder(reminder: ReminderEntity) {
    viewModelScope.launch {
      val updated = reminder.copy(isEnabled = !reminder.isEnabled)
      repository.updateReminder(updated)
      ReminderScheduler.schedule(appContext, updated)
    }
  }

  fun deleteReminder(reminder: ReminderEntity) {
    viewModelScope.launch {
      ReminderScheduler.cancel(appContext, reminder)
      repository.deleteReminder(reminder.id)
    }
  }

  fun sendReminderPreview(reminder: ReminderEntity) {
    ReminderScheduler.sendImmediatePreview(appContext, reminder)
  }

  fun setFontSize(sizeSp: Float) {
    viewModelScope.launch { repository.setFontSize(sizeSp) }
  }

  fun setUseSerif(useSerif: Boolean) {
    viewModelScope.launch { repository.setUseSerif(useSerif) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { repository.setThemeMode(mode) }
  }

  fun setDailyGoal(chapters: Int) {
    viewModelScope.launch { repository.setDailyGoal(chapters) }
  }

  fun toggleNarration(contentId: String, text: String) {
    narrationManager.toggleSpeak(contentId, text)
  }

  fun stopNarration() {
    narrationManager.stop()
  }

  override fun onCleared() {
    super.onCleared()
    narrationManager.release()
  }

  companion object {
    fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
      @Suppress("UNCHECKED_CAST")
      override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val appCtx = context.applicationContext
        val db = SelahDatabase.getInstance(appCtx)
        val prefs = PreferencesManager(appCtx)
        val repo = SelahRepository(db, prefs)
        val tts = AudioNarrationManager(appCtx)
        return SelahViewModel(repo, tts, appCtx) as T
      }
    }
  }
}
