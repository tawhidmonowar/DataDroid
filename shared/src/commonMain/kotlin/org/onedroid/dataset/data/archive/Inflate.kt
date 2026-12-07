package org.onedroid.dataset.data.archive

/** Raw DEFLATE (no zlib or gzip header), as stored in zip entries. Throws [IllegalArgumentException] if corrupt. */
internal expect fun inflateRaw(data: ByteArray, offset: Int, length: Int, uncompressedSize: Int): ByteArray
