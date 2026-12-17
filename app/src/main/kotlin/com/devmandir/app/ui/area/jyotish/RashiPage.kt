package com.devmandir.app.ui.area.jyotish

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.area.panchang.openChoice
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.PillButton
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.S
import com.devmandir.app.ui.area.jyotish.astro.Kundli
import com.devmandir.app.ui.area.panchang.moonLon
import com.devmandir.app.ui.area.panchang.rashiOfLon
import com.devmandir.app.ui.screens.F
import com.devmandir.app.ui.Pages
import com.devmandir.app.ui.Tab
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Note
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.theme.Dm

internal fun registerRashiPage() {
    Pages.add("rashi", "राशिफल", tab = Tab.Home) { app, _ -> RashiPage(app) }
}

@Composable
fun RashiPage(app: AppState) {
    val jy = app.jy
    val c = Dm.c
    var drag = 0f
    // whose reading (Ami, 17 Dec): a profile added here (with + by the top tabs) is used straight away;
    // with none, everyone sees the सामान्य reading of the chosen rashi. No "किसके लिए देखें" chips.
    val added = jy.rashiProfs()
    val pi = when {
        added.isEmpty() -> -1
        jy.rprof in added -> jy.rprof
        else -> added.first()
    }
    val prof = jy.profs.getOrNull(pi)
    val chart = remember(prof, app.cityId) { prof?.let { chartOf(app, it) } }
    val basis = if (prof != null && chart != null) RashiCalc.basisOf(prof, chart)
        else RashiCalc.Basis(jy.rsel, null, null, null, null, null)
    Column(Modifier.fillMaxSize().pointerInput(jy.rt) {
        detectHorizontalDragGestures(onDragStart = { drag = 0f }, onDragEnd = {
            if (kotlin.math.abs(drag) > 140) jy.rt = (jy.rt + if (drag < 0) 1 else -1).coerceIn(0, 3)
        }) { _, dx -> drag += dx }
    }) {
        Row(Modifier.fillMaxWidth().background(c.bg), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { RTabs(JyData.RTN, jy.rt, line = false) { jy.rt = it } }
            // + beside the tabs: add a birth profile; the reading then follows it
            Box(Modifier.padding(start = 4.dp, end = 12.dp).size(40.dp).clip(RoundedCornerShape(20.dp)).border(1.dp, c.hl, RoundedCornerShape(20.dp))
                .clickable { pickRashiProfile(app, null) }.testTag("rashi_add"), contentAlignment = Alignment.Center) {
                DmIcon(Ic.Plus, tint = c.hl, size = 20.dp)
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
        JyPage {
            if (basis.chart != null) {
                RCard(Ic.Kundli, "${basis.name} की कुंडली से", "rashi_basis") {
                    Tx("जन्म राशि ${JyData.RASHI[basis.rashi]} · जन्म नक्षत्र ${JyData.NAK[basis.nak!!]} · लग्न ${JyData.RASHI[basis.lagna!!]}",
                        Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.5f), color = c.tx)
                    val ds = RashiCalc.dashas(basis, app.today(), app.today()).firstOrNull()
                    if (ds != null) Tx("चल रही दशा: ${Kundli.FULL[ds.md]} महादशा · ${Kundli.FULL[ds.ad]} अंतर्दशा, ${S.dateLong(ds.to)} तक",
                        Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.5f), color = c.tx, modifier = Modifier.padding(top = 4.dp))
                    Row(Modifier.padding(top = 6.dp)) {
                        Tx("प्रोफ़ाइल बदलें", Dm.t.s16, color = c.hl, bold = true,
                            modifier = Modifier.clickable { pickRashiProfile(app, pi) }.testTag("rashi_change").padding(vertical = 6.dp))
                        Spacer(Modifier.width(20.dp))
                        Tx("यहाँ से हटाएँ", Dm.t.s16, color = c.mut,
                            modifier = Modifier.clickable {
                                jy.rprofs.remove(jy.profKey(jy.profs[pi])); jy.saveRprofs(); jy.rprof = -2
                                if (jy.rashiProfs().isEmpty()) app.toast("अब सामान्य राशिफल दिख रहा है")
                            }.testTag("rashi_remove").padding(vertical = 6.dp))
                    }
                }
            } else {
                H2L("अपनी राशि चुनें")
                PillsRow(JyData.RASHI, jy.rsel, "rashi_r") { jy.rsel = it }
                Tx("अपनी जन्म प्रोफ़ाइल जोड़ेंगे तो राशिफल आपकी कुंडली से बनेगा, दशा और जन्म नक्षत्र के ताराबल के साथ।", Dm.t.s14, color = c.mut,
                    modifier = Modifier.padding(top = 8.dp))
                Tx(if (added.isEmpty()) "अपनी प्रोफ़ाइल जोड़ें" else "दूसरी प्रोफ़ाइल जोड़ें", Dm.t.s16, color = c.hl, bold = true,
                    modifier = Modifier.padding(top = 4.dp).clickable { pickRashiProfile(app, null) }.testTag("rashi_addprof").padding(vertical = 6.dp))
            }
            when (jy.rt) {
                0 -> RToday(app, basis)
                1 -> RWeek(app, basis)
                2 -> RMonth(app, basis)
                else -> RYear(app, basis)
            }
            // the "general reading" note belongs to सामान्य only: a profile's reading is made from its own kundli
            if (basis.chart == null) Note("यह राशि के आधार पर बना सामान्य राशिफल है, इसलिए हर व्यक्ति पर पूरा मेल नहीं खा सकता। अपनी प्रोफ़ाइल जोड़ेंगे तो फल आपकी कुंडली से बनेगा।")
        }
    }
}

@Composable private fun para() = Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.6f)

@Composable
private fun RToday(app: AppState, b: RashiCalc.Basis) {
    val c = Dm.c
    val today = app.today()
    val d = remember(app.cityId, app.reload, today) { RashiCalc.day(app, today) }
    if (d == null) { Tx("आज का पंचांग नहीं मिला।", Dm.t.s16, color = c.mut, modifier = Modifier.padding(top = 12.dp)); return }
    val now = app.nowMinutes()
    val ml = moonLon(d, now)
    val moon = ml?.let { rashiOfLon(it) } ?: F.at(d.moonSigns, now)?.index ?: d.moonSigns.firstOrNull()?.index
    val nakSpan = F.at(d.nakshatras, now) ?: d.nakshatras.firstOrNull()
    val nak = nakSpan?.index
    val h = moon?.let { RashiCalc.house(it, b.rashi) }
    if (moon != null) {
        val secs = remember(b.rashi, b.nak, b.lagna, today, moon, nak) { RashiText.today(b, d, moon, nak, app.gochar) }
        H2L("आज का राशिफल", Modifier.padding(top = 18.dp))
        secs.forEach { RSection(it) }
    }
    // Ami, 17 Dec: चंद्रबल and ताराबल after the reading (after परिवार और घर), then the lucky things
    if (h != null) RCard(Ic.Moon, "चंद्रबल", "rashi_cb") {
        RLine("चंद्रमा आपकी राशि से ${RashiCalc.ord(h)} घर में", RashiCalc.cbClass(h))
        Tx("चंद्रमा अभी ${JyData.RASHI[moon]} राशि में (आज के पंचांग से)", Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 8.dp))
        Tx(RashiText.chandrabalNote(h), Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.5f), color = c.tx, modifier = Modifier.padding(top = 8.dp).testTag("rashi_cb_note"))
    }
    val tNum = if (b.nak != null && nak != null) RashiCalc.tara(b.nak, nak) else null
    if (nak != null) RCard(Ic.Star, "ताराबल", "rashi_tb") {
        val till = nakSpan.end?.let { " · ${F.t(it)} तक" } ?: ""
        Tx("आज का नक्षत्र: ${JyData.NAK[nak]}$till", Dm.t.s18, color = c.tx, bold = true)
        Tx(RashiText.nakshatraNote(nak), Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.5f), color = c.tx,
            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp).testTag("rashi_nak_note"))
        if (b.nak != null) {
            val t = RashiCalc.tara(b.nak, nak)
            RLine("आपका तारा: ${RashiCalc.taraName(t)}", RashiCalc.taraClass(t))
            Tx("जन्म नक्षत्र ${JyData.NAK[b.nak]} से गिनकर", Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 6.dp))
            Tx(RashiText.taraNote(t), Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.5f), color = c.tx, modifier = Modifier.padding(top = 6.dp).testTag("rashi_tb_note"))
        } else {
            Tx("आपका जन्म नक्षत्र जिस पर हो, उसकी पंक्ति देखें:", Dm.t.s14, color = c.mut, modifier = Modifier.padding(bottom = 6.dp))
            RashiCalc.naksOf(b.rashi).forEachIndexed { i, n ->
                val t = RashiCalc.tara(n, nak)
                Row(Modifier.padding(top = if (i == 0) 0.dp else 8.dp).testTag("rashi_tb_$i"), verticalAlignment = Alignment.CenterVertically) {
                    Tx("${JyData.NAK[n]}: ${RashiCalc.taraName(t)}", Dm.t.s18, color = c.tx, bold = true, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(10.dp))
                    StChip(RashiCalc.taraClass(t))
                }
            }
            Tx("जन्म नक्षत्र से आज के नक्षत्र तक गिनने पर नौ तारे बनते हैं। संपत्, क्षेम, साधक, मित्र और अति मित्र शुभ माने जाते हैं, विपत्, प्रत्यरि और वध अशुभ।",
                Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 10.dp).testTag("rashi_tb_note"))
        }
    }
    if (moon != null) {
        RCard(Ic.Flower, "आज आपके लिए शुभ", "rashi_lucky") {
            Tx(RashiText.lucky(d, b.rashi), Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.6f), color = c.tx)
        }
    }
}

/** One section of the reading: title, 1..5 rating, text and what it rests on. */
@Composable
private fun RSection(x: RashiText.Section) {
    val c = Dm.c
    val warm = x.id == "saar"
    JyCard(Modifier.padding(top = 12.dp).testTag("rashi_sec_${x.id}"), fill = if (warm) c.peach else c.card,
        border = if (warm) Color.Transparent else (if (c.dark) c.secBd else c.bd), padding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IcoCircle(x.icon, bg = if (warm) c.card.copy(alpha = .7f) else c.soft)
            Spacer(Modifier.width(10.dp))
            Tx(x.title, Dm.t.s18, color = c.hl, bold = true, modifier = Modifier.weight(1f))
            Stars(x.rating)
        }
        Tx(x.text, para(), color = c.tx, modifier = Modifier.padding(top = 8.dp))
        if (x.basis.isNotEmpty()) Tx(x.basis, Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun Stars(n: Int) {
    val c = Dm.c
    Row(Modifier.testTag("rashi_stars_$n")) {
        repeat(5) { i -> DmIcon(Ic.Star, tint = if (i < n) c.hl else c.bd, size = 16.dp, stroke = if (i < n) 3.2f else 1.6f) }
    }
}

@Composable
private fun RPeriod(app: AppState, b: RashiCalc.Basis, rt: Int, from: java.time.LocalDate, to: java.time.LocalDate) {
    val c = Dm.c
    val g = app.gochar
    val slow = rt == 3
    val codes = if (slow) listOf("Ju", "Sa", "Ra", "Ke") else listOf("Su", "Ma", "Me", "Ve")
    val runs = remember(b.rashi, from, to, g) { if (g == null) emptyMap() else codes.mapNotNull { k -> RashiCalc.run(g, k, from, to, b.rashi)?.let { k to it } }.toMap() }
    val stars = remember(from, to, app.cityId) {
        if (slow) emptyList() else generateSequence(from) { it.plusDays(1) }.takeWhile { !it.isAfter(to) }.map { RashiCalc.dayStar(app, it) }.toList()
    }
    RCard(Ic.Cal, "${JyData.RTN[rt]} राशिफल", "rashi_px") {
        Tx("${JyData.RASHI[b.rashi]} राशि · ${JyData.rtp(rt, app.today())}", para(), color = c.tx, bold = true)
        if (!slow) {
            val cls = stars.map { it to RashiCalc.dayClass(it, b) }
            fun fmt(k: Char) = cls.filter { it.second == k }.joinToString(", ") {
                if (rt == 1) "${S.wdShort(it.first.date)} ${it.first.date.dayOfMonth}" else "${it.first.date.dayOfMonth}"
            }
            val good = fmt('g'); val bad = fmt('b')
            Tx("अच्छे दिन: ${good.ifEmpty { "इस अवधि में कोई ख़ास नहीं" }}", para(), color = c.tx, modifier = Modifier.padding(top = 8.dp).testTag("rashi_good"))
            Tx("सावधानी के दिन: ${bad.ifEmpty { "कोई नहीं" }}", para(), color = c.tx, modifier = Modifier.padding(top = 4.dp))
            Tx(if (b.nak != null) "चंद्रबल और जन्म नक्षत्र के ताराबल से, हर दिन सूर्योदय के समय" else "चंद्रबल से, हर दिन सूर्योदय के समय",
                Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 6.dp))
        } else {
            val ds = RashiCalc.dashas(b, from, to)
            if (ds.isNotEmpty()) {
                Tx("दशा इस वर्ष:", para(), color = c.tx, bold = true, modifier = Modifier.padding(top = 8.dp))
                ds.forEach { r -> Tx("${Kundli.FULL[r.md]}–${Kundli.FULL[r.ad]}: ${S.dateShort(r.from)} से ${if (r.to.isAfter(to)) "वर्ष के अंत तक" else S.dateShort(r.to) + " तक"}",
                    Dm.t.s16, color = c.tx, modifier = Modifier.padding(top = 2.dp)) }
            }
        }
    }
    if (g == null || runs.isEmpty()) {
        Tx("इस अवधि के ग्रहों की स्थिति ऐप के डेटा में नहीं है।", Dm.t.s16, color = c.mut, modifier = Modifier.padding(top = 12.dp)); return
    }
    val secs = remember(b.rashi, b.nak, b.lagna, from, to, g, stars) { RashiText.period(b, rt, from, to, g, stars) }
    secs.forEach { RSection(it) }
    Tx("यह डेटा पारंपरिक पंचांग से लिया गया है।", Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 10.dp).testTag("rashi_src"))
}

@Composable private fun RWeek(app: AppState, b: RashiCalc.Basis) {
    val t = app.today(); val a = t.minusDays((t.dayOfWeek.value % 7).toLong())
    RPeriod(app, b, 1, a, a.plusDays(6))
}
@Composable private fun RMonth(app: AppState, b: RashiCalc.Basis) {
    val a = app.today().withDayOfMonth(1)
    RPeriod(app, b, 2, a, a.plusMonths(1).minusDays(1))
}
@Composable private fun RYear(app: AppState, b: RashiCalc.Basis) {
    val a = app.today().withDayOfYear(1)
    RPeriod(app, b, 3, a, a.plusYears(1).minusDays(1))
}

/**
 * Choose a saved profile for the राशिफल page. [replace] null adds one (after asking "रोज़ देखना चाहते हैं?");
 * an index swaps that profile for the chosen one. Without saved profiles it opens the kundli page to make one.
 */
fun pickRashiProfile(app: AppState, replace: Int?) {
    val jy = app.jy
    val added = jy.rashiProfs()
    val cand = jy.profs.indices.filter { it !in added || it == replace }
    if (cand.isEmpty() || (replace != null && cand.size == 1)) {
        app.toast(if (jy.profs.isEmpty()) "पहले कुंडली में अपनी जन्म प्रोफ़ाइल बनाएँ" else "सभी प्रोफ़ाइल पहले से जुड़ी हैं, नई प्रोफ़ाइल कुंडली में बनाएँ")
        app.open("kundli"); return
    }
    val opts = cand.map { jy.profs[it].let { p -> "${p.n} · ${p.d.split("-").reversed().joinToString("-")}" } } + "नई प्रोफ़ाइल बनाएँ"
    openChoice(app, if (replace == null) "किसका राशिफल जोड़ें?" else "किसका राशिफल देखें?", opts, replace?.let { cand.indexOf(it) } ?: -1, { i ->
        if (i == cand.size) { app.open("kundli"); return@openChoice }
        val pi = cand[i]
        if (replace != null) {
            val k = jy.rprofs.indexOf(jy.profKey(jy.profs[replace]))
            if (k >= 0) jy.rprofs[k] = jy.profKey(jy.profs[pi]) else jy.rprofs.add(jy.profKey(jy.profs[pi]))
            jy.saveRprofs(); jy.rprof = pi
        } else confirmRashiProfile(app, pi)
    }, "rashi_pick")
}

internal fun confirmRashiProfile(app: AppState, pi: Int) {
    val jy = app.jy
    val name = jy.profs[pi].n
    app.sheet = Sheet.Custom("rashi_confirm", "राशिफल में जोड़ें?") { a ->
        val c = Dm.c
        Column(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)) {
            Tx("क्या आप $name का राशिफल भी रोज़ यहाँ देखना चाहते हैं? यह राशिफल पेज पर एक अलग नाम से जुड़ जाएगा।", Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.5f), color = c.tx)
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PillButton("नहीं", { a.sheet = null }, Modifier.weight(1f).testTag("rashi_confirm_no"), filled = false)
                PillButton("हाँ, जोड़ें", {
                    a.sheet = null
                    val k = jy.profKey(jy.profs[pi]); if (k !in jy.rprofs) jy.rprofs.add(k)
                    jy.saveRprofs(); jy.rprof = pi
                    a.toast("$name का राशिफल जुड़ गया")
                }, Modifier.weight(1f).testTag("rashi_confirm_yes"))
            }
        }
    }
}

/** Scrolling top tabs (.tabs): selected = --hl with a short underline. */
@Composable
fun RTabs(items: List<String>, sel: Int, line: Boolean = true, onSel: (Int) -> Unit) {
    val c = Dm.c
    Column(Modifier.fillMaxWidth().background(c.bg)) {
        Row(Modifier.fillMaxWidth().height(52.dp).horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp)) {
            items.forEachIndexed { i, t ->
                val on = i == sel
                Box(Modifier.widthIn(min = 72.dp).fillMaxHeight().clickable { onSel(i) }.testTag("rashi_tab_$i").padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center) {
                    Tx(t, Dm.t.s16, color = if (on) c.hl else c.mut, weight = if (on) FontWeight.Medium else null, maxLines = 1)
                    if (on) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth(0.56f).height(3.dp).clip(RoundedCornerShape(2.dp)).background(c.hlb))
                }
            }
        }
        if (line) Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
    }
}

@Composable
private fun RCard(icon: Ic, title: String, tag: String, warm: Boolean = false, content: @Composable () -> Unit) {
    val c = Dm.c
    JyCard(Modifier.padding(top = 12.dp).testTag(tag), fill = if (warm) c.peach else c.card, border = if (warm) Color.Transparent else (if (c.dark) c.secBd else c.bd),
        padding = PaddingValues(14.dp)) {
        Row(Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IcoCircle(icon, bg = if (warm) c.card.copy(alpha = .7f) else c.soft)
            Spacer(Modifier.width(10.dp))
            Tx(title, Dm.t.s18, color = c.hl, bold = true)
        }
        content()
    }
}

@Composable
private fun RLine(t: String, k: Char) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Tx(t, Dm.t.s18, color = Dm.c.tx, bold = true, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(10.dp))
        StChip(k)
    }
}
