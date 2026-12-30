package com.framelog.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        MediaItemEntity::class,
        SeasonEntity::class,
        EpisodeProgressEntity::class,
        DiaryNoteEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class FrameLogDatabase : RoomDatabase() {
    abstract fun mediaItemDao(): MediaItemDao
    abstract fun seasonDao(): SeasonDao
    abstract fun episodeProgressDao(): EpisodeProgressDao
    abstract fun diaryNoteDao(): DiaryNoteDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE seasons ADD COLUMN moodTag TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE episode_progress ADD COLUMN moodTag TEXT NOT NULL DEFAULT ''")
            }
        }

        @Volatile
        private var INSTANCE: FrameLogDatabase? = null

        fun getInstance(context: Context): FrameLogDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FrameLogDatabase::class.java,
                    "framelog.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    // Never use fallbackToDestructiveMigration() so app updates always preserve user data.
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
