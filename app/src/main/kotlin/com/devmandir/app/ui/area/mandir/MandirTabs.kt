package com.devmandir.app.ui.area.mandir

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Seg
import com.devmandir.app.ui.components.SwipeBox
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.Hon
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm

/*
 * मंदिर दर्शन (prototype v-mandir): लाइव दर्शन / वर्चुअल मंदिर / निर्देशिका. On Android the मंदिर tab is the
 * owner's virtual mandir; this screen is the desktop fallback and the "mandirdir" page.
 */

object MdT {
    val seg = listOf("लाइव दर्शन", "वर्चुअल मंदिर", "निर्देशिका")
    const val liveBn = "लाइव दर्शन"
    const val liveSub = "मंदिरों के आधिकारिक प्रसारण"
    const val nextAarti = "अगली आरती: "
    const val tomorrow = "कल: "
    const val aartiChip = "आरती का समय"
    const val liveNone = "जिन मंदिरों का आधिकारिक लाइव प्रसारण है, वे यहाँ दिखेंगे।"
    const val liveNote = "प्रसारण मंदिरों के आधिकारिक चैनल से"
    const val virtBn = "वर्चुअल मंदिर"
    const val virtSub = "घर बैठे आरती, फूल, शंख और दीप"
    const val openOwn = "अपना मंदिर खोलें"
    const val openOwnSub = "देवता चुनें और पूजा करें"
    const val search = "मंदिर, शहर, राज्य या देवता खोजें"
    val modes = listOf("near" to "मेरे पास", "dev" to "देवता", "cir" to "सर्किट", "st" to "राज्य", "sv" to "सहेजे हुए")
    const val yourCity = "आपका शहर: "
    const val noCity = "चुना नहीं"
    const val change = "बदलें"
    val circuits = listOf("ज्योतिर्लिंग", "चार धाम", "छोटा चार धाम", "शक्तिपीठ", "सप्त पुरी", "अष्टविनायक", "पंच केदार", "दिव्य देशम", "पंचभूत स्थल")
    const val loading = "मंदिरों की सूची अभी जुड़ रही है।"
    const val all = "सभी"
    const val temples = " मंदिर"
    const val nearFar = " · पास से दूर"
    const val noneSaved = "अभी कोई मंदिर सहेजा नहीं। किसी मंदिर के बगल का निशान दबाएँ।"
    const val none = "कुछ नहीं मिला"
    const val suggest = "कोई मंदिर छूटा है? सुझाएँ"
    const val suggestToast = "मंदिर सुझाव भेजना: जल्द उपलब्ध"
    const val dirNote = "हर मंदिर के पेज पर जानकारी के स्रोत और अंतिम जाँच की तारीख़ दी है"
}

@Composable
fun MandirScreen(app: AppState, arg: String? = null) {
    val s = app.tp
    // opened as the directory: start on its segment once; the user can still switch segments
    androidx.compose.runtime.LaunchedEffect(arg) { if (arg == "dir") s.seg = 2 }
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.padding(start = 12.dp, end = 12.dp, top = 14.dp).testTag("mandir_seg")) {
            Seg(MdT.seg, s.seg, { s.seg = it })
        }
        // swipe moves through the segments (and, in the directory, through its filters)
        val count = 2 + MdT.modes.size
        val pos = if (s.seg < 2) s.seg else 2 + MdT.modes.indexOfFirst { it.first == s.dm }.coerceAtLeast(0)
        SwipeBox(pos, count, { p -> if (p < 2) s.seg = p else { s.seg = 2; s.dm = MdT.modes[p - 2].first; s.dv = "" } },
            Modifier.weight(1f).fillMaxWidth()) {
            MPage(pad = PaddingValues(start = 12.dp, end = 12.dp, top = 0.dp, bottom = 24.dp), tag = "mandir_scroll") {
                when (s.seg) {
                    0 -> LivePanel(app)
                    1 -> VirtPanel(app)
                    else -> DirPanel(app)
                }
            }
        }
    }
}

/** Section with a coloured banner (prototype .sec2 .bn). */
@Composable
private fun Sec2(title: String, sub: String, color: Color, content: @Composable ColumnScope.() -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(24.dp)
    Column(Modifier.fillMaxWidth().padding(top = 14.dp).softShadow(shape, 3.dp).clip(shape).background(c.card).border(1.dp, c.bd, shape)
        .padding(bottom = 14.dp)) {
        Box(Modifier.fillMaxWidth().height(48.dp).background(color), contentAlignment = Alignment.Center) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Tx("✦", Dm.t.s14, color = Color(0xFFFFE9A8)); Spacer(Modifier.width(10.dp))
                Tx(title, Dm.t.s20, color = Color.White, bold = true)
                Spacer(Modifier.width(10.dp)); Tx("✦", Dm.t.s14, color = Color(0xFFFFE9A8))
            }
        }
        Tx(sub, Dm.t.s16, color = c.hl, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 4.dp))
        content()
    }
}

/** Soft row (prototype .lv / .nr / .li). */
@Composable
private fun SoftRow(tag: String, radius: Int = 26, card: Boolean = false, onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    val shape = RoundedCornerShape(radius.dp)
    Row(Modifier.fillMaxWidth().heightIn(min = 68.dp).testTag(tag)
        .let { if (card) it.softShadow(shape, 2.dp).clip(shape).background(Dm.c.card).border(1.dp, Dm.c.bd, shape) else it.clip(shape).background(Dm.c.soft) }
        .clickable(onClick = onClick).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) { content() }
}

@Composable
private fun LivePanel(app: AppState) {
    val c = Dm.c
    val live = MandirDir.liveList(app)
    rememberTicker(30_000L)
    val now = app.nowMinutes()
    Sec2(MdT.liveBn, MdT.liveSub, if (c.dark) Color(0xFF9A3C10) else Color(0xFFC0400A)) {
        if (live.isEmpty()) Tx(MdT.liveNone, Dm.t.s16, color = c.mut, align = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(14.dp).testTag("mandir_live_none"))
        live.forEachIndexed { i, m ->
            Box(Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp)) {
                SoftRow("mandir_live_$i", onClick = { app.open("live", m.id) }) {
                    val photo = MandirDir.pic(m, m.n)?.let { com.devmandir.app.ui.components.img(it) }
                    if (photo != null) androidx.compose.foundation.Image(photo, contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)))
                    else Ico(Ic.Mandir, size = 44.dp, bg = c.card)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Tx(m.n, Dm.t.s18, color = c.hl, bold = true, maxLines = 1)
                        Tx(liveLine(m, now), Dm.t.s14, color = c.tx, maxLines = 1)
                    }
                    if (MandirDir.aartiNow(m, now) != null) { Chp(MdT.aartiChip, bg = Color(0xFFD62F2F), fg = Color.White); Spacer(Modifier.width(6.dp)) }
                    DmIcon(Ic.Fwd, tint = c.mut, size = 20.dp)
                }
            }
        }
    }
    MNote(MdT.liveNote)
}

/** "अगली आरती: संध्या आरती 18:30", "कल: मंगला आरती 03:00", or the city when the temple's aarti times aren't known. */
internal fun liveLine(m: com.devmandir.app.panchang.Mandir, now: Int): String {
    MandirDir.aartiNow(m, now)?.let { return it.name + " · " + MandirDir.hm(it.time) }
    val (a, tom) = MandirDir.nextAarti(m, now) ?: return listOf(m.city, if (m.dev == "अन्य") "" else Hon.deity(m.dev)).filter { it.isNotEmpty() }.joinToString(" · ")
    return (if (tom) MdT.tomorrow else MdT.nextAarti) + a.name + " " + MandirDir.hm(a.time)
}

@Composable
private fun VirtPanel(app: AppState) {
    val c = Dm.c
    Sec2(MdT.virtBn, MdT.virtSub, Color(0xFF66267C)) {
        Box(Modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp)) {
            SoftRow("mandir_open_vd", onClick = { if (PlatformPages.virtualMandir != null) app.goTab(com.devmandir.app.ui.Tab.Mandir) else app.open("vd") }) {
                Ico(Ic.Mandir, size = 44.dp, bg = c.card)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Tx(MdT.openOwn, Dm.t.s18, color = c.hl, bold = true)
                    Tx(MdT.openOwnSub, Dm.t.s14, color = c.tx)
                }
                DmIcon(Ic.Fwd, tint = c.mut, size = 20.dp)
            }
        }
    }
}

@Composable
private fun DirPanel(app: AppState) {
    val s = app.tp
    val c = Dm.c
    val all = app.mandirs
    Spacer(Modifier.height(14.dp))
    SearchBox(s.q, { s.q = it }, MdT.search, "mandir_search")
    Spacer(Modifier.height(10.dp))
    ChipRow(start = 0.dp) {
        MdT.modes.forEach { (id, label) -> MChip(label, s.dm == id, "mandir_mode_$id", { s.dm = id; s.dv = "" }) }
    }
    // control row
    when (s.dm) {
        "near" -> Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            DmIcon(Ic.Pin, tint = c.hl, size = 22.dp)
            Spacer(Modifier.width(8.dp))
            Tx(MdT.yourCity + (app.city?.nameHi ?: MdT.noCity), Dm.t.s16, color = c.tx, modifier = Modifier.weight(1f).testTag("mandir_city"))
            Tx(MdT.change, Dm.t.s16, color = c.hl, bold = true,
                modifier = Modifier.testTag("mandir_city_change").clickable { app.push(com.devmandir.app.ui.Route.CityPicker) }.padding(4.dp))
        }
        "dev", "st" -> {
            val vals = if (s.dm == "dev") (TpData.DEVS + all.map { it.dev }).distinct().filter { d -> all.any { it.dev == d } }
                else all.map { it.st }.filter { it.isNotEmpty() }.distinct().sorted()
            Spacer(Modifier.height(10.dp))
            ChipRow(start = 0.dp) {
                (listOf("") + vals).forEachIndexed { k, v ->
                    MChip(v.ifEmpty { MdT.all }.let { Hon.deity(it) }, s.dv == v, "mandir_f_$k", { s.dv = v }, height = 38.dp, padH = 14.dp)
                }
            }
        }
        "cir" -> MdT.circuits.map { it to all.count { t -> it in t.cir } }.filter { it.second > 0 }.forEachIndexed { k, (cr, n) ->
            val sel = s.dv == cr
            Row(Modifier.fillMaxWidth().padding(top = 12.dp).testTag("mandir_cir_$k").clip(RoundedCornerShape(22.dp)).background(c.peach)
                .let { if (sel) it.border(2.dp, c.hl, RoundedCornerShape(22.dp)) else it }
                .clickable { s.dv = if (sel) "" else cr }.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Ico(Ic.Flag, size = 44.dp, bg = c.card)
                Spacer(Modifier.width(12.dp))
                Tx(cr, Dm.t.s18, color = c.tx, bold = true, modifier = Modifier.weight(1f))
                Tx(n.toString() + MdT.temples, Dm.t.s16, color = c.hl, bold = true)
            }
        }
    }
    val q = s.q.trim()
    val rows0 = all.filter { t ->
        when {
            s.dm == "dev" && s.dv.isNotEmpty() && t.dev != s.dv -> false
            s.dm == "st" && s.dv.isNotEmpty() && t.st != s.dv -> false
            s.dm == "cir" && s.dv.isNotEmpty() && s.dv !in t.cir -> false
            s.dm == "sv" && t.n !in s.sv -> false
            q.isNotEmpty() && !Smatch.match(t.n + " " + t.en + " " + t.city + " " + t.st + " " + t.dev + " " + t.deity, q) -> false
            else -> true
        }
    }
    val dist = rows0.associateWith { MandirDir.kmFromCity(app, it) }
    val rows = if (s.dm == "near") rows0.sortedBy { dist[it] ?: Int.MAX_VALUE } else rows0.sortedBy { it.n }
    Tx(rows.size.toString() + MdT.temples + (if (s.dm == "near" && app.city != null) MdT.nearFar else ""), Dm.t.s14, color = c.mut,
        modifier = Modifier.padding(start = 4.dp, top = 10.dp, bottom = 2.dp).heightIn(min = 30.dp).testTag("mandir_count"))
    if (rows.isEmpty()) MNote(when {
        all.isEmpty() -> MdT.loading
        s.dm == "sv" -> MdT.noneSaved
        else -> MdT.none
    }, Modifier.padding(top = 8.dp))
    rows.forEach { t ->
        val k = all.indexOf(t)
        Box(Modifier.padding(top = 8.dp)) {
            SoftRow("mandir_row_$k", radius = 22, card = true, onClick = { app.open("profile", t.id) }) {
                val photo = MandirDir.pic(t, t.n)?.let { com.devmandir.app.ui.components.img(it) }
                if (photo != null) androidx.compose.foundation.Image(photo, contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.size(44.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)))
                else Ico(Ic.Mandir, size = 44.dp, bg = c.soft, tint = c.tx)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Tx(t.n, Dm.t.s18, color = c.tx, bold = true, maxLines = 1)
                    Tx(listOf(t.city, t.st).filter { it.isNotEmpty() }.joinToString(", ") + (if (t.dev == "अन्य") "" else " · " + Hon.deity(t.dev)), Dm.t.s14, color = c.mut, maxLines = 1)
                }
                if (s.dm == "near") dist[t]?.let { Tx(MandirDir.kmText(it), Dm.t.s14, color = c.hl, bold = true) }
            }
        }
    }
    MBtn2(MdT.suggest, "mandir_suggest", Modifier.fillMaxWidth().padding(top = 14.dp), icon = Ic.Plus) { app.toast(MdT.suggestToast) }
    MNote(MdT.dirNote)
}
