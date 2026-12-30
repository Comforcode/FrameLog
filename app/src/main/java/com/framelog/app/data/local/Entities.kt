package com.framelog.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
enum class MediaType {
    MOVIE,
    TV_SHOW
}

@Serializable
enum class WatchStatus(val label: String) {
    WATCHING("在看"),
    PLAN_TO_WATCH("想看"),
    COMPLETED("已看"),
    DROPPED("搁置")
}

@Serializable
@Entity(tableName = "media_items")
data class MediaItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val originalTitle: String = "",
    val mediaType: MediaType = MediaType.TV_SHOW,
    val watchStatus: WatchStatus = WatchStatus.WATCHING,
    val posterPath: String = "",
    val releaseYear: Int? = null,
    val rating: Float = 0f,
    val overallReview: String = "",
    val tags: String = "",
    val moodTag: String = "",
    val accentColorIndex: Int = 0,
    val tmdbId: Int? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val completedDate: String? = null
)

@Serializable
@Entity(
    tableName = "seasons",
    foreignKeys = [
        ForeignKey(
            entity = MediaItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["mediaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["mediaId", "seasonNumber"], unique = true)
    ]
)
data class SeasonEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mediaId: Long,
    val seasonNumber: Int,
    val title: String = "第 ${seasonNumber} 季",
    val episodeCount: Int = 12,
    val moodTag: String = ""
)

@Serializable
@Entity(
    tableName = "episode_progress",
    foreignKeys = [
        ForeignKey(
            entity = MediaItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["mediaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["mediaId", "seasonNumber", "episodeNumber"], unique = true),
        Index(value = ["watchedDate"])
    ]
)
data class EpisodeProgressEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mediaId: Long,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val isWatched: Boolean = true,
    val watchedAt: Long? = System.currentTimeMillis(),
    val watchedDate: String? = null,
    val moodTag: String = ""
)

@Serializable
@Entity(
    tableName = "diary_notes",
    foreignKeys = [
        ForeignKey(
            entity = MediaItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["mediaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["mediaId"]),
        Index(value = ["noteDate"])
    ]
)
data class DiaryNoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mediaId: Long,
    val seasonNumber: Int? = null,
    val episodeNumber: Int? = null,
    val content: String,
    val imagePaths: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val noteDate: String
)
