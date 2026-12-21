package com.cassettedeck.app.ui.library

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cassettedeck.app.data.CassetteAlbum
import com.cassettedeck.app.data.SpotifyLauncher
import com.cassettedeck.app.ui.components.AddAlbumBottomSheet
import com.cassettedeck.app.ui.components.CassetteSpineItem
import com.cassettedeck.app.ui.components.RaisedCassetteSpotlight
import com.cassettedeck.app.ui.theme.CassetteSpinePalettes

private const val TAPES_PER_SHELF = 8

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CassetteLibraryScreen(
    viewModel: CassetteViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val motionScheme = MaterialTheme.motionScheme

    val launchSpotify: (CassetteAlbum) -> Unit = { album ->
        val opened = SpotifyLauncher.openInSpotify(context, album.spotifyLink)
        if (!opened) {
            Toast.makeText(
                context,
                "Could not open Spotify link. Check the URL.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = "CassetteDeck",
                            style = MaterialTheme.typography.displaySmall
                        )
                        if (uiState.albums.isNotEmpty()) {
                            Text(
                                text = "${uiState.albums.size} ${if (uiState.albums.size == 1) "tape" else "tapes"} in your rack",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::openAddSheet,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Add Album") },
                shape = MaterialTheme.shapes.large,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = uiState.raisedAlbumId != null,
                    onClick = viewModel::dismissRaisedCassette
                )
        ) {
            if (!uiState.isLoading && uiState.albums.isEmpty()) {
                EmptyCassetteRack(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp)
                )
            } else {
                val shelves = remember(uiState.albums) {
                    uiState.albums.chunked(TAPES_PER_SHELF)
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    // Animated spotlight card for whichever cassette is currently swiped up
                    AnimatedVisibility(
                        visible = uiState.raisedAlbum != null,
                        enter = expandVertically(motionScheme.defaultSpatialSpec()) +
                            fadeIn(motionScheme.fastEffectsSpec()),
                        exit = shrinkVertically(motionScheme.fastSpatialSpec()) +
                            fadeOut(motionScheme.fastEffectsSpec())
                    ) {
                        uiState.raisedAlbum?.let { raised ->
                            RaisedCassetteSpotlight(
                                album = raised,
                                onPlaySpotify = { launchSpotify(raised) },
                                onEdit = { viewModel.openEditSheet(raised) },
                                onDelete = { viewModel.deleteAlbum(raised) },
                                onDismiss = viewModel::dismissRaisedCassette,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }

                    // Vertical list of horizontal wooden/matte cassette shelves
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            top = 12.dp,
                            bottom = 112.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        itemsIndexed(
                            items = shelves,
                            key = { shelfIdx, shelf -> "shelf_${shelfIdx}_${shelf.firstOrNull()?.id}" }
                        ) { shelfIndex, shelfAlbums ->
                            CassetteShelfRow(
                                shelfNumber = shelfIndex + 1,
                                baseCatalogOffset = shelfIndex * TAPES_PER_SHELF,
                                albums = shelfAlbums,
                                raisedAlbumId = uiState.raisedAlbumId,
                                onCassetteClick = { album ->
                                    val shouldPlay = viewModel.onCassetteTapped(album.id)
                                    if (shouldPlay) {
                                        launchSpotify(album)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.isAddSheetOpen) {
        AddAlbumBottomSheet(
            editingAlbum = uiState.editingAlbum,
            defaultColorIndex = uiState.albums.size % CassetteSpinePalettes.size,
            onDismiss = viewModel::closeAddSheet,
            onSave = viewModel::saveAlbum
        )
    }
}

@Composable
private fun CassetteShelfRow(
    shelfNumber: Int,
    baseCatalogOffset: Int,
    albums: List<CassetteAlbum>,
    raisedAlbumId: String?,
    onCassetteClick: (CassetteAlbum) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SHELF %02d".format(shelfNumber),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Tap once to pull up · Tap again to play",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
            )
        }

        // Extra top padding gives room for the cassette to swipe up cleanly out of the rack
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 44.dp)
        ) {
            // Shelf back wall recess
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(224.dp)
                    .padding(horizontal = 12.dp)
                    .align(Alignment.BottomCenter),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 2.dp
            ) {}

            // Vertical spines lined up side-by-side inside the shelf
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                itemsIndexed(
                    items = albums,
                    key = { _, album -> album.id }
                ) { indexInShelf, album ->
                    CassetteSpineItem(
                        album = album,
                        catalogIndex = baseCatalogOffset + indexInShelf,
                        isRaised = album.id == raisedAlbumId,
                        onClick = { onCassetteClick(album) }
                    )
                }
            }
        }

        // Tactile shelf ledge beneath the cassettes
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .height(12.dp)
                .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )
                    )
                )
        )
    }
}

@Composable
private fun EmptyCassetteRack(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(96.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.LibraryMusic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(44.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Your cassette rack is empty",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tap Add Album to slide your first favorite record onto the shelf. Tap any spine once to swipe it up, and tap again to play on Spotify.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
