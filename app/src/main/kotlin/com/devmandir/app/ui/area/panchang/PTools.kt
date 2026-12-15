package com.devmandir.app.ui.area.panchang

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.panchang.DayPanchang
import com.devmandir.app.panchang.EventKind
import com.devmandir.app.panchang.TimeFmt
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.Route
import com.devmandir.app.ui.S
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.components.DmCard
import com.devmandir.app.ui.components.ErrorCard
import com.devmandir.app.ui.components.H2
import com.devmandir.app.ui.components.KvRow
import com.devmandir.app.ui.components.Note
import com.devmandir.app.ui.components.PillButton
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.rich
import com.devmandir.app.ui.components.zebra
import com.devmandir.app.ui.screens.F
import com.devmandir.app.ui.screens.get
import com.devmandir.app.ui.screens.rememberLoad
import com.devmandir.app.ui.theme.Dm
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// ---------------------------------------------------------------------------------------------------------
// Shared helpers for the tool pages (वैदिक समय, पंचांग चक्र, राशि चक्र, संकल्प मंत्र).
// Every panchang value comes from app.repo. Positions in degrees (राशि चक्र) are read off the data's own
// nakshatra / pada times: the moon by interpolating inside the running nakshatra (pada) span, the sun inside
// the days its nakshatra pada lasts.
// ---------------------------------------------------------------------------------------------------------

/** The Vedic day record that holds calendar [date] at [minute] (before sunrise = previous day's record). */
class VAt(val d: DayPanchang, val m: Int)

fun vedicAt(app: AppState, date: LocalDate, minute: Int): VAt {
    val day = app.repo.day(app.cityId, date, app.stateCode)
    if (minute >= day.sunrise) return VAt(day, minute)
    val prev = try { app.repo.day(app.cityId, date.minusDays(1), app.stateCode) } catch (e: Exception) { null }
    return if (prev != null) VAt(prev, minute + 1440) else VAt(day, minute)
}

private const val NAK = 360.0 / 27
private const val PADA = NAK / 4

/** Moon's sidereal longitude at minute [m] of [d], from the nakshatra / pada spans of the data. */
fun moonLon(d: DayPanchang, m: Int): Double? {
    val n = F.at(d.nakshatras, m) ?: return null
    val k = n.index ?: return null
    if (n.start != null && n.end != null && n.end!! > n.start!!) return (k + (m - n.start!!).toDouble() / (n.end!! - n.start!!)) * NAK
    val p = F.at(d.nakshatraPadas, m)
    val pi = p?.index ?: return (k + 0.5) * NAK
    val s = p.start; val e = p.end
    val frac = when {
        s != null && e != null && e > s -> (m - s).toDouble() / (e - s)
        e != null -> (1.0 - (e - m) / 360.0).coerceIn(0.0, 1.0)
        s != null -> ((m - s) / 360.0).coerceIn(0.0, 1.0)
        else -> 0.5
    }
    return k * NAK + (pi - 1 + frac) * PADA
}

/** Sun's sidereal longitude at minute [m] of [d]: inside its nakshatra pada, by the days the pada lasts. */
fun sunLon(app: AppState, d: DayPanchang, m: Int): Double {
    val k = d.sunNakshatraIndex.coerceAtLeast(0); val p = d.sunNakshatraPada.coerceIn(1, 4)
    fun same(x: DayPanchang?) = x != null && x.sunNakshatraIndex == k && x.sunNakshatraPada == p
    fun day(off: Long) = try { app.repo.day(app.cityId, d.date.plusDays(off), null) } catch (e: Exception) { null }
    var first = 0L; while (first > -6 && same(day(first - 1))) first--
    var last = 0L; while (last < 6 && same(day(last + 1))) last++
    val t = (m - d.sunrise) / 1440.0
    val frac = ((t - (first - 0.5)) / ((last + 0.5) - (first - 0.5))).coerceIn(0.0, 1.0)
    return k * NAK + (p - 1 + frac) * PADA
}

fun rashiOfLon(l: Double) = (floor(l / 30).toInt() % 12 + 12) % 12

/** "27° 25′" inside the sign. */
fun dmsIn(l: Double): String {
    val x = ((l % 30) + 30) % 30
    val d = floor(x).toInt(); val mi = floor((x - d) * 60).toInt()
    return "$d° %02d′".format(mi)
}

private fun hhmm(m: Int) = Math.floorMod(m, 1440).let { if (com.devmandir.app.ui.screens.TimeStyle.h12) TimeFmt.hhmm12(it) else TimeFmt.hhmm(it) }

/** Minute [m] of [base]'s record as "14 दिस॰, 19:16", the date left out when it is [ref]. */
fun dhm(base: LocalDate, m: Int, ref: LocalDate): String {
    val d = base.plusDays(Math.floorDiv(m, 1440).toLong())
    return if (d == ref) hhmm(m) else "${shortDate(d)}, ${hhmm(m)}"
}

fun fnum(x: Double): String {
    val r = Math.round(x * 100) / 100.0
    return if (r == floor(r)) r.toLong().toString() else r.toString()
}

fun hmsOfTenths(t: Long): String {
    val h = t / 36000; val m = (t % 36000) / 600; val s = (t % 600) / 10.0
    return "$h ${P.hours} $m ${P.mins} ${fnum(s)} ${P.secs}"
}

fun gpvOfTenths(t: Long): String {
    val g = t / 14400; val r = t % 14400; val p = r / 240; val v = (r % 240) / 4.0
    return "$g ${P.ghati} $p ${P.pal} ${fnum(v)} ${P.vipal}"
}

fun gpvShort(t: Long): String {
    val g = t / 14400; val r = t % 14400; val p = r / 240; val v = (r % 240) / 4
    return "%02d:%02d:%02d".format(g, p, v)
}

/** "स्थान" field: the chosen city; opens the city picker (the city is the app's own, as in the prototype). */
@Composable
fun CityField(app: AppState, p: String) {
    FieldLabel(P.place)
    PField(app.city?.nameHi ?: S.dash, "${p}_city", { app.push(Route.CityPicker) })
}

/** Date and time fields side by side. */
@Composable
fun DateTimeFields(app: AppState, date: LocalDate, minute: Int, onDate: (LocalDate) -> Unit, onTime: (Int) -> Unit, p: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.weight(1.15f)) {
            FieldLabel(P.dateT)
            PField(shortDate(date) + " ${date.year}", "${p}_date", { openDatePicker(app, date, date, onPick = onDate) }, icon = com.devmandir.app.ui.components.Ic.Cal)
        }
        Column(Modifier.weight(1f)) {
            FieldLabel(P.timeT)
            PField(hhmm(minute), "${p}_time", { openTimePicker(app, minute, onTime) }, icon = com.devmandir.app.ui.components.Ic.Time)
        }
    }
}

/** "समय चुनें" sheet: hour and minute steppers. Tags tp_h_minus/plus, tp_m_minus/plus, tp_ok. */
fun openTimePicker(app: AppState, minute: Int, onPick: (Int) -> Unit) {
    app.sheet = Sheet.Custom("timepicker", "समय चुनें") { a ->
        var h by remember { mutableStateOf(minute / 60) }
        var mi by remember { mutableStateOf(minute % 60) }
        val c = Dm.c
        @Composable fun stepper(label: String, v: Int, max: Int, step: Int, set: (Int) -> Unit, t: String) {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Tx(label, Dm.t.s18, color = c.hl, modifier = Modifier.weight(1f))
                Box(Modifier.size(48.dp).clip(CircleShape).background(c.soft).tag("tp_${t}_minus").clickable { set(Math.floorMod(v - step, max)) },
                    contentAlignment = Alignment.Center) { Tx("−", Dm.t.s24, color = c.hl, bold = true) }
                Tx("%02d".format(v), Dm.t.s24, color = c.tx, bold = true, align = TextAlign.Center, modifier = Modifier.width(72.dp))
                Box(Modifier.size(48.dp).clip(CircleShape).background(c.soft).tag("tp_${t}_plus").clickable { set(Math.floorMod(v + step, max)) },
                    contentAlignment = Alignment.Center) { Tx("+", Dm.t.s24, color = c.hl, bold = true) }
            }
        }
        Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Tx("%02d:%02d".format(h, mi), Dm.t.s24.copy(fontSize = Dm.t.s24.fontSize * 1.6f), color = c.hl, bold = true, align = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
            stepper(P.hours, h, 24, 1, { h = it }, "h")
            stepper(P.mins, mi, 60, 1, { mi = it }, "m")
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (s in listOf(0, 15, 30, 45)) Chip("%02d".format(s), mi == s, { mi = s }, "tp_q_$s", Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            PillButton("ठीक है", { a.sheet = null; onPick(h * 60 + mi) }, Modifier.fillMaxWidth().tag("tp_ok"))
        }
    }
}

/** Result box (prototype .res): soft background, centred text. */
@Composable
fun ResBox(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(14.dp)).background(Dm.c.soft).padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally, content = content,
    )
}

/** Tool page frame: scrolling column with page padding. */
@Composable
private fun ToolPage(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Dm.s.page).padding(top = 10.dp, bottom = 24.dp), content = content)
}

/** Form card (prototype .card padding 4 14 16). */
@Composable
private fun FormCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    DmCard(modifier.fillMaxWidth(), padding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 16.dp), content = content)
}

/**
 * Round chart drawn in a 300x300 box (prototype viewBox), with text labels placed at points of that box.
 * [onTap] gets the tap point in the same 300-unit box.
 */
@Composable
private fun Wheel(size: Dp, draw: DrawScope.(Float) -> Unit, labels: List<Pair<Offset, @Composable () -> Unit>>, onTap: ((Offset) -> Unit)? = null, tag: String) {
    Box(
        Modifier.size(size).tag(tag).let { m ->
            if (onTap == null) m else m.pointerInput(Unit) { detectTapGestures { o -> onTap(Offset(o.x * 300f / this.size.width, o.y * 300f / this.size.height)) } }
        },
    ) {
        Canvas(Modifier.fillMaxSize()) { draw(this.size.width / 300f) }
        Layout(content = { labels.forEach { it.second() } }, modifier = Modifier.fillMaxSize()) { ms, cs ->
            val k = cs.maxWidth / 300f
            val ps = ms.map { it.measure(Constraints()) }
            layout(cs.maxWidth, cs.maxHeight) {
                ps.forEachIndexed { i, p ->
                    val o = labels[i].first
                    p.place((o.x * k - p.width / 2f).roundToInt(), (o.y * k - p.height / 2f).roundToInt())
                }
            }
        }
    }
}

/** Point at radius [r] and angle [a] (0 = up, clockwise) in the 300 box. */
private fun pol(r: Float, a: Double): Offset {
    val t = (a - 90) * PI / 180
    return Offset(150f + r * cos(t).toFloat(), 150f + r * sin(t).toFloat())
}

/** Ring sector from angle [a0] over [sweep] degrees between radii [r1] < [r2], scaled by [k]. */
private fun sector(a0: Double, sweep: Double, r1: Float, r2: Float, k: Float): Path {
    val c = Offset(150f * k, 150f * k)
    fun rect(r: Float) = Rect(c.x - r * k, c.y - r * k, c.x + r * k, c.y + r * k)
    return Path().apply {
        arcTo(rect(r2), (a0 - 90).toFloat(), sweep.toFloat(), true)
        arcTo(rect(r1), (a0 - 90 + sweep).toFloat(), (-sweep).toFloat(), false)
        close()
    }
}

// ---------------------------------------------------------------------------------------------------------
// वैदिक समय / घटी-पल (prototype HT)
// ---------------------------------------------------------------------------------------------------------

@Composable
fun HinduTimePage(app: AppState) {
    val c = Dm.c
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) { while (true) { kotlinx.coroutines.delay(1000); tick++ } }
    val today = app.today()
    val nowMin = app.nowMinutes()
    val sec = ((System.currentTimeMillis() / 1000) % 60).toInt().let { if (tick >= 0) it else 0 }
    val cur = rememberLoad(app, app.cityId, today, nowMin) { vedicAt(app, today, nowMin) }.get()
    ToolPage {
        // Big clock
        DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 12.dp, vertical = 22.dp)) {
            Tx(P.ishtkalNow, Dm.t.s14, color = c.mut, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            val ten = if (cur != null) ((cur.m - cur.d.sunrise) * 60L + sec) * 10 else 0L
            Tx(gpvShort(ten), Dm.t.s24.copy(fontSize = Dm.t.s24.fontSize * 1.85f, fontWeight = FontWeight.Medium), color = c.hl,
                align = TextAlign.Center, maxLines = 1, modifier = Modifier.fillMaxWidth().tag("hindutime_clock"))
            Tx(P.clockSub("${shortDate(today)} ${today.year}", app.city?.nameHi ?: ""), Dm.t.s14, color = c.mut, align = TextAlign.Center,
                modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(14.dp))
        DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 6.dp)) {
            CityField(app, "hindutime")
            Spacer(Modifier.height(4.dp))
            if (cur == null) ErrorCard(onRetry = { app.reload++ }) else {
                val d = cur.d
                val dn = (d.sunset - d.sunrise) * 600L
                val rows = listOf(
                    Triple(S.sunrise, hhmm(d.sunrise), "0 ${P.ghati}"),
                    Triple(S.sunset, hhmm(d.sunset), "${dn / 14400} ${P.ghati} ${(dn % 14400) / 240} ${P.pal}"),
                    Triple(P.dinman, gpvOfTenths(dn), ""),
                    Triple("1 ${P.ghati}", "24 ${P.mins}", ""),
                    Triple("1 ${P.pal}", "24 ${P.secs}", ""),
                    Triple("1 ${P.vipal}", "0.4 ${P.secs}", ""),
                )
                rows.forEachIndexed { i, (k, v, t) ->
                    KvRow(k, zebra(i), labelWidth = 96.dp) {
                        Column(Modifier.weight(1f)) {
                            Tx(v, Dm.t.s18, color = c.good)
                            if (t.isNotEmpty() && i == 1) Tx(t, Dm.t.s16, color = c.hl, align = TextAlign.End, modifier = Modifier.fillMaxWidth())
                        }
                        if (t.isNotEmpty() && i != 1) Tx(t, Dm.t.s16, color = c.hl)
                    }
                }
            }
        }

        H2Center(P.converter)
        var gh by remember { mutableStateOf("13") }
        var pl by remember { mutableStateOf("35") }
        var vp by remember { mutableStateOf("0") }
        var hh by remember { mutableStateOf("5") }
        var mm by remember { mutableStateOf("26") }
        var ss by remember { mutableStateOf("0") }
        fun num(s: String) = (s.replace(',', '.').toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
        FormCard {
            Tx(P.gpvToHms, Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) { FieldLabel(P.ghati); PInput(gh, { gh = it }, "hindutime_gh", number = true) }
                Column(Modifier.weight(1f)) { FieldLabel(P.pal); PInput(pl, { pl = it }, "hindutime_pl", number = true) }
                Column(Modifier.weight(1f)) { FieldLabel(P.vipal); PInput(vp, { vp = it }, "hindutime_vp", number = true) }
            }
            val t1 = Math.round(num(gh) * 14400 + num(pl) * 240 + num(vp) * 4)
            ResBox { Tx("${fnum(num(gh))} ${P.ghati} ${fnum(num(pl))} ${P.pal} ${fnum(num(vp))} ${P.vipal} = ${hmsOfTenths(t1)}", Dm.t.s18, color = c.good,
                align = TextAlign.Center, modifier = Modifier.tag("hindutime_gres")) }
            Tx(P.hmsToGpv, Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) { FieldLabel(P.hours); PInput(hh, { hh = it }, "hindutime_hh", number = true) }
                Column(Modifier.weight(1f)) { FieldLabel(P.mins); PInput(mm, { mm = it }, "hindutime_mm", number = true) }
                Column(Modifier.weight(1f)) { FieldLabel(P.secs); PInput(ss, { ss = it }, "hindutime_ss", number = true) }
            }
            val t2 = Math.round((num(hh) * 3600 + num(mm) * 60 + num(ss)) * 10)
            ResBox { Tx("${fnum(num(hh))} ${P.hours} ${fnum(num(mm))} ${P.mins} ${fnum(num(ss))} ${P.secs} = ${gpvOfTenths(t2)}", Dm.t.s18, color = c.good,
                align = TextAlign.Center, modifier = Modifier.tag("hindutime_hres")) }
        }

        H2Center(P.ishtkalFind)
        var ikDate by remember { mutableStateOf(today) }
        var ikMin by remember { mutableStateOf(nowMin) }
        FormCard {
            DateTimeFields(app, ikDate, ikMin, { ikDate = it }, { ikMin = it }, "hindutime_ik")
            val ik = rememberLoad(app, app.cityId, ikDate, ikMin) { vedicAt(app, ikDate, ikMin) }.get()
            ResBox {
                if (ik == null) Tx(S.dash, Dm.t.s18, color = c.mut) else {
                    val ten = (ik.m - ik.d.sunrise) * 600L
                    Tx(rich("${P.ishtkal}: " to null, gpvOfTenths(ten) to SpanStyle(fontWeight = FontWeight.Bold)), Dm.t.s18, color = c.good,
                        align = TextAlign.Center, modifier = Modifier.tag("hindutime_ikres"))
                    Tx(P.ikSub(hhmm(ik.d.sunrise), shortDate(ik.d.date), hmsOfTenths(ten)), Dm.t.s14, color = c.mut, align = TextAlign.Center)
                }
            }
        }
        Note(P.htNote)
    }
}

// ---------------------------------------------------------------------------------------------------------
// राशि चक्र (prototype RCH)
// ---------------------------------------------------------------------------------------------------------

private val SUN_C = Color(0xFFF2A90A)
private val MOON_C = Color(0xFF9FB4D6)
private val ELEM_C = listOf(Color(0x47E67828), Color(0x42469650), Color(0x4DDCBE32), Color(0x424682C8))
private fun elemOf(i: Int) = when (P.rashiData[i][2]) { "अग्नि" -> 0; "पृथ्वी" -> 1; "वायु" -> 2; else -> 3 }

class RcNow(val sun: Double, val moon: Double, val sankrantiDate: LocalDate?, val moonNext: String?)

private fun rcNow(app: AppState): RcNow? {
    val v = vedicAt(app, app.today(), app.nowMinutes())
    val sun = sunLon(app, v.d, v.m)
    val moon = moonLon(v.d, v.m) ?: ((v.d.moonSigns.first().index ?: 0) * 30 + 15.0)
    // Next sankranti: the Vedic day before the first sunrise with a new sun sign.
    var k = 1L; var sank: LocalDate? = null
    while (k < 35 && sank == null) {
        val x = try { app.repo.day(app.cityId, v.d.date.plusDays(k), null) } catch (e: Exception) { null } ?: break
        if (x.sunSignHi != v.d.sunSignHi) sank = x.date.minusDays(1)
        k++
    }
    val ms = F.at(v.d.moonSigns, v.m)
    val moonNext = ms?.end?.let { dhm(v.d.date, it, app.today()) }
    return RcNow(sun, moon, sank, moonNext)
}

@Composable
fun RChakraPage(app: AppState) {
    val c = Dm.c
    val now = rememberLoad(app, app.cityId, app.today(), app.nowMinutes()) { rcNow(app) }.get()
    var sel by remember(now == null) { mutableStateOf(now?.let { rashiOfLon(it.moon) } ?: 0) }
    ToolPage {
        if (now == null) { ErrorCard(onRetry = { app.reload++ }); return@ToolPage }
        val mr = rashiOfLon(now.moon); val sr = rashiOfLon(now.sun)
        val labels = mutableListOf<Pair<Offset, @Composable () -> Unit>>()
        for (i in 0 until 12) labels += pol(124f, i * 30 + 15.0) to { Tx(P.rashis[i], Dm.t.s14, color = c.tx, bold = true, maxLines = 1) }
        labels += Offset(150f, 142f) to { Tx(P.moonRashi, Dm.t.s12, color = c.mut, maxLines = 1) }
        labels += Offset(150f, 160f) to { Tx(P.rashis[mr], Dm.t.s16, color = c.hl, bold = true, maxLines = 1) }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Wheel(330.dp, { k ->
                for (i in 0 until 12) {
                    val p = sector(i * 30.0, 30.0, 92f, 146f, k)
                    drawPath(p, ELEM_C[elemOf(i)])
                    drawPath(p, c.bd, style = Stroke(1.5f * k))
                }
                val sp = sector(sel * 30.0, 30.0, 92f, 146f, k)
                drawPath(sp, c.hl, style = Stroke(3.5f * k))
                val cc = Offset(150f * k, 150f * k)
                drawCircle(c.card, 30f * k, cc); drawCircle(c.bd, 30f * k, cc, style = Stroke(1f * k))
                val a = pol(66f, now.sun); val b = pol(46f, now.moon)
                drawLine(SUN_C, cc, Offset(a.x * k, a.y * k), 2f * k)
                drawCircle(SUN_C, 9f * k, Offset(a.x * k, a.y * k)); drawCircle(Color(0xFF710600), 9f * k, Offset(a.x * k, a.y * k), style = Stroke(1.5f * k))
                drawLine(MOON_C, cc, Offset(b.x * k, b.y * k), 2f * k)
                drawCircle(MOON_C, 8f * k, Offset(b.x * k, b.y * k)); drawCircle(Color(0xFF335555), 8f * k, Offset(b.x * k, b.y * k), style = Stroke(1.5f * k))
            }, labels, onTap = { o ->
                val dx = o.x - 150f; val dy = o.y - 150f; val r = sqrt(dx * dx + dy * dy)
                if (r in 92f..146f) {
                    val ang = (Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 90 + 360) % 360
                    sel = (ang / 30).toInt() % 12
                }
            }, tag = "rchakra_wheel")
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.Center) {
            for ((t, col) in listOf(P.sun to SUN_C, P.moon to MOON_C)) {
                Row(Modifier.padding(horizontal = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(12.dp).clip(CircleShape).background(col)); Spacer(Modifier.width(6.dp))
                    Tx(t, Dm.t.s14, color = c.mut)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        CpCard {
            CpRow(P.sunNow, "${P.rashis[sr]} · ${dmsIn(now.sun)}", first = true)
            CpRow(P.nextSankranti, "${P.rashis[(sr + 1) % 12]} · ${now.sankrantiDate?.let { shortDate(it) } ?: S.dash}")
            CpRow(P.moonNow, "${P.rashis[mr]} · ${dmsIn(now.moon)}")
            CpRow(P.moonNext, "${P.rashis[(mr + 1) % 12]} · ${now.moonNext ?: S.dash}")
        }
        H2Center(P.chooseRashi)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (r in 0 until 3) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (cI in 0 until 4) {
                    val i = r * 4 + cI
                    val on = i == sel
                    Box(
                        Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp)).background(if (on) c.hlb else c.card)
                            .border(1.5.dp, if (on) Color.Transparent else c.bd, RoundedCornerShape(12.dp)).tag("rchakra_r_$i").clickable { sel = i },
                        contentAlignment = Alignment.Center,
                    ) { Tx(P.rashis[i], Dm.t.s16, color = if (on) c.onHl else c.tx, bold = on, maxLines = 1) }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        val rd = P.rashiData[sel]
        CpCard(P.rashiSpan(rd[0], sel * 30)) {
            CpRow(P.lord, rd[1], first = true)
            CpRow(P.element, rd[2])
            CpRow(P.nature, rd[3])
            CpRow(S.nakshatra, rd[4])
            CpRow(P.letters, rd[5])
        }
        Note(P.rcNote)
    }
}

// ---------------------------------------------------------------------------------------------------------
// पंचांग चक्र (prototype PCH)
// ---------------------------------------------------------------------------------------------------------

private val PC_C = listOf(Color(0x42E67828), Color(0x3D469650), Color(0x3D4682C8), Color(0x38B45AAA), Color(0x47DCBE32))

class PanchakInfo(val on: Boolean, val startDate: LocalDate, val start: Int, val end: Int, val base: LocalDate)

private fun panchakAround(app: AppState, v: VAt): PanchakInfo? {
    val t = v.d.date.toEpochDay() * 1440 + v.m
    val list = app.repo.events(app.cityId, v.d.date.minusDays(7), v.d.date.plusDays(40), app.stateCode, includePeriods = true)
        .filter { it.kind == EventKind.PANCHAK && it.period != null }
        .sortedBy { it.date.toEpochDay() * 1440 + it.period!!.start }
    val e = list.firstOrNull { it.date.toEpochDay() * 1440 + it.period!!.end > t } ?: return null
    val sp = e.period!!
    val s = e.date.toEpochDay() * 1440 + sp.start
    return PanchakInfo(s <= t, e.date.plusDays(Math.floorDiv(sp.start, 1440).toLong()), sp.start, sp.end, e.date)
}

@Composable
fun PChakraPage(app: AppState) {
    val c = Dm.c
    var date by remember { mutableStateOf(app.today()) }
    var minute by remember { mutableStateOf(app.nowMinutes()) }
    val v = rememberLoad(app, app.cityId, date, minute) { vedicAt(app, date, minute) }.get()
    val pk = rememberLoad(app, app.cityId, date, minute, "pk") { v?.let { panchakAround(app, it) } }.get()
    ToolPage {
        FormCard {
            CityField(app, "pchakra")
            DateTimeFields(app, date, minute, { date = it }, { minute = it }, "pchakra")
        }
        if (v == null) { Spacer(Modifier.height(12.dp)); ErrorCard(onRetry = { app.reload++ }); return@ToolPage }
        val d = v.d; val m = v.m
        val ti = F.at(d.tithis, m) ?: d.tithis.first()
        val nk = F.at(d.nakshatras, m) ?: d.nakshatras.first()
        val yg = F.at(d.yogas, m) ?: d.yogas.first()
        val kIdx = d.karanas.indexOfFirst { it === F.at(d.karanas, m) }.coerceAtLeast(0)
        val kr = d.karanas[kIdx]
        val krNext = d.karanas.getOrNull(kIdx + 1)
        val pada = F.at(d.nakshatraPadas, m)?.index
        val ms = F.at(d.moonSigns, m) ?: d.moonSigns.first()
        val parts = listOf(S.tithi to ti.name, S.vara to d.varaHi, S.nakshatra to nk.name, S.yoga to yg.name, S.karana to kr.name)
        val labels = mutableListOf<Pair<Offset, @Composable () -> Unit>>()
        parts.forEachIndexed { i, (k, value) ->
            val t = pol(100f, i * 72.0)
            labels += Offset(t.x, t.y - 9f) to { Tx(k, Dm.t.s12, color = c.mut, maxLines = 1) }
            labels += Offset(t.x, t.y + 11f) to { Tx(value, Dm.t.s14, color = c.tx, bold = true, maxLines = 1) }
        }
        labels += Offset(150f, 140f) to { Tx(P.panchang, Dm.t.s16, color = c.hl, bold = true, maxLines = 1) }
        labels += Offset(150f, 162f) to { Tx(shortDate(date), Dm.t.s12, color = c.mut, maxLines = 1) }
        Box(Modifier.fillMaxWidth().padding(top = 12.dp), contentAlignment = Alignment.Center) {
            Wheel(330.dp, { k ->
                for (i in 0 until 5) {
                    val p = sector(i * 72.0 - 36, 72.0, 46f, 146f, k)
                    drawPath(p, PC_C[i]); drawPath(p, c.bd, style = Stroke(1.5f * k))
                }
                val cc = Offset(150f * k, 150f * k)
                drawCircle(c.card, 46f * k, cc); drawCircle(c.bd, 46f * k, cc, style = Stroke(1f * k))
            }, labels, tag = "pchakra_wheel")
        }
        Spacer(Modifier.height(12.dp))
        CpCard {
            CpRow(S.tithi, ti.name, ti.end?.let { P.upTo(dhm(d.date, it, date)) }, first = true)
            CpRow(S.vara, d.varaHi, P.srss(hhmm(d.sunrise), hhmm(d.sunset)))
            CpRow(S.nakshatra, if (pada != null) "${nk.name} (पद $pada)" else nk.name, nk.end?.let { P.upTo(dhm(d.date, it, date)) })
            CpRow(S.yoga, yg.name, yg.end?.let { P.upTo(dhm(d.date, it, date)) })
            CpRow(S.karana, kr.name, kr.end?.let { if (krNext != null) P.karanThen(dhm(d.date, it, date), krNext.name) else P.upTo(dhm(d.date, it, date)) })
            CpRow(S.sunSign, d.sunSignHi)
            CpRow(S.moonSign, ms.name)
        }
        H2Center(S.panchak)
        CpCard {
            if (pk == null) Tx(S.dash, Dm.t.s16, color = c.mut) else {
                Tx(if (pk.on) P.panchakNow else P.panchakNotNow, Dm.t.s18, color = if (pk.on) c.bad else c.hd, bold = true,
                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp).tag("pchakra_pstate"))
                CpRow(if (pk.on) P.pStart else P.pNextStart, dhm(pk.base, pk.start, LocalDate.MIN), first = true)
                CpRow(P.pEnd, dhm(pk.base, pk.end, LocalDate.MIN))
                val type = P.panchakType[sun0(pk.startDate)]
                CpRow(P.pType, P.panchakName(type.first))
                Tx(type.second, Dm.t.s16, color = c.tx, modifier = Modifier.padding(top = 4.dp))
            }
            Tx(P.pcPanchakText, Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 10.dp, bottom = 6.dp))
        }
        Note(P.pcNote)
    }
}

// ---------------------------------------------------------------------------------------------------------
// संकल्प मंत्र (prototype SKS)
// ---------------------------------------------------------------------------------------------------------

@Composable
fun SankalpPage(app: AppState) {
    val c = Dm.c
    var date by remember { mutableStateOf(app.today()) }
    var minute by remember { mutableStateOf(app.nowMinutes()) }
    var village by remember { mutableStateOf("") }
    var trad by remember { mutableStateOf(0) }
    var name by remember { mutableStateOf("") }
    var gotra by remember { mutableStateOf("") }
    var dev by remember { mutableStateOf(0) }
    var work by remember { mutableStateOf(0) }
    val v = rememberLoad(app, app.cityId, date, minute) { vedicAt(app, date, minute) }.get()
    val stateHi = rememberLoad(app, app.cityId, "st") { app.city?.state?.let { s -> app.repo.states().firstOrNull { it.code == s }?.nameHi } }.get()
    ToolPage {
        FormCard {
            CityField(app, "sankalp")
            FieldLabel(P.village)
            PInput(village, { village = it }, "sankalp_village", P.villagePh)
            DateTimeFields(app, date, minute, { date = it }, { minute = it }, "sankalp")
            FieldLabel(P.samvTradition)
            PSelect(app, P.samvTradition, P.samvOpts, trad, { trad = it }, "sankalp_trad")
            FieldLabel(P.yourName)
            PInput(name, { name = it }, "sankalp_name", P.yourNamePh)
            FieldLabel(P.gotra)
            PInput(gotra, { gotra = it }, "sankalp_gotra", P.gotraPh)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) { FieldLabel(P.deity); PSelect(app, P.deity, P.deities.map { it.first }, dev, { dev = it }, "sankalp_dev") }
                Column(Modifier.weight(1f)) { FieldLabel(P.work); PSelect(app, P.work, P.works.map { it.first }, work, { work = it }, "sankalp_work") }
            }
        }
        if (v == null) { Spacer(Modifier.height(12.dp)); ErrorCard(onRetry = { app.reload++ }); return@ToolPage }
        val d = v.d; val m = v.m
        val ti = F.at(d.tithis, m) ?: d.tithis.first()
        val tIdx = ti.index ?: 1
        val tl = if (tIdx == 30) P.amaLoc else P.tithiLoc[(if (tIdx > 15) tIdx - 15 else tIdx) - 1]
        val paksha = if (tIdx > 15) "कृष्ण" else "शुक्ल"
        val nk = (F.at(d.nakshatras, m) ?: d.nakshatras.first()).name
        val yg = (F.at(d.yogas, m) ?: d.yogas.first()).name
        val kr = (F.at(d.karanas, m) ?: d.karanas.first()).name
        val moonR = (F.at(d.moonSigns, m) ?: d.moonSigns.first()).name
        val north = d.vikramSamvat.nameHi
        val ni = P.samvatsaras.indexOf(north)
        val samv = when (trad) {
            0 -> north
            1 -> if (ni >= 0) P.samvatsaras[(ni + 59) % 60] else north
            else -> d.shakaSamvat.nameHi
        }
        val masa = F.masa(d, app.amanta)
        val ayana = d.ayanaHi + "े"
        val dv = P.deities[dev].second; val km = P.works[work].second
        val vil = village.trim().ifEmpty { d.city.nameHi }
        val nm = name.trim().ifEmpty { "............" }; val gt = gotra.trim().ifEmpty { "............" }
        val hl = SpanStyle(color = c.hl, fontWeight = FontWeight.Bold)
        val parts = listOf<Pair<String, SpanStyle?>>(
            "ॐ विष्णुर्विष्णुर्विष्णुः। श्रीमद्भगवतो महापुरुषस्य विष्णोराज्ञया प्रवर्तमानस्य अद्य ब्रह्मणोऽह्नि द्वितीये परार्धे श्रीश्वेतवाराहकल्पे वैवस्वतमन्वन्तरे अष्टाविंशतितमे कलियुगे कलिप्रथमचरणे भूर्लोके जम्बूद्वीपे भारतवर्षे भरतखण्डे आर्यावर्तैकदेशे " to null,
            (stateHi ?: S.india) to hl, " प्रदेशे " to null, vil to hl, " नाम्नि नगरे (ग्रामे वा) " to null, samv to hl, " नाम संवत्सरे " to null,
            ayana to hl, " " to null, d.rituHi to hl, " ऋतौ " to null, masa to hl, " मासे " to null, paksha to hl, "पक्षे " to null,
            tl to hl, " तिथौ " to null, P.varaLoc[sun0(d.date)] to hl, " " to null, nk to hl, " नक्षत्रे " to null, yg to hl, " योगे " to null,
            kr.replace(" (भद्रा)", "") to hl, " करणे " to null, moonR to hl, " राशिस्थिते चन्द्रे " to null, d.sunSignHi to hl,
            " राशिस्थिते सूर्ये शेषेषु ग्रहेषु यथायथं राशिस्थानस्थितेषु सत्सु एवं ग्रहगुणविशेषणविशिष्टायां शुभपुण्यतिथौ " to null,
            gt to hl, " गोत्रोत्पन्नः " to null, nm to hl,
            " अहं मम आत्मनः श्रुतिस्मृतिपुराणोक्तफलप्राप्त्यर्थं सकलदुरितक्षयपूर्वकं सर्वाभीष्टसिद्ध्यर्थं " to null, dv to hl, "प्रीत्यर्थं " to null,
            dv + km to hl, " करिष्ये।" to null,
        )
        val plain = parts.joinToString("") { it.first }
        Spacer(Modifier.height(14.dp))
        CpCard(P.yourSankalp) {
            Tx(rich(*parts.toTypedArray()), Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.8f), color = c.tx,
                modifier = Modifier.padding(bottom = 8.dp).tag("sankalp_text"))
        }
        Spacer(Modifier.height(14.dp))
        BigButton(P.copySankalp, "sankalp_copy") { app.platform.copy(plain); app.toast(P.copied) }
        Spacer(Modifier.height(14.dp))
        CpCard(P.usedPanchang) {
            CpRow(P.vsShaka, "${d.vikramSamvat.year} / ${d.shakaSamvat.year}", first = true)
            CpRow(S.samvatsara, samv)
            CpRow(P.ayanRitu, "${d.ayanaHi} / ${d.rituHi}")
            CpRow(P.masa, masa + if (app.amanta) P.amantaTag else P.purnimantaTag)
            CpRow(S.tithi, ti.name)
            CpRow(P.nyk, "$nk / $yg / $kr")
            CpRow(P.sunMoonRashi, "${d.sunSignHi} / $moonR")
            Tx(rich(P.vidhi to SpanStyle(fontWeight = FontWeight.Bold), P.vidhiText to null), Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 8.dp, bottom = 6.dp))
            if (d.adhika) Tx(P.adhikNote, Dm.t.s14, color = c.mut, modifier = Modifier.padding(bottom = 6.dp))
        }
        Note(P.skNote)
    }
}
