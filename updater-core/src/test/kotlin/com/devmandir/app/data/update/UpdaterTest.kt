package com.devmandir.app.data.update

import com.sun.net.httpserver.HttpServer
import java.io.File
import java.io.FileNotFoundException
import java.net.InetSocketAddress
import java.nio.file.Files
import java.security.KeyPairGenerator
import java.security.Signature
import java.util.Base64
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UpdaterTest {
    private lateinit var tmp: File
    private lateinit var rel: TestRelease
    private lateinit var fetch: FolderFetcher
    private lateinit var store: LocalStore
    private lateinit var bundleDir: File
    private val base = "https://cdn.test/panchang/"

    private val v1 = mapOf(
        "index.json" to """{"v":1,"xv":2,"cities":[{"id":"delhi","years":[2027,2028]}]}""".toByteArray(),
        "delhi_2027.json" to ByteArray(5000) { (it % 251).toByte() },
        "delhi_2027_x.json" to """{"c":"delhi","y":2027,"f":["दीपावली"]}""".toByteArray(),
        "delhi_2028.json" to ByteArray(4000) { (it % 13).toByte() },
        "delhi_2028_x.json" to """{"c":"delhi","y":2028,"f":["होली"]}""".toByteArray(),
    )

    @BeforeTest fun setUp() {
        tmp = Files.createTempDirectory("upd").toFile()
        rel = TestRelease(File(tmp, "cdn"))
        fetch = FolderFetcher(File(tmp, "cdn"), base)
        store = LocalStore(File(tmp, "device"))
        bundleDir = File(tmp, "apk_assets")
    }

    @AfterTest fun tearDown() { tmp.deleteRecursively() }

    private fun updater(key: String? = null, reader: Int = READER_VERSION) =
        PanchangUpdater(base, store, DirectoryBundledSource(bundleDir), fetch, key, reader)

    private fun files() = PanchangFiles(store, DirectoryBundledSource(bundleDir))
    private fun read(name: String) = files().open(name).use { it.readBytes() }

    /** APK ships release 1; the server has release 1 too. */
    private fun shipV1(): ByteArray {
        val m = rel.publish(1, v1)
        rel.exportBundle(bundleDir, v1, m)
        return m
    }

    @Test fun bundleOnlyAndServerSame_noDownloads() {
        shipV1()
        val r = updater().run()
        assertEquals(UpdateResult.UpToDate(1), r)
        assertTrue(fetch.objectRequests().isEmpty())
        assertContentEquals(v1["delhi_2027_x.json"], read("delhi_2027_x.json"))
        assertEquals(PanchangFiles.Source.BUNDLED, files().openWithSource("delhi_2027.json").also { it.first.close() }.second)
    }

    @Test fun oneChangedFile_onlyThatFileIsDownloaded() {
        shipV1()
        val fixed = """{"c":"delhi","y":2027,"f":["दीपावली","सुधार"]}""".toByteArray()
        rel.publish(2, v1 + ("delhi_2027_x.json" to fixed))
        val r = updater().run()
        assertIs<UpdateResult.Updated>(r)
        assertEquals(listOf("delhi_2027_x.json"), r.downloaded)
        assertEquals(1, fetch.objectRequests().size)
        assertContentEquals(fixed, read("delhi_2027_x.json"))
        assertContentEquals(v1["delhi_2028.json"], read("delhi_2028.json"))       // still the bundled copy
        assertEquals(2, files().dataVersion())
        // second run: nothing new, nothing downloaded
        fetch.requests.clear()
        assertEquals(UpdateResult.UpToDate(2), updater().run())
        assertTrue(fetch.objectRequests().isEmpty())
    }

    @Test fun newYearAdded_downloadsOnlyNewYearAndIndex() {
        shipV1()
        val idx = """{"v":1,"xv":2,"cities":[{"id":"delhi","years":[2027,2028,2029]}]}""".toByteArray()
        rel.publish(2, v1 + mapOf("index.json" to idx, "delhi_2029.json" to ByteArray(100) { 9 },
            "delhi_2029_x.json" to "{}".toByteArray()))
        val r = updater().run() as UpdateResult.Updated
        assertEquals(setOf("index.json", "delhi_2029.json", "delhi_2029_x.json"), r.downloaded.toSet())
        assertTrue(files().exists("delhi_2029.json"))
    }

    @Test fun corruptedDownload_isRejected_andOldDataStays() {
        shipV1()
        val fixed = "{\"fix\":1}".toByteArray()
        rel.publish(2, v1 + ("delhi_2027_x.json" to fixed))
        // server serves a valid gzip of the WRONG content for the changed object
        fetch.tamper = { p, b -> if (p.startsWith("objects/")) rel.gz("{\"fix\":2}".toByteArray()) else b }
        val r = updater().run()
        assertIs<UpdateResult.Failed>(r); assertTrue(r.retryable)
        assertEquals(1, files().dataVersion())
        assertContentEquals(v1["delhi_2027_x.json"], read("delhi_2027_x.json"))
        // garbage bytes (not gzip) are rejected too
        fetch.tamper = { p, b -> if (p.startsWith("objects/")) b.copyOf(b.size / 2) else b }
        assertIs<UpdateResult.Failed>(updater().run())
        assertNull(store.activeManifest())
        // server fixed: next run succeeds
        fetch.tamper = null
        assertIs<UpdateResult.Updated>(updater().run())
        assertContentEquals(fixed, read("delhi_2027_x.json"))
    }

    @Test fun offline_failsRetryable_readsStillWork() {
        shipV1()
        rel.publish(2, v1 + ("delhi_2028_x.json" to "{}".toByteArray()))
        fetch.offline = true
        val r = updater().run()
        assertEquals(UpdateResult.Failed::class, r::class)
        assertTrue((r as UpdateResult.Failed).retryable)
        assertContentEquals(v1["delhi_2028_x.json"], read("delhi_2028_x.json"))
    }

    @Test fun partialFailure_keepsVerifiedFiles_andResumes() {
        shipV1()
        val a = "{\"a\":2}".toByteArray(); val b = "{\"b\":2}".toByteArray()
        rel.publish(2, v1 + mapOf("delhi_2027_x.json" to a, "delhi_2028_x.json" to b))
        fetch.failPaths += rel.objectPath(rel.sha(b))
        assertIs<UpdateResult.Failed>(updater().run())
        assertEquals(1, files().dataVersion())                          // nothing switched
        fetch.failPaths.clear(); fetch.requests.clear()
        val r = updater().run() as UpdateResult.Updated
        assertEquals(listOf("delhi_2028_x.json"), r.downloaded)        // only the missing one
        assertEquals(1, fetch.objectRequests().size)
    }

    @Test fun olderVersionOnServer_isIgnored() {
        shipV1()
        rel.publish(3, v1 + ("delhi_2027_x.json" to "{}".toByteArray()))
        assertIs<UpdateResult.Updated>(updater().run())
        rel.publish(2, v1)                                               // stale CDN copy / rollback attempt
        assertIs<UpdateResult.Skipped>(updater().run())
        assertEquals(3, files().dataVersion())
    }

    @Test fun newerSchema_waitsForAppUpdate() {
        shipV1()
        rel.publish(2, v1 + ("delhi_2027_x.json" to "{}".toByteArray()), minReader = 3)
        val r = updater().run()
        assertIs<UpdateResult.Skipped>(r)
        assertTrue(fetch.objectRequests().isEmpty())
        assertContentEquals(v1["delhi_2027_x.json"], read("delhi_2027_x.json"))
        assertIs<UpdateResult.Updated>(updater(reader = 3).run())       // an app build that reads schema 3 takes it
    }

    @Test fun unknownManifestFormat_isNotApplied() {
        shipV1()
        rel.publish(2, v1, format = 2)
        assertIs<UpdateResult.Failed>(updater().run())
        assertEquals(1, files().dataVersion())
    }

    @Test fun localCorruption_isRepaired() {
        shipV1()
        val fixed = "{\"fix\":1}".toByteArray()
        rel.publish(2, v1 + ("delhi_2027_x.json" to fixed))
        updater().run()
        // disk damage: same size, different bytes
        val obj = store.objectFile(rel.sha(fixed)); obj.writeBytes(ByteArray(fixed.size) { 'x'.code.toByte() })
        fetch.requests.clear()
        val r = updater().run()
        assertEquals(UpdateResult.UpToDate(2, listOf("delhi_2027_x.json")), r)
        assertContentEquals(fixed, read("delhi_2027_x.json"))
    }

    @Test fun reportCorrupt_fallsBackToBundleThenRepairs() {
        shipV1()
        val fixed = "{\"fix\":1}".toByteArray()
        rel.publish(2, v1 + ("delhi_2027_x.json" to fixed))
        updater().run()
        assertTrue(files().reportCorrupt("delhi_2027_x.json"))
        assertContentEquals(v1["delhi_2027_x.json"], read("delhi_2027_x.json"))   // bundled copy right away
        val r = updater().run()
        assertEquals(UpdateResult.UpToDate(2, listOf("delhi_2027_x.json")), r)
        assertContentEquals(fixed, read("delhi_2027_x.json"))
    }

    @Test fun yearOnlyOnServer_notYetDownloaded_isFileNotFound() {
        shipV1()
        assertFailsWith<FileNotFoundException> { files().open("delhi_2031.json") }
        assertFalse(files().exists("delhi_2031.json"))
    }

    @Test fun oldBundleWithoutManifest_downloadsEverythingOnce() {
        rel.publish(1, v1)
        rel.exportBundle(bundleDir, v1, manifest = null)
        val r = updater().run() as UpdateResult.Updated
        assertEquals(v1.keys, r.downloaded.toSet())
    }

    @Test fun etag_notModified_skipsWork() {
        shipV1()
        rel.publish(2, v1 + ("delhi_2027_x.json" to "{}".toByteArray()))
        fetch.etag = "\"e2\""
        assertIs<UpdateResult.Updated>(updater().run())
        assertEquals("\"e2\"", store.meta.getProperty("etag"))
        fetch.requests.clear()
        assertEquals(UpdateResult.UpToDate(2), updater().run())
        assertEquals(listOf("manifest.json"), fetch.requests)
    }

    @Test fun oldObjectsAreCleanedUp_previousKept() {
        shipV1()
        val a2 = "{\"v\":2}".toByteArray(); val a3 = "{\"v\":3}".toByteArray(); val a4 = "{\"v\":4}".toByteArray()
        rel.publish(2, v1 + ("delhi_2027_x.json" to a2)); updater().run()
        rel.publish(3, v1 + ("delhi_2027_x.json" to a3)); updater().run()
        assertTrue(store.objectFile(rel.sha(a2)).isFile)       // previous set kept for open readers
        rel.publish(4, v1 + ("delhi_2027_x.json" to a4)); updater().run()
        assertFalse(store.objectFile(rel.sha(a2)).isFile)      // two versions back: removed
        assertTrue(store.objectFile(rel.sha(a3)).isFile && store.objectFile(rel.sha(a4)).isFile)
    }

    @Test fun signedManifest_acceptedOnlyWithRightSignature() {
        shipV1()
        val kp = KeyPairGenerator.getInstance("EC").apply { initialize(256) }.genKeyPair()
        val pub = Base64.getEncoder().encodeToString(kp.public.encoded)
        val m = rel.publish(2, v1 + ("delhi_2027_x.json" to "{}".toByteArray()))
        fun sign(b: ByteArray) = Signature.getInstance("SHA256withECDSA").run { initSign(kp.private); update(b); Base64.getEncoder().encode(sign()) }
        File(rel.dir, "releases").mkdirs()
        File(rel.dir, "releases/2.sig").writeBytes(sign("tampered".toByteArray()))
        assertIs<UpdateResult.Failed>(updater(key = pub).run())
        assertEquals(1, files().dataVersion())
        File(rel.dir, "releases/2.sig").writeBytes(sign(m))
        assertIs<UpdateResult.Updated>(updater(key = pub).run())
    }

    @Test fun placeholderUrl_doesNothing_appUsesBundle() {
        shipV1()
        rel.publish(2, v1 + ("delhi_2027_x.json" to "{}".toByteArray()))
        val r = PanchangUpdater(PLACEHOLDER_BASE_URL, store, DirectoryBundledSource(bundleDir), fetch).run()
        assertIs<UpdateResult.Skipped>(r)
        assertTrue(fetch.requests.isEmpty())
        assertContentEquals(v1["delhi_2027_x.json"], read("delhi_2027_x.json"))
        assertFalse(isConfiguredBaseUrl("")); assertFalse(isConfiguredBaseUrl("https://data.example.com/x/"))
        assertTrue(isConfiguredBaseUrl("https://data.devmandir.in/panchang/"))
    }

    @Test fun manifestRejectsPathTricks() {
        fun m(name: String, obj: String? = null) = """{"format":1,"data_version":1,"min_reader":2,"schema":{"record":1,"companion":2},
            "years":[2027],"files":{"index.json":{"sha256":"${"a".repeat(64)}","size":1,"gz_size":1,"object":"objects/aa/${"a".repeat(64)}.gz"},
            "$name":{"sha256":"${"b".repeat(64)}","size":1,"gz_size":1,"object":"${obj ?: "objects/bb/${"b".repeat(64)}.gz"}"}}}""".toByteArray()
        Manifest.parse(m("delhi_2027.json"))
        assertFailsWith<ManifestException> { Manifest.parse(m("../evil.json")) }
        assertFailsWith<ManifestException> { Manifest.parse(m("delhi_2027.json", "https://evil.example/x.gz")) }
        assertFailsWith<ManifestException> { Manifest.parse("{\"format\":1".toByteArray()) }
    }

    @Test fun miniJson_handlesUnicodeAndNesting() {
        val v = MiniJson.parse("""{"a":[1,-2.5,true,null,"स देव \"x\""],"b":{}}""") as Map<*, *>
        assertEquals(listOf(1L, -2.5, true, null, "स देव \"x\""), v["a"])
        assertFailsWith<MiniJson.JsonError> { MiniJson.parse("[1,]") }
    }

    @Test fun realHttp_withJdkServer() {
        shipV1()
        val fixed = "{\"http\":1}".toByteArray()
        rel.publish(2, v1 + ("delhi_2027_x.json" to fixed))
        var gzipped = 0; var gzipAskedForObject = false
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { ex ->
            val f = File(rel.dir, ex.requestURI.path.removePrefix("/rel/"))
            val wantsGzip = ex.requestHeaders.getFirst("Accept-Encoding")?.contains("gzip") == true
            if (f.isFile) {
                var b = f.readBytes()
                if (wantsGzip && f.name == "manifest.json") { b = rel.gz(b); ex.responseHeaders.add("Content-Encoding", "gzip"); gzipped++ }
                if (wantsGzip && f.name != "manifest.json") gzipAskedForObject = true
                ex.sendResponseHeaders(200, b.size.toLong()); ex.responseBody.use { it.write(b) }
            }
            else { ex.sendResponseHeaders(404, -1); ex.close() }
        }
        server.start()
        try {
            val url = "http://127.0.0.1:${server.address.port}/rel/"
            assertFailsWith<java.io.IOException> { HttpFetcher().fetch(url + "manifest.json") }   // http refused by default
            val r = PanchangUpdater(url, store, DirectoryBundledSource(bundleDir), HttpFetcher(allowPlainHttpLocalhost = true)).run()
            assertEquals(listOf("delhi_2027_x.json"), (r as UpdateResult.Updated).downloaded)
            assertContentEquals(fixed, read("delhi_2027_x.json"))
            assertEquals(1, gzipped)                 // manifest came compressed and was decoded
            assertFalse(gzipAskedForObject)          // objects fetched as-is
        } finally { server.stop(0) }
    }
}
