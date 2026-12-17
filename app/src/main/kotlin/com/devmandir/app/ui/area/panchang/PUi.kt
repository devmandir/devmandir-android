package com.devmandir.app.ui.area.panchang

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.S
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.components.DmCard
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.KvRow
import com.devmandir.app.ui.components.FitTx
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.rich
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm

/** Test tag (Maestro id). */
fun Modifier.tag(t: String): Modifier = testTag(t)

/** Ascii key for a Hindi label, for test tags: index based so it stays stable. */
fun key(i: Int) = i.toString()

/** Text tabs like Common.TabStrip, with one test tag per tab ("<prefix>_<i>"). */
@Composable
fun PTabs(items: List<String>, selected: Int, onSelect: (Int) -> Unit, prefix: String, modifier: Modifier = Modifier, fill: Boolean = false) {
    val c = Dm.c
    val scroll = rememberScrollState()
    val xs = remember { mutableMapOf<Int, Pair<Int, Int>>() }
    val density = LocalDensity.current
    LaunchedEffect(selected) {
        val p = xs[selected] ?: return@LaunchedEffect
        val target = (p.first + p.second / 2 - with(density) { 180.dp.roundToPx() }).coerceIn(0, scroll.maxValue)
        scroll.animateScrollTo(target)
    }
    Column(modifier.fillMaxWidth().background(c.bg)) {
        Row(
            Modifier.fillMaxWidth().height(Dm.s.tabsHeight - 1.dp)
                .let { if (fill) it else it.horizontalScroll(scroll) }
                .padding(horizontal = 4.dp),
        ) {
            items.forEachIndexed { i, label ->
                val on = i == selected
                Box(
                    Modifier.fillMaxHeight()
                        .let { if (fill) it.weight(1f) else it }
                        .onGloballyPositioned { xs[i] = it.positionInParent().x.toInt() to it.size.width }
                        .tag("${prefix}_$i")
                        .clickable { onSelect(i) }
                        // Ami, 15 Dec: a red line, in the selected label's own colour, under the open page.
                        // (Drawn here: a fillMaxWidth child had no width in this sideways-scrolling row.)
                        .drawBehind {
                            if (on) {
                                val lw = size.width - 12.dp.toPx(); val lh = 3.dp.toPx()
                                drawRoundRect(c.hl, topLeft = Offset((size.width - lw) / 2, size.height - lh),
                                    size = Size(lw, lh), cornerRadius = CornerRadius(lh / 2))
                            }
                        }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    // Ami, 17 Dec: one step larger (15 -> 16.5)
                    Tx(label, Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.3f), color = if (on) c.hl else c.mut,
                        weight = if (on) FontWeight.Medium else FontWeight.Normal, maxLines = 1, modifier = Modifier.offset(y = 2.dp))
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
    }
}

@Composable
private fun ArrowBtn(icon: Ic, onClick: (() -> Unit)?, tag: String) {
    Box(
        Modifier.size(36.dp).clip(CircleShape).tag(tag).let { if (onClick != null) it.clickable(onClick = onClick) else it },
        contentAlignment = Alignment.Center,
    ) { if (onClick != null) DmIcon(icon, tint = Dm.c.hl) }
}

/** Peach date pill with ‹ › and "आज" (prototype .dn), with test tags "<p>_prev/_date/_next/_today". */
@Composable
fun PDateNav(text: String, onPrev: (() -> Unit)?, onNext: (() -> Unit)?, onPick: () -> Unit, onToday: () -> Unit, isToday: Boolean, p: String,
             sizeFor: List<String>? = null) {
    val c = Dm.c
    Row(Modifier.fillMaxWidth().padding(horizontal = Dm.s.page).padding(top = 10.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        ArrowBtn(Ic.Back, onPrev, "${p}_prev")
        Spacer(Modifier.width(4.dp))
        Box(
            // Ami, 17 Dec: slimmer (was 54 dp tall with room above and below the one-line date), near the month pill
            Modifier.weight(1f).heightIn(min = 42.dp).softShadow(RoundedCornerShape(22.dp), 3.dp)
                .clip(RoundedCornerShape(22.dp)).background(c.peach).tag("${p}_date").clickable(onClick = onPick)
                .padding(horizontal = 10.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Ami, 15 Dec: the date stays on one line and at one size for every day of the year (it had
                // wrapped, at a bigger size, on long month/weekday names): the size is set by the widest date.
                FitTx(text, Dm.t.px(18f * 0.94f, 1.25f), color = c.tx, align = TextAlign.Center, minScale = 0.55f,
                    wrapLines = 1, sizeFor = sizeFor, modifier = Modifier.weight(1f, fill = false))
                Spacer(Modifier.width(8.dp))
                Tx("▾", Dm.t.s14, color = c.hl)
            }
        }
        Spacer(Modifier.width(4.dp))
        ArrowBtn(Ic.Fwd, onNext, "${p}_next")
        Spacer(Modifier.width(6.dp))
        Box(
            Modifier.height(38.dp).widthIn(min = 64.dp).clip(RoundedCornerShape(14.dp))
                .background(if (isToday) c.card else c.hlb)
                .border(1.5.dp, c.hl, RoundedCornerShape(14.dp)).tag("${p}_today").clickable(onClick = onToday).padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) { Tx(S.today, Dm.t.px(15f, 1.2f), color = if (isToday) c.hl else c.onHl, bold = true, maxLines = 1) }
    }
}

/** Peach month pill with ‹ › (prototype .mhead); tags "<p>_mprev/_month/_mnext". */
@Composable
fun PMonthHead(
    text: String, onPrev: (() -> Unit)?, onNext: (() -> Unit)?, onPick: (() -> Unit)?, p: String, modifier: Modifier = Modifier,
    onToday: (() -> Unit)? = null, isCurrent: Boolean = true,
) {
    val c = Dm.c
    Row(modifier.fillMaxWidth().padding(horizontal = Dm.s.page), verticalAlignment = Alignment.CenterVertically) {
        ArrowBtn(Ic.Back, onPrev, "${p}_mprev")
        Spacer(Modifier.width(4.dp))
        Box(
            Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(22.dp)).background(c.peach).tag("${p}_month")
                .let { if (onPick != null) it.clickable(onClick = onPick) else it }.padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            FitTx(rich(text to null, " ▾" to SpanStyle(color = c.hl)), Dm.t.s16, color = c.tx, minScale = 0.7f, wrapLines = 1)
        }
        Spacer(Modifier.width(4.dp))
        ArrowBtn(Ic.Fwd, onNext, "${p}_mnext")
        // Ami, 15 Dec: a आज button on month pages brings the current month back.
        if (onToday != null) {
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier.height(38.dp).widthIn(min = 64.dp).clip(RoundedCornerShape(14.dp))
                    .background(if (isCurrent) c.card else c.hlb)
                    .border(1.5.dp, c.hl, RoundedCornerShape(14.dp)).tag("${p}_mtoday").clickable(onClick = onToday).padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) { Tx(S.today, Dm.t.px(15f, 1.2f), color = if (isCurrent) c.hl else c.onHl, bold = true, maxLines = 1) }
        }
    }
}

/** A [KvRow] that can carry a tag and a tap. */
@Composable
fun Kv(
    label: String, bg: Color, tag: String? = null, onClick: (() -> Unit)? = null,
    time: String? = null, timeColor: Color = Dm.c.hl, timeBold: Boolean = false, labelBold: Boolean = false,
    labelColor: Color = Dm.c.hl, labelWidth: Dp = Dm.s.kvLabel, now: Boolean = false,
    value: @Composable RowScope.() -> Unit,
) {
    Box(Modifier.fillMaxWidth().let { if (tag != null) it.tag(tag) else it }.let { if (onClick != null) it.clickable(onClick = onClick) else it }) {
        KvRow(label, bg, time, timeColor, timeBold, labelBold, labelColor, labelWidth, now, value = value)
    }
}

/** Small chip "अभी" / "आज" / "शुभ" at the row end. */
@Composable
fun NowChip(text: String, fill: Color = Dm.c.peach, fg: Color = Dm.c.hl) {
    Box(Modifier.clip(RoundedCornerShape(10.dp)).background(fill).padding(horizontal = 8.dp, vertical = 2.dp)) {
        Tx(text, Dm.t.s14, color = fg, bold = true, maxLines = 1)
    }
}

/** Card with a centred title (prototype .card .ct). */
@Composable
fun TCard(title: String?, modifier: Modifier = Modifier, bottom: Dp = 6.dp, content: @Composable ColumnScope.() -> Unit) {
    DmCard(modifier.fillMaxWidth(), padding = PaddingValues(bottom = bottom, top = if (title == null) 6.dp else 0.dp)) {
        if (title != null) com.devmandir.app.ui.components.CardTitle(title)
        content()
    }
}

/** Soft rounded box of "●" foot notes (prototype .pfoot). */
@Composable
fun FootBox(lines: List<String>, modifier: Modifier = Modifier) {
    val c = Dm.c
    Column(
        modifier.fillMaxWidth().padding(top = 16.dp).clip(RoundedCornerShape(16.dp)).background(c.soft).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (l in lines) Row {
            Tx("●", Dm.t.s12, color = c.hl, modifier = Modifier.padding(top = 4.dp, end = 8.dp))
            Tx(l, Dm.t.s14, color = c.tx)
        }
    }
}

/** On/off switch (prototype .sw): 46x26, green when on. */
@Composable
fun PSwitch(on: Boolean, onToggle: () -> Unit, tag: String) {
    val c = Dm.c
    Box(
        Modifier.size(46.dp, 26.dp).clip(RoundedCornerShape(13.dp))
            .background(if (on) Brush.horizontalGradient(listOf(Color(0xFF2FB566), Color(0xFF168A47))) else SolidColor(c.pill))
            .border(1.dp, if (on) Color.Transparent else c.bd, RoundedCornerShape(13.dp))
            .tag(tag).clickable(onClick = onToggle).padding(3.dp),
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(Modifier.size(20.dp).clip(CircleShape).background(if (on) Color.White else c.mut))
    }
}

/** Choice chip (prototype .pl / .opt): card with border, selected = filled. */
@Composable
fun Chip(text: String, on: Boolean, onClick: () -> Unit, tag: String, modifier: Modifier = Modifier) {
    val c = Dm.c
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier.heightIn(min = 38.dp).clip(shape).background(if (on) c.hlb else c.card)
            .border(1.dp, if (on) c.hlb else c.bd, shape).tag(tag).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) { Tx(text, Dm.t.s16, color = if (on) c.onHl else c.tx, bold = on, maxLines = 1) }
}

/** Simple wrapping row (FlowRow is not in the shared Compose versions). */
@Composable
fun Flow(modifier: Modifier = Modifier, gap: Dp = 8.dp, content: @Composable () -> Unit) {
    Layout(content, modifier) { ms, cs ->
        val g = gap.roundToPx()
        val ps = ms.map { it.measure(cs.copy(minWidth = 0)) }
        var x = 0; var y = 0; var rowH = 0
        val pos = ps.map { p ->
            if (x > 0 && x + p.width > cs.maxWidth) { x = 0; y += rowH + g; rowH = 0 }
            val at = x to y
            x += p.width + g; rowH = maxOf(rowH, p.height)
            at
        }
        val h = if (ps.isEmpty()) 0 else y + rowH
        layout(cs.maxWidth, h) { ps.forEachIndexed { i, p -> p.place(pos[i].first, pos[i].second) } }
    }
}

/** Field label in --hl (prototype .field span). */
@Composable
fun FieldLabel(text: String) {
    Tx(text, Dm.t.s14, color = Dm.c.hl, modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
}

private val fieldShape = RoundedCornerShape(14.dp)

@Composable
private fun Modifier.fieldBox(): Modifier = this.fillMaxWidth().heightIn(min = 50.dp).clip(fieldShape).background(Dm.c.card)
    .border(1.dp, Dm.c.bd, fieldShape)

/** Text input (prototype .field input). */
@Composable
fun PInput(value: String, onChange: (String) -> Unit, tag: String, placeholder: String = "", number: Boolean = false, modifier: Modifier = Modifier) {
    val c = Dm.c
    BasicTextField(
        value = value, onValueChange = onChange, singleLine = true,
        textStyle = Dm.t.s18.copy(color = c.tx),
        cursorBrush = SolidColor(c.hl),
        keyboardOptions = if (number) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
        modifier = modifier.fieldBox().tag(tag),
        decorationBox = { inner ->
            Box(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty() && placeholder.isNotEmpty()) Tx(placeholder, Dm.t.s18, color = c.mut, maxLines = 1)
                inner()
            }
        },
    )
}

/** Box that looks like a select / date / time field and opens a chooser. */
@Composable
fun PField(text: String, tag: String, onClick: () -> Unit, icon: Ic = Ic.Down, modifier: Modifier = Modifier) {
    val c = Dm.c
    Row(
        modifier.fieldBox().tag(tag).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tx(text, Dm.t.s18, color = c.tx, maxLines = 1, modifier = Modifier.weight(1f))
        DmIcon(icon, tint = c.tx, size = 18.dp)
    }
}

/** Select: a field that opens a sheet with the [options]; tags "<tag>" and "<tag>_opt_<i>". */
@Composable
fun PSelect(app: AppState, title: String, options: List<String>, selected: Int, onSelect: (Int) -> Unit, tag: String, modifier: Modifier = Modifier) {
    PField(options.getOrElse(selected) { "" }, tag, { openChoice(app, title, options, selected, onSelect, tag) }, modifier = modifier)
}

fun openChoice(app: AppState, title: String, options: List<String>, selected: Int, onSelect: (Int) -> Unit, tag: String) {
    app.sheet = Sheet.Custom("${tag}_sheet", title) { a ->
        val c = Dm.c
        Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            options.forEachIndexed { i, o ->
                val on = i == selected
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (on) c.pill else Color.Transparent).tag("${tag}_opt_$i")
                        .clickable { a.sheet = null; onSelect(i) }.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Tx(o, Dm.t.s18, color = if (on) c.hl else c.tx, bold = on, modifier = Modifier.weight(1f))
                    if (on) DmIcon(Ic.Ok, tint = c.hl, size = 20.dp)
                }
            }
        }
    }
}

/** Card row "label .... value" with an optional second line (prototype .cp-card .r). */
@Composable
fun CpRow(label: String, value: String, sub: String? = null, first: Boolean = false, valueColor: Color = Dm.c.tx, tag: String? = null, onClick: (() -> Unit)? = null) {
    val c = Dm.c
    if (!first) Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
    Row(
        Modifier.fillMaxWidth().let { if (tag != null) it.tag(tag) else it }.let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Tx(label, Dm.t.s16, color = c.mut, modifier = Modifier.weight(1f).padding(end = 10.dp))
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1.2f)) {
            Tx(value, Dm.t.s16, color = valueColor, bold = true, align = TextAlign.End)
            if (sub != null) Tx(sub, Dm.t.s14, color = c.mut, align = TextAlign.End)
        }
    }
}

/** Card of [CpRow]s with an optional left title (prototype .cp-card .t). */
@Composable
fun CpCard(title: String? = null, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    DmCard(modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)) {
        if (title != null) Tx(title, Dm.t.s18, color = Dm.c.hd, bold = true, modifier = Modifier.padding(top = 4.dp, bottom = 4.dp))
        content()
    }
}

/** Big filled button (prototype .cp-btn / .fab). */
@Composable
fun BigButton(text: String, tag: String, icon: Ic? = null, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(28.dp)
    Row(
        modifier.fillMaxWidth().height(56.dp).softShadow(shape, 4.dp).clip(shape).background(c.hlb).tag(tag).clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) { DmIcon(icon, tint = c.onHl, size = 24.dp); Spacer(Modifier.width(10.dp)) }
        Tx(text, Dm.t.s20, color = c.onHl, bold = true, maxLines = 1)
    }
}

/** Outlined small action button (prototype .mta). */
@Composable
fun SmallAction(text: String, icon: Ic?, tag: String, color: Color = Dm.c.hl, fill: Color = Dm.c.card, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier.heightIn(min = 38.dp).clip(shape).background(fill).border(1.5.dp, c.bd, shape).tag(tag).clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { DmIcon(icon, tint = color, size = 18.dp); Spacer(Modifier.width(8.dp)) }
        Tx(text, Dm.t.s16, color = color, bold = true, maxLines = 1)
    }
}

/** Round icon in a soft circle. */
@Composable
fun IconCircle(icon: Ic, size: Dp = 44.dp, fill: Color = Dm.c.soft, tint: Color = Dm.c.hl) {
    Box(Modifier.size(size).clip(CircleShape).background(fill), contentAlignment = Alignment.Center) { DmIcon(icon, tint = tint, size = size * 0.5f) }
}

/** Section heading with a gold bar (prototype .h2l). */
@Composable
fun H2Bar(text: String) {
    Row(Modifier.padding(top = 18.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(26.dp).background(Color(0xFFC9A227)))
        Spacer(Modifier.width(14.dp))
        Tx(text, Dm.t.s18, color = Dm.c.hd, bold = true)
    }
}

/** Centred green section heading outside cards (prototype tools .h2c). */
@Composable
fun H2Center(text: String) {
    Tx(text, Dm.t.s20, color = Dm.c.hd, bold = true, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 14.dp))
}

/** Confirmation dialog drawn as a sheet: title, text, two buttons. */
fun confirm(app: AppState, key: String, title: String, text: String, no: String, yes: String, onYes: () -> Unit) {
    app.sheet = Sheet.Custom(key, title) { a ->
        Tx(text, Dm.t.s16, color = Dm.c.tx, modifier = Modifier.padding(top = 6.dp, bottom = 16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            com.devmandir.app.ui.components.PillButton(no, { a.sheet = null }, Modifier.weight(1f).tag("${key}_no"), filled = false)
            com.devmandir.app.ui.components.PillButton(yes, { a.sheet = null; onYes() }, Modifier.weight(1f).tag("${key}_yes"))
        }
    }
}
