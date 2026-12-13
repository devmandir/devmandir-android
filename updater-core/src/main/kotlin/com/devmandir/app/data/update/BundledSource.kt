package com.devmandir.app.data.update

import java.io.File
import java.io.FileInputStream
import java.io.InputStream

/**
 * The data shipped inside the APK (assets/panchang/: the files plus the manifest.json of the release they came
 * from, written by `publish.py export-bundle`). Always there, always readable offline: the fallback.
 * Android implementation: AssetBundledSource in updater-android.
 */
interface BundledSource {
    /** The file from the bundle, or null if the bundle has no such file. */
    fun open(name: String): InputStream?

    /** Bytes of the bundled manifest.json, or null for an old bundle without one. */
    fun manifestBytes(): ByteArray?
}

/** Bundle read from a plain folder (tests, the CLI). */
class DirectoryBundledSource(private val dir: File) : BundledSource {
    override fun open(name: String): InputStream? {
        if (name.contains('/') || name.startsWith(".")) return null
        val f = File(dir, name)
        return if (f.isFile) FileInputStream(f) else null
    }

    override fun manifestBytes(): ByteArray? = File(dir, "manifest.json").takeIf { it.isFile }?.readBytes()
}

/** Parsed bundled manifest; null if missing or unreadable (then every file counts as "not in the bundle"). */
internal fun BundledSource.manifestOrNull(): Manifest? =
    try { manifestBytes()?.let { Manifest.parse(it) } } catch (_: ManifestException) { null }
