package com.devmandir.app.ui.area.tools

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.Route
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm

/**
 * जाप माला state (prototype J = {i, c, m, t, v}), saved per day in prefs "tools_jaap" as
 * "date;mantra;count;malas;total;vibration".
 */
private class JaapState(var i: Int = 0, var c: Int = 0, var m: Int = 0, var t: Int = 0, var v: Boolean = true)

private fun loadJaap(app: AppState): JaapState {
    val p = app.prefs.get("tools_jaap")?.split(';') ?: return JaapState()
    if (p.size < 6 || p[0] != app.today().toString()) return JaapState(v = p.getOrNull(5) != "0")
    return JaapState(p[1].toIntOrNull() ?: 0, p[2].toIntOrNull() ?: 0, p[3].toIntOrNull() ?: 0, p[4].toIntOrNull() ?: 0, p[5] != "0")
}

private fun saveJaap(app: AppState, s: JaapState) {
    app.prefs.put("tools_jaap", listOf(app.today().toString(), s.i, s.c, s.m, s.t, if (s.v) 1 else 0).joinToString(";"))
}

/** जाप माला (prototype #v-jaap). Route arg = mantra index to start with (home "जाप माला" passes 5). */
@Composable
fun JaapScreen(app: AppState, route: Route) {
    val c = Dm.c
    var ver by remember { mutableStateOf(0) }
    val s = remember {
        loadJaap(app).also { st -> route.arg?.toIntOrNull()?.takeIf { it in TS.mantras.indices && it != st.i }?.let { st.i = it; st.c = 0; saveJaap(app, st) } }
    }
    var audio by remember { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { audio = false } }
    fun changed() { saveJaap(app, s); ver++ }
    if (ver < 0) return // reads ver: a change redraws the page
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
        H2l(TS.chooseMantra, Modifier.padding(start = Dm.s.page))
        PillRow(TS.mantras, s.i, {
            s.i = it; s.c = 0; changed()
            if (audio) app.toast(TS.audioSample)
        }, "jaap_m")
        Column(Modifier.padding(horizontal = Dm.s.page)) {
            // counter card
            val cardShape = RoundedCornerShape(24.dp)
            Column(
                Modifier.padding(top = 10.dp).fillMaxWidth().clip(cardShape)
                    .background(if (c.dark) Color(0xFF39240C) else Color(0xFFF5E8DB))
                    .border(1.dp, if (c.dark) Color(0xFF8A5A0B) else Color(0xFFB65A00), cardShape)
                    .padding(horizontal = 14.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val ringBg = c.pill
                val ringFg = c.hl
                Box(
                    Modifier.size(220.dp).softShadow(CircleShape, 6.dp).clip(CircleShape).background(c.card).testTag("jaap_count")
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            s.c++; s.t++
                            if (s.c >= 108) {
                                s.c = 0; s.m++
                                if (s.v) app.platform.vibrate(180)
                                app.toast(TS.malaDone(s.m))
                            } else if (s.v) app.platform.vibrate(12)
                            changed()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    val frac = s.c / 108f
                    Canvas(Modifier.size(210.dp)) {
                        val w = 10.dp.toPx()
                        val inset = w / 2
                        drawArc(ringBg, 0f, 360f, false, Offset(inset, inset), Size(size.width - w, size.height - w), style = Stroke(w))
                        if (frac > 0f) drawArc(ringFg, -90f, 360f * frac, false, Offset(inset, inset), Size(size.width - w, size.height - w),
                            style = Stroke(w, cap = StrokeCap.Round))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Tx("${s.c}", Dm.t.px(44f, 1.05f, 1f), color = c.hl, bold = true, maxLines = 1)
                        Tx(TS.of108, Dm.t.s16, color = c.mut, maxLines = 1)
                    }
                }
                Tx(TS.mantras[s.i], Dm.t.s20.copy(lineHeight = Dm.t.size(20) * 1.5f), color = c.tx, bold = true, align = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
                Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Stat("${s.m}", TS.malas, Modifier.weight(1f).testTag("jaap_malas"))
                    Stat("${s.t}", TS.todayTotal, Modifier.weight(1f).testTag("jaap_total"))
                }
            }
            Fab(if (audio) TS.stopMantra else TS.playMantra, "jaap_audio", Modifier.padding(top = 16.dp), icon = if (audio) Ic.X else Ic.Play,
                radius = 26.dp) {
                if (audio) { audio = false; app.toast(TS.mantraStopped) }
                else { audio = true; app.toast(TS.audioSample) }
            }
            Row(Modifier.padding(top = 13.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Btn2(TS.reset, "jaap_reset", Modifier.weight(1f), icon = Ic.Reset) { s.c = 0; changed(); app.toast(TS.resetDone) }
                Btn2(TS.vib(s.v), "jaap_vib", Modifier.weight(1f), icon = Ic.Bell) { s.v = !s.v; changed() }
            }
            ToolNote(TS.jaapNote)
        }
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    val c = Dm.c
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(c.card).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Tx(value, Dm.t.s24, color = c.hl, bold = true, maxLines = 1)
        Tx(label, Dm.t.s14, color = c.mut, maxLines = 1)
    }
}
