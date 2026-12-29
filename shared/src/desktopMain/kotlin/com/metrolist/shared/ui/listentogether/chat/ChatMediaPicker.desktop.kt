package com.metrolist.shared.ui.listentogether.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.io.FilenameFilter

private const val MAX_PICKED_BYTES = 10 * 1024 * 1024L
private val ALLOWED_EXTENSIONS = setOf("jpg", "jpeg", "png", "gif", "webp", "mp4", "webm", "ogg", "m4a")

@Composable
actual fun rememberChatMediaPicker(onPicked: (PickedChatMedia?) -> Unit): () -> Unit {
    val scope = rememberCoroutineScope()
    return {
        scope.launch {
            val picked =
                withContext(Dispatchers.IO) {
                    runCatching {
                        val dialog =
                            FileDialog(null as Frame?, "Select media", FileDialog.LOAD).apply {
                                filenameFilter =
                                    FilenameFilter { _, name ->
                                        name.substringAfterLast('.', "").lowercase() in ALLOWED_EXTENSIONS
                                    }
                                isVisible = true
                            }
                        val fileName = dialog.file ?: return@runCatching null
                        val dir = dialog.directory ?: return@runCatching null
                        val file = File(dir, fileName)
                        if (!file.isFile || file.length() <= 0L || file.length() > MAX_PICKED_BYTES) {
                            return@runCatching null
                        }
                        val mime =
                            when (file.extension.lowercase()) {
                                "jpg", "jpeg" -> "image/jpeg"
                                "png" -> "image/png"
                                "gif" -> "image/gif"
                                "webp" -> "image/webp"
                                "mp4" -> "video/mp4"
                                "webm" -> "video/webm"
                                "ogg" -> "audio/ogg"
                                "m4a" -> "audio/mp4"
                                else -> "application/octet-stream"
                            }
                        PickedChatMedia(bytes = file.readBytes(), mimeType = mime, fileName = file.name)
                    }.getOrNull()
                }
            onPicked(picked)
        }
    }
}
