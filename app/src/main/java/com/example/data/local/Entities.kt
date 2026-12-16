package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "verse_highlights")
data class VerseHighlightEntity(
  @PrimaryKey val verseKey: String,
  val bookId: String,
  val bookName: String,
  val chapter: Int,
  val verse: Int,
  val verseText: String,
  val colorId: String,
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "verse_notes")
data class VerseNoteEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val verseKey: String,
  val bookId: String,
  val bookName: String,
  val chapter: Int,
  val verse: Int,
  val verseText: String,
  val noteText: String,
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "prayers")
data class PrayerEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val body: String,
  val category: String,
  val linkedVerseRef: String? = null,
  val isAnswered: Boolean = false,
  val answeredNote: String? = null,
  val createdAt: Long = System.currentTimeMillis(),
  val answeredAt: Long? = null,
)

@Entity(tableName = "reading_logs")
data class ReadingLogEntity(
  @PrimaryKey val chapterKey: String,
  val bookId: String,
  val bookName: String,
  val chapter: Int,
  val localDayIndex: Long,
  val readAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "sermon_progress")
data class SermonProgressEntity(
  @PrimaryKey val sermonId: String,
  val isBookmarked: Boolean = false,
  val isCompleted: Boolean = false,
  val personalNotes: String = "",
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reminders")
data class ReminderEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val message: String,
  val hour: Int,
  val minute: Int,
  val isEnabled: Boolean = true,
  val category: String = "Scripture",
)

@Entity(tableName = "app_open_days")
data class AppOpenDayEntity(
  @PrimaryKey val localDayIndex: Long,
  val openedAt: Long = System.currentTimeMillis(),
)
