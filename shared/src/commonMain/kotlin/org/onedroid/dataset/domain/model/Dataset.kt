package org.onedroid.dataset.domain.model

data class DatasetSummary(
    val id: String,
    val name: String,
    val classCount: Int,
    val imageCount: Int,
    val updatedAt: Long,
    val coverImageId: Long?,
)

/** Image ids are oldest first; [outdatedImageCount] images were stored with earlier settings. */
data class Dataset(
    val id: String,
    val name: String,
    val updatedAt: Long,
    val classes: List<DatasetClass>,
    val imageSettings: ImageSettings = ImageSettings(),
    val outdatedImageCount: Int = 0,
) {
    val imageCount: Int get() = classes.sumOf { it.imageIds.size }
}

data class DatasetClass(
    val id: Int,
    val name: String,
    val imageIds: List<Long>,
)

/** Read lazily. */
fun interface ImageSource {
    suspend fun read(): ByteArray
}

/** [folders] is the directory path below the picked root. */
class LabeledImage(val folders: List<String>, val name: String, val source: ImageSource)

/** [unknownImages] are those a DataDroid export kept apart as unknown. */
class ArchiveContents(val name: String?, val images: List<LabeledImage>, val unknownImages: List<ImageSource> = emptyList())

data class ImportResult(val added: Int, val skipped: Int)

data class ExportedFile(val path: String, val mimeType: String)

class UnknownImage(val id: Long, val preview: ByteArray)
