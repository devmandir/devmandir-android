package com.devmandir.app.data.update

import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.InputStream

/**
 * What the app reads panchang files through, in place of `assets.open("panchang/<name>")`.
 * Never touches the network, so offline use is exactly as before.
 *
 * For each file: the downloaded copy of the active data set if it is there and has the right size,
 * else the bundled copy (same bytes when the SHA-256 matches the bundle's manifest, otherwise the older
 * bundled version of that file), else FileNotFoundException (e.g. a year only the update has, not yet
 * downloaded). Each open() picks up a newly activated data set; streams already open keep reading their
 * old file, which is never modified or deleted while it is in the active or previous set.
 */
class PanchangFiles(private val store: LocalStore, private val bundled: BundledSource) {
    enum class Source { DOWNLOADED, BUNDLED }

    @Volatile private var cache: Pair<Long, Manifest?> = -1L to null

    /** Manifest of the downloaded data set in use, or null when the app runs on the bundle alone. */
    fun activeManifest(): Manifest? {
        val stamp = if (store.activeFile.isFile) store.activeFile.lastModified() xor store.activeFile.length() else 0L
        val c = cache
        if (c.first == stamp) return c.second
        val m = store.activeManifest()
        cache = stamp to m
        return m
    }

    /** Data version in use: the downloaded set's, or the bundle's (0 if the bundle has no manifest). */
    fun dataVersion(): Long = activeManifest()?.dataVersion ?: (bundled.manifestOrNull()?.dataVersion ?: 0)

    fun open(name: String): InputStream = openWithSource(name).first

    fun openWithSource(name: String): Pair<InputStream, Source> {
        val e = activeManifest()?.files?.get(name)
        if (e != null) {
            val f = store.objectFile(e.sha256)
            if (f.isFile && f.length() == e.size) {
                try { return FileInputStream(f) to Source.DOWNLOADED } catch (_: FileNotFoundException) { /* gc raced */ }
            }
        }
        bundled.open(name)?.let { return it to Source.BUNDLED }
        throw FileNotFoundException("panchang/$name")
    }

    fun exists(name: String): Boolean = try { open(name).close(); true } catch (_: FileNotFoundException) { false }

    /**
     * Call when a file fails to parse. Drops the downloaded copy, so reads fall back to the bundle at once
     * and the next update run fetches it again. Returns true if there was a downloaded copy to drop.
     */
    fun reportCorrupt(name: String): Boolean {
        val e = activeManifest()?.files?.get(name) ?: return false
        val f = store.objectFile(e.sha256)
        if (!f.isFile) return false
        store.deleteObject(e.sha256)
        return true
    }
}
