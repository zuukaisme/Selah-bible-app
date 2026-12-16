package com.example.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.Calendar
import java.util.TimeZone

data class StreakSummary(
  val currentStreakDays: Int = 0,
  val bestStreakDays: Int = 0,
  val totalDaysOpened: Int = 0,
  val chaptersReadToday: Int = 0,
  val totalChaptersRead: Int = 0,
  val openedToday: Boolean = false,
  val readToday: Boolean = false,
  val firstRecordedDayIndex: Long? = null,
  val openedDayIndices: Set<Long> = emptySet(),
  val readDayIndices: Set<Long> = emptySet(),
)

class SelahRepository(
  private val db: SelahDatabase,
  private val preferences: PreferencesManager,
) {
  val highlights: Flow<List<VerseHighlightEntity>> = db.highlightDao().observeAll()
  val notes: Flow<List<VerseNoteEntity>> = db.noteDao().observeAll()
  val prayers: Flow<List<PrayerEntity>> = db.prayerDao().observeAll()
  val readingLogs: Flow<List<ReadingLogEntity>> = db.readingLogDao().observeAll()
  val sermonProgress: Flow<List<SermonProgressEntity>> = db.sermonProgressDao().observeAll()
  val reminders: Flow<List<ReminderEntity>> = db.reminderDao().observeAll()
  val appOpenDays: Flow<List<AppOpenDayEntity>> = db.appOpenDao().observeAll()
  val settings: Flow<ReaderSettings> = preferences.settingsFlow

  val streakSummary: Flow<StreakSummary> = combine(appOpenDays, readingLogs) { opens, logs ->
    computeStreak(opens, logs)
  }

  suspend fun recordAppOpenToday() {
    db.appOpenDao().insertIfAbsent(
      AppOpenDayEntity(localDayIndex = currentLocalDayIndex())
    )
  }

  suspend fun seedInitialDataIfEmpty() {
    if (db.prayerDao().count() == 0) {
      db.prayerDao().insert(
        PrayerEntity(
          title = "Morning Gratitude & Peace",
          body = "Lord, anchor my mind in Your stillness before the day begins. Help me walk in patience and kindness.",
          category = "Gratitude",
          linkedVerseRef = "Psalm 23:1-3",
        )
      )
      db.prayerDao().insert(
        PrayerEntity(
          title = "Wisdom for Decisions Ahead",
          body = "Guide my steps and clarify what deserves my energy this week. Give me a discerning and steady heart.",
          category = "Guidance",
          linkedVerseRef = "Proverbs 3:5-6",
        )
      )
      db.prayerDao().insert(
        PrayerEntity(
          title = "Protection for Family & Friends",
          body = "Thank You for watching over the people I love. Surround our home with joy, health, and encouragement.",
          category = "Family",
          linkedVerseRef = "Psalm 121:7-8",
          isAnswered = true,
          answeredNote = "Everyone arrived safely and shared a wonderful dinner together.",
          answeredAt = System.currentTimeMillis() - 86_400_000L,
        )
      )
    }

    if (db.reminderDao().count() == 0) {
      db.reminderDao().insert(
        ReminderEntity(
          title = "Morning Scripture",
          message = "Start your morning with a chapter and keep your Selah reading streak alive.",
          hour = 7,
          minute = 30,
          isEnabled = false,
          category = "Scripture",
        )
      )
      db.reminderDao().insert(
        ReminderEntity(
          title = "Evening Examen & Prayer",
          message = "Pause to give thanks and bring today's prayers before God.",
          hour = 20,
          minute = 30,
          isEnabled = false,
          category = "Prayer",
        )
      )
    }
  }

  suspend fun setHighlight(
    bookId: String,
    bookName: String,
    chapter: Int,
    verse: Int,
    verseText: String,
    colorId: String?,
  ) {
    val key = "${bookId}_${chapter}_${verse}"
    if (colorId == null) {
      db.highlightDao().deleteByKey(key)
    } else {
      db.highlightDao().upsert(
        VerseHighlightEntity(
          verseKey = key,
          bookId = bookId,
          bookName = bookName,
          chapter = chapter,
          verse = verse,
          verseText = verseText,
          colorId = colorId,
        )
      )
    }
  }

  suspend fun saveNote(
    existingId: Long = 0L,
    bookId: String,
    bookName: String,
    chapter: Int,
    verse: Int,
    verseText: String,
    noteText: String,
  ) {
    val trimmed = noteText.trim()
    if (trimmed.isEmpty()) {
      if (existingId > 0L) db.noteDao().deleteById(existingId)
      return
    }
    db.noteDao().upsert(
      VerseNoteEntity(
        id = existingId,
        verseKey = "${bookId}_${chapter}_${verse}",
        bookId = bookId,
        bookName = bookName,
        chapter = chapter,
        verse = verse,
        verseText = verseText,
        noteText = trimmed,
      )
    )
  }

  suspend fun deleteNote(id: Long) = db.noteDao().deleteById(id)

  suspend fun toggleChapterRead(bookId: String, bookName: String, chapter: Int, markAsRead: Boolean) {
    val key = "${bookId}_${chapter}"
    if (markAsRead) {
      val today = currentLocalDayIndex()
      db.appOpenDao().insertIfAbsent(AppOpenDayEntity(localDayIndex = today))
      db.readingLogDao().upsert(
        ReadingLogEntity(
          chapterKey = key,
          bookId = bookId,
          bookName = bookName,
          chapter = chapter,
          localDayIndex = today,
        )
      )
    } else {
      db.readingLogDao().deleteByKey(key)
    }
  }

  suspend fun savePrayer(prayer: PrayerEntity): Long = db.prayerDao().insert(prayer)

  suspend fun updatePrayer(prayer: PrayerEntity) = db.prayerDao().update(prayer)

  suspend fun deletePrayer(id: Long) = db.prayerDao().deleteById(id)

  suspend fun toggleSermonBookmark(sermonId: String, current: SermonProgressEntity?) {
    val updated = (current ?: SermonProgressEntity(sermonId = sermonId)).copy(
      isBookmarked = !(current?.isBookmarked ?: false),
      updatedAt = System.currentTimeMillis(),
    )
    db.sermonProgressDao().upsert(updated)
  }

  suspend fun toggleSermonCompleted(sermonId: String, current: SermonProgressEntity?) {
    val updated = (current ?: SermonProgressEntity(sermonId = sermonId)).copy(
      isCompleted = !(current?.isCompleted ?: false),
      updatedAt = System.currentTimeMillis(),
    )
    db.sermonProgressDao().upsert(updated)
  }

  suspend fun saveSermonNotes(sermonId: String, notes: String, current: SermonProgressEntity?) {
    val updated = (current ?: SermonProgressEntity(sermonId = sermonId)).copy(
      personalNotes = notes,
      updatedAt = System.currentTimeMillis(),
    )
    db.sermonProgressDao().upsert(updated)
  }

  suspend fun insertReminder(reminder: ReminderEntity): Long = db.reminderDao().insert(reminder)

  suspend fun updateReminder(reminder: ReminderEntity) = db.reminderDao().update(reminder)

  suspend fun deleteReminder(id: Long) = db.reminderDao().deleteById(id)

  suspend fun setFontSize(sizeSp: Float) = preferences.setFontSize(sizeSp)
  suspend fun setUseSerif(useSerif: Boolean) = preferences.setUseSerif(useSerif)
  suspend fun setThemeMode(mode: ThemeMode) = preferences.setThemeMode(mode)
  suspend fun setLastRead(bookId: String, chapter: Int) = preferences.setLastRead(bookId, chapter)
  suspend fun setDailyGoal(chapters: Int) = preferences.setDailyGoal(chapters)

  private fun computeStreak(
    opens: List<AppOpenDayEntity>,
    logs: List<ReadingLogEntity>,
  ): StreakSummary {
    val today = currentLocalDayIndex()
    val readDays = logs.map { it.localDayIndex }.toSet()
    val openedDays = (opens.map { it.localDayIndex } + readDays).toSet()

    val openedToday = today in openedDays
    val readToday = today in readDays
    val chaptersToday = logs.count { it.localDayIndex == today }

    // Consecutive days opened up to today; if yesterday was missed, streak resets (1 today, or 0 if not opened today).
    var currentStreak = 0
    var cursor = if (openedToday) today else today - 1
    while (cursor in openedDays) {
      currentStreak++
      cursor--
    }

    val sortedDays = openedDays.sorted()
    var bestStreak = 0
    var run = 0
    var prevDay: Long? = null
    for (day in sortedDays) {
      run = if (prevDay != null && day == prevDay + 1L) run + 1 else 1
      if (run > bestStreak) bestStreak = run
      prevDay = day
    }

    return StreakSummary(
      currentStreakDays = currentStreak,
      bestStreakDays = maxOf(bestStreak, currentStreak),
      totalDaysOpened = openedDays.size,
      chaptersReadToday = chaptersToday,
      totalChaptersRead = logs.size,
      openedToday = openedToday,
      readToday = readToday,
      firstRecordedDayIndex = sortedDays.firstOrNull(),
      openedDayIndices = openedDays,
      readDayIndices = readDays,
    )
  }

  companion object {
    fun currentLocalDayIndex(timeMillis: Long = System.currentTimeMillis()): Long {
      val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
      return dayIndexFromCalendar(
        year = cal.get(Calendar.YEAR),
        monthZeroBased = cal.get(Calendar.MONTH),
        dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
      )
    }

    fun dayIndexFromCalendar(year: Int, monthZeroBased: Int, dayOfMonth: Int): Long {
      val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(year, monthZeroBased, dayOfMonth, 0, 0, 0)
      }
      return utcCal.timeInMillis / 86_400_000L
    }
  }
}
