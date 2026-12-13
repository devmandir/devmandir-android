package com.devmandir.app.data.update.android

import android.content.res.AssetManager
import com.devmandir.app.data.update.BundledSource
import java.io.FileNotFoundException
import java.io.InputStream

/** The data inside the APK: app/src/main/assets/panchang/ (files + manifest.json from publish.py export-bundle). */
class AssetBundledSource(private val assets: AssetManager, private val folder: String = "panchang") : BundledSource {
    override fun open(name: String): InputStream? {
        if (name.contains('/') || name.startsWith(".")) return null
        return try { assets.open("$folder/$name") } catch (_: FileNotFoundException) { null }
    }

    override fun manifestBytes(): ByteArray? = open("manifest.json")?.use { it.readBytes() }
}
