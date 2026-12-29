package com.metrolist.shared.ui.listentogether.chat

import androidx.compose.runtime.Composable

data class PickedChatMedia(
    val bytes: ByteArray,
    val mimeType: String,
    val fileName: String,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PickedChatMedia) return false
        return mimeType == other.mimeType && fileName == other.fileName && bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int = 31 * (31 * mimeType.hashCode() + fileName.hashCode()) + bytes.contentHashCode()
}

@Composable
expect fun rememberChatMediaPicker(onPicked: (PickedChatMedia?) -> Unit): () -> Unit
