package com.devmandir.app.data.update.android

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.devmandir.app.data.update.HttpFetcher
import com.devmandir.app.data.update.PanchangUpdater
import com.devmandir.app.data.update.UpdateResult
import com.devmandir.app.data.update.isConfiguredBaseUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Runs one PanchangUpdater check in the background. Data in use only changes after a fully verified download. */
class PanchangUpdateWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val cfg = PanchangData.config ?: return@withContext Result.success()   // not configured: nothing to do
        if (!isConfiguredBaseUrl(cfg.baseUrl)) return@withContext Result.success()  // placeholder URL: bundle only
        val updater = PanchangUpdater(
            baseUrl = cfg.baseUrl,
            store = PanchangData.store(applicationContext),
            bundled = AssetBundledSource(applicationContext.assets),
            fetcher = HttpFetcher(),
            publicKeyBase64 = cfg.publicKey,
            log = { Log.i(TAG, it) },
        )
        when (val r = updater.run()) {
            is UpdateResult.Updated -> { Log.i(TAG, "data ${r.from} -> ${r.to}, ${r.downloaded.size} files"); Result.success() }
            is UpdateResult.UpToDate, is UpdateResult.Skipped -> Result.success()
            is UpdateResult.Failed ->
                // retry with exponential backoff (30 min, 1 h, 2 h, ...); after 5 tries wait for next week's run
                if (r.retryable && runAttemptCount < 5) Result.retry() else Result.success()
        }
    }

    companion object { private const val TAG = "PanchangUpdate" }
}
