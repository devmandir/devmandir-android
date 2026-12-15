package com.devmandir.app.android

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/** The स्टेटस photo: the picked image, scaled down to at most 720 px, kept in the app's own files. */
object PhotoStore {
    private const val MAX = 720
    private fun file(ctx: Context) = File(ctx.filesDir, "status_photo.jpg")

    fun save(ctx: Context, uri: Uri): ImageBitmap? = runCatching {
        val bmp: Bitmap = if (Build.VERSION.SDK_INT >= 28) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(ctx.contentResolver, uri)) { dec, info, _ ->
                val w = info.size.width; val h = info.size.height
                val k = maxOf(w, h).toFloat() / MAX
                if (k > 1f) dec.setTargetSize((w / k).toInt().coerceAtLeast(1), (h / k).toInt().coerceAtLeast(1))
                dec.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return null
        }
        file(ctx).outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 88, it) }
        bmp.asImageBitmap()
    }.getOrNull()

    fun load(ctx: Context): ImageBitmap? = runCatching {
        val f = file(ctx)
        if (f.exists()) BitmapFactory.decodeFile(f.path)?.asImageBitmap() else null
    }.getOrNull()

    fun clear(ctx: Context) { runCatching { file(ctx).delete() } }
}
