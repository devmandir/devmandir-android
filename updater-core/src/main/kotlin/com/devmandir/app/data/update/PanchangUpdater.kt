package com.devmandir.app.data.update

import java.io.IOException

sealed class UpdateResult {
    /** New data set is active. */
    data class Updated(val from: Long, val to: Long, val downloaded: List<String>, val bytes: Long) : UpdateResult()

    /** Nothing newer on the server. [repaired] = files that were missing/corrupt locally and were fetched again. */
    data class UpToDate(val version: Long, val repaired: List<String> = emptyList()) : UpdateResult()

    /** Server has something this app build should not take (needs a newer app reader, or an older data version). */
    data class Skipped(val reason: String) : UpdateResult()

    /** Nothing changed on the device; try again later if [retryable]. */
    data class Failed(val reason: String, val retryable: Boolean) : UpdateResult()
}

/**
 * One update check. Plain blocking code: the Android worker calls [run] on a background thread.
 *
 *  1. fetch manifest.json (If-None-Match with the last ETag), check format, min_reader, data_version
 *     and, if a public key is set, manifest.sig
 *  2. work out which files are neither installed nor identical to the bundled copy (compare SHA-256)
 *  3. download only those objects; each is gunzipped and checked (size + SHA-256) before it is kept
 *  4. only if every file is in place: switch active.json in one atomic rename
 *  5. clean up objects no longer used, and (weekly) re-hash the installed ones to catch disk corruption
 * Any failure before step 4 leaves the data in use exactly as it was; verified downloads are kept so the
 * retry only fetches what is still missing.
 */
class PanchangUpdater(
    baseUrl: String,
    private val store: LocalStore,
    private val bundled: BundledSource,
    private val fetcher: Fetcher,
    private val publicKeyBase64: String? = null,
    private val readerVersion: Int = READER_VERSION,
    private val deepVerify: Boolean = true,
    private val log: (String) -> Unit = {},
) {
    private val base = baseUrl.trimEnd('/') + "/"

    fun run(): UpdateResult = store.withLock { runLocked() }

    private fun runLocked(): UpdateResult {
        if (!isConfiguredBaseUrl(base)) return UpdateResult.Skipped("data URL not set yet ($base)")
        val bundle = bundled.manifestOrNull()
        val active = store.activeManifest()
        val local = maxOf(active?.dataVersion ?: 0, bundle?.dataVersion ?: 0)
        val meta = store.meta

        // 1) manifest
        val remote: Manifest? = try {
            val etag = if (active != null || bundle != null) meta.getProperty("etag") else null
            val r = fetcher.fetch(base + "manifest.json", etag, maxBytes = 4L * 1024 * 1024, acceptGzip = true)
            if (r == null) null else r.use { res ->
                val bytes = res.body.readBytes()
                val m = Manifest.parse(bytes)
                if (publicKeyBase64 != null) {
                    // releases/<n>.sig is uploaded before manifest.json and never changes, so the two always match
                    val sig = fetcher.fetch(base + "releases/${m.dataVersion}.sig", null, 4096)?.use { it.body.readBytes() }
                    if (sig == null || !ManifestSignature.verify(bytes, sig, publicKeyBase64)) {
                        return UpdateResult.Failed("manifest signature does not verify", retryable = true)
                    }
                }
                meta.setProperty("pending_etag", res.etag ?: "")
                m
            }
        } catch (e: ManifestException) {
            return failed("bad manifest: ${e.message}", true)
        } catch (e: IOException) {
            return failed("network: ${e.message}", true)
        }

        if (remote != null && remote.minReader > readerVersion) {
            return UpdateResult.Skipped("data needs reader ${remote.minReader}, this app has $readerVersion (app update needed)")
        }
        if (remote != null && remote.dataVersion < local) {
            // stale CDN copy or a rollback attempt: never go back
            return UpdateResult.Skipped("server has data version ${remote.dataVersion}, device has $local")
        }
        val newer = remote != null && remote.dataVersion > local
        val target = if (newer) remote!! else active

        // nothing downloaded yet and nothing newer: the bundle is the data set
        if (target == null) {
            saveEtag(meta)
            return UpdateResult.UpToDate(local)
        }

        // 5a) find locally corrupted objects before planning, so they are fetched again now
        val damaged = if (deepVerify && active != null) store.verifyObjects(active) else emptyList()
        if (damaged.isNotEmpty()) log("re-fetching damaged files: $damaged")

        // 2) plan
        val need = target.files.values.filter { e ->
            !store.hasObject(e) && bundle?.files?.get(e.name)?.sha256 != e.sha256
        }
        val needBytes = need.sumOf { it.size }
        if (store.root.usableSpace < needBytes * 2 + 5L * 1024 * 1024) {
            return failed("not enough free space for ${needBytes / 1024} KB", true)
        }

        // 3) download
        val failedNames = ArrayList<String>()
        var gzBytes = 0L
        for (e in need) {
            try {
                val r = fetcher.fetch(base + e.objectPath, null, maxBytes = e.gzSize)
                    ?: throw IOException("unexpected 304 for ${e.objectPath}")
                r.use { store.installObject(e, it.body) }
                gzBytes += e.gzSize
                log("got ${e.name} (${e.gzSize} B)")
            } catch (x: CorruptFileException) {
                log("rejected ${x.message}"); failedNames += e.name
            } catch (x: IOException) {
                log("download failed ${e.name}: ${x.message}"); failedNames += e.name
            }
        }
        if (failedNames.isNotEmpty()) {
            return failed("${failedNames.size} file(s) failed: ${failedNames.take(5)}", true)
        }

        // 4) switch
        if (newer) {
            store.activate(target)
            saveEtag(meta)
            store.gc(listOf(target, active, store.previousManifest()))
            return UpdateResult.Updated(local, target.dataVersion, need.map { it.name }, gzBytes)
        }
        saveEtag(meta)
        store.gc(listOf(active, store.previousManifest()))
        return UpdateResult.UpToDate(local, need.map { it.name })
    }

    private fun saveEtag(meta: java.util.Properties) {
        meta.getProperty("pending_etag")?.let { if (it.isNotEmpty()) meta.setProperty("etag", it) }
        meta.remove("pending_etag")
        meta.setProperty("last_ok", System.currentTimeMillis().toString())
        store.meta = meta
    }

    private fun failed(why: String, retryable: Boolean): UpdateResult {
        log(why)
        return UpdateResult.Failed(why, retryable)
    }
}
