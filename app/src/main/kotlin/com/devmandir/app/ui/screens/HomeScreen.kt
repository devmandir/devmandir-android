package com.devmandir.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.devmandir.app.ui.theme.LocalDmType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.panchang.CalendarEvent
import com.devmandir.app.panchang.DayPanchang
import com.devmandir.app.panchang.NakshatraPada
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.S
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.Tab
import com.devmandir.app.ui.components.CountBadge
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.DmImage
import com.devmandir.app.ui.components.ErrorCard
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.MoonPhase
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.bold
import com.devmandir.app.ui.components.rich
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm
import java.time.temporal.ChronoUnit

@Composable
fun HomeScreen(app: AppState) {
    val today = app.today()
    val cityId = app.cityId
    val state = app.stateCode
    val day = rememberLoad(app, cityId, today, state) { app.repo.day(cityId, today, state) }
    val events = rememberLoad(app, cityId, today, state) {
        app.repo.events(cityId, today, today.plusDays(60), state).filter { it.period == null }
    }
    // The prototype's home page uses its own, smaller type steps (see DmType.compact).
    val full = Dm.t
    CompositionLocalProvider(LocalDmType provides remember(full) { full.compact() }) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
        val d = day.get()
        if (d == null) {
            Box(Modifier.padding(12.dp)) { ErrorCard(onRetry = { app.reload++ }) }
        } else {
            Hero(app, d)
        }
        Spacer(Modifier.height(10.dp))
        RingtoneStrip(app)
        Spacer(Modifier.height(12.dp))
        TileGrid(app)
        Spacer(Modifier.height(12.dp))
        UpcomingSection(app, events.get())
    }
    }
}

/** The big top card: picture, date, sunrise/sunset, tithi line, nakshatra line, karana pill. */
@Composable
private fun Hero(app: AppState, d: DayPanchang) {
    val c = Dm.c
    val t = Dm.t
    val shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp, bottomEnd = 22.dp, bottomStart = 22.dp)
    val now = app.nowMinutes().let { if (it < d.sunrise) it + 1440 else it }.coerceAtMost(d.nextSunrise - 1)
    val tithi = F.at(d.tithis, now) ?: d.tithis.first()
    val nak = F.at(d.nakshatras, now) ?: d.nakshatras.first()
    val pada = F.at(d.nakshatraPadas, now)
    val karIdx = d.karanas.indexOfFirst { (it.start ?: Int.MIN_VALUE) <= now && now < (it.end ?: Int.MAX_VALUE) }.coerceAtLeast(0)
    val kar = d.karanas.getOrNull(karIdx)
    val next = d.karanas.getOrNull(karIdx + 1)
    val acc = c.heroAccent
    val style = t.s20
    val l2 = t.s20
    val l3 = t.s20
    Box(
        Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp).fillMaxWidth().height(184.dp)
            .softShadow(shape, 6.dp).clip(shape).background(if (c.dark) Color(0xFF2A1A0C) else Color(0xFFF7E3C0))
            .border(1.dp, c.secBd, shape).clickable { app.openPanchang(app.today()) }
    ) {
        DmImage("hbg1.jpg", Modifier.fillMaxSize(), placeholder = Color.Transparent)
        // Overlay as the prototype: a soft light ellipse (light) or a dark ellipse (dark) behind the text.
        Box(Modifier.fillMaxSize().drawBehind {
            val w = size.width; val h = size.height
            val (rxF, ryF, cyF) = if (c.dark) Triple(0.85f, 0.75f, 0.48f) else Triple(0.78f, 0.68f, 0.46f)
            val rx = rxF * w; val ry = ryF * h
            val center = Offset(w / 2f, cyF * h)
            val stops = if (c.dark) arrayOf(0f to Color(16, 8, 3).copy(alpha = .88f), .55f to Color(16, 8, 3).copy(alpha = .78f), 1f to Color(16, 8, 3).copy(alpha = .46f))
            else arrayOf(0f to Color(255, 250, 240).copy(alpha = .36f), .55f to Color(255, 250, 240).copy(alpha = .22f), 1f to Color(255, 250, 240).copy(alpha = 0f))
            withTransform({ scale(1f, ry / rx, center) }) {
                drawRect(Brush.radialGradient(*stops, center = center, radius = rx),
                    topLeft = Offset(center.x - 2 * rx, center.y - 2 * rx), size = androidx.compose.ui.geometry.Size(4 * rx, 4 * rx))
            }
            if (!c.dark) drawRect(Color(150, 80, 10).copy(alpha = .10f))
        })
        Column(Modifier.fillMaxSize().padding(top = 11.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Tx(S.dateLong(d.date), style, color = c.heroText, bold = true, maxLines = 1)
            Tx(rich("${S.sunrise} " to null, F.t(d.sunrise) to bold(acc), "  ·  ${S.sunset} " to null, F.t(d.sunset) to bold(acc)),
                style, color = c.heroText, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                MoonPhase(tithi.index ?: 15, 22.dp, lit = Color(0xFFFFF6DC), dark = Color(0xFF8A7A66), ring = Color(0xFF9A7B3C))
                Spacer(Modifier.width(8.dp))
                Tx("${F.tithiPlain(tithi.name)}, ${F.pakshaPlain(d.pakshaHi)} ${S.pakshaWord}, ${F.masa(d, app.amanta)}",
                    l2, color = acc, bold = true, maxLines = 1)
            }
            val syl = pada?.index?.let { p -> nak.index?.let { NakshatraPada.syllable(it, p) }?.let { s -> "($p $s) " } } ?: ""
            Tx(rich(syl to SpanStyle(color = acc), "${nak.name}, ${d.varaHi}, ${d.vikramSamvat.year} ${S.vikram}" to null),
                l3, color = c.heroText, maxLines = 1, modifier = Modifier.padding(start = 8.dp, end = 8.dp))
            Spacer(Modifier.height(3.dp))
            if (kar != null) KaranaPill(kar.name, next?.name, kar.end?.let { (it - now).coerceAtLeast(0) })
            Spacer(Modifier.weight(1f))
            Dots()
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun KaranaPill(name: String, next: String?, mins: Int?) {
    val c = Dm.c
    val acc = c.heroAccent
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.padding(horizontal = 12.dp).fillMaxWidth().height(33.dp).clip(shape)
            .background(if (c.dark) Color(20, 10, 2).copy(alpha = .28f) else Color.White.copy(alpha = .55f))
            .border(1.5.dp, if (c.dark) Color(227, 199, 122).copy(alpha = .55f) else Color(0xFFB8802E), shape).padding(start = 10.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val parts = mutableListOf<Pair<String, SpanStyle?>>("${S.karana} " to null, name to bold(acc))
        if (next != null) {
            parts += " → $next" to null
            if (mins != null) parts += " · ${S.hoursMins(mins)}" to null
        }
        Tx(rich(*parts.toTypedArray()), Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.2f), color = c.heroText, maxLines = 1, align = TextAlign.Center,
            modifier = Modifier.weight(1f))
        Box(Modifier.size(26.dp).clip(CircleShape).background(if (c.dark) Color.Transparent else Color(0x33A0522D)),
            contentAlignment = Alignment.Center) {
            DmIcon(Ic.Down, tint = if (c.dark) acc else c.heroText, size = 18.dp, stroke = 2.4f)
        }
    }
}

@Composable
private fun Dots() {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(22.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFFFFB400)))
        repeat(2) { Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xCCFFFFFF))) }
    }
}

/**
 * Bhakti ringtone strip. SAMPLE: static titles (S.ringtoneSample) until the ringtone feature exists; a tap
 * opens "जल्द आ रहा है".
 */
@Composable
private fun RingtoneStrip(app: AppState) {
    val c = Dm.c
    Box(
        Modifier.fillMaxWidth().height(34.dp)
            .background(Brush.horizontalGradient(listOf(c.strip1, c.strip2, c.strip3)))
            .clickable { app.soon(S.ringtone) },
    ) {
        Row(
            Modifier.wrapContentWidth(Alignment.Start, unbounded = true).offset(x = (-22).dp).align(Alignment.CenterStart),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            S.ringtoneSample.forEachIndexed { i, title ->
                if (i > 0) {
                    Spacer(Modifier.width(20.dp))
                    DmImage("ico_ringtone.png", Modifier.size(19.dp), placeholder = Color.Transparent)
                    Spacer(Modifier.width(8.dp))
                }
                Tx(title, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.2f), color = Color.White, bold = true, maxLines = 1)
            }
        }
    }
}

private class Tile(val img: String, val label: String)

@Composable
private fun TileGrid(app: AppState) {
    val c = Dm.c
    val tiles = listOf(
        Tile("ico_kundli.png", S.tileKundli), Tile("ico_milan.png", S.tileMilan),
        Tile("ico_kpdf.png", S.tileReports), Tile("ico_rashi.png", S.tileRashifal),
        Tile("ico_ai.png", S.tileAi), Tile("ico_palm.png", S.tilePalm),
        Tile("ico_face.png", S.tileFace), Tile("ico_jaap.png", S.tileJaap),
    )
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier.padding(horizontal = 12.dp).fillMaxWidth().softShadow(shape, 5.dp).clip(shape).background(c.card)
            .border(1.dp, c.secBd, shape).padding(start = 6.dp, end = 6.dp, top = 17.dp, bottom = 4.dp),
    ) {
        for (r in 0 until 2) {
            Row(Modifier.fillMaxWidth()) {
                for (k in 0 until 4) {
                    val tile = tiles[r * 4 + k]
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable {
                            if (tile.label == S.tileAi) app.goTab(Tab.Chat) else app.soon(tile.label)
                        }.padding(bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val bs = RoundedCornerShape(14.dp)
                        Box(
                            Modifier.size(60.dp).softShadow(bs, 3.dp).clip(bs).background(if (c.dark) c.card else Color.White)
                                .border(1.dp, c.tileBd, bs).padding(4.dp),
                            contentAlignment = Alignment.Center,
                        ) { DmImage(tile.img, Modifier.fillMaxSize(), placeholder = c.soft) }
                        Spacer(Modifier.height(10.dp))
                        Tx(tile.label, Dm.t.s14.copy(lineHeight = Dm.t.s14.fontSize * 1.3f), color = c.tx, maxLines = 1, align = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingSection(app: AppState, events: List<CalendarEvent>?) {
    val c = Dm.c
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier.padding(horizontal = 12.dp).fillMaxWidth().softShadow(shape, 5.dp).clip(shape).background(c.card)
            .border(1.dp, c.secBd, shape),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.fillMaxWidth().height(46.dp).background(Brush.verticalGradient(listOf(c.bannerTop, c.bannerBottom))),
        ) {
            Box(
                Modifier.align(Alignment.CenterStart).offset(x = 83.dp, y = (-2).dp).size(26.dp).clip(CircleShape)
                    .background(Color.White.copy(alpha = .16f)).border(1.5.dp, Color(0xFFE3C77A), CircleShape),
                contentAlignment = Alignment.Center,
            ) { Tx("✦", Dm.t.px(12f, 1f, 1f), color = Color(0xFFF6D98A)) }
            Tx(S.upcomingFest, Dm.t.s18, color = Color.White, bold = true, maxLines = 1,
                modifier = Modifier.align(Alignment.Center).offset(y = (-3).dp))
            Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(18.dp).height(1.dp).background(Color(0xAAF3C46A)))
                Tx(" ✦ ", Dm.t.px(8f, 1f), color = Color(0xFFF3C46A))
                Box(Modifier.width(18.dp).height(1.dp).background(Color(0xAAF3C46A)))
            }
        }
        Spacer(Modifier.height(6.dp))
        Tx(S.upcomingFestSub, Dm.t.s12, color = c.mut, maxLines = 1)
        Spacer(Modifier.height(10.dp))
        val list = events?.take(2)
        if (list == null) {
            Box(Modifier.padding(horizontal = 12.dp)) { ErrorCard(onRetry = { app.reload++ }) }
        } else if (list.isEmpty()) {
            Tx(S.noUpcoming, Dm.t.s16, color = c.mut, modifier = Modifier.padding(16.dp))
        } else {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                for (e in list) HomeEventCard(app, e, Modifier.weight(1f))
                if (list.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Row(
            Modifier.padding(top = 10.dp, bottom = 8.dp).clip(RoundedCornerShape(12.dp)).clickable { app.openFestivals() }
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Tx(S.allFestivals, Dm.t.s16, color = c.hl, maxLines = 1)
            Spacer(Modifier.width(6.dp))
            DmIcon(Ic.Fwd, tint = c.hl, size = 18.dp)
        }
    }
}

@Composable
private fun HomeEventCard(app: AppState, e: CalendarEvent, modifier: Modifier) {
    val c = Dm.c
    val n = ChronoUnit.DAYS.between(app.today(), e.date)
    val isToday = n == 0L
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier.height(90.dp).clip(shape)
            .background(if (isToday) Brush.verticalGradient(listOf(c.todayCard1, c.todayCard2)) else Brush.verticalGradient(listOf(c.soft, c.soft)))
            .border(if (isToday) 1.5.dp else 1.dp, if (isToday) c.todayCardBd else c.itemBd, shape)
            .clickable { app.sheet = Sheet.Event(e) }.padding(start = 8.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.offset(y = 10.dp).size(34.dp).clip(CircleShape).background(if (c.dark) Color(0xFF16100A) else Color.White),
            contentAlignment = Alignment.Center,
        ) { DmIcon(Ic.Lamp, tint = c.hl, size = 22.dp) }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Tx(e.nameHi, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.3f), color = c.hl, bold = true, maxLines = 1)
            Tx(S.cardDate(e.date), Dm.t.s14, color = c.tx, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            CountBadge(S.inDays(n), isToday)
        }
    }
}
