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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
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

internal fun registerReadingPages() {
    Pages.add("palm", "पाम रीडिंग", tab = Tab.Home) { app, _ -> ReadingPage(app, "palm") }
    Pages.add("face", "फ़ेस रीडिंग", tab = Tab.Home) { app, _ -> ReadingPage(app, "face") }
}

private const val P_HAND = "M7 11V5.5a1.5 1.5 0 0 1 3 0V11m0-1V4.5a1.5 1.5 0 0 1 3 0V10m0-.5V6a1.5 1.5 0 0 1 3 0v6.5M7 11l-1.6-1.6a1.5 1.5 0 0 0-2.2 2L7 17c1.2 1.8 2.6 3 5 3 3.5 0 5-2.5 5-6v-2"
private const val P_FRAME = "M4 9V5h4M20 9V5h-4M4 15v4h4M20 15v4h-4"
private const val P_TAG = "M3 12V4h8l9 9-8 8-9-9zM8 8h.01"
private const val P_CAMERA = "M4 8h3l1.5-2h7L17 8h3v11H4zM12 17a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7z"

private fun cfg(k: String) = if (k == "face") JyData.FACE else JyData.PALM

/** Photo source sheet (prototype #phSheet). The app has no camera / gallery bridge yet: a choice puts a sample picture in. */
fun photoSheet(app: AppState, k: String) {
    val C = cfg(k)
    app.sheet = Sheet.Custom("photo_$k", C.dlgT) { a ->
        val c = Dm.c
        Tx("फ़ोटो कहाँ से लेनी है?", Dm.t.s14, color = c.mut, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp))
        @Composable fun opt(t: String, icon: @Composable () -> Unit, tag: String, onClick: () -> Unit) {
            Row(Modifier.padding(top = 8.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.soft).clickable(onClick = onClick).testTag(tag).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically) { icon(); Spacer(Modifier.width(12.dp)); Tx(t, Dm.t.s18, color = c.tx) }
        }
        val pick = { a.jy.photo[k] = "1"; a.jy.res[k] = null; a.sheet = null }
        opt(C.camLabel, { PIcon(P_CAMERA, c.hl, 24.dp) }, "photo_cam", pick)
        opt("गैलरी से चुनें", { DmIcon(Ic.Image, tint = c.hl, size = 24.dp) }, "photo_gal", pick)
        Box(Modifier.padding(top = 8.dp).fillMaxWidth().height(50.dp).clickable { a.sheet = null }.testTag("photo_cancel"), contentAlignment = Alignment.Center) {
            Tx("रद्द करें", Dm.t.s18, color = c.mut)
        }
    }
}

@Composable
fun ReadingPage(app: AppState, k: String) {
    val jy = app.jy
    val c = Dm.c
    val C = cfg(k)
    val has = jy.photo[k] != null
    val en = jy.lang[k] == "en"
    val st = jy.res[k]
    LaunchedEffect(st) {
        if (st == "busy") {
            delay(2200)
            jy.res[k] = "done"
            jy.addReport(MyReport((if (k == "palm") "पाम रीडिंग रिपोर्ट" else "फ़ेस रीडिंग रिपोर्ट") + if (en) " (English)" else "",
                "अभी बनी", hiDate(app.today(), true), if (k == "palm") 0xFFE8630A else 0xFF7C5CFC, "doc"))
        }
    }
    JyPage(top = 4.dp) {
        Tx(C.ti, Dm.t.s24, color = c.hl, bold = true)
        Tx(C.sub, Dm.t.s16, color = c.mut, modifier = Modifier.padding(top = 2.dp))
        Row(Modifier.padding(top = 12.dp).clip(RoundedCornerShape(20.dp)).background(c.card).border(1.dp, c.bd, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            PIcon(P_TAG, c.hl, 18.dp)
            Spacer(Modifier.width(6.dp))
            Tx("रिपोर्ट शुल्क: अभी निःशुल्क (नमूना)", Dm.t.s14, color = c.tx, maxLines = 1)
        }
        if (!has) {
            Column(Modifier.padding(top = 14.dp).fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(lerp(c.card, c.peach, .55f))
                .dashed(c.hl.copy(alpha = .45f), 24.dp).clickable { photoSheet(app, k) }.testTag("${k}_add").padding(horizontal = 16.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(84.dp).clip(CircleShape).background(c.peach).border(1.dp, c.bd, CircleShape), contentAlignment = Alignment.Center) {
                    DmImage(C.ic, Modifier.size(50.dp), scale = ContentScale.Fit, placeholder = Color.Transparent)
                }
                Spacer(Modifier.height(8.dp))
                Tx(C.add, Dm.t.s20, color = c.tx, bold = true, align = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Tx(C.hint, Dm.t.s14.copy(lineHeight = Dm.t.s14.fontSize * 1.4f), color = c.mut, align = TextAlign.Center, modifier = Modifier.widthIn(max = 260.dp))
            }
        } else {
            Box(Modifier.padding(top = 14.dp).fillMaxWidth().height(260.dp).clip(RoundedCornerShape(24.dp)).background(Color.Black)) {
                DmImage(C.ic, Modifier.align(Alignment.Center).size(200.dp), scale = ContentScale.Fit, placeholder = Color.Transparent)
                Box(Modifier.align(Alignment.TopStart).padding(12.dp).clip(RoundedCornerShape(10.dp)).background(Color(0x9E1E0F06)).padding(horizontal = 10.dp, vertical = 2.dp)) {
                    Tx("नमूना फ़ोटो", Dm.t.s12, color = Color.White)
                }
                Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp).clip(RoundedCornerShape(22.dp)).background(Color(0x9E1E0F06))
                    .border(1.dp, Color.White.copy(alpha = .25f), RoundedCornerShape(22.dp)).clickable { photoSheet(app, k) }.testTag("${k}_change")
                    .padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    PIcon(P_CAMERA, Color.White, 18.dp); Spacer(Modifier.width(8.dp)); Tx("फ़ोटो बदलें", Dm.t.s16, color = Color.White)
                }
            }
        }
        JyCard(Modifier.padding(top = 14.dp)) {
            Tx("बेहतर पठन के लिए", Dm.t.s18, color = c.hl, bold = true)
            C.tips.forEachIndexed { i, t ->
                Row(Modifier.padding(top = 10.dp)) {
                    Box(Modifier.padding(top = 2.dp)) {
                        when (i) { 0 -> DmIcon(Ic.Sun, tint = c.hl, size = 22.dp); 1 -> PIcon(P_HAND, c.hl, 22.dp); else -> PIcon(P_FRAME, c.hl, 22.dp) }
                    }
                    Spacer(Modifier.width(12.dp))
                    Tx(t, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.4f), color = c.tx)
                }
            }
        }
        H2L("रिपोर्ट की भाषा")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Pill("हिंदी", !en, "${k}_lang_hi") { jy.lang[k] = "hi" }
            Pill("English", en, "${k}_lang_en") { jy.lang[k] = "en" }
        }
        Fab(C.go + " ✦", "${k}_go", enabled = has && st != "busy") { jy.res[k] = "busy" }
        when (st) {
            "busy" -> Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Spinner()
                Spacer(Modifier.height(14.dp))
                Tx(C.busy, Dm.t.s18, color = c.mut, align = TextAlign.Center)
            }
            "done" -> Result(app, k, en)
        }
        Note("यह परंपरा पर आधारित मार्गदर्शन है, निश्चित भविष्यवाणी नहीं · नमूना पाठ")
    }
}

@Composable
private fun Spinner() {
    val c = Dm.c
    val t = rememberInfiniteTransition()
    val a by t.animateFloat(0f, 360f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart))
    Canvas(Modifier.size(46.dp).rotate(a)) {
        val w = 4.dp.toPx()
        drawCircle(c.hl.copy(alpha = .25f), radius = size.minDimension / 2 - w / 2, style = Stroke(w))
        drawArc(c.hl, -90f, 90f, false, topLeft = androidx.compose.ui.geometry.Offset(w / 2, w / 2),
            size = androidx.compose.ui.geometry.Size(size.width - w, size.height - w), style = Stroke(w, cap = StrokeCap.Butt))
    }
}

@Composable
private fun Result(app: AppState, k: String, en: Boolean) {
    val c = Dm.c
    val C = cfg(k)
    Tx(if (en) C.tiE + " — result" else C.head, Dm.t.s20, color = c.hl, bold = true, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
    Tx(if (en) "Sample report" else "नमूना रिपोर्ट", Dm.t.s14, color = c.mut, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 2.dp))
    val body = Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.55f)
    C.sec.forEachIndexed { i, (h, p, e) ->
        JyCard(Modifier.padding(top = 12.dp).testTag("${k}_sec$i")) {
            val eh = e.substringBefore(":")
            val ep = e.substringAfter(": ").replaceFirstChar { it.uppercase() }
            Tx(if (en) eh else h, Dm.t.s18, color = c.hl, bold = true, modifier = Modifier.padding(bottom = 4.dp))
            Tx(if (en) ep else p, body, color = c.tx)
        }
    }
    JyCard(Modifier.padding(top = 12.dp), border = c.hl) {
        Tx(if (en) "Summary" else "सारांश", Dm.t.s18, color = c.hl, bold = true, modifier = Modifier.padding(bottom = 4.dp))
        Tx(if (en) C.sumE else C.sum, body, color = c.tx)
    }
    Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Fab(if (en) "Share" else "शेयर", "${k}_share", Modifier.weight(1f), icon = Ic.Share, fill = Dm.c.green, top = 0.dp) { app.toast("WhatsApp शेयर: जल्द उपलब्ध") }
        Btn2(if (en) "New photo" else "नई फ़ोटो", "${k}_new", Modifier.weight(1f)) { app.jy.res[k] = null; photoSheet(app, k) }
    }
}
