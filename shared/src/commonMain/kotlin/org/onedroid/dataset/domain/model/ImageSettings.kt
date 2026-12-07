package org.onedroid.dataset.domain.model

import kotlinx.serialization.Serializable

/** The defaults keep every image exactly as it was captured or imported. */
@Serializable
data class ImageSettings(
    val resize: ResizeMode = ResizeMode.ORIGINAL,
    /** Longest side for [ResizeMode.FIT], side length for [ResizeMode.SQUARE]; unused for [ResizeMode.ORIGINAL]. */
    val size: Int = DEFAULT_SIZE,
    val format: OutputFormat = OutputFormat.ORIGINAL,
    val quality: Int = DEFAULT_QUALITY,
) {
    val isPassthrough: Boolean get() = resize == ResizeMode.ORIGINAL && format == OutputFormat.ORIGINAL

    /** True also when images keep their own format, which may be lossy. */
    val usesQuality: Boolean
        get() = format == OutputFormat.JPEG || format == OutputFormat.WEBP || (format == OutputFormat.ORIGINAL && resize != ResizeMode.ORIGINAL)

    /** For values read from a possibly broken stored file. */
    fun sanitized(): ImageSettings = copy(size = size.coerceIn(MIN_SIZE, MAX_SIZE), quality = quality.coerceIn(MIN_QUALITY, 100))

    companion object {
        const val DEFAULT_SIZE = 224
        const val DEFAULT_QUALITY = 90
        const val MIN_SIZE = 32
        const val MAX_SIZE = 4096
        const val MIN_QUALITY = 10

        val SIZE_PRESETS = listOf(128, 224, 256, 384, 512, 640, 1024)
    }
}

enum class ResizeMode {
    /** When re-encoding, images over about 16 MP are still scaled down to it. */
    ORIGINAL,

    FIT,
    SQUARE,
}

enum class OutputFormat(val extension: String?) {
    /** Re-encoded in the image's own format only when it's resized. */
    ORIGINAL(null),
    JPEG("jpg"),
    PNG("png"),
    WEBP("webp"),
}
