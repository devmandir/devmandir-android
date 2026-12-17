package com.devmandir.app.ui.area.jyotish

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.Pages
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.Tab
import com.devmandir.app.ui.area.jyotish.astro.Astro
import com.devmandir.app.ui.area.jyotish.astro.Kundli
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Note
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm
import kotlinx.coroutines.delay
import java.time.LocalDate

internal fun registerPanditPages() {
    Pages.add("pandit", "भविष्य देखें", tab = Tab.Chat, back = true) { app, _ -> PanditPage(app) }
    Pages.add("fq", "भविष्य देखें", back = true) { app, _ -> FqPage(app) }
    Pages.add("fp", "कुंडली चुनें", back = true) { app, _ -> FpPage(app) }
    Pages.add("fc", "पुष्टि", back = true) { app, _ -> FcPage(app) }
    Pages.add("fw", "दिव्य गणना", back = true) { app, _ -> FwPage(app) }
    Pages.add("fr", "भविष्य संकेत", back = true) { app, _ -> FrPage(app) }
}

private val PC = listOf("नौकरी" to Ic.Flag, "विवाह" to Ic.Flower, "धन" to Ic.Star, "स्वास्थ्य" to Ic.Plus, "शिक्षा" to Ic.Book, "संतान" to Ic.Lamp)
private val PC_ART = mapOf("नौकरी" to "menu/p_naukri.webp", "विवाह" to "menu/p_vivah.webp", "धन" to "menu/p_dhan.webp",
    "स्वास्थ्य" to "menu/p_swasthya.webp", "शिक्षा" to "menu/p_shiksha.webp", "संतान" to "menu/p_santan.webp")
private val F_PAGES = setOf("fq", "fp", "fc", "fw", "fr")

/** Tile look of the prototype's .pcat / .pqc / .fqr (tile background, warm border, soft shadow). */
@Composable
private fun tileBg() = if (Dm.c.dark) Color(0xFF301D0F) else Dm.c.soft
@Composable
private fun tileBd() = if (Dm.c.dark) Color(0xFF624424) else Color(0xFFE6D5B2)

@Composable
private fun Pr0() {
    val c = Dm.c
    Box(Modifier.clip(RoundedCornerShape(12.dp)).background(if (c.dark) c.card else Color.White).border(1.5.dp, c.good, RoundedCornerShape(12.dp))
        .padding(horizontal = 11.dp, vertical = 1.dp)) {
        Tx("₹ 0", Dm.t.s16, color = c.good, bold = true, maxLines = 1)
    }
}

@Composable
private fun Steps(n: Int, label: String) {
    val c = Dm.c
    Tx("चरण $n / 3 · $label", Dm.t.s14, color = c.mut, modifier = Modifier.padding(start = 2.dp, top = 10.dp))
    Row(Modifier.padding(start = 2.dp, end = 2.dp, top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (i in 1..3) Box(Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(3.dp)).background(if (i <= n) c.hlb else c.pill))
    }
}

/** Radio row (.fqr). */
@Composable
private fun Fqr(on: Boolean, tag: String, modifier: Modifier = Modifier, square: Boolean = false, endPad: Int = 12, onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(16.dp)
    Row(modifier.fillMaxWidth().heightIn(min = 46.dp).let { if (!on && !c.dark) it.softShadow2(shape) else it }.clip(shape)
        .background(if (on) c.card else tileBg()).border(if (on) 1.5.dp else 1.dp, if (on) c.hl else tileBd(), shape)
        .clickable(onClick = onClick).testTag(tag).padding(start = 12.dp, end = endPad.dp, top = 7.dp, bottom = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(22.dp).clip(if (square) RoundedCornerShape(6.dp) else CircleShape).border(2.dp, if (on) c.hl else c.mut, if (square) RoundedCornerShape(6.dp) else CircleShape),
            contentAlignment = Alignment.Center) { if (on) Box(Modifier.size(10.dp).clip(CircleShape).background(c.hl)) }
        Spacer(Modifier.width(12.dp))
        content()
    }
}

@Composable
private fun Modifier.softShadow2(shape: RoundedCornerShape): Modifier = this.softShadow(shape, 3.dp)

// =================================================================== pandit
@Composable
fun PanditPage(app: AppState) {
    val jy = app.jy
    val c = Dm.c
    JyPage {
        Column(Modifier.padding(top = 12.dp).fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(c.soft, c.card))).border(1.dp, c.bd, RoundedCornerShape(24.dp))) {
            Column(Modifier.fillMaxWidth().aspectRatio(21f / 9f).background(c.pill).padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                DmIcon(Ic.Kundli, tint = c.hl, size = 34.dp)
                Spacer(Modifier.height(6.dp))
                Tx("इमेज की जगह · पंडित जी / कुंडली · 16:9", Dm.t.s14, color = c.mut, align = TextAlign.Center)
            }
            Column(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Tx("अपने मन का सवाल पूछिए", Dm.t.s20, color = c.hl, bold = true, align = TextAlign.Center)
                Tx("आपकी जन्म-कुंडली के आधार पर मार्गदर्शन, कुछ ही पल में", Dm.t.s14.copy(lineHeight = Dm.t.s14.fontSize * 1.5f), color = c.mut,
                    align = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                Fab("भविष्य देखें", "pandit_go", icon = Ic.Star, top = 10.dp) { app.open("fq") }
                Tx(com.devmandir.app.ui.components.rich("₹0" to com.devmandir.app.ui.components.bold(c.good), " सेवा शुल्क · आपकी जानकारी आपके फ़ोन में सुरक्षित" to null),
                    Dm.t.s14, color = c.mut, align = TextAlign.Center, modifier = Modifier.padding(top = 10.dp))
            }
        }
        H2L("किस बारे में पूछना है?")
        PC.chunked(3).forEach { row ->
            Row(Modifier.padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (cat, ic) ->
                    val shape = RoundedCornerShape(18.dp)
                    Column(Modifier.weight(1f).let { if (!c.dark) it.softShadow2(shape) else it }.clip(shape).background(tileBg()).border(1.dp, tileBd(), shape)
                        .clickable { jy.fc = cat; jy.fq = ""; jy.fown = false; app.open("fq") }.testTag("pandit_cat_${PC.indexOfFirst { it.first == cat }}").padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        // Ami's topic pictures (17 Dec icon set); the line icon stays as the fallback
                        val pic = PC_ART[cat]?.let { com.devmandir.app.ui.components.img(it) }
                        if (pic != null) androidx.compose.foundation.Image(pic, null, Modifier.size(48.dp))
                        else Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(c.card), contentAlignment = Alignment.Center) { DmIcon(ic, tint = c.hl, size = 22.dp) }
                        Spacer(Modifier.height(5.dp))
                        Tx(cat, Dm.t.s14, color = c.tx, weight = FontWeight.Medium, maxLines = 1)
                    }
                }
            }
        }
        H2L("लोग अक्सर पूछते हैं")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 6.dp).height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            JyData.PQ.forEachIndexed { i, (cat, q) ->
                val shape = RoundedCornerShape(20.dp)
                Column(Modifier.width(230.dp).fillMaxHeight().padding(vertical = 4.dp).let { if (!c.dark) it.softShadow2(shape) else it }.clip(shape).background(tileBg())
                    .border(1.dp, tileBd(), shape).clickable { jy.fc = cat; jy.fq = q; jy.fown = false; app.open("fp") }.testTag("pandit_pop$i")
                    .padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Tx(q, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.45f), color = c.tx, weight = FontWeight.Medium)
                    Spacer(Modifier.weight(1f).heightIn(min = 8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Tx(cat, Dm.t.s14, color = c.hl, bold = true, modifier = Modifier.weight(1f)); Pr0()
                    }
                }
            }
        }
        H2L("कैसे काम करता है")
        JyCard {
            listOf("सवाल चुनें" to "श्रेणी चुनें या अपना सवाल लिखें", "कुंडली चुनें" to "अपनी या परिवार की प्रोफ़ाइल", "संकेत पाएँ" to "सार, अनुकूल समय और परंपरागत सुझाव")
                .forEachIndexed { i, (b, s) ->
                    Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(32.dp).clip(CircleShape).background(c.hlb), contentAlignment = Alignment.Center) { Tx("${i + 1}", Dm.t.s16, color = c.onHl, bold = true) }
                        Spacer(Modifier.width(12.dp))
                        Column { Tx(b, Dm.t.s16, color = c.tx, bold = true); Tx(s, Dm.t.s14, color = c.mut) }
                    }
                }
        }
        if (jy.fhist.isNotEmpty()) {
            H2L("पिछले सवाल")
            jy.fhist.take(5).forEachIndexed { i, h ->
                LiRow(Ic.Kundli, h.q, "${h.pn} · ${h.dt}", "pandit_hist$i", Modifier.padding(top = 8.dp)) {
                    jy.fc = h.c; jy.fown = false; jy.fq = h.q
                    jy.fp = jy.fprofs.indexOfFirst { it.n == h.pn }.coerceAtLeast(0)
                    app.open("fr")
                }
            }
        }
        H2L("और भी देखें")
        LiRow(Ic.Wheel, "आज का राशिफल", "अपनी राशि चुनें", "pandit_rashi", hlTitle = true) { app.open("rashi") }
        LiRow(Ic.Kundli, "कुंडली मिलान", "विवाह के लिए गुण मिलान", "pandit_milan", Modifier.padding(top = 8.dp), hlTitle = true) { app.open("milan") }
        LiRow(Ic.Fest, "पूजा करवाएँ", "अपने घर पर", "pandit_puja", Modifier.padding(top = 8.dp), hlTitle = true, chip = "जल्द", onClick = null)
        Note("यह मार्गदर्शन है, निश्चित भविष्यवाणी नहीं")
    }
}

/** List row (.li / .nr): soft background, round icon, title + subtitle, arrow or chip. */
@Composable
private fun LiRow(icon: Ic, t: String, s: String, tag: String, modifier: Modifier = Modifier, hlTitle: Boolean = false, chip: String? = null, onClick: (() -> Unit)?) {
    val c = Dm.c
    Row(modifier.fillMaxWidth().heightIn(min = 58.dp).clip(RoundedCornerShape(22.dp)).background(c.soft)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }.testTag(tag).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        IcoCircle(icon, 42.dp, bg = c.card)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Tx(t, Dm.t.s18, color = if (hlTitle) c.hl else c.tx, bold = true, maxLines = 2)
            Tx(s, Dm.t.s14, color = if (hlTitle) c.tx else c.mut, maxLines = 1)
        }
        if (chip != null) Box(Modifier.clip(RoundedCornerShape(10.dp)).background(c.pill).padding(horizontal = 10.dp, vertical = 2.dp)) { Tx(chip, Dm.t.s14, color = c.hl, bold = true) }
        else DmIcon(Ic.Fwd, tint = c.mut, size = 20.dp)
    }
}

// =================================================================== fq
@Composable
fun FqPage(app: AppState) {
    val jy = app.jy
    val c = Dm.c
    JyPage {
        Steps(1, "सवाल")
        H2L("श्रेणी चुनें")
        val cats = JyData.FQ.keys.toList()
        PillsRow(cats, cats.indexOf(jy.fc), "fq_cat") { jy.fc = cats[it]; jy.fq = ""; jy.fown = false }
        H2L("अपना सवाल चुनें")
        JyData.FQ[jy.fc].orEmpty().forEachIndexed { i, q ->
            Fqr(!jy.fown && jy.fq == q, "fq_q$i", Modifier.padding(top = 6.dp), onClick = { jy.fown = false; jy.fq = q }) {
                Tx(q, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.45f), color = c.tx, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp)); Pr0()
            }
        }
        // या
        Row(Modifier.padding(top = 14.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(1.dp).background(c.bd)); Tx("या", Dm.t.s14, color = c.mut, modifier = Modifier.padding(horizontal = 12.dp)); Box(Modifier.weight(1f).height(1.dp).background(c.bd))
        }
        val open = jy.fown || jy.fownText.isNotBlank()
        val shape = RoundedCornerShape(20.dp)
        Column(Modifier.padding(top = 8.dp).fillMaxWidth().clip(shape).background(if (jy.fown) c.card else c.soft)
            .let { if (jy.fown) it.border(2.dp, c.hl, shape) else it.dashed(c.hl, 20.dp) }.padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 14.dp)) {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).background(tileBg()).border(1.dp, tileBd(), RoundedCornerShape(4.dp)).clickable { jy.fown = true; jy.fq = "" }.testTag("fq_own")
                .padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(c.card), contentAlignment = Alignment.Center) { DmIcon(Ic.Edit, tint = c.hl, size = 22.dp) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Tx("अपना सवाल खुद लिखें", Dm.t.s16, color = c.hl, bold = true)
                    Tx("ऊपर के सवालों में आपका सवाल न हो तो यहाँ टैप करके लिखें", Dm.t.s14.copy(lineHeight = Dm.t.s14.fontSize * 1.4f), color = c.mut)
                }
                Spacer(Modifier.width(8.dp)); Pr0()
            }
            if (open) JyArea(jy.fownText, { jy.fownText = it; jy.fown = it.isNotBlank() || jy.fown; if (it.isNotBlank()) jy.fq = "" },
                "जैसे: मेरे व्यापार में लाभ कब बढ़ेगा?", "fq_text", Modifier.padding(top = 10.dp))
        }
        Fab("आगे बढ़ें", "fq_next", enabled = jy.question().isNotEmpty()) { app.open("fp") }
    }
}

// =================================================================== fp
private fun prLine(x: FProf) = dispD(x.iso) + (if (x.nt) " · जन्म समय अज्ञात" else ", ${x.t}") + " · " + x.p

@Composable
fun FpPage(app: AppState) {
    val jy = app.jy
    val c = Dm.c
    if (jy.fp >= jy.fprofs.size) jy.fp = (jy.fprofs.size - 1).coerceAtLeast(0)
    JyPage {
        Steps(2, "कुंडली")
        H2L("किसकी कुंडली देखनी है?")
        if (jy.fprofs.isEmpty()) Note("अभी कोई प्रोफ़ाइल नहीं है। नीचे से नई जोड़ें।", Modifier.padding(top = 2.dp))
        jy.fprofs.forEachIndexed { i, x ->
            Box(Modifier.padding(top = 8.dp)) {
                Fqr(jy.fp == i, "fp_p$i", endPad = 104, onClick = { jy.fp = i }) {
                    Column(Modifier.weight(1f)) {
                        Tx(com.devmandir.app.ui.components.rich(x.n to androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold), " · ${x.r}" to null), Dm.t.s16, color = c.tx)
                        Tx(prLine(x), Dm.t.s14.copy(lineHeight = Dm.t.s14.fontSize * 1.4f), color = c.mut)
                    }
                }
                Row(Modifier.align(Alignment.CenterEnd).padding(end = 6.dp)) {
                    Box(Modifier.size(46.dp).clip(CircleShape).clickable { openFpForm(app, i) }.testTag("fp_edit$i"), contentAlignment = Alignment.Center) { DmIcon(Ic.Edit, tint = c.hl, size = 22.dp) }
                    Box(Modifier.size(46.dp).clip(CircleShape).clickable { fpDelAsk(app, i) }.testTag("fp_del$i"), contentAlignment = Alignment.Center) { DmIcon(Ic.Trash, tint = c.bad, size = 22.dp) }
                }
            }
        }
        if (jy.fpEdit == -2) Btn2("नई प्रोफ़ाइल जोड़ें", "fp_add", icon = Ic.Plus, top = 10.dp) { openFpForm(app, -1) }
        else FpForm(app)
        Fab("आगे बढ़ें", "fp_next", enabled = jy.fprofs.isNotEmpty()) { app.open("fc") }
    }
}

private fun openFpForm(app: AppState, i: Int) {
    val jy = app.jy
    jy.fpEdit = i
    jy.fpForm = if (i >= 0) jy.fprofs[i].let { it.copy(t = if (it.t == "—") "06:30" else it.t, p = if (it.p == "—") "" else it.p) }
                else FProf("", "स्वयं", "पुरुष", "1990-08-14", "06:30", "", false)
}

private fun fpDelAsk(app: AppState, i: Int) {
    val jy = app.jy
    val n = jy.fprofs.getOrNull(i)?.n ?: return
    app.sheet = Sheet.Custom("fp_del", "प्रोफ़ाइल हटाएँ?") { a ->
        val c = Dm.c
        Tx(com.devmandir.app.ui.components.rich(n to androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold), " की जानकारी इस फ़ोन से हट जाएगी।" to null), Dm.t.s16, color = c.tx)
        Row(Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Btn2("रहने दें", "fp_del_no", Modifier.weight(1f)) { a.sheet = null }
            Fab("हटाएँ", "fp_del_yes", Modifier.weight(1f), fill = c.danger, top = 0.dp) {
                a.jy.fprofs.removeAt(i); a.jy.saveFProfs(); a.sheet = null; a.toast("प्रोफ़ाइल हटा दी गई")
            }
        }
    }
}

@Composable
private fun FpForm(app: AppState) {
    val jy = app.jy
    val c = Dm.c
    val f = jy.fpForm
    var dTxt by remember(jy.fpEdit) { mutableStateOf(toDMY(f.iso)) }
    JyCard(Modifier.padding(top = 10.dp).testTag("fp_form"), padding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 16.dp)) {
        Tx(if (jy.fpEdit >= 0) "प्रोफ़ाइल बदलें" else "नई प्रोफ़ाइल", Dm.t.s18, color = c.hd, bold = true, modifier = Modifier.padding(top = 14.dp))
        Spacer(Modifier.height(12.dp)); FieldLabel("नाम")
        JyInput(f.n, { jy.fpForm = f.copy(n = it) }, "नाम", "fp_name")
        Spacer(Modifier.height(12.dp)); FieldLabel("संबंध")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("स्वयं", "परिवार", "मित्र").forEachIndexed { i, r -> Pill(r, f.r == r, "fp_rel$i") { jy.fpForm = f.copy(r = r) } } }
        Spacer(Modifier.height(12.dp)); FieldLabel("लिंग")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("पुरुष", "महिला").forEachIndexed { i, g -> Pill(g, f.g == g, "fp_g$i") { jy.fpForm = f.copy(g = g) } } }
        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f)) {
                FieldLabel("जन्म तिथि")
                DateInput(app, dTxt, { dTxt = it; parseDMY(it)?.let { d -> jy.fpForm = jy.fpForm.copy(iso = d.toString()) } }, "fp_date", false)
            }
            Column(Modifier.weight(1f).alpha(if (f.nt) 0f else 1f)) {
                FieldLabel("जन्म समय")
                if (!f.nt) TimeInput(app, f.t, { jy.fpForm = jy.fpForm.copy(t = it) }, "fp_time", false)
            }
        }
        Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Tx("जन्म समय पता नहीं", Dm.t.s16, color = c.tx, bold = true)
                Tx("समय के बिना लग्न की गणना कम सटीक होगी", Dm.t.s14.copy(lineHeight = Dm.t.s14.fontSize * 1.45f), color = c.mut, modifier = Modifier.padding(top = 2.dp))
            }
            Spacer(Modifier.width(12.dp))
            Switch(f.nt, "fp_notime") { jy.fpForm = f.copy(nt = !f.nt) }
        }
        Spacer(Modifier.height(12.dp)); FieldLabel("जन्म स्थान")
        JyInput(f.p, { jy.fpForm = f.copy(p = it) }, "शहर, राज्य", "fp_place")
        Fab("प्रोफ़ाइल सहेजें", "fp_save") {
            val x = jy.fpForm
            if (x.n.isBlank()) { app.toast("नाम लिखें"); return@Fab }
            val o = x.copy(n = x.n.trim(), t = if (x.nt) "—" else (parseHM(x.t)?.let { "%02d:%02d".format(it.first, it.second) } ?: "12:00"), p = x.p.trim().ifEmpty { "—" })
            if (jy.fpEdit >= 0) { jy.fprofs[jy.fpEdit] = o; jy.fp = jy.fpEdit } else { jy.fprofs.add(o); jy.fp = jy.fprofs.size - 1 }
            jy.saveFProfs(); jy.fpEdit = -2; app.toast("प्रोफ़ाइल सहेजी गई")
        }
        Btn2("रद्द करें", "fp_cancel", top = 8.dp) { jy.fpEdit = -2 }
    }
}

@Composable
fun Switch(on: Boolean, tag: String, onToggle: () -> Unit) {
    val c = Dm.c
    Box(Modifier.size(46.dp, 26.dp).clip(RoundedCornerShape(13.dp)).background(if (on) c.hlb else c.pill).border(1.dp, c.bd, RoundedCornerShape(13.dp))
        .clickable(onClick = onToggle).testTag(tag).padding(2.dp), contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart) {
        Box(Modifier.size(20.dp).clip(CircleShape).background(if (on) Color.White else c.mut))
    }
}

// =================================================================== fc
@Composable
fun FcPage(app: AppState) {
    val jy = app.jy
    val c = Dm.c
    val x = jy.fprofs.getOrNull(jy.fp)
    JyPage {
        Steps(3, "पुष्टि")
        JyCard(Modifier.padding(top = 12.dp)) {
            CtRow("आपका सवाल", "fc_editq") { app.open("fq") }
            Tx(jy.question(), Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.45f), color = c.tx, bold = true)
            Tx("श्रेणी: ${jy.fc}", Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 6.dp))
        }
        JyCard(Modifier.padding(top = 12.dp)) {
            CtRow("कुंडली", "fc_editp") { app.open("fp") }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IcoCircle(Ic.Kundli)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Tx(com.devmandir.app.ui.components.rich((x?.n ?: "—") to androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold), " (${x?.r ?: ""})" to null), Dm.t.s16, color = c.tx)
                    if (x != null) Tx(prLine(x), Dm.t.s14, color = c.mut)
                }
            }
        }
        JyCard(Modifier.padding(top = 12.dp)) {
            Tx("सेवा शुल्क", Dm.t.s18, color = c.hd, bold = true, modifier = Modifier.padding(bottom = 8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Tx("₹0", Dm.t.s24, color = c.good, bold = true); Spacer(Modifier.width(10.dp)); Tx("निःशुल्क", Dm.t.s16, color = c.mut, modifier = Modifier.padding(bottom = 3.dp))
            }
        }
        Fab("भविष्य संकेत प्राप्त करें", "fc_go", icon = Ic.Star) { app.open("fw") }
        Note("जवाब AI की सहायता से बनता है · यह मार्गदर्शन है, निश्चित भविष्यवाणी नहीं")
    }
}

@Composable
private fun CtRow(t: String, tag: String, onEdit: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Tx(t, Dm.t.s18, color = Dm.c.hd, bold = true, modifier = Modifier.weight(1f))
        Box(Modifier.clickable(onClick = onEdit).testTag(tag).padding(horizontal = 8.dp, vertical = 4.dp)) { Tx("बदलें", Dm.t.s14, color = Dm.c.hl, bold = true) }
    }
}

// =================================================================== fw
@Composable
fun FwPage(app: AppState) {
    val jy = app.jy
    val c = Dm.c
    var done by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        delay(500)
        for (i in JyData.FW.indices) { done = i + 1; if (i < JyData.FW.size - 1) delay(900) }
        delay(900 + 500)
        if (app.stack.lastOrNull()?.id == "fw") {
            val x = jy.fprofs.getOrNull(jy.fp) ?: jy.fprofs.firstOrNull()
            jy.fhist.add(0, FHist(jy.fc, jy.question(), x?.n ?: "", hiDate(app.today(), false)))
            while (jy.fhist.size > 5) jy.fhist.removeAt(jy.fhist.size - 1)
            jy.saveFHist()
            app.pop(); app.open("fr")
        }
    }
    val t = rememberInfiniteTransition()
    val a by t.animateFloat(0f, 360f, infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Restart))
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 36.dp, bottom = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(150.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(150.dp).rotate(a)) {
                val w = 3.dp.toPx()
                drawCircle(c.hl, size.minDimension / 2 - w / 2, style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9.dp.toPx(), 6.dp.toPx()))))
            }
            Canvas(Modifier.size(122.dp)) { drawCircle(Gold.copy(alpha = .8f), size.minDimension / 2 - 1.dp.toPx(), style = Stroke(2.dp.toPx())) }
            Tx("ॐ", Dm.t.px(56f, 1f, 1f), color = c.hl, bold = true)
        }
        Tx("दिव्य गणना जारी है", Dm.t.s20, color = c.hl, bold = true, modifier = Modifier.padding(top = 22.dp))
        Column(Modifier.padding(top = 18.dp).widthIn(max = 340.dp).fillMaxWidth()) {
            JyData.FW.forEachIndexed { i, s ->
                val on = i < done
                Row(Modifier.padding(horizontal = 6.dp, vertical = 10.dp).alpha(if (on) 1f else .35f).testTag("fw_step$i"), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(22.dp)) { if (on) DmIcon(Ic.Ok, tint = c.good, size = 22.dp) }
                    Spacer(Modifier.width(10.dp))
                    Tx(s, Dm.t.s16, color = if (on) c.tx else c.mut)
                }
            }
        }
    }
}

// =================================================================== fr
@Composable
fun FrPage(app: AppState) {
    val jy = app.jy
    val c = Dm.c
    val x = jy.fprofs.getOrNull(jy.fp) ?: jy.fprofs.firstOrNull()
    val d = JyData.FR[jy.fc] ?: JyData.FR.getValue("नौकरी")
    val q = jy.question()
    val ch = remember(x) { x?.let { chartOf(app, Prof(it.n, it.g, it.iso, if (it.nt) "12:00" else it.t, it.p)) } }
    val sat = remember { try { val t = app.today(); (Astro.planet(4, Astro.jdIst(t.year, t.monthValue, t.dayOfMonth, 12, 0)) / 30).toInt() } catch (e: Exception) { null } }
    val lagna = ch?.let { JyData.RASHI[it.lagnaSign] } ?: "—"
    val moon = ch?.let { "${JyData.RASHI[it.moonSign]} · ${JyData.NAK[it.moonNak]}" } ?: "—"
    val dasha = ch?.let { "${Kundli.FULL[it.dasha.md]} – ${Kundli.FULL[it.dasha.ad]}" } ?: "—"
    JyPage {
        Column(Modifier.padding(top = 12.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(c.soft).padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Tx("आपका सवाल", Dm.t.s14, color = c.mut)
            Tx(q, Dm.t.s20.copy(lineHeight = Dm.t.s20.fontSize * 1.4f), color = c.hl, bold = true)
            if (x != null) Tx(x.n + " · " + dispD(x.iso) + if (x.nt) "" else ", ${x.t}", Dm.t.s14, color = c.mut)
        }
        RsCard("आपकी कुंडली", null) {
            if (ch != null) ChartView(ch, Modifier.padding(vertical = 6.dp).widthIn(max = 320.dp).fillMaxWidth().align(Alignment.CenterHorizontally))
            Kv("लग्न", lagna, 0, 110.dp)
            Kv("चन्द्र राशि", moon, 1, 110.dp)
            Kv("चल रही दशा", dasha, 2, 110.dp)
            Tx("कुंडली फ़ोन पर अनुमानित गणना से (प्रोटोटाइप) · असली गणना इंजन से आएगी", Dm.t.s12, color = c.mut, modifier = Modifier.padding(top = 6.dp))
        }
        RsCard("सार", if (c.dark) Color(0xFF24523F) else Color(0xFF1B4D38)) { Tx(d[0], Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.6f), color = c.tx) }
        RsCard("अनुकूल समय", if (c.dark) Color(0xFF8A5A0B) else Color(0xFF946000)) { Chips(listOf(d[1], d[2])) }
        RsCard("परंपरागत सुझाव", if (c.dark) Color(0xFF8A2A3A) else Color(0xFF861629)) {
            listOf(Ic.Time to d[3], Ic.Flower to d[4], Ic.Lamp to d[5]).forEach { (ic, t) ->
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IcoCircle(ic); Spacer(Modifier.width(12.dp)); Tx(t, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.5f), color = c.tx, modifier = Modifier.weight(1f))
                }
            }
        }
        RsCard("इस जवाब का आधार", null) {
            Chips(listOfNotNull("लग्न: $lagna", "चन्द्र राशि: ${ch?.let { JyData.RASHI[it.moonSign] } ?: "—"}", "दशा: $dasha",
                sat?.let { "गोचर: शनि ${JyData.RASHI[it]} में" }, if (x?.nt == true) "जन्म समय अज्ञात: लग्न अनुमानित" else null))
        }
        RsCard("आगे पूछें", null) {
            JyData.FQ[jy.fc].orEmpty().filter { it != q }.take(2).forEachIndexed { i, t ->
                Fqr(false, "fr_ff$i", Modifier.padding(top = 6.dp), square = true, onClick = { jy.fown = false; jy.fq = t; app.open("fc") }) {
                    Tx(t, Dm.t.s16, color = c.tx, modifier = Modifier.weight(1f))
                }
            }
        }
        RsCard("क्या यह जवाब उपयोगी रहा?", null) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Btn2("हाँ, उपयोगी", "fr_fb_yes", Modifier.weight(1f)) { app.toast("धन्यवाद, आपकी राय दर्ज हुई") }
                Btn2("नहीं", "fr_fb_no", Modifier.weight(1f)) { app.toast("धन्यवाद, आपकी राय दर्ज हुई") }
            }
        }
        Note("नमूना उत्तर · यह मार्गदर्शन है, निश्चित भविष्यवाणी नहीं")
        Fab("शेयर करें", "fr_share", icon = Ic.Share, fill = c.green) { app.toast("WhatsApp शेयर: जल्द उपलब्ध") }
        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Fab("पंडित जी से पूछें", "fr_ask", Modifier.weight(1f), icon = Ic.Chat, top = 0.dp, small = true) { app.open("aichat") }
            Btn2("दूसरा सवाल पूछें", "fr_again", Modifier.weight(1f), small = true) {
                while (app.stack.lastOrNull()?.id in F_PAGES) app.pop()
                jy.fq = ""; jy.fown = false; jy.fownText = ""
                app.open("fq")
            }
        }
    }
}

@Composable
private fun RsCard(t: String, accent: Color?, content: @Composable ColumnScope.() -> Unit) {
    val c = Dm.c
    val bar = accent ?: c.bd
    JyCard(Modifier.padding(top = 12.dp).drawBehind { }, padding = PaddingValues(0.dp)) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(4.dp).fillMaxHeight().background(bar))
            Column(Modifier.weight(1f).padding(start = 12.dp, end = 14.dp, top = 14.dp, bottom = 14.dp)) {
                Tx(t, Dm.t.s18, color = c.hd, bold = true, modifier = Modifier.padding(bottom = 8.dp))
                content()
            }
        }
    }
}

@Composable
private fun Chips(items: List<String>) {
    val c = Dm.c
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { Box(Modifier.clip(RoundedCornerShape(14.dp)).background(c.soft).padding(horizontal = 14.dp, vertical = 8.dp)) { Tx(it, Dm.t.s16, color = c.hl, weight = FontWeight.Medium) } }
            }
        }
    }
}
