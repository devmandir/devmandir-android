package com.devmandir.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import com.devmandir.app.panchang.CalendarEvent
import com.devmandir.app.panchang.City
import com.devmandir.app.panchang.PanchangRepository
import com.devmandir.app.ui.components.BottomNav
import com.devmandir.app.ui.components.DmHeader
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.LocalDmImages
import com.devmandir.app.ui.screens.ChatScreen
import com.devmandir.app.ui.screens.CityPickerScreen
import com.devmandir.app.ui.screens.Drawer
import com.devmandir.app.ui.screens.FestivalsScreen
import com.devmandir.app.ui.screens.HomeScreen
import com.devmandir.app.ui.screens.MandirScreen
import com.devmandir.app.ui.screens.PanchangScreen
import com.devmandir.app.ui.screens.SettingsScreen
import com.devmandir.app.ui.screens.SheetHost
import com.devmandir.app.ui.screens.StatePickerScreen
import com.devmandir.app.ui.screens.StatusScreen
import com.devmandir.app.ui.theme.Dm
import com.devmandir.app.ui.theme.DmTheme
import com.devmandir.app.ui.theme.DmZoom
import java.time.LocalDate

/** Simple key-value storage supplied by the platform (SharedPreferences on Android). */
interface Prefs {
    fun get(key: String): String?
    fun put(key: String, value: String?)
}

/**
 * Prefs keys used by the UI:
 *  - "city_id"     data city id, e.g. "delhi", "varanasi". Missing on first run (then GPS -> nearest city).
 *  - "state_code"  "मेरा राज्य" state code (StateInfo.code) for regional rows. Missing = the city's state.
 *  - "theme"       "system" (default), "light" or "dark".
 *  - "text_size"   "0" (A, default), "1" (A+), "2" (A++): text zoom 1.06 / 1.12 / 1.18.
 *  - "masa"        "purnimanta" (default) or "amanta": month names on home and in the monthly calendar.
 */
object PrefKeys {
    const val CITY = "city_id"
    const val STATE = "state_code"
    const val THEME = "theme"
    const val TEXT_SIZE = "text_size"
    const val MASA = "masa"
    const val DEFAULT_CITY = "delhi"
}

/**
 * System back for the Android glue: call `DevMandirBack.onBack()` from an OnBackPressedCallback (or
 * BackHandler). Returns true when the app handled it (closed a sheet or the menu, left an inner page, went
 * to होम); false means the app is on होम with nothing open, so the activity may finish.
 */
object DevMandirBack {
    internal var handler: (() -> Boolean)? = null
    fun onBack(): Boolean = handler?.invoke() ?: false
}

enum class Tab(val title: String, val icon: Ic) {
    Home(S.tabHome, Ic.Home),
    Panchang(S.tabPanchang, Ic.Cal),
    Chat(S.tabChat, Ic.Kundli),
    Mandir(S.tabMandir, Ic.Mandir),
    Status(S.tabStatus, Ic.Image),
}

/** Inner pages, opened over a tab. */
sealed class Route {
    object Festivals : Route()
    object Settings : Route()
    object CityPicker : Route()
    object StatePicker : Route()
}

/** Bottom sheets. */
sealed class Sheet {
    /** "जल्द आ रहा है" for a feature that has no screen yet. */
    data class Soon(val what: String) : Sheet()
    /** Details of one festival / vrat row (muhurat, parana, note). */
    data class Event(val event: CalendarEvent) : Sheet()
}

/** Panchang top tabs, in S.panchangTabs order. */
object PTab {
    const val MONTH = 0; const val DAILY = 1; const val HORA = 2; const val CHOGHADIYA = 3; const val DOGHATI = 4
    const val RAHU = 5; const val PANCHAK = 6; const val BHADRA = 7; const val MUHURAT = 8; const val LAGNA = 9
    const val GOCHAR = 10; const val ASK = 11
}

/** UI state shared by all screens. */
class AppState(
    val repo: PanchangRepository,
    private val prefs: Prefs,
    val today: () -> LocalDate,
    val nowMinutes: () -> Int,
    private val requestLocation: (onResult: (Pair<Double, Double>?) -> Unit) -> Unit,
) {
    var savedCityId by mutableStateOf(prefs.get(PrefKeys.CITY))
        private set
    var savedState by mutableStateOf(prefs.get(PrefKeys.STATE))
        private set
    var theme by mutableStateOf(prefs.get(PrefKeys.THEME) ?: "system")
        private set
    var textSize by mutableStateOf(prefs.get(PrefKeys.TEXT_SIZE)?.toIntOrNull()?.coerceIn(0, 2) ?: 0)
        private set
    var amanta by mutableStateOf(prefs.get(PrefKeys.MASA) == "amanta")
        private set

    var tab by mutableStateOf(Tab.Home)
    val stack = mutableStateListOf<Route>()
    var drawerOpen by mutableStateOf(false)
    var sheet by mutableStateOf<Sheet?>(null)
    var panchangTab by mutableStateOf(PTab.DAILY)
    var panchangDate by mutableStateOf(today())
    var calendarMonth by mutableStateOf(today().withDayOfMonth(1))
    var festMonth by mutableStateOf(today().withDayOfMonth(1))
    var festTab by mutableStateOf(0)
    var festPast by mutableStateOf(false)
    var locating by mutableStateOf(false)
    var locationFailed by mutableStateOf(false)
    /** Bumped by "फिर कोशिश करें" so screens load their data again. */
    var reload by mutableStateOf(0)

    val cityId: String get() = savedCityId ?: PrefKeys.DEFAULT_CITY

    val city: City? get() = safe { repo.city(cityId) }

    /** "मेरा राज्य": saved choice, else the city's state. */
    val stateCode: String? get() = savedState ?: city?.state

    fun setCity(c: City) { savedCityId = c.id; prefs.put(PrefKeys.CITY, c.id); reload++ }
    fun setState(code: String?) { savedState = code; prefs.put(PrefKeys.STATE, code) }
    fun setThemePref(v: String) { theme = v; prefs.put(PrefKeys.THEME, v) }
    fun setTextSizePref(v: Int) { textSize = v.coerceIn(0, 2); prefs.put(PrefKeys.TEXT_SIZE, textSize.toString()) }
    fun setAmantaPref(v: Boolean) { amanta = v; prefs.put(PrefKeys.MASA, if (v) "amanta" else "purnimanta") }

    fun soon(what: String) { drawerOpen = false; sheet = Sheet.Soon(what) }
    fun push(r: Route) { drawerOpen = false; sheet = null; stack.add(r) }
    fun pop() { if (stack.isNotEmpty()) stack.removeAt(stack.size - 1) }
    fun goTab(t: Tab) { drawerOpen = false; sheet = null; stack.clear(); tab = t }
    fun openPanchang(d: LocalDate, ptab: Int = PTab.DAILY) { panchangDate = d; panchangTab = ptab; goTab(Tab.Panchang) }
    fun openMonth(m: LocalDate = today()) { calendarMonth = m.withDayOfMonth(1); panchangTab = PTab.MONTH; goTab(Tab.Panchang) }
    fun openFestivals() { festMonth = today().withDayOfMonth(1); goTab(Tab.Home); push(Route.Festivals) }

    fun back(): Boolean = when {
        sheet != null -> { sheet = null; true }
        drawerOpen -> { drawerOpen = false; true }
        stack.isNotEmpty() -> { pop(); true }
        tab != Tab.Home -> { tab = Tab.Home; true }
        else -> false
    }

    /** GPS -> nearest data city. On failure keeps/sets Delhi and reports it. */
    fun locate(openPickerOnFail: Boolean) {
        locating = true
        locationFailed = false
        try {
            requestLocation { pos ->
                locating = false
                val c = pos?.let { safe { repo.nearestCity(it.first, it.second) } }
                if (c != null) {
                    setCity(c)
                } else {
                    locationFailed = true
                    if (savedCityId == null) {
                        savedCityId = PrefKeys.DEFAULT_CITY
                        prefs.put(PrefKeys.CITY, PrefKeys.DEFAULT_CITY)
                    }
                    if (openPickerOnFail && stack.lastOrNull() != Route.CityPicker) push(Route.CityPicker)
                }
            }
        } catch (e: Exception) {
            locating = false
            locationFailed = true
        }
    }
}

internal inline fun <T> safe(block: () -> T): T? = try { block() } catch (e: Exception) { null }

/**
 * The app. [images] optionally supplies the UI pictures by file name (assets/ui/<name>); the same can be
 * done by providing [LocalDmImages] around this call. The font comes from LocalDmFont.
 */
@Composable
fun DevMandirApp(
    repo: PanchangRepository,
    prefs: Prefs,
    today: () -> LocalDate,
    nowMinutes: () -> Int,                     // minutes since local midnight, for "current choghadiya/hora"
    requestLocation: (onResult: (Pair<Double, Double>?) -> Unit) -> Unit,  // GPS; null if denied/unavailable
    systemDark: Boolean,
    images: ((String) -> ImageBitmap?)? = null,
) {
    val app = remember(repo, prefs) { AppState(repo, prefs, today, nowMinutes, requestLocation) }
    DevMandirApp(app, systemDark, images)
}

/** Same app on a prepared [AppState] (used by the desktop preview to open a given page). */
@Composable
fun DevMandirApp(app: AppState, systemDark: Boolean, images: ((String) -> ImageBitmap?)? = null) {
    if (images != null) {
        CompositionLocalProvider(LocalDmImages provides images) { AppBody(app, systemDark) }
    } else AppBody(app, systemDark)
}

@Composable
private fun AppBody(app: AppState, systemDark: Boolean) {
    LaunchedEffect(app) {
        DevMandirBack.handler = { app.back() }
        if (app.savedCityId == null) app.locate(openPickerOnFail = true)
    }
    val dark = when (app.theme) { "light" -> false; "dark" -> true; else -> systemDark }
    DmTheme(dark, DmZoom.of(app.textSize)) {
        Box(Modifier.fillMaxSize().background(Dm.c.bg)) {
            Column(Modifier.fillMaxSize()) {
                val route = app.stack.lastOrNull()
                val picker = route == Route.CityPicker || route == Route.StatePicker
                val title = when (route) {
                    Route.Festivals -> S.titleFestivals
                    Route.Settings -> S.titleSettings
                    Route.CityPicker -> S.chooseCity
                    Route.StatePicker -> S.chooseState
                    null -> when (app.tab) {
                        Tab.Home, Tab.Chat -> S.appName
                        Tab.Panchang -> S.titlePanchang
                        Tab.Mandir -> S.titleMandir
                        Tab.Status -> S.titleStatus
                    }
                }
                DmHeader(
                    title = title,
                    home = route == null && app.tab == Tab.Home,
                    left = if (picker) Ic.Back else Ic.Menu,
                    onLeft = { if (picker) app.pop() else app.drawerOpen = true },
                    onSearch = { app.soon(S.search) },
                    onBell = { app.soon(S.notifications) },
                    onProfile = { app.soon(S.profile) },
                )
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (route) {
                        null -> when (app.tab) {
                            Tab.Home -> HomeScreen(app)
                            Tab.Panchang -> PanchangScreen(app)
                            Tab.Chat -> ChatScreen(app)
                            Tab.Mandir -> MandirScreen(app)
                            Tab.Status -> StatusScreen(app)
                        }
                        Route.Festivals -> FestivalsScreen(app)
                        Route.Settings -> SettingsScreen(app)
                        Route.CityPicker -> CityPickerScreen(app)
                        Route.StatePicker -> StatePickerScreen(app)
                    }
                }
                // As in the prototype: festivals and the calendar belong to पंचांग, settings to no tab.
                val sel = when (route) {
                    null -> app.tab
                    Route.Festivals -> Tab.Panchang
                    else -> null
                }
                BottomNav(selected = sel, onSelect = { app.goTab(it) })
            }
            if (app.drawerOpen) Drawer(app)
            SheetHost(app)
        }
    }
}
