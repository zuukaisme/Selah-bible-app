package com.example.data.content

import android.content.Context
import android.util.JsonReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.InputStreamReader

enum class Testament(val label: String) {
  OLD("Old Testament"),
  NEW("New Testament"),
}

data class BibleVerse(
  val number: Int,
  val text: String,
)

data class BibleChapter(
  val bookId: String,
  val chapter: Int,
  val title: String,
  val verses: List<BibleVerse>,
)

data class BibleBook(
  val id: String,
  val name: String,
  val shortName: String,
  val testament: Testament,
  val category: String,
  val chapters: List<BibleChapter>,
)

data class VerseOfTheDay(
  val bookId: String,
  val bookName: String,
  val chapter: Int,
  val verse: Int,
  val text: String,
  val reflection: String,
)

data class ReadingPlanStep(
  val bookId: String,
  val bookName: String,
  val chapter: Int,
  val subtitle: String,
) {
  val chapterKey: String get() = "${bookId}_${chapter}"
}

data class ReadingPlan(
  val id: String,
  val title: String,
  val description: String,
  val durationLabel: String,
  val steps: List<ReadingPlanStep>,
)

object BibleCatalog {
  private val _isLoaded = MutableStateFlow(false)
  val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

  @Volatile
  var books: List<BibleBook> = fallbackInitialBooks()
    private set

  private val idAliases = mapOf(
    "corinthians1" to "1corinthians",
    "corinthians2" to "2corinthians",
    "samuel1" to "1samuel",
    "samuel2" to "2samuel",
    "kings1" to "1kings",
    "kings2" to "2kings",
    "chronicles1" to "1chronicles",
    "chronicles2" to "2chronicles",
    "thessalonians1" to "1thessalonians",
    "thessalonians2" to "2thessalonians",
    "timothy1" to "1timothy",
    "timothy2" to "2timothy",
    "peter1" to "1peter",
    "peter2" to "2peter",
    "john1" to "1john",
    "john2" to "2john",
    "john3" to "3john",
  )

  suspend fun ensureLoaded(context: Context) {
    if (_isLoaded.value) return
    val parsed = withContext(Dispatchers.IO) {
      parseKjvAssets(context.applicationContext)
    }
    if (parsed.isNotEmpty()) {
      books = parsed
      _isLoaded.value = true
    }
  }

  private fun parseKjvAssets(context: Context): List<BibleBook> {
    val result = mutableListOf<BibleBook>()
    context.assets.open("bible_kjv.json").use { input ->
      JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
        reader.beginArray()
        var bookIndex = 0
        while (reader.hasNext()) {
          var abbrev = ""
          var name = ""
          val rawChapters = mutableListOf<List<String>>()
          reader.beginObject()
          while (reader.hasNext()) {
            when (reader.nextName()) {
              "abbrev" -> abbrev = reader.nextString()
              "name" -> name = reader.nextString()
              "chapters" -> {
                reader.beginArray()
                while (reader.hasNext()) {
                  val versesList = mutableListOf<String>()
                  reader.beginArray()
                  while (reader.hasNext()) {
                    versesList.add(reader.nextString())
                  }
                  reader.endArray()
                  rawChapters.add(versesList)
                }
                reader.endArray()
              }
              else -> reader.skipValue()
            }
          }
          reader.endObject()

          val bookId = normalizeBookId(name)
          val testament = if (bookIndex < 39) Testament.OLD else Testament.NEW
          val category = categoryForBook(bookIndex)
          val chapters = rawChapters.mapIndexed { idx, verseStrings ->
            val chapterNum = idx + 1
            BibleChapter(
              bookId = bookId,
              chapter = chapterNum,
              title = "$name Chapter $chapterNum",
              verses = verseStrings.mapIndexed { vIdx, text ->
                BibleVerse(number = vIdx + 1, text = text)
              },
            )
          }
          result.add(
            BibleBook(
              id = bookId,
              name = name,
              shortName = abbrev.replaceFirstChar { it.uppercase() },
              testament = testament,
              category = category,
              chapters = chapters,
            )
          )
          bookIndex++
        }
        reader.endArray()
      }
    }
    return result
  }

  private fun normalizeBookId(name: String): String =
    name.lowercase().replace(" ", "")

  private fun categoryForBook(index: Int): String = when (index) {
    in 0..4 -> "Law"
    in 5..16 -> "History"
    in 17..21 -> "Poetry & Wisdom"
    in 22..26 -> "Major Prophets"
    in 27..38 -> "Minor Prophets"
    in 39..42 -> "Gospels"
    43 -> "History"
    in 44..56 -> "Pauline Epistles"
    in 57..64 -> "General Epistles"
    else -> "Prophecy"
  }

  fun findBook(bookId: String): BibleBook {
    val resolvedId = idAliases[bookId] ?: bookId
    return books.firstOrNull { it.id == resolvedId } ?: books.first()
  }

  fun findChapter(bookId: String, chapterNumber: Int): BibleChapter {
    val book = findBook(bookId)
    return book.chapters.firstOrNull { it.chapter == chapterNumber } ?: book.chapters.first()
  }

  fun searchVerses(query: String): List<Triple<BibleBook, BibleChapter, BibleVerse>> {
    val q = query.trim().lowercase()
    if (q.length < 2) return emptyList()
    val results = mutableListOf<Triple<BibleBook, BibleChapter, BibleVerse>>()
    for (book in books) {
      val bookLower = book.name.lowercase()
      for (chap in book.chapters) {
        val refMatch = "$bookLower ${chap.chapter}".contains(q)
        for (verse in chap.verses) {
          if (refMatch || verse.text.lowercase().contains(q)) {
            results.add(Triple(book, chap, verse))
            if (results.size >= 50) return results
          }
        }
      }
    }
    return results
  }

  val versesOfTheDay: List<VerseOfTheDay> = listOf(
    VerseOfTheDay(
      bookId = "psalms",
      bookName = "Psalms",
      chapter = 23,
      verse = 1,
      text = "The Lord is my shepherd; I shall not want. He maketh me to lie down in green pastures: he leadeth me beside the still waters.",
      reflection = "Before today rushes forward, breathe in the assurance that you are guided and cared for.",
    ),
    VerseOfTheDay(
      bookId = "philippians",
      bookName = "Philippians",
      chapter = 4,
      verse = 6,
      text = "Be careful for nothing; but in every thing by prayer and supplication with thanksgiving let your requests be made known unto God.",
      reflection = "Gratitude opens the door for peace that stands guard over both mind and heart.",
    ),
    VerseOfTheDay(
      bookId = "isaiah",
      bookName = "Isaiah",
      chapter = 40,
      verse = 31,
      text = "But they that wait upon the Lord shall renew their strength; they shall mount up with wings as eagles.",
      reflection = "Waiting in faith is never wasted; it is where quiet endurance is forged.",
    ),
    VerseOfTheDay(
      bookId = "proverbs",
      bookName = "Proverbs",
      chapter = 3,
      verse = 5,
      text = "Trust in the Lord with all thine heart; and lean not unto thine own understanding.",
      reflection = "Release the need to control every outcome and step forward in steady trust.",
    ),
    VerseOfTheDay(
      bookId = "john",
      bookName = "John",
      chapter = 15,
      verse = 5,
      text = "I am the vine, ye are the branches: He that abideth in me, and I in him, the same bringeth forth much fruit.",
      reflection = "Fruitfulness grows naturally from staying connected rather than striving alone.",
    ),
    VerseOfTheDay(
      bookId = "romans",
      bookName = "Romans",
      chapter = 8,
      verse = 38,
      text = "For I am persuaded, that neither death, nor life, nor angels, nor principalities, nor powers, nor things present, nor things to come, shall be able to separate us from the love of God.",
      reflection = "Nothing in your past, present, or tomorrow can outdistance steadfast grace.",
    ),
  )

  fun todayVerse(dayIndex: Long): VerseOfTheDay {
    val idx = ((dayIndex % versesOfTheDay.size) + versesOfTheDay.size).toInt() % versesOfTheDay.size
    return versesOfTheDay[idx]
  }

  val readingPlans: List<ReadingPlan> = listOf(
    ReadingPlan(
      id = "psalms_refuge",
      title = "Psalms of Refuge",
      description = "Anchor your spirit in peace, protection, and quiet confidence.",
      durationLabel = "7 Chapters",
      steps = listOf(
        ReadingPlanStep("psalms", "Psalms", 23, "The Shepherd's Care"),
        ReadingPlanStep("psalms", "Psalms", 27, "Courage in the Light"),
        ReadingPlanStep("psalms", "Psalms", 46, "Stillness & Refuge"),
        ReadingPlanStep("psalms", "Psalms", 91, "Shadow of the Almighty"),
        ReadingPlanStep("psalms", "Psalms", 103, "Crown of Steadfast Love"),
        ReadingPlanStep("psalms", "Psalms", 121, "Help from the Hills"),
        ReadingPlanStep("psalms", "Psalms", 139, "Known & Wonderfully Made"),
      ),
    ),
    ReadingPlan(
      id = "gospels_grace",
      title = "Walk with Jesus",
      description = "From the Sermon on the Mount to the Upper Room and Prodigal grace.",
      durationLabel = "6 Chapters",
      steps = listOf(
        ReadingPlanStep("matthew", "Matthew", 5, "The Beatitudes"),
        ReadingPlanStep("matthew", "Matthew", 6, "Prayer & Trust"),
        ReadingPlanStep("luke", "Luke", 15, "The Prodigal Welcome"),
        ReadingPlanStep("john", "John", 3, "Light & New Birth"),
        ReadingPlanStep("john", "John", 14, "The Comforter's Peace"),
        ReadingPlanStep("john", "John", 15, "Abiding in the Vine"),
      ),
    ),
    ReadingPlan(
      id = "wisdom_letters",
      title = "Wisdom & Steadfast Faith",
      description = "Timeless wisdom from Proverbs, Ecclesiastes, Paul, and James.",
      durationLabel = "6 Chapters",
      steps = listOf(
        ReadingPlanStep("proverbs", "Proverbs", 3, "Trust & Straight Paths"),
        ReadingPlanStep("ecclesiastes", "Ecclesiastes", 3, "A Time for Everything"),
        ReadingPlanStep("romans", "Romans", 8, "Life in the Spirit"),
        ReadingPlanStep("1corinthians", "1 Corinthians", 13, "The Way of Love"),
        ReadingPlanStep("philippians", "Philippians", 4, "Peace Beyond Measure"),
        ReadingPlanStep("james", "James", 1, "Wisdom in Trials"),
      ),
    ),
  )

  private fun fallbackInitialBooks(): List<BibleBook> = listOf(
    BibleBook(
      id = "psalms",
      name = "Psalms",
      shortName = "Ps",
      testament = Testament.OLD,
      category = "Poetry & Wisdom",
      chapters = listOf(
        BibleChapter(
          bookId = "psalms",
          chapter = 23,
          title = "Psalms Chapter 23",
          verses = listOf(
            BibleVerse(1, "The LORD is my shepherd; I shall not want."),
            BibleVerse(2, "He maketh me to lie down in green pastures: he leadeth me beside the still waters."),
            BibleVerse(3, "He restoreth my soul: he leadeth me in the paths of righteousness for his name's sake."),
            BibleVerse(4, "Yea, though I walk through the valley of the shadow of death, I will fear no evil: for thou art with me; thy rod and thy staff they comfort me."),
            BibleVerse(5, "Thou preparest a table before me in the presence of mine enemies: thou anointest my head with oil; my cup runneth over."),
            BibleVerse(6, "Surely goodness and mercy shall follow me all the days of my life: and I will dwell in the house of the LORD for ever."),
          ),
        )
      ),
    )
  )
}
