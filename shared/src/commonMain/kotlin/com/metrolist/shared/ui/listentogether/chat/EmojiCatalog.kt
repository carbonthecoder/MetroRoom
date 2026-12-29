package com.metrolist.shared.ui.listentogether.chat

import androidx.compose.runtime.Immutable

@Immutable
data class StickerPackItem(
    val id: String,
    val emoji: String,
    val label: String,
)

/**
 * Curated categorized Unicode emoji catalog and built-in Discord-style reaction stickers
 * (zero external deps; works instantly across Android, Linux, and Windows).
 */
object EmojiCatalog {
    val quickReactions = listOf("🔥", "❤️", "😂", "🎧", "👍", "💀")

    val builtInStickers: List<StickerPackItem> =
        listOf(
            StickerPackItem("vibe", "🎧", "VIBE"),
            StickerPackItem("fire", "🔥", "FIRE"),
            StickerPackItem("banger", "💥", "BANGER"),
            StickerPackItem("mood", "😌", "MOOD"),
            StickerPackItem("cry", "😭", "FR"),
            StickerPackItem("skull", "💀", "DEAD"),
            StickerPackItem("heart", "💖", "LOVE"),
            StickerPackItem("gg", "🏆", "GG"),
            StickerPackItem("hype", "🥳", "HYPE"),
            StickerPackItem("bruh", "😑", "BRUH"),
            StickerPackItem("slay", "✨", "SLAY"),
            StickerPackItem("cap", "🧢", "CAP"),
            StickerPackItem("salute", "🫡", "RESPECT"),
            StickerPackItem("chill", "🌙", "CHILL"),
            StickerPackItem("hundred", "💯", "100"),
            StickerPackItem("mindblown", "🤯", "WOAH"),
        )

    private val stickersById: Map<String, StickerPackItem> = builtInStickers.associateBy(StickerPackItem::id)

    fun parseBuiltInSticker(text: String): StickerPackItem? {
        val trimmed = text.trim()
        if (!trimmed.startsWith("[[sticker:") || !trimmed.endsWith("]]")) return null
        val id = trimmed.removePrefix("[[sticker:").removeSuffix("]]")
        return stickersById[id]
    }

    fun formatBuiltInStickerToken(id: String): String = "[[sticker:$id]]"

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
