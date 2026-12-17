package com.devmandir.app.ui.area.panchang

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.S
import com.devmandir.app.ui.components.DmCard
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.FitTx
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.theme.Dm

/** Prototype .st chip: outlined, coloured, with icon (शुभ ✓ / अशुभ ⚠ / मध्यम). */
@Composable
fun StChip(kind: Char) {
    val c = Dm.c
    val (text, icon, col) = when (kind) {
        'g' -> Triple(S.good, Ic.Ok, c.good)
        'm' -> Triple(P.madhyam, Ic.Time, Color(0xFFB27A00))
        else -> Triple(S.bad, Ic.Warn, c.bad)
    }
    Row(
        Modifier.clip(RoundedCornerShape(12.dp)).border(1.5.dp, col, RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DmIcon(icon, tint = col, size = 16.dp)
        Spacer(Modifier.width(6.dp))
        Tx(text, Dm.t.s14, color = col, bold = true, maxLines = 1)
    }
}

/** Prototype .nowc inside a card: small caption, big name, time, small line. */
@Composable
fun NowBox(small: String, big: String, time: String?, sub: String?, bigColor: Color = Dm.c.hl, labelOnTop: Boolean = false) {
    val c = Dm.c
    // Ami, 15 Dec: four stacked lines made these cards tall. Name and time share one line.
    // Ami, 15 Dec (later): a label like "आज की भद्रा" goes above its value ("भद्रा नहीं है"), never under it.
    // Cards with a title keep "अभी चल रहा · समाप्ति में …" under the name, as a status line.
    Column(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        if (labelOnTop && small.isNotEmpty()) Tx(small, Dm.t.s14, color = c.mut, maxLines = 1, modifier = Modifier.padding(bottom = 2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            FitTx(big, Dm.t.s20, color = bigColor, bold = true, modifier = Modifier.weight(1f), minScale = 0.8f)
            if (!time.isNullOrEmpty()) {
                Spacer(Modifier.width(10.dp))
                Tx(time, Dm.t.s18, color = c.tx, maxLines = 1)
            }
        }
        val line = listOfNotNull(if (labelOnTop) null else small.ifEmpty { null }, sub?.ifEmpty { null }).joinToString(" · ")
        if (line.isNotEmpty()) Tx(line, Dm.t.s14, color = c.mut, maxLines = 2, modifier = Modifier.padding(top = 2.dp))
    }
}

/** A card holding only a [NowBox] (prototype .card#pnk-now padding 12/14). */
@Composable
fun NowCard(small: String, big: String, time: String?, sub: String?, tag: String, bigColor: Color = Dm.c.hl, title: String? = null) {
    DmCard(Modifier.fillMaxWidth().tag(tag), padding = PaddingValues(start = 14.dp, end = 14.dp, top = if (title != null) 0.dp else 12.dp, bottom = 12.dp)) {
        if (title != null) com.devmandir.app.ui.components.CardTitle(title)
        NowBox(small, big, time, sub, bigColor, labelOnTop = title == null)
    }
}

/** Centred section heading (prototype .h2: bold, 20, --hd). */
@Composable
fun H2c(text: String, top: Dp = 24.dp) {
    Tx(text, Dm.t.s18, color = Dm.c.hd, bold = true, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = top, bottom = 10.dp))
}

/**
 * Prototype kvT row: label (hl, bold when running) | value (val colour, red when bad) | "अभी" chip or tag.
 */
@Composable
fun SlotRow(label: String, value: String, bg: Color, now: Boolean, tag: String?, bad: Boolean, labelWidth: Dp = 132.dp,
            testTag: String? = null, onClick: (() -> Unit)? = null, lead: (@Composable () -> Unit)? = null, art: String? = null) {
    val c = Dm.c
    Row(
        Modifier.fillMaxWidth().let { if (testTag != null) it.tag(testTag) else it }.let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .background(if (now) c.nowRow else bg).heightIn(min = Dm.s.rowMin).padding(start = 4.dp, end = 12.dp, top = 3.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (lead != null) {
            Row(Modifier.width(labelWidth), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(8.dp)); lead(); Spacer(Modifier.width(10.dp))
                Tx(label, Dm.t.s16, color = c.hl, bold = now, maxLines = 1)
            }
        } else {
            Tx(label, Dm.t.s16.copy(lineHeight = Dm.t.size(16) * 1.25f), color = c.hl, bold = now, align = TextAlign.End, modifier = Modifier.width(labelWidth))
        }
        Spacer(Modifier.width(8.dp))
        // Ami's choghadiya / graha picture, small and just before the time (PanArt.rowIcons)
        val pic = if (com.devmandir.app.ui.components.PanArt.rowIcons) art?.let { com.devmandir.app.ui.components.img(it) } else null
        if (pic != null) { androidx.compose.foundation.Image(pic, null, Modifier.size(26.dp)); Spacer(Modifier.width(6.dp)) }
        FitTx(value, Dm.t.s18, color = if (bad) c.bad else c.good, modifier = Modifier.weight(1f))
        if (now) NowChip(S.now)
        else if (!tag.isNullOrEmpty()) {
            Spacer(Modifier.width(8.dp))
            Tx(tag, Dm.t.s16, color = if (bad) c.bad else c.good, bold = !bad, maxLines = 1)
        }
    }
}

/** Small round icon used before lagna names (prototype .lgi). */
@Composable
fun LgIcon(icon: Ic = Ic.Wheel, size: Dp = 30.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(Dm.c.soft), contentAlignment = Alignment.Center) {
        DmIcon(icon, tint = Dm.c.hl, size = size * 0.56f)
    }
}

/** Card with a left colour bar (prototype .pw): bold title (hl, 20), optional chip, time, small line. */
@Composable
fun PwCard(title: String, time: String, small: String?, bar: Color, chip: (@Composable RowScope.() -> Unit)? = null, tag: String? = null) {
    val c = Dm.c
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().let { if (tag != null) it.tag(tag) else it }.clip(shape).background(c.card).border(1.dp, c.bd, shape)
    ) {
        Box(Modifier.width(5.dp).heightIn(min = 72.dp).background(bar))
        Column(Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Tx(title, Dm.t.s20, color = c.hl, bold = true, maxLines = 1, modifier = Modifier.weight(1f))
                chip?.invoke(this)
            }
            Tx(time, Dm.t.s18, color = c.tx, bold = true, modifier = Modifier.padding(top = 4.dp))
            if (!small.isNullOrEmpty()) Tx(small, Dm.t.s14, color = c.tx, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

/** Card with a centred small title and a paragraph (prototype .card.pad .ct2 + .prp). */
@Composable
fun TextCard(title: String, text: String, modifier: Modifier = Modifier, content: (@Composable () -> Unit)? = null) {
    DmCard(modifier.fillMaxWidth().padding(top = 12.dp), padding = PaddingValues(16.dp)) {
        Tx(title, Dm.t.s20, color = Dm.c.hd, bold = true, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
        Tx(text, Dm.t.s16, color = Dm.c.tx)
        content?.invoke()
    }
}

/** Weight shortcut for long values. */
val Medium = FontWeight.Medium
