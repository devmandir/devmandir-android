package com.devmandir.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import com.devmandir.app.panchang.CalendarEvent
import com.devmandir.app.panchang.DayPanchang
import com.devmandir.app.panchang.EventKind
import com.devmandir.app.panchang.Mins
import com.devmandir.app.panchang.NamedSpan
import com.devmandir.app.panchang.Span
import com.devmandir.app.panchang.TimeFmt
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.S
import java.time.LocalDate

/** Result of a guarded repository call. */
sealed class Load<out T> {
    data class Ok<T>(val v: T) : Load<T>()
    data class Err(val e: Throwable) : Load<Nothing>()
}

/** Runs [block] once per key set (and again after "फिर कोशिश करें"); never throws. */
@Composable
fun <T> rememberLoad(app: AppState, vararg keys: Any?, block: () -> T): Load<T> =
    remember(*(listOf<Any?>(app.reload) + keys.toList()).toTypedArray()) {
        try { Load.Ok(block()) } catch (e: Exception) { Load.Err(e) }
    }

fun <T> Load<T>.get(): T? = (this as? Load.Ok)?.v

/**
 * Formatting only. Times use the prototype's panchang notation: 24-hour, no seconds, and a time after
 * midnight but before the next sunrise as 24 + hours with "*" ("26:36*").
 */
/** Settings "समय प्रारूप": 12 or 24 hours for every clock time on screen (Ami, 15 Dec: it changed nothing before). */
object TimeStyle {
    var h12 by androidx.compose.runtime.mutableStateOf(false)
}

object F {
    /** No line break inside one time. */
    fun nb(s: String) = s.replace(' ', ' ')
    fun t(m: Mins?): String = if (m == null) S.dash else nb(if (TimeStyle.h12) TimeFmt.star12(m) else TimeFmt.star(m))
    fun span(s: Span?): String = when {
        s == null -> S.none
        s.start == s.end -> t(s.start)
        else -> "${t(s.start)} – ${t(s.end)}"
    }
    fun spans(list: List<Span>): String = if (list.isEmpty()) S.none else list.joinToString(", ") { span(it) }
    fun nspan(n: NamedSpan): String = when {
        n.start != null && n.end != null -> "${t(n.start)} – ${t(n.end)}"
        n.end != null -> t(n.end)
        else -> ""
    }
    /** End time of a limb, "" when it runs past the data (no end). */
    fun end(n: NamedSpan): String = n.end?.let { t(it) } ?: ""

    /** "14 दिसंबर 10:12" for a minute value relative to [date] (for lists that cross days). */
    fun at(date: LocalDate, m: Mins): String {
        val d = date.plusDays(Math.floorDiv(m, 1440).toLong())
        return nb("${S.dateShort(d)} ${if (TimeStyle.h12) TimeFmt.hhmm12(m) else TimeFmt.hhmm(m)}")
    }

    fun kind(k: EventKind) = when (k) {
        EventKind.FESTIVAL -> S.kindFestival
        EventKind.EKADASHI -> S.kindEkadashi
        EventKind.VRAT -> S.kindVrat
        EventKind.REGIONAL -> S.kindRegional
        EventKind.GAND_MOOL -> S.kindGandMool
        EventKind.PANCHAK -> S.kindPanchak
    }

    /** "शुक्ल त्रयोदशी" -> "त्रयोदशी" (the data's tithi names carry the paksha). */
    fun tithiPlain(name: String): String = name.removePrefix("शुक्ल ").removePrefix("कृष्ण ")

    /** Paksha word without "पक्ष": "शुक्ल पक्ष" -> "शुक्ल". */
    fun pakshaPlain(p: String): String = p.removeSuffix(" पक्ष").trim()

    fun masa(d: DayPanchang, amanta: Boolean): String {
        val m = if (amanta) d.masaAmantaHi else d.masaPurnimantaHi
        return if (d.adhika) "${S.adhik} $m" else m
    }

    /** The span of a list running at minute [m] (null if none). */
    fun at(list: List<NamedSpan>, m: Int): NamedSpan? =
        list.firstOrNull { (it.start ?: Int.MIN_VALUE) <= m && m < (it.end ?: Int.MAX_VALUE) }

    fun isFestival(e: CalendarEvent) = e.kind == EventKind.FESTIVAL || e.kind == EventKind.REGIONAL
    fun isVrat(e: CalendarEvent) = e.kind == EventKind.VRAT || e.kind == EventKind.EKADASHI
}

/** Minute "now" as seen from the record of [shown], or null if now is not inside that Vedic day. */
fun nowFor(app: AppState, shown: LocalDate, d: DayPanchang? = null): Int? {
    val today = app.today()
    val now = app.nowMinutes()
    val m = when (shown) {
        today -> now
        today.minusDays(1) -> now + 1440
        else -> return null
    }
    if (d != null && (m < d.sunrise || m >= d.nextSunrise)) return null
    return m
}

fun <T : Any> List<T>.slotAt(m: Int?, start: (T) -> Int?, end: (T) -> Int?): Int =
    if (m == null) -1 else indexOfFirst { s -> val a = start(s); val b = end(s); a != null && b != null && m >= a && m < b }
