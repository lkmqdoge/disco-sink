package com.example.discosink.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import com.example.discosink.DiscoSinkApp
import com.example.discosink.data.LocalSongRepository
import com.example.discosink.data.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val songs: List<Song> = emptyList(),
    val isLoading: Boolean = false
)

class LibraryViewModel(private val repo: LocalSongRepository) : ViewModel() {
    suspend fun getCover(song: Song, size: Int) = repo.getCover(song, size)
    private val isLoading = MutableStateFlow(false)

    val uiState: StateFlow<LibraryUiState> =
        combine(repo.songs, isLoading) { songs, loading -> LibraryUiState(songs, loading) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun load() {
        if (isLoading.value) return
        viewModelScope.launch {
            isLoading.value = true
            try { repo.refresh() } finally { isLoading.value = false }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DiscoSinkApp
                LibraryViewModel(app.local)
            }
        }
    }
}