package org.onedroid.dataset.core.platform.picker

import androidx.compose.runtime.Composable

fun interface FileSharer {
    fun share(path: String, mimeType: String)
}

@Composable
expect fun rememberFileSharer(): FileSharer
