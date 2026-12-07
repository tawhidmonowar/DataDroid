package org.onedroid.dataset.domain.model

import kotlinx.serialization.Serializable

/**
 * Embeddings are only comparable within one model, so switching re-analyses every dataset once; each model's
 * embeddings are kept, so switching back is free.
 */
@Serializable
enum class EmbeddingModel {
    /** About 4 MB, fastest. The matcher's thresholds were tuned on this model. */
    MOBILENET_V3_SMALL,

    MOBILENET_V3_LARGE,

    /** Roughly 20 to 40 times slower than MobileNetV3-Small, and much more accurate on the benchmarks. */
    DINOV2_SMALL;

    companion object {
        val DEFAULT = MOBILENET_V3_SMALL
    }
}
