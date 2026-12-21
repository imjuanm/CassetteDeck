package com.cassettedeck.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.cassettedeck.app.data.CassetteAlbum
import com.cassettedeck.app.ui.theme.CassetteSpinePalettes
import com.cassettedeck.app.ui.theme.SpotifyGreen

/**
 * A single vertical cassette spine resting inside a shelf slot.
 *
 * Interaction contract:
 * - Resting state: only the vertical spine is visible (album title, artist, catalog index).
 * - First tap: swipes UP smoothly with Material 3 Expressive spatial spring physics.
 * - Second tap: launches the album on Spotify.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CassetteSpineItem(
    album: CassetteAlbum,
    catalogIndex: Int,
    isRaised: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = CassetteSpinePalettes[album.spineColorIndex.mod(CassetteSpinePalettes.size)]
    val motionScheme = MaterialTheme.motionScheme

    val swipeUpOffset by animateDpAsState(
        targetValue = if (isRaised) (-40).dp else 0.dp,
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "cassette_swipe_up"
    )

    val scale by animateFloatAsState(
        targetValue = if (isRaised) 1.06f else 1f,
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "cassette_scale"
    )

    val cornerRadius by animateDpAsState(
        targetValue = if (isRaised) 14.dp else 6.dp,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "cassette_corner"
    )

    val elevation by animateDpAsState(
        targetValue = if (isRaised) 14.dp else 3.dp,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "cassette_elevation"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isRaised) SpotifyGreen else Color.White.copy(alpha = 0.22f),
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "cassette_border"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier
            .zIndex(if (isRaised) 10f else 1f)
            .offset(y = swipeUpOffset)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .width(58.dp)
            .height(216.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(cornerRadius),
        color = palette.shell,
        shadowElevation = elevation,
        border = BorderStroke(if (isRaised) 2.dp else 1.dp, borderColor)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle glossy plastic jewel-case sheen along the left edge
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(10.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top cassette spine accent header (side A / play badge when raised)
                if (isRaised) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(SpotifyGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Tap again to play on Spotify",
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(palette.stripe)
                    )
                }

                // Vertical spine title & artist (rotated 90 degrees like a real cassette J-card)
                VerticalRotatedContainer(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 6.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = album.albumName,
                            color = palette.labelText,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                lineHeight = 14.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = album.artistName.uppercase(),
                            color = palette.labelText.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                lineHeight = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Bottom catalog code badge (e.g., C-01)
                Text(
                    text = "C-%02d".format(catalogIndex + 1),
                    color = palette.labelText.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Measures and places its child rotated -90 degrees so spine text reads cleanly bottom-to-top
 * without clipping inside the narrow vertical spine width.
 */
@Composable
private fun VerticalRotatedContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val rotatedConstraints = constraints.copy(
            minWidth = 0,
            maxWidth = constraints.maxHeight,
            minHeight = 0,
            maxHeight = constraints.maxWidth
        )
        val placeable = measurables.first().measure(rotatedConstraints)
        layout(width = placeable.height, height = placeable.width) {
            placeable.placeWithLayer(
                x = (placeable.height - placeable.width) / 2,
                y = (placeable.width - placeable.height) / 2
            ) {
                rotationZ = -90f
            }
        }
    }
}
