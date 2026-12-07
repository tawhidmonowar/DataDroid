package org.onedroid.dataset.data.storage

import kotlinx.serialization.Serializable
import org.onedroid.dataset.domain.model.Dataset
import org.onedroid.dataset.domain.model.DatasetClass
import org.onedroid.dataset.domain.model.DatasetSummary
import org.onedroid.dataset.domain.model.ImageSettings

/** Stored as `dataset.json`. */
@Serializable
data class DatasetRecord(
    val version: Int = CURRENT_VERSION,
    val name: String,
    val createdAt: Long,
    val updatedAt: Long,
    val nextClassId: Int,
    val nextImageId: Long,
    val classes: List<ClassRecord>,
    val imageSettings: ImageSettings = ImageSettings(),
    /** Images stored with an older revision are outdated. */
    val settingsRevision: Int = 0,
) {
    val outdatedImages: List<ImageRecord> get() = classes.flatMap { c -> c.images.filter { it.revision != settingsRevision } }

    companion object {
        /** 2 added image settings; version 1 records read as storing images untouched. */
        const val CURRENT_VERSION = 2
    }
}

@Serializable
data class ClassRecord(val id: Int, val name: String, val images: List<ImageRecord> = emptyList())

/** `images/<id>.<extension>`, with its thumbnail at `thumbs/<id>.jpg`. */
@Serializable
data class ImageRecord(val id: Long, val extension: String, val revision: Int = 0)

/** The `metadata.json` at the top of an exported zip. */
@Serializable
data class DatasetMetadata(
    val name: String,
    val classes: List<String>,
    val imageCount: Int,
    val unknownFolder: String? = null,
    val unknownImageCount: Int = 0,
)

internal fun DatasetRecord.toDataset(id: String) = Dataset(
    id = id,
    name = name,
    updatedAt = updatedAt,
    classes = classes.map { record -> DatasetClass(record.id, record.name, record.images.map { it.id }) },
    imageSettings = imageSettings,
    outdatedImageCount = outdatedImages.size,
)

internal fun DatasetRecord.toSummary(id: String) = DatasetSummary(
    id = id,
    name = name,
    classCount = classes.size,
    imageCount = classes.sumOf { it.images.size },
    updatedAt = updatedAt,
    coverImageId = classes.firstNotNullOfOrNull { it.images.lastOrNull()?.id },
)
