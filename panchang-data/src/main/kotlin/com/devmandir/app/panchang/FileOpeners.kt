package com.devmandir.app.panchang

import java.io.File
import java.io.FileNotFoundException

/** Thrown for missing or broken panchang data; the UI shows its data-error state. */
class PanchangDataException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

/** FileOpener over a plain folder (tests, desktop preview, or a downloaded update folder). */
fun folderOpener(dir: File): FileOpener = { name ->
    val f = File(dir, name)
    if (!f.isFile) throw FileNotFoundException(f.path)
    f.inputStream()
}

/** First opener that has the file wins (e.g. downloaded update first, then the APK's assets). */
fun firstOf(vararg openers: FileOpener): FileOpener = { name ->
    var last: Throwable? = null
    var result: java.io.InputStream? = null
    for (o in openers) {
        try { result = o(name); break } catch (e: java.io.IOException) { last = e }
    }
    result ?: throw (last ?: FileNotFoundException(name))
}
