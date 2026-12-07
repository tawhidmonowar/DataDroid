package org.onedroid.dataset.domain.usecase

import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.sqrt

/**
 * [classId] is null when the image is unlike every class; [closestClassId] is the nearest class either way.
 * [required] is the similarity that class needs at the given strictness, or null when strictness is off.
 */
data class ClassMatch(
    val classId: Int?,
    val closestClassId: Int?,
    val similarity: Float,
    val required: Float? = null,
) {
    val isUnknown: Boolean get() = classId == null
}

/**
 * Embeddings are centred on the dataset's mean image so what every image has in common doesn't count as
 * likeness. A class score blends similarity to the class centroid (robust for small classes) with mean
 * similarity to its [NEIGHBOURS] most alike images (follows classes with several looks). Near-duplicates, such
 * as one burst of camera frames, weigh as one image so a long burst can't drag a class towards one shot.
 *
 * Each class's radius covers [COVERAGE] of its own images scored against the rest; an image further than
 * strictness allows from its best class is unknown.
 */
class ClassMatcher private constructor(
    private val classIds: List<Int>,
    private val mean: FloatArray?,
    private val classes: List<ClassModel>,
    private val radii: FloatArray,
    val dimensions: Int,
) {
    val isEmpty: Boolean get() = classIds.isEmpty()

    /** [strictness] runs from 0 (always the nearest class) to 100 (only images very like a class's own). */
    fun match(embedding: FloatArray, strictness: Int): ClassMatch {
        if (classIds.isEmpty()) return ClassMatch(classId = null, closestClassId = null, similarity = 0f)
        val query = centred(embedding.normalized(), mean)
        var best = 0
        var bestScore = -Float.MAX_VALUE
        for (i in classes.indices) {
            val score = classes[i].score(query)
            if (score > bestScore) {
                best = i
                bestScore = score
            }
        }
        val distance = 1f - bestScore
        val maxDistance = if (strictness <= 0) null else maxDistance(radii[best], strictness)
        val familiar = maxDistance == null || distance <= maxDistance
        return ClassMatch(
            classId = if (familiar) classIds[best] else null,
            closestClassId = classIds[best],
            similarity = bestScore.coerceIn(0f, 1f),
            required = maxDistance?.let { (1f - it).coerceIn(0f, 1f) },
        )
    }

    companion object {
        const val DEFAULT_STRICTNESS = 50

        /** Well below 1 so a few misfiled images far from the rest can't stretch the radius over everything. */
        const val COVERAGE = 0.8f

        /** So a class of very alike images still accepts slight changes. */
        const val MIN_RADIUS = 0.12f

        /** About the tightest a typical class measures on real datasets. */
        const val FALLBACK_RADIUS = 0.75f

        /** Neighbouring camera frames measure above 0.86; different photos of one thing rarely pass 0.75. */
        const val DUPLICATE_SIMILARITY = 0.85f

        const val NEIGHBOURS = 5

        /** Classes with too few distinct images to measure their spread borrow the median radius of the others. */
        fun fit(embeddingsByClass: Map<Int, List<FloatArray>>): ClassMatcher = Fitter().fit(embeddingsByClass)

        /** Greedy: each image joins the group of the first earlier image it's at least [DUPLICATE_SIMILARITY] like. */
        fun duplicateGroups(units: List<FloatArray>): IntArray {
            val grouper = DuplicateGrouper()
            return IntArray(units.size) { grouper.add(units[it]) }
        }

        /**
         * From [DEFAULT_STRICTNESS] up this scales the radius (1.1 down to 0.9). Below it widens towards
         * [MAX_DISTANCE], which accepts anything, so the slider still has range for a tight class.
         */
        internal fun maxDistance(radius: Float, strictness: Int): Float {
            val s = strictness.coerceIn(1, 100)
            val atDefault = radius * marginFor(DEFAULT_STRICTNESS)
            if (s >= DEFAULT_STRICTNESS) return radius * marginFor(s)
            val t = (DEFAULT_STRICTNESS - s).toFloat() / (DEFAULT_STRICTNESS - 1)
            return maxOf(atDefault, atDefault + (MAX_DISTANCE - atDefault) * t)
        }

        private fun marginFor(strictness: Int): Float {
            val t = (strictness - DEFAULT_STRICTNESS).toFloat() / (100 - DEFAULT_STRICTNESS)
            return DEFAULT_MARGIN + (STRICT_MARGIN - DEFAULT_MARGIN) * t
        }

        private const val DEFAULT_MARGIN = 1.1f
        private const val STRICT_MARGIN = 0.9f

        private const val MAX_DISTANCE = 1f
    }

    /**
     * Grouping near-duplicates is most of a fit's cost, so groups are kept between fits and a class that only
     * gained images at the end has just those grouped. Classes are recognised by the identity of their embedding
     * arrays, so pass the same arrays each time. Not thread-safe.
     */
    class Fitter {
        private var grouped = HashMap<Int, GroupedClass>()

        fun fit(embeddingsByClass: Map<Int, List<FloatArray>>): ClassMatcher {
            val byClass = embeddingsByClass.filterValues { it.isNotEmpty() }
            val ids = byClass.keys.toList()
            val kept = HashMap<Int, GroupedClass>()
            val classes = ids.map { id ->
                val embeddings = byClass.getValue(id)
                val previous = grouped[id]
                val current = if (previous != null && previous.extend(embeddings)) previous else GroupedClass(embeddings)
                kept[id] = current
                current
            }
            grouped = kept
            val groups = classes.map { it.groups() }
            val weights = groups.map { group ->
                val sizes = IntArray(group.max() + 1).also { sizes -> group.forEach { sizes[it]++ } }
                FloatArray(group.size) { 1f / sizes[group[it]] }
            }
            val mean = if (ids.size < 2) null else weightedMean(classes.map { it.units }, weights)
            val models = ids.indices.map { i ->
                ClassModel(Array(classes[i].units.size) { centred(classes[i].units[it], mean) }, weights[i], groups[i])
            }
            val measured = models.map { it.measureRadius() }
            val typical = measured.filterNotNull().sorted().let { if (it.isEmpty()) FALLBACK_RADIUS else it[it.size / 2] }
            val radii = FloatArray(ids.size) { (measured[it] ?: typical).coerceAtLeast(MIN_RADIUS) }
            return ClassMatcher(ids, mean, models, radii, dimensions = classes.firstOrNull()?.units?.firstOrNull()?.size ?: 0)
        }
    }
}

private class DuplicateGrouper {
    private val leaders = ArrayList<FloatArray>()

    fun add(unit: FloatArray): Int {
        val group = leaders.indexOfFirst { dot(it, unit) >= ClassMatcher.DUPLICATE_SIMILARITY }
        if (group >= 0) return group
        leaders += unit
        return leaders.size - 1
    }
}

private class GroupedClass(embeddings: List<FloatArray>) {
    private val sources = ArrayList<FloatArray>(embeddings.size)
    val units = ArrayList<FloatArray>(embeddings.size)
    private val grouper = DuplicateGrouper()
    private var labels = IntArray(embeddings.size.coerceAtLeast(INITIAL_CAPACITY))

    init {
        embeddings.forEach(::add)
    }

    /** A copy, so later additions don't change an already fitted matcher. */
    fun groups(): IntArray = labels.copyOf(units.size)

    /** Returns false unless [embeddings] is this class with new images appended. */
    fun extend(embeddings: List<FloatArray>): Boolean {
        if (embeddings.size < sources.size) return false
        for (i in sources.indices) if (embeddings[i] !== sources[i]) return false
        for (i in sources.size until embeddings.size) add(embeddings[i])
        return true
    }

    private fun add(embedding: FloatArray) {
        val unit = embedding.normalized()
        if (units.size == labels.size) labels = labels.copyOf(labels.size * 2)
        labels[units.size] = grouper.add(unit)
        sources += embedding
        units += unit
    }

    private companion object {
        const val INITIAL_CAPACITY = 16
    }
}

private class ClassModel(
    private val members: Array<FloatArray>,
    private val weights: FloatArray,
    private val groups: IntArray,
) {
    private val weightedSum = FloatArray(members.first().size).also { sum ->
        for (m in members.indices) for (i in sum.indices) sum[i] += weights[m] * members[m][i]
    }
    private val centroid = weightedSum.normalized()

    fun score(query: FloatArray): Float = score(query, centroid, excludedGroup = -1)

    private fun score(query: FloatArray, centroid: FloatArray, excludedGroup: Int): Float {
        val similarities = FloatArray(members.size)
        val nearest = NearestFirst(similarities, members.size)
        for (m in members.indices) {
            if (groups[m] == excludedGroup) continue
            similarities[m] = dot(query, members[m])
            nearest.offer(m)
        }
        nearest.heapify()
        var total = 0f
        var taken = 0f
        while (nearest.isNotEmpty()) {
            val m = nearest.pop()
            val take = min(weights[m], ClassMatcher.NEIGHBOURS - taken)
            total += take * similarities[m]
            taken += take
            if (taken >= ClassMatcher.NEIGHBOURS - WEIGHT_EPSILON) break
        }
        val toCentroid = dot(query, centroid)
        return (toCentroid + if (taken > 0f) total / taken else toCentroid) / 2
    }

    /** The [ClassMatcher.COVERAGE] quantile of leave-one-group-out score distances. */
    fun measureRadius(): Float? {
        val groupCount = groups.max() + 1
        if (groupCount < MIN_GROUPS) return null
        val leaders = IntArray(groupCount).also { leaders -> for (m in members.indices.reversed()) leaders[groups[m]] = m }
        val probes = min(groupCount, MAX_PROBES)
        val distances = FloatArray(probes) { p ->
            val group = (p.toLong() * groupCount / probes).toInt()
            val others = weightedSum.copyOf()
            for (m in members.indices) if (groups[m] == group) for (i in others.indices) others[i] -= weights[m] * members[m][i]
            1f - score(members[leaders[group]], others.normalized(), excludedGroup = group)
        }.sorted()
        return distances[(ceil(ClassMatcher.COVERAGE * distances.size).toInt() - 1).coerceIn(distances.indices)]
    }

    private companion object {
        const val MIN_GROUPS = 5

        /** Most groups scored to measure the radius, bounding the cost of a refit on big classes. */
        const val MAX_PROBES = 32
        const val WEIGHT_EPSILON = 1e-4f
    }
}

/** Heap rather than a full sort since a score only needs the first few; ties in index order, as a stable sort. */
private class NearestFirst(private val similarities: FloatArray, capacity: Int) {
    private val heap = IntArray(capacity)
    private var size = 0

    fun offer(index: Int) {
        heap[size++] = index
    }

    fun heapify() {
        for (i in size / 2 - 1 downTo 0) siftDown(i)
    }

    fun isNotEmpty(): Boolean = size > 0

    fun pop(): Int {
        val top = heap[0]
        heap[0] = heap[--size]
        siftDown(0)
        return top
    }

    private fun siftDown(start: Int) {
        var i = start
        while (true) {
            val left = 2 * i + 1
            if (left >= size) return
            val right = left + 1
            val first = if (right < size && comesBefore(heap[right], heap[left])) right else left
            if (!comesBefore(heap[first], heap[i])) return
            heap[i] = heap[first].also { heap[first] = heap[i] }
            i = first
        }
    }

    private fun comesBefore(a: Int, b: Int): Boolean {
        val order = similarities[a].compareTo(similarities[b])
        return order > 0 || (order == 0 && a < b)
    }
}

private fun dot(a: FloatArray, b: FloatArray): Float {
    var sum = 0f
    for (i in a.indices) sum += a[i] * b[i]
    return sum
}

internal fun FloatArray.normalized(): FloatArray {
    val norm = sqrt(dot(this, this))
    return if (norm == 0f) copyOf() else FloatArray(size) { this[it] / norm }
}

private fun centred(unit: FloatArray, mean: FloatArray?): FloatArray =
    if (mean == null) unit else FloatArray(unit.size) { unit[it] - mean[it] }.normalized()

private fun weightedMean(vectors: List<List<FloatArray>>, weights: List<FloatArray>): FloatArray {
    val sum = FloatArray(vectors.first().first().size)
    var total = 0f
    for (c in vectors.indices) {
        for (v in vectors[c].indices) {
            val weight = weights[c][v]
            val vector = vectors[c][v]
            for (i in sum.indices) sum[i] += weight * vector[i]
            total += weight
        }
    }
    return FloatArray(sum.size) { sum[it] / total }
}
