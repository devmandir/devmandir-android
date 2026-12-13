package com.devmandir.app.data.update

import java.io.FilterInputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

/** Network access, behind an interface so tests (and the app) can swap it. */
interface Fetcher {
    /** Returns null for "304 Not Modified" (only when [ifNoneMatch] was given). Throws IOException on any failure.
     *  [acceptGzip]: let the server compress the response (for manifest.json; objects are already .gz files). */
    fun fetch(url: String, ifNoneMatch: String? = null, maxBytes: Long = MAX_FILE_BYTES, acceptGzip: Boolean = false): FetchResult?
}

class FetchResult(val body: InputStream, val etag: String?) : AutoCloseable {
    override fun close() = body.close()
}

class HttpStatusException(val code: Int, url: String) : IOException("HTTP $code for $url")

/** HttpURLConnection-based fetcher: works on Android and on a plain JVM, no extra library. */
class HttpFetcher(
    private val connectTimeoutMs: Int = 15_000,
    private val readTimeoutMs: Int = 30_000,
    /** Only for local tests: allow http://localhost. Release builds use https only. */
    private val allowPlainHttpLocalhost: Boolean = false,
) : Fetcher {
    override fun fetch(url: String, ifNoneMatch: String?, maxBytes: Long, acceptGzip: Boolean): FetchResult? {
        val u = URL(url)
        val local = u.host == "localhost" || u.host == "127.0.0.1"
        if (u.protocol != "https" && !(allowPlainHttpLocalhost && u.protocol == "http" && local)) {
            throw IOException("refusing non-https URL $url")
        }
        val c = u.openConnection() as HttpURLConnection
        c.connectTimeout = connectTimeoutMs
        c.readTimeout = readTimeoutMs
        c.instanceFollowRedirects = true
        c.setRequestProperty("User-Agent", "DevMandir-PanchangUpdater/1")
        c.setRequestProperty("Accept-Encoding", if (acceptGzip) "gzip" else "identity") // objects are already .gz
        if (ifNoneMatch != null) c.setRequestProperty("If-None-Match", ifNoneMatch)
        val code = try { c.responseCode } catch (e: IOException) { c.disconnect(); throw e }
        if (code == 304) { c.disconnect(); return null }
        if (code != 200) { c.disconnect(); throw HttpStatusException(code, url) }
        val len = c.contentLengthLong
        if (len > maxBytes) { c.disconnect(); throw IOException("$url is $len bytes, limit $maxBytes") }
        var body: InputStream = LimitedInputStream(c.inputStream, maxBytes)
        if (acceptGzip && c.contentEncoding.equals("gzip", ignoreCase = true)) {
            body = LimitedInputStream(java.util.zip.GZIPInputStream(body), maxBytes)
        }
        return FetchResult(body, c.getHeaderField("ETag"))
    }
}

/** Fails instead of reading more than [limit] bytes (guards against a huge or endless response). */
class LimitedInputStream(input: InputStream, private val limit: Long) : FilterInputStream(input) {
    private var count = 0L
    override fun read(): Int {
        val b = super.read()
        if (b >= 0 && ++count > limit) throw IOException("response larger than $limit bytes")
        return b
    }
    override fun read(b: ByteArray, off: Int, len: Int): Int {
        val n = super.read(b, off, len)
        if (n > 0) { count += n; if (count > limit) throw IOException("response larger than $limit bytes") }
        return n
    }
}
