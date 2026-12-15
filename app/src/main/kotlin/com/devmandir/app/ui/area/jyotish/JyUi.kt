package com.devmandir.app.ui.area.jyotish

import com.devmandir.app.ui.components.DmPopup
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.foundation.ScrollState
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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.FitTx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm
import java.time.LocalDate

/** Shared look of the jyotish pages (prototype .field / .fab / .btn2 / .pills / .h2l / .card ...). */

val Gold = Color(0xFFC9A227)

@Composable
fun phColor(): Color = if (Dm.c.dark) Color(0xFF8C7C63) else Color(0xFFA99A83)

/** Scrolling page body: 12dp sides, 24dp bottom. */
@Composable
fun JyPage(scroll: ScrollState = rememberScrollState(), top: Dp = 0.dp, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(start = 12.dp, end = 12.dp, top = top, bottom = 24.dp), content = content)
}

/** Card: radius 18, 1dp border, soft shadow. */
@Composable
fun JyCard(modifier: Modifier = Modifier, fill: Color = Dm.c.card, border: Color = if (Dm.c.dark) Dm.c.secBd else Dm.c.bd,
           padding: PaddingValues = PaddingValues(14.dp), radius: Dp = 18.dp, shadow: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier.fillMaxWidth().let { if (shadow && !Dm.c.dark) it.softShadow(shape, 3.dp) else it }.clip(shape).background(fill)
            .border(1.dp, border, shape).padding(padding),
        content = content,
    )
}

/** Field label (.field>span): s14, --hl. */
@Composable
fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Tx(text, Dm.t.s14, color = Dm.c.hl, modifier = modifier.padding(bottom = 4.dp), maxLines = 1)
}

@Composable
fun inputBox(bad: Boolean): Modifier {
    val c = Dm.c
    val shape = RoundedCornerShape(12.dp)
    return Modifier.fillMaxWidth().height(50.dp).clip(shape)
        .background(if (bad) (if (c.dark) c.badBg else Color(0xFFFFF3F1)) else c.card)
        .border(1.5.dp, if (bad) c.primary else c.bd, shape)
}

/** Text input (.field input): 50dp, radius 12, 1.5dp border, s16; red border + pink fill when [bad]. */
@Composable
fun JyInput(
    value: String, onValue: (String) -> Unit, placeholder: String, tag: String, modifier: Modifier = Modifier,
    bad: Boolean = false, numeric: Boolean = false, style: TextStyle = Dm.t.s16, trailing: (@Composable () -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
) {
    val c = Dm.c
    var focused by remember { mutableStateOf(false) }
    // Keep the cursor: when the parent rewrites the text (date/time masks add "/" or ":"), put the cursor at the end,
    // otherwise the next digit lands before the added separator.
    var tfv by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    val shown = if (tfv.text == value) tfv else TextFieldValue(value, TextRange(value.length))
    Box(modifier.then(inputBox(bad)), contentAlignment = Alignment.CenterStart) {
        BasicTextField(
            value = shown, onValueChange = { nv -> tfv = nv; if (nv.text != value) onValue(nv.text) }, singleLine = true,
            textStyle = style.copy(color = c.tx),
            cursorBrush = SolidColor(c.hl),
            keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
            modifier = Modifier.fillMaxWidth().padding(start = if (trailing != null) 12.dp else 14.dp, end = if (trailing != null) 50.dp else 14.dp)
                .testTag(tag)
                .onFocusChanged { f -> if (focused && !f.isFocused) onBlur?.invoke(); focused = f.isFocused },
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) FitTx(placeholder, style, color = phColor(), minScale = 0.75f)
                    inner()
                }
            },
        )
        if (trailing != null) Box(Modifier.align(Alignment.CenterEnd).padding(end = 6.dp)) { trailing() }
    }
}

/** Multi-line text area (.own textarea). */
@Composable
fun JyArea(value: String, onValue: (String) -> Unit, placeholder: String, tag: String, modifier: Modifier = Modifier) {
    val c = Dm.c
    val shape = RoundedCornerShape(14.dp)
    Box(modifier.fillMaxWidth().heightIn(min = 84.dp).clip(shape).background(c.card).border(1.5.dp, c.bd, shape).padding(12.dp)) {
        BasicTextField(
            value = value, onValueChange = onValue, textStyle = Dm.t.s16.copy(color = c.tx), cursorBrush = SolidColor(c.hl),
            modifier = Modifier.fillMaxWidth().testTag(tag),
            decorationBox = { inner -> Box { if (value.isEmpty()) Tx(placeholder, Dm.t.s16, color = phColor()); inner() } },
        )
    }
}

@Composable
fun popDy(dp: Int): Int = with(androidx.compose.ui.platform.LocalDensity.current) { dp.dp.roundToPx() }

/** Little square button inside a date / time input (.dtb). */
@Composable
fun DtButton(icon: Ic, tag: String, onClick: () -> Unit) {
    val c = Dm.c
    Box(
        Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(c.pill).clickable(onClick = onClick).testTag(tag),
        contentAlignment = Alignment.Center,
    ) { DmIcon(icon, tint = if (c.dark) Color(0xFFEFE4CE) else c.hl, size = 20.dp) }
}

// ------------------------------------------------------------------ date / time helpers
fun parseDMY(v: String): LocalDate? {
    val m = Regex("^(\\d{1,2})/(\\d{1,2})/(\\d{4})$").find(v.trim()) ?: return null
    val (d, mo, y) = m.destructured
    return try { LocalDate.of(y.toInt(), mo.toInt(), d.toInt()).takeIf { it.year in 1900..2100 } } catch (e: Exception) { null }
}
fun parseHM(v: String): Pair<Int, Int>? {
    val m = Regex("^(\\d{1,2}):(\\d{2})$").find(v.trim()) ?: return null
    val h = m.groupValues[1].toInt(); val n = m.groupValues[2].toInt()
    return if (h < 24 && n < 60) h to n else null
}
fun maskDate(s: String): String { val d = s.filter { it.isDigit() }.take(8); return when { d.length > 4 -> d.substring(0, 2) + "/" + d.substring(2, 4) + "/" + d.substring(4); d.length > 2 -> d.substring(0, 2) + "/" + d.substring(2); else -> d } }
fun maskTime(s: String): String { val d = s.filter { it.isDigit() }.take(4); return if (d.length > 2) d.substring(0, 2) + ":" + d.substring(2) else d }
/** "15/08/1995" -> "1995-08-15" (prototype toISO). */
fun toISO(s: String): String { val d = parseDMY(s) ?: return s.trim(); return d.toString() }
/** "1995-08-15" -> "15/08/1995" (prototype toDMY). */
fun toDMY(s: String): String { val p = s.split("-"); return if (p.size == 3) p[2] + "/" + p[1] + "/" + p[0] else s }
/** "1990-08-14" -> "14 अगस्त 1990" (prototype dispD). */
fun dispD(iso: String): String { val p = iso.split("-"); return if (p.size == 3) "${p[2].toIntOrNull() ?: p[2]} ${JyData.MONTHS.getOrElse((p[1].toIntOrNull() ?: 1) - 1) { "" }} ${p[0]}" else "—" }

/** Date input: typed DD/MM/YYYY with a calendar button (prototype flow53 dtf + dCal popup). */
@Composable
fun DateInput(app: AppState, value: String, onValue: (String) -> Unit, tag: String, bad: Boolean, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        JyInput(value, { onValue(maskDate(it)) }, "DD/MM/YYYY", tag, bad = bad, numeric = true, style = Dm.t.s14,
            trailing = { DtButton(Ic.Cal, "${tag}_btn") { open = !open } },
            onBlur = { if (value.isNotEmpty() && parseDMY(value) == null) app.toast("तिथि इस रूप में लिखें: 14/08/1990") })
        if (open) DmPopup(alignment = Alignment.TopStart, offset = IntOffset(0, popDy(56)), onDismissRequest = { open = false },
            properties = PopupProperties(focusable = true)) {
            CalendarPop(parseDMY(value), tag) { d -> onValue("%02d/%02d/%04d".format(d.dayOfMonth, d.monthValue, d.year)); open = false }
        }
    }
}

@Composable
private fun CalendarPop(cur: LocalDate?, tag: String, onPick: (LocalDate) -> Unit) {
    val c = Dm.c
    var y by remember { mutableStateOf(cur?.year ?: 1990) }
    var m by remember { mutableStateOf(cur?.monthValue ?: 1) }
    var pickY by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier.width(300.dp).softShadow(shape, 8.dp).clip(shape).background(c.card).border(1.dp, c.bd, shape).padding(10.dp).testTag("${tag}_cal")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            NavCircle("‹", "${tag}_cal_prev") { m--; if (m < 1) { m = 12; y-- }; y = y.coerceIn(1920, 2035) }
            Box(Modifier.weight(1f).padding(horizontal = 4.dp).height(36.dp).clip(RoundedCornerShape(10.dp)).border(1.dp, c.bd, RoundedCornerShape(10.dp))
                .clickable { pickY = !pickY }.testTag("${tag}_cal_my"), contentAlignment = Alignment.Center) {
                Tx("${JyData.MONTHS[m - 1]}  $y ▾", Dm.t.s16, color = c.tx, bold = true, maxLines = 1)
            }
            NavCircle("›", "${tag}_cal_next") { m++; if (m > 12) { m = 1; y++ }; y = y.coerceIn(1920, 2035) }
        }
        Spacer(Modifier.height(8.dp))
        if (pickY) {
            // month + year chooser (prototype: two selects)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JyData.MONTHS.forEachIndexed { i, nm -> SmallChip(nm, i + 1 == m, "${tag}_cal_m$i") { m = i + 1 } }
            }
            Spacer(Modifier.height(6.dp))
            val ys = (2035 downTo 1920).toList()
            val st = rememberScrollState((2035 - y).coerceAtLeast(0) * 58 * 3)
            Column(Modifier.height(180.dp).verticalScroll(st)) {
                ys.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 6.dp)) {
                        row.forEach { yy -> SmallChip("$yy", yy == y, "${tag}_cal_y$yy", Modifier.weight(1f)) { y = yy; pickY = false } }
                    }
                }
            }
        } else {
            val wd = listOf("र", "सो", "मं", "बु", "गु", "शु", "श")
            Row { wd.forEach { Tx(it, Dm.t.s12, color = c.mut, align = TextAlign.Center, modifier = Modifier.weight(1f)) } }
            val first = LocalDate.of(y, m, 1)
            val lead = first.dayOfWeek.value % 7
            val dim = first.lengthOfMonth()
            val cells = List(lead) { 0 } + (1..dim).toList()
            cells.chunked(7).forEach { row ->
                Row {
                    for (k in 0 until 7) {
                        val d = row.getOrElse(k) { 0 }
                        val sel = cur != null && d > 0 && cur.year == y && cur.monthValue == m && cur.dayOfMonth == d
                        Box(Modifier.weight(1f).height(36.dp).padding(2.dp).clip(CircleShape).background(if (sel) c.hlb else Color.Transparent)
                            .let { if (d > 0) it.clickable { onPick(LocalDate.of(y, m, d)) }.testTag("${tag}_cal_d$d") else it },
                            contentAlignment = Alignment.Center) {
                            if (d > 0) Tx("$d", Dm.t.s14, color = if (sel) c.onHl else c.tx, bold = sel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavCircle(t: String, tag: String, onClick: () -> Unit) {
    Box(Modifier.size(36.dp).clip(CircleShape).background(Dm.c.soft).clickable(onClick = onClick).testTag(tag), contentAlignment = Alignment.Center) {
        Tx(t, Dm.t.s20, color = Dm.c.hl, bold = true)
    }
}

@Composable
private fun SmallChip(t: String, on: Boolean, tag: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = Dm.c
    Box(modifier.height(34.dp).clip(RoundedCornerShape(10.dp)).background(if (on) c.hlb else c.soft).clickable(onClick = onClick).testTag(tag)
        .padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
        Tx(t, Dm.t.s14, color = if (on) c.onHl else c.tx, bold = on, maxLines = 1)
    }
}

/** Time input: typed HH:MM with a clock button (prototype dTime popup: hour / minute / AM-PM + "ठीक है"). */
@Composable
fun TimeInput(app: AppState, value: String, onValue: (String) -> Unit, tag: String, bad: Boolean, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        JyInput(value, { onValue(maskTime(it)) }, "00:00", tag, bad = bad, numeric = true, style = Dm.t.s14,
            trailing = { DtButton(Ic.Time, "${tag}_btn") { open = !open } },
            onBlur = { if (value.isNotEmpty() && parseHM(value) == null) app.toast("समय 24 घंटे में लिखें: 18:10") })
        if (open) DmPopup(alignment = Alignment.TopEnd, offset = IntOffset(0, popDy(56)), onDismissRequest = { open = false }, properties = PopupProperties(focusable = true)) {
            val cur = parseHM(value) ?: (6 to 0)
            var h by remember { mutableStateOf((cur.first % 12).let { if (it == 0) 12 else it }) }
            var mi by remember { mutableStateOf(cur.second) }
            var pm by remember { mutableStateOf(cur.first >= 12) }
            val c = Dm.c
            val shape = RoundedCornerShape(16.dp)
            Column(Modifier.width(240.dp).softShadow(shape, 8.dp).clip(shape).background(c.card).border(1.dp, c.bd, shape).padding(10.dp).testTag("${tag}_pop")) {
                Row(Modifier.height(180.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WheelCol((1..12).map { "$it" }, h - 1, "${tag}_h", Modifier.weight(1f)) { h = it + 1 }
                    WheelCol((0..59).map { it.toString().padStart(2, '0') }, mi, "${tag}_m", Modifier.weight(1f)) { mi = it }
                    WheelCol(listOf("AM", "PM"), if (pm) 1 else 0, "${tag}_ap", Modifier.weight(1f)) { pm = it == 1 }
                }
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(22.dp)).background(c.hlb)
                    .clickable { val hh = h % 12 + if (pm) 12 else 0; onValue("%02d:%02d".format(hh, mi)); open = false }.testTag("${tag}_ok"),
                    contentAlignment = Alignment.Center) { Tx("ठीक है", Dm.t.s16, color = c.onHl, bold = true) }
            }
        }
    }
}

@Composable
private fun WheelCol(items: List<String>, sel: Int, tag: String, modifier: Modifier, onSel: (Int) -> Unit) {
    val c = Dm.c
    val st = rememberScrollState()
    val density = androidx.compose.ui.platform.LocalDensity.current
    LaunchedEffect(Unit) { st.scrollTo(with(density) { (36.dp * (sel - 2).coerceAtLeast(0)).roundToPx() }) }
    Column(modifier.fillMaxHeight().clip(RoundedCornerShape(10.dp)).background(c.soft).verticalScroll(st).testTag(tag)) {
        items.forEachIndexed { i, t ->
            val on = i == sel
            Box(Modifier.fillMaxWidth().height(36.dp).background(if (on) c.pill else Color.Transparent).clickable { onSel(i) }.testTag("${tag}_$i"),
                contentAlignment = Alignment.Center) { Tx(t, Dm.t.s16, color = if (on) c.hl else c.tx, bold = on) }
        }
    }
}

/** Select (.field select): 50dp box with ⌄; the list opens under it. */
@Composable
fun JySelect(value: String, options: List<String>, onSelect: (String) -> Unit, tag: String, modifier: Modifier = Modifier) {
    val c = Dm.c
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        Row(inputBox(false).clickable { open = true }.testTag(tag).padding(start = 14.dp, end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Tx(value, Dm.t.s16, color = c.tx, maxLines = 1, modifier = Modifier.weight(1f))
            DmIcon(Ic.Down, tint = c.tx, size = 16.dp, stroke = 2.6f)
        }
        if (open) DmPopup(alignment = Alignment.TopStart, offset = IntOffset(0, popDy(52)), onDismissRequest = { open = false }, properties = PopupProperties(focusable = true)) {
            val shape = RoundedCornerShape(12.dp)
            Column(Modifier.widthIn(min = 160.dp).softShadow(shape, 8.dp).clip(shape).background(c.card).border(1.dp, c.bd, shape)) {
                options.forEachIndexed { i, o ->
                    Box(Modifier.widthIn(min = 160.dp).height(46.dp).background(if (o == value) c.pill else Color.Transparent)
                        .clickable { onSelect(o); open = false }.testTag("${tag}_$i").padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
                        Tx(o, Dm.t.s16, color = c.tx, maxLines = 1)
                    }
                }
            }
        }
    }
}

/** Checkbox row (.ksv). */
@Composable
fun CheckRow(text: String, checked: Boolean, tag: String, onToggle: () -> Unit) {
    val c = Dm.c
    Row(Modifier.padding(top = 16.dp, start = 2.dp).clickable(onClick = onToggle).testTag(tag), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(24.dp).clip(RoundedCornerShape(4.dp)).background(if (checked) c.hlb else c.card)
            .border(1.5.dp, if (checked) c.hlb else c.mut, RoundedCornerShape(4.dp)), contentAlignment = Alignment.Center) {
            if (checked) DmIcon(Ic.Ok, tint = Color.White, size = 20.dp, stroke = 3f)
        }
        Spacer(Modifier.width(12.dp))
        Tx(text, Dm.t.s16, color = c.tx)
    }
}

/** Two-part segmented choice with a 1.5dp border (.seg.kl-g). */
@Composable
fun Seg2(items: List<String>, sel: Int, tagPrefix: String, onSel: (Int) -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(12.dp)
    Row(Modifier.fillMaxWidth().height(48.dp).clip(shape).border(1.5.dp, c.bd, shape)) {
        items.forEachIndexed { i, t ->
            val on = i == sel
            Box(Modifier.weight(1f).fillMaxHeight().background(if (on) c.hlb else Color.Transparent).clickable { onSel(i) }.testTag("${tagPrefix}_$i"),
                contentAlignment = Alignment.Center) { Tx(t, Dm.t.s16, color = if (on) c.onHl else c.tx, bold = on, maxLines = 1) }
        }
    }
}

/** Two equal top tabs (.tabs.ktb): selected = --tx bold with a full-width underline. */
@Composable
fun KTabs(items: List<String>, sel: Int, tagPrefix: String, onSel: (Int) -> Unit) {
    val c = Dm.c
    Column(Modifier.fillMaxWidth().background(c.bg)) {
        Row(Modifier.fillMaxWidth().height(51.dp)) {
            items.forEachIndexed { i, t ->
                val on = i == sel
                Box(Modifier.weight(1f).fillMaxHeight().clickable { onSel(i) }.testTag("${tagPrefix}_$i"), contentAlignment = Alignment.Center) {
                    Tx(t, Dm.t.s16, color = if (on) c.tx else c.mut, weight = if (on) FontWeight.Bold else FontWeight.SemiBold, maxLines = 1)
                    if (on) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(c.hlb))
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
    }
}

/** Section heading with a gold bar (.h2l). */
@Composable
fun H2L(text: String, modifier: Modifier = Modifier) {
    val c = Dm.c
    Row(modifier.padding(start = 2.dp, top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(Dm.t.s18.lineHeight.value.dp * 0.82f).background(Gold))
        Spacer(Modifier.width(10.dp))
        Tx(text, Dm.t.s18, color = c.hd, bold = true)
    }
}

/** Horizontal pills (.pills .pl). */
@Composable
fun PillsRow(items: List<String>, sel: Int, tagPrefix: String, modifier: Modifier = Modifier, onSel: (Int) -> Unit) {
    Row(modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 6.dp, bottom = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { i, t -> Pill(t, i == sel, "${tagPrefix}_$i") { onSel(i) } }
    }
}

@Composable
fun Pill(text: String, on: Boolean, tag: String, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(22.dp)
    Box(Modifier.height(44.dp).clip(shape).background(if (on) c.hlb else c.card).border(1.dp, if (on) c.hl else c.bd, shape)
        .clickable(onClick = onClick).testTag(tag).padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
        Tx(text, Dm.t.s16, color = if (on) c.onHl else c.tx, maxLines = 1)
    }
}

/** Filled main button (.fab): 52dp, radius 26, s18 bold. */
@Composable
fun Fab(text: String, tag: String, modifier: Modifier = Modifier, enabled: Boolean = true, icon: Ic? = null, fill: Color? = null,
        top: Dp = 14.dp, small: Boolean = false, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(26.dp)
    Row(
        modifier.padding(top = top).fillMaxWidth().height(52.dp).alpha(if (enabled) 1f else 0.45f).clip(shape).background((fill ?: c.hlb).let { if (enabled) it else androidx.compose.ui.graphics.lerp(it, Color(0xFF8C8C8C), .4f) })
            .let { if (enabled) it.clickable(onClick = onClick) else it }.testTag(tag).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) { DmIcon(icon, tint = if (fill != null) Color.White else c.onHl, size = if (small) 20.dp else 22.dp); Spacer(Modifier.width(if (small) 6.dp else 8.dp)) }
        Tx(text, if (small) Dm.t.s16 else Dm.t.s18, color = if (fill != null) Color.White else c.onHl, bold = true, maxLines = 1)
    }
}

/** Outlined button (.btn2). */
@Composable
fun Btn2(text: String, tag: String, modifier: Modifier = Modifier, icon: Ic? = null, top: Dp = 0.dp, small: Boolean = false, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(26.dp)
    Row(
        modifier.padding(top = top).fillMaxWidth().height(52.dp).clip(shape).background(c.card).border(1.5.dp, c.hl, shape)
            .clickable(onClick = onClick).testTag(tag).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) { DmIcon(icon, tint = c.hl, size = 22.dp); Spacer(Modifier.width(8.dp)) }
        Tx(text, if (small) Dm.t.s16 else Dm.t.s18, color = c.hl, bold = true, maxLines = 1)
    }
}

/** Status chip (.st g / m / b). */
@Composable
fun StChip(k: Char, modifier: Modifier = Modifier) {
    val c = Dm.c
    val col = when (k) { 'g' -> c.good; 'b' -> c.bad; else -> Color(0xFFB27A00) }
    val (t, ic) = when (k) { 'g' -> "शुभ" to Ic.Ok; 'b' -> "अशुभ" to Ic.Warn; else -> "मध्यम" to Ic.Time }
    Row(modifier.clip(RoundedCornerShape(12.dp)).border(1.5.dp, col, RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically) {
        DmIcon(ic, tint = col, size = 16.dp)
        Spacer(Modifier.width(6.dp))
        Tx(t, Dm.t.s14, color = col, bold = true, maxLines = 1)
    }
}

/** Label / value row with a 110dp label column (.kv, zebra). */
@Composable
fun Kv(k: String, v: String, i: Int, labelW: Dp = 110.dp, t: String? = null, vColor: Color = Dm.c.tx, vStyle: TextStyle = Dm.t.s16) {
    val c = Dm.c
    Row(Modifier.fillMaxWidth().background(if (i % 2 == 1) c.soft else Color.Transparent).heightIn(min = 38.dp).padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Tx(k, Dm.t.s16, color = c.hl, align = TextAlign.End, modifier = Modifier.width(labelW))
        Spacer(Modifier.width(10.dp))
        Tx(v, vStyle, color = vColor, modifier = Modifier.weight(1f))
        if (!t.isNullOrEmpty()) { Spacer(Modifier.width(8.dp)); Tx(t, Dm.t.s16, color = c.hl, maxLines = 1) }
    }
}

/** Round icon badge (40dp soft circle) used by card headings (.rh .ico / .kv2 .ico). */
@Composable
fun IcoCircle(icon: Ic, size: Dp = 40.dp, bg: Color = Dm.c.soft, tint: Color = Dm.c.hl) {
    Box(Modifier.size(size).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        DmIcon(icon, tint = if (Dm.c.dark) Color(0xFFEFE4CE) else tint, size = size * 0.55f)
    }
}

/** Card title (.ct2). */
@Composable
fun Ct2(text: String, modifier: Modifier = Modifier) {
    Tx(text, Dm.t.s18, color = Dm.c.hd, bold = true, modifier = modifier.padding(bottom = 8.dp))
}

/** Dashed rounded border. */
fun Modifier.dashed(color: Color, radius: Dp, width: Dp = 2.dp): Modifier = this.drawBehind {
    val r = radius.toPx(); val w = width.toPx()
    drawRoundRect(color, topLeft = Offset(w / 2, w / 2), size = androidx.compose.ui.geometry.Size(size.width - w, size.height - w),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r),
        style = Stroke(width = w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))))
}

/** Simple row with content at the left and actions at the right. */
@Composable
fun RowC(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) =
    Row(modifier, verticalAlignment = Alignment.CenterVertically, content = content)

/** Stroke icon from an SVG path in a 24-unit box (for the prototype's inline icons). */
@Composable
fun PIcon(d: String, tint: Color, size: Dp, stroke: Float = 1.9f, modifier: Modifier = Modifier) {
    val path = remember(d) { androidx.compose.ui.graphics.vector.PathParser().parsePathString(d).toPath() }
    androidx.compose.foundation.Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 24f
        scale(u, u, pivot = Offset.Zero) {
            drawPath(path, tint, style = Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        }
    }
}

const val P_DOC = "M7 3.5h8l4 4V20.5H7zM15 3.5v4h4M10 12h6M10 16h6"
const val P_HEART = "M12 20s-7-4.5-7-10a4 4 0 0 1 7-2.5A4 4 0 0 1 19 10c0 5.5-7 10-7 10z"
const val P_CHECK = "M5 12.5l4.5 4.5L19 7.5"
const val P_DOWNLOAD = "M12 4v11M7 11l5 5 5-5M5 20h14"

/** Hindi date like the prototype's toLocaleDateString('hi-IN'): "13 दिसंबर 2026" or short "13 दिस॰ 2026". */
fun hiDate(d: LocalDate, short: Boolean): String {
    val m = JyData.MONTHS[d.monthValue - 1]
    val sm = listOf("जन॰", "फ़र॰", "मार्च", "अप्रैल", "मई", "जून", "जुल॰", "अग॰", "सित॰", "अक्तू॰", "नव॰", "दिस॰")[d.monthValue - 1]
    return "${d.dayOfMonth} ${if (short) sm else m} ${d.year}"
}

/** Ornamented banner of a .sec2 card (prototype .bn.b3): brown band with two gold stars. */
@Composable
fun Banner(text: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().height(52.dp).background(if (Dm.c.dark) Color(0xFF8A2A3A) else Color(0xFF861629)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Orn(); Spacer(Modifier.width(10.dp)); Tx(text, Dm.t.s18, color = Color.White, bold = true); Spacer(Modifier.width(10.dp)); Orn()
    }
}

@Composable
private fun Orn() {
    androidx.compose.foundation.Canvas(Modifier.size(18.dp)) {
        val w = size.width
        val p = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * .5f, 0f); lineTo(w * .62f, w * .38f); lineTo(w, w * .5f); lineTo(w * .62f, w * .62f); lineTo(w * .5f, w)
            lineTo(w * .38f, w * .62f); lineTo(0f, w * .5f); lineTo(w * .38f, w * .38f); close()
        }
        drawPath(p, Gold.copy(alpha = .9f))
    }
}
