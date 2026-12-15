package com.devmandir.app.panchang

/**
 * Formatting of [Mins] (minutes from local midnight of the value's own date; may be < 0 or >= 1440).
 *
 *  - hhmm(415)  = "06:55"   24-hour clock, wraps past midnight (hhmm(1874) = "07:14", hhmm(-50) = "23:10")
 *  - label(1874) = "07:14 (कल)"         1440..2879: next day
 *    label(3314) = "07:14 (परसों)"      2880 and more: the day after next (rare: ekadashi gauna parana)
 *    label(-50)  = "23:10 (पिछला दिन)"  below 0: the day before
 *    label(415)  = "06:55"              inside the day: no marker
 *  - hhmm12(415) = "6:55 AM", hhmm12(1050) = "5:30 PM", hhmm12(0) = "12:00 AM", hhmm12(720) = "12:00 PM"
 *    (wraps like hhmm; add the marker yourself with dayMarker() if needed)
 *  - span(s) = "06:55 – 08:30 (कल)": start with its marker, end with its marker
 *  - star(1596) = "26:36*"   the prototype's panchang notation: past midnight but before the next
 *    sunrise is written as 24 + hours with a "*" (seconds are not in the data, so none are shown).
 *    Values below 0 or from 2880 on keep label()'s Hindi day marker.
 *  - starSpan(s) = "22:34 – 24:17*"
 */
object TimeFmt {
    const val NEXT_DAY = "कल"
    const val DAY_AFTER = "परसों"
    const val PREV_DAY = "पिछला दिन"

    fun hhmm(m: Mins): String {
        val x = Math.floorMod(m, 1440)
        return "%02d:%02d".format(x / 60, x % 60)
    }

    fun hhmm12(m: Mins): String {
        val x = Math.floorMod(m, 1440)
        val h = x / 60
        val h12 = if (h % 12 == 0) 12 else h % 12
        return "%d:%02d %s".format(h12, x % 60, if (h < 12) "AM" else "PM")
    }

    /** Hindi day marker for a value outside its own day, or null inside the day. */
    fun dayMarker(m: Mins): String? = when {
        m < 0 -> PREV_DAY
        m >= 2880 -> DAY_AFTER
        m >= 1440 -> NEXT_DAY
        else -> null
    }

    fun label(m: Mins): String = dayMarker(m)?.let { "${hhmm(m)} ($it)" } ?: hhmm(m)

    fun label(m: Mins?, none: String = "—"): String = if (m == null) none else label(m)

    fun span(s: Span): String = "${label(s.start)} – ${label(s.end)}"

    const val STAR = "*"

    fun star(m: Mins): String = when {
        m < 0 || m >= 2880 -> label(m)
        m >= 1440 -> "%02d:%02d%s".format(m / 60, m % 60, STAR)
        else -> hhmm(m)
    }

    fun starSpan(s: Span): String = "${star(s.start)} – ${star(s.end)}"

    /** 12-hour forms of [label] and [star] (settings "12 घंटे"): "1:18 PM", after midnight "2:37 AM*". */
    fun label12(m: Mins): String = dayMarker(m)?.let { "${hhmm12(m)} ($it)" } ?: hhmm12(m)

    fun star12(m: Mins): String = when {
        m < 0 || m >= 2880 -> label12(m)
        m >= 1440 -> hhmm12(m) + STAR
        else -> hhmm12(m)
    }
}
