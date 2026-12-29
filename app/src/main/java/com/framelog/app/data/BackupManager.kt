package com.framelog.app.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.framelog.app.data.local.DiaryNoteEntity
import com.framelog.app.data.local.EpisodeProgressEntity
import com.framelog.app.data.local.FrameLogDatabase
import com.framelog.app.data.local.MediaItemEntity
import com.framelog.app.data.local.SeasonEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

@Serializable
private data class FrameLogBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val mediaItems: List<MediaItemEntity> = emptyList(),
    val seasons: List<SeasonEntity> = emptyList(),
    val episodes: List<EpisodeProgressEntity> = emptyList(),
    val notes: List<DiaryNoteEntity> = emptyList()
)

class BackupManager(
    private val context: Context,
    private val db: FrameLogDatabase,
    private val storageHelper: MediaStorageHelper
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun exportToZipUri(targetUri: Uri): Int = withContext(Dispatchers.IO) {
        val mediaRoot = storageHelper.mediaRootDir
        val rootPrefix = mediaRoot.absolutePath

        fun toRelativePath(path: String): String {
            return if (path.startsWith(rootPrefix)) {
                "media/" + path.removePrefix(rootPrefix).trimStart('/', '\\').replace('\\', '/')
            } else path
        }

        val items = db.mediaItemDao().getAll().map {
            it.copy(posterPath = toRelativePath(it.posterPath))
        }
        val seasons = db.seasonDao().getAll()
        val episodes = db.episodeProgressDao().getAll()
        val notes = db.diaryNoteDao().getAll().map { note ->
            val relPaths = storageHelper.parseImagePaths(note.imagePaths).map(::toRelativePath)
            note.copy(imagePaths = storageHelper.encodeImagePaths(relPaths))
        }

        val payload = FrameLogBackupPayload(
            mediaItems = items,
            seasons = seasons,
            episodes = episodes,
            notes = notes
        )

        context.contentResolver.openOutputStream(targetUri)?.use { out ->
            ZipOutputStream(out).use { zos ->
                // 1. Write backup.json
                zos.putNextEntry(ZipEntry("backup.json"))
                zos.write(json.encodeToString(payload).toByteArray(Charsets.UTF_8))
                zos.closeEntry()

                // 2. Write local posters & stills under media/
                mediaRoot.walkTopDown().filter { it.isFile }.forEach { file ->
                    val rel = "media/" + file.relativeTo(mediaRoot).path.replace('\\', '/')
                    zos.putNextEntry(ZipEntry(rel))
                    file.inputStream().use { it.copyTo(zos) }
                    zos.closeEntry()
                }
            }
        } ?: throw IllegalStateException("无法打开导出文件")

        items.size
    }

    suspend fun importFromZipUri(sourceUri: Uri): Int = withContext(Dispatchers.IO) {
        val mediaRoot = storageHelper.mediaRootDir
        var payloadJson: String? = null

        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            ZipInputStream(input).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val name = entry.name
                    if (!entry.isDirectory) {
                        if (name == "backup.json") {
                            payloadJson = zis.bufferedReader(Charsets.UTF_8).readText()
                        } else if (name.startsWith("media/") && !name.contains("..")) {
                            val rel = name.removePrefix("media/")
                            val dest = File(mediaRoot, rel)
                            dest.parentFile?.mkdirs()
                            dest.outputStream().use { out -> zis.copyTo(out) }
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        } ?: throw IllegalStateException("无法读取备份文件")

        val rawJson = payloadJson ?: throw IllegalStateException("备份文件缺少 backup.json")
        val payload = json.decodeFromString<FrameLogBackupPayload>(rawJson)

        fun toAbsolutePath(path: String): String {
            return if (path.startsWith("media/")) {
                File(mediaRoot, path.removePrefix("media/")).absolutePath
            } else path
        }

        val restoredItems = payload.mediaItems.map {
            it.copy(posterPath = toAbsolutePath(it.posterPath))
        }
        val restoredNotes = payload.notes.map { note ->
            val absPaths = storageHelper.parseImagePaths(note.imagePaths).map(::toAbsolutePath)
            note.copy(imagePaths = storageHelper.encodeImagePaths(absPaths))
        }

        db.withTransaction {
            db.diaryNoteDao().deleteAll()
            db.episodeProgressDao().deleteAll()
            db.seasonDao().deleteAll()
            db.mediaItemDao().deleteAll()

            db.mediaItemDao().insertAll(restoredItems)
            db.seasonDao().insertAll(payload.seasons)
            db.episodeProgressDao().insertAll(payload.episodes)
            db.diaryNoteDao().insertAll(restoredNotes)
        }

        restoredItems.size
    }
}
