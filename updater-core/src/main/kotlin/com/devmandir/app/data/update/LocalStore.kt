package com.devmandir.app.data.update

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption
import java.security.MessageDigest
import java.util.Properties
import java.util.zip.GZIPInputStream
import java.util.zip.ZipException

/** A downloaded file did not match its manifest entry (bad gzip, wrong size or wrong SHA-256). */
class CorruptFileException(val name: String, why: String) : IOException("$name: $why")

/**
 * Downloaded data on the device (app's private files dir, e.g. filesDir/panchang_update):
 *   objects/<sha256>   verified raw files, named by their hash, never changed in place
 *   active.json        manifest of the data set in use (replaced atomically by rename)
 *   previous.json      the one before (its objects are kept until the next update, for readers still on it)
 *   meta.properties    ETag of the last manifest fetch, last result
 *   tmp/               partial downloads (cleaned on every run)
 * Swapping data = one atomic rename of active.json. Nothing a reader can open is ever half-written.
 */
class LocalStore(val root: File) {
    val objects = File(root, "objects")
    private val tmp = File(root, "tmp")
    val activeFile = File(root, "active.json")
    private val previousFile = File(root, "previous.json")
    private val metaFile = File(root, "meta.properties")

    init {
        objects.mkdirs(); tmp.mkdirs()
    }

    fun objectFile(sha256: String) = File(objects, sha256)

    fun hasObject(e: FileEntry): Boolean = objectFile(e.sha256).let { it.isFile && it.length() == e.size }

    /** Gunzips [gz] into a temp file while hashing it; moves it into objects/ only if size and SHA-256 match. */
    fun installObject(e: FileEntry, gz: InputStream) {
        val t = File.createTempFile("dl-", ".part", tmp)
        try {
            val md = MessageDigest.getInstance("SHA-256")
            var n = 0L
            try {
                GZIPInputStream(gz, 64 * 1024).use { input ->
                    FileOutputStream(t).use { out ->
                        val buf = ByteArray(64 * 1024)
                        while (true) {
                            val r = input.read(buf)
                            if (r < 0) break
                            n += r
                            if (n > e.size) throw CorruptFileException(e.name, "longer than ${e.size} bytes")
                            md.update(buf, 0, r)
                            out.write(buf, 0, r)
                        }
                        out.fd.sync()
                    }
                }
            } catch (z: ZipException) {
                throw CorruptFileException(e.name, "not a valid gzip (${z.message})")
            } catch (z: java.io.EOFException) {
                throw CorruptFileException(e.name, "gzip cut short")
            }
            if (n != e.size) throw CorruptFileException(e.name, "size $n, expected ${e.size}")
            val got = md.digest().toHex()
            if (got != e.sha256) throw CorruptFileException(e.name, "sha256 $got, expected ${e.sha256}")
            if (!t.renameTo(objectFile(e.sha256))) throw IOException("could not move ${e.name} into place")
        } finally {
            t.delete()
        }
    }

    fun activeManifest(): Manifest? = readManifest(activeFile)
    fun previousManifest(): Manifest? = readManifest(previousFile)

    private fun readManifest(f: File): Manifest? =
        if (!f.isFile) null else try { Manifest.parse(f.readBytes()) } catch (_: ManifestException) { null }

    /** Makes [m] the data set in use. Its objects must already be installed (or equal the bundle). */
    fun activate(m: Manifest) {
        if (activeFile.isFile) writeAtomically(previousFile, activeFile.readBytes())
        writeAtomically(activeFile, m.raw)
    }

    private fun writeAtomically(target: File, bytes: ByteArray) {
        val t = File.createTempFile("write-", ".tmp", tmp)
        FileOutputStream(t).use { it.write(bytes); it.fd.sync() }
        if (!t.renameTo(target)) { t.delete(); throw IOException("could not replace ${target.name}") }
    }

    /** Deletes objects no manifest in [keep] refers to, and leftover temp files. */
    fun gc(keep: Collection<Manifest?>) {
        val live = keep.filterNotNull().flatMap { m -> m.files.values.map { it.sha256 } }.toSet()
        objects.listFiles()?.forEach { if (it.name !in live) it.delete() }
        tmp.listFiles()?.forEach { it.delete() }
    }

    /** Re-hashes every installed object of [m]; deletes and returns the names of the bad ones. */
    fun verifyObjects(m: Manifest): List<String> {
        val bad = ArrayList<String>()
        for (e in m.files.values) {
            val f = objectFile(e.sha256)
            if (!f.isFile) continue
            if (f.length() != e.size || sha256(f) != e.sha256) { f.delete(); bad += e.name }
        }
        return bad
    }

    fun deleteObject(sha256: String) { objectFile(sha256).delete() }

    var meta: Properties
        get() = Properties().also { p -> if (metaFile.isFile) FileInputStream(metaFile).use { p.load(it) } }
        set(p) {
            val b = java.io.ByteArrayOutputStream().also { p.store(it, null) }.toByteArray()
            writeAtomically(metaFile, b)
        }

    /** Process-wide plus cross-process lock, so two update runs never overlap. */
    fun <T> withLock(block: () -> T): T = synchronized(LOCK) {
        FileChannel.open(File(root, ".lock").toPath(), StandardOpenOption.CREATE, StandardOpenOption.WRITE).use { ch ->
            ch.lock().use { block() }
        }
    }

    companion object {
        private val LOCK = Any()
        fun sha256(f: File): String {
            val md = MessageDigest.getInstance("SHA-256")
            FileInputStream(f).use { s ->
                val buf = ByteArray(64 * 1024)
                while (true) { val r = s.read(buf); if (r < 0) break; md.update(buf, 0, r) }
            }
            return md.digest().toHex()
        }
    }
}

internal fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
