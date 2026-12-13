package com.devmandir.app.panchang

import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TimeFmtTest {
    @Test fun formats() {
        assertEquals("06:58", TimeFmt.hhmm(418))
        assertEquals("00:00", TimeFmt.hhmm(0))
        assertEquals("07:14", TimeFmt.hhmm(1874))
        assertEquals("23:10", TimeFmt.hhmm(-50))
        assertEquals("06:58", TimeFmt.label(418))
        assertEquals("07:14 (कल)", TimeFmt.label(1874))
        assertEquals("23:10 (पिछला दिन)", TimeFmt.label(-50))
        assertEquals("07:14 (परसों)", TimeFmt.label(1874 + 1440))
        assertEquals("—", TimeFmt.label(null))
        assertEquals("6:58 AM", TimeFmt.hhmm12(418))
        assertEquals("5:30 PM", TimeFmt.hhmm12(1050))
        assertEquals("12:00 AM", TimeFmt.hhmm12(0))
        assertEquals("12:05 PM", TimeFmt.hhmm12(725))
        assertEquals("06:58 – 07:14 (कल)", TimeFmt.span(Span(418, 1874)))
    }

    @Test fun wednesdayAbhijitNullAndNextDayMarker() {
        val repo = TestData.repo
        var d = LocalDate.of(2027, 1, 1)
        var wed = 0; var nextDayMoonset = 0
        while (d.year == 2027) {
            val p = repo.day("delhi", d, null)
            if (d.dayOfWeek == DayOfWeek.WEDNESDAY) { assertNull(p.abhijit, "$d"); wed++ } else assertNotNull(p.abhijit, "$d")
            val ms = p.moonset
            if (ms != null && ms >= 1440) {
                assertTrue(TimeFmt.label(ms).endsWith(" (कल)"), TimeFmt.label(ms)); nextDayMoonset++
            }
            d = d.plusDays(1)
        }
        assertEquals(52, wed)
        assertTrue(nextDayMoonset > 50)
        assertNull(repo.day("delhi", LocalDate.of(2027, 1, 6), null).abhijit)
    }
}
