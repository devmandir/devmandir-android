package com.devmandir.app.android

import android.content.res.AssetManager
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.util.concurrent.ConcurrentHashMap

/** UI pictures from assets/ui/<name> (the prototype's images), decoded once and cached. */
class AssetImages(private val assets: AssetManager) : (String) -> ImageBitmap? {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()
    private val missing = ConcurrentHashMap.newKeySet<String>()

    override fun invoke(name: String): ImageBitmap? {
        cache[name]?.let { return it }
        if (name in missing || name.contains("..")) return null
        return try {
            assets.open("ui/$name").use { BitmapFactory.decodeStream(it) }?.asImageBitmap()
                ?.also { cache[name] = it }
        } catch (_: Exception) {
            missing += name
            null
        }
    }
}
