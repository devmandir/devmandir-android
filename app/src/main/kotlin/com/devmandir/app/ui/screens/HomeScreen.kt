package com.devmandir.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.components.img
import androidx.compose.foundation.Image
import com.devmandir.app.panchang.CalendarEvent
import com.devmandir.app.panchang.DayPanchang
import com.devmandir.app.panchang.NakshatraPada
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.DevMandirBack
import com.devmandir.app.ui.area.home.showExitDialog
import com.devmandir.app.ui.S
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.area.home.AllLink
import com.devmandir.app.ui.area.home.H
import com.devmandir.app.ui.area.home.HomeLower
import com.devmandir.app.ui.area.home.SecCard
import com.devmandir.app.ui.area.home.bannerNo
import com.devmandir.app.ui.area.home.hourIndex
import com.devmandir.app.ui.components.CountBadge
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.DmImage
import com.devmandir.app.ui.components.ErrorCard
import com.devmandir.app.ui.components.FitTx
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.MoonPhase
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.bold
import com.devmandir.app.ui.components.rich
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm
import com.devmandir.app.ui.theme.LocalDmType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

/** Minutes since midnight, refreshed every 20 s so the hero and the countdowns stay current. */
@Composable
fun rememberNow(app: AppState): Int {
    val v by produceState(app.nowMinutes(), app) { while (true) { delay(20_000); value = app.nowMinutes() } }
    return v
}

@Composable
fun HomeScreen(app: AppState) {
    val today = app.today()
    val cityId = app.cityId
    val state = app.stateCode
    val day = rememberLoad(app, cityId, today, state) { app.repo.day(cityId, today, state) }
    val events = rememberLoad(app, cityId, today, state) {
        app.repo.events(cityId, today, today.plusDays(60), state).filter { it.period == null }
    }
    val nowMin = rememberNow(app)
    // Back on होम with nothing open shows "ऐप से बाहर जाएँ?" (prototype exitDlg) instead of closing at once.
    LaunchedEffect(app) {
        delay(100)
        DevMandirBack.handler = { if (app.back()) true else { showExitDialog(app); true } }
    }
    // Home uses the same type steps as the drawer and the other pages (Ami asked, 15 Dec: the prototype's
    // smaller home steps, DmType.compact, were hard to read).
    run {
        Column(Modifier.fillMaxSize().verticalScroll(app.homeScroll).padding(bottom = 16.dp).testTag("home_scroll")) {
            val d = day.get()
            if (d == null) {
                Box(Modifier.padding(12.dp)) { ErrorCard(onRetry = { app.reload++ }) }
            } else {
                HeroCarousel(app, d, nowMin)
            }
            Spacer(Modifier.height(10.dp))
            RingtoneStrip(app)
            Spacer(Modifier.height(12.dp))
            TileGrid(app)
            Spacer(Modifier.height(12.dp))
            val hour = hourIndex(today, nowMin)
            UpcomingSection(app, events.get(), bannerNo(0, hour))
            HomeLower(app, d, nowMin, hour)
        }
    }
}

private val HERO_H = 184.dp
/** home/slide1.webp / slide2.webp are 1260 x 610 (same shape as the old 840 x 407 pictures). */
private const val HERO_PIC_RATIO = 407f / 840f
/** Preview only: which hero slide shows first. */
var heroStartPage = 0

/** Prototype .hcar: 3 slides (the panchang hero + two pictures), swipe, auto-advance every 9 s, dots. */
@Composable
private fun HeroCarousel(app: AppState, d: DayPanchang, nowMin: Int) {
    val c = Dm.c
    val n = 3
    var page by remember { mutableStateOf(heroStartPage) }
    var open by remember { mutableStateOf(false) }
    var widthPx by remember { mutableStateOf(1) }
    // Ami, 17 Dec: the two picture slides were cut short at the bottom (the panchang slide is taller than they
    // were). Every slide is now at least the pictures' own height at this width, and a picture slide is as
    // tall as the panchang slide, so the picture always reaches the bottom of the card.
    var heroPx by remember { mutableStateOf(0) }
    val dens = LocalDensity.current
    val picH = with(dens) { (widthPx * HERO_PIC_RATIO).toDp() }.coerceAtLeast(HERO_H)
    val slideH = maxOf(picH, with(dens) { heroPx.toDp() })
    val drag = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val pos by animateFloatAsState(page.toFloat(), tween(450), label = "hero")
    LaunchedEffect(page, open) { if (!open && !app.testMode) { delay(9000); page = (page + 1) % n } }
    // Ami, 15 Dec: the same curve on all four corners (the top ones were rounder).
    val shape = RoundedCornerShape(22.dp)
    val limit = with(LocalDensity.current) { 50.dp.toPx() }
    Box(
        Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp).fillMaxWidth().softShadow(shape, 6.dp).clip(shape)
            .background(if (c.dark) Color(0xFF2A1A0C) else Color(0xFFF7E3C0)).border(1.dp, c.secBd, shape)
            .clipToBounds().onSizeChanged { widthPx = it.width.coerceAtLeast(1) }.testTag("home_hero")
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        val dx = drag.value
                        if (dx < -limit) { page = (page + 1) % n; open = false }
                        else if (dx > limit) { page = (page - 1 + n) % n; open = false }
                        scope.launch { drag.snapTo(0f) }
                    },
                    onDragCancel = { scope.launch { drag.snapTo(0f) } },
                    onHorizontalDrag = { _, dx -> scope.launch { drag.snapTo(drag.value + dx) } },
                )
            },
    ) {
        for (i in 0 until n) {
            Box(Modifier.fillMaxWidth().offset { IntOffset(((i - pos) * widthPx + drag.value).roundToInt(), 0) }) {
                when (i) {
                    0 -> Box(Modifier.fillMaxWidth().onSizeChanged { heroPx = it.height }) { Hero(app, d, nowMin, open, picH) { open = !open } }
                    else -> Box(Modifier.fillMaxWidth().height(slideH).testTag("home_slide$i").clickable { app.open("festivals") }) {
                        // Ami's 2 home photos (17 Dec, Home-Natural.zip, 1260 x 610): no words in them, so they are cropped evenly
                        // to the slide's height (a little off each side) and never stretched, which would bend people and bells
                        DmImage(if (i == 1) "home/slide1.webp" else "home/slide2.webp", Modifier.fillMaxSize(), placeholder = c.soft,
                            scale = androidx.compose.ui.layout.ContentScale.Crop)
                    }
                }
            }
        }
        // Each dot keeps the prototype's look (7 dp, 6 dp apart) but has a larger touch area,
        // so a tap near a dot moves the carousel instead of opening the slide behind it.
        Row(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 1.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (i in 0 until n) {
                val on = i == page
                Box(
                    Modifier.width(if (on) 28.dp else 13.dp).height(26.dp).testTag("home_dot$i")
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { page = i; open = false },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier.width(if (on) 22.dp else 7.dp).height(7.dp).clip(RoundedCornerShape(4.dp))
                            .background(if (on) Color(0xFFFFB400) else Color(0xB3FFFFFF))
                    )
                }
            }
        }
    }
}

/** Vedic time: ghati : pal since sunrise (1 ghati = 24 min, 1 pal = 24 s). */
private fun vedic(d: DayPanchang, now: Int): String {
    val el = if (now >= d.sunrise) now - d.sunrise else now + 1440 - d.sunrise
    val pal = (el * 5) / 2
    return "${pal / 60}:${(pal % 60).toString().padStart(2, '0')}"
}

/** The panchang hero: date, vedic time, tithi line, nakshatra line, karana pill (opens the "more" box). */
@Composable
private fun Hero(app: AppState, d: DayPanchang, nowMin: Int, open: Boolean, minH: Dp, onToggle: () -> Unit) {
    val c = Dm.c
    val t = Dm.t
    val now = nowMin.let { if (it < d.sunrise) it + 1440 else it }.coerceAtMost(d.nextSunrise - 1)
    val tithi = F.at(d.tithis, now) ?: d.tithis.first()
    val nak = F.at(d.nakshatras, now) ?: d.nakshatras.first()
    val pada = F.at(d.nakshatraPadas, now)
    val karIdx = d.karanas.indexOfFirst { (it.start ?: Int.MIN_VALUE) <= now && now < (it.end ?: Int.MAX_VALUE) }.coerceAtLeast(0)
    val kar = d.karanas.getOrNull(karIdx)
    val next = d.karanas.getOrNull(karIdx + 1)
    val acc = c.heroAccent
    val style = t.s20
    Box(Modifier.fillMaxWidth().heightIn(min = minH).testTag("home_slide0").clickable { app.openPanchang(app.today()) }) {
        DmImage("hbg1.jpg", Modifier.matchParentSize(), placeholder = Color.Transparent)
        // Overlay as the prototype: a soft light ellipse (light) or a dark ellipse (dark) behind the text.
        Box(Modifier.matchParentSize().drawBehind {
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
        Column(Modifier.fillMaxWidth().padding(top = 11.dp, bottom = 26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            FitTx(S.dateLong(d.date), style, color = c.heroText, bold = true, modifier = Modifier.padding(horizontal = 8.dp))
            FitTx(rich("${H.vedicTime} " to null, vedic(d, nowMin) to bold(acc)), style, color = c.heroText,
                modifier = Modifier.testTag("home_vedic"))
            Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                MoonPhase(tithi.index ?: 15, 22.dp, lit = Color(0xFFFFF6DC), dark = Color(0xFF8A7A66), ring = Color(0xFF9A7B3C))
                Spacer(Modifier.width(8.dp))
                FitTx("${F.tithiPlain(tithi.name)}, ${F.pakshaPlain(d.pakshaHi)} ${S.pakshaWord}, ${F.masa(d, app.amanta)}",
                    style, color = acc, bold = true)
            }
            val syl = pada?.index?.let { p -> nak.index?.let { NakshatraPada.syllable(it, p) }?.let { s -> "($p $s) " } } ?: ""
            FitTx(rich(syl to SpanStyle(color = acc), "${nak.name}, ${d.varaHi}, ${d.vikramSamvat.year} ${S.vikram}" to null),
                style, color = c.heroText, modifier = Modifier.padding(start = 8.dp, end = 8.dp))
            Spacer(Modifier.height(3.dp))
            if (kar != null) KaranaPill(kar.name, next?.name, kar.end?.let { (it - now).coerceAtLeast(0) }, open, onToggle)
            if (open) More(d, now)
        }
    }
}

@Composable
private fun KaranaPill(name: String, next: String?, mins: Int?, open: Boolean, onClick: () -> Unit) {
    val c = Dm.c
    val acc = c.heroAccent
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.padding(horizontal = 12.dp).fillMaxWidth().height(33.dp).clip(shape)
            .background(if (c.dark) Color(20, 10, 2).copy(alpha = .28f) else Color.White.copy(alpha = .55f))
            .border(1.5.dp, if (c.dark) Color(227, 199, 122).copy(alpha = .55f) else Color(0xFFB8802E), shape)
            .testTag("home_karana").clickable(onClick = onClick).padding(start = 10.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val parts = mutableListOf<Pair<String, SpanStyle?>>("${H.karana} " to null, name to bold(acc))
        if (next != null) {
            parts += " → $next" to null
            if (mins != null) parts += " · ${S.hoursMins(mins)}" to null
        }
        FitTx(rich(*parts.toTypedArray()), Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.2f), color = c.heroText, align = TextAlign.Center,
            modifier = Modifier.weight(1f))
        Box(Modifier.size(26.dp).clip(CircleShape).background(if (c.dark) Color.Transparent else Color(0x24A0522D)),
            contentAlignment = Alignment.Center) {
            DmIcon(if (open) Ic.Up else Ic.Down, tint = if (c.dark) Color(0xFFF6D98A) else Color(0xFF6B2208), size = 18.dp, stroke = 2.6f)
        }
    }
}

/** The hero's "more" box: yoga and karana now, lagna, sun and moon (sign, pada syllable, nakshatra) from the data. */
@Composable
private fun More(d: DayPanchang, now: Int) {
    val c = Dm.c
    val acc = c.heroAccent
    val yoga = F.at(d.yogas, now) ?: d.yogas.firstOrNull()
    val kar = F.at(d.karanas, now) ?: d.karanas.firstOrNull()
    val lagna = F.at(d.lagnas, now)
    val moon = F.at(d.moonSigns, now) ?: d.moonSigns.firstOrNull()
    val nak = F.at(d.nakshatras, now) ?: d.nakshatras.first()
    val pada = F.at(d.nakshatraPadas, now)?.index
    val moonSyl = pada?.let { p -> nak.index?.let { NakshatraPada.syllable(it, p) }?.let { "($p $it) " } } ?: ""
    val sunSyl = NakshatraPada.syllable(d.sunNakshatraIndex, d.sunNakshatraPada)?.let { "(${d.sunNakshatraPada} $it) " } ?: ""
    val sunNak = d.sunNakshatraHi.substringBefore(" (").trim()
    val st = Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.9f)
    val b = SpanStyle(color = acc, fontWeight = FontWeight.Bold)
    Column(
        Modifier.padding(start = 12.dp, end = 12.dp, top = 6.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(if (c.dark) Color(20, 10, 2).copy(alpha = .4f) else Color.White.copy(alpha = .55f))
            .padding(8.dp).testTag("home_more"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val l1 = mutableListOf<Pair<String, SpanStyle?>>()
        if (yoga != null) { l1 += "${H.yoga} " to null; l1 += yoga.name to b }
        if (kar != null) { if (l1.isNotEmpty()) l1 += " · " to null; l1 += "${H.karana} " to null; l1 += kar.name to b }
        Tx(rich(*l1.toTypedArray()), st, color = c.heroText, align = TextAlign.Center)
        if (lagna != null) Tx(rich("${H.lagna} " to null, lagna.name to b), st, color = c.heroText, align = TextAlign.Center)
        Tx(rich("${H.surya} " to null, d.sunSignHi to b, " $sunSyl$sunNak" to null), st, color = c.heroText, align = TextAlign.Center)
        if (moon != null) Tx(rich("${H.chandra} " to null, moon.name to b, " $moonSyl${nak.name}" to null), st, color = c.heroText, align = TextAlign.Center)
    }
}

/** Ringtone names (prototype RT, first 14 unique) behind "भक्ति रिंगटोन". */
private val RT_NAMES = listOf("भक्ति रिंगटोन", "गणपति अथर्वशीर्ष", "जय गणेश देवा", "वक्रतुण्ड महाकाय", "मोरया मोरया", "हनुमान चालीसा",
    "आरती कीजै हनुमान", "जय बजरंग बली", "राम दूत अतुलित बल", "ॐ नमः शिवाय", "महामृत्युंजय मंत्र", "ॐ जय शिव ओंकारा",
    "शिव तांडव", "हरे कृष्ण महामंत्र", "ॐ जय जगदीश हरे")

/** Bhakti ringtone strip: a slow marquee of ringtone names (55 s per round, as the prototype); tap opens the ringtone page. */
@Composable
private fun RingtoneStrip(app: AppState) {
    val c = Dm.c
    var trackPx by remember { mutableStateOf(0) }
    var paused by remember { mutableStateOf(false) }
    val shift = remember { Animatable(0f) }
    LaunchedEffect(trackPx, paused) {
        if (trackPx <= 0 || paused || app.testMode) return@LaunchedEffect
        while (true) {
            val left = (1f - shift.value).coerceIn(0f, 1f)
            shift.animateTo(1f, tween((55_000 * left).toInt().coerceAtLeast(1), easing = LinearEasing))
            shift.snapTo(0f)
        }
    }
    Box(
        // Ami, 15 Dec: about 9% lower (34 -> 31 dp), icon 22 -> 20 dp.
        Modifier.fillMaxWidth().height(31.dp).clipToBounds()
            .background(Brush.horizontalGradient(listOf(c.strip1, c.strip2, c.strip3)))
            .testTag("home_ringtone")
            .pointerInput(Unit) {
                detectTapGestures(onPress = { paused = true; tryAwaitRelease(); paused = false }, onTap = { app.open("ringtone") })
            },
    ) {
        Row(
            Modifier.wrapContentWidth(Alignment.Start, unbounded = true).align(Alignment.CenterStart)
                .offset { IntOffset((-22.dp.roundToPx() - shift.value * trackPx).roundToInt(), 0) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (copy in 0 until 2) {
                Row(Modifier.let { if (copy == 0) it.onSizeChanged { s -> trackPx = s.width } else it },
                    verticalAlignment = Alignment.CenterVertically) {
                    RT_NAMES.forEach { title ->
                        Box(Modifier.size(20.dp).clip(CircleShape).background(Color.White).padding(2.dp)) {
                            DmImage("ico_ringtone.png", Modifier.fillMaxSize(), placeholder = Color.Transparent)
                        }
                        Spacer(Modifier.width(8.dp))
                        Tx(title, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.2f), color = Color.White, bold = true, maxLines = 1)
                        Spacer(Modifier.width(18.dp))
                    }
                }
            }
        }
    }
}

private class Tile(val img: String, val label: String, val id: String)

@Composable
private fun TileGrid(app: AppState) {
    val c = Dm.c
    val tiles = listOf(
        Tile("ico_kundli.png", S.tileKundli, "kundli"), Tile("ico_milan.png", S.tileMilan, "milan"),
        Tile("ico_kpdf.png", S.tileReports, "kpdf"), Tile("ico_rashi.png", S.tileRashifal, "rashi"),
        Tile("ico_ai.png", S.tileAi, "aichat"), Tile("ico_palm.png", S.tilePalm, "palm"),
        Tile("ico_face.png", S.tileFace, "face"), Tile("ico_jaap.png", S.tileJaap, "jaap"),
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
                        Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).testTag("home_tile_${tile.id}")
                            .clickable { app.open(tile.id) }.padding(bottom = 8.dp),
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
private fun UpcomingSection(app: AppState, events: List<CalendarEvent>?, colorNo: Int) {
    val c = Dm.c
    SecCard(H.upcoming, colorNo, tag = "home_sec_upcoming") {
        Spacer(Modifier.height(6.dp))
        Tx(H.upcomingSub, Dm.t.s12, color = c.mut, maxLines = 1)
        Spacer(Modifier.height(10.dp))
        val list = events?.take(6)
        if (list == null) {
            Box(Modifier.padding(horizontal = 12.dp)) { ErrorCard(onRetry = { app.reload++ }) }
        } else if (list.isEmpty()) {
            Tx(H.noUpcoming, Dm.t.s16, color = c.mut, modifier = Modifier.padding(16.dp))
        } else {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val w = (maxWidth - 28.dp - 11.dp) / 2
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp)
                        .testTag("home_upcoming_row"),
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    list.forEachIndexed { i, e -> HomeEventCard(app, e, Modifier.width(w), i) }
                }
            }
        }
        AllLink(H.allFest, "home_all_fest") { app.openFestivals() }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun HomeEventCard(app: AppState, e: CalendarEvent, modifier: Modifier, i: Int) {
    val c = Dm.c
    val n = ChronoUnit.DAYS.between(app.today(), e.date)
    val isToday = n == 0L
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier.heightIn(min = 84.dp).clip(shape)
            .background(if (isToday) Brush.verticalGradient(listOf(c.todayCard1, c.todayCard2)) else Brush.verticalGradient(listOf(c.soft, c.soft)))
            .border(if (isToday) 1.5.dp else 1.dp, if (isToday) c.todayCardBd else c.itemBd, shape)
            .testTag("home_event_$i").clickable { app.sheet = Sheet.Event(e) }.padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val art = com.devmandir.app.ui.components.EventArt.of(e)?.let { img(it) }
        // the picture is small and the same size on every card, so the name is read first (Ami, 18 Dec)
        if (art != null) Image(art, null, Modifier.size(34.dp).testTag("home_event_art_$i"))
        else Box(
            Modifier.size(34.dp).clip(CircleShape).background(if (c.dark) Color(0xFF16100A) else Color.White),
            contentAlignment = Alignment.Center,
        ) { DmIcon(Ic.Lamp, tint = c.hl, size = 18.dp) }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            FitTx(e.nameHi, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.3f), color = c.hl, bold = true, minScale = 0.62f)
            Tx(S.cardDate(e.date), Dm.t.s14, color = c.tx, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            CountBadge(S.inDays(n), isToday)
        }
    }
}
