package com.devmandir.app.android

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import java.util.concurrent.atomic.AtomicBoolean

/**
 * One coarse position for picking the nearest data city. Uses the platform LocationManager (no Google
 * Play services). Calls back on the main thread exactly once, with null if there is no permission, no
 * provider, or no fix within the timeout.
 */
class LocationHelper(private val context: Context) {
    private val main = Handler(Looper.getMainLooper())

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun current(timeoutMs: Long = 10_000, onResult: (Pair<Double, Double>?) -> Unit) {
        val done = AtomicBoolean(false)
        fun finish(loc: Location?) {
            if (done.compareAndSet(false, true)) main.post { onResult(loc?.let { it.latitude to it.longitude }) }
        }
        if (!hasPermission()) { finish(null); return }
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: run { finish(null); return }
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            .filter { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }

        // A recent last-known fix is good enough: cities are hundreds of km apart.
        val last = providers.mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }
        if (last != null) { finish(last); return }

        val provider = providers.firstOrNull { it != LocationManager.PASSIVE_PROVIDER } ?: run { finish(null); return }
        main.postDelayed({ finish(null) }, timeoutMs)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                lm.getCurrentLocation(provider, CancellationSignal(), context.mainExecutor) { finish(it) }
            } else {
                @Suppress("DEPRECATION")
                lm.requestSingleUpdate(provider, object : LocationListener {
                    override fun onLocationChanged(location: Location) = finish(location)
                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(p: String?, s: Int, e: Bundle?) {}
                    override fun onProviderEnabled(p: String) {}
                    override fun onProviderDisabled(p: String) = finish(null)
                }, Looper.getMainLooper())
            }
        } catch (_: Exception) {
            finish(null)
        }
    }
}
