package com.cassettedeck.app.ui.library

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cassettedeck.app.data.CassetteAlbum
import com.cassettedeck.app.data.CassetteRepository
import com.cassettedeck.app.data.SpotifyLauncher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class CassetteLibraryUiState(
    val albums: List<CassetteAlbum> = emptyList(),
    val raisedAlbumId: String? = null,
    val isAddSheetOpen: Boolean = false,
    val editingAlbum: CassetteAlbum? = null,
    val isLoading: Boolean = true
) {
    val raisedAlbum: CassetteAlbum?
        get() = albums.firstOrNull { it.id == raisedAlbumId }
}

class CassetteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CassetteRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(CassetteLibraryUiState())
    val uiState: StateFlow<CassetteLibraryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = repository.loadAlbums()
            _uiState.update { it.copy(albums = saved, isLoading = false) }
        }
    }

    /**
     * First tap raises (swipes up) the cassette spine.
     * Second tap on the already-raised cassette returns true so the UI launches Spotify.
     */
    fun onCassetteTapped(albumId: String): Boolean {
        val currentRaised = _uiState.value.raisedAlbumId
        return if (currentRaised == albumId) {
            true
        } else {
            _uiState.update { it.copy(raisedAlbumId = albumId) }
            false
        }
    }

    fun dismissRaisedCassette() {
        _uiState.update { it.copy(raisedAlbumId = null) }
    }

    fun openAddSheet() {
        _uiState.update { it.copy(isAddSheetOpen = true, editingAlbum = null) }
    }

    fun openEditSheet(album: CassetteAlbum) {
        _uiState.update { it.copy(isAddSheetOpen = true, editingAlbum = album) }
    }

    fun closeAddSheet() {
        _uiState.update { it.copy(isAddSheetOpen = false, editingAlbum = null) }
    }

    fun saveAlbum(
        albumName: String,
        artistName: String,
        spotifyLink: String,
        coverUrlOrPath: String,
        pickedGalleryUri: Uri?,
        spineColorIndex: Int
    ) {
        val existing = _uiState.value.editingAlbum
        viewModelScope.launch {
            val resolvedCover = if (pickedGalleryUri != null) {
                repository.importCoverImage(pickedGalleryUri) ?: coverUrlOrPath.trim()
            } else {
                coverUrlOrPath.trim()
            }

            val updatedList = if (existing != null) {
                if (resolvedCover != existing.coverSource) {
                    repository.deleteLocalCoverIfOwned(existing.coverSource)
                }
                _uiState.value.albums.map { item ->
                    if (item.id == existing.id) {
                        item.copy(
                            albumName = albumName.trim(),
                            artistName = artistName.trim(),
                            spotifyLink = SpotifyLauncher.normalizeLink(spotifyLink),
                            coverSource = resolvedCover,
                            spineColorIndex = spineColorIndex
                        )
                    } else {
                        item
                    }
                }
            } else {
                val newAlbum = CassetteAlbum(
                    albumName = albumName.trim(),
                    artistName = artistName.trim(),
                    spotifyLink = SpotifyLauncher.normalizeLink(spotifyLink),
                    coverSource = resolvedCover,
                    spineColorIndex = spineColorIndex
                )
                _uiState.value.albums + newAlbum
            }

            repository.saveAlbums(updatedList)
            _uiState.update {
                it.copy(
                    albums = updatedList,
                    isAddSheetOpen = false,
                    editingAlbum = null
                )
            }
        }
    }

    fun deleteAlbum(album: CassetteAlbum) {
        viewModelScope.launch {
            repository.deleteLocalCoverIfOwned(album.coverSource)
            val updated = _uiState.value.albums.filterNot { it.id == album.id }
            repository.saveAlbums(updated)
            _uiState.update { state ->
                state.copy(
                    albums = updated,
                    raisedAlbumId = if (state.raisedAlbumId == album.id) null else state.raisedAlbumId
                )
            }
        }
    }
}
