package com.metrolist.shared.metroroom

/**
 * Single place for MetroRoom fork identity and backend endpoints.
 * Keeping these centralized minimizes diff conflicts when merging upstream Metrolist releases.
 */
object MetroRoomConfig {
    const val APP_NAME = "Aux"
    const val DEFAULT_SERVER_URL = "wss://room.ibrahim.is-cool.dev/ws"
    const val CLOUDFLARE_SERVER_URL = "wss://metroroom-server.cleverai001.workers.dev/ws"

    /**
     * GitHub repository slug ("owner/repo") used by the in-app updater.
     * Update this once after creating your GitHub fork of Metrolist.
     */
    const val GITHUB_REPO = "carbonthecoder/MetroRoom"

    const val LATEST_RELEASE_URL = "https://api.github.com/repos/$GITHUB_REPO/releases/latest"
    const val RELEASES_URL = "https://api.github.com/repos/$GITHUB_REPO/releases?per_page=50"
    const val NIGHTLY_RELEASE_URL = "https://api.github.com/repos/$GITHUB_REPO/releases/tags/nightly"

    /**
     * Derives the HTTP(S) base URL (for media upload and GIF search endpoints) from a Listen Together WebSocket URL.
     */
    fun httpBaseUrlFromWs(wsUrl: String): String {
        val trimmed = wsUrl.trim()
        val withHttpScheme =
            when {
                trimmed.startsWith("wss://", ignoreCase = true) -> "https://" + trimmed.substring(6)
                trimmed.startsWith("ws://", ignoreCase = true) -> "http://" + trimmed.substring(5)
                else -> return ""
            }
        val withoutQuery = withHttpScheme.substringBefore('?').substringBefore('#')
        val schemeEnd = withoutQuery.indexOf("://") + 3
        val pathStart = withoutQuery.indexOf('/', startIndex = schemeEnd)
        return if (pathStart >= 0) withoutQuery.substring(0, pathStart) else withoutQuery
    }

    val ALLOWED_GIF_HOSTS = listOf("klipy.com", "giphy.com", "giphyusercontent.com")
}
