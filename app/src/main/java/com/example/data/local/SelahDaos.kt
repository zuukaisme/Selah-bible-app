package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HighlightDao {
  @Query("SELECT * FROM verse_highlights ORDER BY updatedAt DESC")
  fun observeAll(): Flow<List<VerseHighlightEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(highlight: VerseHighlightEntity)

  @Query("DELETE FROM verse_highlights WHERE verseKey = :verseKey")
  suspend fun deleteByKey(verseKey: String)
}

@Dao
interface NoteDao {
  @Query("SELECT * FROM verse_notes ORDER BY updatedAt DESC")
  fun observeAll(): Flow<List<VerseNoteEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(note: VerseNoteEntity)

  @Query("DELETE FROM verse_notes WHERE id = :id")
  suspend fun deleteById(id: Long)
}

@Dao
interface PrayerDao {
  @Query("SELECT * FROM prayers ORDER BY isAnswered ASC, createdAt DESC")
  fun observeAll(): Flow<List<PrayerEntity>>

  @Query("SELECT COUNT(*) FROM prayers")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(prayer: PrayerEntity): Long

  @Update
  suspend fun update(prayer: PrayerEntity)

  @Query("DELETE FROM prayers WHERE id = :id")
  suspend fun deleteById(id: Long)
}

@Dao
interface ReadingLogDao {
  @Query("SELECT * FROM reading_logs ORDER BY readAt DESC")
  fun observeAll(): Flow<List<ReadingLogEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(log: ReadingLogEntity)

  @Query("DELETE FROM reading_logs WHERE chapterKey = :chapterKey")
  suspend fun deleteByKey(chapterKey: String)
}

@Dao
interface SermonProgressDao {
  @Query("SELECT * FROM sermon_progress")
  fun observeAll(): Flow<List<SermonProgressEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(progress: SermonProgressEntity)
}

@Dao
interface ReminderDao {
  @Query("SELECT * FROM reminders ORDER BY hour ASC, minute ASC")
  fun observeAll(): Flow<List<ReminderEntity>>

  @Query("SELECT COUNT(*) FROM reminders")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(reminder: ReminderEntity): Long

  @Update
  suspend fun update(reminder: ReminderEntity)

  @Query("DELETE FROM reminders WHERE id = :id")
  suspend fun deleteById(id: Long)
}

@Dao
interface AppOpenDao {
  @Query("SELECT * FROM app_open_days ORDER BY localDayIndex DESC")
  fun observeAll(): Flow<List<AppOpenDayEntity>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertIfAbsent(day: AppOpenDayEntity)
}
