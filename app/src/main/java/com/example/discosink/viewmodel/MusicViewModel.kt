package com.example.discosink.viewmodel

import android.app.Application
import android.content.ComponentName
import androidx.annotation.OptIn
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.discosink.data.LocalSongRepository
import com.example.discosink.data.Song
import com.example.discosink.service.PlaybackService
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.launch

class MusicViewModel @OptIn(UnstableApi::class) constructor
    (application: Application) : AndroidViewModel(application) {
    private val repository = LocalSongRepository(application)

    var tracks = mutableStateOf<List<Song>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var currentMusicTrackIndex by mutableStateOf(0)
        private set

    var isPlaying by mutableStateOf(false)
        private set

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            this@MusicViewModel.isPlaying = isPlaying
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            controller?.let { currentMusicTrackIndex = it.currentMediaItemIndex }
        }
    }

    init {
        val app = getApplication<Application>()
        val token = SessionToken(app, ComponentName(app, PlaybackService::class.java))
        val future = MediaController.Builder(app, token).buildAsync()
        controllerFuture = future

        future.addListener({
            val c = future.get()
            controller = c
            c.addListener(listener)
            isPlaying = c.isPlaying
            currentMusicTrackIndex = c.currentMediaItemIndex
            applyPlaylist()
        }, ContextCompat.getMainExecutor(app))
    }

    fun loadLocalTracks() {
        viewModelScope.launch {
            isLoading = true
            tracks.value = repository.loadSongs()
            isLoading = false
            applyPlaylist()
        }
    }

    @OptIn(UnstableApi::class)
    private fun Song.toMediaItem() = MediaItem.Builder()
        .setMediaId(id.toString())
        .setUri(uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artist)
                .build()
        )
        .build()

    private fun applyPlaylist() {
        val c = controller ?: return
        if (tracks.value.isEmpty()) return
        if (c.mediaItemCount == tracks.value.size) return

        c.setMediaItems(tracks.value.map { it.toMediaItem() })
        c.repeatMode = Player.REPEAT_MODE_ALL
        c.prepare()
    }

    fun playSong(index: Int) {
        controller?.apply {
            seekTo(index, 0L)
            play()
        }
    }

    fun pauseSong() = controller?.pause()

    fun resumeSong() = controller?.play()

    fun togglePlayback() {
        if (controller?.isPlaying == true) pauseSong() else resumeSong()
    }

    fun nextSong() {
        controller?.apply {
            seekToNextMediaItem()
            play()
        }
    }

    fun previousSong() {
        controller?.apply {
            seekToPreviousMediaItem()
            play()
        }
    }

    fun getCurrentPosition(): Int = controller?.currentPosition?.toInt() ?: 0

    fun getDuration(): Int = (controller?.duration ?: 0L).coerceAtLeast(0L).toInt()

    fun seekTo(position: Int) = controller?.seekTo(position.toLong())

    fun skip(amount: Int) {
        val newPos = (getCurrentPosition() + amount).coerceIn(0, getDuration())
        controller?.seekTo(newPos.toLong())
    }

    fun skipSeconds(amount: Int) = skip(amount * 1000)

    override fun onCleared() {
        controller?.removeListener(listener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controller = null
    }

    fun formatDuration(duration: Int): String {
        val minutes = duration / 1000 / 60
        val seconds = (duration / 1000) % 60
        return String.format("%d:%02d", minutes, seconds)
    }
}