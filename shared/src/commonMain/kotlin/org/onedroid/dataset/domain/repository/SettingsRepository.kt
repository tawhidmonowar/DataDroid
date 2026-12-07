package org.onedroid.dataset.domain.repository

import kotlinx.coroutines.flow.Flow
import org.onedroid.dataset.domain.DataError
import org.onedroid.dataset.domain.EmptyResult
import org.onedroid.dataset.domain.model.EmbeddingModel
import org.onedroid.dataset.domain.model.ImageSettings

interface SettingsRepository {

    /** The image settings new datasets start with. */
    fun observeImageSettings(): Flow<ImageSettings>

    suspend fun saveImageSettings(settings: ImageSettings): EmptyResult<DataError.Local>

    fun observeEmbeddingModel(): Flow<EmbeddingModel>

    suspend fun saveEmbeddingModel(model: EmbeddingModel): EmptyResult<DataError.Local>
}
