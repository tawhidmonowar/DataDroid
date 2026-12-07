package org.onedroid.dataset.domain.repository

import org.onedroid.dataset.domain.DataError
import org.onedroid.dataset.domain.Result
import kotlinx.coroutines.flow.Flow
import org.onedroid.dataset.domain.model.Dataset
import org.onedroid.dataset.domain.model.EmbeddingModel
import org.onedroid.dataset.domain.usecase.ClassMatcher

interface ImageSorter {

    /** When it changes, matchers from [matcherFor] no longer fit what [embed] returns and must be refitted. */
    val model: Flow<EmbeddingModel>

    /** Embeddings are remembered, so later calls only pay for new images. */
    suspend fun matcherFor(
        dataset: Dataset,
        onProgress: ProgressListener = { _, _ -> },
    ): Result<ClassMatcher, DataError.Sorting>

    /**
     * [saving] says these exact bytes are about to be added to a dataset, so the embedding is kept for
     * [matcherFor] instead of being recomputed from the stored image.
     */
    suspend fun embed(image: ByteArray, saving: Boolean = false): Result<FloatArray?, DataError.Sorting>

    suspend fun preview(image: ByteArray): ByteArray?
}
