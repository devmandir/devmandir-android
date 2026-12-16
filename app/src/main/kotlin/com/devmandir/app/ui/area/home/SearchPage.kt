package com.devmandir.app.ui.area.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.panchang.CalendarEvent
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.PTab
import com.devmandir.app.ui.S
import com.devmandir.app.ui.components.Hon
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.rich
import com.devmandir.app.ui.theme.Dm
import kotlinx.coroutines.delay

// ---------------- Hindi / English / Hinglish matching (prototype smatch) ----------------

private val DVM = mapOf(
    'क' to "k", 'ख' to "k", 'ग' to "g", 'घ' to "g", 'ङ' to "n", 'च' to "c", 'छ' to "c", 'ज' to "j", 'झ' to "j", 'ञ' to "n",
    'ट' to "t", 'ठ' to "t", 'ड' to "d", 'ढ' to "d", 'ण' to "n", 'त' to "t", 'थ' to "t", 'द' to "d", 'ध' to "d", 'न' to "n",
    'प' to "p", 'फ' to "p", 'ब' to "b", 'भ' to "b", 'म' to "m", 'य' to "y", 'र' to "r", 'ल' to "l", 'व' to "v", 'श' to "s",
    'ष' to "s", 'स' to "s", 'ह' to "h", 'ं' to "n", 'ृ' to "r", 'ऋ' to "r",
)

private fun skel(t: String): String {
    val sb = StringBuilder()
    for (ch in t.lowercase()) { val m = DVM[ch]; if (m != null) sb.append(m) else if (ch in 'a'..'z') sb.append(ch) }
    var o = sb.toString()
    listOf("chh" to "c", "ch" to "c", "kh" to "k", "gh" to "g", "sh" to "s", "th" to "t", "dh" to "d", "bh" to "b", "ph" to "p",
        "jh" to "j", "x" to "ks", "f" to "p", "w" to "v", "z" to "j", "q" to "k").forEach { (a, b) -> o = o.replace(a, b) }
    o = o.replace(Regex("[aeiouy]"), "")
    return o.replace(Regex("(.)\\1+"), "$1")
}

private fun skw(t: String) = t.lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }.map { skel(it) }.filter { it.isNotEmpty() }

/** True when [q] matches [hay] directly, or by its consonant skeleton (so "ganesh", "गनेश" find "गणेश"). */
fun smatch(hay: String, q: String): Boolean {
    val qq = q.trim()
    if (qq.isEmpty()) return true
    if (hay.lowercase().contains(qq.lowercase())) return true
    val hw = skw(hay)
    val ws = skw(qq)
    if (ws.isEmpty()) return false
    return ws.all { w -> w.length >= 2 && hw.any { x -> if (w.length >= 3) x.contains(w) else x.startsWith(w) } }
}

// ---------------- data (prototype PAGES, DT, SAH, RT) ----------------

private class Pg(val title: String, val id: String, val sub: String, val ptab: Int? = null)

private val PAGES = listOf(
    Pg("राशिफल", "rashi", "आज का राशिफल"), Pg("कुंडली", "kundli", "जन्म कुंडली बनाएँ"), Pg("कुंडली मिलान", "milan", "गुण मिलान"),
    Pg("रिपोर्ट्स", "kpdf", "विस्तृत रिपोर्ट"), Pg("AI ज्योतिषी", "aichat", "AI से ज्योतिष के सवाल"), Pg("जाप माला", "jaap", "मंत्र जाप गिनती"),
    Pg("भक्ति रिंगटोन", "ringtone", "रिंगटोन खोजें और लगाएँ"), Pg("पाम रीडिंग", "palm", "हथेली की फ़ोटो से पठन"),
    Pg("फ़ेस रीडिंग", "face", "चेहरे की फ़ोटो से पठन"), Pg("भक्ति साहित्य", "sahitya", "आरती · चालीसा · भजन · मंत्र"),
    Pg("मंदिर दर्शन", "mandir", "लाइव · वर्चुअल · निर्देशिका"), Pg("पंडित जी", "pandit", "पंडित से जुड़ें"), Pg("स्टेटस", "status", "शुभ स्टेटस"),
    Pg("दैनिक पंचांग", "muhurat", "तिथि · नक्षत्र · योग", PTab.DAILY), Pg("आगामी पर्व", "festivals", "त्यौहार और व्रत"),
    Pg("मासिक कैलेंडर", "calendar", "माह के पक्ष एवं तिथि"), Pg("मेरी तिथि", "mytithi", "अपनी तिथि सहेजें"),
    Pg("वैदिक समय", "hindutime", "इष्टकाल, घटी-पल"), Pg("सेटिंग्स", "settings", "स्थान और पसंद"),
    Pg("राहुकाल", "muhurat", "अशुभ काल", PTab.RAHU), Pg("चौघड़िया", "muhurat", "शुभ-अशुभ समय", PTab.CHOGHADIYA),
    Pg("होरा", "muhurat", "ग्रह के घंटे", PTab.HORA),
)

/** name, city, state, deity */
private val DT = listOf(
    listOf("काशी विश्वनाथ", "वाराणसी", "उत्तर प्रदेश", "शिव"), listOf("सिद्धिविनायक", "मुंबई", "महाराष्ट्र", "गणेश"),
    listOf("वैष्णो देवी", "कटरा", "जम्मू-कश्मीर", "देवी"), listOf("महाकालेश्वर", "उज्जैन", "मध्य प्रदेश", "शिव"),
    listOf("बद्रीनाथ", "चमोली", "उत्तराखंड", "विष्णु"), listOf("केदारनाथ", "रुद्रप्रयाग", "उत्तराखंड", "शिव"),
    listOf("जगन्नाथ मंदिर", "पुरी", "ओडिशा", "कृष्ण"), listOf("रामेश्वरम", "रामेश्वरम", "तमिलनाडु", "शिव"),
    listOf("सोमनाथ", "वेरावल", "गुजरात", "शिव"), listOf("हनुमानगढ़ी", "अयोध्या", "उत्तर प्रदेश", "हनुमान"),
    listOf("बाँके बिहारी", "वृंदावन", "उत्तर प्रदेश", "कृष्ण"), listOf("रघुनाथ मंदिर", "जम्मू", "जम्मू-कश्मीर", "राम"),
    listOf("सालासर बालाजी", "चुरू", "राजस्थान", "हनुमान"),
)

/** title, kind, when, deity, page */
private val SAH = listOf(
    listOf("गणेश आरती", "आरती", "बुधवार", "गणेश", "lit"), listOf("हनुमान आरती", "आरती", "मंगलवार", "हनुमान", "lit"),
    listOf("शिव आरती", "आरती", "सोमवार", "शिव", "lit"), listOf("लक्ष्मी आरती", "आरती", "शुक्रवार", "लक्ष्मी", "lit"),
    listOf("सूर्य आरती", "आरती", "रविवार", "", "lit"), listOf("दुर्गा आरती", "आरती", "नवरात्रि", "दुर्गा", "lit"),
    listOf("हनुमान चालीसा", "चालीसा", "पद-दर-पद पाठ", "हनुमान", "path"), listOf("शिव चालीसा", "चालीसा", "सोमवार", "शिव", "lit"),
    listOf("दुर्गा चालीसा", "चालीसा", "नवरात्रि", "दुर्गा", "lit"), listOf("श्री राम भजन", "भजन", "रामनवमी", "राम", "lit"),
    listOf("श्री कृष्ण भजन", "भजन", "जन्माष्टमी", "कृष्ण", "lit"), listOf("हनुमान भजन", "भजन", "मंगलवार", "हनुमान", "lit"),
    listOf("महामृत्युंजय मंत्र", "मंत्र", "शिव", "शिव", "lit"), listOf("आदित्य हृदय स्तोत्र", "मंत्र", "रविवार", "", "lit"),
    listOf("शिव तांडव स्तोत्र", "मंत्र", "सोमवार", "शिव", "lit"), listOf("विष्णु सहस्रनाम", "मंत्र", "गुरुवार", "विष्णु", "lit"),
    listOf("सत्यनारायण व्रत कथा", "कथा", "पूर्णिमा", "विष्णु", "lit"), listOf("एकादशी कथा", "कथा", "एकादशी", "विष्णु", "lit"),
    listOf("प्रेरक कहानी", "कथा", "आज की कहानी", "", "lit"),
)

/** deity, title, kind */
private val RT = listOf(
    listOf("गणेश", "गणपति अथर्वशीर्ष", "मंत्र"), listOf("गणेश", "जय गणेश देवा", "आरती"), listOf("गणेश", "वक्रतुण्ड महाकाय", "श्लोक"),
    listOf("गणेश", "मोरया मोरया", "भजन"), listOf("हनुमान", "हनुमान चालीसा", "पाठ"), listOf("हनुमान", "आरती कीजै हनुमान", "आरती"),
    listOf("हनुमान", "जय बजरंग बली", "भजन"), listOf("हनुमान", "राम दूत अतुलित बल", "मंत्र"), listOf("शिव", "ॐ नमः शिवाय", "मंत्र"),
    listOf("शिव", "महामृत्युंजय मंत्र", "मंत्र"), listOf("शिव", "ॐ जय शिव ओंकारा", "आरती"), listOf("शिव", "शिव तांडव", "स्तोत्र"),
    listOf("कृष्ण", "हरे कृष्ण महामंत्र", "मंत्र"), listOf("कृष्ण", "ॐ जय जगदीश हरे", "आरती"), listOf("कृष्ण", "अच्युतं केशवं", "भजन"),
    listOf("राम", "श्री राम जय राम", "मंत्र"), listOf("राम", "श्री रामचन्द्र कृपालु", "भजन"), listOf("राम", "आरती श्री रामचन्द्र जी", "आरती"),
    listOf("दुर्गा", "जय अम्बे गौरी", "आरती"), listOf("दुर्गा", "या देवी सर्वभूतेषु", "स्तुति"), listOf("दुर्गा", "दुर्गा सप्तशती", "पाठ"),
    listOf("लक्ष्मी", "ॐ जय लक्ष्मी माता", "आरती"), listOf("लक्ष्मी", "श्री सूक्त", "मंत्र"), listOf("सूर्य", "ॐ जय सूर्य भगवान", "आरती"),
    listOf("सूर्य", "आदित्य हृदय", "स्तोत्र"), listOf("सूर्य", "गायत्री मंत्र", "मंत्र"), listOf("साईं", "साईं आरती", "आरती"),
    listOf("साईं", "ॐ साईं नमो नमः", "मंत्र"),
)

private class Hit(val title: String, val sub: String, val go: (AppState) -> Unit)

private fun openPg(app: AppState, p: Pg) {
    if (p.ptab != null) app.openPanchang(app.today(), p.ptab) else app.open(p.id)
}

// ---------------- page ----------------

/** Full-screen feature search (prototype #gs): back, search field with ✕, quick list or grouped results. */
@Composable
fun SearchPage(app: AppState, initial: String? = null) {
    val c = Dm.c
    var q by remember { mutableStateOf(initial ?: "") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { delay(60); try { focus.requestFocus() } catch (_: Exception) {} }
    val today = app.today()
    val events = remember(app.cityId, today) {
        try { app.repo.events(app.cityId, today, today.plusDays(365), app.stateCode).filter { it.period == null } } catch (_: Exception) { emptyList<CalendarEvent>() }
    }
    val qt = q.trim()
    val groups: List<Pair<String, List<Hit>>> = if (qt.isEmpty()) {
        listOf(H.quickOpen to PAGES.take(8).map { p -> Hit(p.title, p.sub) { a -> openPg(a, p) } })
    } else listOf(
        H.gPages to PAGES.filter { smatch(it.title + " " + it.sub, qt) }.take(6).map { p -> Hit(p.title, p.sub) { a -> openPg(a, p) } },
        H.gFest to events.filter { smatch(it.nameHi, qt) }.take(5).map { e ->
            Hit(e.nameHi, "${e.date.dayOfMonth} ${S.wdShort(e.date)} ${S.monthYear(e.date)}") { a -> a.openFestivals() }
        },
        H.gTemples to (if (app.mandirs.isNotEmpty()) app.mandirs.filter { smatch(listOf(it.n, it.en, it.city, it.st, it.dev, it.deity).joinToString(" "), qt) }
            .take(5).map { t -> Hit(t.n, "${t.city}, ${t.st} · ${Hon.deity(t.dev)}") { a -> a.open("profile", t.id) } }
        else DT.filter { smatch(it.joinToString(" "), qt) }.take(5).map { t ->
            Hit(t[0], "${t[1]}, ${t[2]} · ${Hon.deity(t[3])}") { a -> a.open("profile", t[0]) }
        }),
        H.gSahitya to SAH.filter { smatch(it[0] + " " + it[1] + " " + it[3], qt) }.take(5).map { x ->
            Hit(x[0], "${x[1]} · ${x[2]}") { a -> a.open(x[4], x[0]) }
        },
        H.gRingtone to RT.filter { smatch(it.joinToString(" "), qt) }.take(5).map { r ->
            Hit(r[1], "${Hon.deity(r[0])} · ${r[2]}") { a -> a.open("ringtone", r[1]) }
        },
    ).filter { it.second.isNotEmpty() }
    val n = groups.sumOf { it.second.size }

    Column(Modifier.fillMaxSize().background(c.bg).testTag("search_page")) {
        Row(Modifier.fillMaxWidth().background(c.bg).padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(CircleShape).background(c.card).border(1.dp, c.bd, CircleShape).testTag("search_back").clickable { app.pop() },
                contentAlignment = Alignment.Center,
            ) { DmIcon(Ic.Back, tint = c.hl, size = 22.dp) }
            Spacer(Modifier.width(8.dp))
            val sh = RoundedCornerShape(26.dp)
            Row(
                Modifier.weight(1f).height(50.dp).clip(sh).background(c.card).border(1.5.dp, c.bd, sh).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DmIcon(Ic.Search, tint = if (c.dark) Color(0xFFEFE4CE) else c.hl, size = 20.dp)
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (q.isEmpty()) Tx(H.searchHint, Dm.t.s16, color = if (c.dark) Color(0xFF8C7C63) else Color(0xFFA99A83), maxLines = 1)
                    BasicTextField(
                        value = q, onValueChange = { q = it }, singleLine = true,
                        textStyle = Dm.t.s16.copy(color = c.tx), cursorBrush = SolidColor(c.hl),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { if (qt.isNotEmpty()) app.toast(if (n > 0) H.searchDone else H.searchNone) }),
                        modifier = Modifier.fillMaxWidth().focusRequester(focus).testTag("search_input"),
                    )
                }
                if (q.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.size(26.dp).clip(CircleShape).background(c.pill).testTag("search_clear").clickable { q = "" },
                        contentAlignment = Alignment.Center) { Tx("✕", Dm.t.px(13f, 1f, 1f), color = c.mut) }
                }
            }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, bottom = 40.dp)) {
            if (qt.isNotEmpty()) {
                val zero = n == 0
                Tx(
                    if (zero) rich(H.searchNone to SpanStyle(color = c.bad, fontWeight = FontWeight.Bold), " · “$qt”" to null)
                    else rich("$n" to SpanStyle(color = c.hl, fontWeight = FontWeight.Bold), " नतीजे मिले · “$qt”" to null),
                    Dm.t.s14, color = c.mut, maxLines = 1,
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 6.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(c.soft).border(1.dp, c.bd, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("search_count"),
                )
                if (zero) Tx(H.nothing(qt), Dm.t.s12, color = c.mut, align = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 30.dp).testTag("search_none"))
            }
            var k = 0
            groups.forEach { (g, hits) ->
                Tx(g, Dm.t.s16, color = c.hl, bold = true, maxLines = 1, modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 14.dp, bottom = 4.dp))
                hits.forEach { h ->
                    LiRow(h.title, h.sub, "search_r${k++}") { h.go(app) }
                }
            }
        }
    }
}

/** List row (prototype .li): letter circle, bold title, small line, chevron. */
@Composable
private fun LiRow(title: String, sub: String, tag: String, onClick: () -> Unit) {
    val c = Dm.c
    val sh = RoundedCornerShape(22.dp)
    Row(
        Modifier.padding(top = 8.dp).fillMaxWidth().heightIn(min = 68.dp).clip(sh)
            .background(if (c.dark) Color(0xFF301D0F) else Color.White)
            .border(1.dp, if (c.dark) Color(0xFF624424) else Color(0xFFE6D5B2), sh)
            .testTag(tag).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(c.card).border(1.dp, c.bd, CircleShape), contentAlignment = Alignment.Center) {
            Tx(title.take(1), Dm.t.s18, color = c.hl, bold = true, maxLines = 1)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Tx(title, Dm.t.s18, color = c.tx, bold = true, maxLines = 1)
            Tx(sub, Dm.t.s14, color = c.mut, maxLines = 1)
        }
        Spacer(Modifier.width(8.dp))
        DmIcon(Ic.Fwd, tint = c.mut, size = 20.dp)
    }
}
