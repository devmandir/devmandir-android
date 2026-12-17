package com.devmandir.app.android

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import com.devmandir.app.android.vmandir.VirtualMandirPage
import com.devmandir.app.ui.area.mandir.PlatformPages
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.devmandir.app.BuildConfig
import com.devmandir.app.R
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.DevMandirApp
import com.devmandir.app.ui.DevMandirBack
import com.devmandir.app.ui.LocResult
import com.devmandir.app.ui.PTab
import com.devmandir.app.ui.PrefKeys
import com.devmandir.app.ui.Tab
import com.devmandir.app.ui.registerAllPages
import com.devmandir.app.ui.theme.LocalDmFont
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** The panchang data is computed for IST (+5:30), so "today" and "now" are taken in India's time zone. */
private val IST: ZoneId = ZoneId.of("Asia/Kolkata")

class MainActivity : ComponentActivity() {

    private lateinit var location: LocationHelper
    private var pendingLocation: ((LocResult) -> Unit)? = null

    private val askLocation = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { res ->
        val cb = pendingLocation ?: return@registerForActivityResult
        pendingLocation = null
        if (res.values.any { it } || location.hasPermission()) {
            location.current(onResult = cb)
        } else {
            // Denied. If Android will no longer show the dialog, only the app settings can grant it.
            val canAskAgain = shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_COARSE_LOCATION)
            cb(if (canAskAgain) LocResult.Denied else LocResult.DeniedForever)
        }
    }

    private var pendingPhoto: ((androidx.compose.ui.graphics.ImageBitmap?) -> Unit)? = null
    private val pickPhoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val cb = pendingPhoto ?: return@registerForActivityResult
        pendingPhoto = null
        cb(uri?.let { PhotoStore.save(this, it) })
    }

    private val notoSans = FontFamily(
        Font(R.font.noto_sans_devanagari_regular, FontWeight.Normal),
        Font(R.font.noto_sans_devanagari_bold, FontWeight.Bold),
    )

    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Edge to edge on every Android version (Android 15 forces it anyway); the UI pads for the bars itself.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        location = LocationHelper(this)
        val app = application as DevMandirApplication
        val prefs = AndroidPrefs(this)
        val images = AssetImages(assets)
        val platform = AndroidPlatform(this) { cb ->
            pendingPhoto = cb
            runCatching { pickPhoto.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                .onFailure { pendingPhoto = null; cb(null) }
        }
        // Debug and e2e builds only: tests preset the city/theme and open one page
        // (adb shell am start ... --es dm_city delhi --es dm_theme dark --es dm_screen kundli).
        if (BuildConfig.TEST_HOOKS) {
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

        val requestLocation: (onResult: (LocResult) -> Unit) -> Unit = { cb ->
            if (location.hasPermission()) location.current(onResult = cb)
            else {
                pendingLocation = cb
                askLocation.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
            }
        }

        // Ami's virtual mandir ("आज के दर्शन") is the mandir tab on Android.
        com.devmandir.app.ui.components.PlatformMods.popupRoot = Modifier.semantics { testTagsAsResourceId = true }
        PlatformPages.virtualMandir = { st -> VirtualMandirPage(st) }

        // Keep a phone's own "dark mode for apps" from recolouring our colours (Ami, 17 Dec: dark yellow looked bluish).
        if (android.os.Build.VERSION.SDK_INT >= 29) window.decorView.isForceDarkAllowed = false
        setContent {
            val state = remember {
                registerAllPages()
                AppState(
                    repo = app.repo,
                    prefs = prefs,
                    today = { LocalDate.now(IST) },
                    nowMinutes = { LocalTime.now(IST).let { it.hour * 60 + it.minute } },
                    requestLocation = requestLocation,
                    platform = platform,
                    gocharText = { assets.open("gochar.json").bufferedReader().use { it.readText() } },
                    muhuratListsText = { assets.open("muhurat_checked.txt").bufferedReader().use { it.readText() } },
                    mandirText = { assets.open("mandir/temples.json").bufferedReader().use { it.readText() } },
                ).also { st -> st.headingSource = { cb -> HeadingSensor.start(this@MainActivity, cb) } }
                .also { if (BuildConfig.TEST_HOOKS) { if (intent?.hasExtra("dm_screen") == true) { it.toastMs = 15000L; it.testMode = true }; openDebugScreen(it, intent?.getStringExtra("dm_screen")) } }
                .also { if (!it.testMode && savedInstanceState == null) it.splashDone = false }
            }
            // Status and navigation bars follow the app's theme (light, dark or system), not only the system.
            val onTemple = state.tab == Tab.Mandir && state.stack.isEmpty()
            val dark = state.isDark
            LaunchedEffect(dark, onTemple) {
                // The app draws its own bar backgrounds (edge to edge), so the system bars stay see-through.
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark && !onTemple
                    isAppearanceLightNavigationBars = !dark
                }
            }
            val topBg = Color(if (dark) 0xFF16100A else 0xFFFCF8EE)
            val navBg = Color(if (dark) 0xFF16100A else 0xFFFFFFFF) // dark: same as the header and bottom bar (Ami, 17 Dec)
            CompositionLocalProvider(LocalDmFont provides notoSans) {
                Column(Modifier.fillMaxSize().background(if (onTemple) Color(0xFF211308) else topBg)) {
                    // On the virtual mandir the temple stage runs up under the status bar (to the camera);
                    // every other page starts below it.
                    if (!onTemple) Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(topBg))
                    // Test tags become resource ids, so Maestro / UiAutomator can find buttons by id.
                    Box(
                        Modifier.fillMaxWidth().weight(1f)
                            .windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.navigationBars))
                            .semantics { testTagsAsResourceId = true }.testTag("dm_root"),
                    ) {
                        DevMandirApp(state, systemDark = isSystemInDarkTheme(), images = images)
                    }
                    Spacer(Modifier.fillMaxWidth().windowInsetsBottomHeight(WindowInsets.navigationBars).background(navBg))
                }
            }
        }
    }

    /** Debug-only entry for tests: opens one page by prototype id (or a panchang top tab / the menu). */
    private fun openDebugScreen(s: AppState, screen: String?) {
        when (screen) {
            null, "home" -> Unit
            "choghadiya" -> s.openPanchang(s.today(), PTab.CHOGHADIYA)
            "hora" -> s.openPanchang(s.today(), PTab.HORA)
            "lagna" -> s.openPanchang(s.today(), PTab.LAGNA)
            "month" -> s.openMonth()
            "festivals" -> s.openFestivals()
            "drawer" -> s.drawerOpen = true
            "chat" -> s.goTab(Tab.Chat)
            else -> s.open(screen)
        }
    }
}
