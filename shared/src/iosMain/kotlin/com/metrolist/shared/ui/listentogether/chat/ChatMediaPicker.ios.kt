package com.metrolist.shared.ui.listentogether.chat

import androidx.compose.runtime.Composable

@Composable
actual fun rememberChatMediaPicker(onPicked: (PickedChatMedia?) -> Unit): () -> Unit = { onPicked(null) }
