package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    VerseHighlightEntity::class,
    VerseNoteEntity::class,
    PrayerEntity::class,
    ReadingLogEntity::class,
    SermonProgressEntity::class,
    ReminderEntity::class,
    AppOpenDayEntity::class,
  ],
  version = 2,
  exportSchema = false,
)
abstract class SelahDatabase : RoomDatabase() {
  abstract fun highlightDao(): HighlightDao
  abstract fun noteDao(): NoteDao
  abstract fun prayerDao(): PrayerDao
  abstract fun readingLogDao(): ReadingLogDao
  abstract fun sermonProgressDao(): SermonProgressDao
  abstract fun reminderDao(): ReminderDao
  abstract fun appOpenDao(): AppOpenDao

  companion object {
    private val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          "CREATE TABLE IF NOT EXISTS `app_open_days` (`localDayIndex` INTEGER NOT NULL, `openedAt` INTEGER NOT NULL, PRIMARY KEY(`localDayIndex`))"
        )
      }
    }

    @Volatile
    private var INSTANCE: SelahDatabase? = null

    fun getInstance(context: Context): SelahDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          SelahDatabase::class.java,
          "selah_bible.db",
        )
          .addMigrations(MIGRATION_1_2)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
