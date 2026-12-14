package com.devmandir.app.ui.area.jyotish

import com.devmandir.app.ui.components.DmPopup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.Pages
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.Tab
import com.devmandir.app.ui.area.jyotish.astro.BirthChart
import com.devmandir.app.ui.area.jyotish.astro.Kundli
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Note
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.theme.Dm
import java.time.LocalDate

internal fun registerKundliPages() {
    Pages.add("kundli", "कुंडली", tab = Tab.Home) { app, _ -> KundliPage(app) }
    Pages.add("kres", "कुंडली", tab = Tab.Home, back = true) { app, _ -> KresPage(app) }
    Pages.add("milan", "कुंडली मिलान", tab = Tab.Home) { app, _ -> MilanPage(app) }
    Pages.add("mres", "कुंडली मिलान", tab = Tab.Home, back = true) { app, _ -> MresPage(app) }
    Pages.add("kprof", "जन्म प्रोफ़ाइल", tab = Tab.Home, back = true) { app, _ -> KprofPage(app) }
}

/** True when the next kundli open should keep jy.kTab (return from kres, or a preview). */
var kReturn = false
private var mReturn = false

// =================================================================== कुंडली
@Composable
fun KundliPage(app: AppState) {
    val jy = app.jy
    remember { if (!kReturn) jy.kTab = "new"; kReturn = false; 0 }
    Column(Modifier.fillMaxSize()) {
        KTabs(listOf("कुंडली खोलें", "नई कुंडली"), if (jy.kTab == "open") 0 else 1, "kundli_tab") { jy.kTab = if (it == 0) "open" else "new" }
        if (jy.kTab == "open") JyPage { OpenPane(app, milan = false) }
        else JyPage { KundliForm(app) }
    }
}

@Composable
private fun KundliForm(app: AppState) {
    val jy = app.jy
    val f = jy.kForm
    fun set(x: KForm) { jy.kForm = x }
    Spacer(Modifier.height(12.dp))
    JyCard(padding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 16.dp)) {
        Spacer(Modifier.height(12.dp))
        FieldLabel("नाम")
        JyInput(f.n, { set(f.copy(n = it, bad = f.bad - "n")) }, "पूरा नाम लिखें", "kundli_name", bad = "n" in f.bad)
        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f)) {
                Spacer(Modifier.height(12.dp)); FieldLabel("जन्म तिथि")
                DateInput(app, f.d, { set(f.copy(d = it, bad = f.bad - "d")) }, "kundli_date", "d" in f.bad)
            }
            Column(Modifier.weight(1f)) {
                Spacer(Modifier.height(12.dp)); FieldLabel("जन्म समय")
                TimeInput(app, f.t, { set(f.copy(t = it, bad = f.bad - "t")) }, "kundli_time", "t" in f.bad)
            }
        }
        Spacer(Modifier.height(12.dp))
        FieldLabel("जन्म स्थान")
        PlaceInput(app, f.p, { set(f.copy(p = it, bad = f.bad - "p")) }, "kundli_place", "p" in f.bad)
        Tx("लिंग", Dm.t.s14, color = Dm.c.hl, modifier = Modifier.padding(top = 14.dp, bottom = 4.dp))
        Seg2(listOf("पुरुष", "महिला"), if (f.g == "महिला") 1 else 0, "kundli_gender") { set(f.copy(g = if (it == 1) "महिला" else "पुरुष")) }
        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f)) {
                Spacer(Modifier.height(12.dp)); FieldLabel("वैवाहिक स्थिति")
                JySelect(f.m, JyData.MAR, { set(f.copy(m = it)) }, "kundli_marital")
            }
            Column(Modifier.weight(1f)) {
                Spacer(Modifier.height(12.dp)); FieldLabel("व्यवसाय")
                JySelect(f.o, JyData.OCC, { set(f.copy(o = it)) }, "kundli_occ")
            }
        }
        CheckRow("कुंडली सहेजें", jy.kSave, "kundli_save") { jy.kSave = !jy.kSave }
        Fab("कुंडली बनाएँ", "kundli_go") {
            val bad = mutableSetOf<String>()
            if (f.n.isBlank()) bad += "n"
            if (parseDMY(f.d) == null) bad += "d"
            if (parseHM(f.t) == null) bad += "t"
            if (f.p.isBlank()) bad += "p"
            if (bad.isNotEmpty()) { set(f.copy(bad = bad)); app.toast("कृपया सभी विवरण सही भरें"); return@Fab }
            val p = Prof(f.n.trim(), f.g, toISO(f.d), f.t, f.p.trim(), f.m, f.o)
            if (jy.kSave) { val had = jy.saveProf(p); app.toast(if (had) "कुंडली अपडेट हो गई" else "कुंडली सहेज ली गई") }
            jy.kForm = KForm(); jy.kSave = true
            jy.kResult = p
            kReturn = true
            app.open("kres")
        }
    }
}

/** Place input with suggestions from the app's city list ("शहर खोजें"). */
@Composable
fun PlaceInput(app: AppState, value: String, onValue: (String) -> Unit, tag: String, bad: Boolean) {
    var typed by remember { mutableStateOf(false) }
    Column {
        JyInput(value, { onValue(it); typed = true }, "शहर खोजें, जैसे: जम्मू", tag, bad = bad)
        val q = value.trim()
        if (typed && q.isNotEmpty()) {
            val list = remember(q) {
                try { app.repo.cities().filter { it.nameHi.startsWith(q) || it.placeHi.startsWith(q) || it.id.startsWith(q.lowercase()) }
                    .filter { it.placeHi != q }.take(5) } catch (e: Exception) { emptyList() }
            }
            if (list.isNotEmpty()) {
                val c = Dm.c
                val shape = RoundedCornerShape(12.dp)
                Column(Modifier.padding(top = 4.dp).fillMaxWidth().clip(shape).background(c.card).border(1.dp, c.bd, shape)) {
                    list.forEachIndexed { i, city ->
                        Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).clickable { onValue(city.placeHi); typed = false }
                            .testTag("${tag}_sug$i").padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                            DmIcon(Ic.Pin, tint = c.hl, size = 18.dp); Spacer(Modifier.width(10.dp))
                            Tx(city.placeHi, Dm.t.s16, color = c.tx, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

/** Lat / lon of a typed birth place: a city of the app's list by name, else the app's current city. */
fun placeLatLon(app: AppState, place: String): Pair<Double, Double> {
    val key = place.split(",").first().trim()
    val cities = try { app.repo.cities() } catch (e: Exception) { emptyList() }
    val c = cities.firstOrNull { it.placeHi == place.trim() } ?: cities.firstOrNull { it.nameHi == key }
        ?: cities.firstOrNull { key.isNotEmpty() && (it.nameHi.startsWith(key) || key.startsWith(it.nameHi)) }
        ?: if (key == "नई दिल्ली") cities.firstOrNull { it.id == "delhi" } else null
    val city = c ?: app.city
    return if (city != null) city.lat to city.lon else 32.7266 to 74.8570
}

fun chartOf(app: AppState, p: Prof): BirthChart? = try {
    val d = LocalDate.parse(p.d)
    val (h, m) = parseHM(p.t) ?: (12 to 0)
    val (lat, lon) = placeLatLon(app, p.p)
    Kundli.compute(d, h, m, lat, lon, app.today())
} catch (e: Exception) { null }

// ------------------------------------------------------------------ "कुंडली खोलें" pane (kundli and milan)
@Composable
private fun OpenPane(app: AppState, milan: Boolean) {
    val jy = app.jy
    val c = Dm.c
    val pre = if (milan) "milan" else "kundli"
    val q = if (milan) jy.mOpenQ else jy.kOpenQ
    // search
    Row(Modifier.padding(top = 14.dp).fillMaxWidth().heightIn(min = 50.dp).clip(RoundedCornerShape(14.dp)).background(c.card)
        .border(1.5.dp, c.bd, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        DmIcon(Ic.Search, tint = c.hl, size = 22.dp)
        Spacer(Modifier.width(10.dp))
        BasicTextField(q, { if (milan) jy.mOpenQ = it else jy.kOpenQ = it }, singleLine = true, textStyle = Dm.t.s16.copy(color = c.tx),
            cursorBrush = SolidColor(c.hl), modifier = Modifier.weight(1f).testTag("${pre}_q"),
            decorationBox = { inner -> Box { if (q.isEmpty()) Tx("नाम से कुंडली खोजें", Dm.t.s16, color = phColor(), maxLines = 1); inner() } })
    }
    // local / cloud
    val cloud = if (milan) jy.mCloud else jy.kCloud
    val shape = RoundedCornerShape(12.dp)
    Row(Modifier.padding(top = 12.dp).fillMaxWidth().height(48.dp).clip(shape).border(1.5.dp, c.bd, shape)) {
        listOf("सभी लोकल कुंडली", "क्लाउड कुंडली").forEachIndexed { i, t ->
            val on = (i == 1) == cloud
            Box(Modifier.weight(1f).height(48.dp).background(if (on) c.hlb else Color.Transparent)
                .clickable { if (milan) jy.mCloud = i == 1 else jy.kCloud = i == 1 }.testTag("${pre}_src_$i"), contentAlignment = Alignment.Center) {
                Tx(t, Dm.t.s16, color = if (on) c.onHl else c.mut, weight = FontWeight.SemiBold, maxLines = 1)
            }
        }
    }
    if (cloud) { EmptyText("क्लाउड कुंडलियाँ जल्द आएँगी।\nअभी सेव की गई कुंडलियाँ \"सभी लोकल कुंडली\" में दिखती हैं।"); return }
    val ql = q.trim().lowercase()
    if (milan) {
        val all = jy.matches.filter { ql.isEmpty() || "${it.b.n} ${it.g.n}".lowercase().contains(ql) }
        if (all.isEmpty()) { EmptyText(if (ql.isNotEmpty()) "कोई कुंडली नहीं मिली।" else "अभी कोई सेव की हुई कुंडली नहीं।\n\"नई मैचिंग\" टैब में मिलान करके सहेजें।"); return }
        all.forEach { m ->
            val i = jy.matches.indexOf(m)
            ListRow(app, "❤", "${m.b.n} & ${m.g.n}", "गुण मिलान ${fmtScore(m.sc)}/36", "milan_row$i",
                onOpen = { jy.mResult = m; mReturn = true; app.open("mres") },
                onDelete = { jy.matches.removeAt(i); jy.saveMatches(); app.toast("मिलान हटा दिया गया") })
        }
        return
    }
    val all = jy.profs.filter { ql.isEmpty() || it.n.lowercase().contains(ql) }
    if (all.isEmpty()) { EmptyText(if (ql.isNotEmpty()) "कोई कुंडली नहीं मिली।" else "अभी कोई सेव की हुई कुंडली नहीं।\n\"नई कुंडली\" टैब में कुंडली बनाकर सहेजें।"); return }
    val rc = if (jy.profs.size < 4) emptyList() else jy.recent.filter { r -> all.any { it.n == r.n && it.d == r.d } }
    @Composable fun row(p: Prof, key: String) {
        val i = jy.profs.indexOf(p)
        ListRow(app, p.n.take(1), p.n, "${toDMY(p.d)}, ${p.t}, ${p.p}", "kundli_${key}$i",
            onOpen = { jy.touch(p); jy.kResult = p; kReturn = true; app.open("kres") },
            onDelete = {
                if (jy.profs.size < 2) app.toast("कम से कम एक कुंडली रखें")
                else { jy.deleteProf(i); app.toast("कुंडली हटा दी गई") }
            })
    }
    if (rc.isNotEmpty()) { ListHead("हाल की कुंडलियाँ"); rc.forEach { row(it, "rec") } }
    ListHead("सभी लोकल कुंडली")
    all.forEach { row(it, "row") }
}

@Composable
private fun ListHead(t: String) = Tx(t, Dm.t.s16, color = Dm.c.mut, bold = true, modifier = Modifier.padding(start = 2.dp, top = 18.dp, bottom = 4.dp))

@Composable
fun EmptyText(t: String) = Tx(t, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.6f), color = Dm.c.mut, align = TextAlign.Center,
    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 30.dp))

@Composable
private fun ListRow(app: AppState, av: String, title: String, sub: String, tag: String, onOpen: () -> Unit, onDelete: () -> Unit) {
    val c = Dm.c
    var menu by remember { mutableStateOf(false) }
    Box {
        Row(Modifier.fillMaxWidth().clickable(onClick = onOpen).testTag(tag).drawBehind {
            drawLine(c.bd, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
        }.padding(vertical = 12.dp, horizontal = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFFB2400F), Color(0xFF7A1208)))), contentAlignment = Alignment.Center) {
                Tx(av, Dm.t.px(20f), color = Color.White, bold = true)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Tx(title, Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.3f), color = c.tx, bold = true, maxLines = 1)
                Tx(sub, Dm.t.s14, color = c.mut, maxLines = 1, modifier = Modifier.padding(top = 2.dp))
            }
            Box(Modifier.size(40.dp, 44.dp).clickable { menu = !menu }.testTag("${tag}_menu"), contentAlignment = Alignment.Center) {
                DmIcon(Ic.Dots, tint = c.mut, size = 22.dp)
            }
        }
        if (menu) DmPopup(alignment = Alignment.TopEnd, offset = androidx.compose.ui.unit.IntOffset(-popDy(6), popDy(52)), onDismissRequest = { menu = false },
            properties = PopupProperties(focusable = true)) {
            val shape = RoundedCornerShape(12.dp)
            Column(Modifier.widthIn(min = 120.dp).clip(shape).background(c.card).border(1.dp, c.bd, shape)) {
                Box(Modifier.widthIn(min = 120.dp).clickable { menu = false; onOpen() }.testTag("${tag}_open").padding(horizontal = 22.dp, vertical = 12.dp)) { Tx("खोलें", Dm.t.s16, color = c.tx) }
                Box(Modifier.widthIn(min = 120.dp).clickable { menu = false; onDelete() }.testTag("${tag}_del").padding(horizontal = 22.dp, vertical = 12.dp)) { Tx("हटाएँ", Dm.t.s16, color = c.tx) }
            }
        }
    }
}

// =================================================================== kres
@Composable
fun KresPage(app: AppState) {
    val jy = app.jy
    val p = jy.kResult ?: jy.profs.firstOrNull() ?: return
    val ch = remember(p) { chartOf(app, p) }
    JyPage {
        Spacer(Modifier.height(12.dp))
        JyCard(padding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)) {
            val rows = listOfNotNull("नाम" to p.n, "जन्म तिथि" to toDMY(p.d), "जन्म समय" to p.t, "जन्म स्थान" to p.p, p.g.takeIf { it.isNotEmpty() }?.let { "लिंग" to it })
            rows.forEachIndexed { i, (k, v) -> Kv(k, v, i) }
        }
        Tx("लग्न कुंडली", Dm.t.s18, color = Dm.c.hl, bold = true, modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 4.dp))
        if (ch != null) {
            ChartView(ch, Modifier.padding(vertical = 10.dp).widthIn(max = 340.dp).fillMaxWidth().align(Alignment.CenterHorizontally))
            JyCard(padding = PaddingValues(0.dp)) {
                val ds = ch.dasha
                Kv("लग्न", JyData.RASHI[ch.lagnaSign], 0, 90.dp, Kundli.dms(ch.lagna), Dm.c.good, Dm.t.s18)
                Kv("चन्द्र राशि", JyData.RASHI[ch.moonSign], 1, 90.dp, JyData.NAK[ch.moonNak], Dm.c.good, Dm.t.s18)
                Kv("सूर्य राशि", JyData.RASHI[ch.sunSign], 2, 90.dp, JyData.NAK[ch.sunNak], Dm.c.good, Dm.t.s18)
                Kv("नक्षत्र", "${JyData.NAK[ch.moonNak]}, चरण ${ch.moonPada}", 3, 90.dp, "", Dm.c.good, Dm.t.s18)
                Kv("दशा", "${Kundli.FULL[ds.md]} – ${Kundli.FULL[ds.ad]}", 4, 90.dp, "${ds.adEnd.year} तक", Dm.c.good, Dm.t.s18)
            }
            H2L("ग्रह स्थिति")
            JyCard(padding = PaddingValues(0.dp)) {
                for (i in 0 until 9) {
                    val r = (ch.lon[i] / 30).toInt()
                    Kv(Kundli.FULL[i] + if (ch.retro[i] && i in 2..6) " (व)" else "", "${JyData.RASHI[r]} · भाव ${ch.house(i)}", i, 90.dp, Kundli.dms(ch.lon[i]), Dm.c.good, Dm.t.s16)
                }
            }
        }
        Note("फ़ोन पर अनुमानित गणना (प्रोटोटाइप) · असली गणना इंजन से आएगी")
    }
}

/** North-Indian lagna chart (prototype svg.chart, 300x300): sign numbers and planet short names per house. */
@Composable
fun ChartView(ch: BirthChart, modifier: Modifier = Modifier) {
    val c = Dm.c
    // house centres for planets and positions of the sign numbers, in the prototype's 300-unit box
    val pc = listOf(150f to 95f, 75f to 45f, 40f to 95f, 85f to 160f, 40f to 215f, 75f to 255f, 150f to 215f, 225f to 255f, 260f to 215f, 215f to 160f, 260f to 95f, 225f to 45f)
    val hn = listOf(150f to 40f, 75f to 20f, 22f to 75f, 60f to 150f, 22f to 225f, 75f to 285f, 150f to 260f, 225f to 285f, 278f to 225f, 240f to 150f, 278f to 75f, 225f to 20f)
    BoxWithConstraints(modifier.aspectRatio(1f)) {
        val w = maxWidth
        val u = w / 300f
        Box(Modifier.fillMaxSize().drawBehind {
            val k = size.width / 300f
            val st = Stroke(1.5.dp.toPx())
            drawRect(c.hl, Offset(5 * k, 5 * k), androidx.compose.ui.geometry.Size(290 * k, 290 * k), style = st)
            val p = Path().apply {
                moveTo(5 * k, 5 * k); lineTo(295 * k, 295 * k); moveTo(295 * k, 5 * k); lineTo(5 * k, 295 * k)
                moveTo(150 * k, 5 * k); lineTo(295 * k, 150 * k); lineTo(150 * k, 295 * k); lineTo(5 * k, 150 * k); close()
            }
            drawPath(p, c.hl, style = st)
        })
        for (h in 0 until 12) {
            val sign = (ch.lagnaSign + h) % 12 + 1
            val (x, y) = hn[h]
            Box(Modifier.offset(u * (x - 15), u * (y - 13)).size(u * 30, u * 18), contentAlignment = Alignment.Center) {
                Tx("$sign", Dm.t.px(12f, 1.2f, 1f), color = c.mut, maxLines = 1)
            }
            val names = (0 until 9).filter { ch.house(it) == h + 1 }.map { Kundli.SHORT[it] + if (ch.retro[it] && it in 2..6) "*" else "" }
            if (h == 0) { /* लग्न mark */ }
            if (names.isNotEmpty()) {
                val (px, py) = pc[h]
                val lines = names.chunked(if (h % 3 == 0) 3 else 2).map { it.joinToString(" ") }
                Box(Modifier.offset(u * (px - 40), u * (py - 12 - (lines.size - 1) * 8)).size(u * 80, u * (24 + (lines.size - 1) * 16)), contentAlignment = Alignment.Center) {
                    Tx(lines.joinToString("\n"), Dm.t.px(14f, 1.15f, 1f), color = c.tx, align = TextAlign.Center)
                }
            }
        }
        Box(Modifier.offset(u * 128, u * 112).size(u * 44, u * 18), contentAlignment = Alignment.Center) {
            Tx("लग्न", Dm.t.px(11f, 1.2f, 1f), color = c.hl, maxLines = 1)
        }
    }
}

// =================================================================== कुंडली मिलान
@Composable
fun MilanPage(app: AppState) {
    val jy = app.jy
    remember { if (!mReturn) jy.mTab = "new"; mReturn = false; 0 }
    Column(Modifier.fillMaxSize()) {
        KTabs(listOf("कुंडली खोलें", "नई मैचिंग"), if (jy.mTab == "open") 0 else 1, "milan_tab") { jy.mTab = if (it == 0) "open" else "new" }
        if (jy.mTab == "open") JyPage { OpenPane(app, milan = true) }
        else JyPage { MilanForm(app) }
    }
}

@Composable
private fun MilanForm(app: AppState) {
    val jy = app.jy
    val f = jy.mForm
    fun set(i: Int, v: String) { jy.mForm = f.copy(f = f.f.toMutableList().also { it[i] = v }, bad = f.bad - i) }
    for (side in 0..1) {
        val o = side * 4
        val pre = if (side == 0) "milan_b" else "milan_g"
        Spacer(Modifier.height(12.dp))
        JyCard(padding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 14.dp)) {
            Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                CoupleAvatar(girl = side == 1)
                Spacer(Modifier.width(10.dp))
                Tx(if (side == 0) "वर का विवरण" else "वधू का विवरण", Dm.t.s18, color = Dm.c.hd, bold = true)
            }
            Spacer(Modifier.height(12.dp)); FieldLabel("नाम")
            JyInput(f.f[o], { set(o, it) }, if (side == 0) "वर का नाम" else "वधू का नाम", "${pre}_name", bad = o in f.bad)
            Spacer(Modifier.height(12.dp)); FieldLabel("जन्म तिथि")
            DateInput(app, f.f[o + 1], { set(o + 1, it) }, "${pre}_date", (o + 1) in f.bad)
            Spacer(Modifier.height(12.dp)); FieldLabel("जन्म समय")
            TimeInput(app, f.f[o + 2], { set(o + 2, it) }, "${pre}_time", (o + 2) in f.bad)
            Spacer(Modifier.height(12.dp)); FieldLabel("जन्म स्थान")
            PlaceInput(app, f.f[o + 3], { set(o + 3, it) }, "${pre}_place", (o + 3) in f.bad)
        }
    }
    Box(Modifier.padding(start = 4.dp)) { CheckRow("मिलान सहेजें", jy.mSave, "milan_save") { jy.mSave = !jy.mSave } }
    Fab("गुण मिलान करें", "milan_go") {
        val bad = mutableSetOf<Int>()
        for (side in 0..1) {
            val o = side * 4
            if (f.f[o].isBlank()) bad += o
            if (parseDMY(f.f[o + 1]) == null) bad += o + 1
            if (parseHM(f.f[o + 2]) == null) bad += o + 2
            if (f.f[o + 3].isBlank()) bad += o + 3
        }
        if (bad.isNotEmpty()) { jy.mForm = f.copy(bad = bad); app.toast("कृपया सभी विवरण सही भरें"); return@Fab }
        fun x(o: Int) = Prof(f.f[o].trim(), "", toISO(f.f[o + 1]), f.f[o + 2], f.f[o + 3].trim())
        val b = x(0); val g = x(4)
        val m = Match(b, g, gunaScore(app, b, g))
        if (jy.mSave) {
            val i = jy.matches.indexOfFirst { it.b.n == b.n && it.g.n == g.n && it.b.d == b.d && it.g.d == g.d }
            if (i >= 0) jy.matches[i] = m else jy.matches.add(0, m)
            jy.saveMatches()
            app.toast("मिलान सहेज लिया गया")
        }
        jy.mForm = MForm(); jy.mSave = true
        jy.mResult = m
        mReturn = true
        app.open("mres")
    }
}

fun fmtScore(x: Double): String = if (x == Math.floor(x)) x.toInt().toString() else x.toString()

/** Total of the prototype's sample guna table (27); the ashtakoot engine will replace it. */
fun gunaScore(app: AppState, b: Prof, g: Prof): Double = JyData.KT.sumOf { it.third }

// =================================================================== mres
@Composable
fun MresPage(app: AppState) {
    val jy = app.jy
    val m = jy.mResult ?: jy.matches.firstOrNull() ?: return
    val c = Dm.c
    JyPage {
        Spacer(Modifier.height(12.dp))
        JyCard(padding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
            listOf("वर का विवरण" to m.b, "वधू का विवरण" to m.g).forEachIndexed { i, (t, x) ->
                Column(Modifier.fillMaxWidth().drawBehind { if (i == 0) drawLine(c.bd, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx()) }.padding(vertical = 10.dp)) {
                    Tx(t, Dm.t.s14, color = c.hl, modifier = Modifier.padding(bottom = 2.dp))
                    Tx(x.n, Dm.t.s18, color = c.tx, bold = true)
                    Tx("${toDMY(x.d)}, ${x.t}, ${x.p}", Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        JyCard(padding = PaddingValues(horizontal = 12.dp, vertical = 18.dp)) {
            Tx("${fmtScore(m.sc)} / 36", Dm.t.px(44f, 1.1f, 1f), color = c.hl, weight = FontWeight.Medium, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Tx("उत्तम मिलान", Dm.t.s14, color = c.mut, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(12.dp))
        JyCard(padding = PaddingValues(0.dp)) {
            JyData.KT.forEachIndexed { i, (k, mx, got) ->
                Row(Modifier.fillMaxWidth().background(if (i % 2 == 1) c.soft else Color.Transparent).heightIn(min = 38.dp).padding(start = 12.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Tx(k, Dm.t.s16, color = c.hl, modifier = Modifier.weight(1f))
                    Tx(fmtScore(got), Dm.t.s18, color = c.good)
                    Spacer(Modifier.width(8.dp))
                    Tx("/ ${fmtScore(mx)}", Dm.t.s16, color = c.hl, modifier = Modifier.widthIn(min = 32.dp))
                }
            }
        }
        Note("नमूना गणना · असली गणना इंजन से आएगी")
    }
}

// =================================================================== kprof (जन्म प्रोफ़ाइल)
@Composable
fun KprofPage(app: AppState) {
    val jy = app.jy
    val c = Dm.c
    JyPage {
        Spacer(Modifier.height(12.dp))
        JyCard(padding = PaddingValues(0.dp), radius = 20.dp) {
            jy.profs.forEachIndexed { i, p ->
                if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFFB2400F), Color(0xFF7A1208)))), contentAlignment = Alignment.Center) {
                        Tx(p.n.take(1), Dm.t.px(20f), color = Color.White, bold = true)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Tx(p.n, Dm.t.s18, color = c.tx, bold = true, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                            if (i == 0) Badge("मेरी", Color(0xFF1B7F45))
                            if (i == jy.sel) Badge("डिफ़ॉल्ट", c.hlb)
                        }
                        Tx("${p.g} · ${toDMY(p.d)} · ${p.t}\n${p.p}", Dm.t.s14.copy(lineHeight = Dm.t.s14.fontSize * 1.4f), color = c.mut)
                    }
                    Box(Modifier.clickable {
                        if (jy.profs.size < 2) app.toast("कम से कम एक कुंडली रखें") else { jy.deleteProf(i); app.toast("हटाया गया") }
                    }.testTag("kprof_del$i").padding(horizontal = 8.dp, vertical = 6.dp)) { Tx("हटाएँ", Dm.t.s14, color = c.danger, bold = true) }
                }
            }
        }
        Fab("+ नई कुंडली जोड़ें", "kprof_add") { birthSheet(app, "manage") {} }
        Note("डिफ़ॉल्ट कुंडली से AI ज्योतिषी की चैट अपने-आप शुरू होती है")
    }
}

@Composable
private fun Badge(t: String, bg: Color) {
    Box(Modifier.padding(start = 6.dp).clip(RoundedCornerShape(8.dp)).background(bg).padding(horizontal = 8.dp)) {
        Tx(t, Dm.t.s12, color = if (bg == Color(0xFF1B7F45)) Color.White else Dm.c.onHl, maxLines = 1)
    }
}

// ------------------------------------------------------------------ "नई कुंडली जोड़ें" dialog (prototype birth())
/** mode: "manage" (जन्म प्रोफ़ाइल) or "report" (report flow); [onSaved] gets the new profile. */
fun birthSheet(app: AppState, mode: String, onSaved: (Prof) -> Unit) {
    app.sheet = Sheet.Custom("birth", "नई कुंडली जोड़ें") { a -> BirthForm(a, mode, onSaved) }
}

@Composable
private fun BirthForm(app: AppState, mode: String, onSaved: (Prof) -> Unit) {
    val jy = app.jy
    val c = Dm.c
    var n by remember { mutableStateOf("") }
    var g by remember { mutableStateOf("पुरुष") }
    var d by remember { mutableStateOf("") }
    var t by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }
    var m by remember { mutableStateOf("अविवाहित") }
    var o by remember { mutableStateOf("नौकरी") }
    Tx("जन्म-विवरण भरें। यह आपकी प्रोफ़ाइल में सहेजा जाएगा।", Dm.t.s14, color = c.mut)
    Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.weight(1f)) { FieldLabel("नाम"); JyInput(n, { n = it }, "", "birth_name") }
        Column(Modifier.weight(1f)) { FieldLabel("लिंग"); JySelect(g, listOf("पुरुष", "महिला", "अन्य"), { g = it }, "birth_gender") }
    }
    Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.weight(1f)) { FieldLabel("जन्म तिथि"); DateInput(app, d, { d = it }, "birth_date", false) }
        Column(Modifier.weight(1f)) { FieldLabel("जन्म समय"); TimeInput(app, t, { t = it }, "birth_time", false) }
    }
    Column(Modifier.padding(top = 10.dp)) { FieldLabel("जन्म स्थान"); PlaceInput(app, p, { p = it }, "birth_place", false) }
    Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.weight(1f)) { FieldLabel("वैवाहिक स्थिति"); JySelect(m, JyData.MAR, { m = it }, "birth_marital") }
        Column(Modifier.weight(1f)) { FieldLabel("व्यवसाय"); JySelect(o, JyData.OCC, { o = it }, "birth_occ") }
    }
    Fab(if (mode == "report") "सहेजें और आगे बढ़ें" else "सहेजें", "birth_send") {
        if (parseDMY(d) == null || parseHM(t) == null) { app.toast("जन्म तिथि और समय भरें"); return@Fab }
        val pr = Prof(n.trim().ifEmpty { "मेरी कुंडली" }, g, toISO(d), t, p.trim(), m, o)
        jy.profs.add(pr); jy.sel = jy.profs.size - 1; jy.touch(pr); jy.saveProfs()
        app.sheet = null
        if (mode == "manage") app.toast("कुंडली सहेजी गई")
        onSaved(pr)
    }
    Box(Modifier.fillMaxWidth().padding(top = 8.dp).height(44.dp).clickable { app.sheet = null }.testTag("birth_cancel"), contentAlignment = Alignment.Center) {
        Tx("रद्द करें", Dm.t.s16, color = c.mut)
    }
}
