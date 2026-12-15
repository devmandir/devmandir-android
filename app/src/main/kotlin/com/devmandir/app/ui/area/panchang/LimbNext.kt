package com.devmandir.app.ui.area.panchang

import com.devmandir.app.panchang.DayPanchang
import com.devmandir.app.panchang.NamedSpan
import com.devmandir.app.panchang.TimeFmt
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.S
import com.devmandir.app.ui.screens.TimeStyle
import java.time.LocalDate
import java.util.TreeMap

/**
 * What a limb's popup shows under its text (Ami, 15 Dec): when the running one ends, which one comes after it,
 * and the next dates the same one comes again. Everything comes from the city's day files (and gochar.json for
 * the sun's sign), read forward from the chosen day.
 */
class LimbNext(val endsAt: String, val after: String, val occ: List<Occ>)

private class Seg(val start: Long?, var end: Long?, val key: Any, val label: String)

private fun abs(date: LocalDate, m: Int): Long = date.toEpochDay() * 1440 + m
private fun dateOf(a: Long): LocalDate = LocalDate.ofEpochDay(Math.floorDiv(a, 1440L))
private fun hm(a: Long): String { val m = Math.floorMod(a, 1440L).toInt(); return if (TimeStyle.h12) TimeFmt.hhmm12(m) else TimeFmt.hhmm(m) }
private fun dt(a: Long): String = "${S.dateShort(dateOf(a))} ${hm(a)}"

private fun occOf(s: Seg, base: LocalDate): Occ {
    val sd = dateOf(s.start!!)
    val endTxt = s.end?.let { e -> if (dateOf(e - 1) == sd) hm(e) else "${shortDate(dateOf(e))} ${hm(e)}" } ?: ""
    return Occ(if (sd.year != base.year) "${sd.year}" else "", shortDate(sd), if (endTxt.isEmpty()) hm(s.start) else "${hm(s.start)} – $endTxt", S.wdShort(sd))
}

/**
 * [pick] gives a day's spans of the limb, [key] what counts as "the same one" (consecutive spans with one key are
 * merged, so a paksha is one stretch), [label] its name. [at] is a minute of [d] inside the running one.
 */
fun limbNext(
    app: AppState, d: DayPanchang, at: Int, pick: (DayPanchang) -> List<NamedSpan>,
    key: (NamedSpan) -> Any = { it.index ?: it.name }, label: (NamedSpan) -> String = { it.name },
    n: Int = 4, maxDays: Int = 130,
): LimbNext? {
    val now = abs(d.date, at)
    val byStart = TreeMap<Long, NamedSpan>()
    val dayOf = HashMap<Long, LocalDate>()
    fun segs(): List<Seg> {
        val out = mutableListOf<Seg>()
        for ((st, sp) in byStart) {
            val k = key(sp)
            val e = sp.end?.let { abs(dayOf.getValue(st), it) }
            val last = out.lastOrNull()
            if (last != null && last.key == k) { last.end = e } else out += Seg(st, e, k, label(sp))
        }
        return out
    }
    var cur: Seg? = null
    var list: List<Seg> = emptyList()
    for (k in 0..maxDays) {
        val day = if (k == 0) d else (try { app.repo.day(app.cityId, d.date.plusDays(k.toLong()), null) } catch (e: Exception) { null } ?: break)
        for (sp in pick(day)) {
            val s = sp.start
            if (s == null) {
                // The running one began before the data of this day; keep it only for the chosen day.
                if (k == 0) { val a = abs(day.date, -100000); if (!byStart.containsKey(a)) { byStart[a] = sp; dayOf[a] = day.date } }
                continue
            }
            val a = abs(day.date, s)
            if (!byStart.containsKey(a)) { byStart[a] = sp; dayOf[a] = day.date }
        }
        if (k < 2) continue
        list = segs()
        cur = list.lastOrNull { (it.start ?: Long.MIN_VALUE) <= now && (it.end == null || it.end!! > now) }
        val c = cur ?: continue
        val after = list.dropWhile { it !== c }.drop(1)
        if (after.drop(1).count { it.key == c.key } >= n) break
    }
    val c = cur ?: return null
    val after = list.dropWhile { it !== c }.drop(1)
    val next = after.firstOrNull()
    val again = after.drop(1).filter { it.key == c.key && it.start != null }.take(n)
    return LimbNext(
        endsAt = c.end?.let { dt(it) } ?: "",
        after = next?.let { "इसके बाद: ${it.label}" + (it.end?.let { e -> ", ${dt(e)} तक" } ?: "") } ?: "",
        occ = again.map { occOf(it, d.date) },
    )
}

/** The sun's sign from gochar.json: ends at the next entry, then the next sign; comes again a year later. */
fun sunSignNext(app: AppState, d: DayPanchang): LimbNext? {
    val g = app.gochar ?: return null
    val t0 = d.date.atTime(5, 30)
    val sun = g.ingresses.filter { it.planet == "Su" }
    val nextI = sun.indexOfFirst { it.time.isAfter(t0) }
    if (nextI < 0) return null
    val sign = sun[nextI].fromSign
    fun a(t: java.time.LocalDateTime) = abs(t.toLocalDate(), t.hour * 60 + t.minute)
    val following = sun.getOrNull(nextI + 1)
    val again = sun.withIndex().filter { (i, x) -> i > nextI && x.toSign == sign }.take(3).map { (i, x) ->
        occOf(Seg(a(x.time), sun.getOrNull(i + 1)?.let { a(it.time) }, sign, ""), d.date)
    }
    return LimbNext(
        endsAt = dt(a(sun[nextI].time)),
        after = "इसके बाद: ${P.rashis[sun[nextI].toSign]}" + (following?.let { ", ${dt(a(it.time))} तक" } ?: ""),
        occ = again,
    )
}
