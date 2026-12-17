package com.devmandir.app.ui.screens

import kotlinx.coroutines.delay
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.Rect
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.relocation.BringIntoViewRequester
import com.devmandir.app.panchang.atSunrise
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import kotlin.math.abs
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.panchang.DayPanchang
import com.devmandir.app.panchang.NakshatraPada
import com.devmandir.app.panchang.NamedSpan
import com.devmandir.app.panchang.Span
import com.devmandir.app.panchang.dayRows
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.PTab
import com.devmandir.app.ui.S
import com.devmandir.app.ui.area.panchang.AskTab
import com.devmandir.app.ui.area.panchang.BhadraTab
import com.devmandir.app.ui.area.panchang.DoghatiBody
import com.devmandir.app.ui.area.panchang.FootBox
import com.devmandir.app.ui.area.panchang.LimbNext
import com.devmandir.app.ui.area.panchang.limbNext
import com.devmandir.app.ui.area.panchang.sunSignNext
import com.devmandir.app.ui.area.panchang.GocharTab
import com.devmandir.app.ui.area.panchang.H2c
import com.devmandir.app.ui.area.panchang.LgIcon
import com.devmandir.app.ui.area.panchang.Medium
import com.devmandir.app.ui.area.panchang.MuhuratTab
import com.devmandir.app.ui.area.panchang.NowCard
import com.devmandir.app.ui.area.panchang.Occ
import com.devmandir.app.ui.area.panchang.P
import com.devmandir.app.ui.area.panchang.P2
import com.devmandir.app.ui.area.panchang.PDateNav
import com.devmandir.app.ui.area.panchang.PGI
import com.devmandir.app.ui.area.panchang.PTabs
import com.devmandir.app.ui.area.panchang.PanchakTab
import com.devmandir.app.ui.area.panchang.SlotRow
import com.devmandir.app.ui.area.panchang.StChip
import com.devmandir.app.ui.area.panchang.openDatePicker
import com.devmandir.app.ui.area.panchang.openInfoSheet
import com.devmandir.app.ui.area.panchang.shortDate
import com.devmandir.app.ui.area.panchang.sun0
import com.devmandir.app.ui.area.panchang.tag
import com.devmandir.app.ui.components.CardTitle
import com.devmandir.app.ui.components.DmCard
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.ErrorCard
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.PanArt
import com.devmandir.app.ui.components.ArtIcon
import com.devmandir.app.ui.components.KvRow
import com.devmandir.app.ui.components.KvValue
import com.devmandir.app.ui.components.MoonPhase
import com.devmandir.app.ui.components.Note
import com.devmandir.app.ui.components.SwipeBox
import com.devmandir.app.ui.components.Tag
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.zebra
import com.devmandir.app.ui.theme.Dm

/**
 * पंचांग tab: the prototype's 12 top tabs; swipe sideways to move between them. Tags: ptab_<i>.
 * Ami, 15 Dec: the page now slides with the finger (a pager), so a swipe is smooth and reliable.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PanchangScreen(app: AppState) {
    val count = S.panchangTabs.size
    val pager = rememberPagerState(initialPage = app.panchangTab.coerceIn(0, count - 1)) { count }
    val jumping = remember { booleanArrayOf(false) }
    // Tab taps, the bottom bar and links set app.panchangTab; the pager follows.
    LaunchedEffect(app.panchangTab) {
        val t = app.panchangTab.coerceIn(0, count - 1)
        if (pager.currentPage != t || pager.currentPageOffsetFraction != 0f) {
            jumping[0] = true
            try {
                if (abs(pager.currentPage - t) == 1 && !app.testMode) pager.animateScrollToPage(t) else pager.scrollToPage(t)
            } finally { jumping[0] = false }
        }
    }
    // A finished swipe picks the tab.
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.collect { p -> if (!jumping[0] && p != app.panchangTab) app.panchangTab = p }
    }
    Column(Modifier.fillMaxSize()) {
        PTabs(S.panchangTabs, app.panchangTab, { app.panchangTab = it }, "ptab")
        HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth(), key = { it }) { page ->
            PanchangPage(app, page)
        }
    }
}

@Composable
private fun PanchangPage(app: AppState, page: Int) {
    when (page) {
        PTab.MONTH -> MonthTab(app)
        PTab.DAILY -> DayPage(app) { d, now -> DailyBody(app, d, now) }
        PTab.HORA -> DayPage(app) { d, now -> SlotCards(S.hora, d.horaDay, d.horaNight, now, quality = false, p = "hora") }
        PTab.CHOGHADIYA -> DayPage(app) { d, now -> SlotCards(S.choghadiya, d.choghadiyaDay, d.choghadiyaNight, now, quality = true, p = "cho") }
        PTab.DOGHATI -> DayPage(app) { d, now -> DoghatiBody(d, now) }
        PTab.RAHU -> DayPage(app) { d, _ -> RahuBody(app, d) }
        PTab.PANCHAK -> PanchakTab(app)
        PTab.BHADRA -> BhadraTab(app)
        PTab.MUHURAT -> MuhuratTab(app)
        PTab.LAGNA -> DayPage(app) { d, now -> LagnaBody(d, now) }
        PTab.GOCHAR -> DayPage(app) { d, _ -> GocharTab(app, d) }
        // Ami, 15 Dec: the question page needs no date bar.
        else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = Dm.s.page, end = Dm.s.page, top = 4.dp, bottom = 24.dp)) { AskTab(app) }
    }
}

/** Opens the "तारीख़ चुनें" sheet for the day tabs. */
fun pickPanchangDate(app: AppState) {
    openDatePicker(app, app.panchangDate, app.panchangDate) { app.panchangDate = it }
}

/** A tab that works on one date: the date pill on top, then [body] with the day's record and "now". */
@Composable
private fun DayPage(app: AppState, body: @Composable ColumnScope.(DayPanchang, Int?) -> Unit) {
    val date = app.panchangDate
    val cityId = app.cityId
    val state = app.stateCode
    val load = rememberLoad(app, cityId, date, state) { app.repo.day(cityId, date, state) }
    val range = rememberLoad(app, cityId, "range") { app.repo.range(cityId) }.get()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PDateNav(
            text = "${S.dateLong(date)}, ${S.weekday(date)}",
            onPrev = if (range == null || date > range.start) ({ app.panchangDate = date.minusDays(1) }) else null,
            onNext = if (range == null || date < range.endInclusive) ({ app.panchangDate = date.plusDays(1) }) else null,
            onPick = { pickPanchangDate(app) },
            onToday = { app.panchangDate = app.today() },
            isToday = date == app.today(),
            p = "pan",
            sizeFor = remember(date.year) { S.monthsHi.flatMap { m -> S.weekdaysHi.map { w -> "28 $m ${date.year}, $w" } } },
        )
        Column(Modifier.fillMaxWidth().padding(start = Dm.s.page, end = Dm.s.page, bottom = 24.dp)) {
            val d = load.get()
            if (d == null) {
                Spacer(Modifier.height(12.dp))
                ErrorCard(onRetry = { app.reload++ })
            } else body(d, nowFor(app, date, d))
        }
    }
}

/** Spans that begin before midnight of the date (as the prototype lists them; each row shows its end). */
// Rows per limb: DayPanchang.dayRows (panchang-data), the prototype rule; no limb shows on two days.

/** The prototype's PGI sheet for one panchang row (label, value, end time). */
fun openPg(app: AppState, d: DayPanchang, label: String, value: String, time: String = "", next: LimbNext? = null) {
    val info = PGI[label]
    val icon = when (label) {
        S.nakshatra, P2.sunNak, P2.moonNak -> Ic.Star
        S.yoga, S.moonSign, S.lagna -> Ic.Wheel
        S.karana, P.dayLen -> Ic.Time
        S.paksha, P.nightLen, S.moonrise, S.moonset -> Ic.Moon
        S.vara, S.sunSign, S.ritu, S.ayana, P.sauraPravishte, S.sunrise, S.sunset -> Ic.Sun
        else -> Ic.Cal
    }
    // Ami's Vedic panchang pictures (17 Dec) for the popup's head; a tithi shows its own moon (Chandra 30 tithi)
    val art = when (label) {
        S.tithi -> d.tithis.firstOrNull { F.tithiPlain(it.name) == value }?.index?.let { moonArt(it) }
        S.paksha -> if (value.contains("शुक्ल")) "panchang_ic/shukla_paksha.webp" else "panchang_ic/krishna_paksha.webp"
        S.nakshatra, P2.sunNak, P2.moonNak -> PanArt.nakshatra(value) ?: "panchang_ic/nakshatra.webp"
        S.yoga -> PanArt.yoga(value) ?: "panchang_ic/yoga.webp"
        S.karana -> PanArt.karana(value) ?: "panchang_ic/karana.webp"
        S.vara -> "panchang_ic/vaar.webp"
        S.sunrise -> "panchang_ic/suryoday.webp"
        S.sunset -> "panchang_ic/suryast.webp"
        S.moonrise -> "panchang_ic/chandroday.webp"
        S.moonset -> "panchang_ic/chandrast.webp"
        S.moonSign, S.sunSign -> "panchang_ic/rashi_chakra.webp"
        S.lagna -> "panchang_ic/lagna.webp"
        S.masaAmanta, S.masaPurnimanta -> PanArt.masa(value) ?: "panchang_ic/chandra_maas.webp"
        S.ritu -> PanArt.ritu(value)
        S.ayana -> PanArt.ayana(value)
        P.sauraPravishte -> "panchang_ic/sankranti.webp"
        else -> null
    }
    // Ami, 15 Dec: the popup says when this one ends, which comes after it, and when it comes again.
    val ends = time.ifEmpty { next?.endsAt ?: "" }
    openInfoSheet(
        app, "pg", icon, title = value.ifEmpty { label }, badge = info?.first ?: label, bad = false,
        weekday = S.weekday(d.date), date = S.dateLong(d.date), time = if (ends.isNotEmpty()) "${P.ends}: $ends" else "",
        desc = info?.second ?: P.genericInfo, extra = next?.after ?: "", occ = next?.occ ?: emptyList(), calDate = d.date,
        art = art,
    )
}

/** A minute of the day inside [n] (for [limbNext]). */
private fun inside(d: DayPanchang, n: NamedSpan): Int = n.end?.let { it - 1 } ?: n.start ?: d.sunrise

@Composable
private fun ColumnScope.DailyBody(app: AppState, d: DayPanchang, now: Int?) {
    val c = Dm.c
    // City card: moon, city, "tithi, paksha पक्ष, masa", square button -> मेरी तिथि
    Spacer(Modifier.height(10.dp))
    val t0 = d.atSunrise(d.tithis)
    DmCard(Modifier.fillMaxWidth().tag("pan_city"), padding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
        onClick = { app.push(com.devmandir.app.ui.Route.CityPicker) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MoonArt(t0.index ?: 15, 56.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Tx("${d.city.nameHi}, ${S.india}", Dm.t.s18, color = c.tx, maxLines = 1)
                Tx("${F.tithiPlain(t0.name)}, ${F.pakshaPlain(d.pakshaHi)} ${S.pakshaWord}, ${F.masa(d, app.amanta)}", Dm.t.s18, color = c.tx, maxLines = 3)
            }
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(c.peach).tag("pan_mytithi").clickable { app.open("mytithi") },
                contentAlignment = Alignment.Center,
            ) { DmIcon(Ic.Mytithi, tint = if (c.dark) c.hl else Color(0xFF1F4A3A), size = 26.dp) }
        }
    }

    // Five limbs: every row opens its explanation sheet
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 6.dp)) {
        var i = 0
        @Composable fun row(label: String, value: String, time: String, next: (() -> LimbNext?)? = null, content: @Composable RowScope.() -> Unit) {
            val k = i++
            Box(Modifier.fillMaxWidth().tag("pan_limb_$k").clickable { openPg(app, d, label, value, time, next?.let { f -> try { f() } catch (e: Exception) { null } }) }) {
                KvRow(label, zebra(k), time = time, value = content)
            }
        }
        for (t in d.dayRows(d.tithis)) row(S.tithi, F.tithiPlain(t.name), F.end(t),
            next = { limbNext(app, d, inside(d, t), { it.tithis }) }) { KvValue(F.tithiPlain(t.name), art = t.index?.let { moonArt(it) }) }
        row(S.paksha, F.pakshaPlain(d.pakshaHi), "", next = {
            limbNext(app, d, d.sunrise, { it.tithis }, key = { (it.index ?: 1) <= 15 },
                label = { if ((it.index ?: 1) <= 15) "शुक्ल पक्ष" else "कृष्ण पक्ष" }, n = 3)
        }) { KvValue(F.pakshaPlain(d.pakshaHi), art = if (d.pakshaHi.contains("शुक्ल")) "panchang_ic/shukla_paksha.webp" else "panchang_ic/krishna_paksha.webp") }
        for (n in d.dayRows(d.nakshatras)) row(S.nakshatra, n.name, F.end(n), next = { limbNext(app, d, inside(d, n), { it.nakshatras }) }) { Tag(n.name, Ic.Star, art = PanArt.nakshatra(n.name)) }
        for (y in d.dayRows(d.yogas)) row(S.yoga, y.name, F.end(y), next = { limbNext(app, d, inside(d, y), { it.yogas }) }) { KvValue(y.name, art = PanArt.yoga(y.name)) }
        for (k in d.dayRows(d.karanas)) row(S.karana, k.name, F.end(k), next = { limbNext(app, d, inside(d, k), { it.karanas }, maxDays = 20) }) { KvValue(k.name, art = PanArt.karana(k.name)) }
        row(S.vara, d.varaHi, "") { KvValue(d.varaHi) }
    }

    // Month, signs, season, samvat (selected: the chosen masa system and विक्रम संवत)
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 6.dp)) {
        var i = 0
        val adh = if (d.adhika) "${S.adhik} " else ""
        @Composable fun row(label: String, value: String, sel: Boolean = false, time: String = "", tagIcon: Ic? = null, art: String? = null, next: (() -> LimbNext?)? = null) {
            val k = i++
            Box(Modifier.fillMaxWidth().tag("pan_month_$k").clickable { openPg(app, d, label, value, time, next?.let { f -> try { f() } catch (e: Exception) { null } }) }) {
                // the chosen माह system and विक्रम संवत: bold label only, no band (Ami, 17 Dec: the band is for the current hora etc.)
                KvRow(label, zebra(k), labelBold = sel, time = time) {
                    if (tagIcon != null) Tag(value, tagIcon) else KvValue(value, art = art)
                }
            }
        }
        row(S.masaAmanta, adh + d.masaAmantaHi, sel = app.amanta, art = PanArt.masa(adh + d.masaAmantaHi))
        row(S.masaPurnimanta, adh + d.masaPurnimantaHi, sel = !app.amanta, art = PanArt.masa(adh + d.masaPurnimantaHi))
        val ms = d.dayRows(d.moonSigns)
        for (m in ms) row(S.moonSign, m.name, time = if (ms.size > 1) F.end(m) else "", tagIcon = Ic.Wheel,
            next = { limbNext(app, d, inside(d, m), { it.moonSigns }, label = { "${it.name} राशि" }) })
        row(S.sunSign, d.sunSignHi, tagIcon = Ic.Wheel, next = { sunSignNext(app, d) })
        row(S.ritu, d.rituHi, art = PanArt.ritu(d.rituHi))
        row(S.ayana, d.ayanaHi, art = PanArt.ayana(d.ayanaHi))
        row(S.samvatsara, d.vikramSamvat.nameHi)
        row(P.samvatSouth, d.shakaSamvat.nameHi)
        row(S.vikramSamvat, P.vikramVal(d.vikramSamvat.year), sel = true)
        row(S.gujaratiSamvat, P.vikramVal(d.gujaratiSamvat.year))
        row(S.shakaSamvat, P.shakaVal(d.shakaSamvat.year))
        // Kali year = Vikram year + 3044 (fixed epoch difference).
        row(P.kaliSamvat, P.kaliVal(d.vikramSamvat.year + 3044))
    }

    // सौर प्रविष्टे: day count of the sun in its sign (from the data's daily sun sign) and the solar month
    val saura = rememberLoad(app, app.cityId, d.date, "saura") {
        var k = 1
        while (k < 33) {
            val prev = try { app.repo.day(app.cityId, d.date.minusDays(k.toLong()), null) } catch (e: Exception) { null } ?: break
            if (prev.sunSignHi != d.sunSignHi) break
            k++
        }
        k
    }.get()
    val signIdx = P.rashis.indexOf(d.sunSignHi)
    if (saura != null && saura < 33 && signIdx >= 0) {
        Spacer(Modifier.height(14.dp))
        DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 6.dp)) {
            val v = "$saura, ${P.solarMonthOfSign[signIdx]}"
            Box(Modifier.fillMaxWidth().tag("pan_saura").clickable { openPg(app, d, P.sauraPravishte, v) }) {
                KvRow(P.sauraPravishte, Color.Transparent, time = "#") { KvValue(v) }
            }
        }
    }

    // आज के मुहूर्त
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
        CardTitle(if (d.date == app.today()) S.todayMuhurat else S.muhurat)
        var i = 0
        @Composable fun mrow(label: String, value: String, good: Boolean, isNow: Boolean = false) {
            KvRow(label, if (isNow) c.nowRow else zebra(i++), time = if (good) S.good else S.bad,
                timeColor = if (good) c.good else c.bad, timeBold = good, art = PanArt.samay(label)) {
                KvValue(value, color = if (good) c.good else c.bad, style = Dm.t.s16, maxLines = 3)
            }
        }
        @Composable fun srow(label: String, spans: List<Span>, good: Boolean) =
            mrow(label, F.spans(spans), good, now != null && spans.any { now >= it.start && now < it.end })
        srow(S.brahma, listOf(d.brahmaMuhurta), true)
        srow(S.pratahSandhya, listOf(d.pratahSandhya), true)
        srow(S.abhijit, listOfNotNull(d.abhijit), true)
        srow(S.vijaya, listOf(d.vijaya), true)
        srow(S.godhuli, listOf(d.godhuli), true)
        srow(S.sayahnaSandhya, listOf(d.sayahnaSandhya), true)
        srow(S.nishita, listOf(d.nishita), true)
        if (d.amritKalam.isNotEmpty()) srow(S.amritKalam, d.amritKalam, true)
        for (y in d.specialYogas) {
            val s = if (y.start != null && y.end != null) listOf(Span(y.start!!, y.end!!)) else emptyList()
            mrow(y.name, if (s.isEmpty()) F.nspan(y).ifEmpty { P.fullDay } else F.spans(s), true)
        }
        srow(S.rahuKaal, listOf(d.rahuKaal), false)
        srow(S.yamaganda, listOf(d.yamaganda), false)
        srow(S.gulika, listOf(d.gulika), false)
        // दिशा शूल by the weekday (Ami, 15 Dec): one line here, the meaning and the remedy in its popup.
        val ds = P.dishaShool[d.date.dayOfWeek.value % 7]
        Box(Modifier.fillMaxWidth().tag("pan_disha").clickable { openDisha(app, d) }) {
            KvRow(S.dishaShool, zebra(i++), time = S.bad, timeColor = c.bad, art = PanArt.samay(S.dishaShool)) {
                KvValue(ds.first, color = c.bad, style = Dm.t.s16)
            }
        }
        if (d.durMuhurtam.isNotEmpty()) srow(S.durMuhurtam, d.durMuhurtam, false)
        if (d.varjyam.isNotEmpty()) srow(S.varjyam, d.varjyam, false)
        if (d.bhadra.isNotEmpty()) srow(S.bhadra, d.bhadra, false)
        for (p in d.periods) {
            val sp = p.period ?: continue
            mrow(F.kind(p.kind), "${F.at(p.date, sp.start)} – ${F.at(p.date, sp.end)}", false)
        }
    }

    // Sun and moon of the city: two columns, every cell opens its sheet
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 8.dp)) {
        CardTitle("${d.city.nameHi}, ${S.india}")
        val cells = listOf(
            S.sunrise to F.t(d.sunrise), S.sunset to F.t(d.sunset),
            // दिन / रात की अवधि: the difference of the two data times (plain subtraction).
            P.dayLen to hm(d.sunset - d.sunrise), P.nightLen to hm(d.nextSunrise - d.sunset),
            S.moonrise to F.t(d.moonrise), S.moonset to F.t(d.moonset),
        )
        for (r in 0 until 3) {
            Row(Modifier.fillMaxWidth().background(if (r == 1) c.soft else Color.Transparent)) {
                for (k in 0..1) {
                    val (l, v) = cells[r * 2 + k]
                    Row(
                        Modifier.weight(1f).tag("pan_sun_${r * 2 + k}").clickable { openPg(app, d, l, v) }.padding(horizontal = 6.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Tx(l, Dm.t.s16, color = c.hl, maxLines = 1)
                        Spacer(Modifier.width(8.dp))
                        Tx(v, Dm.t.s18, color = c.good, maxLines = 1)
                    }
                }
            }
        }
    }

    // सूर्योदय: lagna with its degree, then sun and moon nakshatra
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth()) {
        CardTitle(S.sunrise)
        val lg = d.lagnas.firstOrNull()
        if (lg != null) {
            val deg = d.lagnaAtSunriseDeg100 / 100.0
            val abs = (lg.index ?: 0) * 30 + deg
            val degTxt = "${dm(deg)} , ${dm(abs)}"
            Row(
                Modifier.fillMaxWidth().tag("pan_lagna").clickable { openPg(app, d, S.lagna, lg.name, degTxt) }
                    .heightIn(min = Dm.s.rowMin).padding(start = 4.dp, end = 12.dp, top = 3.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Tx(S.lagna, Dm.t.s16, color = c.hl, align = TextAlign.End, modifier = Modifier.width(Dm.s.kvLabel))
                Spacer(Modifier.width(8.dp))
                com.devmandir.app.ui.area.panchang.Flow(Modifier.weight(1f), gap = 6.dp) {
                    Tag(lg.name, Ic.Wheel)
                    Tx(degTxt, Dm.t.s18, color = c.good, maxLines = 1)
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(c.soft)) {
            val sunNak = d.sunNakshatraHi.substringBefore(" (")
            val moonNak = d.atSunrise(d.nakshatras).name
            for ((l, v) in listOf(P2.sunNak to sunNak, P2.moonNak to moonNak)) {
                Row(
                    Modifier.weight(1f).tag(if (l == P2.sunNak) "pan_sunnak" else "pan_moonnak").clickable { openPg(app, d, l, v) }.padding(horizontal = 4.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
                ) {
                    Tx(l, Dm.t.s16, color = c.hl, weight = Medium, maxLines = 1)
                    Spacer(Modifier.width(6.dp))
                    Tag(v, Ic.Star, style = Dm.t.s14, iconSize = 14.dp, art = PanArt.nakshatra(v))
                }
            }
        }
    }

    // पद, चरण
    val padas = d.dayRows(d.nakshatraPadas)
    if (padas.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
            CardTitle(S.padaCharan)
            padas.forEachIndexed { i, p ->
                val nak = d.nakshatras.firstOrNull { it.name == p.name }
                val syl = p.index?.let { pi -> nak?.index?.let { NakshatraPada.syllable(it, pi) } }
                KvRow("${p.index ?: ""} ${syl ?: ""}".trim(), zebra(i), time = F.end(p)) { Tag(p.name, Ic.Star, art = PanArt.nakshatra(p.name)) }
            }
        }
    }

    // आज का चंद्रबल: signs counted from each birth sign to the moon's sign; 1,3,6,7,10,11 are good.
    val moonR = d.atSunrise(d.moonSigns).index
    val nakI = d.atSunrise(d.nakshatras).index
    if (moonR != null && nakI != null) {
        Spacer(Modifier.height(14.dp))
        DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
            CardTitle(P.chandrabal)
            val good = setOf(1, 3, 6, 7, 10, 11)
            val (gd, bd) = P.rashis.indices.partition { i -> ((moonR - i + 12) % 12 + 1) in good }
            WrapRow(0, P.chandrama, "${P.rashis[moonR]} ${P.rashiWord}, ${P.nakshatras[nakI]}", false)
            WrapRow(1, S.good, gd.joinToString(", ") { P.rashis[it] }, false)
            WrapRow(2, S.bad, bd.joinToString(", ") { P.rashis[it] }, true)
        }
        // आज का ताराबल: the tara of each birth nakshatra counted to today's nakshatra.
        Spacer(Modifier.height(14.dp))
        DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
            CardTitle(P.tarabal)
            val g = mutableListOf<String>(); val m = mutableListOf<String>(); val b = mutableListOf<String>()
            TARA.forEachIndexed { i, q ->
                for (k in listOf(0, 9, 18)) {
                    val nk = P.nakshatras[((nakI - i - k) % 27 + 27) % 27]
                    when (q) { 'g' -> g += nk; 'm' -> m += nk; else -> b += nk }
                }
            }
            WrapRow(0, S.good, g.joinToString(", "), false)
            WrapRow(1, P.madhyam, m.joinToString(", "), false)
            WrapRow(2, S.bad, b.joinToString(", "), true)
            Tx(P.tarabalHint, Dm.t.s14, color = c.mut, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
        }
    }

    // Events of this date
    if (d.events.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (e in d.events) EvCard(app, e)
        }
    }

    FootBox(P.foot)
}

/** Tara of positions 1..9: जन्म (m), संपत, विपत, क्षेम, प्रत्यरि, साधक, वध, मैत्र, अति मैत्र (prototype TARA). */
private val TARA = listOf('m', 'g', 'b', 'g', 'b', 'g', 'b', 'g', 'g')

/** "10:16" style length from minutes. */
private fun hm(m: Int) = "%02d:%02d".format(m / 60, m % 60)

/** Degrees as d°mm′. */
private fun dm(x: Double): String {
    val d = x.toInt()
    val m = ((x - d) * 60).toInt()
    return "$d°%02d′".format(m)
}

/** kv row whose value wraps (prototype .v.wrap): label | long value (16), red when [bad]. */
@Composable
private fun WrapRow(i: Int, label: String, value: String, bad: Boolean) {
    KvRow(label, zebra(i)) {
        Tx(value, Dm.t.s16.copy(lineHeight = Dm.t.size(16) * 1.5f), color = if (bad) Dm.c.bad else Dm.c.good, modifier = Modifier.weight(1f))
    }
}

/**
 * Ami, 15 Dec: when the hora / choghadiya page opens (17 Dec: also लग्न and दोघटी), scroll the running slot into view, with some rows
 * above and below it, so the reader does not have to look for it. Once per page (key [key]).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ScrollHere(key: String, content: @Composable () -> Unit) {
    val req = remember { BringIntoViewRequester() }
    val density = LocalDensity.current
    var h by remember { mutableIntStateOf(0) }
    Box(Modifier.fillMaxWidth().bringIntoViewRequester(req).onSizeChanged { h = it.height }) { content() }
    LaunchedEffect(key) {
        delay(250)
        val pad = with(density) { 220.dp.toPx() }
        try { req.bringIntoView(Rect(0f, -pad, 1f, h + pad)) } catch (_: Exception) {}
    }
}

/** Choghadiya / hora: day and night cards; the running slot is marked when the date is today. */
@Composable
private fun ColumnScope.SlotCards(title: String, dayList: List<NamedSpan>, nightList: List<NamedSpan>, now: Int?, quality: Boolean, p: String) {
    for ((pi, pair) in listOf(S.day to dayList, S.night to nightList).withIndex()) {
        val (part, list) = pair
        Spacer(Modifier.height(14.dp))
        DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
            CardTitle("$title, $part")
            val cur = list.slotAt(now, { it.start }, { it.end })
            list.forEachIndexed { i, s ->
                val bad = quality && s.good == false
                val tg = if (!quality) null else when (s.good) { true -> S.good; false -> S.bad; else -> null }
                // Ami's choghadiya / graha pictures (17 Dec icon set) before each slot's name
                val art = if (quality) PanArt.choghadiya(s.name) else PanArt.graha(s.name)
                val lead: (@Composable () -> Unit)? = art?.let { a -> { ArtIcon(a, 34.dp) } }
                val lw = if (quality) 136.dp else 132.dp
                if (i == cur) ScrollHere(p) {
                    SlotRow(s.name, F.nspan(s), zebra(i), now = true, tag = tg, bad = bad, labelWidth = lw, testTag = "${p}_${pi}_$i", lead = lead)
                } else SlotRow(s.name, F.nspan(s), zebra(i), now = false, tag = tg, bad = bad, labelWidth = lw, testTag = "${p}_${pi}_$i", lead = lead)
            }
        }
    }
}

@Composable
private fun ColumnScope.LagnaBody(d: DayPanchang, now: Int?) {
    val cur = d.lagnas.slotAt(now, { it.start }, { it.end })
    Spacer(Modifier.height(14.dp))
    val l = d.lagnas.getOrNull(cur) ?: d.lagnas.firstOrNull()
    if (l != null) {
        NowCard(P2.runningNow, "${l.name} ${S.lagna}", F.nspan(l),
            if (cur >= 0 && now != null && l.end != null) P2.endsIn(l.end!! - now) else null, "lag_now", title = S.currentLagna)
    }
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
        CardTitle(S.lagnaTable)
        d.lagnas.forEachIndexed { i, x ->
            val row = @Composable {
                SlotRow(x.name, F.nspan(x), zebra(i), now = i == cur, tag = null, bad = false, labelWidth = 132.dp, testTag = "lag_$i",
                    lead = { LgIcon() })
            }
            if (i == cur) ScrollHere("lag") { row() } else row()
        }
    }
    FootBox(listOf(P.lagnaFoot))
}

@Composable
private fun ColumnScope.RahuBody(app: AppState, d: DayPanchang) {
    val c = Dm.c
    H2c(if (d.date == app.today()) S.rahuToday else P.rahuKaal, top = 16.dp)
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(6.dp)) {
        listOf(P.rahuKaal to d.rahuKaal, S.yamaganda to d.yamaganda, S.gulika to d.gulika).forEachIndexed { i, (l, s) ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(zebra(i)).heightIn(min = 52.dp).padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Tx(l, Dm.t.s16, color = c.hl, bold = true, align = TextAlign.End, modifier = Modifier.width(84.dp))
                Spacer(Modifier.width(8.dp))
                Tx(F.span(s), Dm.t.s16, color = c.good, maxLines = 1, modifier = Modifier.weight(1f))
                StChip('b')
            }
        }
    }
    // साप्ताहिक: Monday..Sunday of the week holding the date, each from the data.
    val cityId = app.cityId
    val monday = d.date.minusDays((d.date.dayOfWeek.value - 1).toLong())
    val week = rememberLoad(app, cityId, monday, "rkweek") {
        (0L until 7L).map { k -> try { app.repo.day(cityId, monday.plusDays(k), null) } catch (e: Exception) { null } }
    }.get().orEmpty()
    H2c(P.rahuWeek)
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(6.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
            Tx(P2.daily, Dm.t.s16, color = c.mut, bold = true, align = TextAlign.End, modifier = Modifier.width(92.dp))
            Spacer(Modifier.width(6.dp))
            Tx(P2.startT, Dm.t.s16, color = c.mut, bold = true, modifier = Modifier.weight(1f))
            Tx(P2.endT, Dm.t.s16, color = c.mut, bold = true, modifier = Modifier.weight(1f))
        }
        week.forEachIndexed { i, w ->
            val date = monday.plusDays(i.toLong())
            val cur = date == d.date
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if (cur) c.nowRow else zebra(i)).tag("rk_week_$i")
                    .heightIn(min = 44.dp).padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Tx(P.weekdaysFull[sun0(date)].removeSuffix("वार"), Dm.t.s18, color = c.hl, bold = true, align = TextAlign.End, modifier = Modifier.width(92.dp))
                Spacer(Modifier.width(6.dp))
                Tx(F.t(w?.rahuKaal?.start), Dm.t.s18, color = c.good, modifier = Modifier.weight(1f))
                Tx(F.t(w?.rahuKaal?.end), Dm.t.s18, color = c.good, modifier = Modifier.weight(1f))
            }
        }
    }
    Note(P.rahuNote(F.t(d.sunrise), F.t(d.sunset)))
}

/** A tab whose content is not built yet. */
@Composable
fun SoonPane(title: String, line: String) {
    val c = Dm.c
    Column(Modifier.fillMaxSize().padding(horizontal = Dm.s.page)) {
        Spacer(Modifier.height(16.dp))
        DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 20.dp, vertical = 28.dp)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)).background(c.peach), contentAlignment = Alignment.Center) {
                    DmIcon(Ic.Time, tint = c.hl, size = 32.dp)
                }
                Spacer(Modifier.height(14.dp))
                Tx(title, Dm.t.s20, color = c.hd, bold = true, align = TextAlign.Center)
                Spacer(Modifier.height(4.dp))
                Tx(S.comingSoon, Dm.t.s18, color = c.hl, bold = true, align = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Tx(line, Dm.t.s16, color = c.mut, align = TextAlign.Center)
            }
        }
    }
}

/** दिशा शूल popup: the direction to avoid today, what it means and the traditional remedy. */
fun openDisha(app: AppState, d: DayPanchang) {
    val ds = P.dishaShool[d.date.dayOfWeek.value % 7]
    openInfoSheet(app, "disha", Ic.Route, title = "${S.dishaShool}: ${ds.first}", badge = S.dishaShool, bad = true,
        weekday = S.weekday(d.date), date = S.dateLong(d.date), time = "",
        desc = P.dishaShoolText(ds.first), extra = P.dishaShoolRemedy(ds.second), calDate = d.date,
        art = "panchang_ic/disha_shool.webp")
}

/** Ami's moon picture for tithi 1..30 (1 = शुक्ल प्रतिपदा, 15 = पूर्णिमा, 30 = अमावस्या). */
fun moonArt(tithi: Int): String = "moon/tithi_%02d.webp".format(tithi.coerceIn(1, 30))

/** The moon for a tithi as Ami's picture, with the drawn moon as the fallback. */
@Composable
fun MoonArt(tithi: Int, size: androidx.compose.ui.unit.Dp) {
    val pic = com.devmandir.app.ui.components.img(moonArt(tithi))
    if (pic != null) androidx.compose.foundation.Image(pic, null, Modifier.size(size).tag("moon_art"))
    else MoonPhase(tithi, size)
}
