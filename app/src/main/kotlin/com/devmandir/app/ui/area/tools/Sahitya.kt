package com.devmandir.app.ui.area.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.Route
import com.devmandir.app.ui.components.Murti
import com.devmandir.app.ui.components.MurtiFace
import com.devmandir.app.ui.components.img
import androidx.compose.ui.draw.drawBehind
import com.devmandir.app.ui.components.KathaCover
import androidx.compose.foundation.layout.aspectRatio
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm

/** One sample item of भक्ति साहित्य (prototype SAH): title, kind, sub, deity key, page. */
internal class SahItem(val title: String, val kind: String, val sub: String, val deity: String, val page: String) {
    /** Argument for the lit page: "title|kind · sub". */
    val arg get() = "$title|$kind · $sub"
}

internal val SAH = listOf(
    SahItem("गणेश आरती", "आरती", "बुधवार", "गणेश", "lit"), SahItem("हनुमान आरती", "आरती", "मंगलवार", "हनुमान", "lit"),
    SahItem("शिव आरती", "आरती", "सोमवार", "शिव", "lit"), SahItem("लक्ष्मी आरती", "आरती", "शुक्रवार", "लक्ष्मी", "lit"),
    SahItem("सूर्य आरती", "आरती", "रविवार", "", "lit"), SahItem("दुर्गा आरती", "आरती", "नवरात्रि", "दुर्गा", "lit"),
    SahItem("हनुमान चालीसा", "चालीसा", "पद-दर-पद पाठ", "हनुमान", "path"), SahItem("शिव चालीसा", "चालीसा", "सोमवार", "शिव", "lit"),
    SahItem("दुर्गा चालीसा", "चालीसा", "नवरात्रि", "दुर्गा", "lit"),
    SahItem("श्री राम भजन", "भजन", "रामनवमी", "राम", "lit"), SahItem("श्री कृष्ण भजन", "भजन", "जन्माष्टमी", "कृष्ण", "lit"),
    SahItem("हनुमान भजन", "भजन", "मंगलवार", "हनुमान", "lit"),
    SahItem("महामृत्युंजय मंत्र", "मंत्र", "शिव", "शिव", "lit"), SahItem("आदित्य हृदय स्तोत्र", "मंत्र", "रविवार", "", "lit"),
    SahItem("शिव तांडव स्तोत्र", "मंत्र", "सोमवार", "शिव", "lit"), SahItem("विष्णु सहस्रनाम", "मंत्र", "गुरुवार", "विष्णु", "lit"),
    SahItem("सत्यनारायण व्रत कथा", "कथा", "पूर्णिमा", "विष्णु", "lit"), SahItem("एकादशी कथा", "कथा", "एकादशी", "विष्णु", "lit"),
    SahItem("प्रेरक कहानी", "कथा", "आज की कहानी", "", "lit"),
)

/** Sahitya filter state, kept while the reader is open (back returns to the same list). */
private object SahState {
    var filter by mutableStateOf(TS.all)
    var deity by mutableStateOf("")
    var query by mutableStateOf("")
    var applied: Route? = null
}

private fun matches(text: String, q: String): Boolean {
    val t = text.lowercase()
    return q.lowercase().split(' ').filter { it.isNotBlank() }.all { t.contains(it) }
}

/**
 * साहित्य (prototype #v-sahitya). Route arg = a filter pill to start with ("भजन", "मंत्र", "कथा" ...),
 * as the home rows open it; no arg = सभी.
 */
@Composable
fun SahityaScreen(app: AppState, route: Route) {
    val c = Dm.c
    if (SahState.applied !== route) {
        SahState.applied = route
        SahState.filter = route.arg?.takeIf { it in TS.filters } ?: TS.all
        SahState.deity = ""
        SahState.query = ""
    }
    val q = SahState.query.trim()
    val list = SAH.filter {
        if (q.isNotEmpty()) matches(it.title + " " + it.kind + " " + it.deity, q)
        else (SahState.filter == TS.all || it.kind == SahState.filter) && (SahState.deity.isEmpty() || it.deity == SahState.deity)
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
        Column(Modifier.padding(horizontal = Dm.s.page)) {
            SearchBox(SahState.query, { SahState.query = it }, TS.sSearch, "sahitya_search", Modifier.padding(top = 10.dp, start = 6.dp, end = 6.dp),
                height = 48.dp, radius = 14.dp)
            if (q.isNotEmpty()) SearchResultLine(list.size, q)
            if (q.isEmpty()) H2l(TS.byDeity)
            val tiles = TS.deities.filter { q.isEmpty() || matches(it.first, q) }
            Column(Modifier.padding(top = if (q.isEmpty()) 0.dp else 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                tiles.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { (name, letter) ->
                            val key = name.split(' ')[0]
                            val on = if (q.isNotEmpty()) true else SahState.deity == key
                            DeityTile(name, letter, on, Modifier.weight(1f).testTag("sahitya_dev_${TS.deities.indexOfFirst { it.first == name }}")) {
                                SahState.query = ""
                                SahState.deity = if (SahState.deity == key) "" else key
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        if (q.isEmpty()) {
            PillRow(TS.filters, TS.filters.indexOf(SahState.filter), { SahState.filter = TS.filters[it] }, "sahitya_f",
                Modifier.padding(top = 8.dp))
        }
        Column(Modifier.padding(horizontal = Dm.s.page)) {
            list.forEach { SahRow(it, Modifier.testTag("sahitya_item_${SAH.indexOf(it)}")) { app.open(it.page, if (it.page == "lit") it.arg else it.title) } }
            if (list.isEmpty()) ToolNote(TS.nothing)
            ToolNote(TS.sNote)
        }
    }
}

@Composable
private fun DeityTile(name: String, letter: String, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(18.dp)
    val fill = if (on) (if (c.dark) c.peach else Color(0xFFFFF0DC)) else if (c.dark) Color(0xFF301D0F) else c.card
    Row(
        modifier.heightIn(min = 72.dp).let { if (!c.dark) it.softShadow(shape, 3.dp) else it }.clip(shape).background(fill)
            .border(if (on) 1.5.dp else 1.dp, if (on) c.hl else if (c.dark) Color(0xFF624424) else Color(0xFFE6D5B2), shape)
            .clickable(onClick = onClick).padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!MurtiFace(name, 48.dp, ring = if (on) c.hl else c.bd)) Letter(letter)
        Spacer(Modifier.width(10.dp))
        Tx(name, Dm.t.s18, color = c.hl, bold = true, maxLines = 1)
    }
}

@Composable
private fun SahRow(it: SahItem, modifier: Modifier, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier.padding(top = 8.dp).fillMaxWidth().heightIn(min = 68.dp).let { m -> if (!c.dark) m.softShadow(shape, 3.dp) else m }
            .clip(shape).background(if (c.dark) Color(0xFF301D0F) else c.card)
            .border(1.dp, if (c.dark) Color(0xFF624424) else Color(0xFFE6D5B2), shape).clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val cover = KathaCover.of(it.title)?.let { n -> img(n) }
        if (cover != null) androidx.compose.foundation.Image(cover, null, Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
            .border(1.dp, c.bd, RoundedCornerShape(12.dp)), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        else if (!MurtiFace(it.deity, 48.dp)) Letter(it.title.take(1))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Tx(it.title, Dm.t.s18, color = c.tx, bold = true, maxLines = 1)
            Tx("${it.kind} · ${it.sub}", Dm.t.s14, color = c.mut, maxLines = 1)
        }
        DmIcon(Ic.Fwd, tint = c.mut, size = 20.dp)
    }
}

/* ---------------- पाठ reader (prototype #v-lit) ---------------- */

/** Reading size of the reader, 0.8 .. 1.6 (prototype --lz). */
private object LitZoom { var z by mutableStateOf(1f) }

/** Sample verses by kind (prototype gen()): each item = optional bold heading + lines. */
private fun litVerses(kind: String, deity: String): List<Pair<String?, String>> {
    val d = deity.ifEmpty { "भगवान" }
    return when (kind) {
        "आरती" -> listOf(
            null to "जय $d देवा, जय $d देवा।\nभक्तजनों के संकट, पल में दूर करें॥",
            null to "सुख संपत्ति घर आवे, कष्ट मिटे तन का।\nनित सेवा से पाऊँ, आशीष चरणन का॥",
            null to "दीन दुखी जन की तुम, करते रखवाली।\nशरण तुम्हारी आया, झोली भर डाली॥",
            null to "आरती करे जो प्रेम से, सुख वैभव पावे।\nकहत भक्त हरि दासा, चरणों में आवे॥",
        )
        "चालीसा" -> listOf(
            "॥ दोहा ॥" to "श्रद्धा से सिर नाइ के, करूँ $d ध्यान।\nबुद्धि बल विद्या मिले, दीजै यह वरदान॥",
            "॥ चौपाई ॥" to "जय $d कृपा के सागर।\nतिहुँ लोक उजागर॥",
            null to "संकट हरें सदा सुखदाई।\nभक्तन के तुम सदा सहाई॥",
            null to "नाम जपत सब दुख मिट जाहीं।\nचरण शरण जो जन आहीं॥",
        )
        "भजन" -> listOf(
            null to "मेरे मन में बसे $d,\nहर साँस में तेरा नाम है।",
            null to "जपूँ मैं तेरा नाम निरंतर,\nतुझमें ही मेरा धाम है॥",
            null to "तेरी शरण जो आ गया,\nउसका बन गया हर काम है।",
            null to "बोलो जय जय $d,\nतुझको कोटि प्रणाम है॥",
        )
        "मंत्र" -> listOf(
            "॥ मंत्र ॥" to "ॐ $d नमः॥",
            "॥ अर्थ ॥" to "मैं $d को प्रणाम करता हूँ। वे मेरे मन को शांति और बल दें।",
            "॥ जाप की विधि ॥" to "शांत स्थान पर बैठकर 108 बार जाप करें।",
        )
        else -> listOf(
            null to "एक समय की बात है, एक गाँव में एक भक्त रहता था जो रोज़ $d का स्मरण करता था।",
            null to "एक दिन कठिनाई आई, पर उसने श्रद्धा नहीं छोड़ी और नियम से पूजा करता रहा।",
            null to "अंत में उसकी भक्ति सफल हुई और घर में सुख-शांति लौट आई। जो इस कथा को श्रद्धा से सुनता है, उसकी मनोकामना पूर्ण होती है।",
        )
    }
}

/** पाठ (prototype #v-lit). Route arg = "title|kind · sub" (e.g. "सूर्य आरती|आरती · रविवार"). */
@Composable
fun LitScreen(app: AppState, route: Route) {
    val c = Dm.c
    val parts = (route.arg ?: "सूर्य आरती|आरती · रविवार").split('|')
    val title = parts[0]
    val sub = parts.getOrElse(1) { SAH.firstOrNull { it.title == title }?.let { "${it.kind} · ${it.sub}" } ?: "" }
    val item = SAH.firstOrNull { it.title == title }
    val kind = item?.kind ?: sub.split('·')[0].trim()
    val deity = item?.deity ?: ""
    val z = remember { LitZoom.z = app.prefs.get("tools_lit_zoom")?.toFloatOrNull() ?: 1f; 0 }.let { LitZoom.z }
    PlayerPage(app) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = Dm.s.page, end = Dm.s.page, bottom = 110.dp)) {
            LitHead(title, sub, if (KathaCover.of(title) != null) "" else deity, KathaCover.of(title))
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Fab(TS.listen, "lit_listen", Modifier.weight(1f), icon = Ic.Play, radius = 26.dp) {
                    val same = SAH.filter { it.kind == kind && it.page == "lit" }
                    val q = same.map { PlayItem(it.title, "${it.kind} · ${it.sub}", 60) }.ifEmpty { listOf(PlayItem(title, sub, 60)) }
                    Player.start(q, same.indexOfFirst { it.title == title }.coerceAtLeast(0))
                }
                Fab(TS.share, "lit_share", Modifier.weight(1f), icon = Ic.Share, fill = Color(0xFF1D8047), radius = 26.dp) { app.toast(TS.waShare) }
            }
            // reading body
            val shape = RoundedCornerShape(20.dp)
            Column(
                Modifier.padding(top = 12.dp).fillMaxWidth().let { if (!c.dark) it.softShadow(shape, 3.dp) else it }.clip(shape)
                    .background(c.card).border(1.dp, c.bd, shape).padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ZoomBtn(TS.zoomOut, "lit_zoom_out") { LitZoom.z = (LitZoom.z - 0.15f).coerceIn(0.8f, 1.6f); app.prefs.put("tools_lit_zoom", LitZoom.z.toString()) }
                    ZoomBtn(TS.zoomIn, "lit_zoom_in") { LitZoom.z = (LitZoom.z + 0.15f).coerceIn(0.8f, 1.6f); app.prefs.put("tools_lit_zoom", LitZoom.z.toString()) }
                }
                Spacer(Modifier.height(10.dp))
                litVerses(kind, deity).forEachIndexed { i, (head, text) ->
                    VerseCard(i + 1, head, text, z)
                }
                Tx(TS.litNote2, Dm.t.s14.copy(lineHeight = Dm.t.size(14) * 1.8f), color = c.mut, align = TextAlign.Center)
            }
            // how to read
            Column(
                Modifier.padding(top = 12.dp).fillMaxWidth().let { if (!c.dark) it.softShadow(shape, 3.dp) else it }.clip(shape)
                    .background(c.card).border(1.dp, c.bd, shape).padding(16.dp),
            ) {
                Tx(TS.howTitle, Dm.t.s18, color = c.hl, bold = true)
                Spacer(Modifier.height(4.dp))
                HowRow(Ic.Lamp, TS.how1)
                HowRow(Ic.Time, TS.how2)
            }
            ToolNote(TS.litNote)
        }
    }
}

@Composable
private fun LitHead(title: String, sub: String, deity: String = "", katha: String? = null) {
    val murti = Murti.of(deity)?.let { img(it) }
    val cover = katha?.let { img(it) }
    // a katha: Ami's square cover across the top of the header, the title under it
    if (cover != null) Column(Modifier.padding(top = 14.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF4B160A), Color(0xFF7D2A12), Color(0xFFB7410E)))).testTag("lit_katha_cover"),
        horizontalAlignment = Alignment.CenterHorizontally) {
        androidx.compose.foundation.Image(cover, title, Modifier.fillMaxWidth().aspectRatio(1.25f),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        Tx(title, Dm.t.s24, color = Dm.c.gold.let { if (Dm.c.dark) it else Color(0xFFF2AA0C) }, bold = true, align = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp, start = 16.dp, end = 16.dp))
        Tx(sub, Dm.t.s14, color = Color(0xFFFFF1D6), align = TextAlign.Center, maxLines = 1, modifier = Modifier.padding(bottom = 16.dp))
    } else Column(
        Modifier.padding(top = 14.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF4B160A), Color(0xFF7D2A12), Color(0xFFB7410E))))
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Ami's murti as the cover (PaintApp.zip), on a soft glow
        if (murti != null) Box(Modifier.size(150.dp, 170.dp).drawBehind {
            drawCircle(Brush.radialGradient(listOf(Color(0x66FFD27A), Color.Transparent), center, size.width * .55f), size.width * .55f)
        }.testTag("lit_murti"), contentAlignment = Alignment.BottomCenter) {
            androidx.compose.foundation.Image(murti, deity, Modifier.size(119.dp, 170.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
        }
        Tx(title, Dm.t.s24, color = Dm.c.gold.let { if (Dm.c.dark) it else Color(0xFFF2AA0C) }, bold = true, align = TextAlign.Center)
        Tx(sub, Dm.t.s14, color = Color(0xFFFFF1D6), align = TextAlign.Center, maxLines = 1)
    }
}

@Composable
private fun ZoomBtn(text: String, tag: String, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(17.dp)
    Box(
        Modifier.height(34.dp).clip(shape).background(c.soft.let { if (c.dark) c.pill else Color(0xFFFCEFD9) }).border(1.dp, c.bd, shape)
            .testTag(tag).clickable(onClick = onClick).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) { Tx(text, Dm.t.s16, color = c.hl, bold = true, maxLines = 1) }
}

@Composable
private fun VerseCard(n: Int, head: String?, text: String, z: Float) {
    val c = Dm.c
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier.padding(bottom = 16.dp).fillMaxWidth().clip(shape).background(c.card).border(1.5.dp, c.bd, shape)
            .padding(horizontal = 14.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(26.dp).clip(CircleShape).background(c.hlb), contentAlignment = Alignment.Center) {
            Tx("$n", Dm.t.px(13f, 1.2f, 1f), color = c.onHl, bold = true, maxLines = 1)
        }
        Spacer(Modifier.height(6.dp))
        val size = Dm.t.size(20) * z
        if (head != null) Tx(head, Dm.t.s18.copy(fontSize = Dm.t.size(18) * z, lineHeight = size * 1.9f), color = c.hl, weight = FontWeight.ExtraBold, align = TextAlign.Center)
        Tx(text, Dm.t.s20.copy(fontSize = size, lineHeight = size * 1.9f), color = c.tx, align = TextAlign.Center)
    }
}

@Composable
private fun HowRow(icon: Ic, text: String) {
    val c = Dm.c
    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(c.pill), contentAlignment = Alignment.Center) {
            DmIcon(icon, tint = c.hl, size = 22.dp)
        }
        Spacer(Modifier.width(12.dp))
        Tx(text, Dm.t.s16.copy(lineHeight = Dm.t.size(16) * 1.5f), color = c.tx, modifier = Modifier.weight(1f))
    }
}

/* ---------------- हनुमान चालीसा (prototype #v-path) ---------------- */

/** Read verses, saved in prefs "tools_path_read" (comma list of indexes). */
private object PathState { var read by mutableStateOf<Set<Int>?>(null) }

@Composable
fun PathScreen(app: AppState, route: Route) {
    val c = Dm.c
    val read = PathState.read ?: (app.prefs.get("tools_path_read")?.split(',')?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet())
        .also { PathState.read = it }
    val title = route.arg ?: TS.path
    PlayerPage(app) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = Dm.s.page, end = Dm.s.page, bottom = 110.dp)) {
            // progress card
            Column(Modifier.padding(top = 14.dp).fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(c.soft).padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Tx(TS.todayStart, Dm.t.s14, color = c.mut, maxLines = 1)
                        Tx(TS.versesRead(read.size, TS.verses.size), Dm.t.s20, color = c.hl, bold = true, maxLines = 1, modifier = Modifier.testTag("path_progress"))
                    }
                    val bs = RoundedCornerShape(22.dp)
                    Row(
                        Modifier.height(42.dp).let { if (!c.dark) it.softShadow(bs, 2.dp) else it }.clip(bs).background(c.hlb)
                            .testTag("path_listen").clickable { Player.start(listOf(PlayItem(title, TS.pathAudioSub, 60)), 0) }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DmIcon(Ic.Play, tint = c.onHl, size = 16.dp)
                        Spacer(Modifier.width(6.dp))
                        Tx(TS.listen, Dm.t.s16, color = c.onHl, bold = true, maxLines = 1)
                    }
                }
                Box(Modifier.padding(top = 10.dp).fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(c.pill)) {
                    Box(Modifier.fillMaxWidth(read.size / TS.verses.size.toFloat()).height(8.dp).clip(RoundedCornerShape(4.dp)).background(c.hlb))
                }
            }
            Tx(TS.pathHint, Dm.t.s14.copy(lineHeight = Dm.t.size(14) * 1.5f), color = c.mut, modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 10.dp, bottom = 4.dp))
            TS.verses.forEachIndexed { i, v ->
                val done = i in read
                val shape = RoundedCornerShape(20.dp)
                val green = if (c.dark) Color(0xFF5CBB74) else c.green
                Column(
                    Modifier.padding(top = 10.dp).fillMaxWidth().clip(shape).background(if (done) c.soft else c.card)
                        .border(if (done) 1.5.dp else 1.dp, if (done) green else c.bd, shape).testTag("path_verse_$i")
                        .clickable {
                            val n = if (done) read - i else read + i
                            PathState.read = n
                            app.prefs.put("tools_path_read", n.sorted().joinToString(","))
                        }.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(26.dp).clip(CircleShape).border(2.dp, if (done) green else c.bd, CircleShape), contentAlignment = Alignment.Center) {
                            if (done) DmIcon(Ic.Ok, tint = green, size = 16.dp, stroke = 2.6f)
                        }
                        Spacer(Modifier.width(8.dp))
                        Tx(TS.verseHead(i, v), Dm.t.s14, color = c.mut, maxLines = 1)
                    }
                    Spacer(Modifier.height(6.dp))
                    Tx(TS.versePlaceholder, Dm.t.s16, color = c.tx, align = TextAlign.Center)
                }
            }
            ToolNote(TS.pathNote)
        }
    }
}

