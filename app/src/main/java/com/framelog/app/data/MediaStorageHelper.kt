package com.framelog.app.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class MediaStorageHelper(private val context: Context) {

    val mediaRootDir: File
        get() = File(context.filesDir, "media").apply { mkdirs() }

    private val postersDir: File
        get() = File(mediaRootDir, "posters").apply { mkdirs() }

    private val stillsDir: File
        get() = File(mediaRootDir, "stills").apply { mkdirs() }

    suspend fun copyPosterFromUri(uri: Uri): String? = copyUriToDir(uri, postersDir, "poster")

    suspend fun copyStillFromUri(uri: Uri): String? = copyUriToDir(uri, stillsDir, "still")

    private suspend fun copyUriToDir(uri: Uri, dir: File, prefix: String): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val ext = context.contentResolver.getType(uri)
                    ?.substringAfter('/')
                    ?.substringBefore(';')
                    ?.takeIf { it.length in 2..5 }
                    ?: "jpg"
                val fileName = "${prefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.$ext"
                val destFile = File(dir, fileName)
                context.contentResolver.openInputStream(uri)?.use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null
                destFile.absolutePath
            }.getOrNull()
        }

    fun parseImagePaths(encoded: String): List<String> {
        if (encoded.isBlank()) return emptyList()
        return encoded.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    }

    fun encodeImagePaths(paths: List<String>): String =
        paths.map { it.trim() }.filter { it.isNotEmpty() }.joinToString("|")
}
