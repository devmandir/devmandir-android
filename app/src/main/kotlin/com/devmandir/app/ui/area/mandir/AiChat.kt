package com.devmandir.app.ui.area.mandir

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.DmImage
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.SwipeBox
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.rich
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm
import kotlinx.coroutines.delay

/* ------------------------------------------------------------------------------------------------
 * AI ज्योतिषी (prototype flow87 / flow96-98): चैट tab list, ज्योतिषी विवरण, the full-screen chat,
 * चैट इतिहास and the read-only चैट view. Sample astrologers and replies only; no backend.
 * ---------------------------------------------------------------------------------------------- */

object AiT {
    const val title = "देव मंदिर"
    const val profTitle = "ज्योतिषी विवरण"
    const val histTitle = "चैट इतिहास"
    const val viewTitle = "चैट"
    const val free = "निःशुल्क"
    const val perMin = "₹11/मिनट"
    const val call = "कॉल"
    const val chat = "चैट"
    const val callSoon = "कॉल की सुविधा जल्द आएगी"
    const val reportT = "कुंडली रिपोर्ट बनवाएँ"
    const val reportS = "अपनी कुंडली से पूरी PDF रिपोर्ट पाएँ"
    const val empty = "कोई ज्योतिषी नहीं मिला। फ़िल्टर बदलकर देखें।"
    const val note = "AI ज्योतिषी के उत्तर परंपरा पर आधारित मार्गदर्शन हैं, निश्चित भविष्यवाणी नहीं · नमूना सामग्री"
    const val oneRunning = "एक चैट चल रही है"
    const val join = "चैट में जुड़ें"
    const val left = "शेष समय: "
    const val follow = "फ़ॉलो"
    const val following = "फ़ॉलोइंग"
    const val followers = " फ़ॉलोअर"
    const val fee = "परामर्श शुल्क"
    const val offer = "ऑफ़र"
    const val about = "परिचय"
    const val more = "और पढ़ें"
    const val less = "कम पढ़ें"
    const val reviews = "रेटिंग और समीक्षाएँ"
    const val revNote = "सभी समीक्षाएँ नमूना हैं"
    const val share = "शेयर: जल्द उपलब्ध"
    const val followDo = "फ़ॉलो करें"
    const val followed = "फ़ॉलो किया"
    const val unfollowed = "फ़ॉलो हटाया"
    const val howWas = "चैट कैसी रही?"
    const val thanks = "धन्यवाद"
    const val youFollow = "आप फ़ॉलो कर रहे हैं ✓"
    const val freeChat = "निःशुल्क चैट · शेष समय "
    const val endBtn = "समाप्त"
    const val askHint = "कुछ भी पूछें"
    const val endQ = "क्या आप सच में चैट बंद करना चाहते हैं?"
    const val no = "नहीं"
    const val yes = "हाँ"
    const val notDone = "चैट पूरी नहीं हुई"
    const val notDoneMsg = "आपके अनुरोध पर चैट समाप्त कर दी गई है।"
    const val timeUp = "समय पूरा हुआ"
    const val timeUpMsg = "निःशुल्क चैट का समय पूरा हो गया है।"
    const val ok = "ठीक है"
    const val runningT = "चैट चल रही है"
    const val runningMsg = "चैट पीछे चलती रहेगी। इसे रोकने के लिए \"समाप्त\" दबाएँ।"
    const val stay = "चैट में रहें"
    const val followLine = "छूट, ऑफ़र और उपलब्धता की जानकारी के लिए ज्योतिषी को फ़ॉलो करें।"
    const val contLine1 = "नमस्ते, विशेषज्ञ सलाह के साथ यह चैट "
    const val contLine2 = " जारी रखें"
    const val cont = "चैट जारी रखें"
    const val copied = "कॉपी किया"
    const val listen = "आवाज़ में सुनना: जल्द उपलब्ध"
    const val pickStart = "किसकी कुंडली से चैट करें?"
    const val pickChat = "कौन-सी कुंडली भेजें?"
    const val pickSub = "अपनी सहेजी हुई कुंडलियों में से चुनें"
    const val default = "डिफ़ॉल्ट"
    const val newK = "नई कुंडली जोड़ें"
    const val startChat = "चैट शुरू करें"
    const val sendThis = "यह कुंडली भेजें"
    const val cancel = "रद्द करें"
    const val birthSub = "जन्म-विवरण भरें। यह आपकी प्रोफ़ाइल में सहेजा जाएगा और ज्योतिषी को भेजा जाएगा।"
    const val fName = "नाम"
    const val fGender = "लिंग"
    const val fDate = "जन्म तिथि"
    const val fTime = "जन्म समय"
    const val fPlace = "जन्म स्थान"
    const val fMarital = "वैवाहिक स्थिति"
    const val fOcc = "व्यवसाय"
    const val saveSend = "सहेजें और भेजें"
    const val needDT = "जन्म तिथि और समय भरें"
    const val myK = "मेरी कुंडली"
    const val noHist = "अभी कोई चैट नहीं।\nAI ज्योतिषी से बात करेंगे तो चैट यहाँ जुड़ती जाएगी।"
    const val histCta = "AI ज्योतिषी से चैट करें"
    const val runningTag = "चल रही"
    const val doneTag = "पूरी"
    const val msgs = " संदेश"
    const val readOnly = "सिर्फ़ पढ़ने के लिए"
    const val walletA11y = "वॉलेट"
}

// ---------------------------------------------------------------- logic (prototype functions)

fun aiClock(app: AppState): String {
    val d = app.today()
    val m = app.nowMinutes()
    val h = m / 60
    val mm = (m % 60).toString().padStart(2, '0')
    val h12 = if (h % 12 == 0) 12 else h % 12
    return "${d.dayOfMonth} ${AiData.MON[d.monthValue - 1]} ${d.year}, $h12:$mm ${if (h < 12) "AM" else "PM"}"
}

private fun dmy(s: String): String {
    val p = s.split("-")
    return if (p.size == 3) "${p[2]}/${p[1]}/${p[0]}" else s
}

private fun details(d: Prof) =
    "नाम: ${d.n}\nजन्म तिथि: ${dmy(d.d)}\nजन्म समय: ${d.t}\nजन्म स्थान: ${d.p}\nलिंग: ${d.g}\nवैवाहिक स्थिति: ${d.m}\nव्यवसाय: ${d.o}"

private fun bub(app: AppState, user: Boolean, text: String) {
    app.ai.sess?.msgs?.add(Msg(user, text, aiClock(app)))
}

private fun reply(app: AppState, text: String, ms: Long = 1100) {
    val s = app.ai
    s.pending = text
    s.pendingDue = System.currentTimeMillis() + ms
}

/** Delivers a reply whose typing time is over (called by the chat page). */
fun aiFlush(app: AppState) {
    val s = app.ai
    val p = s.pending ?: return
    s.pending = null
    bub(app, false, p)
}

/** Starts a new chat with astrologer [i] (prototype begin()). */
fun aiBegin(app: AppState, i: Int, open: Boolean = true) {
    val s = app.ai
    val a = AiData.A[i]
    val d = s.det
    s.who = i; s.act = true; s.ended = false; s.startMs = System.currentTimeMillis(); s.frozenSec = 0
    s.followCard = false; s.dialog = null; s.rep = 0; s.pending = null
    val ss = Sess(i, aiClock(app))
    s.sess = ss
    s.hist.add(0, ss)
    bub(app, true, "नमस्ते,\nमेरा विवरण:\n" + details(d))
    reply(app, "नमस्ते! मैं ${a.n}, आपका ${a.sk} AI ज्योतिषी। आइए आपकी कुंडली के संकेत समझते हैं। आज आपका प्रश्न क्या है?", 1300)
    if (open) app.open("aic")
}

/** Card/profile "चैट" button (prototype [data-chat]). */
fun aiChatTap(app: AppState, i: Int) {
    val s = app.ai
    if (s.running()) {
        app.toast(AiT.oneRunning)
        if (s.who == i) app.open("aic")
        return
    }
    s.acted.add(i)
    s.who = i
    if (s.profs.isEmpty()) { birthSheet(app, "start"); return }
    s.det = s.profs.getOrElse(s.sel) { s.profs[0] }
    aiBegin(app, i)
}

fun aiSend(app: AppState, txt: String) {
    val s = app.ai
    if (s.ended || !s.act) return
    val t = txt.trim()
    if (t.isEmpty()) return
    aiFlush(app)
    bub(app, true, t)
    reply(app, AiData.RPL[s.rep % AiData.RPL.size])
    s.rep++
}

private fun sendKundli(app: AppState) {
    val d = app.ai.det
    aiFlush(app)
    bub(app, true, "मेरी कुंडली:\n" + details(d))
    reply(app, "${d.n} की कुंडली मिल गई। इसके आधार पर आगे बात करते हैं। आप क्या जानना चाहेंगे?")
}

private var endTitle = AiT.notDone
private var endMsg = AiT.notDoneMsg

fun aiEndDone(app: AppState, title: String = AiT.notDone, msg: String = AiT.notDoneMsg) {
    val s = app.ai
    s.frozenSec = s.sec()
    s.sess?.sec = s.frozenSec
    s.ended = true
    s.sess?.end = true
    endTitle = title; endMsg = msg
    s.dialog = "ended"
}

fun aiAfterEnd(app: AppState) {
    val s = app.ai
    s.dialog = null
    aiFlush(app)
    s.followCard = true
    bub(app, false, "${s.det.n}, आपकी जन्म-कुंडली में कई खास बातें दिखती हैं। विस्तार से बात करने के लिए चैट जारी रखें।")
    s.act = false
}

fun aiContinue(app: AppState) {
    val s = app.ai
    s.ended = false; s.act = true; s.startMs = System.currentTimeMillis(); s.frozenSec = 0
    s.sess?.end = false
    bub(app, false, "स्वागत है, ${s.det.n}! आगे का प्रश्न बताइए।")
}

/** Chat page back (header arrow): running = dialog, else close and ask for a rating. */
fun aiBack(app: AppState) {
    val s = app.ai
    if (s.running()) { s.dialog = "running"; return }
    s.dialog = null
    if (app.stack.lastOrNull()?.id == "aic") app.pop()
    val w = s.who
    s.act = false; s.ended = false
    ratingSheet(app, w)
}

fun aiFollow(app: AppState, i: Int) {
    val s = app.ai
    if (s.fol[i] == true) { s.fol[i] = false; s.saveFol(); app.toast(AiT.unfollowed); return }
    followSheet(app, i)
}

private fun doFollow(app: AppState, i: Int) {
    val s = app.ai
    s.fol[i] = true; s.saveFol()
    app.sheet = null
    app.toast(AiT.followed)
}

// ---------------------------------------------------------------- shared pieces

/** Avatar: gradient with the initial (prototype .aiav), round or square. */
@Composable
fun AiAvatar(i: Int, size: Dp, letter: Float, modifier: Modifier = Modifier, border: Color? = null) {
    val a = AiData.A[i]
    Box(
        modifier.size(size).clip(CircleShape).background(Brush.linearGradient(listOf(a.g0, a.g1), Offset(0f, 0f), Offset(size.value * 0.7f, size.value * 2.5f)))
            .let { if (border != null) it.border(3.dp, border, CircleShape) else it },
        contentAlignment = Alignment.Center,
    ) { Tx(a.ini, Dm.t.px(letter, 1.1f, 1f), color = Color.White.copy(alpha = .92f), bold = true) }
}

/** Header of the AI pages: ☰ / back, centred title, wallet pill "₹0" (prototype flow98). */
@Composable
fun AiHeader(app: AppState, title: String, back: Boolean, onBack: () -> Unit = { app.pop() }) {
    val c = Dm.c
    val t = Dm.t
    Column(Modifier.fillMaxWidth().background(c.headerBg)) {
        Box(Modifier.fillMaxWidth().height(Dm.s.header - 1.dp)) {
            Tx(title, t.px(17f, 1.1f, 1f + (t.z - 1f) * 0.4f), color = c.headerTitle, bold = true, maxLines = 1, align = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 110.dp))
            Box(
                Modifier.align(Alignment.CenterStart).padding(start = 6.dp).size(40.dp).clip(CircleShape).testTag("hdr_left")
                    .clickable { if (back) onBack() else app.drawerOpen = true },
                contentAlignment = Alignment.Center,
            ) { DmIcon(if (back) Ic.Back else Ic.Menu, tint = c.headerIcon, size = 28.dp) }
            val pill = RoundedCornerShape(19.dp)
            val fg = if (c.dark) Color(0xFFFFF1D6) else c.headerIcon
            Row(
                Modifier.align(Alignment.CenterEnd).padding(end = 10.dp).height(36.dp).testTag("hdr_wallet").clip(pill)
                    .border(1.5.dp, if (c.dark) Color(0x8CFFF1D6) else c.headerLine, pill).clickable { app.open("wallet") }
                    .padding(start = 10.dp, end = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MIcon(MIc.Wallet, tint = fg, size = 20.dp)
                Spacer(Modifier.width(6.dp))
                Tx("₹0", Dm.t.s16, color = fg, bold = true, maxLines = 1)
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.headerLine))
    }
}

/** Yellow bar above the bottom nav while a chat runs (prototype #aiOng). */
@Composable
fun AiOngoing(app: AppState, modifier: Modifier = Modifier) {
    val s = app.ai
    if (!s.running()) return
    val now = rememberTicker()
    val sec = s.sec(now)
    LaunchedEffect(sec >= AiData.LIM) {
        if (sec >= AiData.LIM && s.running()) { app.open("aic"); aiEndDone(app, AiT.timeUp, AiT.timeUpMsg) }
    }
    val a = AiData.A[s.who]
    Row(
        modifier.fillMaxWidth().background(Color(0xFFF7CB6B)).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AiAvatar(s.who, 44.dp, 22f)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Tx(a.n, Dm.t.s16, color = Color(0xFF2B1A12), bold = true, maxLines = 1)
            Tx(AiT.left + mmss(AiData.LIM - sec), Dm.t.s14, color = Color(0xFF2B1A12), weight = FontWeight.SemiBold, maxLines = 1)
        }
        Box(
            Modifier.testTag("ai_join").clip(RoundedCornerShape(12.dp)).background(Color(0xFFFFF3D6))
                .border(2.dp, Color(0xFFA63208), RoundedCornerShape(12.dp)).clickable { app.open("aic") }
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) { Tx(AiT.join, Dm.t.s16, color = Color(0xFF7A2406), bold = true, maxLines = 1) }
    }
}

private fun mmss(s0: Int): String {
    val s = s0.coerceAtLeast(0)
    return "${(s / 60).toString().padStart(2, '0')}:${(s % 60).toString().padStart(2, '0')}"
}

private fun hms(s: Int) = "${(s / 3600).toString().padStart(2, '0')}:${(s % 3600 / 60).toString().padStart(2, '0')}:${(s % 60).toString().padStart(2, '0')}"

private val greenCall = Color(0xFF1E8E4E)

/** कॉल / चैट buttons of a card. */
@Composable
private fun CallChat(app: AppState, i: Int, tag: String, modifier: Modifier = Modifier, h: Dp = 42.dp, compact: Boolean = false) {
    val c = Dm.c
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val shape = RoundedCornerShape(22.dp)
        for (k in 0..1) {
            val isCall = k == 0
            Row(
                Modifier.let { if (compact) it else it.weight(1f) }.height(h).testTag(tag + if (isCall) "_call" else "_chat").clip(shape)
                    .background(if (isCall) (if (c.dark) Color(0xFF23894D) else greenCall) else c.hlb)
                    .clickable { if (isCall) app.toast(AiT.callSoon) else aiChatTap(app, i) }.padding(horizontal = if (compact) 14.dp else 6.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isCall) MIcon(MIc.Phone, tint = Color.White, size = 16.dp) else DmIcon(Ic.Chat, tint = c.onHl, size = 16.dp)
                Spacer(Modifier.width(5.dp))
                Tx(if (isCall) AiT.call else AiT.chat, Dm.t.s16, color = if (isCall) Color.White else c.onHl, bold = true, maxLines = 1)
            }
        }
    }
}

@Composable
private fun Price(dark: Boolean) {
    val c = Dm.c
    Tx(
        rich(AiT.free to SpanStyle(color = if (dark) Color(0xFF7CE0A0) else c.good, fontWeight = FontWeight.ExtraBold),
            " " to null,
            AiT.perMin to SpanStyle(color = if (dark) Color.White.copy(alpha = .6f) else c.mut, textDecoration = TextDecoration.LineThrough,
                fontSize = Dm.t.s14.fontSize)),
        Dm.t.s16, maxLines = 1,
    )
}

// ---------------------------------------------------------------- चैट tab

@Composable
fun ChatScreen(app: AppState) {
    val s = app.ai
    val c = Dm.c
    Column(Modifier.fillMaxSize()) {
        AiHeader(app, AiT.title, back = false)
        // grid/list toggle + category tabs (prototype .aitop)
        Column(Modifier.fillMaxWidth().background(c.bg)) {
            Row(Modifier.fillMaxWidth().height(48.dp).padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).testTag("aichat_view").clip(RoundedCornerShape(12.dp)).clickable { s.grid = !s.grid },
                    contentAlignment = Alignment.Center) {
                    if (s.grid) MIcon(MIc.ListV, tint = c.hl, size = 28.dp, stroke = 2.2f) else GridIcon(c.hl, 28.dp)
                }
                Spacer(Modifier.width(4.dp))
                Row(Modifier.weight(1f).fillMaxHeight().horizontalScroll(rememberScrollState())) {
                    AiData.CH.forEach { (id, label, emo) ->
                        val on = s.cat == id
                        Box(Modifier.fillMaxHeight().testTag("aichat_cat_$id").clickable { s.cat = id }.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (emo.isNotEmpty()) { Tx(emo, Dm.t.s16); Spacer(Modifier.width(6.dp)) }
                                Tx(label, Dm.t.s16, color = if (on) c.tx else c.mut, bold = on, maxLines = 1)
                            }
                            if (on) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(c.hlb))
                        }
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            val idx = AiData.CH.indexOfFirst { it.first == s.cat }.coerceAtLeast(0)
            SwipeBox(idx, AiData.CH.size, { s.cat = AiData.CH[it].first }, Modifier.fillMaxSize()) {
                AiList(app)
            }
            AiOngoing(app, Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun AiList(app: AppState) {
    val s = app.ai
    val list = AiData.A.indices.filter { s.cat == "all" || s.cat in AiData.A[it].cat }.sortedByDescending { AiData.A[it].c }
    Column(Modifier.fillMaxSize().testTag("aichat_list").verticalScroll(rememberScrollState())
        .padding(start = if (s.grid) 6.dp else 12.dp, end = if (s.grid) 6.dp else 12.dp, top = 12.dp, bottom = if (s.running()) 84.dp else 24.dp)) {
        if (list.isEmpty()) {
            Tx(AiT.empty, Dm.t.s16, color = Dm.c.mut, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 30.dp, horizontal = 10.dp))
        }
        if (s.grid) {
            val rows = list.chunked(2)
            rows.forEachIndexed { r, pair ->
                if (r == 1) { ReportBanner(app); Spacer(Modifier.height(8.dp)) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in pair) GridCard(app, i, Modifier.weight(1f))
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
            }
        } else {
            list.forEachIndexed { n, i ->
                if (n == 2) { ReportBanner(app); Spacer(Modifier.height(12.dp)) }
                ListCard(app, i)
                Spacer(Modifier.height(12.dp))
            }
        }
        MNote(AiT.note, Modifier.padding(horizontal = 6.dp))
    }
}

@Composable
private fun ReportBanner(app: AppState) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier.fillMaxWidth().height(64.dp).testTag("aichat_report").softShadow(shape, 3.dp).clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF7A1208), Color(0xFFB2400F)), Offset(0f, 0f), Offset(900f, 300f)))
            .clickable { app.open("kpdf") }.padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DmImage("ico_kpdf.png", Modifier.size(40.dp), scale = androidx.compose.ui.layout.ContentScale.Fit, placeholder = Color.Transparent)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Tx(AiT.reportT, Dm.t.s16, color = Color(0xFFFFF1D6), bold = true, maxLines = 1)
            Tx(AiT.reportS, Dm.t.s14, color = Color(0xFFF6D98A), maxLines = 1)
        }
        DmIcon(Ic.Fwd, tint = Color(0xFFF6D98A), size = 20.dp)
    }
}

@Composable
private fun RatingChip(a: Astro, modifier: Modifier, plain: Boolean = false) {
    val c = Dm.c
    Box(modifier.clip(RoundedCornerShape(10.dp)).background(if (plain) Color.Transparent else c.card).padding(horizontal = 8.dp, vertical = 1.dp)) {
        Tx(rich("★" to SpanStyle(color = c.gold), " ${a.rating}" to null), Dm.t.s14.copy(fontWeight = FontWeight.Bold), color = c.tx, maxLines = 1)
    }
}

@Composable
private fun GridCard(app: AppState, i: Int, modifier: Modifier) {
    val a = AiData.A[i]
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier.height((292f * Dm.t.z).dp).testTag("aichat_card_$i").softShadow(shape, 4.dp).clip(shape)
            .background(Brush.linearGradient(listOf(a.g0, a.g1), Offset(0f, 0f), Offset(300f, 900f)))
            .clickable { app.ai.cur = i; app.open("aiprof", i.toString()) },
    ) {
        Tx(a.ini, Dm.t.px(64f, 1.1f, 1f), color = Color.White.copy(alpha = .92f), bold = true,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 60.dp))
        RatingChip(a, Modifier.align(Alignment.TopEnd).padding(8.dp))
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(Brush.verticalGradient(0f to Color.Transparent, 0.4f to Color(0x8C000000), 1f to Color(0xD1000000)))
                .padding(start = 10.dp, end = 10.dp, top = 40.dp, bottom = 10.dp),
        ) {
            Tx(a.n, Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.25f), color = Color.White, bold = true, maxLines = 1)
            Tx(a.sk, Dm.t.s14, color = Color.White.copy(alpha = .88f), maxLines = 1)
            Tx(a.langs, Dm.t.s14, color = Color.White.copy(alpha = .88f), maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Price(dark = true)
            Spacer(Modifier.height(6.dp))
            CallChat(app, i, "aichat_card_$i", Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ListCard(app: AppState, i: Int) {
    val a = AiData.A[i]
    val c = Dm.c
    val shape = RoundedCornerShape(20.dp)
    Box(
        Modifier.fillMaxWidth().testTag("aichat_card_$i").softShadow(shape, 3.dp).clip(shape).background(c.card).border(1.dp, c.bd, shape)
            .clickable { app.ai.cur = i; app.open("aiprof", i.toString()) }.padding(14.dp),
    ) {
        Column {
            Row {
                AiAvatar(i, 96.dp, 40f)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f).padding(end = 56.dp)) {
                    Tx(a.n, Dm.t.s18, color = c.tx, bold = true, maxLines = 1)
                    Tx(a.sk, Dm.t.s14, color = c.mut, maxLines = 1)
                    Tx(a.langs, Dm.t.s14, color = c.mut, maxLines = 1)
                    Spacer(Modifier.height(4.dp))
                    Price(dark = false)
                }
            }
            Spacer(Modifier.height(8.dp))
            CallChat(app, i, "aichat_card_$i", Modifier.align(Alignment.End), h = 40.dp, compact = true)
        }
        RatingChip(a, Modifier.align(Alignment.TopEnd), plain = true)
    }
}

// ---------------------------------------------------------------- ज्योतिषी विवरण

@Composable
fun AiProfScreen(app: AppState, arg: String?) {
    val s = app.ai
    val i = arg?.toIntOrNull()?.coerceIn(0, AiData.A.size - 1) ?: s.cur
    val a = AiData.A[i]
    val c = Dm.c
    var open by remember { mutableStateOf(false) }
    DisposableEffect(i) {
        onDispose {
            // Leaving the profile without following: ask once (prototype leaveProf()).
            if (s.fol[i] != true && i !in s.seen && i !in s.acted && app.sheet == null && app.stack.lastOrNull()?.id != "aic") {
                s.seen.add(i)
                followSheet(app, i)
            }
        }
    }
    Column(Modifier.fillMaxSize()) {
        AiHeader(app, AiT.profTitle, back = true)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Column(Modifier.fillMaxSize().testTag("aiprof_scroll").verticalScroll(rememberScrollState())
                .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 90.dp)) {
                // dark profile card (.aipf)
                val shape = RoundedCornerShape(22.dp)
                Box(Modifier.fillMaxWidth().clip(shape).background(Brush.linearGradient(listOf(Color(0xFF2B1A12), Color(0xFF5A1A0C)), Offset(0f, 0f), Offset(900f, 600f)))
                    .padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box {
                            AiAvatar(i, 96.dp, 44f, border = Color.White.copy(alpha = .35f))
                            Box(Modifier.offset(x = 72.dp, y = 4.dp).size(16.dp).clip(CircleShape).background(Color.White).padding(2.dp).clip(CircleShape).background(Color(0xFF3DDC84)))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Tx(a.n, Dm.t.s24, color = Color.White, bold = true, maxLines = 2, modifier = Modifier.padding(end = 28.dp))
                            ProfRow(Ic.Star, null, a.sk)
                            ProfRow(Ic.Chat, null, a.langs)
                            ProfRow(null, MIc.Tag, "${a.ex} वर्ष का अनुभव")
                            Spacer(Modifier.height(6.dp))
                            Row(Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = .16f)).padding(start = 2.dp, end = 8.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                FollowBtn(app, i, "aiprof_follow")
                                Spacer(Modifier.width(6.dp))
                                Tx(a.fl + AiT.followers, Dm.t.s14, color = Color.White, maxLines = 1)
                            }
                        }
                    }
                    Box(Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-6).dp).size(36.dp).testTag("aiprof_share").clip(CircleShape)
                        .clickable { app.toast(AiT.share) }, contentAlignment = Alignment.Center) {
                        DmIcon(Ic.Share, tint = Color.White, size = 22.dp)
                    }
                }
                // fee + rating (.aich)
                Spacer(Modifier.height(12.dp))
                MCard(pad = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Tx(AiT.fee, Dm.t.s14, color = c.mut)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Tx(rich(AiT.free to SpanStyle(fontWeight = FontWeight.Bold), " " to null,
                                    AiT.perMin to SpanStyle(color = c.mut, textDecoration = TextDecoration.LineThrough, fontSize = Dm.t.s16.fontSize)),
                                    Dm.t.s20, color = c.tx, maxLines = 1)
                                Spacer(Modifier.width(6.dp))
                                Box(Modifier.clip(RoundedCornerShape(8.dp)).background(c.hlb).padding(horizontal = 8.dp)) {
                                    Tx(AiT.offer, Dm.t.s12, color = c.onHl, bold = true)
                                }
                            }
                        }
                        Column(Modifier.size(84.dp).clip(CircleShape).border(4.dp, Color(0xFFE69B1F), CircleShape),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Tx(a.rating, Dm.t.px(26f, 1.05f, 1f), color = c.tx, bold = true)
                            Tx("★★★★★", Dm.t.px(11f, 1f, 1f), color = c.gold)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                H2l(AiT.about)
                Tx("${a.n} अनुभवी AI ज्योतिषी हैं, जो ${a.sk} में मार्गदर्शन देते हैं। उनकी शैली शांत, सरल और व्यावहारिक है। वे आपकी जन्म-विवरण के आधार पर करियर, विवाह, धन और स्वास्थ्य जैसे विषयों पर परंपरा के अनुसार संकेत समझाते हैं। उनके उत्तर निश्चित भविष्यवाणी नहीं, केवल मार्गदर्शन हैं।",
                    Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.65f), color = c.tx, maxLines = if (open) Int.MAX_VALUE else 4)
                Tx(if (open) AiT.less else AiT.more, Dm.t.s16.copy(textDecoration = TextDecoration.Underline), color = c.hl, bold = true,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp).testTag("aiprof_more").clickable { open = !open }.padding(4.dp))
                H2l(AiT.reviews, extra = "(${grp(a.c)})")
                AiData.REV.forEach { (who, txt, d) ->
                    MCard(Modifier.padding(top = 10.dp), pad = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Tx(who, Dm.t.s16, color = c.tx, bold = true, modifier = Modifier.weight(1f))
                            Tx("★★★★★", Dm.t.s14, color = c.gold)
                        }
                        Tx(txt, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.55f), color = c.tx, modifier = Modifier.padding(top = 4.dp))
                        Tx(d, Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 4.dp))
                    }
                }
                MNote(AiT.revNote)
            }
            // sticky कॉल / चैट (.aicta)
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val shape = RoundedCornerShape(26.dp)
                    Row(Modifier.weight(1f).height(52.dp).testTag("aiprof_call").softShadow(shape, 6.dp).clip(shape).background(c.card)
                        .border(2.dp, c.good, shape).clickable { app.toast(AiT.callSoon) },
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        MIcon(MIc.Phone, tint = c.good, size = 22.dp); Spacer(Modifier.width(8.dp))
                        Tx(AiT.call, Dm.t.s18, color = c.good, bold = true)
                    }
                    Row(Modifier.weight(1f).height(52.dp).testTag("aiprof_chat").softShadow(shape, 6.dp).clip(shape).background(c.hlb)
                        .clickable { aiChatTap(app, i) },
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        DmIcon(Ic.Chat, tint = c.onHl, size = 22.dp); Spacer(Modifier.width(8.dp))
                        Tx(AiT.chat, Dm.t.s18, color = c.onHl, bold = true)
                    }
                }
                AiOngoing(app)
            }
        }
    }
}

@Composable
private fun ProfRow(icon: Ic?, mic: MIc?, text: String) {
    Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.padding(top = 2.dp)) {
            if (icon != null) DmIcon(icon, tint = Color(0xFFFFE8C8), size = 18.dp)
            if (mic != null) MIcon(mic, tint = Color(0xFFFFE8C8), size = 18.dp)
        }
        Spacer(Modifier.width(6.dp))
        Tx(text, Dm.t.s14, color = Color(0xFFFFE8C8))
    }
}

@Composable
private fun FollowBtn(app: AppState, i: Int, tag: String) {
    val c = Dm.c
    val on = app.ai.fol[i] == true
    Box(Modifier.testTag(tag).clip(RoundedCornerShape(14.dp)).background(if (on) Color.White.copy(alpha = .9f) else c.hlb)
        .clickable { aiFollow(app, i) }.padding(horizontal = 12.dp, vertical = 3.dp)) {
        Tx(if (on) AiT.following else AiT.follow, Dm.t.s14, color = if (on) Color(0xFF4A0A06) else c.onHl, bold = true, maxLines = 1)
    }
}

// ---------------------------------------------------------------- sheets (follow, rating, picker, birth)

@Composable
private fun SheetHead(i: Int, name: String) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        AiAvatar(i, 72.dp, 32f, Modifier.padding(vertical = 8.dp))
        Tx(name, Dm.t.s20, color = Dm.c.tx, bold = true, align = TextAlign.Center)
    }
}

fun followSheet(app: AppState, i: Int) {
    val a = AiData.A[i]
    app.sheet = Sheet.Custom("ai_follow") { ap ->
        SheetHead(i, a.n)
        Tx("जब ${a.n} ऑनलाइन होंगे या नया ऑफ़र आएगा, हम आपको बताएँगे।", Dm.t.s16, color = Dm.c.mut, align = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp))
        MFab(AiT.followDo, "ai_follow_yes", Modifier.fillMaxWidth()) { doFollow(ap, i) }
    }
}

fun ratingSheet(app: AppState, i: Int) {
    val a = AiData.A[i]
    app.sheet = Sheet.Custom("ai_rate") { ap ->
        var stars by remember { mutableStateOf(0) }
        SheetHead(i, a.n)
        Tx(AiT.howWas, Dm.t.s16, color = Dm.c.mut, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center) {
            for (n in 1..5) {
                Box(Modifier.size(48.dp).testTag("ai_star_$n").clickable { stars = n; ap.toast(AiT.thanks) }, contentAlignment = Alignment.Center) {
                    Tx("★", Dm.t.px(34f, 1f, 1f), color = if (n <= stars) Dm.c.gold else Dm.c.bd)
                }
            }
        }
        if (ap.ai.fol[i] == true) Tx(AiT.youFollow, Dm.t.s16, color = Dm.c.good, bold = true, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        else MFab(AiT.followDo, "ai_follow_yes", Modifier.fillMaxWidth()) { doFollow(ap, i) }
    }
}

fun pickerSheet(app: AppState, mode: String) {
    app.sheet = Sheet.Custom("ai_picker") { ap ->
        val s = ap.ai
        val c = Dm.c
        var pick by remember { mutableStateOf(s.sel) }
        Tx(if (mode == "start") AiT.pickStart else AiT.pickChat, Dm.t.s20, color = c.hl, bold = true)
        Tx(AiT.pickSub, Dm.t.s14, color = c.mut, modifier = Modifier.padding(bottom = 12.dp))
        s.profs.forEachIndexed { k, p ->
            val on = k == pick
            val shape = RoundedCornerShape(16.dp)
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp).testTag("ai_pick_$k").clip(shape).background(if (on) c.soft else c.card)
                .border(1.5.dp, if (on) c.hl else c.bd, shape).clickable { pick = k }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(22.dp).clip(CircleShape).border(2.dp, if (on) c.hl else c.bd, CircleShape).padding(5.dp)
                    .clip(CircleShape).background(if (on) c.hl else Color.Transparent))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Tx(p.n, Dm.t.s16, color = c.tx, bold = true)
                        if (k == s.sel) { Spacer(Modifier.width(6.dp)); Chp(AiT.default) }
                    }
                    Tx("${p.g} · ${dmy(p.d)} · ${p.t}\n${p.p}", Dm.t.s14, color = c.mut)
                }
            }
        }
        val shape = RoundedCornerShape(16.dp)
        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("ai_pick_new").clip(shape).border(1.5.dp, c.bd, shape)
            .clickable { birthSheet(ap, mode) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(22.dp).clip(CircleShape).border(2.dp, c.hl, CircleShape), contentAlignment = Alignment.Center) { Tx("+", Dm.t.s14, color = c.hl, bold = true) }
            Spacer(Modifier.width(12.dp))
            Tx(AiT.newK, Dm.t.s16, color = c.tx, bold = true)
        }
        MFab(if (mode == "start") AiT.startChat else AiT.sendThis, "ai_pick_go", Modifier.fillMaxWidth()) {
            s.sel = pick
            s.det = s.profs[pick]
            ap.sheet = null
            if (mode == "start") aiBegin(ap, s.who) else sendKundli(ap)
        }
        Tx(AiT.cancel, Dm.t.s16, color = c.mut, align = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp).testTag("ai_pick_cancel").clickable { ap.sheet = null }.padding(6.dp))
    }
}

fun birthSheet(app: AppState, mode: String) {
    app.sheet = Sheet.Custom("ai_birth") { ap ->
        val s = ap.ai
        val c = Dm.c
        var n by remember { mutableStateOf("") }
        var g by remember { mutableStateOf(AiData.GENDERS[0]) }
        var d by remember { mutableStateOf("") }
        var t by remember { mutableStateOf("") }
        var p by remember { mutableStateOf("") }
        var m by remember { mutableStateOf(AiData.MARITAL[0]) }
        var o by remember { mutableStateOf(AiData.OCC[0]) }
        Tx(AiT.newK, Dm.t.s20, color = c.hl, bold = true)
        Tx(AiT.birthSub, Dm.t.s14, color = c.mut, modifier = Modifier.padding(bottom = 12.dp))
        Field(AiT.fName, n, { n = it }, "", "ai_b_name")
        Choice(AiT.fGender, AiData.GENDERS, g, "ai_b_g") { g = it }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) { Field(AiT.fDate, d, { d = it }, "DD/MM/YYYY", "ai_b_date") }
            Box(Modifier.weight(1f)) { Field(AiT.fTime, t, { t = it }, "HH:MM", "ai_b_time") }
        }
        Field(AiT.fPlace, p, { p = it }, "", "ai_b_place")
        Choice(AiT.fMarital, AiData.MARITAL, m, "ai_b_m") { m = it }
        Choice(AiT.fOcc, AiData.OCC, o, "ai_b_o") { o = it }
        Spacer(Modifier.height(6.dp))
        MFab(AiT.saveSend, "ai_b_send", Modifier.fillMaxWidth()) {
            if (d.isBlank() || t.isBlank()) { ap.toast(AiT.needDT); return@MFab }
            val iso = Regex("^(\\d{1,2})/(\\d{1,2})/(\\d{4})$").find(d.trim())?.destructured?.let { (dd, mm, yy) ->
                "$yy-${mm.padStart(2, '0')}-${dd.padStart(2, '0')}"
            } ?: d.trim()
            val nd = Prof(n.trim().ifEmpty { AiT.myK }, g, iso, t.trim(), p.trim(), m, o)
            s.profs.add(nd); s.sel = s.profs.size - 1; s.det = nd
            ap.sheet = null
            if (mode == "start") aiBegin(ap, s.who) else sendKundli(ap)
        }
        Tx(AiT.cancel, Dm.t.s16, color = c.mut, align = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp).testTag("ai_b_cancel").clickable { ap.sheet = null }.padding(6.dp))
    }
}

@Composable
private fun Field(label: String, v: String, on: (String) -> Unit, hint: String, tag: String) {
    val c = Dm.c
    Column(Modifier.padding(bottom = 10.dp)) {
        Tx(label, Dm.t.s14, color = c.mut)
        Box(Modifier.padding(top = 4.dp).fillMaxWidth().height(46.dp).clip(RoundedCornerShape(10.dp)).background(c.card)
            .border(1.5.dp, c.bd, RoundedCornerShape(10.dp)).padding(horizontal = 10.dp), contentAlignment = Alignment.CenterStart) {
            MField(v, on, hint, tag, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun Choice(label: String, opts: List<String>, v: String, tag: String, on: (String) -> Unit) {
    Column(Modifier.padding(bottom = 10.dp)) {
        Tx(label, Dm.t.s14, color = Dm.c.mut)
        Row(Modifier.padding(top = 4.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            opts.forEachIndexed { k, x -> MChip(x, x == v, "${tag}_$k", { on(x) }, height = 38.dp, padH = 14.dp) }
        }
    }
}

// ---------------------------------------------------------------- the chat (full screen)

@Composable
fun AiChatPage(app: AppState) {
    val s = app.ai
    val c = Dm.c
    val sess = s.sess
    if (sess == null) { LaunchedEffect(Unit) { app.pop() }; return }
    val a = AiData.A[s.who]
    val now = rememberTicker()
    val sec = s.sec(now)
    if (s.running()) sess.sec = sec
    // typing -> reply
    val due = s.pendingDue
    LaunchedEffect(s.pending, due) {
        if (s.pending != null) { delay((due - System.currentTimeMillis()).coerceAtLeast(0L)); aiFlush(app) }
    }
    LaunchedEffect(sec >= AiData.LIM && s.running()) {
        if (sec >= AiData.LIM && s.running()) aiEndDone(app, AiT.timeUp, AiT.timeUpMsg)
    }
    var input by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize().background(c.bg)) {
        Column(Modifier.fillMaxSize()) {
            // header (.aih)
            Row(Modifier.fillMaxWidth().background(c.card).padding(start = 4.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).testTag("aic_back").clip(CircleShape).clickable { aiBack(app) }, contentAlignment = Alignment.Center) {
                    DmIcon(Ic.Back, tint = c.tx, size = 26.dp)
                }
                Spacer(Modifier.width(4.dp))
                AiAvatar(s.who, 46.dp, 22f)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Tx(a.n, Dm.t.s18, color = c.tx, bold = true, maxLines = 1)
                    if (!s.ended) Tx(hms(sec), Dm.t.s14, color = c.mut, maxLines = 1)
                }
                if (s.ended || !s.act) {
                    Box(Modifier.size(44.dp).testTag("aic_share").clip(CircleShape).clickable { app.toast(AiT.share) }, contentAlignment = Alignment.Center) {
                        DmIcon(Ic.Share, tint = c.tx, size = 24.dp)
                    }
                } else {
                    Box(Modifier.testTag("aic_end").clip(RoundedCornerShape(22.dp)).background(c.hlb).clickable { s.dialog = "end" }
                        .padding(horizontal = 16.dp, vertical = 8.dp)) { Tx(AiT.endBtn, Dm.t.s16, color = c.onHl, bold = true) }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
            Box(Modifier.fillMaxWidth().background(Color(0xFFFBE2A0)).padding(horizontal = 10.dp, vertical = 5.dp), contentAlignment = Alignment.Center) {
                Tx(AiT.freeChat + mmss(AiData.LIM - sec), Dm.t.s14, color = Color(0xFF4A3000), bold = true, maxLines = 1)
            }
            // messages
            val scroll = rememberScrollState()
            val typing = s.pending != null
            LaunchedEffect(sess.msgs.size, typing, s.followCard) { scroll.animateScrollTo(scroll.maxValue) }
            LaunchedEffect(scroll.maxValue) { scroll.scrollTo(scroll.maxValue) }
            Column(Modifier.weight(1f).fillMaxWidth().testTag("aic_msgs").verticalScroll(scroll).padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 8.dp)) {
                val closing = sess.msgs.size - 1
                sess.msgs.forEachIndexed { k, m ->
                    if (s.followCard && k == closing && !m.user) FollowCard(app)
                    if (m.user) UserBubble(m) else AstroBubble(app, m, k)
                }
                if (typing) TypingBubble(s.who)
            }
            // footer
            if (s.ended || !s.act) {
                Column(Modifier.fillMaxWidth().background(c.card).padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 14.dp)) {
                    Box(Modifier.fillMaxWidth().height(1.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AiAvatar(s.who, 68.dp, 30f)
                            Tx(a.n, Dm.t.s14, color = c.tx, maxLines = 1)
                        }
                        Spacer(Modifier.width(14.dp))
                        Tx(rich(AiT.contLine1 to null, AiT.free to SpanStyle(color = c.hl, fontWeight = FontWeight.Bold), AiT.contLine2 to null),
                            Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.5f), color = c.tx)
                    }
                    MFab(AiT.cont, "aic_cont", Modifier.fillMaxWidth().padding(top = 10.dp)) { aiContinue(app) }
                }
            } else {
                Column(Modifier.fillMaxWidth().background(c.bg)) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AiData.QS.forEachIndexed { k, q ->
                            Box(Modifier.testTag("aic_q_$k").clip(RoundedCornerShape(18.dp)).background(c.card).border(1.dp, c.bd, RoundedCornerShape(18.dp))
                                .clickable { aiSend(app, q) }.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                Tx(q, Dm.t.s14, color = c.hl, weight = FontWeight.SemiBold, maxLines = 1)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        val send = { aiSend(app, input); input = "" }
                        Box(Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(26.dp)).background(c.card)
                            .border(1.5.dp, c.hl, RoundedCornerShape(26.dp)).padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
                            MField(input, { input = it }, AiT.askHint, "aic_input", Modifier.fillMaxWidth(), onDone = send)
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.size(48.dp).testTag("aic_kundli").clip(CircleShape).background(c.hlb).clickable { pickerSheet(app, "chat") },
                            contentAlignment = Alignment.Center) { MIcon(MIc.KundliSend, tint = c.onHl, size = 22.dp) }
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.size(48.dp).testTag("aic_send").clip(CircleShape).background(c.hlb).clickable { send() },
                            contentAlignment = Alignment.Center) { DmIcon(Ic.Fwd, tint = c.onHl, size = 22.dp) }
                    }
                }
            }
        }
        // dialogs
        when (s.dialog) {
            "end" -> MDialog({ s.dialog = null }) {
                Tx(AiT.endQ, Dm.t.s18, color = c.tx, bold = true, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
                DialogTwo(AiT.no, AiT.yes, "aic_end_no", "aic_end_yes", { s.dialog = null }, { aiEndDone(app) })
            }
            "ended" -> MDialog({ aiAfterEnd(app) }) {
                Tx(endTitle, Dm.t.s24, color = c.tx, bold = true, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Tx(endMsg, Dm.t.s16, color = c.mut, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp))
                MFab(AiT.ok, "aic_ended_ok", Modifier.align(Alignment.CenterHorizontally).widthIn(min = 200.dp)) { aiAfterEnd(app) }
            }
            "running" -> MDialog({ s.dialog = null }) {
                Tx(AiT.runningT, Dm.t.s20, color = c.tx, bold = true, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Tx(AiT.runningMsg, Dm.t.s16, color = c.mut, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                DialogTwo(AiT.stay, AiT.ok, "aic_run_stay", "aic_run_ok", { s.dialog = null }, { s.dialog = null; app.pop() })
            }
        }
    }
}

@Composable
private fun UserBubble(m: Msg) {
    val c = Dm.c
    Box(Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = Alignment.CenterEnd) {
        Column(Modifier.fillMaxWidth(0.86f).wrapEnd()) {
            Column(Modifier.align(Alignment.End).clip(RoundedCornerShape(16.dp)).background(c.soft).border(1.dp, c.bd, RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)) {
                Tx(m.text, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.55f), color = c.tx)
                Tx(m.time, Dm.t.s12, color = c.mut, align = TextAlign.End, modifier = Modifier.align(Alignment.End).padding(top = 4.dp))
            }
        }
    }
}

private fun Modifier.wrapEnd(): Modifier = this

@Composable
private fun AstroBubble(app: AppState, m: Msg, k: Int) {
    val c = Dm.c
    val s = app.ai
    Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.Bottom) {
        AiAvatar(s.sess?.who ?: s.who, 36.dp, 17f, Modifier.padding(bottom = 4.dp))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.widthIn(max = 290.dp).softShadow(RoundedCornerShape(16.dp), 2.dp).clip(RoundedCornerShape(16.dp)).background(c.card)
            .border(1.dp, c.bd, RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 10.dp)) {
            Tx(m.text, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.55f), color = c.tx)
            Tx(m.time, Dm.t.s12, color = c.mut, modifier = Modifier.align(Alignment.End).padding(top = 4.dp))
        }
    }
    // reactions (.aiac)
    Row(Modifier.padding(start = 46.dp, top = 6.dp), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
        val on = c.hl
        ReactBtn("aic_up_$k", { MIcon(MIc.Thumb, tint = if (m.up) on else c.mut, size = 22.dp, stroke = 1.8f) }) { m.up = !m.up }
        ReactBtn("aic_dn_$k", { MIcon(MIc.Thumb, Modifier.rotate(180f), tint = if (m.down) on else c.mut, size = 22.dp, stroke = 1.8f) }) { m.down = !m.down }
        ReactBtn("aic_sh_$k", { DmIcon(Ic.Share, tint = c.mut, size = 22.dp, stroke = 1.8f) }) { app.toast(AiT.share) }
        ReactBtn("aic_cp_$k", { MIcon(MIc.Copy, tint = c.mut, size = 22.dp, stroke = 1.8f) }) { app.platform.copy(m.text); app.toast(AiT.copied) }
        ReactBtn("aic_sp_$k", { MIcon(MIc.Speaker, tint = c.mut, size = 22.dp, stroke = 1.8f) }) { app.toast(AiT.listen) }
    }
}

@Composable
private fun ReactBtn(tag: String, icon: @Composable () -> Unit, onClick: () -> Unit) {
    Box(Modifier.size(30.dp).testTag(tag).clip(CircleShape).clickable(onClick = onClick), contentAlignment = Alignment.Center) { icon() }
}

@Composable
private fun TypingBubble(who: Int) {
    val c = Dm.c
    val t = rememberTicker(330)
    val phase = ((t / 330) % 3).toInt()
    Row(Modifier.fillMaxWidth().padding(top = 10.dp).testTag("aic_typing"), verticalAlignment = Alignment.Bottom) {
        AiAvatar(who, 36.dp, 17f, Modifier.padding(bottom = 4.dp))
        Spacer(Modifier.width(8.dp))
        Row(Modifier.clip(RoundedCornerShape(16.dp)).background(c.card).border(1.dp, c.bd, RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (k in 0..2) Box(Modifier.offset(y = if (k == phase) (-3).dp else 0.dp).size(8.dp).clip(CircleShape).background(c.mut.copy(alpha = if (k == phase) 1f else .5f)))
        }
    }
}

@Composable
private fun FollowCard(app: AppState) {
    val c = Dm.c
    val s = app.ai
    val on = s.fol[s.who] == true
    Column(Modifier.fillMaxWidth().padding(top = 14.dp).clip(RoundedCornerShape(12.dp)).background(c.card)
        .border(1.5.dp, c.hl, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 10.dp)) {
        Tx(AiT.followLine, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.5f), color = c.tx)
        Box(Modifier.align(Alignment.End).padding(top = 6.dp).testTag("aic_follow").clip(RoundedCornerShape(18.dp))
            .background(if (on) c.soft else c.hlb).clickable { aiFollow(app, s.who) }.padding(horizontal = 22.dp, vertical = 6.dp)) {
            Tx(if (on) AiT.following else AiT.follow, Dm.t.s16, color = if (on) c.hl else c.onHl, bold = true)
        }
    }
}

// ---------------------------------------------------------------- चैट इतिहास / चैट (read only)

@Composable
fun ChatHistScreen(app: AppState) {
    val s = app.ai
    val c = Dm.c
    MPage(PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 24.dp), tag = "chist_scroll") {
        if (s.hist.isEmpty()) {
            Tx(AiT.noHist, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.6f), color = c.mut, align = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 30.dp, horizontal = 10.dp))
            val shape = RoundedCornerShape(26.dp)
            Row(Modifier.fillMaxWidth().height(52.dp).testTag("chist_cta").softShadow(shape, 3.dp).clip(shape)
                .background(Brush.verticalGradient(listOf(c.card, c.soft))).border(1.dp, c.bd, shape).clickable { app.open("aichat") },
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                DmImage("ico_ai.png", Modifier.size(28.dp), scale = androidx.compose.ui.layout.ContentScale.Fit, placeholder = Color.Transparent)
                Spacer(Modifier.width(8.dp))
                Tx(AiT.histCta, Dm.t.s16, color = c.tx, bold = true, maxLines = 1)
            }
            return@MPage
        }
        val shape = RoundedCornerShape(20.dp)
        Column(Modifier.fillMaxWidth().softShadow(shape, 3.dp).clip(shape).background(c.card).border(1.dp, c.bd, shape)) {
            s.hist.forEachIndexed { k, h ->
                if (k > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
                val run = s.sess === h && s.running()
                val last = h.msgs.lastOrNull()?.text?.replace("\n", " ")?.take(46) ?: ""
                Row(Modifier.fillMaxWidth().testTag("chist_item_$k").clickable { app.open("chview", k.toString()) }.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    AiAvatar(h.who, 46.dp, 21f)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Tx(AiData.A[h.who].n, Dm.t.s18, color = c.tx, bold = true, maxLines = 1)
                        Tx("${h.date} · ${mmss(if (run) s.sec() else h.sec)} · ${h.msgs.size}${AiT.msgs}\n$last", Dm.t.s14.copy(lineHeight = Dm.t.s14.fontSize * 1.4f), color = c.mut, maxLines = 2)
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.clip(RoundedCornerShape(10.dp)).background(if (run) c.green else c.soft).padding(horizontal = 10.dp, vertical = 2.dp)) {
                        Tx(if (run) AiT.runningTag else AiT.doneTag, Dm.t.s12, color = if (run) Color.White else c.mut, bold = true)
                    }
                }
            }
        }
    }
}

@Composable
fun ChatViewScreen(app: AppState, arg: String?) {
    val s = app.ai
    val c = Dm.c
    val h = arg?.toIntOrNull()?.let { s.hist.getOrNull(it) } ?: s.hist.firstOrNull()
    MPage(PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 24.dp), tag = "chview_scroll") {
        if (h == null) { Tx(AiT.noHist, Dm.t.s16, color = c.mut, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(30.dp)); return@MPage }
        MCard(pad = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AiAvatar(h.who, 48.dp, 22f)
                Spacer(Modifier.width(12.dp))
                Column {
                    Tx(AiData.A[h.who].n, Dm.t.s18, color = c.tx, bold = true)
                    Tx("${h.date} · ${mmss(h.sec)}", Dm.t.s14, color = c.mut)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        h.msgs.forEach { m ->
            Box(Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = if (m.user) Alignment.CenterEnd else Alignment.CenterStart) {
                Column(Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(16.dp)).background(if (m.user) c.soft else c.card)
                    .border(1.dp, c.bd, RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Tx(m.text, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.55f), color = c.tx)
                    Tx(m.time, Dm.t.s12, color = c.mut, modifier = Modifier.align(Alignment.End).padding(top = 4.dp))
                }
            }
        }
        MNote(AiT.readOnly)
    }
}
