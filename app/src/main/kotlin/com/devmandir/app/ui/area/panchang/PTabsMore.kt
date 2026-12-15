package com.devmandir.app.ui.area.panchang

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import com.devmandir.app.panchang.DayPanchang
import com.devmandir.app.panchang.EventKind
import com.devmandir.app.panchang.Span
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.S
import com.devmandir.app.ui.components.CardTitle
import com.devmandir.app.ui.components.DmCard
import com.devmandir.app.ui.components.ErrorCard
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.KvRow
import com.devmandir.app.ui.components.Note
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.zebra
import com.devmandir.app.ui.screens.F
import com.devmandir.app.ui.screens.get
import com.devmandir.app.ui.screens.rememberLoad
import com.devmandir.app.ui.theme.Dm
import java.time.LocalDate

/** More texts of the panchang tab (prototype flow9..11). */
object P2 {
    const val runningNow = "अभी चल रहा"
    fun endsIn(m: Int) = "समाप्ति में $m मिनट"
    const val sunNak = "सूर्य नक्षत्र"
    const val moonNak = "चन्द्र नक्षत्र"
    const val daily = "दैनिक"
    const val startT = "समय शुरू"
    const val endT = "समय समाप्त"
    const val today = "आज"
    const val doghatiDay = "दोघटी मुहूर्त, दिन"
    const val doghatiNight = "दोघटी मुहूर्त, रात"
    const val doghatiNote = "दिन और रात के 15-15 मुहूर्त · सूर्योदय-सूर्यास्त और सूर्यास्त-अगले सूर्योदय को 15 बराबर भागों में बाँटकर"
    const val panchakNote = "समय पंचांग डेटा से · प्रकार आरंभ के वार से"
    const val bhadraNote = "समय पंचांग डेटा से · निवास भद्रा आरंभ के समय चंद्र राशि से"
    const val muhuratNote = "विवाह से संपत्ति तक: नमूना तिथियाँ · असली तिथियाँ पंचांग इंजन से आएँगी · सर्वार्थ सिद्धि और अमृत सिद्धि योग पंचांग डेटा से"
    const val gocharNote = "सूर्य-चंद्र की राशि पंचांग डेटा से · बाकी ग्रह नमूना डेटा · असली स्थिति पंचांग इंजन से आएगी"
    /** Bhadra residence by the moon's sign (0 = मेष): स्वर्ग / पाताल / पृथ्वी. */
    fun bhadraLok(rashi: Int): String = when (rashi) {
        0, 1, 2, 7 -> "स्वर्ग"
        5, 6, 8, 9 -> "पाताल"
        else -> "पृथ्वी"
    }
}

/** Month head used by पंचक / भद्रा / मुहूर्त: ‹ › and tap = date sheet (picks the month). Tags pm_mprev/pm_month/pm_mnext. */
@Composable
private fun MonthTabPage(app: AppState, month: LocalDate, body: @Composable ColumnScope.() -> Unit) {
    val range = rememberLoad(app, app.cityId, "range") { app.repo.range(app.cityId) }.get()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Spacer(Modifier.height(14.dp))
        PMonthHead(
            S.monthYear(month),
            onPrev = if (range == null || month > range.start) ({ app.panchangDate = month.minusMonths(1) }) else null,
            onNext = if (range == null || month.plusMonths(1) <= range.endInclusive) ({ app.panchangDate = month.plusMonths(1) }) else null,
            onPick = { openDatePicker(app, month, null, onMonth = { app.panchangDate = it }) { d -> app.panchangDate = d.withDayOfMonth(1) } },
            p = "pm",
        )
        Column(Modifier.fillMaxWidth().padding(start = Dm.s.page, end = Dm.s.page, top = 6.dp, bottom = 24.dp), content = body)
    }
}

/** दोघटी मुहूर्त: day and night each split into 15 named muhurtas (prototype dgList), the running one on top. */
@Composable
fun ColumnScope.DoghatiBody(d: DayPanchang, now: Int?) {
    fun split(a: Int, b: Int, names: List<String>) = names.mapIndexed { i, n ->
        Triple(n, a + (b - a) * i / 15.0, a + (b - a) * (i + 1) / 15.0)
    }
    val day = split(d.sunrise, d.sunset, DOGHATI_DAY)
    val night = split(d.sunset, d.nextSunrise, DOGHATI_NIGHT)
    val all = day + night
    fun t(x: Double) = F.t(Math.round(x).toInt())
    val curI = if (now == null) -1 else all.indexOfFirst { now >= it.second && now < it.third }
    val cur = all.getOrNull(curI) ?: all.first()
    Spacer(Modifier.height(14.dp))
    NowCard(P2.runningNow, "${cur.first} ${P.muhuratWord}", "${t(cur.second)} – ${t(cur.third)}",
        if (curI >= 0 && now != null) P2.endsIn(Math.round(cur.third - now).toInt()) else null, "dg_now", title = P.currentMuhurat)
    for ((pi, pair) in listOf(P2.doghatiDay to day, P2.doghatiNight to night).withIndex()) {
        Spacer(Modifier.height(14.dp))
        DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
            CardTitle(pair.first)
            pair.second.forEachIndexed { i, r ->
                val isNow = curI >= 0 && all[curI] === r
                SlotRow(r.first, "${t(r.second)} – ${t(r.third)}", zebra(i), now = isNow, tag = null, bad = false, testTag = "dg_${pi}_$i")
            }
        }
    }
    Note(P2.doghatiNote)
}

/** पंचक: today's status, this month's panchak periods (from the data) with their type, and what it is. */
@Composable
fun PanchakTab(app: AppState) {
    val c = Dm.c
    val month = app.panchangDate.withDayOfMonth(1)
    val cityId = app.cityId
    val state = app.stateCode
    val list = rememberLoad(app, cityId, month, "panchak") {
        app.repo.events(cityId, month.minusDays(6), month.plusMonths(1).minusDays(1), state, includePeriods = true)
            .filter { it.kind == EventKind.PANCHAK && it.endDate >= month }
    }
    val today = rememberLoad(app, cityId, app.today(), state) { app.repo.day(cityId, app.today(), state) }.get()
    MonthTabPage(app, month) {
        if (today != null) {
            val p = today.periods.firstOrNull { it.kind == EventKind.PANCHAK }
            NowCard(P2.today, if (p != null) P.panchakOn else P.panchakNone,
                p?.period?.let { "${F.at(p.date, it.start)} – ${F.at(p.date, it.end)}" },
                P.moonIn(today.moonSigns.first().name), "pnk_now", bigColor = if (p != null) c.bad else c.hl)
        }
        H2c(S.panchakMonth)
        val l = list.get()
        when {
            l == null -> ErrorCard(onRetry = { app.reload++ })
            l.isEmpty() -> Tx(S.noPanchakMonth, Dm.t.s16, color = c.mut, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(4.dp))
            else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                l.forEachIndexed { i, e ->
                    val sp = e.period!!
                    val start = e.date.plusDays(Math.floorDiv(sp.start, 1440).toLong())
                    val type = P.panchakType[sun0(start)].first
                    PwCard(P.panchakName(type), P.panchakSpan(F.at(e.date, sp.start), F.at(e.date, sp.end)),
                        P.panchakMeaning[type], Color(0xFFB27A00), tag = "pnk_$i")
                }
            }
        }
        TextCard(P.panchakWhat, P.panchakWhatText)
        Note(P2.panchakNote)
    }
}

/** भद्रा: today's bhadra with its residence, this month's bhadra spans (data) with residence by the moon's sign. */
@Composable
fun BhadraTab(app: AppState) {
    val c = Dm.c
    val month = app.panchangDate.withDayOfMonth(1)
    val cityId = app.cityId
    class B(val date: LocalDate, val span: Span, val lok: String)
    fun lokOf(day: DayPanchang, m: Int): String = (F.at(day.moonSigns, m)?.index ?: day.moonSigns.first().index ?: 0).let { P2.bhadraLok(it) }
    val list = rememberLoad(app, cityId, month, "bhadra") {
        val seen = HashSet<Long>()
        val out = mutableListOf<B>()
        var d = month
        while (d.month == month.month) {
            val day = try { app.repo.day(cityId, d, null) } catch (e: Exception) { null }
            day?.bhadra?.forEach { s -> if (seen.add(d.toEpochDay() * 1440 + s.start)) out += B(d, s, lokOf(day, s.start)) }
            d = d.plusDays(1)
        }
        out
    }
    val today = rememberLoad(app, cityId, app.today(), app.stateCode) { app.repo.day(cityId, app.today(), app.stateCode) }.get()
    MonthTabPage(app, month) {
        if (today != null) {
            if (today.bhadra.isEmpty()) NowCard(S.bhadraToday, S.noBhadra, null, null, "bhd_now")
            else {
                val lok = lokOf(today, today.bhadra.first().start)
                NowCard(S.bhadraToday, F.spans(today.bhadra), null,
                    "${P.nivas(lok)} · ${if (lok == "पृथ्वी") P.avoidGood else P.noObstacle}", "bhd_now")
            }
        }
        H2c(S.bhadraMonth)
        val l = list.get()
        when {
            l == null -> ErrorCard(onRetry = { app.reload++ })
            l.isEmpty() -> Tx(S.noBhadraMonth, Dm.t.s16, color = c.mut, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(4.dp))
            else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                l.forEachIndexed { i, b ->
                    val bad = b.lok == "पृथ्वी"
                    PwCard(shortDate(b.date), "${F.t(b.span.start)} – ${if (b.span.end >= 1440) F.at(b.date, b.span.end) else F.t(b.span.end)}", P.nivas(b.lok),
                        if (bad) c.bad else c.good, chip = { StChip(if (bad) 'b' else 'g') }, tag = "bhd_$i")
                }
            }
        }
        TextCard(P.bhadraNivas, P.bhadraNivasText)
        Note(P2.bhadraNote)
    }
}

/** मुहूर्त: month's muhurat dates per kind (prototype MUHD sample) + सर्वार्थ / अमृत सिद्धि योग days from the data. */
@Composable
fun MuhuratTab(app: AppState) {
    val c = Dm.c
    val month = app.panchangDate.withDayOfMonth(1)
    val cityId = app.cityId
    val yogaDays = rememberLoad(app, cityId, month, "yogadays") {
        val sa = mutableListOf<Int>(); val am = mutableListOf<Int>()
        for (k in 1..month.lengthOfMonth()) {
            val d = try { app.repo.day(cityId, month.withDayOfMonth(k), null) } catch (e: Exception) { null } ?: continue
            if (d.specialYogas.any { it.name.contains("सर्वार्थ") }) sa += k
            if (d.specialYogas.any { it.name.contains("अमृत सिद्धि") }) am += k
        }
        sa to am
    }.get()
    val mi = (month.year - 2026) * 12 + month.monthValue - 11      // 0 = Nov 2026 (sample months)
    MonthTabPage(app, month) {
        val cards = P.muhuratSample.map { it.first to (it.third.getOrNull(mi) ?: emptyList()) } +
            listOf(P.sarvarthaSiddhi to (yogaDays?.first ?: emptyList()), P.amritSiddhi to (yogaDays?.second ?: emptyList()))
        cards.forEachIndexed { i, (name, days) ->
            DmCard(Modifier.fillMaxWidth().padding(top = 10.dp).tag("muh_$i"), shadow = 0.dp, padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Tx(name, Dm.t.s18, color = c.hl, bold = true, modifier = Modifier.weight(1f))
                    if (days.isNotEmpty()) Tx(P.nDays(days.size), Dm.t.s14, color = c.good, bold = true)
                }
                if (days.isEmpty()) Tx(P.noMuhurat, Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 6.dp))
                else Flow(Modifier.padding(top = 8.dp), gap = 6.dp) {
                    for (x in days) Box(
                        Modifier.widthIn(min = 40.dp).clip(RoundedCornerShape(12.dp)).background(c.soft).padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) { Tx("$x", Dm.t.s16, color = c.tx, weight = Medium) }
                }
            }
        }
        Note(P2.muhuratNote)
    }
}

/** गोचर: sun and moon signs from the data, other planets from the prototype sample. */
@Composable
fun ColumnScope.GocharTab(app: AppState, d: DayPanchang) {
    val c = Dm.c
    val cityId = app.cityId
    // Next sun sign change: first later date whose sun sign differs (data).
    val nextSun = rememberLoad(app, cityId, d.date, "nextsun") {
        var k = 1L
        var hit: DayPanchang? = null
        while (k < 35 && hit == null) {
            val x = try { app.repo.day(cityId, d.date.plusDays(k), null) } catch (e: Exception) { null }
            if (x == null) break
            if (x.sunSignHi != d.sunSignHi) hit = x
            k++
        }
        hit
    }.get()
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
        CardTitle(P.gocharNow)
        val rows = listOf(Triple(P.sun, d.sunSignHi, ""), Triple(P.moon, d.moonSigns.first().name, "")) + P.gocharSample
        rows.forEachIndexed { i, (pl, r, deg) ->
            KvRow(pl, zebra(i), labelWidth = 132.dp) {
                Tx("$r ${P.rashiWord}", Dm.t.s18, color = c.good, maxLines = 1)
                if (deg.isNotEmpty()) Tx(deg, Dm.t.s18, color = c.hl, bold = true, maxLines = 1, modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(bottom = 6.dp)) {
        CardTitle(P.gocharNext)
        val m0 = d.moonSigns.first()
        val moonNext = d.moonSigns.getOrNull(1)
        val rows = mutableListOf<Triple<String, String, String>>()
        if (nextSun != null) rows += Triple(P.sun, P.enters(nextSun.sunSignHi), S.dateShort(nextSun.date))
        if (moonNext != null && m0.end != null) rows += Triple(P.moon, P.enters(moonNext.name), F.t(m0.end))
        rows += P.gocharNextSample
        rows.forEachIndexed { i, (pl, what, whenT) ->
            KvRow(pl, zebra(i), time = whenT, labelWidth = 132.dp) { Tx(what, Dm.t.s18, color = c.good, maxLines = 1) }
        }
    }
    Note(P2.gocharNote)
}

/** प्रश्न पूछें: card with a button to the पंडित जी question flow. */
@Composable
fun ColumnScope.AskTab(app: AppState) {
    DmCard(Modifier.fillMaxWidth().padding(top = 12.dp), padding = PaddingValues(16.dp)) {
        Tx(P.askTitle, Dm.t.s20, color = Dm.c.hd, bold = true, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
        Tx(P.askText, Dm.t.s16, color = Dm.c.tx)
        Spacer(Modifier.height(12.dp))
        BigButton(P.askBtn, "ask_go", Ic.Star) { app.open("fq") }
    }
}
