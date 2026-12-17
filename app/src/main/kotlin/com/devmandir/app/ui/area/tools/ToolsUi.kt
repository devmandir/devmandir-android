package com.devmandir.app.ui.area.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm
import kotlinx.coroutines.delay

/* Small building blocks of the tools area pages (prototype classes .set .pl .h2l .srch .ltr .sw .note). */

/** Prototype .set row: icon (24, --hl), bold title (--hl 18) and sub (--mut 14), optional › ; bottom border. */
@Composable
internal fun SetRow(
    icon: Ic?,
    title: String,
    sub: String,
    chevron: Boolean = false,
    border: Boolean = true,
    tag: String? = null,
    iconText: String? = null,
    art: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val c = Dm.c
    Column {
        Row(
            Modifier.fillMaxWidth().let { if (tag != null) it.testTag(tag) else it }
                .let { if (onClick != null) it.clickable(onClick = onClick) else it }
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val pic = art?.let { com.devmandir.app.ui.components.img(it) }
            Box(Modifier.width(if (pic != null) 52.dp else 38.dp), contentAlignment = Alignment.CenterStart) {
                if (pic != null) androidx.compose.foundation.Image(pic, null, Modifier.size(40.dp))
                else if (iconText != null) Tx(iconText, Dm.t.s20, color = c.hl, modifier = Modifier.width(26.dp), align = TextAlign.Center)
                else if (icon != null) DmIcon(icon, tint = c.hl, size = 24.dp)
            }
            Column(Modifier.weight(1f)) {
                Tx(title, Dm.t.s18, color = c.hl, maxLines = 1)
                if (sub.isNotEmpty()) Tx(sub, Dm.t.s14, color = c.mut, maxLines = 2)
            }
            if (chevron) DmIcon(Ic.Fwd, tint = c.hl, size = 22.dp)
        }
        if (border) Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
    }
}

/** Card of rows (prototype .card around .set rows). */
@Composable
internal fun RowsCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier.fillMaxWidth().softShadow(shape, 3.dp).clip(shape).background(c.card).border(1.dp, c.bd, shape)
    ) { content() }
}

/** Section heading with a gold bar at left (prototype .h2l). */
@Composable
internal fun H2l(text: String, modifier: Modifier = Modifier) {
    val c = Dm.c
    Row(modifier.padding(start = 2.dp, top = 18.dp, bottom = 8.dp).height(24.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(Color(0xFFC9A227)))
        Spacer(Modifier.width(10.dp))
        Tx(text, Dm.t.s18.copy(lineHeight = Dm.t.size(18) * 1.2f), color = if (c.dark) c.hl else c.hd, bold = true, maxLines = 1)
    }
}

/** Horizontal pills (prototype .pills .pl): scrolls sideways, edge to edge. */
@Composable
internal fun PillRow(
    items: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier,
    selectedBold: Boolean = false,
) {
    Row(
        modifier.fillMaxWidth().padding(top = 6.dp).horizontalScroll(rememberScrollState()).padding(horizontal = Dm.s.page),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEachIndexed { i, s -> Pill(s, i == selected, Modifier.testTag("${tagPrefix}_$i"), selectedBold) { onSelect(i) } }
    }
}

@Composable
internal fun Pill(text: String, on: Boolean, modifier: Modifier = Modifier, bold: Boolean = false, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier.height(44.dp).clip(shape).background(if (on) c.hlb else c.card).border(1.dp, if (on) c.hlb else c.bd, shape)
            .clickable(onClick = onClick).padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) { Tx(text, Dm.t.s16, color = if (on) c.onHl else c.tx, bold = bold && on, maxLines = 1) }
}

/** Search field (prototype .srch / .rtsr) with a clear ✕ when there is text. */
@Composable
internal fun SearchBox(
    value: String,
    onChange: (String) -> Unit,
    hint: String,
    tag: String,
    modifier: Modifier = Modifier,
    height: Dp = 50.dp,
    radius: Dp = 14.dp,
    shadow: Boolean = false,
) {
    val c = Dm.c
    val shape = RoundedCornerShape(radius)
    Row(
        modifier.fillMaxWidth().height(height).let { if (shadow && !c.dark) it.softShadow(shape, 3.dp) else it }
            .clip(shape).background(c.card).border(if (shadow) 1.5.dp else 1.dp, c.bd, shape).padding(start = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DmIcon(Ic.Search, tint = c.hl, size = 22.dp)
        Spacer(Modifier.width(14.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Tx(hint, Dm.t.s16, color = if (c.dark) Color(0xFF8C7C63) else Color(0xFFA99A83), maxLines = 1)
            BasicTextField(value, onChange, Modifier.fillMaxWidth().testTag(tag), singleLine = true,
                textStyle = Dm.t.s16.copy(color = c.tx), cursorBrush = SolidColor(c.hl))
        }
        if (value.isNotEmpty()) {
            Box(
                Modifier.size(30.dp).clip(CircleShape).background(c.pill).testTag("${tag}_clear").clickable { onChange("") },
                contentAlignment = Alignment.Center,
            ) { DmIcon(Ic.X, tint = c.hl, size = 14.dp, stroke = 2.4f) }
        }
    }
}

/** Line under a search box: "N नतीजे मिले · “q”" (prototype .sres). */
@Composable
internal fun SearchResultLine(n: Int, q: String, modifier: Modifier = Modifier) {
    val c = Dm.c
    val shape = RoundedCornerShape(12.dp)
    Box(modifier.fillMaxWidth().padding(top = 14.dp).clip(shape).background(c.soft).border(1.dp, c.bd, shape).padding(horizontal = 12.dp, vertical = 8.dp)) {
        if (n > 0) Tx(com.devmandir.app.ui.components.rich("$n" to com.devmandir.app.ui.components.bold(c.hl), " नतीजे मिले · “$q”" to null), Dm.t.s14, color = c.mut)
        else Tx(com.devmandir.app.ui.components.rich("कुछ नहीं मिला" to com.devmandir.app.ui.components.bold(c.bad), " · “$q”" to null), Dm.t.s14, color = c.mut)
    }
}

/** Letter in a circle (prototype .ltr). */
@Composable
internal fun Letter(text: String, size: Dp = 44.dp, fill: Color? = null) {
    val c = Dm.c
    Box(
        Modifier.size(size).clip(CircleShape).background(fill ?: c.card).border(1.dp, c.bd, CircleShape),
        contentAlignment = Alignment.Center,
    ) { Tx(text, Dm.t.s18, color = c.hl, bold = true, maxLines = 1) }
}

/** Switch (prototype .sw, green when on). */
@Composable
internal fun DmSwitch(on: Boolean, tag: String, onToggle: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(15.dp)
    Box(
        Modifier.width(52.dp).height(30.dp).clip(shape)
            .background(if (on) Brush.verticalGradient(listOf(Color(0xFF2FB566), Color(0xFF168A47))) else SolidColor(c.pill))
            .border(2.dp, if (on) Color(0xFF168A47) else c.bd, shape).testTag(tag).clickable(onClick = onToggle),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.offset(x = if (on) 25.dp else 3.dp).size(20.dp).clip(CircleShape).background(if (on) Color.White else c.mut))
    }
}

/** Small muted centred note (prototype .note). */
@Composable
internal fun ToolNote(text: String, modifier: Modifier = Modifier) {
    Tx(text, Dm.t.s12, color = Dm.c.mut, align = TextAlign.Center, modifier = modifier.fillMaxWidth().padding(top = 16.dp))
}

/** Big orange button (prototype .fab): radius 14, height 52. */
@Composable
internal fun Fab(
    text: String,
    tag: String,
    modifier: Modifier = Modifier,
    icon: Ic? = null,
    fill: Color? = null,
    radius: Dp = 14.dp,
    height: Dp = 52.dp,
    style: TextStyle? = null,
    onClick: () -> Unit,
) {
    val c = Dm.c
    val shape = RoundedCornerShape(radius)
    Row(
        modifier.fillMaxWidth().heightIn(min = height).let { if (!c.dark) it.softShadow(shape, 2.dp) else it }.clip(shape)
            .background(fill ?: c.hlb).testTag(tag).clickable(onClick = onClick).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) { DmIcon(icon, tint = Color.White, size = 22.dp); Spacer(Modifier.width(10.dp)) }
        Tx(text, style ?: Dm.t.s18, color = if (fill != null) Color.White else c.onHl, bold = true, maxLines = 1)
    }
}

/** Outlined button (prototype .btn2): 1.5dp --hl border, radius 14, height 48. */
@Composable
internal fun Btn2(text: String, tag: String, modifier: Modifier = Modifier, icon: Ic? = null, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(26.dp)
    // dark: filled (prototype :root[data-theme="dark"] .btn2)
    val fg = if (c.dark) c.onHl else c.hl
    Row(
        modifier.fillMaxWidth().heightIn(min = 52.dp).clip(shape).background(if (c.dark) c.hlb else c.card)
            .border(1.5.dp, if (c.dark) Color(0xFFC4481E) else c.hl, shape)
            .testTag(tag).clickable(onClick = onClick).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) { DmIcon(icon, tint = fg, size = 22.dp); Spacer(Modifier.width(10.dp)) }
        Tx(text, Dm.t.s18, color = fg, bold = true, maxLines = 1)
    }
}

/* ---------------- mini music player (prototype #mp) ---------------- */

/** One item of the player queue. [src] "rt" = a ringtone preview (no bar, the ringtone row shows progress). */
internal class PlayItem(val title: String, val sub: String, val seconds: Int, val src: String = "", val id: Int = -1)

/** The prototype's sample player: a timer that runs through the queue; nothing is really played yet. */
internal object Player {
    var queue by mutableStateOf<List<PlayItem>>(emptyList())
    var index by mutableStateOf(0)
    var playing by mutableStateOf(false)
    var pct by mutableStateOf(0f)

    val current: PlayItem? get() = queue.getOrNull(index)

    fun start(q: List<PlayItem>, i: Int) { queue = q; index = i.coerceIn(0, (q.size - 1).coerceAtLeast(0)); pct = 0f; playing = q.isNotEmpty() }
    fun toggle() { if (queue.isNotEmpty()) playing = !playing }
    fun next() { if (queue.isEmpty()) return; index = (index + 1) % queue.size; pct = 0f; playing = true }
    fun prev() { if (queue.isEmpty()) return; if (pct <= 8f) index = (index - 1 + queue.size) % queue.size; pct = 0f; playing = true }
    fun close() { queue = emptyList(); playing = false; pct = 0f; index = 0 }

    /** One 200 ms step (as mpTick). */
    fun tick() {
        val c = current ?: return
        pct += 100f / (c.seconds.coerceAtLeast(1) * 5)
        if (pct >= 100f) {
            if (index < queue.size - 1 && c.src != "rt") { index++; pct = 0f } else { playing = false; pct = 0f }
        }
    }
}

/** Runs the player clock while this page shows; stops the sample when the page goes. */
@Composable
internal fun PlayerClock() {
    val playing = Player.playing
    LaunchedEffect(playing) {
        while (Player.playing) { delay(200); Player.tick() }
    }
    DisposableEffect(Unit) { onDispose { Player.close() } }
}

/** The mini player bar over the page bottom (prototype .mp), for everything but ringtone previews. */
@Composable
internal fun BoxScope.MiniPlayerBar() {
    val cur = Player.current ?: return
    if (cur.src == "rt") return
    val shape = RoundedCornerShape(20.dp)
    val cream = Color(0xFFFFF1D6)
    val gold = Color(0xFFF6D98A)
    Box(
        Modifier.align(Alignment.BottomCenter).padding(start = 8.dp, end = 8.dp, bottom = 22.dp).fillMaxWidth()
            .softShadow(shape, 8.dp).clip(shape)
            .background(Brush.radialGradient(listOf(Color(0xFF8A2E14), Color(0xFF4A1608), Color(0xFF2E0C05)), center = Offset(70f, 0f), radius = 900f))
            .border(1.dp, Color(0x73F6D98A), shape).testTag("mp_bar"),
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 8.dp, top = 8.dp, bottom = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Color(0x1FFFFFFF)), contentAlignment = Alignment.Center) {
                DmIcon(Ic.Music, tint = gold, size = 22.dp)
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Tx(cur.title, Dm.t.s16, color = Color.White, bold = true, maxLines = 1)
                Tx(cur.sub, Dm.t.s12, color = gold, maxLines = 1)
            }
            MpBtn("mp_prev", { Player.prev() }) { PrevIcon(cream) }
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(Brush.linearGradient(listOf(gold, Color(0xFFD9A93E))))
                    .testTag("mp_play").clickable { Player.toggle() },
                contentAlignment = Alignment.Center,
            ) { if (Player.playing) PauseIcon(Color(0xFF4A1608)) else DmIcon(Ic.Play, tint = Color(0xFF4A1608), size = 22.dp) }
            MpBtn("mp_next", { Player.next() }) { NextIcon(cream) }
            MpBtn("mp_close", { Player.close() }) { Tx("✕", Dm.t.s16, color = cream) }
        }
        Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(3.dp).background(Color(0x24FFFFFF)))
        Box(
            Modifier.align(Alignment.BottomStart).fillMaxWidth(Player.pct.coerceIn(0f, 100f) / 100f).height(3.dp)
                .background(Brush.horizontalGradient(listOf(gold, Color(0xFFFFB02E))))
        )
    }
}

@Composable
private fun MpBtn(tag: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(Modifier.size(38.dp).clip(CircleShape).testTag(tag).clickable(onClick = onClick), contentAlignment = Alignment.Center) { content() }
}

/** Filled pause bars (prototype PAUSEI). */
@Composable
internal fun PauseIcon(color: Color, size: Dp = 22.dp) {
    Row(Modifier.size(size), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(size * 0.17f).height(size * 0.58f).background(color))
        Spacer(Modifier.width(size * 0.08f))
        Box(Modifier.width(size * 0.17f).height(size * 0.58f).background(color))
    }
}

@Composable
private fun PrevIcon(color: Color) {
    androidx.compose.foundation.Canvas(Modifier.size(20.dp)) {
        val u = this.size.width / 24f
        drawRect(color, Offset(6 * u, 5 * u), androidx.compose.ui.geometry.Size(2.4f * u, 14 * u))
        val p = androidx.compose.ui.graphics.Path().apply { moveTo(19 * u, 5 * u); lineTo(19 * u, 19 * u); lineTo(9.5f * u, 12 * u); close() }
        drawPath(p, color)
    }
}

@Composable
private fun NextIcon(color: Color) {
    androidx.compose.foundation.Canvas(Modifier.size(20.dp)) {
        val u = this.size.width / 24f
        drawRect(color, Offset(15.6f * u, 5 * u), androidx.compose.ui.geometry.Size(2.4f * u, 14 * u))
        val p = androidx.compose.ui.graphics.Path().apply { moveTo(5 * u, 5 * u); lineTo(14.5f * u, 12 * u); lineTo(5 * u, 19 * u); close() }
        drawPath(p, color)
    }
}

/** Page wrapper with a box so the mini player can float over the content. */
@Composable
internal fun PlayerPage(app: AppState, content: @Composable BoxScope.() -> Unit) {
    PlayerClock()
    Box(Modifier.fillMaxSize()) {
        content()
        MiniPlayerBar()
    }
}
