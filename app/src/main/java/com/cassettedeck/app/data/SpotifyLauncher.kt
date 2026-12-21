package com.cassettedeck.app.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Opens a Spotify album/playlist/track link directly in the Spotify app when installed,
 * falling back cleanly to the web URL in the default browser.
 */
object SpotifyLauncher {

    private val webLinkRegex = Regex(
        pattern = "https?://open\\.spotify\\.com/(?:intl-[a-z]{2}/)?(album|playlist|track|artist)/([A-Za-z0-9]+)",
        option = RegexOption.IGNORE_CASE
    )

    fun isValidSpotifyLink(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return false
        return trimmed.startsWith("spotify:", ignoreCase = true) ||
            trimmed.startsWith("https://open.spotify.com/", ignoreCase = true) ||
            trimmed.startsWith("http://open.spotify.com/", ignoreCase = true) ||
            trimmed.startsWith("https://spotify.link/", ignoreCase = true)
    }

    fun normalizeLink(raw: String): String = raw.trim()

    fun openInSpotify(context: Context, rawLink: String): Boolean {
        val link = normalizeLink(rawLink)
        if (link.isEmpty()) return false

        val deepLinkUri = toSpotifyDeepLink(link)
        if (deepLinkUri != null) {
            val spotifyIntent = Intent(Intent.ACTION_VIEW, Uri.parse(deepLinkUri)).apply {
                setPackage("com.spotify.music")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(spotifyIntent)
                return true
            } catch (_: ActivityNotFoundException) {
                // Spotify app not installed; fall through to browser fallback.
            }
        }

        val webUrl = toWebUrl(link)
        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(browserIntent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    private fun toSpotifyDeepLink(link: String): String? {
        if (link.startsWith("spotify:", ignoreCase = true)) return link
        val match = webLinkRegex.find(link) ?: return null
        val type = match.groupValues[1].lowercase()
        val id = match.groupValues[2]
        return "spotify:$type:$id"
    }

    private fun toWebUrl(link: String): String {
        if (link.startsWith("http://", ignoreCase = true) || link.startsWith("https://", ignoreCase = true)) {
            return link
        }
        val parts = link.removePrefix("spotify:").split(":")
        return if (parts.size >= 2) {
            "https://open.spotify.com/${parts[0]}/${parts[1]}"
        } else {
            link
        }
    }
}
