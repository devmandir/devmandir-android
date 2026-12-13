package com.devmandir.app.panchang

import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DataParseTest {
    private val repo = TestData.repo

    @Test fun indexCitiesStatesNames() {
        val cities = repo.cities()
        assertEquals(34, cities.size)
        val v = repo.city("varanasi")!!
        assertEquals("वाराणसी", v.nameHi)
        assertEquals("वाराणसी, उत्तर प्रदेश", v.placeHi)
        assertEquals("UP", v.state)
        assertEquals("नई दिल्ली", repo.city("delhi")!!.nameHi)
        assertTrue(cities.all { it.nameHi != it.id && it.placeHi.startsWith(it.nameHi) }, "every city has a Hindi name")
        assertTrue(repo.states().size >= 36)
        val codes = repo.states().map { it.code }.toSet()
        assertTrue(cities.all { it.state in codes }, "every city's default state is in the state list")
        assertTrue(repo.states().any { it.code == "TN" && it.nameHi == "तमिलनाडु" })
        assertEquals(LocalDate.of(2026, 1, 1)..LocalDate.of(2030, 12, 31), repo.range("delhi"))
    }

    @Test fun nearestCity() {
        assertEquals("varanasi", repo.nearestCity(25.30, 83.00).id)
        assertEquals("bengaluru", repo.nearestCity(12.97, 77.59).id)
        assertEquals("mumbai", repo.nearestCity(19.2, 72.9).id)       // Thane-ish
        assertEquals("chennai", repo.nearestCity(13.0, 80.1).id)
    }

    @Test fun errors() {
        assertFailsWith<PanchangDataException> { repo.day("delhi", LocalDate.of(2031, 1, 1), null) }
        assertFailsWith<PanchangDataException> { repo.day("delhi", LocalDate.of(2025, 12, 31), null) }
        assertFailsWith<PanchangDataException> { repo.day("atlantis", LocalDate.of(2027, 1, 1), null) }
        assertFailsWith<PanchangDataException> { repo.range("atlantis") }
        // a year listed in index.json whose file is missing
        val base = folderOpener(TestData.dir)
        val broken = AssetPanchangRepository({ name ->
            if (name == "delhi_2027.json") throw java.io.FileNotFoundException(name) else base(name)
        })
        val e = assertFailsWith<PanchangDataException> { broken.day("delhi", LocalDate.of(2027, 5, 1), null) }
        assertTrue("delhi_2027.json" in e.message!!)
        // broken JSON
        val bad = AssetPanchangRepository({ name ->
            if (name == "delhi_2027_x.json") "{\"d\": [1,2".byteInputStream() else base(name)
        })
        assertFailsWith<PanchangDataException> { bad.events("delhi", LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31), null) }
    }

    /** Every city-year file (34 x 5 x 2) parses; first and last day of every year work. */
    @Test fun parseEveryFile() {
        val r = AssetPanchangRepository(folderOpener(TestData.dir), cacheFiles = 2)
        var files = 0
        for (c in r.cities()) {
            assertEquals(listOf(2026, 2027, 2028, 2029, 2030), c.years, c.id)
            for (y in c.years) {
                val first = r.day(c.id, LocalDate.of(y, 1, 1), c.state)
                val last = r.day(c.id, LocalDate.of(y, 12, 31), c.state)
                files += 2
                assertEquals(LocalDate.of(y, 12, 31).dayOfYear, if (y % 4 == 0) 366 else 365)
                checkDay(first); checkDay(last)
                val ev = r.events(c.id, LocalDate.of(y, 1, 1), LocalDate.of(y, 12, 31), c.state, includePeriods = true)
                assertTrue(ev.count { it.kind == EventKind.EKADASHI } in 24..26, "${c.id} $y ekadashis")
                assertTrue(ev.count { it.kind == EventKind.FESTIVAL } >= 30, "${c.id} $y festivals")
                assertTrue(ev.any { it.kind == EventKind.GAND_MOOL } && ev.any { it.kind == EventKind.PANCHAK })
            }
        }
        assertEquals(340, files)
    }

    /** Every date of the whole range for two cities; all cities on a few dates. */
    @Test fun everyDayTwoCities() {
        for (id in listOf("delhi", "chennai")) {
            val range = repo.range(id)
            var d = range.start; var n = 0
            while (d <= range.endInclusive) { checkDay(repo.day(id, d, null)); d = d.plusDays(1); n++ }
            assertEquals(1826, n)
        }
        for (c in repo.cities()) for (ds in listOf("2026-03-04", "2027-10-29", "2028-02-29", "2029-06-21", "2030-11-11")) {
            checkDay(repo.day(c.id, LocalDate.parse(ds), c.state))
        }
    }

    private fun checkDay(p: DayPanchang) {
        val w = "${p.city.id} ${p.date}"
        val vara = listOf("सोमवार", "मंगलवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार", "रविवार")
        assertEquals(vara[p.date.dayOfWeek.value - 1], p.varaHi, w)
        assertTrue(p.sunrise in 240..480 && p.sunset in 960..1230 && p.nextSunrise in 1680..1920, "$w sun times")
        for (l in listOf(p.tithis, p.nakshatras, p.yogas, p.karanas, p.moonSigns)) {
            assertTrue(l.isNotEmpty(), "$w limb list")
            val s0 = l.first()
            assertTrue((s0.start ?: Int.MIN_VALUE) <= p.sunrise && (s0.end ?: Int.MAX_VALUE) >= p.sunrise, "$w first limb at sunrise") // equal: ends within sunrise's minute
            l.zipWithNext().forEach { (a, b) -> assertEquals(a.end, b.start, "$w limb chain") }
            assertTrue((l.last().end ?: Int.MAX_VALUE) >= p.nextSunrise, "$w last limb reaches next sunrise")
            assertTrue(l.all { it.name.isNotBlank() })
        }
        val t0 = p.tithis.first().name
        assertTrue(t0 in setOf("पूर्णिमा", "अमावस्या") || t0.startsWith(p.pakshaHi + " "), "$w paksha")
        assertTrue(p.nakshatraPadas.all { it.name.isNotBlank() && it.detail!!.startsWith("पद ") }, "$w padas")
        fun chain(l: List<NamedSpan>, from: Int, to: Int, n: Int) {
            assertEquals(n, l.size, w)
            assertEquals(from, l.first().start, w); assertEquals(to, l.last().end, w)
            l.zipWithNext().forEach { (a, b) -> assertEquals(a.end, b.start, w) }
            l.forEach { assertTrue(it.start!! < it.end!!, "$w slot order") }
        }
        chain(p.choghadiyaDay, p.sunrise, p.sunset, 8); chain(p.choghadiyaNight, p.sunset, p.nextSunrise, 8)
        chain(p.horaDay, p.sunrise, p.sunset, 12); chain(p.horaNight, p.sunset, p.nextSunrise, 12)
        assertTrue((p.choghadiyaDay + p.choghadiyaNight).all { c ->
            c.good == (c.name in setOf("अमृत", "शुभ", "लाभ", "चर")) && c.detail != null }, "$w choghadiya quality")
        assertTrue(p.horaDay.first().name == horaOfWeekday(p.date.dayOfWeek), "$w first hora = day lord")
        assertEquals(p.date.dayOfWeek == DayOfWeek.WEDNESDAY, p.abhijit == null, "$w abhijit on wednesday")
        assertTrue(p.brahmaMuhurta.end < p.sunrise && p.brahmaMuhurta.end - p.brahmaMuhurta.start in 35..62, "$w brahma")
        assertTrue(p.rahuKaal.start >= p.sunrise && p.rahuKaal.end <= p.sunset, "$w rahu")
        assertTrue(p.masaPurnimantaHi.isNotBlank() && p.vikramSamvat.year in 2082..2088 && p.shakaSamvat.year in 1947..1953, w)
        assertTrue(p.ayanaHi in setOf("उत्तरायण", "दक्षिणायन"), w)
        assertTrue(p.panchakaRahita.isNotEmpty() && p.panchakaRahita.all { (it.good == true) == (it.name == "शुभ") }, w)
        assertTrue(p.periods.all { it.kind == EventKind.GAND_MOOL || it.kind == EventKind.PANCHAK })
        assertTrue(p.sunNakshatraHi.contains("(पद "), w)
    }

    // Monday..Sunday -> lord of the first hora
    private fun horaOfWeekday(d: DayOfWeek) =
        listOf("चन्द्र", "मंगल", "बुध", "गुरु", "शुक्र", "शनि", "सूर्य")[d.value - 1]
}
