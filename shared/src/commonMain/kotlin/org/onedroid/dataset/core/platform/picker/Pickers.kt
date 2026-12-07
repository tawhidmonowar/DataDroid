package org.onedroid.dataset.core.platform.picker

import androidx.compose.runtime.Composable
import org.onedroid.dataset.domain.model.ImageSource
import org.onedroid.dataset.domain.model.LabeledImage

fun interface PickedFile {
    /** The caller deletes the copy once done. Throws [IllegalArgumentException] past [maxSize] bytes. */
    suspend fun localPath(maxSize: Long): String
}

/** Walked lazily. */
fun interface PickedFolder {
    suspend fun images(): List<LabeledImage>
}

@Composable
expect fun rememberImagePicker(onPicked: (List<ImageSource>) -> Unit): () -> Unit

@Composable
expect fun rememberFolderPicker(onPicked: (PickedFolder) -> Unit): () -> Unit

@Composable
expect fun rememberArchivePicker(onPicked: (PickedFile) -> Unit): () -> Unit
