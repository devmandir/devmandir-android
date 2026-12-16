package com.devmandir.app.ui.area.jyotish

import androidx.compose.foundation.background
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
    // whose reading: a saved profile's kundli, or the chosen rashi alone
    val pi = when {
        jy.rprof >= 0 && jy.rprof < jy.profs.size -> jy.rprof
        jy.rprof == -2 && jy.ownProfs && jy.profs.isNotEmpty() -> jy.sel.coerceIn(0, jy.profs.size - 1)
        else -> -1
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
        RTabs(JyData.RTN, jy.rt) { jy.rt = it }
        JyPage {
            H2L("किसके लिए देखें", Modifier.padding(top = 0.dp))
            val who = jy.profs.map { it.n } + "सिर्फ़ राशि से"
            PillsRow(who, if (pi >= 0) pi else who.size - 1, "rashi_who") { i -> jy.rprof = if (i == who.size - 1) -1 else i }
            if (basis.chart != null) {
                RCard(Ic.Kundli, "${basis.name} की कुंडली से", "rashi_basis") {
                    Tx("जन्म राशि ${JyData.RASHI[basis.rashi]} · जन्म नक्षत्र ${JyData.NAK[basis.nak!!]} · लग्न ${JyData.RASHI[basis.lagna!!]}",
                        Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.5f), color = c.tx)
                    val ds = RashiCalc.dashas(basis, app.today(), app.today()).firstOrNull()
                    if (ds != null) Tx("चल रही दशा: ${Kundli.FULL[ds.md]} महादशा · ${Kundli.FULL[ds.ad]} अंतर्दशा, ${S.dateLong(ds.to)} तक",
                        Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.5f), color = c.tx, modifier = Modifier.padding(top = 4.dp))
                }
            } else {
                H2L("अपनी राशि चुनें")
                PillsRow(JyData.RASHI, jy.rsel, "rashi_r") { jy.rsel = it }
                Tx("अपनी जन्म प्रोफ़ाइल से देखेंगे तो दशा और जन्म नक्षत्र से ताराबल भी जुड़ जाएगा।", Dm.t.s14, color = c.mut,
                    modifier = Modifier.padding(top = 8.dp))
                Tx("नई प्रोफ़ाइल बनाएँ", Dm.t.s16, color = c.hl, bold = true,
                    modifier = Modifier.padding(top = 4.dp).clickable { app.open("kundli") }.testTag("rashi_addprof").padding(vertical = 6.dp))
            }
            when (jy.rt) {
                0 -> RToday(app, basis)
                1 -> RWeek(app, basis)
                2 -> RMonth(app, basis)
                else -> RYear(app, basis)
            }
            Note("यह ग्रहों की आज की स्थिति पर परंपरागत गोचर नियमों से बना सामान्य फल है, पक्की भविष्यवाणी नहीं।")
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
    if (h != null) RCard(Ic.Moon, "चंद्रबल", "rashi_cb") {
        RLine("चंद्रमा आपकी राशि से ${RashiCalc.ord(h)} घर में", RashiCalc.cbClass(h))
        Tx("चंद्रमा अभी ${JyData.RASHI[moon]} राशि में (आज के पंचांग से)", Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 8.dp))
    }
    val tNum = if (b.nak != null && nak != null) RashiCalc.tara(b.nak, nak) else null
    if (nak != null) RCard(Ic.Star, "ताराबल", "rashi_tb") {
        val till = nakSpan.end?.let { " · ${F.t(it)} तक" } ?: ""
        Tx("आज का नक्षत्र: ${JyData.NAK[nak]}$till", Dm.t.s16, color = c.mut, modifier = Modifier.padding(bottom = 8.dp))
        if (b.nak != null) {
            val t = RashiCalc.tara(b.nak, nak)
            RLine("आपका तारा: ${RashiCalc.taraName(t)}", RashiCalc.taraClass(t))
            Tx("जन्म नक्षत्र ${JyData.NAK[b.nak]} से गिनकर", Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 8.dp))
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
        }
    }
    RCard(Ic.Sun, "आज का राशिफल", "rashi_rf", warm = true) {
        val lines = mutableListOf<String>()
        if (h != null) lines += RashiCalc.moonText(h)
        if (b.lagna != null && moon != null) {
            val lh = RashiCalc.house(moon, b.lagna)
            lines += "आपके लग्न से चंद्रमा ${RashiCalc.ord(lh)} भाव में है, इसलिए आज ${RashiCalc.BHAVA[lh - 1]} से जुड़ी बातें मन में ज़्यादा रहेंगी।"
        }
        tNum?.let { lines += "आज आपके लिए " + RashiCalc.taraText(it) }
        lines += "आज का शुभ रंग: ${RashiCalc.color(today)}।"
        Tx(lines.joinToString(" "), para(), color = c.tx)
    }
}

@Composable
private fun RPeriod(app: AppState, b: RashiCalc.Basis, rt: Int, from: java.time.LocalDate, to: java.time.LocalDate) {
    val c = Dm.c
    val g = app.gochar
    val slow = rt == 3
    val codes = if (slow) listOf("Ju", "Sa", "Ra", "Ke") else listOf("Su", "Ma", "Me", "Ve")
    val runs = remember(b.rashi, from, to, g) { if (g == null) emptyMap() else codes.mapNotNull { k -> RashiCalc.run(g, k, from, to, b.rashi)?.let { k to it } }.toMap() }
    RCard(Ic.Sun, "${JyData.RTN[rt]} राशिफल", "rashi_px", warm = true) {
        Tx("${JyData.RASHI[b.rashi]} राशि · ${JyData.rtp(rt, app.today())}", para(), color = c.tx, bold = true)
        if (!slow) {
            val stars = remember(b.rashi, b.nak, from, to, app.cityId) {
                generateSequence(from) { it.plusDays(1) }.takeWhile { !it.isAfter(to) }.map { RashiCalc.dayStar(app, it) }.toList()
            }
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
            val sa = runs["Sa"]
            if (sa != null) {
                val ph = sa.segs.mapNotNull { (d, s) -> RashiCalc.saturnPhase(RashiCalc.house(s, b.rashi))?.let { p -> if (d == from) p else "${S.dateShort(d)} से $p" } }
                Tx(if (ph.isEmpty()) "इस वर्ष आपकी राशि पर शनि की साढ़ेसाती या ढैया नहीं है।" else "शनि: ${ph.joinToString("; ")}।",
                    para(), color = c.tx, modifier = Modifier.padding(top = 8.dp).testTag("rashi_sade"))
            }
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
    RashiCalc.areas(runs, slow).forEachIndexed { i, a ->
        JyCard(Modifier.padding(top = 12.dp).testTag("rashi_area$i")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Tx(a.name, Dm.t.s18, color = c.tx, bold = true, modifier = Modifier.weight(1f))
                StChip(a.k)
            }
            Tx(a.text, para(), color = c.tx, modifier = Modifier.padding(top = 6.dp))
            if (a.why.isNotEmpty()) Tx(a.why, Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 4.dp))
        }
    }
    RCard(Ic.Star, "ग्रहों का गोचर", "rashi_planets") {
        codes.forEachIndexed { i, k ->
            val r = runs[k] ?: return@forEachIndexed
            Column(Modifier.padding(top = if (i == 0) 0.dp else 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Tx(RashiCalc.NAME.getValue(k), Dm.t.s18, color = c.tx, bold = true, modifier = Modifier.weight(1f))
                    StChip(r.k)
                }
                Tx(RashiCalc.runLine(r, b.rashi), Dm.t.s16, color = c.tx, modifier = Modifier.padding(top = 2.dp))
                val lagnaNote = b.lagna?.let { l -> val lh = RashiCalc.house(r.segs.last().second, l); " · आपके लग्न से ${RashiCalc.ord(lh)} भाव (${RashiCalc.BHAVA[lh - 1]}) में" } ?: ""
                Tx(RashiCalc.effect(k, r.good) + lagnaNote, Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 2.dp))
            }
        }
        Tx("ग्रहों की स्थिति पंचांग इंजन (लाहिड़ी अयनांश) से, घर आपकी राशि से गिने गए।", Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 10.dp))
    }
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

/** Scrolling top tabs (.tabs): selected = --hl with a short underline. */
@Composable
fun RTabs(items: List<String>, sel: Int, onSel: (Int) -> Unit) {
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
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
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
