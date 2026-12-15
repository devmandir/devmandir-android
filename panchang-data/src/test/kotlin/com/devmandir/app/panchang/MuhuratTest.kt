package com.devmandir.app.panchang

import java.io.File
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MuhuratTest {
    private val g = GocharData.parse(File(System.getenv("GOCHAR_JSON") ?: "../app/src/main/assets/gochar.json").readText())

    private fun days(kind: String, month: LocalDate): List<Int> {
        val k = Muhurat.kinds.first { it.id == kind }
        return (1..month.lengthOfMonth()).mapNotNull { n ->
            val d = TestData.repo.day("delhi", month.withDayOfMonth(n), null)
            if (Muhurat.ok(k, d, g.sign("Su", d.date), g)) n else null
        }
    }

    @Test fun gocharParses() {
        assertEquals(LocalDate.of(2025, 12, 1), g.firstDay)
        assertEquals(8, g.sign("Su", LocalDate.of(2026, 12, 20)))      // धनु after Dhanu sankranti (16 Dec)
        assertEquals(7, g.sign("Su", LocalDate.of(2026, 12, 15)))
        assertTrue(g.isAsta("Ju", LocalDate.of(2026, 7, 20)))
        assertFalse(g.isAsta("Ju", LocalDate.of(2026, 12, 1)))
        assertTrue(g.ingresses.size > 200)
    }

    @Test fun noVivahInKharmasOrChaturmas() {
        // Kharmas: Sun in Dhanu from 16 Dec 2026 to 14 Jan 2027.
        assertTrue(days("vivah", LocalDate.of(2026, 12, 1)).all { it < 16 })
        assertTrue(days("vivah", LocalDate.of(2026, 8, 1)).isEmpty())
        // Every day of a published 2026 list (smartpuja.com, checked 15 Dec 2026) is found; the rules may
        // add a few more days, since lagna and local custom are not checked.
        assertTrue(days("vivah", LocalDate.of(2026, 11, 1)).containsAll(listOf(21, 24, 25, 26)))
        assertTrue(days("vivah", LocalDate.of(2026, 12, 1)).containsAll(listOf(2, 3, 4, 5, 6, 11, 12)))
        assertTrue(days("vivah", LocalDate.of(2026, 5, 1)).containsAll(listOf(1, 3, 5, 6, 7, 8, 13, 14)))
    }
}
