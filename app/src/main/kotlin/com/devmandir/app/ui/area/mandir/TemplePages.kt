package com.devmandir.app.ui.area.mandir

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.Hon
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm

/* ------------------------------------------------------------------------------------------------
 * मंदिर pages (prototype v-live, v-vd, v-profile, v-deva). लाइव दर्शन and मंदिर विवरण read the checked
 * temple directory (assets/mandir/temples.json, see MandirDir); the virtual mandir and वार के आराध्य are local.
 * ---------------------------------------------------------------------------------------------- */

object TpT {
    const val liveTitle = "लाइव दर्शन"
    const val vdTitle = "वर्चुअल मंदिर"
    const val profTitle = "मंदिर विवरण"
    const val devaTitle = "वार के आराध्य"
    // live
    const val watchOfficial = "आधिकारिक प्रसारण देखें"
    const val noLive = "इस मंदिर का लाइव प्रसारण अभी नहीं जुड़ा"
    const val openFail = "फ़ोन पर इसे खोलने वाला ऐप नहीं मिला"
    const val waToast = "शेयर: जल्द उपलब्ध"
    const val nextAarti = "अगली आरती"
    const val nextAartiTom = "अगली आरती (कल)"
    const val aartiNowT = "अभी आरती का समय है"
    const val nowChip = "अभी"
    const val offerNone = "आज अभी नहीं"
    const val offerToday = "आज आपने: "
    const val remSet = "रिमाइंडर लगाएँ"
    const val remOn = "रिमाइंडर लगा है"
    const val todaySch = "आज की आरती और दर्शन"
    const val next = "अगली"
    const val remAdded = "रिमाइंडर लगा"
    const val remGone = "रिमाइंडर हटा"
    const val offer = "भाव अर्पित करें"
    const val offerNote = "निःशुल्क · गिनती सिर्फ़ आपके फ़ोन पर रहती है"
    const val moreLive = "अन्य लाइव मंदिर"
    const val seeInfo = "मंदिर की जानकारी देखें"
    const val liveNote = "इस पेज पर विज्ञापन नहीं · प्रसारण मंदिर के आधिकारिक चैनल पर खुलता है"
    // vd
    const val vdNote = "इस पेज पर विज्ञापन नहीं"
    // profile
    const val picture = "मंदिर का चित्र"
    const val checkedOn = "अंतिम जाँच: "
    const val saveThis = "इस मंदिर को सहेजें"
    const val savedThis = "सहेजा हुआ · हटाने के लिए दबाएँ"
    const val savedT = "सहेजा गया"
    const val unsavedT = "सहेजा हुआ हटाया"
    const val intro = "परिचय"
    const val darshan = "दर्शन और आरती"
    const val fests = "मुख्य उत्सव"
    const val bestTime = "जाने का अच्छा समय: "
    const val reach = "कैसे पहुँचें"
    const val sources = "स्रोत: "
    const val notInDir = "इस मंदिर की जाँची हुई जानकारी अभी सूची में नहीं है।"
    const val openDir = "मंदिरों की सूची देखें"
    const val rules = "नियम"
    const val nearTemples = "पास के मंदिर"
    const val save = "सहेजें"
    const val wrong = "गलत जानकारी?"
    const val wrongToast = "रिपोर्ट करना: जल्द उपलब्ध"
    const val profNote = "समय बदल सकते हैं, जाने से पहले मंदिर की आधिकारिक साइट देख लें · बुकिंग ऐप में नहीं"
    // deva
    const val todayDo = "आज क्या करें"
    const val todayVar = "आज का वार"
    const val todayMantra = "आज का मंत्र"
    const val jaap = "जाप माला"
    const val jaapToast = "जाप माला जल्द आएगी"
    const val shareCard = "शेयर कार्ड"
    const val shareCardToast = "शेयर कार्ड: जल्द उपलब्ध"
}

/** Directory temple (prototype DT): name, city, state, deity, circuits, km from Jammu. */
class Temple(val n: String, val city: String, val st: String, val dev: String, val cir: List<String>, val km: Int)

object TpData {
    val DT = listOf(
        Temple("काशी विश्वनाथ", "वाराणसी", "उत्तर प्रदेश", "शिव", listOf("ज्योतिर्लिंग", "सप्त पुरी"), 1150),
        Temple("सिद्धिविनायक", "मुंबई", "महाराष्ट्र", "गणेश", emptyList(), 1900),
        Temple("वैष्णो देवी", "कटरा", "जम्मू-कश्मीर", "देवी", listOf("शक्तिपीठ"), 50),
        Temple("महाकालेश्वर", "उज्जैन", "मध्य प्रदेश", "शिव", listOf("ज्योतिर्लिंग", "सप्त पुरी"), 1300),
        Temple("बद्रीनाथ", "चमोली", "उत्तराखंड", "विष्णु", listOf("चार धाम"), 650),
        Temple("केदारनाथ", "रुद्रप्रयाग", "उत्तराखंड", "शिव", listOf("ज्योतिर्लिंग", "चार धाम"), 640),
        Temple("जगन्नाथ मंदिर", "पुरी", "ओडिशा", "कृष्ण", listOf("चार धाम"), 1800),
        Temple("रामेश्वरम", "रामेश्वरम", "तमिलनाडु", "शिव", listOf("ज्योतिर्लिंग", "चार धाम"), 2900),
        Temple("सोमनाथ", "वेरावल", "गुजरात", "शिव", listOf("ज्योतिर्लिंग"), 1700),
        Temple("हनुमानगढ़ी", "अयोध्या", "उत्तर प्रदेश", "हनुमान", listOf("सप्त पुरी"), 1050),
        Temple("बाँके बिहारी", "वृंदावन", "उत्तर प्रदेश", "कृष्ण", emptyList(), 560),
        Temple("रघुनाथ मंदिर", "जम्मू", "जम्मू-कश्मीर", "राम", emptyList(), 3),
        Temple("सालासर बालाजी", "चुरू", "राजस्थान", "हनुमान", emptyList(), 720),
    )

    /** Top / live temples (prototype TEMPLES): name, "city · deity". */
    val TEMPLES = listOf(
        "काशी विश्वनाथ" to "वाराणसी · शिव", "सिद्धिविनायक" to "मुंबई · गणेश", "वैष्णो देवी" to "कटरा · देवी",
        "महाकालेश्वर" to "उज्जैन · शिव", "बद्रीनाथ" to "चमोली · विष्णु",
    )

    /** Circuits: name, key, total, visited (prototype CIR). */
    val CIR = listOf(
        listOf("12 ज्योतिर्लिंग", "ज्योतिर्लिंग", "12", "3"), listOf("चार धाम", "चार धाम", "4", "1"),
        listOf("51 शक्तिपीठ", "शक्तिपीठ", "51", "2"), listOf("सप्त पुरी", "सप्त पुरी", "7", "0"),
    )
    val DEVS = listOf("शिव", "विष्णु", "देवी", "गणेश", "हनुमान", "राम", "कृष्ण")

    /** Weekday deities (prototype WD): day, deity, to-do, mantra; colours WC. */
    val WD = listOf(
        listOf("रवि", "सूर्य देव", "सूर्य को जल अर्पित करें|लाल या केसरिया वस्त्र पहनें|गुड़ का दान करें", "ॐ घृणि सूर्याय नमः"),
        listOf("सोम", "शिव जी", "शिवलिंग पर जल चढ़ाएँ|सफ़ेद वस्त्र पहनें|दूध या चावल का दान करें", "ॐ नमः शिवाय"),
        listOf("मंगल", "हनुमान जी", "हनुमान चालीसा का पाठ करें|सिंदूर और चमेली का तेल चढ़ाएँ|गुड़-चने का भोग लगाएँ", "ॐ हनुमते नमः"),
        listOf("बुध", "गणेश जी", "गणेश जी को दूर्वा चढ़ाएँ|हरे वस्त्र पहनें|मोदक का भोग लगाएँ", "ॐ गं गणपतये नमः"),
        listOf("गुरु", "विष्णु जी", "विष्णु जी को पीले फूल चढ़ाएँ|पीले वस्त्र पहनें|चने की दाल का दान करें", "ॐ नमो भगवते वासुदेवाय"),
        listOf("शुक्र", "लक्ष्मी माँ", "लक्ष्मी जी के आगे दीप जलाएँ|सफ़ेद या गुलाबी वस्त्र पहनें|खीर का भोग लगाएँ", "ॐ श्रीं महालक्ष्म्यै नमः"),
        listOf("शनि", "शनि देव", "पीपल के नीचे दीप जलाएँ|नीले या काले वस्त्र पहनें|तिल या सरसों के तेल का दान करें", "ॐ शं शनैश्चराय नमः"),
    )
    val WC = listOf(
        Color(0xFFB34700) to Color(0xFFE07B1A), Color(0xFF2E4A6B) to Color(0xFF5C86B3), Color(0xFFA8200D) to Color(0xFFD94A1E),
        Color(0xFF1F6B3A) to Color(0xFF3E9B5E), Color(0xFFA67A00) to Color(0xFFD9A81E), Color(0xFFA12B6A) to Color(0xFFD0679C),
        Color(0xFF232F4A) to Color(0xFF4A5A80),
    )
    val VCH = listOf("गणेश", "शिव", "हनुमान", "लक्ष्मी", "दुर्गा", "राम", "कृष्ण", "विष्णु", "शनि")

    /**
     * Temple for a page argument: a directory index ("2"), a temple name ("वैष्णो देवी"), "name|sub", or any
     * other text (title only). Null = the prototype's default (काशी विश्वनाथ).
     */
    fun resolve(arg: String?, full: Boolean = false): Pair<String, String> {
        val a = arg?.trim().orEmpty()
        if (a.isEmpty()) return if (full) "काशी विश्वनाथ" to "वाराणसी · शिव · ज्योतिर्लिंग" else TEMPLES[0]
        if (a.contains('|')) return a.substringBefore('|') to a.substringAfter('|')
        IDS[a.lowercase()]?.let { return it }
        a.toIntOrNull()?.let { i -> DT.getOrNull(i)?.let { return it.n to "${it.city} · ${it.dev}" } }
        TEMPLES.firstOrNull { it.first == a }?.let { return it }
        DT.firstOrNull { it.n == a }?.let { return it.n to "${it.city} · ${it.dev}" }
        return a to ""
    }

    /** Temple ids the Android virtual mandir passes to app.open("profile", id). */
    val IDS = mapOf(
        "kashi_vishwanath" to ("काशी विश्वनाथ" to "वाराणसी · शिव · ज्योतिर्लिंग"),
        "ram_mandir" to ("श्री राम जन्मभूमि मंदिर" to "अयोध्या · राम"),
        "vaishno_devi" to ("वैष्णो देवी" to "कटरा · देवी · शक्तिपीठ"),
        "naina_devi" to ("नैना देवी" to "बिलासपुर · देवी · शक्तिपीठ"),
        "mahakaleshwar" to ("महाकालेश्वर" to "उज्जैन · शिव · ज्योतिर्लिंग"),
        "somnath" to ("सोमनाथ" to "वेरावल · शिव · ज्योतिर्लिंग"),
        "siddhivinayak" to ("सिद्धिविनायक" to "मुंबई · गणेश"),
        "jagannath" to ("जगन्नाथ मंदिर" to "पुरी · कृष्ण · चार धाम"),
        "tirupati" to ("तिरुपति बालाजी" to "तिरुमला · विष्णु"),
        "kedarnath" to ("केदारनाथ" to "रुद्रप्रयाग · शिव · ज्योतिर्लिंग"),
        "banke_bihari" to ("बाँके बिहारी" to "वृंदावन · कृष्ण"),
        "kamakhya" to ("कामाख्या देवी" to "गुवाहाटी · देवी · शक्तिपीठ"),
    )

    fun arg(name: String, sub: String) = "$name|$sub"
}

/** Mandir pages state (saved temples, offerings, reminders, directory filters), one per AppState. */
class TpState(private val app: AppState) {
    val sv = mutableStateListOf<String>().apply {
        app.prefs.get("mandir_sv")?.split("|")?.filter { it.isNotEmpty() }?.let { addAll(it) }
    }
    val lsw = mutableStateMapOf<String, Boolean>()
    var lrem by mutableStateOf(false)
    var liveStart = 0L
    var prSave by mutableStateOf(false)
    var vd by mutableStateOf("गणेश")
    var wsel by mutableStateOf(-1)
    // directory
    var seg by mutableStateOf(2)
    var dm by mutableStateOf("near")
    var dv by mutableStateOf("")
    var q by mutableStateOf("")

    fun toggleSave(name: String) {
        if (name in sv) sv.remove(name) else sv.add(name)
        app.prefs.put("mandir_sv", sv.joinToString("|").ifEmpty { null })
        app.toast(if (name in sv) TpT.savedT else TpT.unsavedT)
    }
}

private val tpStates = java.util.WeakHashMap<AppState, TpState>()
val AppState.tp: TpState get() = synchronized(tpStates) { tpStates.getOrPut(this) { TpState(this) } }

// ---------------------------------------------------------------- small pieces

/** Card title (prototype .ct2), optional .p padding for cards without inner padding. */
@Composable
fun Ct2(text: String, padded: Boolean = false) {
    Tx(text, Dm.t.s18, color = Dm.c.hl, bold = true,
        modifier = if (padded) Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 12.dp) else Modifier.padding(bottom = 8.dp))
}

/** Label/value row (prototype .kv.a): label right-aligned in a 128dp column, zebra rows. */
@Composable
fun KvA(k: String, zebra: Boolean, v: @Composable () -> Unit) {
    val c = Dm.c
    Row(Modifier.fillMaxWidth().heightIn(min = 34.dp).background(if (zebra) c.soft else Color.Transparent)
        .padding(start = 4.dp, end = 12.dp, top = 3.dp, bottom = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Tx(k, Dm.t.s16, color = c.hl, align = TextAlign.End, modifier = Modifier.width(128.dp))
        Spacer(Modifier.width(8.dp))
        Box(Modifier.weight(1f)) { v() }
    }
}

@Composable
fun KvText(k: String, v: String, zebra: Boolean) = KvA(k, zebra) { Tx(v, Dm.t.s18, color = Dm.c.tx, maxLines = 1) }

/** Outlined status pill (prototype .st g / m / b). */
@Composable
fun StPill(text: String, kind: Char) {
    val c = Dm.c
    val col = when (kind) { 'g' -> c.good; 'm' -> Color(0xFFB27A00); else -> c.bad }
    Box(Modifier.clip(RoundedCornerShape(12.dp)).border(1.5.dp, col, RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 1.dp)) {
        Tx(text, Dm.t.s14, color = col, bold = true, maxLines = 1)
    }
}

/** Card with no inner padding (prototype "section.card" without .pad). */
@Composable
fun MCardFlat(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    MCard(modifier, pad = 0.dp) { content(); Spacer(Modifier.height(8.dp)) }

/** Temple tile of a horizontal list (prototype .ic): 140 x 120 picture box + name + sub. */
@Composable
fun TempleTile(name: String, sub: String, tag: String, pic: String? = null, onClick: () -> Unit) {
    val c = Dm.c
    Column(Modifier.width(140.dp).testTag(tag).clickable(onClick = onClick)) {
        Box(Modifier.size(140.dp, 120.dp).clip(RoundedCornerShape(20.dp)).background(c.soft), contentAlignment = Alignment.Center) {
            val photo = pic?.let { com.devmandir.app.ui.components.img(it) }
            if (photo != null) androidx.compose.foundation.Image(photo, contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else DmIcon(Ic.Mandir, tint = c.hl.copy(alpha = .8f), size = 40.dp)
        }
        Spacer(Modifier.height(6.dp))
        Tx(name, Dm.t.s16, color = c.tx, bold = true, maxLines = 1)
        Tx(Hon.line(sub), Dm.t.s14, color = c.mut, maxLines = 1)
    }
}

@Composable
fun TileRow(content: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        content()
    }
}

/** Icon button in a header row (prototype .ib). */
@Composable
fun IconBtn(icon: Ic, tag: String, tint: Color = Dm.c.hl, size: Dp = 44.dp, onClick: () -> Unit) {
    Box(Modifier.size(size).testTag(tag).clip(CircleShape).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        DmIcon(icon, tint = tint, size = 24.dp)
    }
}

// ---------------------------------------------------------------- लाइव दर्शन

@Composable
fun LiveScreen(app: AppState, arg: String?) {
    val s = app.tp
    val c = Dm.c
    val m = MandirDir.find(app, arg)?.takeIf { arg != null || it.live.isNotEmpty() } ?: if (arg == null) MandirDir.liveList(app).firstOrNull() else null
    val (title, sub) = if (m != null) m.n to listOf(m.city, m.dev).filter { it.isNotEmpty() }.joinToString(" · ") else TpData.resolve(arg)
    val tick = rememberTicker()
    val now = app.nowMinutes()
    val nowSec = now * 60 + ((tick / 1000L) % 60).toInt()
    var bump by remember { mutableStateOf(0) }
    MPage(tag = "live_scroll") {
        Spacer(Modifier.height(14.dp))
        LivePlayer(app, m)
        // title row (.lvh)
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Tx(title, Dm.t.s20, color = c.hl, bold = true, maxLines = 1)
                if (sub.isNotEmpty()) Tx(Hon.line(sub), Dm.t.s14, color = c.mut, maxLines = 1)
            }
            IconBtn(Ic.Mark, "live_fav", tint = if (title in s.sv) c.good else c.hl) { s.toggleSave(title) }
            IconBtn(Ic.Share, "live_share") { if (m != null) app.platform.share(MandirDir.shareText(m)) else app.toast(TpT.waToast) }
        }
        val aarti = m?.aarti.orEmpty()
        // next aarti (.lna): real countdown to the temple's next aarti
        val going = m?.let { MandirDir.aartiNow(it, now) }
        val next = m?.let { MandirDir.nextAarti(it, now) }
        if (going != null || next != null) {
            Column(Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(20.dp)).background(c.peach).padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                if (going != null) {
                    Tx(TpT.aartiNowT, Dm.t.s14, color = c.mut)
                    Tx(going.name + " · " + MandirDir.hm(going.time), Dm.t.s18, color = c.hl, bold = true, modifier = Modifier.testTag("live_now"))
                } else if (next != null) {
                    val (a, tom) = next
                    Tx(if (tom) TpT.nextAartiTom else TpT.nextAarti, Dm.t.s14, color = c.mut)
                    Tx(a.name + " · " + MandirDir.hm(a.time), Dm.t.s18, color = c.hl, bold = true)
                    val left = (a.time * 60 + (if (tom) 24 * 3600 else 0) - nowSec).coerceAtLeast(0)
                    val hms = listOf(left / 3600, left % 3600 / 60, left % 60).joinToString(":") { it.toString().padStart(2, '0') }
                    Tx(hms, Dm.t.px(44f, 1.2f), color = c.hl, bold = true, modifier = Modifier.testTag("live_countdown").padding(top = 2.dp, bottom = 8.dp))
                }
                MCta(if (s.lrem) TpT.remOn else TpT.remSet, "live_rem", icon = Ic.Bell, fill = if (s.lrem) c.good else null) { s.lrem = !s.lrem }
            }
        }
        // schedule from the temple's own aarti times
        if (aarti.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            MCard {
                Ct2(TpT.todaySch)
                val nextT = next?.takeIf { !it.second }?.first
                aarti.forEachIndexed { i, a ->
                    if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        val done = a.time + 40 <= now
                        Tx(a.name, Dm.t.s16, color = if (done) c.mut else c.tx, bold = true, modifier = Modifier.weight(1f))
                        Tx(MandirDir.hm(a.time), Dm.t.s16, color = if (done) c.mut else c.good)
                        when {
                            a == going -> { Spacer(Modifier.width(10.dp)); Chp(TpT.nowChip, bg = Color(0xFFD62F2F), fg = Color.White) }
                            a == nextT -> { Spacer(Modifier.width(10.dp)); Chp(TpT.next, modifier = Modifier.border(1.dp, c.bd, RoundedCornerShape(10.dp))) }
                        }
                        Spacer(Modifier.width(10.dp))
                        val key = "${m?.id}_$i"
                        MSwitch(s.lsw[key] == true, "live_sw_$i") {
                            s.lsw[key] = s.lsw[key] != true
                            app.toast(if (s.lsw[key] == true) TpT.remAdded else TpT.remGone)
                        }
                    }
                }
                if (m != null && m.aartiNote.isNotEmpty()) Tx(m.aartiNote, Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 6.dp))
            }
        }
        // offerings (.offr): the user's own count for today
        Spacer(Modifier.height(12.dp))
        MCard {
            Ct2(TpT.offer)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val items = listOf(Triple(Ic.Lamp, "दीप", "दीप अर्पित हुआ"), Triple(Ic.Flower, "फूल", "फूल अर्पित हुआ"), Triple(Ic.Shell, "शंख", "शंखनाद हुआ"))
                items.forEachIndexed { k, (ic, label, msg) ->
                    @Suppress("UNUSED_EXPRESSION") bump
                    Column(Modifier.weight(1f).testTag("live_offer_$k").clip(RoundedCornerShape(18.dp)).background(c.soft)
                        .clickable { MandirDir.offer(app, k); bump++; app.toast(msg) }.padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Ico(ic, size = 44.dp, bg = c.card)
                        Spacer(Modifier.height(2.dp))
                        Tx(label, Dm.t.s16, color = c.hl, bold = true)
                        val n = MandirDir.offerings(app, k)
                        Tx(if (n == 0) TpT.offerNone else TpT.offerToday + n, Dm.t.s14, color = c.mut, modifier = Modifier.testTag("live_offer_n_$k"))
                    }
                }
            }
            Tx(TpT.offerNote, Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 8.dp))
        }
        val more = MandirDir.liveList(app).filter { it.id != m?.id }
        if (more.isNotEmpty()) {
            H2l(TpT.moreLive)
            TileRow {
                more.forEachIndexed { k, t ->
                    TempleTile(t.n, listOf(t.city, t.dev).filter { it.isNotEmpty() }.joinToString(" · "), "live_more_$k", MandirDir.pic(t, t.n)) { app.open("live", t.id) }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        MFab(TpT.seeInfo, "live_info", Modifier.fillMaxWidth(), icon = Ic.Mandir) { app.open("profile", m?.id ?: TpData.arg(title, sub)) }
        MNote(TpT.liveNote)
    }
}

/**
 * The video slot of लाइव दर्शन. The in-app stream plugs in here later (source: [com.devmandir.app.panchang.Mandir.live]);
 * for now it opens the temple's official live broadcast outside the app.
 */
@Composable
fun LivePlayer(app: AppState, m: com.devmandir.app.panchang.Mandir?) {
    val c = Dm.c
    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(20.dp)).testTag("live_player")
        .drawBehind {
            drawRect(Brush.radialGradient(listOf(Color(0xFF7D2A12), Color(0xFF2E0C05)), Offset(size.width * .5f, size.height * .4f), size.maxDimension * .6f))
        }) {
        val photo = MandirDir.pic(m, m?.n.orEmpty())?.let { com.devmandir.app.ui.components.img(it) }
        if (photo != null) {
            androidx.compose.foundation.Image(photo, contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().background(Color(0x8C1E0802)))
        }
        Column(Modifier.align(Alignment.Center).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (m != null && m.live.isNotEmpty()) {
                Row(Modifier.testTag("live_play").clip(RoundedCornerShape(26.dp)).background(Color(0x33FFFFFF)).border(2.dp, c.gold, RoundedCornerShape(26.dp))
                    .clickable { if (!app.platform.openUrl(m.live)) app.toast(TpT.openFail) }.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    DmIcon(Ic.Play, tint = c.gold, size = 24.dp)
                    Spacer(Modifier.width(8.dp))
                    Tx(TpT.watchOfficial, Dm.t.s16, color = Color.White, bold = true)
                }
                if (m.liveName.isNotEmpty()) Tx(m.liveName, Dm.t.s14, color = Color(0xE6FFF1D6), align = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp).testTag("live_source"))
            } else {
                DmIcon(Ic.Play, tint = c.gold.copy(alpha = .7f), size = 36.dp)
                Tx(TpT.noLive, Dm.t.s16, color = Color(0xE6FFF1D6), align = TextAlign.Center, modifier = Modifier.padding(top = 8.dp).testTag("live_none"))
            }
        }
    }
}

// ---------------------------------------------------------------- वर्चुअल मंदिर

@Composable
fun VdScreen(app: AppState) {
    val s = app.tp
    val gold = Color(0xFFC9A227)
    val gtx = Dm.c.gold
    // effects: आरती (glow round the arch), फूल (petals falling), शंख (rings); each runs on its own clock
    var aarti by remember { mutableStateOf(false) }
    var flowers by remember { mutableIntStateOf(0) }
    var shankh by remember { mutableIntStateOf(0) }
    var ft by remember { mutableFloatStateOf(-1f) }
    var st by remember { mutableFloatStateOf(-1f) }
    var at by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(flowers) { if (flowers > 0) { val t0 = withFrameNanos { it }; ft = 0f; while (ft < 5f) ft = (withFrameNanos { it } - t0) / 1e9f; ft = -1f } }
    LaunchedEffect(shankh) { if (shankh > 0) { val t0 = withFrameNanos { it }; st = 0f; while (st < 3f) st = (withFrameNanos { it } - t0) / 1e9f; st = -1f } }
    LaunchedEffect(aarti) { if (aarti) { val t0 = withFrameNanos { it }; while (aarti && at < 180f) at = (withFrameNanos { it } - t0) / 1e9f; aarti = false; at = 0f } }
    val lit = Jyoti.lit(app)
    Box(Modifier.fillMaxSize().testTag("vd_page").drawBehind {
        drawRect(Brush.radialGradient(listOf(Color(0xFF6B2410), Color(0xFF3A0F06)), Offset(size.width * .5f, size.height * .38f), size.maxDimension * .7f))
    }) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 16.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.clip(RoundedCornerShape(22.dp)).border(1.5.dp, gold, RoundedCornerShape(22.dp)).padding(horizontal = 20.dp, vertical = 6.dp)) {
                Tx(Hon.deity(s.vd), Dm.t.s18, color = gtx, bold = true, modifier = Modifier.testTag("vd_name"))
            }
            Spacer(Modifier.height(12.dp))
            ChipRow {
                TpData.VCH.forEachIndexed { k, v ->
                    val on = v == s.vd
                    val shape = RoundedCornerShape(21.dp)
                    Box(Modifier.height(42.dp).testTag("vd_chip_$k").clip(shape).background(if (on) gold else Color(0x1FFFFFFF))
                        .border(1.dp, if (on) gold else Color(0x55FFF1D6), shape).clickable { s.vd = v }.padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center) {
                        Tx(Hon.deity(v), Dm.t.s16, color = if (on) Color(0xFF2B1A12) else Color(0xFFFFF1D6), bold = on, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(26.dp))
            Box(Modifier.size(270.dp, 300.dp), contentAlignment = Alignment.Center) {
                if (aarti) Canvas(Modifier.fillMaxSize()) {
                    val a = at * 2.2f
                    val c = Offset(size.width / 2 + kotlin.math.cos(a) * size.width * 0.36f, size.height * 0.5f + kotlin.math.sin(a) * size.height * 0.36f)
                    drawCircle(Brush.radialGradient(listOf(Color(0xCCFFD54F), Color(0x55FF8F00), Color.Transparent), c, 48f), 48f, c)
                    drawCircle(Color(0xFFFFF3C4), 7f, c)
                }
                Box(Modifier.size(210.dp, 300.dp).clip(RoundedCornerShape(topStart = 105.dp, topEnd = 105.dp)).background(Color(0x2E000000))
                    .border(3.dp, gold, RoundedCornerShape(topStart = 105.dp, topEnd = 105.dp)), contentAlignment = Alignment.Center) {
                    Tx("ॐ", Dm.t.px(96f, 1f, 1f), color = gtx)
                }
                if (lit) {
                    JyotiDiya(Modifier.align(Alignment.BottomStart).padding(start = 44.dp).size(56.dp, 70.dp).testTag("vd_diya_left"))
                    JyotiDiya(Modifier.align(Alignment.BottomEnd).padding(end = 44.dp).size(56.dp, 70.dp).testTag("vd_diya_right"))
                }
            }
            if (aarti) Tx("${Hon.deity(s.vd)} की आरती", Dm.t.s16, color = gtx, bold = true, modifier = Modifier.padding(top = 10.dp).testTag("vd_aarti_on"))
            Spacer(Modifier.height(110.dp))
        }
        if (ft >= 0f || st >= 0f) Canvas(Modifier.fillMaxSize()) {
            if (st >= 0f) for (ring in 1..4) {
                val p = (st / 3f + ring * 0.12f) % 1f
                drawCircle(Color(0xFFFFD54F).copy(alpha = (1f - p) * 0.5f), size.width * 0.55f * p, Offset(size.width / 2, size.height * 0.42f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()))
            }
            if (ft >= 0f) for (i in 0 until 28) {
                fun rnd(k: Int): Float { val x = kotlin.math.sin(i * 12.9898f + k * 78.233f) * 43758.547f; return x - kotlin.math.floor(x) }
                val p = (ft - rnd(1) * 2f) / (2.2f + rnd(2))
                if (p <= 0f || p >= 1f) continue
                val x = size.width * (0.1f + rnd(3) * 0.8f) + kotlin.math.sin(p * 6f + i) * size.width * 0.03f
                val y = size.height * (0.05f + p * 0.85f)
                drawCircle((if (i % 3 == 2) Color(0xFFD81B60) else if (i % 2 == 0) Color(0xFFFF8F00) else Color(0xFFFFB300)).copy(alpha = minOf(1f, (1f - p) * 4f)),
                    (5f + rnd(4) * 5f) * density, Offset(x, y))
            }
        }
        Column(Modifier.align(Alignment.BottomStart).padding(start = 14.dp, bottom = 60.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            VdBtn(Ic.Lamp, "vd_aarti") { aarti = !aarti; at = 0f; app.platform.vibrate(30) }
            VdBtn(Ic.Flower, "vd_flower") { flowers++; app.platform.vibrate(20) }
            VdBtn(Ic.Shell, "vd_shankh") { shankh++; app.platform.vibrate(60) }
            VdBtn(Ic.Cal, "vd_panchang") { app.open("panchang") }
        }
        Column(Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 60.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            VdBtn(Ic.Sun, "vd_jyoti") { openJyotiSheet(app) }
            VdBtn(Ic.Music, "vd_bhajan") { openBhajanSheet(app, vmDeityKey(s.vd)) }
        }
        Tx(TpT.vdNote, Dm.t.s12, color = Color(0xCCFFF1D6), align = TextAlign.Center,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 16.dp))
    }
}

@Composable
private fun VdBtn(icon: Ic, tag: String, onClick: () -> Unit) {
    Box(Modifier.size(48.dp).testTag(tag).clip(CircleShape).background(Color(0x4D000000)).border(1.5.dp, Color(0xFFC9A227), CircleShape)
        .clickable(onClick = onClick), contentAlignment = Alignment.Center) { DmIcon(icon, tint = Dm.c.gold, size = 24.dp) }
}

// ---------------------------------------------------------------- मंदिर विवरण

@Composable
fun ProfileScreen(app: AppState, arg: String?) {
    val m = MandirDir.find(app, arg)
    if (m != null) MandirProfile(app, m) else ProfileFallback(app, arg)
}

/** Label/value row that wraps (long values such as how to reach). */
@Composable
fun KvWrap(k: String, v: String, zebra: Boolean, tag: String? = null) {
    val c = Dm.c
    Row(Modifier.fillMaxWidth().heightIn(min = 34.dp).background(if (zebra) c.soft else Color.Transparent)
        .let { if (tag != null) it.testTag(tag) else it }
        .padding(start = 4.dp, end = 12.dp, top = 6.dp, bottom = 6.dp)) {
        Tx(k, Dm.t.s16, color = c.hl, align = TextAlign.End, modifier = Modifier.width(110.dp))
        Spacer(Modifier.width(10.dp))
        Tx(v, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.45f), color = c.tx, modifier = Modifier.weight(1f))
    }
}

/** Card of label/value rows; rows with a blank value are left out, and the card too when none is left. */
@Composable
private fun KvCard(title: String, tag: String, rows: List<Pair<String, String>>, extra: (@Composable ColumnScope.() -> Unit)? = null) {
    val r = rows.filter { it.second.isNotBlank() }
    if (r.isEmpty() && extra == null) return
    Spacer(Modifier.height(12.dp))
    MCardFlat(Modifier.testTag(tag)) {
        Ct2(title, true)
        r.forEachIndexed { i, (k, v) -> KvWrap(k, v, i % 2 == 1) }
        extra?.invoke(this)
    }
}

@Composable
private fun MandirProfile(app: AppState, m: com.devmandir.app.panchang.Mandir) {
    val s = app.tp
    val c = Dm.c
    val para = Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.55f)
    MPage(tag = "profile_scroll") {
        val photo = MandirDir.pic(m, m.n)?.let { com.devmandir.app.ui.components.img(it) }
        if (photo != null) Box(Modifier.fillMaxWidth().padding(top = 12.dp).aspectRatio(16f / 9f).clip(RoundedCornerShape(20.dp))) {
            androidx.compose.foundation.Image(photo, contentDescription = m.n,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize().testTag("profile_photo"))
        }
        // credit of a freely licensed photo, just under it (its licence asks for the author's name and the licence)
        if (photo != null) MandirDir.picCredit(m)?.let { cr ->
            Tx(cr, Dm.t.px(12f), color = c.mut, align = TextAlign.End, maxLines = 2,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, end = 6.dp).testTag("profile_photo_credit"))
        }
        // title card (.lh)
        Column(Modifier.fillMaxWidth().padding(top = if (photo != null) 10.dp else 14.dp).clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF4B160A), Color(0xFF7D2A12), Color(0xFFB7410E)), Offset(0f, 0f), Offset(500f, 1100f)))
            .padding(horizontal = 16.dp, vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Tx(m.n, Dm.t.s24, color = c.gold, bold = true, align = TextAlign.Center, modifier = Modifier.testTag("profile_title"))
            val place = listOf(m.city, m.st).filter { it.isNotEmpty() }.joinToString(", ")
            val line = listOf(place, Hon.deity(m.dev)).filter { it.isNotEmpty() }.joinToString(" · ")
            Tx(line, Dm.t.s14, color = Color(0xE6FFF1D6), align = TextAlign.Center, modifier = Modifier.padding(top = 2.dp))
            if (m.cir.isNotEmpty()) Tx(m.cir.joinToString(" · "), Dm.t.s14, color = Color(0xFFFFE9A8), align = TextAlign.Center, modifier = Modifier.padding(top = 2.dp))
            if (m.checked.isNotEmpty()) Row(Modifier.padding(top = 10.dp).clip(RoundedCornerShape(10.dp)).background(Color(0x29FFFFFF)).padding(horizontal = 10.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically) {
                DmIcon(Ic.Ok, tint = Color(0xFFFFF1D6), size = 16.dp)
                Spacer(Modifier.width(4.dp))
                Tx(TpT.checkedOn + MandirDir.dateHi(m.checked), Dm.t.s14, color = Color(0xFFFFF1D6), modifier = Modifier.testTag("profile_checked"))
            }
        }
        // quick actions (.qa): दिशा, वेबसाइट (if known), शेयर
        val qa = buildList {
            add(Triple(Ic.Route, "दिशा") { if (!app.platform.openUrl(MandirDir.mapsUrl(m))) app.toast(TpT.openFail) })
            if (m.web.isNotEmpty()) add(Triple(Ic.Globe, "वेबसाइट") { if (!app.platform.openUrl(m.web)) app.toast(TpT.openFail) })
            if (m.live.isNotEmpty()) add(Triple(Ic.Play, "लाइव") { app.open("live", m.id) })
            add(Triple(Ic.Share, "शेयर") { app.platform.share(MandirDir.shareText(m)) })
        }
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            qa.forEachIndexed { k, (ic, l, go) ->
                Column(Modifier.weight(1f).testTag("profile_qa_$k").clip(RoundedCornerShape(16.dp)).background(c.soft).clickable { go() }
                    .padding(vertical = 10.dp, horizontal = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    DmIcon(ic, tint = c.hl, size = 24.dp)
                    Spacer(Modifier.height(6.dp))
                    Tx(l, Dm.t.s14, color = c.hl, bold = true, maxLines = 1)
                }
            }
        }
        // save (.svc)
        val saved = m.n in s.sv
        Row(Modifier.fillMaxWidth().padding(top = 10.dp).testTag("profile_save_top").clip(RoundedCornerShape(16.dp))
            .background(if (saved) c.peach else c.card).border(1.5.dp, c.bd, RoundedCornerShape(16.dp)).clickable { s.toggleSave(m.n) }.padding(12.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            DmIcon(Ic.Mark, tint = c.hl, size = 22.dp)
            Spacer(Modifier.width(8.dp))
            Tx(if (saved) TpT.savedThis else TpT.saveThis, Dm.t.s16, color = c.hl, bold = true)
        }
        // परिचय
        if (m.intro.isNotEmpty() || m.deity.isNotEmpty() || m.est.isNotEmpty() || m.open.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            MCardFlat(Modifier.testTag("profile_intro")) {
                Ct2(TpT.intro, true)
                if (m.intro.isNotEmpty()) Tx(m.intro, para, color = c.tx, modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 8.dp))
                listOf("देवता" to m.deity, "स्थापना" to m.est, "कपाट / मौसम" to m.open).filter { it.second.isNotEmpty() }
                    .forEachIndexed { i, (k, v) -> KvWrap(k, v, i % 2 == 0) }
            }
        }
        // दर्शन और आरती
        KvCard(TpT.darshan, "profile_darshan",
            listOf("दर्शन का समय" to m.darshan) + m.aarti.map { it.name to MandirDir.hm(it.time) } + listOf("ध्यान दें" to m.aartiNote, "शुल्क" to m.fee))
        // उत्सव
        if (m.fest.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            MCard(Modifier.testTag("profile_fest")) {
                Ct2(TpT.fests)
                com.devmandir.app.ui.area.panchang.Flow(Modifier.fillMaxWidth()) { m.fest.forEach { Chp(it) } }
                if (m.best.isNotEmpty()) Tx(TpT.bestTime + m.best, Dm.t.s16, color = c.tx, modifier = Modifier.padding(top = 10.dp))
            }
        }
        // कैसे पहुँचें
        val fromCity = MandirDir.kmFromCity(app, m)?.let { km -> app.city?.let { "${it.nameHi} से लगभग ${MandirDir.kmText(km)} (सीधी दूरी)" } }.orEmpty()
        KvCard(TpT.reach, "profile_reach", listOf("रेल" to m.rail, "हवाई" to m.air, "सड़क" to m.road, "पता" to m.addr, "आपसे दूरी" to fromCity,
            "जाने का समय" to (if (m.fest.isEmpty()) m.best else "")))
        // नियम
        KvCard(TpT.rules, "profile_rules", listOf("ड्रेस कोड" to m.dress, "मोबाइल / फ़ोटो" to m.photo))
        // पास के मंदिर
        val near = MandirDir.nearest(app, m, 6)
        if (near.isNotEmpty()) {
            H2l(TpT.nearTemples)
            TileRow {
                near.forEachIndexed { k, (t, km) ->
                    TempleTile(t.n, "${t.city} · ${MandirDir.kmText(km)}", "profile_near_$k", MandirDir.pic(t, t.n)) { app.open("profile", t.id) }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MFab(if (saved) TpT.savedT else TpT.save, "profile_save", Modifier.weight(1f), icon = Ic.Mark, fill = if (saved) c.good else null) { s.toggleSave(m.n) }
            MBtn2(TpT.wrong, "profile_wrong", Modifier.weight(1f)) { app.toast(TpT.wrongToast) }
        }
        val dom = MandirDir.domains(m)
        if (dom.isNotEmpty()) Tx(TpT.sources + dom.joinToString(", "), Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 12.dp).testTag("profile_src"))
        MNote(TpT.profNote)
    }
}

/** A temple that isn't in the directory data: only its name and the city line. */
@Composable
private fun ProfileFallback(app: AppState, arg: String?) {
    val c = Dm.c
    val (title, sub) = TpData.resolve(arg, full = true)
    MPage(tag = "profile_scroll") {
        val photo = com.devmandir.app.ui.area.home.TemplePics.forName(title)?.let { com.devmandir.app.ui.components.img(it) }
        if (photo != null) androidx.compose.foundation.Image(photo, contentDescription = title,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp).aspectRatio(16f / 9f).clip(RoundedCornerShape(20.dp)).testTag("profile_photo"))
        Column(Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF4B160A), Color(0xFF7D2A12), Color(0xFFB7410E)), Offset(0f, 0f), Offset(500f, 1100f)))
            .padding(horizontal = 16.dp, vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Tx(title, Dm.t.s24, color = c.gold, bold = true, align = TextAlign.Center, modifier = Modifier.testTag("profile_title"))
            if (sub.isNotEmpty()) Tx(Hon.line(sub), Dm.t.s14, color = Color(0xE6FFF1D6), align = TextAlign.Center, modifier = Modifier.padding(top = 2.dp))
        }
        MNote(TpT.notInDir, Modifier.padding(top = 14.dp))
        MBtn2(TpT.openDir, "profile_open_dir", Modifier.fillMaxWidth().padding(top = 10.dp), icon = Ic.Mandir) { app.open("mandirdir") }
    }
}

// ---------------------------------------------------------------- वार के आराध्य

@Composable
fun DevaScreen(app: AppState) {
    val s = app.tp
    val c = Dm.c
    if (s.wsel < 0) s.wsel = app.today().dayOfWeek.value % 7   // Monday=1 .. Sunday=7 -> रवि = 0
    val w = TpData.WD[s.wsel]
    val (wc1, wc2) = TpData.WC[s.wsel]
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            com.devmandir.app.ui.components.SwipeBox(s.wsel, 7, { s.wsel = it }, Modifier.fillMaxSize()) {
                MPage(pad = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 24.dp), tag = "deva_scroll") {
                    ChipRow(start = 0.dp) {
                        TpData.WD.forEachIndexed { i, d -> MChip(d[0], i == s.wsel, "deva_day_$i", { s.wsel = i }) }
                    }
                    Spacer(Modifier.height(12.dp))
                    MCard(fill = c.peach, border = Color.Transparent) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
                            Ico(Ic.Lamp, size = 40.dp, bg = c.card, iconSize = 22.dp)
                            Spacer(Modifier.width(10.dp))
                            Tx(TpT.todayDo, Dm.t.s18, color = c.hl, bold = true)
                        }
                        w[2].split("|").forEach { line ->
                            Row(Modifier.padding(top = 8.dp)) {
                                Box(Modifier.padding(start = 2.dp, top = 9.dp).size(8.dp).clip(CircleShape).background(c.hlb))
                                Spacer(Modifier.width(10.dp))
                                Tx(line, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.5f), color = c.tx)
                            }
                        }
                    }
                    // आज का वार (.lh.wcl)
                    Column(Modifier.fillMaxWidth().padding(top = 14.dp).softShadow(RoundedCornerShape(20.dp), 3.dp).clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(wc1, wc2), Offset(0f, 0f), Offset(300f, 1100f))).padding(horizontal = 16.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        com.devmandir.app.ui.area.home.DevaPics.byDay.getOrNull(s.wsel)?.let { com.devmandir.app.ui.components.img(it) }?.let { pic ->
                            androidx.compose.foundation.Image(pic, contentDescription = w[1], contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.padding(bottom = 12.dp).size(150.dp).clip(RoundedCornerShape(24.dp))
                                    .border(2.dp, Color(0x80FFE3A3), RoundedCornerShape(24.dp)).testTag("deva_pic"))
                        }
                        Tx(TpT.todayVar, Dm.t.s14, color = Color(0xE6FFF1D6))
                        Tx(w[0] + "वार · " + w[1], Dm.t.s24, color = Color.White, bold = true, align = TextAlign.Center, modifier = Modifier.testTag("deva_title"))
                    }
                    Spacer(Modifier.height(12.dp))
                    MCard(fill = mix(wc2, c.card, .18f), border = wc2) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
                            Ico(Ic.Star, size = 40.dp, bg = c.card, iconSize = 22.dp)
                            Spacer(Modifier.width(10.dp))
                            Tx(TpT.todayMantra, Dm.t.s18, color = if (c.dark) c.hd else wc1, bold = true)
                        }
                        Tx(w[3], Dm.t.s20.copy(lineHeight = Dm.t.s20.fontSize * 1.5f), color = c.tx, align = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 2.dp))
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MFab(TpT.jaap, "deva_jaap", Modifier.weight(1f)) { app.toast(TpT.jaapToast) }
                        MBtn2(TpT.shareCard, "deva_share", Modifier.weight(1f), icon = Ic.Share) { app.toast(TpT.shareCardToast) }
                    }
                }
            }
        }
    }
}

/** color-mix(in srgb, a p, b). */
fun mix(a: Color, b: Color, p: Float) = Color(
    a.red * p + b.red * (1 - p), a.green * p + b.green * (1 - p), a.blue * p + b.blue * (1 - p), 1f,
)

@Suppress("unused") private val keepFw = FontWeight.Bold
