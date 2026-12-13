package com.devmandir.app.data.update

import java.io.File
import java.security.MessageDigest
import kotlin.system.exitProcess

/**
 * Runs the real client code from the command line, for the end-to-end test (update_system/e2e/e2e_test.py).
 *   update --base-url URL --store DIR --bundle DIR [--public-key B64] [--deep-verify false]
 *   read   --store DIR --bundle DIR --name delhi_2027_x.json      (prints sha256 and where it came from)
 *   corrupt --store DIR --bundle DIR --name F                      (reportCorrupt)
 * Prints one JSON line.
 */
fun main(args: Array<String>) {
    if (args.isEmpty()) { System.err.println("usage: update|read|corrupt --store DIR --bundle DIR ..."); exitProcess(2) }
    val opts = args.drop(1).chunked(2).associate { it[0].removePrefix("--") to it.getOrElse(1) { "" } }
    val store = LocalStore(File(opts.getValue("store")))
    val bundle = DirectoryBundledSource(File(opts.getValue("bundle")))
    when (args[0]) {
        "update" -> {
            val r = PanchangUpdater(
                opts.getValue("base-url"), store, bundle, HttpFetcher(allowPlainHttpLocalhost = true),
                publicKeyBase64 = opts["public-key"], deepVerify = opts["deep-verify"] != "false",
                log = { System.err.println(it) },
            ).run()
            println(when (r) {
                is UpdateResult.Updated -> """{"result":"Updated","from":${r.from},"to":${r.to},"downloaded":${r.downloaded.json()},"bytes":${r.bytes}}"""
                is UpdateResult.UpToDate -> """{"result":"UpToDate","version":${r.version},"repaired":${r.repaired.json()}}"""
                is UpdateResult.Skipped -> """{"result":"Skipped","reason":${r.reason.q()}}"""
                is UpdateResult.Failed -> """{"result":"Failed","retryable":${r.retryable},"reason":${r.reason.q()}}"""
            })
        }
        "read" -> {
            val files = PanchangFiles(store, bundle)
            val (s, src) = files.openWithSource(opts.getValue("name"))
            val sha = s.use { MessageDigest.getInstance("SHA-256").digest(it.readBytes()).toHex() }
            println("""{"name":${opts.getValue("name").q()},"sha256":"$sha","source":"$src","data_version":${files.dataVersion()}}""")
        }
        "corrupt" -> println("""{"dropped":${PanchangFiles(store, bundle).reportCorrupt(opts.getValue("name"))}}""")
        else -> exitProcess(2)
    }
}

private fun String.q() = "\"" + replace("\\", "\\\\").replace("\"", "\\\"") + "\""
private fun List<String>.json() = joinToString(",", "[", "]") { it.q() }
