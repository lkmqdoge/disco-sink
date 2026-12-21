package com.example.discosink.data

import android.app.Application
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

    suspend fun queryTacks(): List<Song> = withContext(Dispatchers.IO) {
        val collection = if (Build.VERSION.SDK_INT >= 29)
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        else
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION
        )

        // select only music tracks
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 " +
                "AND ${MediaStore.Audio.Media.DURATION} >= 30000"
        val sort = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        val result = mutableListOf<Song>()

        context.contentResolver.query(collection, projection, selection, null, sort)?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                val artist = c.getString(artistCol)
                    ?.takeIf { it != MediaStore.UNKNOWN_STRING } ?: "UNKNOWN"

                result += Song(
                    id = id,
                    title = c.getString(titleCol) ?: "NO NAME",
                    artist = artist,
                    durationMs = c.getLong(durCol),
                    uri = ContentUris.withAppendedId(collection, id)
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