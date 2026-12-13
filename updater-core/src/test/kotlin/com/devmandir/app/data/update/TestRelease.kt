package com.devmandir.app.data.update

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.zip.GZIPOutputStream

/** Writes a release folder the same way publish.py does (objects/<sha[:2]>/<sha>.gz + manifest.json). */
class TestRelease(val dir: File) {
    fun sha(b: ByteArray) = MessageDigest.getInstance("SHA-256").digest(b).toHex()

    fun gz(b: ByteArray): ByteArray = ByteArrayOutputStream().also { o -> GZIPOutputStream(o).use { it.write(b) } }.toByteArray()

    fun objectPath(sha: String) = "objects/${sha.substring(0, 2)}/$sha.gz"

    /** Publishes [files] as [version]; returns the manifest bytes. */
    fun publish(version: Long, files: Map<String, ByteArray>, minReader: Int = 2, format: Int = 1): ByteArray {
        val entries = files.entries.sortedBy { it.key }.joinToString(",\n") { (name, raw) ->
            val s = sha(raw); val g = gz(raw)
            val f = File(dir, objectPath(s)); f.parentFile.mkdirs(); f.writeBytes(g)
            """  "$name": {"sha256": "$s", "size": ${raw.size}, "gz_size": ${g.size}, "object": "${objectPath(s)}"}"""
        }
        val m = """{"format": $format, "data_version": $version, "min_reader": $minReader,
 "engine_version": "test", "schema": {"record": 1, "companion": 2}, "years": [2027, 2028],
 "notes": "परीक्षण स", "files": {
$entries
}}""".toByteArray()
        File(dir, "manifest.json").writeBytes(m)
        return m
    }

    /** Folder that looks like the app's assets/panchang: raw files + manifest.json. */
    fun exportBundle(to: File, files: Map<String, ByteArray>, manifest: ByteArray?) {
        to.mkdirs()
        files.forEach { (n, b) -> File(to, n).writeBytes(b) }
        if (manifest != null) File(to, "manifest.json").writeBytes(manifest)
    }
}

/** Serves a release folder from disk, counting requests; can fail or tamper on demand. */
class FolderFetcher(private val dir: File, private val base: String = "https://cdn.test/panchang/") : Fetcher {
    val requests = ArrayList<String>()
    var offline = false
    var failPaths = mutableSetOf<String>()
    var tamper: ((String, ByteArray) -> ByteArray)? = null
    var etag: String? = null

    override fun fetch(url: String, ifNoneMatch: String?, maxBytes: Long, acceptGzip: Boolean): FetchResult? {
        if (offline) throw IOException("no network")
        require(url.startsWith(base)) { "unexpected url $url" }
        val path = url.removePrefix(base)
        requests += path
        if (path in failPaths) throw HttpStatusException(503, url)
        val f = File(dir, path)
        if (!f.isFile) throw HttpStatusException(404, url)
        if (path == "manifest.json" && etag != null && ifNoneMatch == etag) return null
        var b = f.readBytes()
        tamper?.let { b = it(path, b) }
        if (b.size > maxBytes) throw IOException("too big")
        return FetchResult(ByteArrayInputStream(b), if (path == "manifest.json") etag else null)
    }

    fun objectRequests() = requests.filter { it.startsWith("objects/") }
}
