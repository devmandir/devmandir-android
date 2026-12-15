package com.devmandir.app.android

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import com.devmandir.app.ui.Platform

/** Phone actions for the UI (settings screens, share, links, copy, vibration, exit). */
class AndroidPlatform(
    private val activity: Activity,
    private val photoPicker: ((androidx.compose.ui.graphics.ImageBitmap?) -> Unit) -> Unit = { it(null) },
) : Platform {
    private fun start(i: Intent): Boolean = try { activity.startActivity(i); true } catch (_: ActivityNotFoundException) { false } catch (_: SecurityException) { false }

    override fun openLocationSettings() { start(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }

    override fun openAppSettings() {
        start(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", activity.packageName, null)))
    }

    override fun share(text: String) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        start(Intent.createChooser(send, null))
    }

    override fun openUrl(url: String): Boolean = start(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

    override fun copy(text: String) {
        val cm = activity.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText("Dev Mandir", text))
    }

    override fun vibrate(ms: Long) {
        val v = activity.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            else @Suppress("DEPRECATION") v.vibrate(ms)
        }
    }

    override fun exit() { activity.finishAffinity() }

    override fun pickPhoto(onResult: (androidx.compose.ui.graphics.ImageBitmap?) -> Unit) = photoPicker(onResult)
    override fun savedPhoto() = PhotoStore.load(activity)
    override fun clearPhoto() = PhotoStore.clear(activity)
}
