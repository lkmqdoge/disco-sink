package com.example.discosink.viewmodel

import android.app.Application
import android.content.ComponentName
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.media3.common.*
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.discosink.DiscoSinkApp
import com.example.discosink.data.*
import com.example.discosink.service.PlaybackService
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.time.Duration.Companion.milliseconds

data class PlayerUiState(
    val currentSong: Song? = null,
    val isPlaying: Boolean = false,
    val durationMs: Long = 0L,
    val shuffleModeEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_ALL
)

class MusicViewModel @OptIn(UnstableApi::class) constructor
    (
    application: Application,
    private val repo: LocalSongRepository
) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private val controllerFlow = MutableStateFlow<MediaController?>(null)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var pendingPlayId: Long? = null

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = syncState(player)
    }

    val position: Flow<Long> = flow {
        while (true) {
            emit(controllerFlow.value?.currentPosition ?: 0L)
            delay(500.milliseconds)
        }
    }

    init {
        val app = getApplication<Application>()
        val token = SessionToken(app, ComponentName(app, PlaybackService::class.java))
        val future = MediaController.Builder(app, token).buildAsync()
        controllerFuture = future
        future.addListener({
            val c = future.get()
            c.addListener(listener)
            controllerFlow.value = c
            syncState(c)
        }, ContextCompat.getMainExecutor(app))

        // playlist applying only when controller and repo is ready
        viewModelScope.launch {
            combine(controllerFlow.filterNotNull(), repo.songs) { c, songs -> c to songs }
                .collect { [c, songs] -> applyPlaylist(c, songs) }
        }
    }

    suspend fun getCover(song: Song, size: Int) = repo.getCover(song, size)

    private fun syncState(c: Player) {
        val songId = c.currentMediaItem?.mediaId?.toLongOrNull()
        _state.value = PlayerUiState(
            currentSong = repo.songs.value.firstOrNull { it.id == songId },
            isPlaying = c.isPlaying,
            durationMs = c.duration.coerceAtLeast(0L),
            shuffleModeEnabled = c.shuffleModeEnabled,
            repeatMode = c.repeatMode
        )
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


    private fun applyPlaylist(c: MediaController, songs: List<Song>) {
        if (songs.isEmpty()) return
        val newIds = songs.map { it.id.toString() }
        val currentIds = (0 until c.mediaItemCount).map { c.getMediaItemAt(it).mediaId }
        if (newIds != currentIds) {
            c.setMediaItems(songs.map { it.toMediaItem() })
            c.repeatMode = Player.REPEAT_MODE_ALL
            c.prepare()
        }
        pendingPlayId?.let { play(it); pendingPlayId = null }
        syncState(c)
    }

    fun play(songId: Long) {
        if (state.value.currentSong?.id == songId)
            return

        val c = controllerFlow.value
        val index = repo.songs.value.indexOfFirst { it.id == songId }
        if (c == null || index < 0 || c.mediaItemCount == 0) {
            pendingPlayId = songId
            return
        }
        c.seekTo(index, 0L)
        c.play()
    }

    fun cycleLoopMode() {
        controllerFlow.value?.let { it.repeatMode = when (it.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            Player.REPEAT_MODE_ONE -> Player.REPEAT_MODE_OFF
            else -> Player.REPEAT_MODE_OFF
        }}
    }

    fun pauseSong() =
        controllerFlow.value?.pause()

    fun resumeSong() =
        controllerFlow.value?.play()

    fun toggleShuffle() =
        controllerFlow.value?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled }

    fun togglePlayback() =
        controllerFlow.value?.let { if (it.isPlaying) it.pause() else it.play() }

    fun nextSong() =
        controllerFlow.value?.seekToNextMediaItem()

    fun previousSong() =
        controllerFlow.value?.seekToPreviousMediaItem()

    fun getCurrentPosition(): Int =
        controllerFlow.value?.currentPosition?.toInt() ?: 0

    fun getDuration(): Int =
        (controllerFlow.value?.duration ?: 0L).coerceAtLeast(0L).toInt()

    fun seekTo(position: Int) =
        controllerFlow.value?.seekTo(position.toLong())

    fun skip(amount: Int) {
        val newPos = (getCurrentPosition() + amount).coerceIn(0, getDuration())
        controllerFlow.value?.seekTo(newPos.toLong())
    }

    fun skipSeconds(amount: Int) = skip(amount * 1000)

    override fun onCleared() {
        controllerFlow.value?.removeListener(listener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DiscoSinkApp
                MusicViewModel(app, app.local)
            }
        }
    }
}