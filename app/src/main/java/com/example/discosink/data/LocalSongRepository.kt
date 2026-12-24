package com.example.discosink.data

import android.content.ContentUris
import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.os.Build
import android.provider.MediaStore
import android.util.Size
import androidx.collection.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext

class LocalSongRepository(private val context: Context) {
    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    private val coverCache = LruCache<Long, ImageBitmap>(50)
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    suspend fun refresh() {
        _songs.value = withContext(Dispatchers.IO) {
            queryTacks()
        }
    }

    suspend fun queryTacks(
        search: String = ""
    ): List<Song> = withContext(Dispatchers.IO) {
        val collection = if (Build.VERSION.SDK_INT >= 29)
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        else
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED
        )

        // select only music tracks
        val baseSelection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 " +
                "AND ${MediaStore.Audio.Media.DURATION} >= 30000"

        val selection: String
        val selectionArgs: Array<String>
        if (search.isBlank()) {
            selection = baseSelection
            selectionArgs = emptyArray()
        } else {
            selection = "$baseSelection AND ${MediaStore.Audio.Media.TITLE} LIKE ?"
            selectionArgs = arrayOf("%$search$")
        }

        val sort = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC" // why this fuckass ide marks this as an error
        val result = mutableListOf<Song>()

        context.contentResolver.query(
            collection,
            projection,
            selection,
            selectionArgs,
            sort
        )?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dateAddedCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)

            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                val artist = c.getString(artistCol)
                    ?.takeIf { it != MediaStore.UNKNOWN_STRING } ?: "UNKNOWN"

                result += Song(
                    id = id,
                    title = c.getString(titleCol) ?: "NO NAME",
                    artist = artist,
                    durationMs = c.getLong(durCol),
                    uri = ContentUris.withAppendedId(collection, id),
                    dateAdded = c.getLong(dateAddedCol) * 1000 // ms
                )
            }
        }
        result
    }

    suspend fun getCover(song: Song, size: Int = 256): ImageBitmap? {
        coverCache[song.id]?.let { return it }

        val bitmap = withContext(Dispatchers.IO) {
            try {
                if (Build.VERSION.SDK_INT >= 29) {
                    context.contentResolver.loadThumbnail(song.uri, Size(size, size), null)
                } else {
                    val r = MediaMetadataRetriever()
                    try {
                        r.setDataSource(context, song.uri)
                        r.embeddedPicture?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
                    } finally {
                        r.release()
                    }
                }
            } catch (e: Exception) {
                null
            }
        }?.asImageBitmap()

        bitmap?.let { coverCache.put(song.id, it) }
        return bitmap
    }
}