package com.devmandir.app.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.foundation.Image
import kotlin.math.abs
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.S
import com.devmandir.app.ui.theme.Dm

/**
 * Pictures of the UI (prototype assets: hbg1.jpg, hero1.jpg, ico_kundli.png ...), by file name. Supplied by
 * the platform: the Android glue reads app/src/main/assets/ui/<name>, the desktop preview reads files.
 * null = not available; the UI then draws a plain placeholder in the same box.
 */
val LocalDmImages = staticCompositionLocalOf<(String) -> ImageBitmap?> { { null } }

@Composable
fun img(name: String): ImageBitmap? {
    val f = LocalDmImages.current
    return remember(f, name) { try { f(name) } catch (e: Exception) { null } }
}

/** Preview-only hooks: the desktop renderer lists every text, its style and every text cut short. Null in the app. */
object TextAudit {
    @JvmField var sink: ((text: String, style: TextStyle, bold: Boolean) -> Unit)? = null
    @JvmField var cut: ((text: String, how: String) -> Unit)? = null
    private val none: (TextLayoutResult) -> Unit = {}
    fun onLayout(text: String): (TextLayoutResult) -> Unit {
        val c = cut ?: return none
        return { r -> if (r.hasVisualOverflow) c(text, "cut") }
    }
}

/** Plain text in token styles. */
@Composable
fun Tx(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Dm.c.tx,
    bold: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    align: TextAlign? = null,
    weight: FontWeight? = null,
) {
    TextAudit.sink?.invoke(text, style, bold || (weight ?: style.fontWeight ?: FontWeight.Normal) >= FontWeight.SemiBold)
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(color = color, fontWeight = weight ?: if (bold) FontWeight.Bold else style.fontWeight)
            .let { if (align != null) it.copy(textAlign = align) else it },
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = TextAudit.onLayout(text),
    )
}

@Composable
fun Tx(
    text: AnnotatedString,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Dm.c.tx,
    maxLines: Int = Int.MAX_VALUE,
    align: TextAlign? = null,
) {
    TextAudit.sink?.invoke(text.text, style, (style.fontWeight ?: FontWeight.Normal) >= FontWeight.SemiBold)
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(color = color).let { if (align != null) it.copy(textAlign = align) else it },
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = TextAudit.onLayout(text.text),
    )
}

/**
 * One line of text that shrinks its font (down to [minScale]) until it fits the width; if it still does not fit,
 * it wraps onto up to [wrapLines] lines at full size (ellipsis only after that).
 * Used where the larger text sizes would otherwise cut a line short (Ami, 15 Dec).
 */
@Composable
fun FitTx(
    text: AnnotatedString,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Dm.c.tx,
    bold: Boolean = false,
    align: TextAlign? = null,
    minScale: Float = 0.72f,
    wrapLines: Int = 2,
    sizeFor: List<String>? = null,
) {
    val base = style.copy(color = color, fontWeight = if (bold) FontWeight.Bold else style.fontWeight, textAlign = TextAlign.Start)
    TextAudit.sink?.invoke(text.text, base, (base.fontWeight ?: FontWeight.Normal) >= FontWeight.SemiBold)
    val measurer = rememberTextMeasurer(cacheSize = 4)
    val center = align == TextAlign.Center
    val endAl = align == TextAlign.End || align == TextAlign.Right
    // One plain layout (no sub-composition): measure the line at full size, shrink the font only if it
    // does not fit, then draw it. Cheap enough for long lists and the first frame of home.
    val res = remember { arrayOfNulls<TextLayoutResult>(1) }
    val pos = remember { IntArray(2) }
    // Widest of [sizeFor] per (width, font size): the font is picked to fit that one, so every value
    // (each date of the year, say) is drawn at the same size instead of only the long ones shrinking.
    val widest = remember(sizeFor) { HashMap<Long, Int>() }
    Spacer(
        modifier
            .semantics { this.text = text }
            .drawBehind { if (text.length >= 0 && base.color.alpha >= 0f) res[0]?.let { drawText(it, topLeft = Offset(pos[0].toFloat(), pos[1].toFloat())) } }
            .layout { m, c ->
                val maxW = c.maxWidth
                var st = base
                if (c.hasBoundedWidth) {
                    val own = measurer.measure(text, base, softWrap = false, maxLines = 1).size.width
                    val w = if (sizeFor.isNullOrEmpty()) own else maxOf(own,
                        widest.getOrPut((maxW.toLong() shl 32) or base.fontSize.value.toBits().toLong().and(0xffffffffL)) {
                            sizeFor.maxOf { measurer.measure(it, base, softWrap = false, maxLines = 1).size.width }
                        })
                    if (w > maxW) {
                        val k = (maxW.toFloat() / w * 0.99f).coerceIn(minScale, 1f)
                        st = base.copy(fontSize = base.fontSize * k, lineHeight = if (base.lineHeight.isSpecified) base.lineHeight * k else base.lineHeight)
                    }
                }
                var r = measurer.measure(text, st, overflow = TextOverflow.Ellipsis, softWrap = false, maxLines = 1,
                    constraints = if (c.hasBoundedWidth) Constraints(maxWidth = maxW) else Constraints())
                // Still too long at the smallest size: wrap onto a second line (full size) instead of cutting it.
                if (r.hasVisualOverflow && wrapLines > 1 && c.hasBoundedWidth) {
                    for (ws in listOf(base, st)) {
                        val wrapped = measurer.measure(text, ws.copy(textAlign = align ?: TextAlign.Start), overflow = TextOverflow.Ellipsis,
                            softWrap = true, maxLines = wrapLines, constraints = Constraints(maxWidth = maxW))
                        if (wrapped.size.height <= c.maxHeight && !wrapped.hasVisualOverflow) { r = wrapped; break }
                    }
                }
                res[0] = r
                TextAudit.cut?.let { if (r.hasVisualOverflow) it(text.text, "cut") else if (st !== base) it(text.text, "shrunk") }
                val w = maxOf(c.minWidth, r.size.width).coerceAtMost(maxW)
                val h = maxOf(c.minHeight, r.size.height).coerceAtMost(c.maxHeight)
                pos[0] = when { r.lineCount > 1 -> 0; center -> (w - r.size.width) / 2; endAl -> w - r.size.width; else -> 0 }
                pos[1] = (h - r.size.height) / 2
                val pl = m.measure(Constraints.fixed(w, h))
                layout(w, h) { pl.place(0, 0) }
            },
    )
}

@Composable
fun FitTx(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Dm.c.tx,
    bold: Boolean = false,
    align: TextAlign? = null,
    minScale: Float = 0.72f,
    wrapLines: Int = 2,
    sizeFor: List<String>? = null,
) = FitTx(AnnotatedString(text), style, modifier, color, bold, align, minScale, wrapLines, sizeFor)

/** "label <b>value</b>" helper: plain parts and coloured bold parts. */
fun rich(vararg parts: Pair<String, SpanStyle?>): AnnotatedString {
    val b = AnnotatedString.Builder()
    for ((t, st) in parts) {
        if (st != null) { b.pushStyle(st); b.append(t); b.pop() } else b.append(t)
    }
    return b.toAnnotatedString()
}

fun bold(c: Color) = SpanStyle(color = c, fontWeight = FontWeight.Bold)

val noRipple = MutableInteractionSource()

@Composable
fun Modifier.tap(onClick: () -> Unit): Modifier =
    this.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)

/** Card: radius 18, 1dp border, soft shadow (prototype .card). */
@Composable
fun DmCard(
    modifier: Modifier = Modifier,
    fill: Color = Dm.c.card,
    border: Color = Dm.c.bd,
    radius: Dp = Dm.s.cardRadius,
    shadow: Dp = 3.dp,
    padding: PaddingValues = PaddingValues(0.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier
            .softShadow(shape, shadow)
            .clip(shape)
            .background(fill)
            .border(1.dp, border, shape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(padding),
        content = content,
    )
}

@Composable
fun Modifier.softShadow(shape: Shape, elevation: Dp = 5.dp): Modifier =
    if (elevation.value <= 0f) this
    else this.shadow(elevation, shape, clip = false, ambientColor = Dm.c.shadow, spotColor = Dm.c.shadow)

/** All buttons: one pill radius (26dp), one height (44dp), icon at left, text centred. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Ic? = null,
    filled: Boolean = true,
    fill: Color? = null,
    fg: Color? = null,
    height: Dp = Dm.s.buttonHeight,
    style: TextStyle = Dm.t.s16,
) {
    val c = Dm.c
    val shape = RoundedCornerShape(Dm.s.pillRadius)
    val bg = fill ?: if (filled) c.hlb else c.card
    val tc = fg ?: if (filled) c.onHl else c.hl
    Box(
        modifier
            .height(height)
            .clip(shape)
            .background(bg)
            .let { if (!filled && fill == null) it.border(1.5.dp, c.hl, shape) else it }
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) DmIcon(icon, tint = tc, size = 20.dp, modifier = Modifier.align(Alignment.CenterStart))
        Tx(text, style, color = tc, bold = true, maxLines = 1, align = TextAlign.Center,
            modifier = Modifier.padding(horizontal = if (icon != null) 26.dp else 0.dp))
    }
}

/**
 * Text tabs with a 48dp underline under the selected one (prototype .tabs): scrolls sideways, keeps the
 * selected tab in view. [fill] spreads few tabs over the width instead of packing them at the start.
 */
@Composable
fun TabStrip(items: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, fill: Boolean = false, iconOf: ((Int) -> (@Composable () -> Unit)?)? = null) {
    val c = Dm.c
    val scroll = rememberScrollState()
    val xs = remember { mutableMapOf<Int, Pair<Int, Int>>() }
    val density = LocalDensity.current
    LaunchedEffect(selected) {
        val p = xs[selected] ?: return@LaunchedEffect
        val view = scroll.maxValue.let { _ -> 0 }
        val target = (p.first + p.second / 2 - with(density) { 180.dp.roundToPx() }).coerceIn(0, scroll.maxValue)
        if (view == 0) scroll.animateScrollTo(target)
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
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(Modifier.offset(y = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        iconOf?.invoke(i)?.let { it(); Spacer(Modifier.width(6.dp)) }
                        Tx(label, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.3f), color = if (on) c.hl else c.mut,
                            weight = if (on) FontWeight.Medium else FontWeight.Normal, maxLines = 1)
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
    }
}

/** Segmented choice (prototype .seg): soft pill track with 3 equal columns, selected = filled pill. */
@Composable
fun Seg(items: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, columns: Int = 3, dim: Set<Int> = emptySet()) {
    val c = Dm.c
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(Dm.s.pillRadius)).background(c.soft)
            .border(1.dp, c.bd, RoundedCornerShape(Dm.s.pillRadius)).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for (i in 0 until maxOf(columns, items.size)) {
            if (i >= items.size) { Spacer(Modifier.weight(1f)); continue }
            val on = i == selected
            Box(
                Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(22.dp))
                    .background(if (on) c.hlb else Color.Transparent).clickable { onSelect(i) }.padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Tx(items[i], Dm.t.s16, color = if (on) c.onHl else if (i in dim) c.mut.copy(alpha = 0.6f) else c.mut,
                    bold = on, maxLines = 1, align = TextAlign.Center)
            }
        }
    }
}

/** Small outlined tag with an icon (prototype .tag): "☆ अश्विनी". */
@Composable
fun Tag(text: String, icon: Ic? = null, modifier: Modifier = Modifier, style: TextStyle = Dm.t.s16, iconSize: Dp = 16.dp, art: String? = null) {
    val c = Dm.c
    val pic = art?.let { img(it) }
    Row(
        modifier.clip(RoundedCornerShape(12.dp)).background(c.card).border(1.dp, c.bd, RoundedCornerShape(12.dp))
            .padding(start = if (pic != null) 4.dp else 10.dp, end = 10.dp, top = 1.dp, bottom = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (pic != null) { androidx.compose.foundation.Image(pic, null, Modifier.size(iconSize + 12.dp)); Spacer(Modifier.width(6.dp)) }
        else if (icon != null) { DmIcon(icon, tint = c.tg, size = iconSize, stroke = 1.6f); Spacer(Modifier.width(8.dp)) }
        Tx(text, style, color = c.tg, maxLines = 1)
    }
}

/** Card title (prototype .ct): centred, bold, 24, --hd. */
@Composable
fun CardTitle(text: String) {
    Tx(text, Dm.t.s20, color = Dm.c.hd, bold = true, align = TextAlign.Center, maxLines = 2,
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 6.dp))
}

/** Small centred muted line (prototype .note). */
@Composable
fun Note(text: String, modifier: Modifier = Modifier) {
    Tx(text, Dm.t.s12, color = Dm.c.mut, align = TextAlign.Center, modifier = modifier.fillMaxWidth().padding(top = 16.dp))
}

/** Section heading outside cards (prototype .h2): bold, left, --hl. */
@Composable
fun H2(text: String, modifier: Modifier = Modifier) {
    Tx(text, Dm.t.s18, color = Dm.c.hl, bold = true, modifier = modifier.padding(start = 4.dp, top = 16.dp, bottom = 8.dp))
}

/** Peach date pill with ‹ › and "आज" (prototype .dn). */
@Composable
fun DateNav(text: String, onPrev: (() -> Unit)?, onNext: (() -> Unit)?, onPick: () -> Unit, onToday: () -> Unit, isToday: Boolean) {
    val c = Dm.c
    Row(Modifier.fillMaxWidth().padding(horizontal = Dm.s.page).padding(top = 10.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        ArrowBtn(Ic.Back, onPrev)
        Spacer(Modifier.width(4.dp))
        Box(
            Modifier.weight(1f).heightIn(min = 54.dp).softShadow(RoundedCornerShape(26.dp), 4.dp)
                .clip(RoundedCornerShape(26.dp)).background(c.peach).clickable(onClick = onPick)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Tx(text, Dm.t.px(18f * 0.94f, 1.25f), color = c.tx, align = TextAlign.Center, maxLines = 2,
                    modifier = Modifier.weight(1f, fill = false))
                Spacer(Modifier.width(8.dp))
                Tx("▾", Dm.t.s14, color = c.hl)
            }
        }
        Spacer(Modifier.width(4.dp))
        ArrowBtn(Ic.Fwd, onNext)
        Spacer(Modifier.width(6.dp))
        Box(
            Modifier.height(38.dp).widthIn(min = 64.dp).clip(RoundedCornerShape(14.dp))
                .background(if (isToday) c.card else c.hlb)
                .border(1.5.dp, c.hl, RoundedCornerShape(14.dp)).clickable(onClick = onToday).padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) { Tx(S.today, Dm.t.px(15f, 1.2f), color = if (isToday) c.hl else c.onHl, bold = true, maxLines = 1) }
    }
}

/** Peach month pill with ‹ › (prototype .mhead). */
@Composable
fun MonthHead(text: String, onPrev: (() -> Unit)?, onNext: (() -> Unit)?, onPick: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    val c = Dm.c
    Row(modifier.fillMaxWidth().padding(horizontal = Dm.s.page), verticalAlignment = Alignment.CenterVertically) {
        ArrowBtn(Ic.Back, onPrev)
        Spacer(Modifier.width(4.dp))
        Box(
            Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(22.dp)).background(c.peach)
                .let { if (onPick != null) it.clickable(onClick = onPick) else it }.padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Tx(rich(text to null, " ▾" to SpanStyle(color = c.hl)), Dm.t.s16, color = c.tx, maxLines = 1)
        }
        Spacer(Modifier.width(4.dp))
        ArrowBtn(Ic.Fwd, onNext)
    }
}

@Composable
private fun ArrowBtn(icon: Ic, onClick: (() -> Unit)?) {
    Box(
        Modifier.size(36.dp).clip(CircleShape).let { if (onClick != null) it.clickable(onClick = onClick) else it },
        contentAlignment = Alignment.Center,
    ) { if (onClick != null) DmIcon(icon, tint = Dm.c.hl) }
}

/**
 * Panchang row (prototype .kv): label right-aligned in a 128dp column (--hl, 16), value (--good, 18), time
 * at right (--hl, 16). Zebra and selected backgrounds come from the caller.
 */
@Composable
fun KvRow(
    label: String,
    bg: Color = Color.Transparent,
    time: String? = null,
    timeColor: Color = Dm.c.hl,
    timeBold: Boolean = false,
    labelBold: Boolean = false,
    labelColor: Color = Dm.c.hl,
    labelWidth: Dp = Dm.s.kvLabel,
    now: Boolean = false,
    art: String? = null,
    value: @Composable RowScope.() -> Unit,
) {
    val c = Dm.c
    Row(
        Modifier.fillMaxWidth().background(bg).heightIn(min = Dm.s.rowMin).padding(start = 4.dp, end = 12.dp, top = 3.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Ami's picture for the row (17 Dec icon set): at the start of the label column, the label stays right-aligned
        val pic = art?.let { img(it) }
        if (pic != null) {
            Row(Modifier.width(labelWidth + 22.dp), verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.foundation.Image(pic, null, Modifier.padding(start = 2.dp, end = 4.dp).size(30.dp))
                Tx(label, Dm.t.s16.copy(lineHeight = Dm.t.size(16) * 1.25f), color = labelColor, bold = labelBold, align = TextAlign.End,
                    modifier = Modifier.weight(1f))
            }
        } else Tx(label, Dm.t.s16.copy(lineHeight = Dm.t.size(16) * 1.25f), color = labelColor, bold = labelBold, align = TextAlign.End,
            modifier = Modifier.width(labelWidth))
        Spacer(Modifier.width(8.dp))
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, content = value)
        if (now) {
            Box(Modifier.clip(RoundedCornerShape(10.dp)).background(c.peach).padding(horizontal = 8.dp, vertical = 2.dp)) {
                Tx(S.now, Dm.t.s14, color = c.hl, bold = true, maxLines = 1)
            }
        } else if (!time.isNullOrEmpty()) {
            Spacer(Modifier.width(8.dp))
            Tx(time, Dm.t.s16, color = timeColor, bold = timeBold, maxLines = 1)
        }
    }
}

/** Value text in a [KvRow]. */
@Composable
fun RowScope.KvValue(text: String, color: Color = Dm.c.good, style: TextStyle = Dm.t.s18, bold: Boolean = false, maxLines: Int = 1, art: String? = null) {
    val pic = art?.let { img(it) }
    if (pic != null) { androidx.compose.foundation.Image(pic, null, Modifier.size(28.dp)); Spacer(Modifier.width(8.dp)) }
    Tx(text, style, color = color, bold = bold, maxLines = maxLines, modifier = Modifier.weight(1f, fill = false))
}

/** Zebra helper: even rows (1-based) soft. */
@Composable
fun zebra(i: Int, selected: Boolean = false): Color = when {
    selected -> Dm.c.nowRow
    i % 2 == 1 -> Dm.c.soft
    else -> Color.Transparent
}

/**
 * Content that switches to the previous/next tab on a sideways swipe. The content follows the finger and
 * slides out and in, and a quick flick counts as well as a long drag (Ami, 15 Dec: swipes felt jerky and
 * often did not register).
 */
@Composable
fun SwipeBox(index: Int, count: Int, onChange: (Int) -> Unit, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val cur by rememberUpdatedState(index)
    val change by rememberUpdatedState(onChange)
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var width by remember { mutableStateOf(1) }
    Box(
        modifier.onSizeChanged { width = it.width.coerceAtLeast(1) }.pointerInput(count) {
            val tracker = VelocityTracker()
            detectHorizontalDragGestures(
                onDragStart = { tracker.resetTracking() },
                onDragEnd = {
                    val v = tracker.calculateVelocity().x
                    val d = offset.value
                    val flick = 900.dp.toPx()
                    val dir = when {
                        (d < -width * 0.22f || (v < -flick && d < 0f)) && cur < count - 1 -> 1
                        (d > width * 0.22f || (v > flick && d > 0f)) && cur > 0 -> -1
                        else -> 0
                    }
                    scope.launch {
                        if (dir == 0) offset.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                        else {
                            offset.animateTo(-dir * width.toFloat(), tween(120))
                            change(cur + dir)
                            offset.snapTo(dir * width * 0.3f)
                            offset.animateTo(0f, tween(200))
                        }
                    }
                },
                onDragCancel = { scope.launch { offset.animateTo(0f) } },
                onHorizontalDrag = { ch, d ->
                    tracker.addPosition(ch.uptimeMillis, ch.position)
                    val edge = (d > 0 && cur == 0) || (d < 0 && cur == count - 1)
                    scope.launch { offset.snapTo(offset.value + if (edge) d * 0.25f else d) }
                },
            )
        }.graphicsLayer {
            translationX = offset.value
            alpha = 1f - (abs(offset.value) / width * 0.8f).coerceIn(0f, 0.6f)
        },
        content = content,
    )
}

/** Scrolling page body with the prototype's side padding. */
@Composable
fun Page(scroll: ScrollState = rememberScrollState(), pad: Dp = Dm.s.page, top: Dp = 0.dp, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(scroll).padding(start = pad, end = pad, top = top, bottom = 24.dp),
        content = content,
    )
}

/** Friendly data error, never a crash. */
@Composable
fun ErrorCard(onRetry: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    val c = Dm.c
    DmCard(modifier.fillMaxWidth(), fill = c.badBg, border = c.bad, padding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DmIcon(Ic.Warn, tint = c.bad)
            Spacer(Modifier.width(10.dp))
            Tx(S.dataError, Dm.t.s18, color = c.bad, bold = true)
        }
        Spacer(Modifier.height(6.dp))
        Tx(S.dataErrorHint, Dm.t.s14, color = c.tx)
        if (onRetry != null) {
            Spacer(Modifier.height(12.dp))
            PillButton(S.retry, onRetry, Modifier.fillMaxWidth(), icon = Ic.Reset, filled = false)
        }
    }
}

/** Image in a box, or a soft placeholder of the same size when the picture is not available. */
@Composable
fun DmImage(name: String, modifier: Modifier, scale: ContentScale = ContentScale.Crop, placeholder: Color = Dm.c.soft) {
    val b = img(name)
    if (b != null) Image(b, null, modifier, contentScale = scale)
    else Box(modifier.background(placeholder))
}

/**
 * Moon phase for a tithi number 1..30 (1..15 shukla incl. purnima, 16..29 krishna, 30 amavasya): the lit
 * part grows from the right in shukla and shrinks to the left in krishna. A drawing of the tithi number from
 * the data, not an astronomical calculation.
 */
@Composable
fun MoonPhase(tithi: Int, size: Dp, modifier: Modifier = Modifier, lit: Color = Color(0xFFFFF1C4), dark: Color = Color(0xFF7D6E5E), ring: Color = Color(0xFFD8B95C)) {
    Box(modifier.size(size).drawBehind {
        val r = this.size.minDimension / 2f
        val cx = this.size.width / 2f; val cy = this.size.height / 2f
        drawCircle(dark, r, Offset(cx, cy))
        // fraction lit 0..1 and side
        val f: Float; val right: Boolean
        if (tithi <= 15) { f = tithi / 15f; right = true } else { f = (30 - tithi) / 15f; right = false }
        if (f > 0f) {
            val p = Path()
            // outer half circle on the lit side
            val rect = androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r)
            p.arcTo(rect, -90f, if (right) 180f else -180f, true)
            // terminator: ellipse with x radius |1-2f| * r
            val k = 1f - 2f * f
            val ex = kotlin.math.abs(k) * r
            val er = androidx.compose.ui.geometry.Rect(cx - ex, cy - r, cx + ex, cy + r)
            val sweepBack = if (right) (if (k > 0) -180f else 180f) else (if (k > 0) 180f else -180f)
            p.arcTo(er, 90f, sweepBack, false)
            p.close()
            drawPath(p, lit)
        }
        drawCircle(ring, r, Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.8.dp.toPx()))
    })
}

/** Little round badge such as "आज" / "2 दिन में". */
@Composable
fun CountBadge(text: String, today: Boolean, modifier: Modifier = Modifier) {
    val c = Dm.c
    // Dark theme: a count reads as a green outline pill, as the prototype's dark home.
    val darkCount = c.dark && !today
    Box(
        modifier.clip(RoundedCornerShape(10.dp)).background(if (today) c.green else if (darkCount) Color(0xFF1E3A24) else c.hlb)
            .let { if (darkCount) it.border(1.dp, Color(0xFF3F8F55), RoundedCornerShape(10.dp)) else it }
            .padding(horizontal = 10.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center,
    ) { Tx(text, Dm.t.px(14.5f, 1.3f), color = if (today) Color.White else if (darkCount) Color(0xFF6CCB7A) else c.onHl, bold = true, maxLines = 1) }
}

@Composable
fun Dot(color: Color, size: Dp = 6.dp, modifier: Modifier = Modifier) = Box(modifier.size(size).clip(CircleShape).background(color))

/** Divider line. */
@Composable
fun Line(color: Color = Dm.c.bd) = Box(Modifier.fillMaxWidth().height(1.dp).background(color))

internal fun Size.half() = Size(width / 2, height / 2)

/**
 * Respectful deity names for display (Ami, 15 Dec): gods take "जी", goddesses "माँ", सूर्य/शनि "देव".
 * Data keeps the bare name for filters and search; only what is shown goes through here.
 */
object Hon {
    private val map = mapOf(
        "शिव" to "शिव जी", "गणेश" to "गणेश जी", "विष्णु" to "विष्णु जी", "हनुमान" to "हनुमान जी", "राम" to "राम जी",
        "कृष्ण" to "कृष्ण जी", "देवी" to "देवी माँ", "दुर्गा" to "दुर्गा माँ", "लक्ष्मी" to "लक्ष्मी माँ",
        "सरस्वती" to "सरस्वती माँ", "सूर्य" to "सूर्य देव", "शनि" to "शनि देव", "साईं" to "साईं बाबा",
    )
    /** "शिव" -> "शिव जी"; any other text unchanged. */
    fun deity(s: String): String = map[s.trim()] ?: s
    /** Each " · " part that is a bare deity name gets its honorific: "वाराणसी · शिव" -> "वाराणसी · शिव जी". */
    fun line(s: String): String = s.split(" · ").joinToString(" · ") { deity(it) }
}
