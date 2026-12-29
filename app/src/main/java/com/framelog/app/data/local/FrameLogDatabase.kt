package com.framelog.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        MediaItemEntity::class,
        SeasonEntity::class,
        EpisodeProgressEntity::class,
        DiaryNoteEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class FrameLogDatabase : RoomDatabase() {
    abstract fun mediaItemDao(): MediaItemDao
    abstract fun seasonDao(): SeasonDao
    abstract fun episodeProgressDao(): EpisodeProgressDao
    abstract fun diaryNoteDao(): DiaryNoteDao

    companion object {
        @Volatile
        private var INSTANCE: FrameLogDatabase? = null

        fun getInstance(context: Context): FrameLogDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FrameLogDatabase::class.java,
                    "framelog.db"
                )
                    // Never use fallbackToDestructiveMigration() so app updates always preserve user data.
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
