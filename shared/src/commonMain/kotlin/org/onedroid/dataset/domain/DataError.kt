package org.onedroid.dataset.domain

sealed interface DataError : Error {

    enum class Local : DataError {
        NOT_FOUND,
        DISK_FULL,
        CORRUPT,
        UNKNOWN,
    }

    enum class Archive : DataError {
        NOT_A_ZIP,
        TOO_LARGE,
        NO_IMAGES,
        EMPTY_DATASET,
        UNKNOWN,
    }

    enum class Sorting : DataError {
        MODEL_UNAVAILABLE,
    }
}
