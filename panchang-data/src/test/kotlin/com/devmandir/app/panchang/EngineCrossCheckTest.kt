package com.devmandir.app.panchang

import com.devmandir.app.panchang.TestData.assertTime
import java.io.File
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Repository output vs the kundli-engine itself (day_panchang, dumped by tools/dump_engine_fixture.py
 * into src/test/resources/engine_fixture.json), and vs Drik Panchang reference files.
 */
class EngineCrossCheckTest {
    private val repo = TestData.repo

    @Suppress("UNCHECKED_CAST")
    private val fixture: List<Map<String, Any?>> by lazy {
        val text = javaClass.getResource("/engine_fixture.json")!!.readText()
        (MiniJson.parse(text) as Map<String, Any?>)["days"] as List<Map<String, Any?>>
    }

    @Suppress("UNCHECKED_CAST")
    @Test fun engineDays() {
        assertTrue(fixture.size >= 10)
        for (f in fixture) {
            val date = LocalDate.parse(f["date"] as String)
            val p = repo.day(f["city"] as String, date, null)
            val w = "${f["city"]} $date"
            assertEquals(f["vara"], p.varaHi, w)
            assertTime(f["sunrise"] as String, p.sunrise, date, "$w sunrise")
            assertTime(f["sunset"] as String, p.sunset, date, "$w sunset")
            assertTime(f["next_sunrise"] as String, p.nextSunrise, date, "$w next sunrise")
            assertTime(f["moonrise"] as String?, p.moonrise, date, "$w moonrise")
            assertTime(f["moonset"] as String?, p.moonset, date, "$w moonset")
            fun spans(key: String, actual: List<NamedSpan>) {
                val exp = f[key] as List<List<String>>
                assertEquals(exp.size, actual.size, "$w $key count")
                exp.zip(actual).forEach { (e, a) ->
                    assertEquals(e[0], a.name, "$w $key name")
                    assertTime(e[1], a.start, date, "$w $key ${e[0]} start")
                    assertTime(e[2], a.end, date, "$w $key ${e[0]} end")
                }
            }
            spans("tithi", p.tithis)
            spans("nakshatra", p.nakshatras)
            spans("yoga", p.yogas)
            spans("choghadiya", p.choghadiyaDay + p.choghadiyaNight)
            spans("hora", p.horaDay + p.horaNight)
            fun span(key: String, s: Span?) {
                val e = f[key] as List<String>?
                if (e == null) { assertEquals(null, s, "$w $key"); return }
                assertTime(e[0], s!!.start, date, "$w $key start"); assertTime(e[1], s.end, date, "$w $key end")
            }
            span("rahu_kaal", p.rahuKaal); span("yamaganda", p.yamaganda); span("gulika", p.gulika)
            span("abhijit", p.abhijit); span("brahma", p.brahmaMuhurta)
        }
    }

    private fun drik(name: String): File =
        System.getenv("DRIK_DIR")?.let { File(it, name) }
            ?: File(javaClass.getResource("/drik/$name")!!.toURI())   // copies of engine_src/tests/drik_festivals

    /** Drik 2027 ekadashi list (New Delhi, Mumbai): smarta date, and the alt (gauna/vaishnava) date in noteHi. */
    @Suppress("UNCHECKED_CAST")
    @Test fun drikEkadashi2027() {
        for ((city, file) in listOf("delhi" to "ekadashi_2027_new_delhi.json", "mumbai" to "ekadashi_2027_mumbai.json")) {
            val rows = (MiniJson.parse(drik(file).readText()) as Map<String, Any?>)["rows"] as List<Map<String, Any?>>
            val ours = repo.events(city, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 12, 31), null)
                .filter { it.kind == EventKind.EKADASHI }
            assertEquals(rows.size, ours.size, "$city ekadashi count")
            rows.zip(ours).forEach { (d, e) ->
                assertEquals(LocalDate.parse(d["smarta"] as String), e.date, "$city ${d["name"]}")
                val alt = d["alt"] as String?
                if (alt == null) assertEquals(null, e.noteHi, "$city ${d["name"]} note")
                else assertTrue(e.noteHi!!.contains(alt), "$city ${d["name"]} alt $alt in '${e.noteHi}'")
                assertEquals("एकादशी", e.tithiHi)
                assertTrue(e.parana != null)
            }
        }
        // Drik parana, Pausha Putrada Ekadashi 2027 (fast 18 Jan): 19 Jan 13:35 - 15:42
        val pp = repo.events("delhi", LocalDate.of(2027, 1, 18), LocalDate.of(2027, 1, 18), null).first { it.kind == EventKind.EKADASHI }
        assertEquals("13:35 (कल)", TimeFmt.label(pp.parana!!.start))
        assertEquals("15:42 (कल)", TimeFmt.label(pp.parana!!.end))
    }

    /** Drik festival dates 2027 New Delhi (55 rows) through events(). */
    @Suppress("UNCHECKED_CAST")
    @Test fun drikFestivals2027() {
        val dates = (MiniJson.parse(drik("festivals_2027_new_delhi.json").readText()) as Map<String, Any?>)["dates"] as Map<String, String>
        // every state's view (some festivals are state-limited, e.g. kajari teej not in DL)
        val ours = (repo.states().map { it.code } + listOf<String?>(null)).flatMap { st ->
            repo.events("delhi", LocalDate.of(2027, 1, 1), LocalDate.of(2027, 12, 31), st)
        }.filter { it.kind == EventKind.FESTIVAL }.distinct().groupBy { it.id }
        var n = 0
        for ((id, d) in dates) {
            assertEquals(LocalDate.parse(d), ours[id]?.first()?.date, id); n++
        }
        assertTrue(n >= 50)
    }

    /** Drik panchak 2027 New Delhi: start and end within 1 minute. */
    @Suppress("UNCHECKED_CAST")
    @Test fun drikPanchak2027() {
        val ref = (MiniJson.parse(drik("panchak_gandmool_new_delhi.json").readText()) as Map<String, Any?>)["panchak_2027"] as List<List<String>>
        val ours = repo.events("delhi", LocalDate.of(2027, 1, 1), LocalDate.of(2027, 12, 31), null, includePeriods = true)
            .filter { it.kind == EventKind.PANCHAK && it.date.year == 2027 }
        assertEquals(ref.size, ours.size)
        ref.zip(ours).forEach { (r, e) ->
            val s = TestData.isoToMins(r[0], e.date); val en = TestData.isoToMins(r[1], e.date)
            assertTrue(Math.abs(s - e.period!!.start) <= 1, "panchak ${r[0]} vs ${e.date} ${TimeFmt.label(e.period!!.start)}")
            assertTrue(Math.abs(en - e.period!!.end) <= 1, "panchak end ${r[1]}")
            assertTrue(e.nameHi.endsWith("पंचक"))
        }
    }
}
