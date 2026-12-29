package com.metrolist.shared.ui.listentogether.chat

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private const val MAX_PICKED_BYTES = 10 * 1024 * 1024

@Composable
actual fun rememberChatMediaPicker(onPicked: (PickedChatMedia?) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri == null) {
                onPicked(null)
                return@rememberLauncherForActivityResult
            }
            scope.launch {
                val picked =
                    withContext(Dispatchers.IO) {
                        runCatching {
                            val resolver = context.contentResolver
                            val mime = resolver.getType(uri) ?: "application/octet-stream"
                            val name =
                                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                                    if (c.moveToFirst()) c.getString(0) else null
                                } ?: "media"
                            val bytes =
                                resolver.openInputStream(uri)?.use { stream ->
                                    val buffer = ByteArray(8192)
                                    val out = ByteArrayOutputStream()
                                    while (true) {
                                        val read = stream.read(buffer)
                                        if (read <= 0) break
                                        if (out.size() + read > MAX_PICKED_BYTES) {
                                            return@use null
                                        }
                                        out.write(buffer, 0, read)
                                    }
                                    out.toByteArray()
                                } ?: return@runCatching null
                            PickedChatMedia(bytes = bytes, mimeType = mime, fileName = name)
                        }.getOrNull()
                    }
                onPicked(picked)
            }
        }
    return {
        launcher.launch(arrayOf("image/*", "video/mp4", "video/webm", "audio/ogg", "audio/mp4"))
    }
}
