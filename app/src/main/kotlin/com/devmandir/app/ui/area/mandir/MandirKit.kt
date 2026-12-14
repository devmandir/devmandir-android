package com.devmandir.app.ui.area.mandir

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm
import kotlinx.coroutines.delay

/*
 * Small building blocks shared by the mandir area pages (prototype classes .pl, .fab, .btn2, .cta2, .h2l,
 * .ico, .sw, .srch, .card). Kept here so the area does not need edits in Common.kt.
 */

/** Line icons that the shared Ic set does not have (prototype's inline SVGs), 24 grid, stroke. */
enum class MIc(val spec: String) {
    Phone("PM6 3h3l1.5 4-2 1.5a11 11 0 0 0 5 5L15 11.5l4 1.5v3a2 2 0 0 1 -2 2A14 14 0 0 1 4 5a2 2 0 0 1 2-2z"),
    Tag("PM3.5 12.5V4.5a1 1 0 0 1 1-1h8l8 8-9 9zM8 8h.01"),
    Thumb("PM7 11v9H4v-9zM7 11l4-7c1.500 0 2.500 1 2.500 2.500V9H19a2 2 0 0 1 2 2.300l-1 6A2 2 0 0 1 18 19H7"),
    Copy("PM8 8h11v12H8zM5 15V6a2 2 0 0 1 2-2h8"),
    Speaker("PM4 9v6h4l5 4V5L8 9zM16 9a4 4 0 0 1 0 6M18.500 6.500a8 8 0 0 1 0 11"),
    Wallet("PM3 7.5A2.500 2.500 0 0 1 5.500 5H18a1 1 0 0 1 1 1v2M3 7.500V17a2 2 0 0 0 2 2h14a1 1 0 0 0 1-1v-9a1 1 0 0 0-1-1H5.500A2.500 2.500 0 0 1 3 7.500zM16 13.500h2"),
    ListV("PM4 6h2M9 6h11M4 12h2M9 12h11M4 18h2M9 18h11"),
    KundliSend("PM3 3h18v18H3zM3 3l18 18M21 3L3 21M12 3l9 9-9 9-9-9z"),
    ;

    internal val path by lazy { PathParser().parsePathString(spec.substring(1)).toPath() }
}

@Composable
fun MIcon(icon: MIc, modifier: Modifier = Modifier, tint: Color = Dm.c.hl, size: Dp = 24.dp, stroke: Float = 1.9f) {
    Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 24f
        scale(u, u, pivot = Offset.Zero) {
            drawPath(icon.path, tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

/** Filled grid icon (4 rounded squares) for the list/grid toggle. */
@Composable
fun GridIcon(tint: Color, size: Dp) {
    Canvas(Modifier.size(size)) {
        val u = this.size.minDimension / 24f
        for ((x, y) in listOf(4f to 4f, 13.5f to 4f, 4f to 13.5f, 13.5f to 13.5f)) {
            drawRoundRect(tint, Offset(x * u, y * u), androidx.compose.ui.geometry.Size(6.5f * u, 6.5f * u),
                androidx.compose.ui.geometry.CornerRadius(1.5f * u))
        }
    }
}

/** Pill chip (prototype .pl): white with border, selected = filled --hlb. */
@Composable
fun MChip(text: String, on: Boolean, tag: String, onClick: () -> Unit, height: Dp = 42.dp, padH: Dp = 18.dp) {
    val c = Dm.c
    val shape = RoundedCornerShape(height / 2)
    Box(
        Modifier.height(height).testTag(tag).clip(shape).background(if (on) c.hlb else c.card)
            .border(1.dp, if (on) c.hlb else c.bd, shape).clickable(onClick = onClick).padding(horizontal = padH),
        contentAlignment = Alignment.Center,
    ) { Tx(text, Dm.t.s16, color = if (on) c.onHl else c.tx, maxLines = 1) }
}

/** Horizontal chip row that scrolls, starting at the page edge padding. */
@Composable
fun ChipRow(modifier: Modifier = Modifier, start: Dp = 12.dp, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = start, end = 12.dp, top = 2.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, content = content,
    )
}

/** Big filled button (prototype .fab): 52dp, pill, --hlb. */
@Composable
fun MFab(text: String, tag: String, modifier: Modifier = Modifier, icon: Ic? = null, micon: MIc? = null, fill: Color? = null,
         fg: Color? = null, height: Dp = 52.dp, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(26.dp)
    val tc = fg ?: c.onHl
    Row(
        modifier.height(height).testTag(tag).softShadow(shape, 2.dp).clip(shape).background(fill ?: c.hlb).clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { DmIcon(icon, tint = tc, size = 22.dp); Spacer(Modifier.width(8.dp)) }
        if (micon != null) { MIcon(micon, tint = tc, size = 22.dp); Spacer(Modifier.width(8.dp)) }
        Tx(text, Dm.t.s18, color = tc, bold = true, maxLines = 1)
    }
}

/** Outlined button (prototype .btn2): 52dp, --hl border and text. */
@Composable
fun MBtn2(text: String, tag: String, modifier: Modifier = Modifier, icon: Ic? = null, height: Dp = 52.dp, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(26.dp)
    Row(
        modifier.height(height).testTag(tag).clip(shape).background(c.card).border(1.5.dp, c.hl, shape).clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { DmIcon(icon, tint = c.hl, size = 22.dp); Spacer(Modifier.width(10.dp)) }
        Tx(text, Dm.t.s18, color = c.hl, bold = true, maxLines = 1)
    }
}

/** Small filled button (prototype .cta2): 42dp pill. */
@Composable
fun MCta(text: String, tag: String, modifier: Modifier = Modifier, icon: Ic? = null, fill: Color? = null, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(26.dp)
    Row(
        modifier.height(42.dp).testTag(tag).clip(shape).background(fill ?: c.hlb).clickable(onClick = onClick).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { DmIcon(icon, tint = c.onHl, size = 18.dp); Spacer(Modifier.width(6.dp)) }
        Tx(text, Dm.t.s16, color = c.onHl, bold = true, maxLines = 1)
    }
}

/** Section heading with a gold bar at left (prototype .h2l). */
@Composable
fun H2l(text: String, modifier: Modifier = Modifier, extra: String? = null) {
    val c = Dm.c
    Row(modifier.padding(start = 2.dp, top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(22.dp).background(Color(0xFFC9A227)))
        Spacer(Modifier.width(10.dp))
        Tx(text, Dm.t.s18, color = c.hd, bold = true, maxLines = 1)
        if (extra != null) { Spacer(Modifier.width(6.dp)); Tx(extra, Dm.t.s14, color = c.mut, maxLines = 1) }
    }
}

/** Round icon well (prototype .ico): 48dp soft circle. */
@Composable
fun Ico(icon: Ic, size: Dp = 48.dp, bg: Color = Dm.c.soft, tint: Color = Dm.c.hl, iconSize: Dp = 24.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        DmIcon(icon, tint = tint, size = iconSize)
    }
}

/** On/off switch (prototype .sw): 46 x 26, green when on. */
@Composable
fun MSwitch(on: Boolean, tag: String, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(14.dp)
    Box(
        Modifier.size(46.dp, 27.dp).testTag(tag).clip(shape)
            .background(if (on) Brush.verticalGradient(listOf(Color(0xFF2FB566), Color(0xFF168A47))) else SolidColor(c.pill))
            .border(1.dp, if (on) Color(0xFF168A47) else c.bd, shape).clickable(onClick = onClick),
    ) {
        Box(
            Modifier.align(if (on) Alignment.CenterEnd else Alignment.CenterStart).padding(horizontal = 3.dp).size(21.dp)
                .clip(CircleShape).background(if (on) Color.White else Color(0xFF5A4030))
        )
    }
}

/** Card (prototype .card): white, radius 18, border, soft shadow. */
@Composable
fun MCard(modifier: Modifier = Modifier, fill: Color = Dm.c.card, border: Color = Dm.c.bd, radius: Dp = 18.dp, pad: Dp = 14.dp,
          content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(radius)
    Column(modifier.fillMaxWidth().softShadow(shape, 3.dp).clip(shape).background(fill).border(1.dp, border, shape).padding(pad), content = content)
}

/** Single-line text input with hint (no material). */
@Composable
fun MField(
    value: String, onChange: (String) -> Unit, hint: String, tag: String, modifier: Modifier = Modifier,
    style: TextStyle = Dm.t.s16, hintColor: Color = Dm.c.mut, singleLine: Boolean = true, onDone: (() -> Unit)? = null,
) {
    val c = Dm.c
    BasicTextField(
        value = value, onValueChange = onChange, singleLine = singleLine,
        textStyle = style.copy(color = c.tx), cursorBrush = SolidColor(c.hl),
        keyboardOptions = KeyboardOptions(imeAction = if (onDone != null) ImeAction.Done else ImeAction.Default),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
        modifier = modifier.testTag(tag),
        decorationBox = { inner ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) Tx(hint, style, color = hintColor, maxLines = 1)
                inner()
            }
        },
    )
}

/** Search box (prototype .srch): icon + input, white, 1dp border. */
@Composable
fun SearchBox(value: String, onChange: (String) -> Unit, hint: String, tag: String, modifier: Modifier = Modifier) {
    val c = Dm.c
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier.fillMaxWidth().height(48.dp).clip(shape).background(c.card).border(1.dp, c.bd, shape).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DmIcon(Ic.Search, tint = c.hl, size = 22.dp)
        Spacer(Modifier.width(12.dp))
        MField(value, onChange, hint, tag, Modifier.weight(1f))
        if (value.isNotEmpty()) {
            Box(Modifier.size(32.dp).clip(CircleShape).testTag(tag + "_clear").clickable { onChange("") }, contentAlignment = Alignment.Center) {
                DmIcon(Ic.X, tint = c.mut, size = 18.dp)
            }
        }
    }
}

/** Centred dialog drawn over a full-screen page (prototype #aiDlg, not a sheet). */
@Composable
fun BoxScope.MDialog(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val c = Dm.c
    Box(
        Modifier.matchParentSize().background(Color(0x8C1E0C04))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.padding(16.dp).widthIn(max = 420.dp).fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(c.card)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 16.dp),
            content = content,
        )
    }
}

/** Two buttons side by side for dialogs: "नहीं" (outlined) and "हाँ" (filled). */
@Composable
fun DialogTwo(no: String, yes: String, tagNo: String, tagYes: String, onNo: () -> Unit, onYes: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MBtn2(no, tagNo, Modifier.weight(1f), onClick = onNo)
        MFab(yes, tagYes, Modifier.weight(1f), onClick = onYes)
    }
}

/** Ticks every [ms] while composed (for clocks and countdowns). */
@Composable
fun rememberTicker(ms: Long = 1000L): Long {
    var t by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(ms) { while (true) { delay(ms); t = System.currentTimeMillis() } }
    return t
}

/** Note line (prototype .note). */
@Composable
fun MNote(text: String, modifier: Modifier = Modifier) {
    Tx(text, Dm.t.s12, color = Dm.c.mut, align = TextAlign.Center, modifier = modifier.fillMaxWidth().padding(top = 16.dp))
}

/** Scrolling page column with the prototype's 12dp side padding. */
@Composable
fun MPage(pad: PaddingValues = PaddingValues(start = 12.dp, end = 12.dp, top = 0.dp, bottom = 24.dp), tag: String? = null,
          content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().let { if (tag != null) it.testTag(tag) else it }.verticalScroll(rememberScrollState()).padding(pad), content = content)
}

/** Hindi-English-Hinglish loose match (prototype window.smatch): consonant skeletons, vowels dropped. */
object Smatch {
    private val DVM = mapOf(
        'क' to "k", 'ख' to "k", 'ग' to "g", 'घ' to "g", 'ङ' to "n", 'च' to "c", 'छ' to "c", 'ज' to "j", 'झ' to "j", 'ञ' to "n",
        'ट' to "t", 'ठ' to "t", 'ड' to "d", 'ढ' to "d", 'ण' to "n", 'त' to "t", 'थ' to "t", 'द' to "d", 'ध' to "d", 'न' to "n",
        'प' to "p", 'फ' to "p", 'ब' to "b", 'भ' to "b", 'म' to "m", 'य' to "y", 'र' to "r", 'ल' to "l", 'व' to "v", 'श' to "s",
        'ष' to "s", 'स' to "s", 'ह' to "h", 'ं' to "n", 'ृ' to "r", 'ऋ' to "r",
    )

    private fun skel(t0: String): String {
        val t = t0.lowercase()
        val o = StringBuilder()
        for (ch in t) o.append(DVM[ch] ?: if (ch in 'a'..'z') ch.toString() else "")
        var s = o.toString().replace("chh", "c").replace("ch", "c").replace("kh", "k").replace("gh", "g").replace("sh", "s")
            .replace("th", "t").replace("dh", "d").replace("bh", "b").replace("ph", "p").replace("jh", "j").replace("x", "ks")
            .replace("f", "p").replace("w", "v").replace("z", "j").replace("q", "k")
        s = s.replace(Regex("[aeiouy]"), "")
        return s.replace(Regex("(.)\\1+"), "$1")
    }

    private fun words(t: String) = t.lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }.map { skel(it) }.filter { it.isNotEmpty() }

    fun match(hay: String, q0: String): Boolean {
        val q = q0.trim()
        if (q.isEmpty()) return true
        if (hay.lowercase().contains(q.lowercase())) return true
        val hw = words(hay)
        val ws = words(q)
        if (ws.isEmpty()) return false
        return ws.all { w -> w.length >= 2 && hw.any { x -> if (w.length >= 3) x.contains(w) else x.startsWith(w) } }
    }
}

/** Number with Indian grouping: 116867 -> 1,16,867 (prototype toLocaleString('en-IN')). */
fun inr(n: Int): String {
    val s = n.toString()
    if (s.length <= 3) return s
    val last = s.takeLast(3)
    var rest = s.dropLast(3)
    val parts = ArrayList<String>()
    while (rest.length > 2) { parts.add(0, rest.takeLast(2)); rest = rest.dropLast(2) }
    if (rest.isNotEmpty()) parts.add(0, rest)
    return parts.joinToString(",") + "," + last
}

/** Western grouping 116867 -> 116,867 (prototype fmt()). */
fun grp(n: Int): String = n.toString().reversed().chunked(3).joinToString(",").reversed()

/** Spacer helpers. */
@Composable fun VGap(h: Dp) = Spacer(Modifier.height(h))
@Composable fun HGap(w: Dp) = Spacer(Modifier.width(w))

/** Small rounded label (prototype .chp). */
@Composable
fun Chp(text: String, bg: Color = Dm.c.peach, fg: Color = Dm.c.hl, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(10.dp)).background(bg).padding(horizontal = 10.dp, vertical = 1.dp)) {
        Tx(text, Dm.t.s12, color = fg, bold = true, maxLines = 1)
    }
}

/** Placeholder so unused-import warnings stay quiet in both builds. */
@Suppress("unused") private val keepOffset = Modifier.offset(0.dp, 0.dp).heightIn(0.dp)
