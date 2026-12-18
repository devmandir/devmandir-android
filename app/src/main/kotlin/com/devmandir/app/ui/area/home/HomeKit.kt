package com.devmandir.app.ui.area.home

import com.devmandir.app.ui.components.img
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.FitTx
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.components.tap
import com.devmandir.app.ui.theme.Dm
import kotlin.math.abs

/** Line icons used only by the home area (prototype flow96 P set + a few symbols), SVG path data on a 24 grid. */
object HIc {
    const val box = "M4 8l8-4 8 4v8l-8 4-8-4zM4 8l8 4 8-4M12 12v8"
    const val sliders = "M4 7h10M18 7h2M4 17h2M10 17h10M16 5v4M8 15v4"
    const val hist = "M4 12a8 8 0 1 0 2.500-5.800M4 5v4.500h4.500M12 8v4.500l3 1.500"
    const val doc = "M7 3.500h8l4 4V20.500H7zM15 3.500v4h4M10 12h6M10 16h6"
    const val spark = "M12 3l1.800 5.200L19 10l-5.200 1.800L12 17l-1.800-5.200L5 10l5.200-1.800zM18 16l.8 2.200L21 19l-2.200.8L18 22l-.8-2.200L15 19l2.200-.8z"
    const val ppl = "M9 11a3 3 0 1 0 0-6 3 3 0 0 0 0 6zM3 20c0-3 2.500-5 6-5s6 2 6 5M17 11a2.500 2.500 0 1 0 0-5M16 15c3 0 5 1.800 5 5"
    const val moon = "M20 14.500A8 8 0 1 1 9.500 4a6.500 6.500 0 0 0 10.500 10.500z"
    const val help = "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM9.500 9.500a2.500 2.500 0 1 1 3.500 2.300c-.7.400-1 .9-1 1.700M12 17h.01"
    const val info = "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 11v6M12 7.500h.01"
    const val out = "M14 4h4a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-4M10 8l-4 4 4 4M6 12h10"
    const val trash = "M5 7h14M9 7V4h6v3M7 7l1 13h8l1-13"
    const val gift = "M4 10h16v10H4zM3 7h18v3H3zM12 7v13M12 7c-3 0-4-3-2-3.500 2-.5 2 3.500 2 3.500zM12 7c3 0 4-3 2-3.500-2-.5-2 3.500-2 3.500z"
    const val aa = "M4 19l5-13 5 13M6 14h6M16 19l3-8 3 8"
    const val wal = "M4 7.500A2.500 2.500 0 0 1 6.500 5H18v3M4 7.500V17a2 2 0 0 0 2 2h12a1 1 0 0 0 1-1V9a1 1 0 0 0-1-1H6.500A2.500 2.500 0 0 1 4 7.500zM16 13.500h.01"
    const val camera = "M4 8h3l2-2.500h6L17 8h3v11H4zM12 16.500a3.500 3.500 0 1 0 0-7 3.500 3.500 0 0 0 0 7z"
    const val person = "M12 12.300a3.800 3.800 0 1 0 0-7.600 3.800 3.800 0 0 0 0 7.600zM4.500 20c.8-3.800 3.700-5.800 7.500-5.800s6.700 2 7.500 5.800"
    const val image = "M4 5h16v14H4zM4 16l5-5 4 4 3-3 4 4M15.500 9.500h.01"
    const val wa = "M12 3.200a8.800 8.800 0 0 0-7.600 13.200L3.200 20.800l4.500-1.200A8.800 8.800 0 1 0 12 3.200z"
}

/** Draws [d] (SVG path data, 24 grid) as a round-capped line icon. */
@Composable
fun HIcon(d: String, modifier: Modifier = Modifier, tint: Color = Dm.c.hl, size: Dp = 24.dp, stroke: Float = 1.9f) {
    val path = remember(d) { PathParser().parsePathString(d).toPath() }
    Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 24f
        scale(u, u, pivot = Offset.Zero) {
            drawPath(path, tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

/** Banner colours of the home sections (prototype --bn1..--bn5), light / dark. */
private val bnLight = listOf(Color(0xFF1B4D38), Color(0xFFC0400A), Color(0xFF861629), Color(0xFF254F8F), Color(0xFF946000))
private val bnDark = listOf(Color(0xFF24523F), Color(0xFF9A3C10), Color(0xFF8A2A3A), Color(0xFF3A5A92), Color(0xFF8A5A0B))

private fun mixBlack(c: Color, keep: Float) = Color(c.red * keep, c.green * keep, c.blue * keep, 1f)

/**
 * Prototype rotation of the five section banners: base [3,2,1,4,5] shifted by the hour (REF 498787).
 * [hourIndex] = hours since 1970 in local time. Returns the colour number 1..5 of section [i].
 */
fun bannerNo(i: Int, hourIndex: Long): Int {
    val base = intArrayOf(3, 2, 1, 4, 5)
    val off = (((hourIndex - 498787L) % 5 + 5) % 5).toInt()
    return base[(i + off) % 5]
}

/** Section card of the home page (prototype .sec2 with its .bn banner, p2 style). */
@Composable
fun SecCard(title: String, colorNo: Int, modifier: Modifier = Modifier, tag: String? = null, content: @Composable ColumnScope.() -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier.padding(horizontal = 12.dp).fillMaxWidth().softShadow(shape, 5.dp).clip(shape).background(c.card)
            .border(1.dp, c.secBd, shape).let { if (tag != null) it.testTag(tag) else it },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Banner(title, colorNo)
        content()
    }
}

@Composable
private fun Banner(title: String, n: Int) {
    val c = Dm.c
    val brush = if (n == 5) {
        if (c.dark) Brush.verticalGradient(listOf(Color(0xFF8B4900), Color(0xFF6A3700)))
        else Brush.verticalGradient(listOf(Color(0xFFB05400), Color(0xFF8E4300)))
    } else {
        val b = (if (c.dark) bnDark else bnLight)[n - 1]
        if (c.dark) Brush.verticalGradient(listOf(mixBlack(b, .66f), mixBlack(b, .48f)))
        else Brush.verticalGradient(listOf(b, mixBlack(b, .82f), mixBlack(b, .7f)))
    }
    Box(Modifier.fillMaxWidth().height(46.dp).background(brush)) {
        Box(
            Modifier.align(Alignment.Center).offset(x = (-96).dp, y = (-2).dp).size(26.dp).clip(CircleShape)
                .background(if (n == 5) Color.Black.copy(alpha = .22f) else Color.White.copy(alpha = .16f))
                .border(1.5.dp, Color(0xFFE3C77A), CircleShape),
            contentAlignment = Alignment.Center,
        ) { Tx("✦", Dm.t.px(12f, 1f, 1f), color = Color(0xFFF6D98A)) }
        Tx(title, Dm.t.s18, color = if (c.dark) Color(0xFFEADBC0) else Color.White, bold = true, maxLines = 1,
            modifier = Modifier.align(Alignment.Center).offset(y = (-3).dp))
        Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(18.dp).height(1.dp).background(Color(0xAAFFE9A8)))
            Tx(" ✦ ", Dm.t.px(8f, 1f), color = Color(0xFFFFE9A8))
            Box(Modifier.width(18.dp).height(1.dp).background(Color(0xAAFFE9A8)))
        }
    }
}

/** Soft list row with round icon, bold title and a line (prototype .nr in a section). */
@Composable
fun NrRow(icon: Ic, title: String, sub: String, tag: String, image: String? = null, round: Boolean = false, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.padding(start = 14.dp, end = 14.dp, top = 5.dp).fillMaxWidth().heightIn(min = 50.dp).clip(shape)
            .background(if (c.dark) Color(0xFF301D0F) else c.soft).border(1.dp, if (c.dark) Color(0xFF624424) else Color(0xFFEFE2C6), shape)
            .testTag(tag).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // A colour picture (assets/ui, Ami's icons) when given and present; otherwise the line icon in a circle.
        val pic = image?.let { img(it) }
        if (pic != null && round) Image(pic, null, Modifier.size(36.dp).clip(CircleShape).border(1.5.dp, Color(0xFFE9C46A), CircleShape),
            contentScale = ContentScale.Crop)
        else if (pic != null) Image(pic, null, Modifier.size(36.dp), contentScale = ContentScale.Fit)
        else Box(Modifier.size(36.dp).clip(CircleShape).background(c.card), contentAlignment = Alignment.Center) {
            DmIcon(icon, tint = if (c.dark) Color(0xFFEFE4CE) else c.tx, size = 21.dp)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            FitTx(title, Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.3f), color = c.hl, bold = true)
            FitTx(sub, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.3f), color = c.tx)
        }
        Spacer(Modifier.width(6.dp))
        DmIcon(Ic.Fwd, tint = c.mut, size = 20.dp)
    }
}

/** "सभी पर्व देखें ›" link (prototype .all). */
@Composable
fun AllLink(text: String, tag: String, onClick: () -> Unit) {
    val c = Dm.c
    Row(
        Modifier.padding(top = 8.dp, bottom = 2.dp).heightIn(min = 40.dp).clip(RoundedCornerShape(12.dp)).testTag(tag)
            .clickable(onClick = onClick).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tx(text, Dm.t.s16, color = c.hl, maxLines = 1, weight = FontWeight.Medium)
        Spacer(Modifier.width(6.dp))
        DmIcon(Ic.Fwd, tint = c.hl, size = 18.dp)
    }
}

/** Switch (prototype .sw): green when on. */
@Composable
fun DmSwitch(on: Boolean, tag: String, onToggle: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(15.dp)
    Box(
        Modifier.width(52.dp).height(30.dp).clip(shape)
            .background(if (on) Brush.verticalGradient(listOf(Color(0xFF2FB566), Color(0xFF168A47))) else SolidColor(c.pill))
            .border(2.dp, if (on) Color(0xFF168A47) else c.bd, shape).testTag(tag).clickable(onClick = onToggle),
    ) {
        Box(
            Modifier.align(if (on) Alignment.CenterEnd else Alignment.CenterStart).padding(horizontal = 3.dp).size(20.dp)
                .clip(CircleShape).background(if (on) Color.White else c.mut)
        )
    }
}

/** One-line text field with placeholder (prototype inputs). */
@Composable
fun HField(
    value: String,
    onChange: (String) -> Unit,
    hint: String,
    tag: String,
    modifier: Modifier = Modifier,
    style: TextStyle = Dm.t.s18,
    number: Boolean = false,
    onDone: (() -> Unit)? = null,
) {
    val c = Dm.c
    Box(modifier, contentAlignment = Alignment.CenterStart) {
        if (value.isEmpty()) Tx(hint, style, color = if (c.dark) Color(0xFF8C7C63) else Color(0xFFA99A83), maxLines = 1)
        BasicTextField(
            value = value, onValueChange = onChange, singleLine = true,
            textStyle = style.copy(color = c.tx), cursorBrush = SolidColor(c.hl),
            keyboardOptions = KeyboardOptions(keyboardType = if (number) KeyboardType.Number else KeyboardType.Text,
                imeAction = if (onDone != null) ImeAction.Search else ImeAction.Done),
            keyboardActions = KeyboardActions(onAny = { onDone?.invoke() }),
            modifier = Modifier.fillMaxWidth().testTag(tag),
        )
    }
}

/** Pill button used in dialogs (prototype #aiDlg .two / .btn / .dlg .acts). */
@Composable
fun DlgButton(text: String, tag: String, modifier: Modifier = Modifier, filled: Boolean = true, fill: Color? = null,
              outline: Color? = null, fg: Color? = null, enabled: Boolean = true, height: Dp = 50.dp, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(26.dp)
    val bg = fill ?: if (filled) c.hlb else c.card
    Box(
        modifier.height(height).clip(shape).background(if (enabled) bg else bg.copy(alpha = .45f))
            .let { if (outline != null) it.border(1.5.dp, outline, shape) else it }
            .testTag(tag).clickable(enabled = enabled, onClick = onClick).padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) { Tx(text, Dm.t.s18, color = fg ?: if (filled) c.onHl else c.hl, bold = true, maxLines = 1, align = TextAlign.Center) }
}

/** Three-way chooser "अ / अ+ / अ++" for the text size. */
@Composable
fun ZoomChips(selected: Int, tagPrefix: String, modifier: Modifier = Modifier, wide: Boolean = true, onSelect: (Int) -> Unit) {
    val c = Dm.c
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(if (wide) 6.dp else 4.dp)) {
        H.zLabels.forEachIndexed { i, label ->
            val on = i == selected
            val shape = RoundedCornerShape(if (wide) 12.dp else 10.dp)
            Box(
                Modifier.let { if (wide) it.weight(1f).height(42.dp) else it.widthIn(min = 44.dp).height(36.dp) }.clip(shape)
                    .background(if (on) c.hlb else c.card).border(1.5.dp, if (on) Color.Transparent else c.bd, shape)
                    .testTag("${tagPrefix}_z$i").clickable { onSelect(i) }.let { if (wide) it else it.padding(horizontal = 7.dp) },
                contentAlignment = Alignment.Center,
            ) {
                Tx(label, Dm.t.px(16f + 2f * i, 1.2f), color = if (on) c.onHl else c.tx, bold = true, maxLines = 1)
            }
        }
    }
}

/** Tiny helper: ₹ with Indian grouping, no decimals ("₹1,000"). */
fun rs(n: Long): String {
    val s = abs(n).toString()
    val out = if (s.length <= 3) s else {
        val last3 = s.takeLast(3)
        var rest = s.dropLast(3)
        val parts = mutableListOf<String>()
        while (rest.length > 2) { parts.add(0, rest.takeLast(2)); rest = rest.dropLast(2) }
        if (rest.isNotEmpty()) parts.add(0, rest)
        parts.joinToString(",") + "," + last3
    }
    return "₹$out"
}

/** "₹0.00" */
fun rs2(n: Long): String = rs(n) + ".00"

@Composable
fun Modifier.tapTag(tag: String, onClick: () -> Unit): Modifier = this.testTag(tag).tap(onClick)
