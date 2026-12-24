package com.example.discosink.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import com.example.discosink.DiscoSinkApp
import com.example.discosink.data.LocalSongRepository
import com.example.discosink.data.Song
import com.example.discosink.data.SortOrder
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class LibraryUiState(
    val songs: List<Song> = emptyList(),
    val isLoading: Boolean = false,
    val sortOrder: SortOrder = SortOrder.DEFAULT
)

class LibraryViewModel(private val repo: LocalSongRepository) : ViewModel() {
    private val isLoading = MutableStateFlow(false)
    private val _sortOrder = MutableStateFlow(SortOrder.TITLE)
    private val _searchQuery = MutableStateFlow("")

    val uiState: StateFlow<LibraryUiState> =
        combine(repo.songs, isLoading, _sortOrder, _searchQuery) { songs, loading, sort, query ->
            val filtered = if (query.isBlank()) songs
            else songs.filter {
                it.artist.contains(query, ignoreCase = true) ||
                it.title.contains(query, ignoreCase = true)
            }

            val sorted = when (sort) {
                SortOrder.DEFAULT -> filtered
                SortOrder.TITLE -> filtered.sortedBy { it.title.lowercase() }
                SortOrder.ARTIST -> filtered.sortedBy { it.artist.lowercase() }
                SortOrder.DATE_ADDED -> filtered.sortedByDescending { it.dateAdded }
                SortOrder.DURATION -> filtered.sortedBy { it.durationMs }
            }

            LibraryUiState(sorted, loading, sort)
        }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun load() {
        if (isLoading.value) return
        viewModelScope.launch {
            isLoading.value = true
            try {
                repo.refresh()
            } finally {
                isLoading.value = false
            }
        }
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    suspend fun getCover(song: Song, size: Int) = repo.getCover(song, size)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DiscoSinkApp
                LibraryViewModel(app.local)
            }
        }
    }
}