package com.devmandir.app.panchang

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The daily panchang table must not list the same tithi / nakshatra / yoga / karana twice, or on two days. */
class DayRowsTest {
    private val repo = TestData.repo

    private fun rows(d: DayPanchang) = mapOf(
        "tithi" to d.dayRows(d.tithis), "nakshatra" to d.dayRows(d.nakshatras),
        "yoga" to d.dayRows(d.yogas), "karana" to d.dayRows(d.karanas),
    )

    /** Absolute end (epoch minutes) identifies one occurrence of a limb across days. */
    private fun key(d: DayPanchang, s: NamedSpan) = s.name to s.end?.let { d.date.toEpochDay() * 1440 + it }

    @Test fun noDuplicateRowsInADayOrAcrossDays() {
        for (city in listOf("delhi", "jammu", "varanasi")) {
            val r = repo.range(city)
            var date = maxOf(r.start, LocalDate.of(2026, 11, 1))
            val last = minOf(r.endInclusive, date.plusDays(400))
            var prev: DayPanchang? = null
            while (date < last) {
                val d = repo.day(city, date, null)
                for ((limb, list) in rows(d)) {
                    assertTrue(list.isNotEmpty(), "$city $date $limb empty")
                    val keys = list.map { key(d, it) }
                    assertEquals(keys.size, keys.toSet().size, "$city $date $limb listed twice: $list")
                    // the first row is the one running at sunrise (not one that ended exactly at sunrise)
                    list.first().end?.let { assertTrue(it > d.sunrise, "$city $date $limb first row ended at sunrise: ${list.first()}") }
                    // every row after the first ends before the next sunrise
                    list.drop(1).forEach { assertTrue(it.end!! <= d.nextSunrise, "$city $date $limb $it runs past next sunrise") }
                    // a row shown yesterday (other than one running through both sunrises) is not shown again today
                    prev?.let { p ->
                        val y = rows(p).getValue(limb).map { key(p, it) }.toSet()
                        val again = keys.drop(1).filter { it in y }
                        assertTrue(again.isEmpty(), "$city $date $limb repeats yesterday's rows $again")
                        val firstToday = keys.first()
                        if (firstToday in y) {
                            // allowed only when it was yesterday's sunrise limb and runs through today's sunrise
                            assertEquals(firstToday, y.first(), "$city $date $limb")
                        }
                    }
                }
                prev = d; date = date.plusDays(1)
            }
        }
    }

    @Test fun nov22JammuMatchesPrototypeTable() {
        // prototype daily panchang, Jammu 22 Nov 2026: tithi त्रयोदशी 26:36, yoga व्यतिपात 23:28 only,
        // karana कौलव 15:51 and the next one 26:36.
        val d = repo.day("jammu", LocalDate.of(2026, 11, 22), null)
        assertEquals(listOf("शुक्ल त्रयोदशी"), d.dayRows(d.tithis).map { it.name })
        assertEquals(listOf("व्यतिपात"), d.dayRows(d.yogas).map { it.name })
        assertEquals(2, d.dayRows(d.karanas).size)
    }
}
