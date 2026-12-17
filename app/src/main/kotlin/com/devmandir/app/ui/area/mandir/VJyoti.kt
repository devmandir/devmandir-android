package com.devmandir.app.ui.area.mandir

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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.Prefs
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.area.tools.SAH
import com.devmandir.app.ui.components.MurtiFace
import androidx.compose.foundation.layout.size
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.PillButton
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.theme.Dm
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * अखंड ज्योति of the virtual mandir: once lit it stays lit (kept in prefs, also after the app is closed)
 * and counts its days, until the person calms it.
 */
object Jyoti {
    private const val KEY = "vm_jyoti_since"
    private var src: Prefs? = null
    private var sinceState by mutableStateOf<LocalDate?>(null)

    private fun sync(app: AppState) {
        if (src !== app.prefs) {
            src = app.prefs
            sinceState = app.prefs.get(KEY)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        }
    }
    fun since(app: AppState): LocalDate? { sync(app); return sinceState }
    fun lit(app: AppState) = since(app) != null
    /** Day number of the flame: 1 on the day it was lit. */
    fun day(app: AppState): Int = since(app)?.let { (ChronoUnit.DAYS.between(it, app.today()) + 1).toInt().coerceAtLeast(1) } ?: 0
    fun light(app: AppState) { sync(app); val d = app.today(); sinceState = d; app.prefs.put(KEY, d.toString()) }
    fun calm(app: AppState) { sync(app); sinceState = null; app.prefs.put(KEY, null) }
}

private val Brass = Color(0xFFC98A2B)
private val BrassDark = Color(0xFF7A4510)

/**
 * Draws one diya (clay lamp) seen from the front, like the one on the puja thali: a round bowl, its lip
 * pinched towards the viewer, the wick and flame in the middle. [c] is the bowl's rim centre, [w] its width.
 * Flame only when [flame] > 0 (its scale).
 */
private fun DrawScope.diya(c: Offset, w: Float, flame: Float, sway: Float) {
    val bowlH = w * 0.36f
    // glow
    if (flame > 0f) drawCircle(
        Brush.radialGradient(listOf(Color(0x88FFC94A), Color(0x33FF8F00), Color.Transparent), Offset(c.x, c.y - w * 0.3f), w * 0.95f),
        w * 0.95f, Offset(c.x, c.y - w * 0.3f),
    )
    // small foot
    drawOval(BrassDark, Offset(c.x - w * 0.18f, c.y + bowlH * 0.86f), Size(w * 0.36f, bowlH * 0.28f))
    // bowl: a half-ellipse under the rim
    val bowl = Path().apply {
        moveTo(c.x - w * 0.5f, c.y)
        cubicTo(c.x - w * 0.48f, c.y + bowlH * 0.85f, c.x - w * 0.22f, c.y + bowlH, c.x, c.y + bowlH)
        cubicTo(c.x + w * 0.22f, c.y + bowlH, c.x + w * 0.48f, c.y + bowlH * 0.85f, c.x + w * 0.5f, c.y)
        close()
    }
    drawPath(bowl, Brush.verticalGradient(listOf(Color(0xFFE0A040), Brass, BrassDark), c.y - bowlH * 0.1f, c.y + bowlH))
    // rim with the oil, seen a little from above
    drawOval(Color(0xFFE8B660), Offset(c.x - w * 0.5f, c.y - bowlH * 0.2f), Size(w, bowlH * 0.4f))
    drawOval(Color(0xFF5A2E0A), Offset(c.x - w * 0.43f, c.y - bowlH * 0.13f), Size(w * 0.86f, bowlH * 0.26f))
    // the lip pinched towards the viewer, in the middle of the front edge
    val lip = Path().apply {
        moveTo(c.x - w * 0.13f, c.y + bowlH * 0.12f)
        quadraticBezierTo(c.x, c.y + bowlH * 0.42f, c.x + w * 0.13f, c.y + bowlH * 0.12f)
        close()
    }
    drawPath(lip, Color(0xFFD9A04A))
    // wick standing in the lip
    val wx = c.x
    val wy = c.y + bowlH * 0.16f
    drawLine(Color(0xFF3B2A1A), Offset(wx, wy + w * 0.02f), Offset(wx, wy - w * 0.06f), strokeWidth = w * 0.035f)
    if (flame <= 0f) return
    // flame: outer orange tear, inner yellow, white core
    fun tear(scale: Float, color: Color) {
        val h = w * 0.62f * flame * scale
        val r = w * 0.13f * scale
        val tipX = wx + sway * w * 0.05f
        val base = Offset(wx, wy - w * 0.04f)
        val p = Path().apply {
            moveTo(tipX, base.y - h)
            quadraticBezierTo(base.x + r * 1.5f, base.y - h * 0.35f, base.x + r, base.y - r * 0.2f)
            quadraticBezierTo(base.x, base.y + r * 0.9f, base.x - r, base.y - r * 0.2f)
            quadraticBezierTo(base.x - r * 1.5f, base.y - h * 0.35f, tipX, base.y - h)
            close()
        }
        drawPath(p, color)
    }
    tear(1f, Color(0xFFFF7A00))
    tear(0.72f, Color(0xFFFFC107))
    tear(0.4f, Color(0xFFFFF8E1))
}

/** A flame's flicker: scale and sideways sway, both moving on their own clocks. */
@Composable
private fun flicker(): Pair<Float, Float> {
    val t = rememberInfiniteTransition(label = "jyoti_flicker")
    val s by t.animateFloat(0.9f, 1.08f, infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse), label = "jyoti_scale")
    val w by t.animateFloat(-1f, 1f, infiniteRepeatable(tween(760, easing = LinearEasing), RepeatMode.Reverse), label = "jyoti_sway")
    return s to w
}

/**
 * The ज्योति button on the virtual mandir stage, drawn like the stage's own round buttons:
 * an orange medallion with a diya (lit or not) and its name under it.
 */
@Composable
fun JyotiMedallion(lit: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val (s, sway) = if (lit) flicker() else 0f to 0f
    BoxWithConstraints(modifier.clickable(onClick = onClick).testTag("darshan_btn_jyoti")) {
        val w = maxWidth
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.width * 0.5f
            val r = size.width * 0.37f
            // sun rays behind the medallion while the flame burns (like the भजन button's edge)
            if (lit) for (k in 0 until 16) {
                val a = Math.toRadians(k * 22.5).toFloat()
                drawLine(Color(0xFFFFD54F).copy(alpha = 0.55f), Offset(cx + kotlin.math.cos(a) * r * 1.04f, cy + kotlin.math.sin(a) * r * 1.04f),
                    Offset(cx + kotlin.math.cos(a) * r * 1.2f, cy + kotlin.math.sin(a) * r * 1.2f), strokeWidth = r * 0.07f)
            }
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFBB36A), Color(0xFFE9733F), Color(0xFFC9402F)), Offset(cx, cy - r * 0.3f), r * 1.2f), r, Offset(cx, cy))
            drawCircle(Color(0xFFF6C35C), r, Offset(cx, cy), style = Stroke(r * 0.06f))
            drawCircle(Color(0x33FFFFFF), r * 0.78f, Offset(cx, cy), style = Stroke(r * 0.025f))
            diya(Offset(cx, cy + r * 0.12f), r * 1.15f, if (lit) s else 0f, sway)
        }
        Tx("ज्योति", Dm.t.px(w.value * 0.2f, 1.1f, 1f).copy(fontWeight = FontWeight.Bold), color = Color.White, align = TextAlign.Center,
            maxLines = 1, modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = w * 0.02f))
    }
}

/** One lit diya with a soft glow, set beside the deity while the अखंड ज्योति burns. */
@Composable
fun JyotiDiya(modifier: Modifier = Modifier) {
    val (s, sway) = flicker()
    Canvas(modifier) {
        diya(Offset(size.width * 0.5f, size.height * 0.66f), size.width * 0.8f, s, sway)
    }
}

/** Sheet for the अखंड ज्योति: light it, see its day count, or calm it (asks once before the count is lost). */
fun openJyotiSheet(app: AppState) {
    app.sheet = Sheet.Custom("vm_jyoti_sheet", "अखंड ज्योति") { a ->
        val c = Dm.c
        val para = Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.5f)
        Column(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)) {
            val since = Jyoti.since(a)
            if (since == null) {
                Tx("ज्योति जलाने पर यह आपके वर्चुअल मंदिर में लगातार जलती रहेगी, ऐप बंद करने के बाद भी। यह कितने दिन से जल रही है, यहाँ दिखेगा।", para, color = c.tx)
                Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PillButton("अभी नहीं", { a.sheet = null }, Modifier.weight(1f).testTag("vm_jyoti_no"), filled = false)
                    PillButton("ज्योति जलाएँ", { Jyoti.light(a); a.sheet = null; a.toast("अखंड ज्योति जल गई") }, Modifier.weight(1f).testTag("vm_jyoti_light"))
                }
            } else {
                val n = Jyoti.day(a)
                val line = if (n <= 1) "आपकी अखंड ज्योति आज जलाई गई है।" else "आपकी अखंड ज्योति आज ${n}वें दिन जल रही है।"
                Tx(line, para.copy(fontWeight = FontWeight.Bold), color = c.hl, modifier = Modifier.testTag("vm_jyoti_days"))
                Tx("${MandirDir.dateHi(since.toString())} से", Dm.t.s16, color = c.mut, modifier = Modifier.padding(top = 4.dp))
                Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PillButton("ज्योति शांत करें", { openJyotiCalm(a) }, Modifier.weight(1f).testTag("vm_jyoti_calm"), filled = false)
                    PillButton("ठीक है", { a.sheet = null }, Modifier.weight(1f).testTag("vm_jyoti_ok"))
                }
            }
        }
    }
}

private fun openJyotiCalm(app: AppState) {
    app.sheet = Sheet.Custom("vm_jyoti_calm_sheet", "ज्योति शांत करें?") { a ->
        val n = Jyoti.day(a)
        Column(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)) {
            Tx(if (n > 1) "ज्योति शांत करने पर $n दिन की गिनती फिर से शुरू होगी।" else "ज्योति शांत करने पर गिनती फिर से शुरू होगी।",
                Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.5f), color = Dm.c.tx)
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PillButton("नहीं", { openJyotiSheet(a) }, Modifier.weight(1f).testTag("vm_jyoti_calm_no"), filled = false)
                PillButton("हाँ, शांत करें", { Jyoti.calm(a); a.sheet = null; a.toast("ज्योति शांत की गई") }, Modifier.weight(1f).testTag("vm_jyoti_calm_yes"))
            }
        }
    }
}

/**
 * भजन button of the virtual mandir: the app's आरती and भजन, the chosen deity's first; a row opens its पाठ.
 * [deity] is a deity key of the साहित्य list ("शिव", "दुर्गा" ...), "" for none.
 */
fun openBhajanSheet(app: AppState, deity: String) {
    val items = SAH.filter { (it.kind == "आरती" || it.kind == "भजन") && it.page == "lit" }
        .sortedBy { if (deity.isNotEmpty() && it.deity == deity) 0 else 1 }
    app.sheet = Sheet.Custom("vm_bhajan_sheet", "भजन और आरती") { a ->
        val c = Dm.c
        Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Tx("किसी पर दबाने से उसका पाठ खुलेगा।", Dm.t.s16, color = c.mut, modifier = Modifier.padding(bottom = 8.dp))
            items.forEachIndexed { i, it ->
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).background(c.soft, RoundedCornerShape(14.dp))
                    .border(1.dp, c.bd, RoundedCornerShape(14.dp)).clickable { a.sheet = null; a.open("lit", it.arg) }
                    .padding(horizontal = 14.dp, vertical = 10.dp).testTag("vm_bhajan_$i"), verticalAlignment = Alignment.CenterVertically) {
                    if (!MurtiFace(it.deity, 40.dp)) DmIcon(if (it.kind == "आरती") Ic.Lamp else Ic.Music, tint = c.hl, size = 22.dp)
                    Spacer(Modifier.padding(start = 10.dp))
                    Column(Modifier.weight(1f)) {
                        Tx(it.title, Dm.t.s18, color = c.tx, bold = true, maxLines = 1)
                        Tx("${it.kind} · ${it.sub}", Dm.t.s14, color = c.mut, maxLines = 1)
                    }
                    DmIcon(Ic.Fwd, tint = c.mut, size = 20.dp)
                }
            }
        }
    }
}

/** साहित्य deity key for a virtual-mandir deity id or name. */
fun vmDeityKey(idOrName: String): String = when {
    idOrName.contains("naina") || idOrName.contains("durga") || idOrName.contains("दुर्गा") || idOrName.contains("देवी") -> "दुर्गा"
    idOrName.contains("lakshmi") || idOrName.contains("लक्ष्मी") -> "लक्ष्मी"
    idOrName.contains("kashi") || idOrName.contains("shiv") || idOrName.contains("शिव") -> "शिव"
    idOrName.contains("ram") || idOrName.contains("राम") -> "राम"
    idOrName.contains("ganesh") || idOrName.contains("गणेश") -> "गणेश"
    idOrName.contains("hanuman") || idOrName.contains("हनुमान") -> "हनुमान"
    idOrName.contains("krishn") || idOrName.contains("कृष्ण") -> "कृष्ण"
    idOrName.contains("vishnu") || idOrName.contains("विष्णु") -> "विष्णु"
    idOrName.contains("shani") || idOrName.contains("शनि") -> "शनि"
    idOrName == "sai" || idOrName.contains("साई") -> "साईं"
    else -> ""
}
