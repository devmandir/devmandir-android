package com.devmandir.app.android.vmandir

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.devmandir.app.panchang.NamedSpan
import com.devmandir.app.panchang.PanchangRepository
import com.devmandir.app.panchang.TimeFmt
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.Tab
import java.time.LocalDate
import java.time.LocalTime

/*
 * Adapters so Ami's Virtual Mandir / "आज के दर्शन" screen (virtual-mandir/ from the engine zip, kept as is)
 * runs inside this app: its app state, navigation, theme colours, temple list and panchang lines come from
 * here. Panchang values come from this app's verified data (PanchangRepository), never from another engine.
 */

enum class AppLanguage { HINDI, ENGLISH }
enum class SubScreen { NONE, AAJ_KE_DARSHAN }
enum class BottomNavTab { TODAY, PANCHANG, CHAT, MANDIR, STATUS }

data class DevMandirUiState(
    val language: AppLanguage = AppLanguage.HINDI,
    val activeSubScreen: SubScreen = SubScreen.NONE,
    val selectedDate: LocalDate,
    val selectedCity: String,
    val currentTime: LocalTime,
)

class DevMandirViewModel(val app: AppState) {
    /** Temple sounds (bell, shankh, mala click): off until the person turns them on; kept in prefs. */
    var soundOn by androidx.compose.runtime.mutableStateOf(app.prefs.get("vm_sound") == "on")
        private set
    fun toggleSound() {
        soundOn = !soundOn
        SacredSoundEngine.soundOn = soundOn
        app.prefs.put("vm_sound", if (soundOn) "on" else null)
        app.toast(if (soundOn) "मंदिर की आवाज़ चालू" else "मंदिर की आवाज़ बंद")
    }
    init { SacredSoundEngine.soundOn = soundOn }
    fun navigateBack() { if (!app.back()) app.goTab(Tab.Home) }
    fun selectTab(t: BottomNavTab) = app.goTab(
        when (t) {
            BottomNavTab.TODAY -> Tab.Home
            BottomNavTab.PANCHANG -> Tab.Panchang
            BottomNavTab.CHAT -> Tab.Chat
            BottomNavTab.MANDIR -> Tab.Mandir
            BottomNavTab.STATUS -> Tab.Status
        }
    )
    fun openTempleDetail(templeId: String) = app.open("profile", templeId)
    /** "संपूर्ण विस्तृत पंचांग": today's daily panchang, whatever tab was open last. */
    fun openFullPanchang() = app.openPanchang(app.today())
    /** अखंड ज्योति: lit or not (kept in prefs), and its sheet. */
    val jyotiLit: Boolean get() = com.devmandir.app.ui.area.mandir.Jyoti.lit(app)
    fun openJyoti() = com.devmandir.app.ui.area.mandir.openJyotiSheet(app)
    /** भजन: the app's आरती and भजन, this deity's first; a row opens its पाठ. */
    fun openBhajan(deityId: String) = com.devmandir.app.ui.area.mandir.openBhajanSheet(app, com.devmandir.app.ui.area.mandir.vmDeityKey(deityId))
}

/** The screen with this app's state. */
@Composable
fun VirtualMandirPage(app: AppState) {
    DevMandirTheme.dark = app.isDark
    PanchangEngine.repo = app.repo
    PanchangEngine.stateCode = app.stateCode
    val vm = remember(app) { DevMandirViewModel(app) }
    val now = app.nowMinutes()
    AajKeDarshanScreen(
        uiState = DevMandirUiState(
            selectedDate = app.today(),
            selectedCity = app.cityId,
            currentTime = LocalTime.of(now / 60, now % 60),
        ),
        viewModel = vm,
    )
}

// ---- theme colours used by the screen (from the engine app's palette, matched to this app's tokens) ----
val KumkumMaroon = Color(0xFF8E1B10)
val SwarnaGold = Color(0xFFD9A02A)
val HeadingDark = Color(0xFFF3E3C3)
val TextPrimaryLight = Color(0xFF3A2414)

class DmColors(val isDark: Boolean) {
    val border = if (isDark) Color(0xFF553A19) else Color(0xFFE6D5B2)
    val cardSurface = if (isDark) Color(0xFF20170F) else Color(0xFFFFFFFF)
    val heroCardSurface = if (isDark) Color(0xFF2A1A0C) else Color(0xFFFFF6E5)
    val filledButtonBg = if (isDark) Color(0xFFD9A02A) else Color(0xFFBA3408)
    val filledButtonText = if (isDark) Color(0xFF16100A) else Color(0xFFFFF1D6)
    val headingText = if (isDark) HeadingDark else Color(0xFF7A1F12)
    val secondaryText = if (isDark) Color(0xFFBFAE8E) else Color(0xFF7A5C45)
    val iconBadgeBg = if (isDark) Color(0xFF33261A) else Color(0xFFFBE3C7)
    val premiumBadgeBg = if (isDark) Color(0xFF3A2A10) else Color(0xFFFFF0C9)
    val premiumBadgeText = if (isDark) SwarnaGold else Color(0xFF8A5A00)
    val primaryAccent = if (isDark) SwarnaGold else Color(0xFFBA3408)
    val swarnaGold = SwarnaGold
}

object DevMandirTheme {
    /** Set by the app before drawing (follows the app's light / dark theme). */
    var dark: Boolean = false
    val colors: DmColors get() = DmColors(dark)
}

// ---- localized text and temples ----
class LText(val hi: String, val en: String) {
    fun get(lang: AppLanguage) = if (lang == AppLanguage.HINDI) hi else en
}

class Temple(val id: String, val name: LText, val city: LText, val state: LText)

object TempleRepository {
    val temples = listOf(
        Temple("kashi_vishwanath", LText("श्री काशी विश्वनाथ मंदिर", "Shri Kashi Vishwanath Temple"), LText("वाराणसी", "Varanasi"), LText("उत्तर प्रदेश", "Uttar Pradesh")),
        Temple("ram_mandir", LText("श्री राम जन्मभूमि मंदिर", "Shri Ram Janmabhoomi Temple"), LText("अयोध्या", "Ayodhya"), LText("उत्तर प्रदेश", "Uttar Pradesh")),
        Temple("vaishno_devi", LText("माता वैष्णो देवी", "Mata Vaishno Devi"), LText("कटरा", "Katra"), LText("जम्मू और कश्मीर", "Jammu & Kashmir")),
        Temple("naina_devi", LText("श्री नैना देवी मंदिर", "Shri Naina Devi Temple"), LText("बिलासपुर", "Bilaspur"), LText("हिमाचल प्रदेश", "Himachal Pradesh")),
        Temple("mahakaleshwar", LText("श्री महाकालेश्वर ज्योतिर्लिंग", "Shri Mahakaleshwar Jyotirlinga"), LText("उज्जैन", "Ujjain"), LText("मध्य प्रदेश", "Madhya Pradesh")),
        Temple("somnath", LText("श्री सोमनाथ मंदिर", "Shri Somnath Temple"), LText("प्रभास पाटन", "Prabhas Patan"), LText("गुजरात", "Gujarat")),
        Temple("siddhivinayak", LText("श्री सिद्धिविनायक मंदिर", "Shri Siddhivinayak Temple"), LText("मुंबई", "Mumbai"), LText("महाराष्ट्र", "Maharashtra")),
        Temple("jagannath", LText("श्री जगन्नाथ मंदिर", "Shri Jagannath Temple"), LText("पुरी", "Puri"), LText("ओडिशा", "Odisha")),
        Temple("tirupati", LText("श्री वेंकटेश्वर मंदिर, तिरुमला", "Sri Venkateswara Temple, Tirumala"), LText("तिरुपति", "Tirupati"), LText("आंध्र प्रदेश", "Andhra Pradesh")),
        Temple("kedarnath", LText("श्री केदारनाथ धाम", "Shri Kedarnath Dham"), LText("केदारनाथ", "Kedarnath"), LText("उत्तराखंड", "Uttarakhand")),
        Temple("banke_bihari", LText("श्री बांके बिहारी मंदिर", "Shri Banke Bihari Temple"), LText("वृंदावन", "Vrindavan"), LText("उत्तर प्रदेश", "Uttar Pradesh")),
        Temple("kamakhya", LText("माँ कामाख्या मंदिर", "Maa Kamakhya Temple"), LText("गुवाहाटी", "Guwahati"), LText("असम", "Assam")),
    )
}

// ---- panchang lines for the screen's quick panchang sheet, from this app's data ----
class KaalWindow(val timeWindow: String)

class CityName(private val hi: String) { fun displayName(lang: AppLanguage) = hi }

class QuickPanchang(
    val city: CityName,
    val varaName: LText,
    val paksha: LText,
    val tithiName: LText,
    val tithiEndTime: String,
    val nakshatraName: LText,
    val nakshatraEndTime: String,
    val yogaName: LText,
    val karanaName: LText,
    val sunrise: String,
    val sunset: String,
    /** [0] = brahma muhurta, [1] = abhijit (the screen reads index 1). */
    val shubhKaals: List<KaalWindow>,
    /** [0] = rahu kaal. */
    val ashubhKaals: List<KaalWindow>,
)

object PanchangEngine {
    var repo: PanchangRepository? = null
    var stateCode: String? = null

    fun calculatePanchang(date: LocalDate, cityId: String, time: LocalTime): QuickPanchang {
        val r = repo ?: error("panchang data not ready")
        val d = r.day(cityId, date, stateCode)
        val now = (time.hour * 60 + time.minute).let { if (it < d.sunrise) it + 1440 else it }
        fun at(l: List<NamedSpan>) = l.firstOrNull { (it.start ?: Int.MIN_VALUE) <= now && now < (it.end ?: Int.MAX_VALUE) } ?: l.first()
        fun end(s: NamedSpan) = s.end?.let { com.devmandir.app.ui.screens.F.t(it) } ?: "—"
        val t = at(d.tithis)
        val tithiOnly = t.name.removePrefix("शुक्ल ").removePrefix("कृष्ण ")
        val n = at(d.nakshatras)
        return QuickPanchang(
            city = CityName(d.city.nameHi),
            varaName = LText(d.varaHi, d.varaHi),
            paksha = LText(if (t.name.startsWith("कृष्ण") || t.name == "अमावस्या") "कृष्ण पक्ष" else "शुक्ल पक्ष", ""),
            tithiName = LText(tithiOnly, tithiOnly),
            tithiEndTime = end(t),
            nakshatraName = LText(n.name, n.name),
            nakshatraEndTime = end(n),
            yogaName = LText(at(d.yogas).name, ""),
            karanaName = LText(at(d.karanas).name, ""),
            sunrise = com.devmandir.app.ui.screens.F.t(d.sunrise),
            sunset = com.devmandir.app.ui.screens.F.t(d.sunset),
            shubhKaals = listOf(KaalWindow(com.devmandir.app.ui.screens.F.span(d.brahmaMuhurta)), KaalWindow(d.abhijit?.let { com.devmandir.app.ui.screens.F.span(it) } ?: "—")),
            ashubhKaals = listOf(KaalWindow(com.devmandir.app.ui.screens.F.span(d.rahuKaal))),
        )
    }
}
