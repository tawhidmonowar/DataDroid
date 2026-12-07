package org.onedroid.dataset.domain.repository

import kotlinx.coroutines.flow.Flow
import org.onedroid.dataset.domain.DataError
import org.onedroid.dataset.domain.EmptyResult
import org.onedroid.dataset.domain.Result
import org.onedroid.dataset.domain.model.UnknownImage

/** Persisted with the dataset until the user files or discards them. */
interface UnknownImageRepository {

    /** Oldest first. */
    fun observe(datasetId: String): Flow<List<UnknownImage>>

    suspend fun add(datasetId: String, image: ByteArray, preview: ByteArray): Result<Long, DataError.Local>

    suspend fun read(datasetId: String, id: Long): Result<ByteArray, DataError.Local>

    /** Missing ids are ignored. */
    suspend fun remove(datasetId: String, ids: Set<Long>): EmptyResult<DataError.Local>
}
