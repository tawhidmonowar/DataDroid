package org.onedroid.dataset.domain.usecase

/** Images from one burst share a [group]. */
class LabeledEmbedding(val classId: Int, val embedding: FloatArray, val group: Int)

/**
 * [accuracy] counts images whose closest class is their own; [acceptedCorrectly] those also within its radius
 * at the strictness evaluated.
 */
data class Evaluation(val evaluated: Int, val accuracy: Float, val acceptedCorrectly: Float, val falseUnknown: Float)

/** The held-out image's near-duplicates are left out too, since they'd make any matcher look perfect. */
object LeaveOneOut {

    /** For datasets whose bursts aren't known. */
    fun label(embeddingsByClass: Map<Int, List<FloatArray>>): List<LabeledEmbedding> {
        var nextGroup = 0
        return embeddingsByClass.flatMap { (classId, embeddings) ->
            val groups = ClassMatcher.duplicateGroups(embeddings.map { it.normalized() })
            val offset = nextGroup
            nextGroup += (groups.maxOrNull() ?: -1) + 1
            embeddings.mapIndexed { i, embedding -> LabeledEmbedding(classId, embedding, offset + groups[i]) }
        }
    }

    /** [heldOut] limits which samples are held out, as refitting for each is slow on big datasets. */
    fun evaluate(
        samples: List<LabeledEmbedding>,
        strictness: Int = ClassMatcher.DEFAULT_STRICTNESS,
        heldOut: List<LabeledEmbedding> = samples,
        fit: (Map<Int, List<FloatArray>>) -> (embedding: FloatArray, strictness: Int) -> ClassMatch = { byClass ->
            ClassMatcher.fit(byClass)::match
        },
    ): Evaluation {
        var nearest = 0
        var accepted = 0
        var unknown = 0
        for (sample in heldOut) {
            val rest = samples.filter { it.group != sample.group }
            val match = fit(rest.groupBy({ it.classId }, { it.embedding }))(sample.embedding, strictness)
            if (match.closestClassId == sample.classId) nearest++
            if (match.classId == sample.classId) accepted++
            if (match.isUnknown) unknown++
        }
        val count = heldOut.size.coerceAtLeast(1).toFloat()
        return Evaluation(heldOut.size, nearest / count, accepted / count, unknown / count)
    }
}
