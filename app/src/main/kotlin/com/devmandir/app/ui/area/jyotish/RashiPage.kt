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
import com.devmandir.app.ui.Pages
import com.devmandir.app.ui.Tab
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Note
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.theme.Dm

internal fun registerRashiPage() {
    Pages.add("rashi", "राशिफल", tab = Tab.Home) { app, _ -> RashiPage(app) }
}

/**
 * Moon sign running now, from the app's panchang data (index 0..11), or null when the data has none.
 * Chandrabal is counted from it; nothing here is calculated on the device.
 */
private fun moonRashiNow(app: AppState): Int? = try {
    val d = app.repo.day(app.cityId, app.today(), app.stateCode)
    val now = app.nowMinutes()
    (d.moonSigns.firstOrNull { (it.start ?: Int.MIN_VALUE) <= now && now < (it.end ?: Int.MAX_VALUE) } ?: d.moonSigns.firstOrNull())?.index
} catch (e: Exception) { null }

@Composable
fun RashiPage(app: AppState) {
    val jy = app.jy
    val c = Dm.c
    val moon = remember(app.cityId, app.reload) { moonRashiNow(app) }
    var drag = 0f
    Column(Modifier.fillMaxSize().pointerInput(jy.rt) {
        detectHorizontalDragGestures(onDragStart = { drag = 0f }, onDragEnd = {
            if (kotlin.math.abs(drag) > 140) jy.rt = (jy.rt + if (drag < 0) 1 else -1).coerceIn(0, 3)
        }) { _, dx -> drag += dx }
    }) {
        RTabs(JyData.RTN, jy.rt) { jy.rt = it }
        JyPage {
            H2L("अपनी राशि चुनें", Modifier.padding(top = 0.dp))
            Box(Modifier.padding(top = 0.dp)) { PillsRow(JyData.RASHI, jy.rsel, "rashi_r") { jy.rsel = it } }
            val r = jy.rsel
            if (jy.rt == 0) {
                // चंद्रबल: from the panchang data when it has the moon sign, else the prototype's sample
                val pos: Int; val k: Char; val src: String
                if (moon != null) {
                    pos = (moon - r + 12) % 12 + 1
                    k = when (pos) { 1, 3, 6, 7, 10, 11 -> 'g'; 2, 5, 9 -> 'm'; else -> 'b' }
                    src = "आज के पंचांग से · चंद्रमा ${JyData.RASHI[moon]} राशि में"
                } else {
                    pos = (r * 5) % 12 + 1; k = JyData.CB[r]; src = "नमूना · असली मान इंजन से"
                }
                RCard(Ic.Moon, "चंद्रबल", "rashi_cb") {
                    RLine("चंद्रमा आपकी राशि से ${pos}वें घर में", k)
                    Tx(src, Dm.t.s12, color = c.mut, modifier = Modifier.padding(top = 8.dp))
                }
                val t = r % 9
                RCard(Ic.Star, "ताराबल", "rashi_tb") {
                    RLine("आज का तारा: ${JyData.TBN[t]}", JyData.TBG[t])
                    Tx("नमूना · नौ तारा-चक्र के अनुसार", Dm.t.s12, color = c.mut, modifier = Modifier.padding(top = 8.dp))
                }
                RCard(Ic.Sun, "आज का राशिफल", "rashi_rf", warm = true) {
                    Tx(JyData.RF[r % 3] + " (नमूना, नियम-आधारित पाठ)", Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.6f), color = c.tx)
                }
            } else {
                RCard(Ic.Sun, "${JyData.RTN[jy.rt]} राशिफल", "rashi_px", warm = true) {
                    Tx("${JyData.RASHI[r]} राशि · ${JyData.rtp(jy.rt, app.today())}", Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.6f), color = c.tx)
                }
                JyData.RAREA.forEachIndexed { i, a ->
                    JyCard(Modifier.padding(top = 12.dp).testTag("rashi_area$i")) {
                        Tx(a, Dm.t.s18, color = c.tx, bold = true)
                        Tx("[राशिफल का पाठ आगे जुड़ेगा]", Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.6f), color = c.mut, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
            Note("यह परंपरा-आधारित सामान्य जानकारी है, पक्की भविष्यवाणी नहीं।")
        }
    }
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
