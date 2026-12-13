package com.devmandir.app.data.update

/** Data-reader version of this app build. The server's `min_reader` must be <= this, or the update waits
 *  for an app update. Raise it when the app learns to read a newer file schema. */
const val READER_VERSION = 2

/** The only manifest layout this client understands (manifest.json "format"). */
const val MANIFEST_FORMAT = 1

/** No single data file may be bigger than this (raw bytes); same limit as the server's publish job. */
const val MAX_FILE_BYTES = 8L * 1024 * 1024

/** Placeholder until the data domain exists. With it (or a blank URL) the updater does nothing and the app
 *  simply uses its bundled data. Replace with e.g. "https://data.<your domain>/panchang/". */
const val PLACEHOLDER_BASE_URL = "https://data.example.com/panchang/"

/** False for a blank URL or the example.com placeholder. */
fun isConfiguredBaseUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val host = try { java.net.URI(url.trim()).host ?: return false } catch (_: Exception) { return false }
    return !(host == "example.com" || host.endsWith(".example.com"))
}

class ManifestException(msg: String) : Exception(msg)

data class FileEntry(
    val name: String,
    val sha256: String,
    val size: Long,
    val gzSize: Long,
    val objectPath: String,
)

/** One release as published by update_system/server/publish.py. */
class Manifest(
    val format: Int,
    val dataVersion: Long,
    val minReader: Int,
    val recordSchema: Int,
    val companionSchema: Int,
    val engineVersion: String,
    val years: List<Int>,
    val files: Map<String, FileEntry>,
    /** Exact bytes it was parsed from (stored as-is, and what a signature covers). */
    val raw: ByteArray,
) {
    val totalSize: Long get() = files.values.sumOf { it.size }

    companion object {
        private val NAME = Regex("^[a-z0-9_]{1,64}\\.json$")
        private val SHA = Regex("^[0-9a-f]{64}$")

        fun parse(bytes: ByteArray): Manifest {
            val root = try {
                MiniJson.parse(String(bytes, Charsets.UTF_8))
            } catch (e: MiniJson.JsonError) {
                throw ManifestException("manifest is not JSON: ${e.message}")
            } as? Map<*, *> ?: throw ManifestException("manifest is not an object")

            fun long(m: Map<*, *>, k: String): Long =
                (m[k] as? Long) ?: throw ManifestException("'$k' missing or not an integer")

            val format = long(root, "format").toInt()
            if (format != MANIFEST_FORMAT) throw ManifestException("unknown manifest format $format")
            val version = long(root, "data_version")
            if (version < 1) throw ManifestException("bad data_version $version")
            val schema = root["schema"] as? Map<*, *> ?: throw ManifestException("'schema' missing")
            val years = (root["years"] as? List<*>)?.map { (it as? Long)?.toInt() ?: throw ManifestException("bad year") }
                ?: throw ManifestException("'years' missing")
            val filesObj = root["files"] as? Map<*, *> ?: throw ManifestException("'files' missing")
            val files = LinkedHashMap<String, FileEntry>()
            for ((k, v) in filesObj) {
                val name = k as String
                if (!NAME.matches(name)) throw ManifestException("bad file name '$name'")
                val e = v as? Map<*, *> ?: throw ManifestException("bad entry for $name")
                val sha = e["sha256"] as? String ?: throw ManifestException("no sha256 for $name")
                if (!SHA.matches(sha)) throw ManifestException("bad sha256 for $name")
                val size = long(e, "size")
                val gz = long(e, "gz_size")
                if (size !in 1..MAX_FILE_BYTES || gz !in 1..MAX_FILE_BYTES) throw ManifestException("bad size for $name")
                val obj = e["object"] as? String ?: throw ManifestException("no object for $name")
                // The object path is fully determined by the hash: a manifest cannot point anywhere else.
                if (obj != "objects/${sha.substring(0, 2)}/$sha.gz") throw ManifestException("bad object path for $name")
                files[name] = FileEntry(name, sha, size, gz, obj)
            }
            if ("index.json" !in files) throw ManifestException("index.json not in the release")
            return Manifest(
                format = format,
                dataVersion = version,
                minReader = long(root, "min_reader").toInt(),
                recordSchema = long(schema, "record").toInt(),
                companionSchema = long(schema, "companion").toInt(),
                engineVersion = root["engine_version"] as? String ?: "",
                years = years,
                files = files,
                raw = bytes,
            )
        }
    }
}
