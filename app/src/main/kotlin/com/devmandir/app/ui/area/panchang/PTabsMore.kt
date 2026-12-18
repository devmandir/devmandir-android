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
import androidx.compose.foundation.layout.size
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
import com.devmandir.app.panchang.Muhurat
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
    const val panchakToday = "आज का पंचक"
    const val doghatiDay = "दोघटी मुहूर्त, दिन"
    const val doghatiNight = "दोघटी मुहूर्त, रात"
    const val doghatiNote = "दिन और रात के 15-15 मुहूर्त · सूर्योदय-सूर्यास्त और सूर्यास्त-अगले सूर्योदय को 15 बराबर भागों में बाँटकर"
    const val panchakNote = "समय पंचांग डेटा से · प्रकार आरंभ के वार से"
    const val bhadraNote = "समय पंचांग डेटा से · निवास भद्रा आरंभ के समय चंद्र राशि से"
    const val muhuratNote = "विवाह, गृह प्रवेश आदि की तारीख़ें चुने गए शहर के पंचांग से शास्त्रीय नियमों (तिथि, नक्षत्र, वार, खरमास, चातुर्मास, गुरु-शुक्र अस्त) से गिनी गई हैं। इनमें से वही दिन दिखाए गए हैं जिनका मिलान छपी मुहूर्त सूची से हो चुका है (2026 और 2027)।"
    fun muhuratNoList(month: String, last: String?) =
        "$month की छपी मुहूर्त सूची अभी उपलब्ध नहीं है, इसलिए इस माह के विवाह, गृह प्रवेश आदि मुहूर्त नहीं दिखाए गए।" +
            (last?.let { " जाँची हुई तारीख़ें $it तक हैं।" } ?: "")
    const val muhuratNoListTitle = "विवाह, गृह प्रवेश आदि मुहूर्त"
    const val gocharNote = "ग्रहों की स्थिति पंचांग इंजन (लाहिड़ी अयनांश) से, चुनी गई तारीख़ को सुबह 5:30 की। चंद्र अभी के समय का। समय भारतीय समय में।"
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
            onToday = { app.panchangDate = app.today() },
            isCurrent = month == app.today().withDayOfMonth(1),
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
                val row = @Composable { SlotRow(r.first, "${t(r.second)} – ${t(r.third)}", zebra(i), now = isNow, tag = null, bad = false, testTag = "dg_${pi}_$i") }
                if (isNow) com.devmandir.app.ui.screens.ScrollHere("dg") { row() } else row()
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
            NowCard(P2.panchakToday, if (p != null) P.panchakOn else P.panchakNone,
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

/** मुहूर्त: this month's days for each kind (Muhurat rules over the city's panchang and gochar.json) + सर्वार्थ / अमृत सिद्धि योग days. */
@Composable
fun MuhuratTab(app: AppState) {
    val c = Dm.c
    val month = app.panchangDate.withDayOfMonth(1)
    val cityId = app.cityId
    val all = rememberLoad(app, cityId, month, "muhurat3") {
        val g = app.gochar
        val sa = mutableListOf<Int>(); val am = mutableListOf<Int>()
        var noList: String? = null
        val per = Muhurat.kinds.map { mutableListOf<Int>() }
        for (k in 1..month.lengthOfMonth()) {
            val date = month.withDayOfMonth(k)
            val d = try { app.repo.day(cityId, date, null) } catch (e: Exception) { null } ?: continue
            if (d.specialYogas.any { it.name.contains("सर्वार्थ") }) sa += k
            if (d.specialYogas.any { it.name.contains("अमृत सिद्धि") }) am += k
            if (g != null) {
                val sun = g.sign("Su", date)
                Muhurat.kinds.forEachIndexed { i, kind -> if (Muhurat.ok(kind, d, sun, g)) per[i] += k }
            }
        }
        val cards = mutableListOf<Pair<String, List<Int>>>()
        val lists = app.muhuratLists
        val ym = java.time.YearMonth.from(month)
        if (g != null && (lists == null || lists.covers(ym))) Muhurat.kinds.forEachIndexed { i, kind ->
            // Show only the days that our rules give and the published list for this month also has.
            val pub = lists?.days(kind.id, ym)
            cards += kind.nameHi to (if (pub == null) per[i] else per[i].filter { it in pub })
        } else if (g != null) {
            val last = lists?.lastMonth?.let { S.monthYear(it.atDay(1)) }
            cards += P2.muhuratNoListTitle to listOf(-1)
            noList = P2.muhuratNoList(S.monthYear(month), last)
        }
        cards += P.sarvarthaSiddhi to sa
        cards += P.amritSiddhi to am
        cards to noList
    }.get()
    MonthTabPage(app, month) {
        if (all == null) ErrorCard(onRetry = { app.reload++ })
        else all.first.forEachIndexed { i, (name, days) ->
            DmCard(Modifier.fillMaxWidth().padding(top = 10.dp).tag("muh_$i"), shadow = 0.dp, padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    muhuratArt(name)?.let { com.devmandir.app.ui.components.img(it) }?.let { pic ->
                        androidx.compose.foundation.Image(pic, null, Modifier.padding(end = 10.dp).size(32.dp).tag("muh_art_$i"))
                    }
                    Tx(name, Dm.t.s18, color = c.hl, bold = true, modifier = Modifier.weight(1f))
                    if (days.isNotEmpty() && days != listOf(-1)) Tx(P.nDays(days.size), Dm.t.s14, color = c.good, bold = true)
                }
                if (days == listOf(-1)) Tx(all.second ?: "", Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 6.dp).tag("muh_nolist"))
                else if (days.isEmpty()) Tx(P.noMuhurat, Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 6.dp))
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

/** Ami's muhurat icons (assets/ui/muhurat, 192 px) by the card's Hindi name. */
internal fun muhuratArt(name: String): String? = com.devmandir.app.panchang.Muhurat.kinds
    .firstOrNull { it.nameHi == name }?.let { "muhurat/${it.id}.webp" } ?: com.devmandir.app.ui.components.PanArt.yoga(name)

private val PLANETS = listOf("Su" to "सूर्य", "Ma" to "मंगल", "Me" to "बुध", "Ju" to "गुरु", "Ve" to "शुक्र", "Sa" to "शनि", "Ra" to "राहु", "Ke" to "केतु")

private fun degMin(lon: Double): String {
    val inSign = ((lon % 30) + 30) % 30
    var dg = inSign.toInt(); var mn = Math.round((inSign - dg) * 60).toInt()
    if (mn == 60) { dg += 1; mn = 0 }
    return "$dg°${mn.toString().padStart(2, '0')}′"
}

/** गोचर: all nine planets for the chosen day, and what changes next (sign entries, वक्री / मार्गी), from gochar.json and the day file. */
@Composable
fun ColumnScope.GocharTab(app: AppState, d: DayPanchang) {
    val c = Dm.c
    val g = app.gochar
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth().tag("goc_now"), padding = PaddingValues(bottom = 6.dp)) {
        CardTitle(P.gocharNow)
        val rows = mutableListOf<Triple<String, String, String>>()
        fun add(code: String, name: String) {
            val lon = g?.longitude(code, d.date)
            if (lon == null) { if (code == "Su") rows += Triple(name, d.sunSignHi, ""); return }
            val rs = P.rashis[rashiOfLon(lon)] + (if (code != "Ra" && code != "Ke" && g.retro(code, d.date)) " (वक्री)" else "")
            rows += Triple(name, rs, degMin(lon))
        }
        add("Su", P.sun)
        val m = if (d.date == app.today()) app.nowMinutes() else d.sunrise
        val ml = moonLon(d, m)
        rows += Triple(P.moon, ml?.let { P.rashis[rashiOfLon(it)] } ?: d.moonSigns.first().name, ml?.let { degMin(it) } ?: "")
        PLANETS.drop(1).forEach { (code, name) -> add(code, name) }
        rows.forEachIndexed { i, (pl, r, deg) ->
            KvRow(pl, zebra(i), labelWidth = 96.dp, art = com.devmandir.app.ui.components.PanArt.graha(pl)) {
                Tx(r, Dm.t.s18, color = c.good, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                if (deg.isNotEmpty()) Tx(deg, Dm.t.s16, color = c.hl, bold = true, maxLines = 1, modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    DmCard(Modifier.fillMaxWidth().tag("goc_next"), padding = PaddingValues(bottom = 6.dp)) {
        CardTitle(P.gocharNext)
        val names = PLANETS.toMap()
        class R(val t: java.time.LocalDateTime, val pl: String, val what: String)
        val rows = mutableListOf<R>()
        val m0 = d.moonSigns.first(); val moonNext = d.moonSigns.getOrNull(1)
        if (moonNext != null && m0.end != null) rows += R(d.date.atStartOfDay().plusMinutes(m0.end!!.toLong()), P.moon, P.enters(moonNext.name))
        if (g != null) {
            val from = d.date.atStartOfDay()
            PLANETS.forEach { (code, name) ->
                g.ingresses.firstOrNull { it.planet == code && it.time.isAfter(from) }?.let { rows += R(it.time, name, P.enters(P.rashis[it.toSign])) }
            }
            listOf("Ma", "Me", "Ju", "Ve", "Sa").forEach { code ->
                g.stations.firstOrNull { it.planet == code && it.time.isAfter(from) }?.let { rows += R(it.time, names.getValue(code), if (it.retro) "वक्री होंगे" else "मार्गी होंगे") }
            }
        }
        rows.sortBy { it.t }
        val horizon = d.date.plusMonths(12).atStartOfDay()
        val shown = rows.filter { it.t.isBefore(horizon) }.take(10).ifEmpty { rows.take(3) }
        shown.forEachIndexed { i, r ->
            val dt = r.t.toLocalDate()
            val whenT = if (dt == d.date) F.t(r.t.hour * 60 + r.t.minute) else if (dt.year == d.date.year) S.dateShort(dt) else S.dateLong(dt)
            KvRow(r.pl, zebra(i), time = whenT, labelWidth = 76.dp, art = com.devmandir.app.ui.components.PanArt.graha(r.pl)) { Tx(r.what, Dm.t.s18, color = c.good, maxLines = 1) }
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
