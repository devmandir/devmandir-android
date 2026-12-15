package com.devmandir.app.ui.area.tools

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * दिशा यंत्र (prototype #v-compass). "दिशा यंत्र चालू करें" starts the phone's heading sensor
 * (app.headingSource); the dial then turns with the phone (Ami, 15 Dec: it did not work before).
 * A phone with no compass sensor gets the prototype's sample mode: a slider turns the dial.
 * States: 0 = waiting for the button, 1 = starting, 2 = sample mode (slider), 3 = live sensor.
 */
@Composable
fun CompassScreen(app: AppState) {
    val c = Dm.c
    var mode by remember { mutableStateOf(0) }
    var heading by remember { mutableStateOf(0f) }
    var moved by remember { mutableStateOf(false) }
    if (mode == 1 || mode == 3) {
        DisposableEffect(Unit) {
            val src = app.headingSource
            val stop = src?.invoke { h ->
                if (h == null) mode = 2 else { heading = h; moved = true; if (mode == 1) mode = 3 }
            }
            if (src == null) mode = 2
            onDispose { stop?.invoke() }
        }
    }
    // No reading within a few seconds (sensor present but silent): fall back to the slider.
    LaunchedEffect(mode) { if (mode == 1) { delay(3000); if (mode == 1) mode = 2 } }
    val k = ((heading / 45f).roundToInt()) % 8
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = Dm.s.page, end = Dm.s.page, bottom = 24.dp)) {
        Box(Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = Alignment.Center) {
            Dial(heading, k)
        }
        Tx(when (mode) { 0 -> TS.cpAsk; 1 -> TS.cpStarting; 3 -> TS.cpLive; else -> TS.cpNoSensor }, Dm.t.s14, color = c.mut, align = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 12.dp).testTag("compass_status"))
        if (mode == 0) Fab(TS.cpStart, "compass_start", Modifier.padding(top = 14.dp), radius = 26.dp) { mode = 1 }
        if (mode == 2) DegreeSlider(heading, Modifier.padding(top = 10.dp)) { heading = it; moved = true }
        CpCard(Modifier.padding(top = 14.dp)) {
            Tx(TS.cpWhere, Dm.t.s18, color = c.hl, bold = true)
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Tx(TS.cpLord, Dm.t.s16, color = c.mut, modifier = Modifier.weight(1f))
                Tx(if (moved) TS.dirs[k].second else "—", Dm.t.s16, color = c.tx, bold = true, align = TextAlign.End)
            }
            if (moved) Tx(TS.dirs[k].third, Dm.t.s16.copy(lineHeight = Dm.t.size(16) * 1.6f), color = c.tx)
        }
        CpCard(Modifier.padding(top = 14.dp)) {
            Tx(TS.cpTipsTitle, Dm.t.s18, color = c.hl, bold = true)
            Tx(TS.cpTips, Dm.t.s16.copy(lineHeight = Dm.t.size(16) * 1.6f), color = c.tx, modifier = Modifier.padding(top = 4.dp))
        }
        ToolNote(TS.cpNote)
    }
}

@Composable
private fun CpCard(modifier: Modifier, content: @Composable () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier.fillMaxWidth().let { if (!c.dark) it.softShadow(shape, 3.dp) else it }.clip(shape).background(c.card)
            .border(1.dp, c.bd, shape).padding(horizontal = 16.dp, vertical = 14.dp)
    ) { content() }
}

/** The dial: a 300-unit drawing as the prototype's SVG, ring turned by -heading, names kept upright. */
@Composable
private fun Dial(heading: Float, k: Int) {
    val c = Dm.c
    val dialDp = 304.dp
    val u = dialDp / 300f
    Box(Modifier.size(dialDp)) {
        Canvas(Modifier.fillMaxSize()) {
            val s = size.width / 300f
            drawCircle(c.card, 146f * s, Offset(150f * s, 150f * s))
            drawCircle(c.bd, 146f * s, Offset(150f * s, 150f * s), style = Stroke(2f * s))
            rotate(-heading, Offset(150f * s, 150f * s)) {
                var a = 0
                while (a < 360) {
                    val long = a % 30 == 0
                    val r1 = if (long) 122f else 130f
                    val rad = Math.toRadians(a.toDouble())
                    val p1 = Offset((150 + r1 * sin(rad)).toFloat() * s, (150 - r1 * cos(rad)).toFloat() * s)
                    val p2 = Offset((150 + 140 * sin(rad)).toFloat() * s, (150 - 140 * cos(rad)).toFloat() * s)
                    drawLine(if (long) c.tx else c.mut, p1, p2, strokeWidth = (if (long) 2f else 1.2f) * s, cap = StrokeCap.Butt)
                    a += 5
                }
            }
            val p = Path().apply { moveTo(150f * s, 2f * s); lineTo(136f * s, 28f * s); lineTo(164f * s, 28f * s); close() }
            drawPath(p, c.hl)
        }
        // direction names, placed on the turned ring but upright
        TS.dirs.forEachIndexed { i, d ->
            val a = Math.toRadians((i * 45 - heading).toDouble())
            val r = if (i % 2 == 1) 100f else 86f
            val x = 150 + r * sin(a)
            val y = 150 - r * cos(a)
            val w = 90f
            val h = 30f
            Box(
                Modifier.offset(u * (x - w / 2).toFloat(), u * (y - h / 2).toFloat()).size(u * w, u * h),
                contentAlignment = Alignment.Center,
            ) {
                if (i % 2 == 0) Tx(d.first, Dm.t.px(20f, 1.1f, 1f), color = c.hl, bold = true, maxLines = 1)
                else Tx(d.first, Dm.t.px(13f, 1.1f, 1f), color = c.mut, bold = true, maxLines = 1)
            }
        }
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Tx("${heading.roundToInt() % 360}°", Dm.t.px(44f, 1.1f, 1f), color = c.tx, bold = true, maxLines = 1,
                modifier = Modifier.testTag("compass_deg"))
            Tx(TS.dirs[k].first, Dm.t.s18, color = c.hl, bold = true, maxLines = 1)
            if (TS.dirSub[k].isNotEmpty()) Tx("(${TS.dirSub[k]})", Dm.t.s14, color = c.mut, maxLines = 1)
        }
    }
}

/** Plain 0..359 slider (the prototype's range input in sample mode). */
@Composable
private fun DegreeSlider(value: Float, modifier: Modifier, onChange: (Float) -> Unit) {
    val c = Dm.c
    var width by remember { mutableStateOf(1) }
    fun at(x: Float) = (x / width.coerceAtLeast(1) * 359f).coerceIn(0f, 359f)
    BoxWithConstraints(
        modifier.fillMaxWidth().height(36.dp).testTag("compass_slider").onSizeChanged { width = it.width }
            .pointerInput(Unit) { detectTapGestures { onChange(at(it.x)) } }
            .pointerInput(Unit) { detectHorizontalDragGestures { ch, _ -> onChange(at(ch.position.x)) } },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(c.pill))
        Box(Modifier.fillMaxWidth(value / 359f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(c.hlb))
        val knob = 22.dp
        Box(
            Modifier.offset { IntOffset(((width - knob.roundToPx()) * value / 359f).roundToInt(), 0) }
                .size(knob).clip(CircleShape).background(c.hlb).border(2.dp, c.card, CircleShape)
        )
    }
}
