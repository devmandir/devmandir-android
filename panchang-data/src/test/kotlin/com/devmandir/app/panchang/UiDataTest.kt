package com.devmandir.app.panchang

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Fields added for the UI: lagna table, indices, gujarati samvat, data info, star time, pada syllables. */
class UiDataTest {
    private val repo = TestData.repo

    @Test fun lagnaTableFromRecord() {
        // varanasi 14 Dec 2026: record [61..75] = 7, 2690, 271, 408, ..., 1708
        val d = repo.day("varanasi", LocalDate.of(2026, 12, 14), null)
        assertEquals(12, d.lagnas.size)
        assertEquals("वृश्चिक", d.lagnas[0].name)
        assertEquals(7, d.lagnas[0].index)
        assertEquals(271, d.lagnas[0].start)
        assertEquals(408, d.lagnas[0].end)
        assertEquals("धनु", d.lagnas[1].name)
        assertEquals("तुला", d.lagnas[11].name)
        assertEquals(1708, d.lagnas[11].end)
        assertEquals(2690, d.lagnaAtSunriseDeg100)
    }

    @Test fun lagnaShapeEveryDayOfAYear() {
        var date = LocalDate.of(2027, 1, 1)
        while (date.year == 2027) {
            val d = repo.day("delhi", date, null)
            val l = d.lagnas
            assertEquals(12, l.size, "$date")
            assertTrue(l[0].start!! <= d.sunrise && d.sunrise < l[0].end!!, "$date: first lagna holds sunrise")
            for (k in 1 until 12) {
                assertEquals(l[k - 1].end, l[k].start, "$date: contiguous")
                assertEquals((l[0].index!! + k) % 12, l[k].index, "$date: sign order")
            }
            assertTrue(l[11].end!! <= d.nextSunrise, "$date: table ends before the next sunrise")
            assertTrue(d.lagnaAtSunriseDeg100 in 0 until 3000, "$date: degree")
            date = date.plusDays(1)
        }
    }

    @Test fun indicesSamvatAndInfo() {
        val d = repo.day("varanasi", LocalDate.of(2026, 12, 14), null)
        assertTrue(d.tithis.all { it.index in 1..30 })
        assertTrue(d.nakshatras.all { it.index in 0..26 })
        assertTrue(d.nakshatraPadas.all { it.index in 1..4 })
        assertTrue(d.karanas.all { it.index in 0..10 })
        assertTrue(d.moonSigns.all { it.index in 0..11 })
        assertEquals(2083, d.gujaratiSamvat.year)
        assertTrue(d.sunNakshatraIndex in 0..26 && d.sunNakshatraPada in 1..4)
        val info = repo.dataInfo()
        assertEquals("2026-12-13", info.generated)
        assertTrue(info.engine.isNotBlank())
        assertEquals(2, info.companionVersion)
    }

    @Test fun starNotation() {
        assertEquals("06:58", TimeFmt.star(418))
        assertEquals("26:36*", TimeFmt.star(1596))
        assertEquals("24:00*", TimeFmt.star(1440))
        assertEquals("47:59*", TimeFmt.star(2879))
        assertEquals("07:14 (परसों)", TimeFmt.star(1874 + 1440))
        assertEquals("23:10 (पिछला दिन)", TimeFmt.star(-50))
        assertEquals("22:34 – 24:17*", TimeFmt.starSpan(Span(1354, 1457)))
    }

    @Test fun padaSyllables() {
        assertEquals(108, NakshatraPada.size)
        assertEquals("चे", NakshatraPada.syllable(0, 2))
        assertEquals("खे", NakshatraPada.syllable(21, 3))
        assertEquals("ची", NakshatraPada.syllable(26, 4))
        assertNull(NakshatraPada.syllable(27, 1))
        assertNull(NakshatraPada.syllable(0, 5))
        assertNotNull(NakshatraPada.syllable(13, 1))
    }

    @Test fun momentSpans() {
        assertTrue(NamedSpan("x", 600, 600).isMoment)
        assertTrue(!NamedSpan("x", 600, 610).isMoment)
        assertTrue(!NamedSpan("x", null, null).isMoment)
    }
}
