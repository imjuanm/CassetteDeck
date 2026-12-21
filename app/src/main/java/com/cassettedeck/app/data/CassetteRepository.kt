package com.cassettedeck.app.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

/**
 * Persists the user's cassette library to private app storage as JSON and copies
 * gallery-selected cover images into internal storage so URIs never expire.
 */
class CassetteRepository(private val context: Context) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val storageFile: File
        get() = File(context.filesDir, "cassette_library.json")

    private val coversDir: File
        get() = File(context.filesDir, "covers").apply {
            if (!exists()) mkdirs()
        }

    suspend fun loadAlbums(): List<CassetteAlbum> = withContext(Dispatchers.IO) {
        val file = storageFile
        if (!file.exists()) return@withContext emptyList()
        runCatching {
            json.decodeFromString<List<CassetteAlbum>>(file.readText())
        }.getOrElse { emptyList() }
    }

    suspend fun saveAlbums(albums: List<CassetteAlbum>) = withContext(Dispatchers.IO) {
        val tempFile = File(context.filesDir, "cassette_library.json.tmp")
        tempFile.writeText(json.encodeToString(albums))
        tempFile.renameTo(storageFile)
    }

    /**
     * Copies an image chosen from the Android Photo Picker into internal storage
     * and returns its absolute file path.
     */
    suspend fun importCoverImage(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = "cover_${UUID.randomUUID()}.jpg"
            val destFile = File(coversDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@runCatching null
            destFile.absolutePath
        }.getOrNull()
    }

    suspend fun deleteLocalCoverIfOwned(coverSource: String) = withContext(Dispatchers.IO) {
        if (coverSource.startsWith(coversDir.absolutePath)) {
            runCatching { File(coverSource).delete() }
        }
    }
}
