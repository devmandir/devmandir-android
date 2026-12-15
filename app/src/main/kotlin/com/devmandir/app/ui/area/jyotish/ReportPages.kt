package com.devmandir.app.ui.area.jyotish

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.Pages
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.Tab
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.DmImage
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Note
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.theme.Dm
import kotlinx.coroutines.delay

internal fun registerReportPages() {
    Pages.add("kpdf", "रिपोर्ट्स", tab = Tab.Home) { app, _ -> KpdfPage(app) }
    Pages.add("rpd", "रिपोर्ट विवरण", tab = Tab.Home, back = true) { app, r -> RpdPage(app, r.arg?.toIntOrNull()) }
    Pages.add("myrep", "मेरी रिपोर्ट्स", tab = Tab.Home, back = true) { app, _ -> MyrepPage(app) }
}

private fun grad(r: JyData.Rep) = Brush.linearGradient(listOf(Color(r.c1), Color(r.c2)))

@Composable
private fun TagEm(t: String, big: Boolean, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(if (big) 12.dp else 10.dp)).background(Dm.c.gold).padding(horizontal = if (big) 12.dp else 10.dp, vertical = if (big) 3.dp else 2.dp)) {
        Tx(t, if (big) Dm.t.s14 else Dm.t.s12, color = Color(0xFF2B1B09), bold = true, maxLines = 1)
    }
}

// =================================================================== kpdf
@Composable
fun KpdfPage(app: AppState) {
    val jy = app.jy
    val c = Dm.c
    val cats = JyData.CATS
    val ci = cats.indexOfFirst { it.first == jy.repCat }.coerceAtLeast(0)
    var drag = 0f
    JyPage(top = 6.dp) {
        Box(Modifier.padding(top = 0.dp)) { PillsRow(cats.map { it.second }, ci, "kpdf_cat") { jy.repCat = cats[it].first } }
        val shown = JyData.REPORTS.filter { jy.repCat == "all" || (if (jy.repCat == "pop") it.tag == "लोकप्रिय" else it.cat == jy.repCat) }
        Column(Modifier.pointerInput(ci) {
            detectHorizontalDragGestures(onDragStart = { drag = 0f }, onDragEnd = {
                val k = ci + if (drag < 0) 1 else -1
                if (kotlin.math.abs(drag) > 120 && k in cats.indices) jy.repCat = cats[k].first
            }) { _, dx -> drag += dx }
        }) {
            shown.chunked(2).forEach { row ->
                Row(Modifier.padding(top = 12.dp).height(androidx.compose.foundation.layout.IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { r -> RepCard(app, r, Modifier.weight(1f).fillMaxHeight()) }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Note("नमूना सूची · आइकन, दाम और रिपोर्ट की सामग्री बैकएंड से जुड़ने पर अपने-आप आएँगे")
    }
}

@Composable
private fun RepCard(app: AppState, r: JyData.Rep, modifier: Modifier) {
    val c = Dm.c
    val i = JyData.REPORTS.indexOf(r)
    val open = { app.jy.repCur = i; app.jy.repState = 0; app.open("rpd", "$i") }
    JyCard(modifier.clickable(onClick = open).testTag("kpdf_rep_${r.id}"), padding = PaddingValues(0.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f / .82f).background(grad(r)), contentAlignment = Alignment.Center) {
            PIcon(P_DOC, Color.White.copy(alpha = .92f), 56.dp, 1.5f)
            if (r.tag.isNotEmpty()) TagEm(r.tag, false, Modifier.align(Alignment.TopStart).padding(8.dp))
        }
        Column(Modifier.weight(1f).padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 12.dp)) {
            Tx(r.name, Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.3f), color = c.hl, bold = true)
            Spacer(Modifier.height(4.dp))
            Tx(r.desc, Dm.t.s14.copy(lineHeight = Dm.t.s14.fontSize * 1.4f), color = c.mut, maxLines = 4,
                modifier = Modifier.heightIn(min = (Dm.t.s14.fontSize.value * 1.4f * 2).dp))
            Spacer(Modifier.weight(1f))
            Box(Modifier.padding(top = 10.dp).fillMaxWidth().height(42.dp).clip(RoundedCornerShape(14.dp)).background(c.hlb)
                .clickable(onClick = open).testTag("kpdf_get_${r.id}"), contentAlignment = Alignment.Center) {
                Tx("अभी पाएँ", Dm.t.s16, color = c.onHl, bold = true)
            }
        }
    }
}

// =================================================================== rpd
@Composable
fun RpdPage(app: AppState, arg: Int?) {
    val jy = app.jy
    val c = Dm.c
    val r = JyData.REPORTS.getOrNull(arg ?: jy.repCur) ?: JyData.REPORTS[0]
    LaunchedEffect(jy.repState) {
        if (jy.repState == 1) { delay(1600); jy.repState = 2; app.toast("रिपोर्ट मेरी रिपोर्ट्स में जुड़ गई") }
    }
    JyPage {
        Box(Modifier.padding(top = 12.dp).fillMaxWidth().aspectRatio(1f / .62f).clip(RoundedCornerShape(20.dp)).background(grad(r)), contentAlignment = Alignment.Center) {
            PIcon(P_DOC, Color.White.copy(alpha = .92f), 84.dp, 1.4f)
            if (r.tag.isNotEmpty()) TagEm(r.tag, true, Modifier.align(Alignment.TopStart).padding(12.dp))
        }
        Tx(r.name, Dm.t.s20.copy(lineHeight = Dm.t.s20.fontSize * 1.3f), color = c.tx, bold = true, modifier = Modifier.padding(start = 2.dp, top = 14.dp, bottom = 4.dp))
        Tx(r.desc, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.6f), color = c.tx, modifier = Modifier.padding(horizontal = 2.dp))
        Row(Modifier.padding(top = 10.dp, start = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("PDF रिपोर्ट", r.pages, "हिंदी", "तुरंत तैयार").forEach {
                Box(Modifier.clip(RoundedCornerShape(12.dp)).background(c.soft).padding(horizontal = 12.dp, vertical = 4.dp)) { Tx(it, Dm.t.s14, color = c.hl, bold = true, maxLines = 1) }
            }
        }
        H2L("रिपोर्ट में क्या मिलेगा")
        JyCard(padding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
            r.gets.forEachIndexed { i, x ->
                if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
                Row(Modifier.padding(vertical = 9.dp)) {
                    PIcon(P_CHECK, c.good, 20.dp, 2.4f, Modifier.padding(top = 3.dp))
                    Spacer(Modifier.width(10.dp))
                    Tx(x, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.5f), color = c.tx)
                }
            }
        }
        H2L("किसके लिए")
        Tx(r.forWhom, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.6f), color = c.tx, modifier = Modifier.padding(horizontal = 2.dp))
        Column(Modifier.padding(top = 16.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val busy = jy.repState == 1
            RqBtn(when { busy -> "रिपोर्ट बन रही है…"; jy.repState == 2 -> "फिर से बनाएँ"; else -> "अभी पाएँ" }, true, !busy, "rpd_go") {
                reportPicker(app, r.name, if (r.id == "milan") 2 else 1) { picks ->
                    jy.repState = 1
                    jy.addReport(MyReport(r.name + " · " + picks.joinToString(" + ") { it.n }, "तैयार", hiDate(app.today(), false), r.c1, "doc"))
                }
            }
            if (jy.repState == 2) RqBtn("मेरी रिपोर्ट्स में देखें", false, true, "rpd_myrep") { app.open("myrep") }
        }
        Note("दाम बैकएंड से तय होंगे · नमूना")
    }
}

@Composable
private fun RqBtn(t: String, pri: Boolean, enabled: Boolean, tag: String, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(14.dp)
    Box(Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(shape).background(if (pri) c.hlb.copy(alpha = if (enabled) 1f else .6f) else c.card)
        .let { if (pri) it else it.border(1.5.dp, c.hl, shape) }.let { if (enabled) it.clickable(onClick = onClick) else it }.testTag(tag),
        contentAlignment = Alignment.Center) { Tx(t, Dm.t.s18, color = if (pri) c.onHl else c.hl, bold = true) }
}

// ------------------------------------------------------------------ profile picker (prototype picker('report'))
fun reportPicker(app: AppState, title: String, n: Int, cb: (List<Prof>) -> Unit) {
    val picks = mutableListOf<Prof>()
    fun ask(k: Int) {
        val jy = app.jy
        val next: (Prof) -> Unit = { p -> picks.add(p); if (k + 1 < n) ask(k + 1) else { app.sheet = null; cb(picks.toList()) } }
        if (jy.profs.isEmpty()) { birthSheet(app, "report", next); return }
        val h = if (n > 1) (if (k == 0) "पहली कुंडली चुनें" else "दूसरी कुंडली चुनें") else "किसकी कुंडली से रिपोर्ट बनानी है?"
        app.sheet = Sheet.Custom("rpick", h) { a -> PickerBody(a, title, n, k, { birthSheet(a, "report", next) }, next) }
    }
    ask(0)
}

@Composable
private fun PickerBody(app: AppState, title: String, n: Int, k: Int, onNew: () -> Unit, onPick: (Prof) -> Unit) {
    val jy = app.jy
    val c = Dm.c
    var sel by remember(k) { mutableStateOf(jy.sel.coerceIn(0, (jy.profs.size - 1).coerceAtLeast(0))) }
    Tx("$title · सहेजी हुई कुंडली चुनें या नई जोड़ें", Dm.t.s14, color = c.mut, modifier = Modifier.padding(bottom = 10.dp))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        jy.profs.forEachIndexed { i, p ->
            val on = i == sel
            val shape = RoundedCornerShape(14.dp)
            Row(Modifier.fillMaxWidth().clip(shape).background(if (on) c.soft else c.card).border(1.5.dp, if (on) c.hl else c.bd, shape)
                .clickable { sel = i }.testTag("rpick_p$i").padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Radio(on)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Tx(p.n, Dm.t.s16, color = c.tx, bold = true, maxLines = 1)
                        if (i == jy.sel) Box(Modifier.padding(start = 6.dp).clip(RoundedCornerShape(8.dp)).background(c.hlb).padding(horizontal = 8.dp)) { Tx("डिफ़ॉल्ट", Dm.t.s12, color = c.onHl) }
                    }
                    Tx("${p.g} · ${toDMY(p.d)} · ${p.t}\n${p.p}", Dm.t.s14.copy(lineHeight = Dm.t.s14.fontSize * 1.4f), color = c.mut)
                }
            }
        }
        val shape = RoundedCornerShape(14.dp)
        Row(Modifier.fillMaxWidth().clip(shape).border(1.5.dp, c.bd, shape).clickable(onClick = onNew).testTag("rpick_new")
            .padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(22.dp).clip(CircleShape).border(2.dp, c.hl, CircleShape), contentAlignment = Alignment.Center) { PIcon("M12 7v10M7 12h10", c.hl, 20.dp, 2.6f) }
            Spacer(Modifier.width(10.dp))
            Tx("नई कुंडली जोड़ें", Dm.t.s16, color = c.tx, bold = true)
        }
    }
    Fab(if (n > 1 && k == 0) "आगे बढ़ें" else "रिपोर्ट बनाएँ", "rpick_go") { jy.profs.getOrNull(sel)?.let(onPick) }
    Box(Modifier.fillMaxWidth().padding(top = 8.dp).height(44.dp).clickable { app.sheet = null }.testTag("rpick_cancel"), contentAlignment = Alignment.Center) {
        Tx("रद्द करें", Dm.t.s16, color = c.mut)
    }
}

@Composable
fun Radio(on: Boolean) {
    val c = Dm.c
    Box(Modifier.size(22.dp).clip(CircleShape).border(2.dp, if (on) c.hl else c.bd, CircleShape), contentAlignment = Alignment.Center) {
        if (on) Box(Modifier.size(12.dp).clip(CircleShape).background(c.hl))
    }
}

// =================================================================== myrep
@Composable
fun MyrepPage(app: AppState) {
    val jy = app.jy
    val c = Dm.c
    JyPage(top = 12.dp) {
        JyCard(padding = PaddingValues(0.dp), radius = 24.dp) {
            Banner("रिपोर्ट्स")
            Tx("आपकी ख़रीदी और बनाई हुई रिपोर्ट्स। यहाँ से देखें और डाउनलोड करें", Dm.t.s14, color = c.hl,
                align = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 8.dp))
            Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 14.dp)) {
                JyCard(padding = PaddingValues(0.dp), radius = 20.dp, modifier = Modifier.padding(top = 6.dp)) {
                    jy.reports.forEachIndexed { i, r ->
                        if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
                        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(r.c)), contentAlignment = Alignment.Center) {
                                PIcon(if (r.kind == "heart") P_HEART else P_DOC, Color.White, 24.dp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Tx(r.t, Dm.t.s18, color = c.tx, bold = true)
                                Tx("${r.d} · ${r.s}", Dm.t.s14, color = c.mut)
                            }
                            Spacer(Modifier.width(8.dp))
                            SqBtn("myrep_dl$i", { PIcon(P_DOWNLOAD, c.hl, 22.dp) }) { app.toast("PDF डाउनलोड: जल्द उपलब्ध") }
                            Spacer(Modifier.width(6.dp))
                            SqBtn("myrep_sh$i", { DmIcon(Ic.Share, tint = c.hl, size = 22.dp) }) { app.toast("शेयर: जल्द उपलब्ध") }
                        }
                    }
                }
                H2L("नई रिपोर्ट बनाएँ")
                Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CtaBtn("पाम रीडिंग", "ico_palm.png", "myrep_palm", Modifier.weight(1f)) { app.open("palm") }
                    CtaBtn("फ़ेस रीडिंग", "ico_face.png", "myrep_face", Modifier.weight(1f)) { app.open("face") }
                }
                CtaBtn("कुंडली रिपोर्ट ख़रीदें", "ico_kpdf.png", "myrep_kpdf", Modifier.padding(top = 6.dp).fillMaxWidth()) { app.open("kpdf") }
            }
        }
        Note("नमूना · असली रिपोर्ट बैकएंड से जुड़ने पर यहाँ अपने-आप आएँगी")
    }
}

@Composable
private fun SqBtn(tag: String, icon: @Composable () -> Unit, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(12.dp)
    Box(Modifier.size(42.dp).clip(shape).background(c.card).border(1.5.dp, c.bd, shape).clickable(onClick = onClick).testTag(tag), contentAlignment = Alignment.Center) { icon() }
}

@Composable
fun CtaBtn(t: String, img: String?, tag: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(14.dp)
    Row(modifier.heightIn(min = 46.dp).clip(shape).background(c.card).border(1.5.dp, c.hl, shape).clickable(onClick = onClick).testTag(tag).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        if (img != null) { DmImage(img, Modifier.size(28.dp), scale = androidx.compose.ui.layout.ContentScale.Fit, placeholder = Color.Transparent); Spacer(Modifier.width(8.dp)) }
        Tx(t, Dm.t.s16, color = c.hl, bold = true, maxLines = 1)
    }
}
