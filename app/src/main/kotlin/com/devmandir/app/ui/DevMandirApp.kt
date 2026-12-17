package com.devmandir.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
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
import com.devmandir.app.ui.components.ToastHost
import com.devmandir.app.ui.screens.Drawer
import com.devmandir.app.ui.screens.SheetHost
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

enum class Tab(val title: String, val icon: Ic, val id: String) {
    Home(S.tabHome, Ic.Home, "home"),
    Panchang(S.tabPanchang, Ic.Cal, "panchang"),
    Chat(S.tabChat, Ic.Kundli, "aichat"),
    Mandir(S.tabMandir, Ic.Mandir, "mandir"),
    Status(S.tabStatus, Ic.Image, "status"),
}

/**
 * An inner page opened over a tab. [id] is the prototype's page id (v-<id> / data-go="<id>"), e.g.
 * "kundli", "jaap", "festivals". [arg] is an optional page argument (a temple id, a chapter, ...).
 */
data class Route(val id: String, val arg: String? = null) {
    companion object {
        val Festivals = Route("festivals")
        val Settings = Route("settings")
        val CityPicker = Route("city")
        val StatePicker = Route("state")
    }
}

/**
 * One page of the app. Areas register their pages in [Pages] (see PageRegistry.kt), so adding a page
 * never needs an edit here.
 *  - [title]    header title for the route.
 *  - [tab]      bottom-nav item shown as selected while the page is open (null = none).
 *  - [back]     header shows a back arrow instead of the menu button.
 *  - [header]   false = the page draws its own header (full-screen pages such as the AI chat view).
 *  - [bottomNav] false = hide the bottom navigation.
 */
class PageDef(
    val id: String,
    val title: (Route) -> String,
    val tab: Tab? = null,
    val back: Boolean = false,
    val header: Boolean = true,
    val bottomNav: Boolean = true,
    val content: @Composable (AppState, Route) -> Unit,
)

object Pages {
    private val map = LinkedHashMap<String, PageDef>()
    fun add(p: PageDef) { map[p.id] = p }
    fun add(id: String, title: String, tab: Tab? = null, back: Boolean = false, header: Boolean = true,
            bottomNav: Boolean = true, content: @Composable (AppState, Route) -> Unit) =
        add(PageDef(id, { title }, tab, back, header, bottomNav, content))
    operator fun get(id: String): PageDef? = map[id]
    fun has(id: String) = map.containsKey(id)
    val ids: Set<String> get() = map.keys
}

/** Bottom sheets. */
sealed class Sheet {
    /** "जल्द आ रहा है" for a feature that has no screen yet. */
    data class Soon(val what: String) : Sheet()
    /** Details of one festival / vrat row (muhurat, parana, note). */
    data class Event(val event: CalendarEvent) : Sheet()
    /** Any other sheet: [key] names it (for tests), [body] draws its content inside the standard sheet. */
    class Custom(val key: String, val title: String? = null, val body: @Composable (AppState) -> Unit) : Sheet()
}

/** Panchang top tabs, in S.panchangTabs order. */
object PTab {
    // Ami, 17 Dec: लग्न right after चौघड़िया, before दोघटी मुहूर्त
    const val MONTH = 0; const val DAILY = 1; const val HORA = 2; const val CHOGHADIYA = 3; const val LAGNA = 4
    const val DOGHATI = 5; const val RAHU = 6; const val PANCHAK = 7; const val BHADRA = 8; const val MUHURAT = 9
    const val GOCHAR = 10; const val ASK = 11
}

/** Result of one location request. */
sealed class LocResult {
    data class Ok(val lat: Double, val lon: Double) : LocResult()
    /** The user said no this time (can ask again). */
    object Denied : LocResult()
    /** "Don't ask again" / denied twice: only the app's system settings can grant it now. */
    object DeniedForever : LocResult()
    /** Location services (GPS / location toggle) are off on the phone. */
    object ServicesOff : LocResult()
    /** Permission granted and services on, but no position came within the timeout. */
    object NoFix : LocResult()
}

/** Phone actions the UI may ask for. Desktop preview / tests use [NoPlatform]. */
interface Platform {
    fun openLocationSettings() {}
    fun openAppSettings() {}
    /** System share sheet with plain text. */
    fun share(text: String) {}
    /** Opens a web/intent URL (e.g. Google Calendar template, WhatsApp). Returns false if nothing handles it. */
    fun openUrl(url: String): Boolean = false
    fun copy(text: String) {}
    fun vibrate(ms: Long = 30) {}
    /** Closes the app (prototype's exit dialog "हाँ"). */
    fun exit() {}
    /** Opens the phone's photo picker; the picked photo is kept for the स्टेटस cards (null = cancelled / not available). */
    fun pickPhoto(onResult: (androidx.compose.ui.graphics.ImageBitmap?) -> Unit) { onResult(null) }
    /** The kept स्टेटस photo, if any. */
    fun savedPhoto(): androidx.compose.ui.graphics.ImageBitmap? = null
    fun clearPhoto() {}
}
object NoPlatform : Platform

/** UI state shared by all screens. */
class AppState(
    val repo: PanchangRepository,
    val prefs: Prefs,
    val today: () -> LocalDate,
    val nowMinutes: () -> Int,
    private val requestLocation: (onResult: (LocResult) -> Unit) -> Unit,
    val platform: Platform = NoPlatform,
    private val gocharText: () -> String? = { null },
    private val muhuratListsText: () -> String? = { null },
    private val mandirText: () -> String? = { null },
) {
    /** Temple directory (assets/mandir/temples.json); empty if missing or unreadable. */
    val mandirs: List<com.devmandir.app.panchang.Mandir> by lazy {
        try { mandirText()?.let { com.devmandir.app.panchang.Mandir.parseAll(it) } ?: emptyList() } catch (e: Exception) { emptyList() }
    }

    /** Checked muhurat days (our own computed days already matched with a published list) (assets/muhurat_checked.txt); null if missing. */
    val muhuratLists: com.devmandir.app.panchang.MuhuratLists? by lazy {
        try { muhuratListsText()?.let { com.devmandir.app.panchang.MuhuratLists.parse(it) } } catch (e: Exception) { null }
    }

    /** Planet positions for gochar and the muhurat rules (assets/gochar.json); null if missing or unreadable. */
    val gochar: com.devmandir.app.panchang.GocharData? by lazy {
        try { gocharText()?.let { com.devmandir.app.panchang.GocharData.parse(it) } } catch (e: Exception) { null }
    }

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
    init { com.devmandir.app.ui.screens.TimeStyle.h12 = prefs.get("tools_time_format") == "12" }

    var tab by mutableStateOf(Tab.Home)
    val stack = mutableStateListOf<Route>()
    var drawerOpen by mutableStateOf(false)
    var sheet by mutableStateOf<Sheet?>(null)
    /** Short message at the bottom, like the prototype's toast(); cleared automatically. */
    var toastMsg by mutableStateOf<String?>(null)
        private set
    private var toastSeq = 0
    var toastId by mutableStateOf(0)
        private set
    /** How long a toast stays (prototype: 1.8 s). Debug test runs make it longer so a slow emulator can read it. */
    var toastMs = 1800L
    /** Debug test runs (Maestro): no auto-advance of carousels/stories, so a check sees a known slide. */
    var testMode = false
    /** False while the opening logo animation plays (the activity sets it on a normal cold start). */
    var splashDone by mutableStateOf(true)
    /** दिशा यंत्र: starts the phone's heading sensor (null reading = no sensor); returns a stop function. Set by the activity. */
    var headingSource: ((onHeading: (Float?) -> Unit) -> (() -> Unit))? = null
    /** Home tab scroll position, kept while a page is open over home so back returns to the same place. */
    val homeScroll = androidx.compose.foundation.ScrollState(0)
    /** Resolved dark mode of the last frame (theme pref + system), for the platform's status bar. */
    var isDark by mutableStateOf(false)
        internal set
    private var panchangTabState by mutableStateOf(PTab.DAILY)
    /** Ami, 15 Dec: leaving the मासिक page brings it back to the current month next time. */
    var panchangTab: Int
        get() = panchangTabState
        set(v) {
            if (panchangTabState == PTab.MONTH && v != PTab.MONTH) calendarMonth = today().withDayOfMonth(1)
            panchangTabState = v
        }
    var panchangDate by mutableStateOf(today())
    var calendarMonth by mutableStateOf(today().withDayOfMonth(1))
    var festMonth by mutableStateOf(today().withDayOfMonth(1))
    var festTab by mutableStateOf(0)
    var festPast by mutableStateOf(false)
    var locating by mutableStateOf(false)
    var locationFailed by mutableStateOf(false)
    /** Why the last location request failed (null = it worked or none was made). */
    var locationError by mutableStateOf<LocResult?>(null)
    /** Bumped by "फिर कोशिश करें" so screens load their data again. */
    var reload by mutableStateOf(0)

    val cityId: String get() = savedCityId ?: PrefKeys.DEFAULT_CITY

    val city: City? get() = safe { repo.city(cityId) }

    /** "मेरा राज्य": saved choice, else the city's state. */
    val stateCode: String? get() = savedState ?: city?.state

    fun setCity(c: City) { savedCityId = c.id; prefs.put(PrefKeys.CITY, c.id); setState(null); reload++ }  // the state follows the city
    fun setState(code: String?) { savedState = code; prefs.put(PrefKeys.STATE, code) }
    fun setThemePref(v: String) { theme = v; prefs.put(PrefKeys.THEME, v) }
    fun setTextSizePref(v: Int) { textSize = v.coerceIn(0, 2); prefs.put(PrefKeys.TEXT_SIZE, textSize.toString()) }
    fun setAmantaPref(v: Boolean) { amanta = v; prefs.put(PrefKeys.MASA, if (v) "amanta" else "purnimanta") }

    fun soon(what: String) { drawerOpen = false; sheet = Sheet.Soon(what) }
    fun toast(msg: String) { toastMsg = msg; toastId = ++toastSeq }
    fun clearToastPublic(id: Int) { if (id == toastId) toastMsg = null }
    fun push(r: Route) { drawerOpen = false; sheet = null; stack.add(r) }
    fun pop() { if (stack.isNotEmpty()) stack.removeAt(stack.size - 1) }
    fun goTab(t: Tab) {
        if (tab == Tab.Panchang && t != Tab.Panchang) calendarMonth = today().withDayOfMonth(1)
        drawerOpen = false; sheet = null; stack.clear(); tab = t
    }

    /**
     * Opens a page by its prototype id: a tab id ("home", "panchang", "aichat", "mandir", "status"),
     * "calendar" (monthly tab), "muhurat" (panchang daily), or any registered page. Unknown ids show the
     * "जल्द आ रहा है" sheet so a button is never dead.
     */
    fun open(id: String, arg: String? = null) {
        Tab.values().firstOrNull { it.id == id }?.let { goTab(it); return }
        when (id) {
            "calendar" -> { openMonth(); return }
            "muhurat" -> { openPanchang(today()); return }
        }
        if (Pages.has(id)) push(Route(id, arg)) else soon(id)
    }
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

    /**
     * Location -> nearest data city. On failure keeps/sets Delhi, records why in [locationError] and
     * (if asked) opens the city picker, which explains the reason and offers the fix.
     */
    fun locate(openPickerOnFail: Boolean) {
        locating = true
        locationFailed = false
        locationError = null
        try {
            requestLocation { r ->
                locating = false
                val c = (r as? LocResult.Ok)?.let { safe { repo.nearestCity(it.lat, it.lon) } }
                if (c != null) {
                    setCity(c)
                    toast(S.locationFound(c.nameHi))
                    if (stack.lastOrNull() == Route.CityPicker) pop()
                } else {
                    locationFailed = true
                    locationError = if (r is LocResult.Ok) LocResult.NoFix else r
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
            locationError = LocResult.NoFix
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
    requestLocation: (onResult: (LocResult) -> Unit) -> Unit,
    systemDark: Boolean,
    images: ((String) -> ImageBitmap?)? = null,
    platform: Platform = NoPlatform,
) {
    val app = remember(repo, prefs) { AppState(repo, prefs, today, nowMinutes, requestLocation, platform) }
    DevMandirApp(app, systemDark, images)
}

/** Same app on a prepared [AppState] (used by the desktop preview to open a given page). */
@Composable
fun DevMandirApp(app: AppState, systemDark: Boolean, images: ((String) -> ImageBitmap?)? = null) {
    registerAllPages()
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
    SideEffect { app.isDark = dark }
    DmTheme(dark, DmZoom.of(app.textSize)) {
        Box(Modifier.fillMaxSize().background(Dm.c.bg)) {
            Column(Modifier.fillMaxSize()) {
                val route = app.stack.lastOrNull()
                val def = route?.let { Pages[it.id] }
                val tabDef = Pages[app.tab.id]
                val page = def ?: tabDef
                if (page?.header != false) {
                    val title = page?.title?.invoke(route ?: Route(app.tab.id)) ?: S.appName
                    val back = route != null && def?.back == true
                    DmHeader(
                        title = title,
                        home = route == null && app.tab == Tab.Home,
                        left = if (back) Ic.Back else Ic.Menu,
                        onLeft = { if (back) app.pop() else app.drawerOpen = true },
                        onSearch = { app.open("search") },
                        onBell = { app.open("notif") },
                        onProfile = { app.open("acct") },
                    )
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        route != null && def != null -> def.content(app, route)
                        route != null -> LaunchedEffect(route) { app.pop(); app.soon(route.id) }
                        else -> tabDef?.content?.invoke(app, Route(app.tab.id))
                    }
                }
                if (page?.bottomNav != false) {
                    val sel = if (route == null) app.tab else def?.tab
                    BottomNav(selected = sel, onSelect = { if (it == Tab.Panchang) app.openPanchang(app.today()) else app.goTab(it) })
                }
            }
            if (app.drawerOpen) Drawer(app)
            SheetHost(app)
            ToastHost(app)
            if (!app.splashDone) com.devmandir.app.ui.components.SplashOverlay(app)
        }
    }
}
