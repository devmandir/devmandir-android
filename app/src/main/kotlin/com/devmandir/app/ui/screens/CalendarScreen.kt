package com.devmandir.app.ui.screens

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.panchang.CalendarEvent
import com.devmandir.app.panchang.DayPanchang
import com.devmandir.app.panchang.EventKind
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.Route
import com.devmandir.app.ui.S
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.components.DmCard
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Dot
import com.devmandir.app.ui.components.ErrorCard
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.KvRow
import com.devmandir.app.ui.components.KvValue
import com.devmandir.app.ui.components.MonthHead
import com.devmandir.app.ui.components.MoonPhase
import com.devmandir.app.ui.components.Note
import com.devmandir.app.ui.components.PillButton
import com.devmandir.app.ui.components.TabStrip
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.components.zebra
import com.devmandir.app.ui.theme.Dm
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private class MonthData(val days: List<DayPanchang?>, val events: List<CalendarEvent>)

/** Moon drawing colours of the prototype's calendar. */
@Composable
private fun moonLit() = if (Dm.c.dark) Color(0xFFFFF0C2) else Color(0xFFFFF0C2)
@Composable
private fun moonDark() = if (Dm.c.dark) Color(0xFF6B5D4C) else Color(0xFF7F7262)

/** मासिक: month grid with tithi and festival dots from the data, then the month's rows. */
@Composable
fun MonthTab(app: AppState) {
    val c = Dm.c
    val month = app.calendarMonth
    val cityId = app.cityId
    val state = app.stateCode
    val range = rememberLoad(app, cityId, "range") { app.repo.range(cityId) }.get()
    val load = rememberLoad(app, cityId, month, state) {
        val n = month.lengthOfMonth()
        MonthData(
            (1..n).map { k -> try { app.repo.day(cityId, month.withDayOfMonth(k), state) } catch (e: Exception) { null } },
            app.repo.events(cityId, month, month.withDayOfMonth(n), state).filter { it.period == null },
        )
    }
    val md = load.get()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Spacer(Modifier.height(14.dp))
        val first = md?.days?.firstOrNull { it != null }
        val last = md?.days?.lastOrNull { it != null }
        val masa = listOfNotNull(first?.let { F.masa(it, app.amanta) }, last?.let { F.masa(it, app.amanta) }).distinct().joinToString(" / ")
        MonthHead(
            if (masa.isEmpty()) S.monthYear(month) else "${S.monthYear(month)} · $masa",
            onPrev = if (range == null || month > range.start) ({ app.calendarMonth = month.minusMonths(1) }) else null,
            onNext = if (range == null || month.plusMonths(1) <= range.endInclusive) ({ app.calendarMonth = month.plusMonths(1) }) else null,
        )
        Column(Modifier.fillMaxWidth().padding(start = Dm.s.page, end = Dm.s.page, top = 12.dp, bottom = 24.dp)) {
            if (md == null) { ErrorCard(onRetry = { app.reload++ }); return@Column }
            MonthGrid(app, month, md)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                MoonPhase(15, 16.dp, lit = moonLit(), dark = moonDark())
                Tx(" ${S.purnima}", Dm.t.s12, color = c.mut)
                Spacer(Modifier.width(14.dp))
                MoonPhase(30, 16.dp, lit = moonLit(), dark = Color(0xFF4A3F33))
                Tx(" ${S.amavasya}", Dm.t.s12, color = c.mut)
                Spacer(Modifier.width(14.dp))
                Dot(c.hlb, 8.dp)
                Tx(" ${S.festVrat}", Dm.t.s12, color = c.mut)
            }
            Spacer(Modifier.height(14.dp))
            StateChip(app)
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.fillMaxWidth().height(50.dp).softShadow(RoundedCornerShape(16.dp), 3.dp)
                    .clip(RoundedCornerShape(16.dp)).background(c.peach),
                contentAlignment = Alignment.Center,
            ) { Tx(S.thisMonth, Dm.t.s18, color = c.hl, bold = true) }
            Spacer(Modifier.height(12.dp))
            if (md.events.isEmpty()) Tx(S.noneThisMonth, Dm.t.s16, color = c.mut, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (e in md.events) EvCard(app, e, badge = false)
            }
        }
    }
}

@Composable
private fun MonthGrid(app: AppState, month: LocalDate, md: MonthData) {
    val c = Dm.c
    val today = app.today()
    val lead = month.dayOfWeek.value % 7        // Sunday = 0
    val n = month.lengthOfMonth()
    val festDays = md.events.map { it.date.dayOfMonth }.toSet()
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 8.dp)) {
        Row(Modifier.fillMaxWidth()) {
            S.weekdaysMini.forEachIndexed { i, w ->
                Tx(w, Dm.t.s14, color = if (i == 0) c.hl else c.mut, align = TextAlign.Center, maxLines = 1, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(4.dp))
        val rows = (lead + n + 6) / 7
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (col in 0 until 7) {
                    val k = r * 7 + col - lead + 1
                    Box(Modifier.weight(1f).height(51.dp), contentAlignment = Alignment.Center) {
                        if (k in 1..n) {
                            val date = month.withDayOfMonth(k)
                            val d = md.days.getOrNull(k - 1)
                            DayCell(app, date, d, isToday = date == today, sunday = col == 0, fest = k in festDays)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(app: AppState, date: LocalDate, d: DayPanchang?, isToday: Boolean, sunday: Boolean, fest: Boolean) {
    val c = Dm.c
    val ti = d?.tithis?.firstOrNull()?.index
    val bg = if (isToday) c.hlb else Color.Transparent
    Box(
        Modifier.size(width = 46.dp, height = 50.dp).clip(RoundedCornerShape(12.dp)).background(bg)
            .clickable { app.openPanchang(date) },
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(Modifier.padding(top = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Tx("${date.dayOfMonth}", Dm.t.px(18f, 1.1f), color = if (isToday) c.onHl else if (sunday) c.hl else c.tx,
                bold = true, maxLines = 1)
            if (ti != null) {
                Row(Modifier.padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    MoonPhase(ti, if (ti == 15 || ti == 30) 19.dp else 15.dp, lit = moonLit(), dark = if (ti == 30) Color(0xFF4A3F33) else moonDark(),
                        ring = if (isToday) Color(0x99FFFFFF) else Color(0xFFC9AE6A))
                    Spacer(Modifier.width(2.dp))
                    val label = when {
                        ti == 15 -> S.purnimaShort
                        ti == 30 -> S.amavasyaShort
                        ti > 15 -> "${ti - 15}"
                        else -> "$ti"
                    }
                    Tx(label, Dm.t.px(11f, 1f, 1f), color = if (isToday) c.onHl else c.mut, maxLines = 1)
                }
            }
        }
        if (fest) Dot(if (isToday) c.onHl else c.hlb, 6.dp, Modifier.align(Alignment.TopStart).offset(x = 4.dp, y = 4.dp))
    }
}

/** "मेरा राज्य: <state>" chip: regional rows follow this state. */
@Composable
fun StateChip(app: AppState) {
    val c = Dm.c
    val name = rememberLoad(app, "states") { app.repo.states() }.get()?.firstOrNull { it.code == app.stateCode }?.nameHi ?: S.chooseState
    Row(
        Modifier.clip(RoundedCornerShape(18.dp)).background(c.card).border(1.dp, c.bd, RoundedCornerShape(18.dp))
            .clickable { app.push(Route.StatePicker) }.padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DmIcon(Ic.Flag, tint = c.hl, size = 18.dp)
        Spacer(Modifier.width(6.dp))
        Tx("${S.myState}: ", Dm.t.s14, color = c.mut, maxLines = 1)
        Tx(name, Dm.t.s14, color = c.hl, bold = true, maxLines = 1)
        Spacer(Modifier.width(4.dp))
        DmIcon(Ic.Down, tint = c.hl, size = 14.dp)
    }
}

/** आगामी पर्व: month list with tabs (all / festivals / vrat), past rows behind a toggle. */
@Composable
fun FestivalsScreen(app: AppState) {
    val c = Dm.c
    val today = app.today()
    val month = app.festMonth
    val cityId = app.cityId
    val state = app.stateCode
    val range = rememberLoad(app, cityId, "range") { app.repo.range(cityId) }.get()
    val load = rememberLoad(app, cityId, month, state) {
        app.repo.events(cityId, month, month.withDayOfMonth(month.lengthOfMonth()), state).filter { it.period == null }
    }
    Column(Modifier.fillMaxSize()) {
        TabStrip(S.festTabs, app.festTab, { app.festTab = it })
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(14.dp))
            val thisMonth = today.withDayOfMonth(1)
            MonthHead(
                S.monthYear(month),
                onPrev = if (month > thisMonth) ({ app.festMonth = month.minusMonths(1); app.festPast = false }) else null,
                onNext = if (range == null || month.plusMonths(1) <= range.endInclusive) ({ app.festMonth = month.plusMonths(1); app.festPast = false }) else null,
            )
            Column(Modifier.fillMaxWidth().padding(start = Dm.s.page, end = Dm.s.page, top = 10.dp, bottom = 24.dp)) {
                val all = load.get()
                if (all == null) { ErrorCard(onRetry = { app.reload++ }); return@Column }
                val shown = all.filter {
                    when (app.festTab) { 1 -> F.isFestival(it); 2 -> F.isVrat(it); else -> true }
                }
                val upcoming = shown.filter { it.date >= today }
                val past = shown.filter { it.date < today }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Tx(S.monthAhead(upcoming.count { F.isFestival(it) }, upcoming.count { F.isVrat(it) }), Dm.t.s14, color = c.mut,
                        maxLines = 2, modifier = Modifier.weight(1f).padding(start = 4.dp))
                }
                Spacer(Modifier.height(8.dp))
                StateChip(app)
                Spacer(Modifier.height(12.dp))
                if (upcoming.isEmpty() && past.isEmpty()) {
                    Note(S.noneThisMonth)
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (e in upcoming) EvCard(app, e)
                    if (past.isNotEmpty()) {
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(Dm.s.pillRadius)).clickable { app.festPast = !app.festPast }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) { Tx(S.pastToggle(past.size, app.festPast), Dm.t.s16, color = c.hl, bold = true) }
                        if (app.festPast) for (e in past) EvCard(app, e)
                    }
                }
                if (shown.any { it.kind == EventKind.EKADASHI }) Note(S.ekadashiNote)
            }
        }
    }
}

/** Event row card (prototype .ev): date badge, name, tithi, regional state, day count. */
@Composable
fun EvCard(app: AppState, e: CalendarEvent, badge: Boolean = true) {
    val c = Dm.c
    val n = ChronoUnit.DAYS.between(app.today(), e.date)
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier.fillMaxWidth().softShadow(shape, 3.dp).clip(shape).background(c.card).border(1.dp, c.bd, shape)
            .clickable { app.sheet = Sheet.Event(e) }.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier.size(width = 44.dp, height = 48.dp).clip(RoundedCornerShape(12.dp)).background(c.soft),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            Tx("${e.date.dayOfMonth}", Dm.t.px(18f, 1.1f), color = c.hl, maxLines = 1)
            Tx(S.wdShort(e.date), Dm.t.px(12f, 1.2f), color = c.mut, maxLines = 1)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Tx(e.nameHi, Dm.t.s18, color = c.tx, maxLines = 2, weight = androidx.compose.ui.text.font.FontWeight.Medium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                // A vrat can share its name with the festival of the same day (कार्तिक पूर्णिमा), so name the kind.
                val sub = when {
                    e.tithiHi == null -> F.kind(e.kind)
                    e.kind == EventKind.VRAT && !e.nameHi.contains(S.kindVrat) -> "${F.kind(e.kind)} · ${e.tithiHi}"
                    else -> e.tithiHi!!
                }
                Tx(sub, Dm.t.s14, color = c.mut, maxLines = 1)
                val st = e.states
                if (e.kind == EventKind.REGIONAL && !st.isNullOrEmpty()) {
                    val names = rememberLoad(app, "states") { app.repo.states() }.get().orEmpty()
                    val code = if (app.stateCode in st) app.stateCode else st.first()
                    val nm = names.firstOrNull { it.code == code }?.nameHi
                    if (nm != null) {
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.clip(RoundedCornerShape(8.dp)).background(c.pill).padding(horizontal = 7.dp)) {
                            Tx(nm, Dm.t.s12, color = c.hl, bold = true, maxLines = 1)
                        }
                    }
                }
            }
        }
        if (badge) {
            Spacer(Modifier.width(8.dp))
            if (n < 0) Tx(S.gone, Dm.t.s14, color = c.mut, maxLines = 1)
            else Box(
                Modifier.clip(RoundedCornerShape(10.dp)).background(if (n == 0L) c.green else c.hlb).padding(horizontal = 10.dp, vertical = 1.dp),
            ) { Tx(S.inDays(n), Dm.t.px(14.5f, 1.3f), color = if (n == 0L) Color.White else c.onHl, bold = true, maxLines = 1) }
        }
    }
}

/** Event details in the bottom sheet: kind, tithi, muhurat, parana, period, note. */
@Composable
fun ColumnScope.EventDetails(app: AppState, e: CalendarEvent) {
    val c = Dm.c
    Tx(e.nameHi, Dm.t.s24, color = c.hl, bold = true)
    Tx("${S.weekday(e.date)}, ${S.dateLong(e.date)}", Dm.t.s16, color = c.mut)
    Spacer(Modifier.height(10.dp))
    var i = 0
    val lw = 96.dp
    KvRow(S.kind, zebra(i++), labelWidth = lw) { KvValue(F.kind(e.kind)) }
    e.tithiHi?.let { KvRow(S.tithi, zebra(i++), labelWidth = lw) { KvValue(it) } }
    e.muhurat?.let { m -> KvRow(S.muhurat, zebra(i++), labelWidth = lw) { KvValue(if (m.start == m.end) F.at(e.date, m.start) else "${F.at(e.date, m.start)} – ${F.at(e.date, m.end)}", style = Dm.t.s16, maxLines = 2) } }
    e.parana?.let { p -> KvRow(S.parana, zebra(i++), labelWidth = lw) { KvValue("${F.at(e.date, p.start)} – ${F.at(e.date, p.end)}", style = Dm.t.s16, maxLines = 2) } }
    e.period?.let { p -> KvRow(S.period, zebra(i++), labelWidth = lw) { KvValue("${F.at(e.date, p.start)} – ${F.at(e.date, p.end)}", style = Dm.t.s16, maxLines = 2) } }
    if (e.states.isNullOrEmpty()) KvRow(S.region, zebra(i++), labelWidth = lw) { KvValue(S.panIndia, color = c.tx, style = Dm.t.s16) }
    e.noteHi?.let { Tx(it, Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 10.dp, start = 4.dp)) }
    if (e.kind == EventKind.EKADASHI && e.noteHi == null) Tx(S.ekadashiNote, Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 10.dp, start = 4.dp))
    Spacer(Modifier.height(16.dp))
    PillButton(S.openPanchang, { app.sheet = null; app.openPanchang(e.date) }, Modifier.fillMaxWidth(), icon = Ic.Panch)
}
