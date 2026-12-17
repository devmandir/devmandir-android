package com.devmandir.app.ui.area.panchang

import com.devmandir.app.panchang.atSunrise
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.S
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.FitTx
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.PillButton
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.screens.F
import com.devmandir.app.ui.screens.get
import com.devmandir.app.ui.screens.rememberLoad
import com.devmandir.app.ui.theme.Dm
import java.time.LocalDate

/** Short month with "॰" as the prototype writes it in lists: "7 दिसं॰". */
fun shortDate(d: LocalDate): String = "${d.dayOfMonth} ${S.monthsShort[d.monthValue - 1]}"

/** Sunday-first weekday index 0..6. */
fun sun0(d: LocalDate) = d.dayOfWeek.value % 7

/**
 * "तारीख़ चुनें" sheet (prototype dpOpen/dpRender): month grid with each day's tithi from the data,
 * ‹ › month, "आज की तारीख़". [monthMode] = the pick chooses the tapped day's month (month heads).
 * Tags: dp_prev, dp_next, dp_day_<d>, dp_today.
 */
fun openDatePicker(
    app: AppState, initial: LocalDate, selected: LocalDate?, chooser: Boolean = false,
    onMonth: ((LocalDate) -> Unit)? = null, onPick: (LocalDate) -> Unit,
) {
    app.sheet = Sheet.Custom("datepicker", null) { a -> DatePickerBody(a, initial, selected, chooser, onMonth, onPick) }
}

@Composable
private fun DatePickerBody(app: AppState, initial: LocalDate, selected: LocalDate?, chooser: Boolean, onMonth: ((LocalDate) -> Unit)?, onPick: (LocalDate) -> Unit) {
    val c = Dm.c
    var month by remember { mutableStateOf(initial.withDayOfMonth(1)) }
    var choose by remember { mutableStateOf(chooser) }
    val cityId = app.cityId
    val range = rememberLoad(app, cityId, "range") { app.repo.range(cityId) }.get()
    val tithis = rememberLoad(app, cityId, month, "dp") {
        (1..month.lengthOfMonth()).map { k ->
            try { app.repo.day(cityId, month.withDayOfMonth(k), null).let { it.atSunrise(it.tithis) } } catch (e: Exception) { null }
        }
    }.get().orEmpty()
    val today = app.today()
    Tx(P.pickDate, Dm.t.s20, color = c.hl, bold = true, modifier = Modifier.padding(bottom = 6.dp))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val canPrev = range == null || month > range.start.withDayOfMonth(1)
        val canNext = range == null || month.plusMonths(1) <= range.endInclusive
        Box(Modifier.size(40.dp).clip(CircleShape).tag("dp_prev").clickable { if (canPrev) month = month.minusMonths(1) }, contentAlignment = Alignment.Center) {
            if (canPrev) DmIcon(Ic.Back, tint = c.hl)
        }
        // Ami, 15 Dec: tapping "दिसंबर 2026" opens a month and year chooser, to jump straight to any year.
        Row(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).tag("dp_title").clickable { choose = !choose }
            .padding(vertical = 6.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Tx(S.monthYear(month), Dm.t.s18, color = c.tx, bold = true, maxLines = 1)
            Tx(if (choose) " ▴" else " ▾", Dm.t.s16, color = c.hl, maxLines = 1)
        }
        Box(Modifier.size(40.dp).clip(CircleShape).tag("dp_next").clickable { if (canNext) month = month.plusMonths(1) }, contentAlignment = Alignment.Center) {
            if (canNext) DmIcon(Ic.Fwd, tint = c.hl)
        }
    }
    if (choose) {
        // On a month page the chosen month opens there at once; on a day page the grid shows that month to pick a day.
        MonthYearChooser(month, range) { if (onMonth != null) { app.sheet = null; onMonth(it) } else { month = it; choose = false } }
        return
    }
    Spacer(Modifier.height(6.dp))
    Row(Modifier.fillMaxWidth()) {
        S.weekdaysMini.forEachIndexed { i, w ->
            Tx(w, Dm.t.s14, color = if (i == 0) c.bad else c.mut, align = TextAlign.Center, maxLines = 1, modifier = Modifier.weight(1f))
        }
    }
    val lead = sun0(month)
    val n = month.lengthOfMonth()
    val rows = (lead + n + 6) / 7
    for (r in 0 until rows) {
        Row(Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
            for (col in 0 until 7) {
                val k = r * 7 + col - lead + 1
                Box(Modifier.weight(1f).heightIn(min = 52.dp).padding(1.dp), contentAlignment = Alignment.Center) {
                    if (k in 1..n) {
                        val date = month.withDayOfMonth(k)
                        val t = tithis.getOrNull(k - 1)
                        val isToday = date == today
                        val isSel = date == selected
                        val inRange = range == null || date in range
                        val ti = t?.index
                        Box(
                            Modifier.fillMaxWidth().heightIn(min = 50.dp).clip(RoundedCornerShape(12.dp))
                                .background(if (isToday) c.hlb else if (isSel) c.nowRow else Color.Transparent)
                                .tag("dp_day_$k").clickable(enabled = inRange) { app.sheet = null; onPick(date) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(Modifier.padding(vertical = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Tx("$k", Dm.t.s16, color = if (isToday) c.onHl else if (col == 0) c.bad else c.tx, maxLines = 1)
                                if (t != null) Tx(F.tithiPlain(t.name).take(4), Dm.t.s12, color = if (isToday) c.onHl else c.mut, maxLines = 1)
                            }
                            if (ti == 15 || ti == 30) Box(
                                Modifier.align(Alignment.TopEnd).offset(x = (-8).dp, y = 5.dp).size(6.dp).clip(CircleShape)
                                    .background(if (ti == 15) c.hlb else c.mut)
                            )
                        }
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        // On a month page this brings that page back to the current month (Ami, 15 Dec); on a day page it opens today.
        PillButton(P.todayDate, { app.sheet = null; if (onMonth != null) onMonth(today.withDayOfMonth(1)) else onPick(today) }, Modifier.tag("dp_today"), filled = false)
    }
}

/** Year row (years with data) and a 3x4 month grid; months outside the data are dimmed. Tags: dp_year_<y>, dp_month_<m>. */
@Composable
private fun MonthYearChooser(current: LocalDate, range: ClosedRange<LocalDate>?, onPick: (LocalDate) -> Unit) {
    val c = Dm.c
    var year by remember { mutableStateOf(current.year) }
    val years = if (range != null) (range.start.year..range.endInclusive.year).toList() else (current.year - 5..current.year + 5).toList()
    Spacer(Modifier.height(8.dp))
    Tx(P.pickYear, Dm.t.s16, color = c.mut, modifier = Modifier.padding(bottom = 6.dp))
    for (rowYears in years.chunked(4)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (y in rowYears) {
                val on = y == year
                Box(Modifier.weight(1f).heightIn(min = 44.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (on) c.hlb else c.soft).tag("dp_year_$y").clickable { year = y },
                    contentAlignment = Alignment.Center) {
                    Tx("$y", Dm.t.s18, color = if (on) c.onHl else c.tx, bold = on, maxLines = 1)
                }
            }
            repeat(4 - rowYears.size) { Spacer(Modifier.weight(1f)) }
        }
    }
    Spacer(Modifier.height(12.dp))
    Tx(P.pickMonth, Dm.t.s16, color = c.mut, modifier = Modifier.padding(bottom = 6.dp))
    for (r in 0 until 4) {
        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (col in 0 until 3) {
                val m = r * 3 + col + 1
                val first = LocalDate.of(year, m, 1)
                val ok = range == null || (first.plusMonths(1).minusDays(1) >= range.start && first <= range.endInclusive)
                val on = year == current.year && m == current.monthValue
                Box(Modifier.weight(1f).heightIn(min = 46.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (on) c.hlb else c.soft).tag("dp_month_$m").clickable(enabled = ok) { onPick(first) },
                    contentAlignment = Alignment.Center) {
                    FitTx(S.monthsHi[m - 1], Dm.t.s16, color = if (on) c.onHl else if (ok) c.tx else c.mut.copy(alpha = .45f),
                        bold = on, align = TextAlign.Center, modifier = Modifier.padding(horizontal = 4.dp))
                }
            }
        }
    }
}

/** One "आगामी तारीख़ें" row: year (or ""), from, to/extra, end label. */
data class Occ(val y: String, val a: String, val b: String, val e: String)

/**
 * Detail sheet like the prototype's openSheet(): icon, title, badge, share; date card (weekday, chip, big date,
 * time, small line, "कैलेंडर में जोड़ें"); description; extra line; upcoming dates.
 * Tags: <key>_share, <key>_cal.
 */
fun openInfoSheet(
    app: AppState, key: String, icon: Ic, title: String, badge: String, bad: Boolean,
    weekday: String, date: String, time: String, small: String = "", chip: String = "",
    desc: String, extra: String = "", occ: List<Occ> = emptyList(), calDate: LocalDate? = null,
    art: String? = null,
    after: (@Composable () -> Unit)? = null,
) {
    app.sheet = Sheet.Custom(key, null) { a ->
        InfoBody(a, key, icon, title, badge, bad, weekday, date, time, small, chip, desc, extra, occ, calDate, art = art, after = after)
    }
}

/** Body of [openInfoSheet], also used by the shared event sheet. */
@Composable
fun InfoBody(
    a: AppState, key: String, icon: Ic, title: String, badge: String, bad: Boolean,
    weekday: String, date: String, time: String, small: String = "", chip: String = "",
    desc: String, extra: String = "", occ: List<Occ> = emptyList(), calDate: LocalDate? = null,
    art: String? = null,
    after: (@Composable () -> Unit)? = null,
) {
        val c = Dm.c
        Row(verticalAlignment = Alignment.CenterVertically) {
            // a vrat with its own picture (EventArt) shows it here, larger, in place of the small icon
            val pic = art?.let { com.devmandir.app.ui.components.img(it) }
            if (pic != null) androidx.compose.foundation.Image(pic, null, Modifier.size(72.dp).tag("${key}_art"))
            else Box(Modifier.size(48.dp).clip(CircleShape).background(if (bad) c.badBg else c.soft), contentAlignment = Alignment.Center) {
                DmIcon(icon, tint = if (bad) c.bad else c.good, size = 24.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Tx(title, Dm.t.s20, color = c.hl, weight = FontWeight.Medium, maxLines = 2)
                Box(Modifier.clip(RoundedCornerShape(10.dp)).background(if (bad) c.badBg else c.soft).padding(horizontal = 10.dp)) {
                    Tx(badge, Dm.t.s12, color = if (bad) c.bad else c.good, maxLines = 1)
                }
            }
            Box(
                Modifier.size(44.dp).clip(CircleShape).tag("${key}_share").clickable {
                    a.platform.share(listOf(title, "$weekday $date".trim(), time, desc).filter { it.isNotBlank() }.joinToString("\n"))
                },
                contentAlignment = Alignment.Center,
            ) { DmIcon(Ic.Share, tint = c.hl) }
        }
        Column(Modifier.fillMaxWidth().padding(top = 14.dp).clip(RoundedCornerShape(16.dp)).background(c.soft).padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Tx(weekday, Dm.t.s14, color = c.mut, modifier = Modifier.weight(1f))
                if (chip.isNotEmpty()) Box(Modifier.clip(RoundedCornerShape(12.dp)).background(c.peach).padding(horizontal = 10.dp)) {
                    Tx(chip, Dm.t.s12, color = c.hl, maxLines = 1)
                }
            }
            Tx(date, Dm.t.s24, color = c.hl, weight = FontWeight.Medium, modifier = Modifier.padding(top = 6.dp, bottom = 2.dp))
            if (time.isNotEmpty()) Tx(time, Dm.t.s18, color = c.hl)
            if (small.isNotEmpty()) Tx(small, Dm.t.s12, color = c.mut, modifier = Modifier.padding(top = 2.dp))
            Row(
                Modifier.align(Alignment.End).padding(top = 8.dp).clip(RoundedCornerShape(10.dp)).tag("${key}_cal")
                    .clickable { a.toast(P.gcalOpening); a.platform.openUrl(gcalUrl(title, calDate ?: a.today(), desc)) }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DmIcon(Ic.Calplus, tint = c.hl, size = 20.dp)
                Spacer(Modifier.width(6.dp))
                Tx(P.addToCal, Dm.t.s14, color = c.hl, maxLines = 1)
            }
        }
        if (extra.isNotEmpty()) Tx(extra, Dm.t.s14, color = c.hl, modifier = Modifier.padding(top = 8.dp))
        if (occ.isNotEmpty()) {
            Tx(P.nextDates, Dm.t.s16, color = c.hl, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
            occ.forEachIndexed { i, o ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(if (i == 0) c.peach else if (i % 2 == 0) c.soft else Color.Transparent)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (o.y.isNotEmpty()) Tx(o.y, Dm.t.s12, color = c.mut)
                    Tx(o.a, Dm.t.s16, color = c.tx, weight = FontWeight.Medium)
                    Tx(o.b, Dm.t.s16, color = c.tx, modifier = Modifier.weight(1f))
                    Tx(o.e, Dm.t.s12, color = c.mut)
                }
            }
        }
        after?.invoke()
        // Ami, 17 Dec: first when it is and its next dates; what it is comes last, on every vrat/festival card
        if (desc.isNotBlank()) Tx(desc, Dm.t.s16, color = c.tx, modifier = Modifier.padding(top = 16.dp).tag("${key}_desc"))
}

/** Google Calendar "add event" link for an all-day event on [d], repeating yearly when [yearly]. */
fun gcalUrl(title: String, d: LocalDate, details: String, yearly: Boolean = false): String {
    fun ymd(x: LocalDate) = "%04d%02d%02d".format(x.year, x.monthValue, x.dayOfMonth)
    fun enc(s: String) = java.net.URLEncoder.encode(s, "UTF-8")
    val recur = if (yearly) "&recur=" + enc("RRULE:FREQ=YEARLY") else ""
    return "https://calendar.google.com/calendar/render?action=TEMPLATE&text=${enc(title)}&dates=${ymd(d)}/${ymd(d.plusDays(1))}$recur&details=${enc(details)}"
}
