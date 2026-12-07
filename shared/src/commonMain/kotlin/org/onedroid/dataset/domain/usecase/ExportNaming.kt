package org.onedroid.dataset.domain.usecase

/** Shared with the UI so it can preview exactly what the export will hold. */
object ExportNaming {

    fun fileName(datasetName: String): String = "${folderName(datasetName, fallback = "dataset")}.zip"

    /** Safe on every desktop OS: spaces become underscores, reserved or awkward characters are dropped. */
    fun folderName(name: String, fallback: String): String {
        val safe = buildString {
            for (c in name.trim()) {
                when {
                    c.isWhitespace() -> append('_')
                    c.isLetterOrDigit() || c in "-_.()+" -> append(c)
                }
            }
        }.trim('.', '_')
        return safe.ifEmpty { fallback }
    }

    fun rootFolder(datasetName: String): String = folderName(datasetName, fallback = "dataset")

    /** Suffixed where they'd clash once made safe (case-insensitively). */
    fun classFolders(classNames: List<String>): List<String> {
        val used = mutableSetOf<String>()
        return classNames.mapIndexed { index, name ->
            val base = folderName(name, fallback = "class_${index + 1}")
            var candidate = base
            var n = 2
            while (!used.add(candidate.lowercase())) candidate = "${base}_${n++}"
            candidate
        }
    }

    /** Renamed in the rare case the dataset folder itself is called that. */
    fun unknownFolder(root: String): String = if (root.equals(UNKNOWN_FOLDER, ignoreCase = true)) "${UNKNOWN_FOLDER}_images" else UNKNOWN_FOLDER

    const val METADATA_FILE = "metadata.json"
    const val UNKNOWN_FOLDER = "unknown"
}
