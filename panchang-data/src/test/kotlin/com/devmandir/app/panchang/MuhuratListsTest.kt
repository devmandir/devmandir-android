package com.devmandir.app.panchang

import java.io.File
import java.time.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MuhuratListsTest {
    private val lists = MuhuratLists.parse(File(System.getenv("MUHURAT_LISTS") ?: "../app/src/main/assets/muhurat_lists.txt").readText())

    @Test fun coversTwoYears() {
        assertTrue(lists.covers(YearMonth.of(2026, 1)))
        assertTrue(lists.covers(YearMonth.of(2027, 12)))
        assertTrue(!lists.covers(YearMonth.of(2028, 1)))
        assertEquals(YearMonth.of(2027, 12), lists.lastMonth)
    }

    @Test fun everyKindHasEveryMonth() {
        for (k in Muhurat.kinds) for (y in 2026..2027) for (m in 1..12)
            assertTrue(lists.days(k.id, YearMonth.of(y, m)) != null, "${k.id} $y-$m")
    }

    @Test fun emptyMonthAndValues() {
        assertEquals(emptySet(), lists.days("vivah", YearMonth.of(2026, 8)))
        assertEquals(setOf(21, 22, 23, 24, 25, 26, 27, 29), lists.days("vivah", YearMonth.of(2026, 6)))
        assertNull(lists.days("vivah", YearMonth.of(2028, 3)))
    }
}
