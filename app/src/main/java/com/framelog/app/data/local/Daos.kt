package com.framelog.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaItemDao {
    @Query("SELECT * FROM media_items ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items ORDER BY updatedAt DESC")
    suspend fun getAll(): List<MediaItemEntity>

    @Query("SELECT * FROM media_items WHERE id = :id")
    fun observeById(id: Long): Flow<MediaItemEntity?>

    @Query("SELECT * FROM media_items WHERE id = :id")
    suspend fun getById(id: Long): MediaItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: MediaItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MediaItemEntity>)

    @Update
    suspend fun update(item: MediaItemEntity)

    @Delete
    suspend fun delete(item: MediaItemEntity)

    @Query("DELETE FROM media_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM media_items")
    suspend fun deleteAll()
}

@Dao
interface SeasonDao {
    @Query("SELECT * FROM seasons ORDER BY mediaId ASC, seasonNumber ASC")
    fun observeAll(): Flow<List<SeasonEntity>>

    @Query("SELECT * FROM seasons ORDER BY mediaId ASC, seasonNumber ASC")
    suspend fun getAll(): List<SeasonEntity>

    @Query("SELECT * FROM seasons WHERE mediaId = :mediaId ORDER BY seasonNumber ASC")
    fun observeForMedia(mediaId: Long): Flow<List<SeasonEntity>>

    @Query("SELECT * FROM seasons WHERE mediaId = :mediaId ORDER BY seasonNumber ASC")
    suspend fun getForMedia(mediaId: Long): List<SeasonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(season: SeasonEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(seasons: List<SeasonEntity>)

    @Update
    suspend fun update(season: SeasonEntity)

    @Query("DELETE FROM seasons WHERE id = :seasonId")
    suspend fun deleteById(seasonId: Long)

    @Query("DELETE FROM seasons WHERE mediaId = :mediaId AND seasonNumber = :seasonNumber")
    suspend fun deleteByMediaAndNumber(mediaId: Long, seasonNumber: Int)

    @Query("DELETE FROM seasons")
    suspend fun deleteAll()
}

@Dao
interface EpisodeProgressDao {
    @Query("SELECT * FROM episode_progress")
    fun observeAll(): Flow<List<EpisodeProgressEntity>>

    @Query("SELECT * FROM episode_progress")
    suspend fun getAll(): List<EpisodeProgressEntity>

    @Query("SELECT * FROM episode_progress WHERE mediaId = :mediaId")
    fun observeForMedia(mediaId: Long): Flow<List<EpisodeProgressEntity>>

    @Query("SELECT * FROM episode_progress WHERE mediaId = :mediaId")
    suspend fun getForMedia(mediaId: Long): List<EpisodeProgressEntity>

    @Query("SELECT * FROM episode_progress WHERE isWatched = 1 AND watchedDate LIKE :yearMonthPrefix || '%'")
    fun observeWatchedInMonth(yearMonthPrefix: String): Flow<List<EpisodeProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(episodes: List<EpisodeProgressEntity>)

    @Query("DELETE FROM episode_progress WHERE mediaId = :mediaId AND seasonNumber = :seasonNumber AND episodeNumber > :maxEpisode")
    suspend fun pruneBeyondEpisodeCount(mediaId: Long, seasonNumber: Int, maxEpisode: Int)

    @Query("DELETE FROM episode_progress WHERE mediaId = :mediaId AND seasonNumber = :seasonNumber")
    suspend fun deleteForSeason(mediaId: Long, seasonNumber: Int)

    @Query("DELETE FROM episode_progress")
    suspend fun deleteAll()
}

@Dao
interface DiaryNoteDao {
    @Query("SELECT * FROM diary_notes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<DiaryNoteEntity>>

    @Query("SELECT * FROM diary_notes ORDER BY createdAt DESC")
    suspend fun getAll(): List<DiaryNoteEntity>

    @Query("SELECT * FROM diary_notes WHERE mediaId = :mediaId ORDER BY createdAt DESC")
    fun observeForMedia(mediaId: Long): Flow<List<DiaryNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: DiaryNoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<DiaryNoteEntity>)

    @Update
    suspend fun update(note: DiaryNoteEntity)

    @Query("DELETE FROM diary_notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM diary_notes")
    suspend fun deleteAll()
}
