package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "selah_prefs")

enum class ThemeMode(val label: String) {
  SYSTEM("System"),
  LIGHT("Parchment"),
  DARK("Obsidian"),
}

data class ReaderSettings(
  val fontSizeSp: Float = 18f,
  val useSerif: Boolean = true,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val lastBookId: String = "psalms",
  val lastChapter: Int = 23,
  val dailyGoalChapters: Int = 2,
)

class PreferencesManager(private val context: Context) {
  private object Keys {
    val FONT_SIZE = floatPreferencesKey("reader_font_size")
    val USE_SERIF = booleanPreferencesKey("reader_use_serif")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LAST_BOOK_ID = stringPreferencesKey("last_book_id")
    val LAST_CHAPTER = intPreferencesKey("last_chapter")
    val DAILY_GOAL = intPreferencesKey("daily_goal_chapters")
  }

  val settingsFlow: Flow<ReaderSettings> = context.dataStore.data.map { prefs ->
    val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
    val themeMode = ThemeMode.entries.firstOrNull { it.name == modeName } ?: ThemeMode.SYSTEM
    ReaderSettings(
      fontSizeSp = (prefs[Keys.FONT_SIZE] ?: 18f).coerceIn(14f, 26f),
      useSerif = prefs[Keys.USE_SERIF] ?: true,
      themeMode = themeMode,
      lastBookId = prefs[Keys.LAST_BOOK_ID] ?: "psalms",
      lastChapter = prefs[Keys.LAST_CHAPTER] ?: 23,
      dailyGoalChapters = (prefs[Keys.DAILY_GOAL] ?: 2).coerceIn(1, 10),
    )
  }

  suspend fun setFontSize(sizeSp: Float) {
    context.dataStore.edit { it[Keys.FONT_SIZE] = sizeSp.coerceIn(14f, 26f) }
  }

  suspend fun setUseSerif(useSerif: Boolean) {
    context.dataStore.edit { it[Keys.USE_SERIF] = useSerif }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setLastRead(bookId: String, chapter: Int) {
    context.dataStore.edit {
      it[Keys.LAST_BOOK_ID] = bookId
      it[Keys.LAST_CHAPTER] = chapter
    }
  }

  suspend fun setDailyGoal(chapters: Int) {
    context.dataStore.edit { it[Keys.DAILY_GOAL] = chapters.coerceIn(1, 10) }
  }
}
