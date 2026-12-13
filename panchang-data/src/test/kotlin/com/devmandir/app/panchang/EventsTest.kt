package com.devmandir.app.panchang

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EventsTest {
    private val repo = TestData.repo
    private fun d(s: String): LocalDate = LocalDate.parse(s)

    @Test fun stateFilter() {
        val day = d("2027-01-15")
        fun ids(state: String?) = repo.events("chennai", day, day, state).map { it.id }
        assertTrue("thai_pongal" in ids("TN"), "Tamil regional row shows for TN")
        assertFalse("thai_pongal" in ids("UP"), "…not for UP")
        assertFalse("thai_pongal" in ids(null), "…not without a state")
        for (s in listOf("TN", "UP", null)) assertTrue("makar_sankranti" in ids(s), "pan-India row for $s")
        // state-limited festival row (not kind regional): Lohri
        val lohri = d("2027-01-14")
        assertTrue(repo.events("delhi", lohri, lohri, "PB").any { it.id == "lohri" })
        assertFalse(repo.events("delhi", lohri, lohri, "TN").any { it.id == "lohri" })
        assertTrue(repo.events("delhi", lohri, lohri, "PB").first { it.id == "lohri" }.states!!.contains("PB"))
        // the day view applies the same filter
        assertTrue(repo.day("chennai", day, "TN").events.any { it.id == "thai_pongal" && it.kind == EventKind.REGIONAL })
        assertFalse(repo.day("chennai", day, "UP").events.any { it.id == "thai_pongal" })
        assertTrue(repo.day("delhi", d("2027-10-29"), "DL").events.any { it.id == "diwali" && it.muhurat != null })
    }

    @Test fun ekadashiDisplayDateAndFields() {
        val all = repo.events("delhi", d("2027-01-01"), d("2027-12-31"), null)
        val ek = all.filter { it.kind == EventKind.EKADASHI }
        assertEquals(25, ek.size)
        val pp = ek.first { it.name.startsWith("Pausha Putrada") }
        assertEquals(d("2027-01-18"), pp.date)
        assertEquals("गौण, वैष्णव एकादशी: 2027-01-19", pp.noteHi)
        assertTrue(ek.all { it.parana != null && it.parana!!.start >= 1440 })
        // sankashti: one moment (moonrise) -> Span(at, at); janmashtami parana {after} -> Span(a, a)
        val sk = all.first { it.id == "sankashti" }
        assertEquals(sk.muhurat!!.start, sk.muhurat!!.end)
        val jm = all.first { it.id == "janmashtami" }
        assertEquals(jm.parana!!.start, jm.parana!!.end)
        assertTrue(jm.parana!!.start >= 1440)
        assertEquals("अष्टमी", jm.tithiHi)
        assertEquals("पूर्णिमा", all.first { it.id == "guru_purnima" }.tithiHi)
        // sorted by date, kind
        assertEquals(all, all.sortedWith(compareBy({ it.date }, { it.kind.ordinal })))
    }

    @Test fun upcomingAcrossYearBoundary() {
        val today = d("2026-12-20")
        val up = repo.upcoming("delhi", today, 30, "DL")
        val end = d("2027-01-18")
        assertTrue(up.any { it.date.year == 2027 && it.period == null }, "January 2027 rows")
        assertTrue(up.any { it.kind == EventKind.EKADASHI && it.date == d("2027-01-03") })
        assertTrue(up.any { it.kind == EventKind.GAND_MOOL }, "gand mool")
        assertTrue(up.any { it.kind == EventKind.PANCHAK }, "panchak")
        assertTrue(up.any { it.kind == EventKind.GAND_MOOL && it.date.year == 2027 })
        for (e in up) {
            if (e.period == null) assertTrue(e.date in today..end, "${e.id} ${e.date}")
            else assertTrue(e.date <= end && e.endDate >= today, "${e.id} ${e.date}..${e.endDate}")
        }
        // sorted (periods that began earlier sort on `today`)
        val keys = up.map { (if (it.date < today) today else it.date) to it.kind.ordinal }
        assertEquals(keys, keys.sortedWith(compareBy({ it.first }, { it.second })))
        // no duplicate periods from the two year files
        val periods = up.filter { it.period != null }
        assertEquals(periods.size, periods.map { "${it.kind}${it.date}${it.period}" }.toSet().size)
        // regional rows only for the chosen state
        assertTrue(up.filter { it.kind == EventKind.REGIONAL }.all { "DL" in it.states!! })
    }

    @Test fun upcomingStopsAtDataEnd() {
        val up = repo.upcoming("delhi", d("2030-12-20"), 30, null)
        assertTrue(up.isNotEmpty())
        assertTrue(up.filter { it.period == null }.all { it.date <= d("2030-12-31") })
        assertTrue(repo.upcoming("delhi", d("2031-02-01"), 30, null).isEmpty())
    }

    @Test fun periodStartingInPreviousYearOrSpanningDays() {
        // a panchak runs ~5 days: the day view shows it on each day it touches
        val pk = repo.events("delhi", d("2027-01-01"), d("2027-01-31"), null, includePeriods = true)
            .first { it.kind == EventKind.PANCHAK }
        assertTrue(pk.endDate > pk.date)
        var x = pk.date.plusDays(1)
        while (x < pk.endDate) {
            assertTrue(repo.day("delhi", x, null).periods.any { it.kind == EventKind.PANCHAK && it.date == pk.date }, "$x")
            x = x.plusDays(1)
        }
        // events() with includePeriods picks up a period that began before the window
        val mid = pk.date.plusDays(2)
        assertTrue(repo.events("delhi", mid, mid, null, includePeriods = true).any { it.kind == EventKind.PANCHAK })
        assertFalse(repo.events("delhi", mid, mid, null).any { it.kind == EventKind.PANCHAK })
        // gand mool carries its nakshatras
        val gm = repo.events("delhi", d("2027-01-01"), d("2027-01-31"), null, includePeriods = true).first { it.kind == EventKind.GAND_MOOL }
        assertTrue(gm.noteHi!!.contains(","))
    }
}
