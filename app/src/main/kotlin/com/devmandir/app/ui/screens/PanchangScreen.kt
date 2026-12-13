package com.devmandir.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.panchang.CalendarEvent
import com.devmandir.app.panchang.DayPanchang
import com.devmandir.app.panchang.EventKind
import com.devmandir.app.panchang.NakshatraPada
import com.devmandir.app.panchang.NamedSpan
import com.devmandir.app.panchang.Span
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.PTab
import com.devmandir.app.ui.S
import com.devmandir.app.ui.components.CardTitle
import com.devmandir.app.ui.components.DateNav
import com.devmandir.app.ui.components.DmCard
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.ErrorCard
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.KvRow
import com.devmandir.app.ui.components.KvValue
import com.devmandir.app.ui.components.MonthHead
import com.devmandir.app.ui.components.MoonPhase
import com.devmandir.app.ui.components.Note
import com.devmandir.app.ui.components.SwipeBox
import com.devmandir.app.ui.components.TabStrip
import com.devmandir.app.ui.components.Tag
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.components.zebra
import com.devmandir.app.ui.theme.Dm
import java.time.LocalDate

/** पंचांग tab: the prototype's 12 top tabs; swipe sideways to move between them. */
@Composable
fun PanchangScreen(app: AppState) {
    Column(Modifier.fillMaxSize()) {
        TabStrip(S.panchangTabs, app.panchangTab, { app.panchangTab = it })
        SwipeBox(app.panchangTab, S.panchangTabs.size, { app.panchangTab = it }, Modifier.weight(1f).fillMaxWidth()) {
            when (app.panchangTab) {
                PTab.MONTH -> MonthTab(app)
                PTab.DAILY -> DayPage(app) { d, now -> DailyBody(app, d, now) }
                PTab.HORA -> DayPage(app) { d, now -> SlotCards(S.hora, d.horaDay, d.horaNight, now, quality = false) }
                PTab.CHOGHADIYA -> DayPage(app) { d, now -> SlotCards(S.choghadiya, d.choghadiyaDay, d.choghadiyaNight, now, quality = true) }
                PTab.RAHU -> DayPage(app) { d, _ -> RahuBody(app, d) }
                PTab.PANCHAK -> PanchakTab(app)
                PTab.BHADRA -> BhadraTab(app)
                PTab.LAGNA -> DayPage(app) { d, now -> LagnaBody(d, now) }
                PTab.DOGHATI -> SoonPane(S.panchangTabs[PTab.DOGHATI], S.doghatiSoon)
                PTab.MUHURAT -> SoonPane(S.panchangTabs[PTab.MUHURAT], S.muhuratSoon)
                PTab.GOCHAR -> SoonPane(S.panchangTabs[PTab.GOCHAR], S.gocharSoon)
                else -> SoonPane(S.panchangTabs[PTab.ASK], S.askSoon)
            }
        }
    }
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
        DateNav(
            text = "${S.dateLong(date)},\n${S.weekday(date)}",
            onPrev = if (range == null || date > range.start) ({ app.panchangDate = date.minusDays(1) }) else null,
            onNext = if (range == null || date < range.endInclusive) ({ app.panchangDate = date.plusDays(1) }) else null,
            onPick = { app.openMonth(date) },
            onToday = { app.panchangDate = app.today() },
            isToday = date == app.today(),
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
@Suppress("UNUSED_PARAMETER")
private fun List<NamedSpan>.inDay(d: DayPanchang) = filter { it.start == null || it.start!! < 1440 }

@Composable
private fun ColumnScope.DailyBody(app: AppState, d: DayPanchang, now: Int?) {
    val c = Dm.c
    // City card
    Spacer(Modifier.height(10.dp))
    val t0 = d.tithis.first()
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
        onClick = { app.push(com.devmandir.app.ui.Route.CityPicker) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MoonPhase(t0.index ?: 15, 56.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Tx("${d.city.nameHi}, ${S.india}", Dm.t.s18, color = c.tx, maxLines = 1)
                Tx("${F.tithiPlain(t0.name)}, ${F.pakshaPlain(d.pakshaHi)} ${S.pakshaWord}, ${F.masa(d, app.amanta)}", Dm.t.s18, color = c.tx, maxLines = 3)
            }
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(c.peach).clickable { app.soon(S.dMytithi) },
                contentAlignment = Alignment.Center,
            ) { DmIcon(Ic.Mytithi, tint = if (c.dark) c.hl else Color(0xFF1F4A3A), size = 26.dp) }
        }
    }

    // Five limbs
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 6.dp)) {
        var i = 0
        for (t in d.tithis.inDay(d)) KvRow(S.tithi, zebra(i++), time = F.end(t)) { KvValue(F.tithiPlain(t.name)) }
        KvRow(S.paksha, zebra(i++)) { KvValue(F.pakshaPlain(d.pakshaHi)) }
        for (n in d.nakshatras.inDay(d)) KvRow(S.nakshatra, zebra(i++), time = F.end(n)) { Tag(n.name, Ic.Star) }
        for (y in d.yogas.inDay(d)) KvRow(S.yoga, zebra(i++), time = F.end(y)) { KvValue(y.name) }
        for (k in d.karanas.inDay(d)) KvRow(S.karana, zebra(i++), time = F.end(k)) { KvValue(k.name) }
        KvRow(S.vara, zebra(i++)) { KvValue(d.varaHi) }
    }

    // Month, signs, season, samvat
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 6.dp)) {
        var i = 0
        val adh = if (d.adhika) "${S.adhik} " else ""
        KvRow(S.masaAmanta, zebra(i++, app.amanta), labelBold = app.amanta) { KvValue(adh + d.masaAmantaHi) }
        KvRow(S.masaPurnimanta, zebra(i++, !app.amanta), labelBold = !app.amanta) { KvValue(adh + d.masaPurnimantaHi) }
        for (m in d.moonSigns.inDay(d)) KvRow(S.moonSign, zebra(i++), time = F.end(m)) { Tag(m.name, Ic.Wheel) }
        KvRow(S.sunSign, zebra(i++)) { Tag(d.sunSignHi, Ic.Wheel) }
        KvRow(S.ritu, zebra(i++)) { KvValue(d.rituHi) }
        KvRow(S.ayana, zebra(i++)) { KvValue(d.ayanaHi) }
        KvRow(S.samvatsara, zebra(i++)) { KvValue(d.vikramSamvat.nameHi) }
        KvRow(S.vikramSamvat, zebra(i++, true), labelBold = true) { KvValue(S.samvat(d.vikramSamvat.year, d.vikramSamvat.nameHi)) }
        KvRow(S.gujaratiSamvat, zebra(i++)) { KvValue(S.samvat(d.gujaratiSamvat.year, d.gujaratiSamvat.nameHi)) }
        KvRow(S.shakaSamvat, zebra(i++)) { KvValue(S.samvat(d.shakaSamvat.year, d.shakaSamvat.nameHi)) }
        KvRow(S.dishaShool, zebra(i++)) { KvValue(d.dishaShoolHi) }
    }

    // Muhurats
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
        CardTitle(if (d.date == app.today()) S.todayMuhurat else S.muhurat)
        var i = 0
        @Composable fun mrow(label: String, spans: List<Span>, good: Boolean) {
            val isNow = now != null && spans.any { now >= it.start && now < it.end }
            KvRow(label, if (isNow) c.pill else zebra(i++), time = if (good) S.good else S.bad,
                timeColor = if (good) c.good else c.bad, timeBold = good) {
                KvValue(F.spans(spans), style = Dm.t.s16, maxLines = 3)
            }
        }
        mrow(S.brahma, listOf(d.brahmaMuhurta), true)
        mrow(S.pratahSandhya, listOf(d.pratahSandhya), true)
        mrow(S.abhijit, listOfNotNull(d.abhijit), true)
        mrow(S.vijaya, listOf(d.vijaya), true)
        mrow(S.godhuli, listOf(d.godhuli), true)
        mrow(S.sayahnaSandhya, listOf(d.sayahnaSandhya), true)
        mrow(S.nishita, listOf(d.nishita), true)
        if (d.amritKalam.isNotEmpty()) mrow(S.amritKalam, d.amritKalam, true)
        for (y in d.specialYogas) {
            val s = if (y.start != null && y.end != null) listOf(Span(y.start!!, y.end!!)) else emptyList()
            KvRow(y.name, zebra(i++), time = S.good, timeColor = c.good, timeBold = true) {
                KvValue(if (s.isEmpty()) F.nspan(y).ifEmpty { S.dash } else F.spans(s), style = Dm.t.s16, maxLines = 2)
            }
        }
        mrow(S.rahuKaal, listOf(d.rahuKaal), false)
        mrow(S.yamaganda, listOf(d.yamaganda), false)
        mrow(S.gulika, listOf(d.gulika), false)
        if (d.durMuhurtam.isNotEmpty()) mrow(S.durMuhurtam, d.durMuhurtam, false)
        if (d.varjyam.isNotEmpty()) mrow(S.varjyam, d.varjyam, false)
        if (d.bhadra.isNotEmpty()) mrow(S.bhadra, d.bhadra, false)
        for (p in d.periods) {
            val sp = p.period ?: continue
            KvRow(F.kind(p.kind), zebra(i++), time = S.bad, timeColor = c.bad) {
                KvValue("${F.at(p.date, sp.start)} – ${F.at(p.date, sp.end)}", color = c.tx, style = Dm.t.s14, maxLines = 2)
            }
        }
    }

    // Sun and moon
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 8.dp)) {
        CardTitle(S.sunMoon)
        PairRow(0, S.sunrise, F.t(d.sunrise), S.sunset, F.t(d.sunset))
        // दिनमान / रात्रिमान: the difference of the two data times above (plain subtraction).
        PairRow(1, S.dayLength, S.lengthHm(d.sunset - d.sunrise), S.nightLength, S.lengthHm(d.nextSunrise - d.sunset))
        PairRow(2, S.moonrise, F.t(d.moonrise), S.moonset, F.t(d.moonset))
    }

    // Lagna and nakshatras at sunrise
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
        CardTitle(S.sunrise)
        val lg = d.lagnas.firstOrNull()
        if (lg != null) KvRow(S.lagnaAtSunrise, zebra(0), time = "%.2f°".format(d.lagnaAtSunriseDeg100 / 100.0)) { Tag(lg.name, Ic.Wheel) }
        val sunSyl = NakshatraPada.syllable(d.sunNakshatraIndex, d.sunNakshatraPada)
        KvRow(S.sunNakshatra, zebra(1), time = "${d.sunNakshatraPada}${sunSyl?.let { " $it" } ?: ""}") {
            Tag(d.sunNakshatraHi.substringBefore(" ("), Ic.Sun)
        }
        val mn = d.nakshatras.first()
        val mp = d.nakshatraPadas.firstOrNull()
        val mSyl = mp?.index?.let { p -> mn.index?.let { NakshatraPada.syllable(it, p) }?.let { "$p $it" } } ?: ""
        KvRow(S.moonNakshatra, zebra(2), time = mSyl) { Tag(mn.name, Ic.Moon) }
    }

    // Padas
    val padas = d.nakshatraPadas.inDay(d)
    if (padas.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
            CardTitle(S.padaCharan)
            padas.forEachIndexed { i, p ->
                val nak = d.nakshatras.firstOrNull { it.name == p.name }
                val syl = p.index?.let { pi -> nak?.index?.let { NakshatraPada.syllable(it, pi) } }
                val isNow = now != null && (p.start ?: Int.MIN_VALUE) <= now && now < (p.end ?: Int.MAX_VALUE)
                KvRow("${p.index ?: ""} ${syl ?: ""}".trim(), if (isNow) c.pill else zebra(i), time = F.end(p), labelBold = isNow) {
                    Tag(p.name, Ic.Star)
                }
            }
        }
    }

    // Events of this date
    if (d.events.isNotEmpty()) {
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (e in d.events) EvCard(app, e)
        }
    }

    Note(S.starNote)
    Note(S.padaNote, Modifier.padding(top = 0.dp))
    Note(S.dataNote, Modifier.padding(top = 0.dp))
}

@Composable
private fun PairRow(i: Int, l1: String, v1: String, l2: String, v2: String) {
    val c = Dm.c
    Row(Modifier.fillMaxWidth().background(zebra(i)).padding(vertical = 6.dp)) {
        for ((l, v) in listOf(l1 to v1, l2 to v2)) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Tx(l, Dm.t.s14, color = c.mut, maxLines = 1)
                Tx(v, Dm.t.s18, color = c.hl, bold = true, maxLines = 1)
            }
        }
    }
}

/** Choghadiya / hora: day and night cards; the running slot is marked when the date is today. */
@Composable
private fun ColumnScope.SlotCards(title: String, dayList: List<NamedSpan>, nightList: List<NamedSpan>, now: Int?, quality: Boolean) {
    val c = Dm.c
    for ((part, list) in listOf(S.day to dayList, S.night to nightList)) {
        Spacer(Modifier.height(14.dp))
        DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
            CardTitle("$title, $part")
            val cur = list.slotAt(now, { it.start }, { it.end })
            list.forEachIndexed { i, s ->
                val isNow = i == cur
                val good = s.good
                val nameColor = if (!quality) c.hl else if (good == false) c.bad else c.good
                KvRow(
                    s.name, if (isNow) c.pill else zebra(i), labelColor = nameColor, labelBold = true, labelWidth = 104.dp,
                    time = if (quality) s.detail else null,
                    timeColor = if (good == false) c.bad else c.good, timeBold = good == true, now = isNow,
                ) { KvValue(F.nspan(s), color = c.tx, style = Dm.t.s18) }
            }
        }
    }
    Note(S.starNote)
}

@Composable
private fun ColumnScope.LagnaBody(d: DayPanchang, now: Int?) {
    val c = Dm.c
    val cur = d.lagnas.slotAt(now, { it.start }, { it.end })
    if (cur >= 0) {
        val l = d.lagnas[cur]
        Spacer(Modifier.height(14.dp))
        DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
            CardTitle(S.currentLagna)
            KvRow("${l.name} ${S.lagna}", c.pill, labelBold = true, now = true) { KvValue(F.nspan(l), color = c.tx) }
            KvRow(S.remaining, zebra(1)) { KvValue(S.minutes((l.end ?: 0) - (now ?: 0)), color = c.tx) }
        }
    }
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
        CardTitle(S.lagnaTable)
        d.lagnas.forEachIndexed { i, l ->
            KvRow(l.name, if (i == cur) c.pill else zebra(i), labelBold = i == cur, now = i == cur, labelWidth = 104.dp) {
                KvValue(F.nspan(l), color = c.tx)
            }
        }
    }
    Note(S.lagnaNote)
    Note(S.starNote, Modifier.padding(top = 0.dp))
}

@Composable
private fun ColumnScope.RahuBody(app: AppState, d: DayPanchang) {
    val c = Dm.c
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
        CardTitle(if (d.date == app.today()) S.rahuToday else S.rahuKaal)
        listOf(S.rahuKaal to d.rahuKaal, S.yamaganda to d.yamaganda, S.gulika to d.gulika).forEachIndexed { i, (l, s) ->
            KvRow(l, zebra(i), time = S.bad, timeColor = c.bad) { KvValue(F.span(s), color = c.tx) }
        }
    }
    val cityId = app.cityId
    val week = rememberLoad(app, cityId, d.date, "week") {
        (0L until 7L).mapNotNull { k -> try { app.repo.day(cityId, d.date.plusDays(k), null) } catch (e: Exception) { null } }
    }.get().orEmpty()
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
        CardTitle(S.rahuWeek)
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
            for (h in listOf(S.dayCol, S.start, S.end)) Tx(h, Dm.t.s14, color = c.mut, bold = true, align = TextAlign.Center, modifier = Modifier.weight(1f))
        }
        week.forEachIndexed { i, w ->
            Row(
                Modifier.fillMaxWidth().background(if (i == 0) c.pill else zebra(i + 1)).heightIn(min = Dm.s.rowMin).padding(horizontal = 12.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Tx("${S.wdShort(w.date)} ${w.date.dayOfMonth}", Dm.t.s16, color = c.hl, bold = i == 0, align = TextAlign.Center, modifier = Modifier.weight(1f))
                Tx(F.t(w.rahuKaal.start), Dm.t.s18, color = c.tx, align = TextAlign.Center, modifier = Modifier.weight(1f))
                Tx(F.t(w.rahuKaal.end), Dm.t.s18, color = c.tx, align = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
    }
}

/** Month list of pancha (from the data's periods) with today's status. */
@Composable
private fun PanchakTab(app: AppState) {
    val c = Dm.c
    val month = app.panchangDate.withDayOfMonth(1)
    val cityId = app.cityId
    val state = app.stateCode
    val list = rememberLoad(app, cityId, month, "panchak") {
        app.repo.events(cityId, month.minusDays(6), month.plusMonths(1).minusDays(1), state, includePeriods = true)
            .filter { it.kind == EventKind.PANCHAK && it.endDate >= month }
    }
    val today = rememberLoad(app, cityId, app.today(), state) { app.repo.day(cityId, app.today(), state) }.get()
    MonthPage(app, month) {
        if (today != null) {
            val p = today.periods.firstOrNull { it.kind == EventKind.PANCHAK }
            NowCard(S.today, if (p != null) S.panchak else S.panchakNone,
                p?.period?.let { "${F.at(p.date, it.start)} – ${F.at(p.date, it.end)}" }, bad = p != null)
        }
        Spacer(Modifier.height(14.dp))
        Tx(S.panchakMonth, Dm.t.s18, color = c.hl, bold = true, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        val l = list.get()
        when {
            l == null -> ErrorCard(onRetry = { app.reload++ })
            l.isEmpty() -> Tx(S.noPanchakMonth, Dm.t.s16, color = c.mut, modifier = Modifier.padding(4.dp))
            else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (e in l) PeriodCard(e.nameHi.ifBlank { S.panchak }, "${F.at(e.date, e.period!!.start)} ${S.from}\n${F.at(e.date, e.period!!.end)} ${S.upto}", bad = true)
            }
        }
    }
}

/** Bhadra of the month: the data's bhadra spans of each day, joined where days repeat one. */
@Composable
private fun BhadraTab(app: AppState) {
    val c = Dm.c
    val month = app.panchangDate.withDayOfMonth(1)
    val cityId = app.cityId
    val list = rememberLoad(app, cityId, month, "bhadra") {
        val seen = HashSet<Long>()
        val out = mutableListOf<Pair<LocalDate, Span>>()
        var d = month
        while (d.month == month.month) {
            val day = try { app.repo.day(cityId, d, null) } catch (e: Exception) { null }
            day?.bhadra?.forEach { s -> if (seen.add(d.toEpochDay() * 1440 + s.start)) out += d to s }
            d = d.plusDays(1)
        }
        out
    }
    val today = rememberLoad(app, cityId, app.today(), app.stateCode) { app.repo.day(cityId, app.today(), app.stateCode) }.get()
    MonthPage(app, month) {
        if (today != null) {
            NowCard(S.bhadraToday, if (today.bhadra.isEmpty()) S.noBhadra else F.spans(today.bhadra), null, bad = today.bhadra.isNotEmpty())
        }
        Spacer(Modifier.height(14.dp))
        Tx(S.bhadraMonth, Dm.t.s18, color = c.hl, bold = true, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        val l = list.get()
        when {
            l == null -> ErrorCard(onRetry = { app.reload++ })
            l.isEmpty() -> Tx(S.noBhadraMonth, Dm.t.s16, color = c.mut, modifier = Modifier.padding(4.dp))
            else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for ((d, s) in l) PeriodCard(S.bhadra, "${F.at(d, s.start)} – ${F.at(d, s.end)}", bad = true)
            }
        }
    }
}

@Composable
private fun MonthPage(app: AppState, month: LocalDate, body: @Composable ColumnScope.() -> Unit) {
    val range = rememberLoad(app, app.cityId, "range") { app.repo.range(app.cityId) }.get()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Spacer(Modifier.height(12.dp))
        MonthHead(
            S.monthYear(month),
            onPrev = if (range == null || month > range.start) ({ app.panchangDate = month.minusMonths(1) }) else null,
            onNext = if (range == null || month.plusMonths(1) <= range.endInclusive) ({ app.panchangDate = month.plusMonths(1) }) else null,
        )
        Column(Modifier.fillMaxWidth().padding(start = Dm.s.page, end = Dm.s.page, top = 12.dp, bottom = 24.dp), content = body)
    }
}

/** Small "आज" card (prototype .nowc). */
@Composable
private fun NowCard(small: String, big: String, sub: String?, bad: Boolean) {
    val c = Dm.c
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Tx(small, Dm.t.s14, color = c.mut, maxLines = 1)
            Tx(big, Dm.t.s20, color = if (bad) c.hl else c.good, bold = true, align = TextAlign.Center)
            if (sub != null) Tx(sub, Dm.t.s18, color = c.tx, align = TextAlign.Center)
        }
    }
}

@Composable
private fun PeriodCard(title: String, time: String, bad: Boolean) {
    val c = Dm.c
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier.fillMaxWidth().softShadow(shape, 3.dp).clip(shape).background(c.card)
            .padding(start = 0.dp).background(c.card),
    ) {
        Row(Modifier.fillMaxWidth()) {
            Box(Modifier.width(5.dp).heightIn(min = 64.dp).background(if (bad) c.bad else c.good))
            Column(Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 12.dp)) {
                Tx(title, Dm.t.s20, color = c.hl, bold = true, maxLines = 1)
                Tx(time, Dm.t.s18, color = c.tx, bold = true, maxLines = 3)
            }
        }
    }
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
