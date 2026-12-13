package com.devmandir.app.android

import android.app.Application
import com.devmandir.app.BuildConfig
import com.devmandir.app.data.update.android.PanchangData
import com.devmandir.app.data.update.android.PanchangUpdateConfig
import com.devmandir.app.panchang.AssetPanchangRepository
import com.devmandir.app.panchang.PanchangRepository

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
    }
}
