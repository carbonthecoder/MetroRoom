package com.metrolist.shared.ui.listentogether.chat

/**
 * Curated categorized Unicode emoji catalog (zero external deps; works across Android, Linux, Windows).
 */
object EmojiCatalog {
    val quickReactions = listOf("🔥", "❤️", "😂", "🎧", "👍", "💀")

    val categories: List<Pair<String, List<String>>> =
        listOf(
            "Vibes" to
                listOf(
                    "🔥", "❤️", "🧡", "💛", "💚", "💙", "💜", "🤍",
                    "🖤", "💖", "✨", "💫", "⚡", "🌙", "⭐", "💯",
                    "🎧", "🎵", "🎶", "🎤", "🎸", "🥁", "🎹", "📻",
                ),
            "Faces" to
                listOf(
                    "😀", "😄", "😁", "😆", "😅", "🤣", "😂", "🙂",
                    "😉", "😊", "😍", "🥰", "😘", "😎", "🤩", "🥳",
                    "😏", "😌", "🤔", "😮", "😲", "😳", "🥺", "😭",
                    "😤", "🤯", "😴", "🤤", "💀", "🤡", "🫠", "🫡",
                ),
            "Hands" to
                listOf(
                    "👍", "👎", "👏", "🙌", "🫶", "🤝", "✌️", "🤞",
                    "🤘", "👌", "🤌", "👋", "🙏", "💪", "🫡", "☝️",
                ),
        )
}
