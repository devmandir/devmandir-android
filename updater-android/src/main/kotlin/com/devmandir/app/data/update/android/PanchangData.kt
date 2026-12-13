package com.devmandir.app.data.update.android

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.devmandir.app.data.update.LocalStore
import com.devmandir.app.data.update.PanchangFiles
import com.devmandir.app.data.update.PLACEHOLDER_BASE_URL
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Entry point for the app.
 *
 *   // Application.onCreate():
 *   PanchangData.configure(PanchangUpdateConfig(BuildConfig.PANCHANG_DATA_URL, BuildConfig.PANCHANG_DATA_KEY))
 *   // app/build.gradle.kts, defaultConfig { buildConfigField("String", "PANCHANG_DATA_URL",
 *   //     "\"https://data.example.com/panchang/\"") ... }   <- placeholder until the domain exists
 *   PanchangData.scheduleWeekly(this)
 *
 *   // BundlePanchangProvider: replace context.assets.open("panchang/$key.json") with
 *   PanchangData.files(context).open("$key.json")
 */
data class PanchangUpdateConfig(
    /** https URL of the release folder (the one that holds manifest.json), e.g. from
     *  BuildConfig.PANCHANG_DATA_URL. Left as the placeholder, no update check runs and the app uses its
     *  bundled data. */
    val baseUrl: String = PLACEHOLDER_BASE_URL,
    /** Base64 public key from publish.py keygen; null = manifest signature not checked. */
    val publicKey: String? = null,
)

object PanchangData {
    private const val WORK_NAME = "panchang-data-update"
    @Volatile internal var config: PanchangUpdateConfig? = null
    @Volatile private var files: PanchangFiles? = null

    fun configure(c: PanchangUpdateConfig) { config = c }

    internal fun store(context: Context) = LocalStore(File(context.applicationContext.filesDir, "panchang_update"))

    /** Reader for panchang files: downloaded data if present, else the bundled assets. Never uses the network. */
    fun files(context: Context): PanchangFiles =
        files ?: synchronized(this) {
            files ?: PanchangFiles(store(context), AssetBundledSource(context.applicationContext.assets)).also { files = it }
        }

    private val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)     // any network: Wi-Fi or mobile data (updates are small)
        .setRequiresStorageNotLow(true)
        .build()

    /** Weekly check; safe to call on every app start (KEEP leaves an existing schedule alone). */
    fun scheduleWeekly(context: Context) {
        val req = PeriodicWorkRequestBuilder<PanchangUpdateWorker>(7, TimeUnit.DAYS, 1, TimeUnit.DAYS)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, req)
    }

    /** One check now (e.g. from a "check for data update" button, or on first launch). */
    fun checkNow(context: Context) {
        val req = OneTimeWorkRequestBuilder<PanchangUpdateWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork("$WORK_NAME-now", ExistingWorkPolicy.KEEP, req)
    }
}
