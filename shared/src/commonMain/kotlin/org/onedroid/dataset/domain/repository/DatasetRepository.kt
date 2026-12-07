package org.onedroid.dataset.domain.repository

import kotlinx.coroutines.flow.Flow
import org.onedroid.dataset.domain.DataError
import org.onedroid.dataset.domain.EmptyResult
import org.onedroid.dataset.domain.Result
import org.onedroid.dataset.domain.model.ArchiveContents
import org.onedroid.dataset.domain.model.Dataset
import org.onedroid.dataset.domain.model.DatasetSummary
import org.onedroid.dataset.domain.model.ExportedFile
import org.onedroid.dataset.domain.model.ImageSettings
import org.onedroid.dataset.domain.model.ImageSource
import org.onedroid.dataset.domain.model.ImportResult

typealias ProgressListener = (done: Int, total: Int) -> Unit

interface DatasetRepository {

    /** Most recently changed first. */
    fun observeDatasets(): Flow<List<DatasetSummary>>

    fun observeDataset(id: String): Flow<Dataset?>

    /** Starts with one class. */
    suspend fun createDataset(name: String): Result<String, DataError.Local>

    suspend fun renameDataset(id: String, name: String): EmptyResult<DataError.Local>

    suspend fun deleteDataset(id: String): EmptyResult<DataError.Local>

    suspend fun addClass(datasetId: String, name: String): Result<Int, DataError.Local>

    suspend fun renameClass(datasetId: String, classId: Int, name: String): EmptyResult<DataError.Local>

    suspend fun deleteClass(datasetId: String, classId: Int): EmptyResult<DataError.Local>

    /** Images that can't be read or decoded are skipped, not failed. */
    suspend fun addImages(
        datasetId: String,
        classId: Int,
        sources: List<ImageSource>,
        onProgress: ProgressListener = { _, _ -> },
        onSaved: (index: Int) -> Unit = {},
    ): Result<ImportResult, DataError.Local>

    suspend fun importLabeledImages(
        datasetId: String,
        groups: Map<String, List<ImageSource>>,
        onProgress: ProgressListener = { _, _ -> },
    ): Result<ImportResult, DataError.Local>

    suspend fun deleteImages(datasetId: String, imageIds: Set<Long>): EmptyResult<DataError.Local>

    suspend fun moveImages(datasetId: String, imageIds: Set<Long>, toClassId: Int): EmptyResult<DataError.Local>

    suspend fun readImage(datasetId: String, imageId: Long): Result<ByteArray, DataError.Local>

    suspend fun readThumbnail(datasetId: String, imageId: Long): Result<ByteArray, DataError.Local>

    /**
     * [unknownImages] go in an `unknown` folder beside the dataset folder, where training tools pointed at it
     * won't take them for a class.
     */
    suspend fun exportDataset(
        datasetId: String,
        unknownImages: List<ImageSource> = emptyList(),
        onProgress: ProgressListener = { _, _ -> },
    ): Result<ExportedFile, DataError>

    /** Images are read from the file lazily, so it must stay until the import ends. */
    suspend fun readArchive(path: String): Result<ArchiveContents, DataError.Archive>

    /** Nothing is left behind if it fails, is cancelled, or no image could be added. */
    suspend fun importDataset(
        name: String?,
        groups: Map<String, List<ImageSource>>,
        onProgress: ProgressListener = { _, _ -> },
    ): Result<String, DataError>

    /** Existing images keep their files and count as outdated until [convertImages] rewrites them. */
    suspend fun updateImageSettings(datasetId: String, settings: ImageSettings): EmptyResult<DataError.Local>

    /** Undecodable images are left as they are and counted as skipped. Safe to cancel and run again. */
    suspend fun convertImages(
        datasetId: String,
        onProgress: ProgressListener = { _, _ -> },
    ): Result<ImportResult, DataError.Local>
}
