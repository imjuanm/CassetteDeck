package com.cassettedeck.app.data

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * Represents a single music album stored as a cassette in the user's rack.
 *
 * @property coverSource Either a local file path copied into app storage or an HTTPS image URL.
 * @property spineColorIndex Index into the curated cassette shell accent palette.
 */
@Immutable
@Serializable
data class CassetteAlbum(
    val id: String = UUID.randomUUID().toString(),
    val albumName: String,
    val artistName: String,
    val coverSource: String = "",
    val spotifyLink: String,
    val spineColorIndex: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
)
