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
import androidx.core.location.LocationManagerCompat
import com.devmandir.app.ui.LocResult
import java.util.concurrent.atomic.AtomicBoolean

/**
 * One position for picking the nearest data city, with the platform LocationManager (no Google Play
 * services needed). Coarse or fine permission is enough. Asks every enabled provider at once (fused on
 * Android 12+, network, GPS) and takes the first fix; a last-known fix from the past 6 hours is used at once.
 * Calls back on the main thread exactly once.
 */
class LocationHelper(private val context: Context) {
    private val main = Handler(Looper.getMainLooper())

    fun hasPermission(): Boolean =
        listOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION).any {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

    fun servicesOn(): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return runCatching { LocationManagerCompat.isLocationEnabled(lm) }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    fun current(timeoutMs: Long = 20_000, onResult: (LocResult) -> Unit) {
        val done = AtomicBoolean(false)
        val cancels = ArrayList<() -> Unit>()
        fun finish(r: LocResult) {
            if (done.compareAndSet(false, true)) main.post { cancels.forEach { runCatching { it() } }; onResult(r) }
        }
        fun finishLoc(loc: Location?) { if (loc != null) finish(LocResult.Ok(loc.latitude, loc.longitude)) }

        if (!hasPermission()) { finish(LocResult.Denied); return }
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: run { finish(LocResult.NoFix); return }
        if (!servicesOn()) { finish(LocResult.ServicesOff); return }

        val candidates = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER); add(LocationManager.GPS_PROVIDER); add(LocationManager.PASSIVE_PROVIDER)
        }
        val providers = candidates.filter { p ->
            runCatching { lm.allProviders.contains(p) && lm.isProviderEnabled(p) }.getOrDefault(false)
        }

        // A recent last-known fix is good enough: the data cities are far apart.
        val sixHours = 6 * 3600_000L
        val last = providers.mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }
        if (last != null && System.currentTimeMillis() - last.time < sixHours) { finishLoc(last); return }

        val active = providers.filter { it != LocationManager.PASSIVE_PROVIDER }
        if (active.isEmpty()) {
            if (last != null) finishLoc(last) else finish(LocResult.ServicesOff)
            return
        }
        main.postDelayed({ if (last != null) finishLoc(last) else finish(LocResult.NoFix) }, timeoutMs)
        for (p in active) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val signal = CancellationSignal()
                    cancels += { signal.cancel() }
                    lm.getCurrentLocation(p, signal, context.mainExecutor) { finishLoc(it) }
                } else {
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) = finishLoc(location)
                        @Deprecated("Deprecated in Java")
                        override fun onStatusChanged(p: String?, s: Int, e: Bundle?) {}
                        override fun onProviderEnabled(p: String) {}
                        override fun onProviderDisabled(p: String) {}
                    }
                    cancels += { lm.removeUpdates(listener) }
                    @Suppress("DEPRECATION")
                    lm.requestSingleUpdate(p, listener, Looper.getMainLooper())
                }
            } catch (_: Exception) { }
        }
    }
}
