package com.devmandir.app.ui.screens

import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.shape.CircleShape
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
import com.devmandir.app.ui.components.MoonPhase
import com.devmandir.app.ui.components.Note
import com.devmandir.app.ui.components.PillButton
import com.devmandir.app.ui.components.SwipeBox
import com.devmandir.app.ui.components.FitTx
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.components.zebra
import com.devmandir.app.ui.theme.Dm
import com.devmandir.app.ui.area.panchang.Chip
import com.devmandir.app.ui.area.panchang.InfoBody
import com.devmandir.app.ui.area.panchang.Occ
import com.devmandir.app.ui.area.panchang.P
import com.devmandir.app.ui.area.panchang.PMonthHead
import com.devmandir.app.ui.area.panchang.PTabs
import com.devmandir.app.ui.area.panchang.openDatePicker
import com.devmandir.app.ui.area.panchang.shortDate
import com.devmandir.app.ui.area.panchang.tag
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
        PMonthHead(
            if (masa.isEmpty()) S.monthYear(month) else "${S.monthYear(month)} · $masa",
            onPrev = if (range == null || month > range.start) ({ app.calendarMonth = month.minusMonths(1) }) else null,
            onNext = if (range == null || month.plusMonths(1) <= range.endInclusive) ({ app.calendarMonth = month.plusMonths(1) }) else null,
            onPick = { openDatePicker(app, month, null, onMonth = { app.calendarMonth = it }) { d -> app.openPanchang(d) } },
            p = "cal",
            onToday = { app.calendarMonth = app.today().withDayOfMonth(1) },
            isCurrent = month == app.today().withDayOfMonth(1),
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
                md.events.forEachIndexed { i, e ->
                    EvCard(app, e, badge = false, tag = "cal_ev_$i") { app.festMonth = month; app.festTab = 0; app.push(Route.Festivals) }
                }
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
                    Box(Modifier.weight(1f).heightIn(min = 51.dp), contentAlignment = Alignment.Center) {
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
        Modifier.width(46.dp).heightIn(min = 50.dp).clip(RoundedCornerShape(12.dp)).background(bg)
            .tag("cal_day_${date.dayOfMonth}").clickable { app.openPanchang(date) },
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(Modifier.padding(top = 5.dp, bottom = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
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
                    // Ami, 15 Dec: this number was cut off at the bottom. Give it a full line height and let the cell grow.
                    Tx(label, Dm.t.px(12.5f, 1.35f, 1f + (Dm.t.z - 1f) * 0.5f), color = if (isToday) c.onHl else c.mut, maxLines = 1)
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
            .tag("state_chip").clickable { app.push(Route.StatePicker) }.padding(horizontal = 12.dp, vertical = 5.dp),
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

/** Vrat sub-chip key of a vrat row (prototype VK): pu, ek, pr, sh, sa, am, sk, ot. */
fun vratKey(e: CalendarEvent): String {
    val n = e.nameHi
    return when {
        n.contains("संक्रांति") -> "sk"
        e.kind == EventKind.EKADASHI || n.contains("एकादशी") -> "ek"
        n.contains("प्रदोष") -> "pr"
        n.contains("शिवरात्रि") -> "sh"
        n.contains("संकष्ट") || n.contains("चौथ") -> "sa"
        e.tithiHi == "पूर्णिमा" || n.contains("पूर्णिमा") -> "pu"
        e.tithiHi == "अमावस्या" || n.contains("अमावस्या") -> "am"
        else -> "ot"
    }
}

/** आगामी पर्व: tabs (all / festivals / vrat + vrat chips), month head with date sheet, upcoming rows of the month. */
@Composable
fun FestivalsScreen(app: AppState) {
    val c = Dm.c
    val today = app.today()
    val month = app.festMonth
    val cityId = app.cityId
    val state = app.stateCode
    var vk by remember { mutableStateOf(app.prefs.get("panchang_vk") ?: "") }
    val range = rememberLoad(app, cityId, "range") { app.repo.range(cityId) }.get()
    val load = rememberLoad(app, cityId, month, state) {
        app.repo.events(cityId, month, month.withDayOfMonth(month.lengthOfMonth()), state).filter { it.period == null }
    }
    Column(Modifier.fillMaxSize()) {
        PTabs(S.festTabs, app.festTab, { app.festTab = it }, "fest_tab")
        // Ami, 17 Dec (as in the prototype): after हिंदू कैलेंडर → त्योहार → व्रत, a swipe goes on through the vrat
        // chips (सभी व्रत, पूर्णिमा व्रत, एकादशी व्रत ...), and back the same way.
        val chips = P.vratChips
        val swipeAt = if (app.festTab < 2) app.festTab else 2 + chips.indexOfFirst { it.first == vk }.coerceAtLeast(0)
        val chipScroll = rememberScrollState()
        val chipX = remember { mutableMapOf<Int, Pair<Int, Int>>() }
        val dens = androidx.compose.ui.platform.LocalDensity.current
        androidx.compose.runtime.LaunchedEffect(swipeAt) {
            val p = chipX[swipeAt - 2] ?: return@LaunchedEffect
            chipScroll.animateScrollTo((p.first + p.second / 2 - with(dens) { 180.dp.roundToPx() }).coerceIn(0, chipScroll.maxValue))
        }
        SwipeBox(swipeAt, 2 + chips.size, { k ->
            if (k < 2) app.festTab = k
            else { app.festTab = 2; vk = chips[k - 2].first; app.prefs.put("panchang_vk", vk) }
        }, Modifier.weight(1f).fillMaxWidth()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(14.dp))
            val thisMonth = today.withDayOfMonth(1)
            PMonthHead(
                S.monthYear(month),
                onPrev = if (month > thisMonth) ({ app.festMonth = month.minusMonths(1); app.festPast = false }) else null,
                onNext = if (range == null || month.plusMonths(1) <= range.endInclusive) ({ app.festMonth = month.plusMonths(1); app.festPast = false }) else null,
                onPick = {
                    val setMonth: (java.time.LocalDate) -> Unit = { d ->
                        if (d.withDayOfMonth(1) < thisMonth) app.toast(P.noMonthData) else { app.festMonth = d.withDayOfMonth(1); app.festPast = false }
                    }
                    openDatePicker(app, month, null, onMonth = setMonth, onPick = setMonth)
                },
                p = "fest",
            )
            if (app.festTab == 2) {
                Row(Modifier.fillMaxWidth().horizontalScroll(chipScroll).padding(horizontal = Dm.s.page, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    P.vratChips.forEachIndexed { i, (k, label) ->
                        Box(Modifier.onGloballyPositioned { chipX[i] = it.positionInParent().x.toInt() to it.size.width }) {
                            Chip(label, vk == k, { vk = k; app.prefs.put("panchang_vk", k) }, "fest_vk_$i")
                        }
                    }
                }
            }
            Column(Modifier.fillMaxWidth().padding(start = Dm.s.page, end = Dm.s.page, top = 6.dp, bottom = 24.dp)) {
                val all = load.get()
                if (all == null) { ErrorCard(onRetry = { app.reload++ }); return@Column }
                val shown = all.filter {
                    when (app.festTab) {
                        1 -> F.isFestival(it)
                        2 -> F.isVrat(it) && (vk == "" || vratKey(it) == vk) || (vk == "sk" && vratKey(it) == "sk")
                        else -> true
                    }
                }
                val upcoming = shown.filter { it.date >= today }
                val upAll = all.filter { it.date >= today }
                Tx(S.monthAhead(upAll.count { F.isFestival(it) }, upAll.count { F.isVrat(it) }), Dm.t.s14, color = c.mut,
                    maxLines = 2, modifier = Modifier.padding(start = 4.dp, top = 4.dp))
                Spacer(Modifier.height(8.dp))
                StateChip(app)
                Spacer(Modifier.height(12.dp))
                if (upcoming.isEmpty()) Note(P.noneAhead, Modifier.padding(top = 2.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    upcoming.forEachIndexed { i, e -> EvCard(app, e, tag = "fest_ev_$i") }
                }
                Note(P.festNote)
            }
        }
        }
    }
}

/** Event row card (prototype .ev): date badge, name, tithi, regional state, day count. */
@Composable
fun EvCard(app: AppState, e: CalendarEvent, badge: Boolean = true, tag: String? = null, onClick: (() -> Unit)? = null) {
    val c = Dm.c
    val n = ChronoUnit.DAYS.between(app.today(), e.date)
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier.fillMaxWidth().softShadow(shape, 3.dp).clip(shape).background(c.card).border(1.dp, c.bd, shape)
            .let { if (tag != null) it.tag(tag) else it }
            .clickable { if (onClick != null) onClick() else app.sheet = Sheet.Event(e) }.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier.width(54.dp).heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp)).background(c.soft).padding(horizontal = 2.dp, vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            Tx("${e.date.dayOfMonth}", Dm.t.px(18f, 1.1f), color = c.hl, maxLines = 1)
            // Ami, 15 Dec: "4 शुक्र" read like a date-less weekday; show the month ("4 दिसंबर") and put the weekday in the line beside.
            FitTx(S.monthsHi[e.date.monthValue - 1], Dm.t.px(13f, 1.25f), color = c.mut, minScale = 0.6f)
        }
        Spacer(Modifier.width(12.dp))
        // Ami's picture for this vrat in front of the name (17 Dec: on the left, the same 48 dp slot on every row so
        // all names line up; a small lamp holds the place until a vrat/festival has its own picture)
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            val pic = com.devmandir.app.ui.components.EventArt.of(e)?.let { com.devmandir.app.ui.components.img(it) }
            if (pic != null) androidx.compose.foundation.Image(pic, null, Modifier.fillMaxSize().let { m -> if (tag != null) m.tag("${tag}_art") else m })
            else Box(Modifier.size(36.dp).clip(CircleShape).background(c.soft), contentAlignment = Alignment.Center) {
                DmIcon(Ic.Lamp, tint = c.hl, size = 20.dp)
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Tx(e.nameHi, Dm.t.s18, color = c.tx, maxLines = 2, weight = androidx.compose.ui.text.font.FontWeight.Medium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                // A vrat can share its name with the festival of the same day (कार्तिक पूर्णिमा), so name the kind.
                val sub = when {
                    e.tithiHi == null -> F.kind(e.kind)
                    e.kind == EventKind.VRAT && !e.nameHi.contains(S.kindVrat) -> "${F.kind(e.kind)} · ${e.tithiHi}"
                    else -> e.tithiHi!!
                }
                Tx("${S.wdShort(e.date)} · $sub", Dm.t.s14, color = c.mut, maxLines = 1)
                val st = e.states
                if (e.kind == EventKind.REGIONAL && !st.isNullOrEmpty()) {
                    val names = rememberLoad(app, "states") { app.repo.states() }.get().orEmpty()
                    val code = if (app.stateCode in st) app.stateCode else st.first()
                    val nm = names.firstOrNull { it.code == code }?.nameHi
                    if (nm != null) {
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.clip(RoundedCornerShape(8.dp)).background(c.pill).padding(horizontal = 7.dp)) {
                            FitTx(nm, Dm.t.s12, color = c.hl, bold = true, minScale = 0.8f)
                        }
                    }
                }
            }
        }
        if (badge) {
            Spacer(Modifier.width(8.dp))
            if (n < 0) Tx(when (n) { -1L -> P.yesterdayWas; -2L -> P.dayBeforeWas; else -> S.gone }, Dm.t.s14, color = c.mut, maxLines = 1)
            else Box(
                Modifier.clip(RoundedCornerShape(10.dp)).background(if (n == 0L) c.green else c.hlb).padding(horizontal = 10.dp, vertical = 1.dp),
            ) { Tx(S.inDays(n), Dm.t.px(14.5f, 1.3f), color = if (n == 0L) Color.White else c.onHl, bold = true, maxLines = 1) }
        }
    }
}

/** Event sheet (prototype openSheet 'ev'): icon, name, kind badge, share; date card; description; next dates. */
@Composable
fun ColumnScope.EventDetails(app: AppState, e: CalendarEvent) {
    val n = ChronoUnit.DAYS.between(app.today(), e.date)
    val next = rememberLoad(app, app.cityId, e.id, "evnext") {
        app.repo.events(app.cityId, e.date.plusDays(1), e.date.plusDays(400), app.stateCode)
            .filter { it.nameHi == e.nameHi }.take(3)
    }.get().orEmpty()
    val time = when {
        e.muhurat != null -> e.muhurat!!.let { m -> if (m.start == m.end) "${S.muhurat}: ${F.at(e.date, m.start)}" else "${S.muhurat}: ${F.at(e.date, m.start)} – ${F.at(e.date, m.end)}" }
        e.parana != null -> e.parana!!.let { p -> "${S.parana}: ${F.at(e.date, p.start)} – ${F.at(e.date, p.end)}" }
        e.period != null -> e.period!!.let { p -> "${F.at(e.date, p.start)} – ${F.at(e.date, p.end)}" }
        else -> P.fullDay
    }
    InfoBody(
        app, "ev", Ic.Fest, e.nameHi, F.kind(e.kind), bad = e.kind == EventKind.PANCHAK || e.kind == EventKind.GAND_MOOL,
        weekday = S.weekday(e.date), date = S.dateLong(e.date), time = time,
        small = listOfNotNull(e.tithiHi, if (e.states.isNullOrEmpty()) S.panIndia else null).joinToString(" · "),
        chip = if (n >= 0) S.inDays(n) else "",
        desc = e.noteHi ?: if (e.kind == EventKind.EKADASHI) S.ekadashiNote else P.festDesc,
        occ = next.map { Occ(if (it.date.year != e.date.year) "${it.date.year}" else "", shortDate(it.date), S.wdShort(it.date), "") },
        calDate = e.date, art = com.devmandir.app.ui.components.EventArt.of(e),
    ) {
        Spacer(Modifier.height(16.dp))
        PillButton(S.openPanchang, { app.sheet = null; app.openPanchang(e.date) }, Modifier.fillMaxWidth().tag("ev_panchang"), icon = Ic.Panch)
    }
}
