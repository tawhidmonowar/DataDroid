package org.onedroid.dataset.domain.model

data class ClassBalance(
    val classes: List<ClassShare>,
    val totalImages: Int,
    val minCount: Int,
    val maxCount: Int,
    val meanCount: Float,
    /** Largest over smallest non-empty class; null when fewer than two classes have images. */
    val imbalanceRatio: Float?,
    val issues: List<BalanceIssue>,
) {
    val isBalanced: Boolean get() = issues.isEmpty()
}

data class ClassShare(val classId: Int, val name: String, val count: Int, val share: Float)

sealed interface BalanceIssue {
    data object NeedsTwoClasses : BalanceIssue

    data class EmptyClasses(val names: List<String>) : BalanceIssue

    data class FewImages(val names: List<String>, val recommended: Int) : BalanceIssue

    data class Imbalanced(val ratio: Float, val largest: String, val smallest: String) : BalanceIssue
}
