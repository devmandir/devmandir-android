package com.devmandir.app.ui.area.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.components.Hon
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.rich
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm

private object RtState {
    var cat by mutableStateOf(TS.all)
    var query by mutableStateOf("")
    /** ringtone index -> where it is set (TS.rtTargets first value); saved in prefs "tools_rt_set". */
    var set by mutableStateOf<Map<Int, String>?>(null)
    var applied: Route? = null
}

private fun rtSet(app: AppState): Map<Int, String> = RtState.set ?: (app.prefs.get("tools_rt_set")?.split(',')
    ?.mapNotNull { e -> e.split('=').takeIf { it.size == 2 }?.let { (k, v) -> k.toIntOrNull()?.let { it to v } } }?.toMap() ?: emptyMap())
    .also { RtState.set = it }

private fun saveRt(app: AppState, m: Map<Int, String>) {
    RtState.set = m
    app.prefs.put("tools_rt_set", m.entries.joinToString(",") { "${it.key}=${it.value}" })
}

/** भक्ति रिंगटोन (prototype #v-ringtone). Route arg = a search text (global search passes the ringtone name). */
@Composable
fun RingtoneScreen(app: AppState, route: Route) {
    val c = Dm.c
    if (RtState.applied !== route) { RtState.applied = route; RtState.query = route.arg ?: ""; RtState.cat = TS.all }
    PlayerClock()
    val set = rtSet(app)
    val cats = listOf(TS.all) + TS.ringtones.map { it[0] }.distinct()
    val q = RtState.query.trim()
    val shown = TS.ringtones.indices.filter { i ->
        val r = TS.ringtones[i]
        if (q.isNotEmpty()) "${r[0]} ${r[1]} ${r[2]}".contains(q, ignoreCase = true) else RtState.cat == TS.all || r[0] == RtState.cat
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
        SearchBox(RtState.query, { RtState.query = it }, TS.rtSearch, "rt_search",
            Modifier.padding(start = Dm.s.page, end = Dm.s.page, top = 10.dp), height = 50.dp, radius = 26.dp, shadow = true)
        if (q.isNotEmpty()) SearchResultLine(shown.size, q, Modifier.padding(horizontal = Dm.s.page + 4.dp))
        PillRow(cats.map { Hon.deity(it) }, if (q.isEmpty()) cats.indexOf(RtState.cat) else -1, { RtState.cat = cats[it]; RtState.query = "" }, "rt_cat",
            Modifier.padding(top = 6.dp))
        Column(Modifier.padding(horizontal = Dm.s.page)) {
            if (shown.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(top = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Tx(TS.rtNone(q), Dm.t.s16, color = c.mut, align = TextAlign.Center)
                    Spacer(Modifier.height(10.dp))
                    Fab(TS.rtRequest, "rt_request") { app.toast(TS.rtRequested) }
                }
            }
            shown.forEach { i -> RtRow(app, i, set[i]) }
            ToolNote(TS.rtNote)
        }
    }
}

@Composable
private fun RtRow(app: AppState, i: Int, setAs: String?) {
    val c = Dm.c
    val r = TS.ringtones[i]
    val cur = Player.current
    val mine = cur != null && cur.src == "rt" && cur.id == i
    val on = mine && Player.playing
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier.padding(top = 10.dp).fillMaxWidth().heightIn(min = 74.dp)
            .let { if (!c.dark) it.softShadow(shape, if (on) 6.dp else 3.dp) else it }.clip(shape)
            .background(if (c.dark) Color(0xFF301D0F) else c.card)
            .border(1.dp, if (on) Color(0xFFE3B65A) else if (c.dark) Color(0xFF624424) else Color(0xFFE6D5B2), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(46.dp).softShadow(CircleShape, 3.dp).clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFFD4570A), Color(0xFF9A2E0A)))).testTag("rt_play_$i")
                .clickable {
                    if (mine) Player.toggle()
                    else Player.start(listOf(PlayItem(r[1], "${Hon.deity(r[0])} · ${r[2]}", 20, "rt", i)), 0)
                },
            contentAlignment = Alignment.Center,
        ) { if (on) PauseIcon(Color.White) else DmIcon(Ic.Play, tint = Color.White, size = 22.dp) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Tx(r[1], Dm.t.s18, color = c.hl, bold = true, maxLines = 1)
            val tagWord = setAs?.let { s -> TS.rtTargets.firstOrNull { it.first == s }?.third }
            if (tagWord != null) Tx(rich("${Hon.deity(r[0])} · ${r[2]} · ${TS.sec20} · " to null,
                tagWord to androidx.compose.ui.text.SpanStyle(color = c.good, fontWeight = FontWeight.Bold)), Dm.t.s14, color = c.mut, maxLines = 1)
            else Tx("${Hon.deity(r[0])} · ${r[2]} · ${TS.sec20}", Dm.t.s14, color = c.mut, maxLines = 1)
            if (on) {
                Box(Modifier.padding(top = 4.dp).fillMaxWidth().height(4.dp).clip(RoundedCornerShape(3.dp)).background(c.pill)) {
                    Box(Modifier.fillMaxWidth(Player.pct.coerceIn(0f, 100f) / 100f).height(4.dp)
                        .background(Brush.horizontalGradient(listOf(Color(0xFFF2C94C), Color(0xFFD4570A)))))
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        val bshape = RoundedCornerShape(20.dp)
        Box(
            Modifier.clip(bshape).background(if (setAs != null) Color(0xFF168A47) else if (c.dark) c.hlb else Color.Transparent)
                .border(1.dp, if (setAs != null) Color(0xFF168A47) else if (c.dark) Color(0xFFC4481E) else c.hl, bshape).testTag("rt_set_$i")
                .clickable { openRtSheet(app, i) }.padding(horizontal = 9.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) { Tx(if (setAs != null) TS.setChange else TS.set, Dm.t.s14, color = if (setAs != null) Color.White else if (c.dark) c.onHl else c.hl, bold = true, maxLines = 1) }
    }
}

/** "लगाएँ" sheet (prototype rtSheet): call / message / alarm, remove when set, cancel. */
private fun openRtSheet(app: AppState, i: Int) {
    app.sheet = Sheet.Custom("rt_set") { a ->
        val c = Dm.c
        val name = TS.ringtones[i][1]
        val cur = rtSet(a)[i]
        Column(Modifier.fillMaxWidth()) {
            Tx(name, Dm.t.s20, color = c.hl, bold = true, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Tx(if (cur != null) TS.rtNow(cur) else TS.rtWhere, Dm.t.s14, color = c.mut, align = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 4.dp))
            val icons = listOf(Ic.Chat, Ic.Bell, Ic.Time)
            TS.rtTargets.forEachIndexed { k, (value, text, _) ->
                SheetOption(text, "rt_opt_$k", icon = icons[k], current = cur == value) {
                    saveRt(a, rtSet(a) + (i to value))
                    a.sheet = null
                    a.toast(TS.rtSetToast(name, value))
                }
            }
            if (cur != null) SheetOption(TS.rtRemove, "rt_remove", icon = Ic.Trash, center = true) {
                saveRt(a, rtSet(a) - i)
                a.sheet = null
                a.toast(TS.rtRemoved(name))
            }
            SheetOption(TS.cancel, "rt_cancel", center = true, plain = true) { a.sheet = null }
        }
    }
}

@Composable
private fun SheetOption(text: String, tag: String, icon: Ic? = null, current: Boolean = false, center: Boolean = false,
                        plain: Boolean = false, onClick: () -> Unit) {
    val c = Dm.c
    Row(
        Modifier.padding(top = 8.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(if (plain) Color.Transparent else c.soft)
            .testTag(tag).clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (center) androidx.compose.foundation.layout.Arrangement.Center else androidx.compose.foundation.layout.Arrangement.Start,
    ) {
        if (icon != null) { DmIcon(icon, tint = c.hl, size = 22.dp); Spacer(Modifier.width(10.dp)) }
        Tx(text, Dm.t.s18, color = if (plain) c.mut else c.tx, maxLines = 1, modifier = if (center) Modifier else Modifier.weight(1f))
        if (current) Tx(TS.rtCurrent, Dm.t.s14, color = c.good, bold = true, maxLines = 1)
    }
}
