package com.devmandir.app.android

import android.app.Application
import com.devmandir.app.BuildConfig
import com.devmandir.app.data.update.android.PanchangData
import com.devmandir.app.data.update.android.PanchangUpdateConfig
import com.devmandir.app.panchang.AssetPanchangRepository
import com.devmandir.app.panchang.PanchangRepository
import com.devmandir.app.ui.PrefKeys
import java.time.LocalDate
import java.time.ZoneId

class DevMandirApplication : Application() {

    /** One repository for the whole app. Reads downloaded data if an update is in place, else the APK's assets. */
    val repo: PanchangRepository by lazy {
        val files = PanchangData.files(this)
        AssetPanchangRepository({ name -> files.open(name) })
    }

    override fun onCreate() {
        super.onCreate()
        PanchangData.configure(
            PanchangUpdateConfig(
                baseUrl = BuildConfig.PANCHANG_DATA_URL,
                publicKey = BuildConfig.PANCHANG_DATA_KEY.ifBlank { null },
            )
        )
        // Weekly check; with the placeholder URL the worker returns at once and nothing is downloaded.
        PanchangData.scheduleWeekly(this)
        // Read today's data for the saved city on a background thread, so the first screen finds it
        // already parsed and the main thread is not busy reading files at start-up.
        Thread {
            try {
                val city = AndroidPrefs(this).get(PrefKeys.CITY) ?: PrefKeys.DEFAULT_CITY
                val today = LocalDate.now(ZoneId.of("Asia/Kolkata"))
                repo.day(city, today, null)
                repo.upcoming(city, today, 30, null)
            } catch (_: Exception) {
            }
        }.apply { priority = Thread.NORM_PRIORITY - 1; isDaemon = true }.start()
    }
}
