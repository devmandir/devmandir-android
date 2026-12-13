package com.devmandir.app.android

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.devmandir.app.R
import com.devmandir.app.BuildConfig
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.DevMandirApp
import com.devmandir.app.ui.DevMandirBack
import com.devmandir.app.ui.PTab
import com.devmandir.app.ui.PrefKeys
import com.devmandir.app.ui.Route
import com.devmandir.app.ui.Tab
import com.devmandir.app.ui.theme.LocalDmFont
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** The panchang data is computed for IST (+5:30), so "today" and "now" are taken in India's time zone. */
private val IST: ZoneId = ZoneId.of("Asia/Kolkata")

class MainActivity : ComponentActivity() {

    private lateinit var location: LocationHelper
    private var pendingLocation: ((Pair<Double, Double>?) -> Unit)? = null

    private val askLocation = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val cb = pendingLocation ?: return@registerForActivityResult
        pendingLocation = null
        if (granted) location.current(onResult = cb) else cb(null)
    }

    private val notoSans = FontFamily(
        Font(R.font.noto_sans_devanagari_regular, FontWeight.Normal),
        Font(R.font.noto_sans_devanagari_bold, FontWeight.Bold),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        location = LocationHelper(this)
        val app = application as DevMandirApplication
        val prefs = AndroidPrefs(this)
        val images = AssetImages(assets)
        // Debug builds only: the emulator smoke test presets the city/theme and opens one screen
        // (adb shell am start ... --es dm_city delhi --es dm_theme dark --es dm_screen panchang).
        if (BuildConfig.DEBUG) {
            intent?.getStringExtra("dm_city")?.let { prefs.put(PrefKeys.CITY, it) }
            intent?.getStringExtra("dm_theme")?.let { prefs.put(PrefKeys.THEME, it) }
        }

        // System back: the UI closes its sheet/drawer/inner page first; on home with nothing open, leave the app.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!DevMandirBack.onBack()) {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                    isEnabled = true
                }
            }
        })

        setContent {
            val requestLocation = remember {
                { cb: (Pair<Double, Double>?) -> Unit ->
                    if (location.hasPermission()) location.current(onResult = cb)
                    else { pendingLocation = cb; askLocation.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }
                }
            }
            val state = remember {
                AppState(
                    repo = app.repo,
                    prefs = prefs,
                    today = { LocalDate.now(IST) },
                    nowMinutes = { LocalTime.now(IST).let { it.hour * 60 + it.minute } },
                    requestLocation = requestLocation,
                ).also { if (BuildConfig.DEBUG) openDebugScreen(it, intent?.getStringExtra("dm_screen")) }
            }
            CompositionLocalProvider(LocalDmFont provides notoSans) {
                DevMandirApp(state, systemDark = isSystemInDarkTheme(), images = images)
            }
        }
    }

    /** Debug-only entry for the emulator smoke test: opens one screen by name. */
    private fun openDebugScreen(s: AppState, screen: String?) {
        when (screen) {
            null, "home" -> Unit
            "panchang" -> s.goTab(Tab.Panchang)
            "choghadiya" -> { s.goTab(Tab.Panchang); s.panchangTab = PTab.CHOGHADIYA }
            "hora" -> { s.goTab(Tab.Panchang); s.panchangTab = PTab.HORA }
            "lagna" -> { s.goTab(Tab.Panchang); s.panchangTab = PTab.LAGNA }
            "month" -> s.openMonth()
            "festivals" -> s.openFestivals()
            "settings" -> s.push(Route.Settings)
            "drawer" -> s.drawerOpen = true
            "chat" -> s.goTab(Tab.Chat)
            "mandir" -> s.goTab(Tab.Mandir)
            "status" -> s.goTab(Tab.Status)
        }
    }
}
