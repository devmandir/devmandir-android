package com.devmandir.app.panchang

import java.io.IOException
import java.time.LocalDate

/**
 * [PanchangRepository] over the engine's precomputed files (index.json, <city>_<year>.json,
 * <city>_<year>_x.json; format: kundli-engine/app_data/APP_DATA_FORMAT.md). Nothing is calculated
 * here except picking, naming, filtering and sorting.
 *
 * Files are parsed lazily and kept in a small LRU ([cacheFiles] parsed files, default 6 = three
 * city-years with both files; a day file is ~133 KB, a companion ~310 KB). Thread-safe.
 *
 * Conventions worth knowing in the UI:
 *  - Choghadiya quality: अमृत, शुभ, लाभ good = true (detail "शुभ"); चर good = true but detail
 *    "सामान्य" (neutral, usable for travel); रोग, काल, उद्वेग good = false (detail "अशुभ").
 *  - Hora: name = planet lord; good = null (the data has no quality for hora).
 *  - Panchaka rahita: name from x.panchaka_hi ("शुभ", "मृत्यु", "अग्नि", "राज", "चोर", "रोग"),
 *    good = true only for "शुभ"; detail "पंचक" for the others.
 *  - CalendarEvent.muhurat for rows that give one moment (`{"at": m}`, e.g. sankashti moonrise) and
 *    parana for `{"after": m}` (janmashtami) are Span(m, m): start == end means "at / after this time".
 *  - Ekadashi: date = display.date (smarta); when display.alt_date is set, noteHi = display.note_hi.
 *  - Gand mool: noteHi = its nakshatras, e.g. "आश्लेषा, मघा".
 *  - Periods keep date = their start date (minutes in `period` are from that date's midnight); in
 *    events()/upcoming() a period that began before `from` sorts as if on `from` (like the engine's
 *    periods.upcoming(), which shows such rows on the first day).
 *  - CalendarEvent.id is the engine's id and is NOT unique (every ekadashi is "ekadashi", every period
 *    "gand_mool"/"panchak"); use id + date + name as a list key.
 */
class AssetPanchangRepository(
    private val open: FileOpener,
    private val cacheFiles: Int = 6,
) : PanchangRepository {

    // ------------------------------------------------------------------ index

    private class Index(
        val cities: List<City>,
        val states: List<StateInfo>,
        val tithi: List<String>, val paksha: List<String>, val nakshatra: List<String>,
        val yoga: List<String>, val karana: List<String>, val rashi: List<String>, val vara: List<String>,
        val choghadiya: List<String>, val hora: List<String>,
        val masa: List<String>, val samvatsara: List<String>, val ritu: List<String>,
        val specialYoga: List<String>, val panchaka: List<String>, val disha: List<String>,
        val info: DataInfo,
    )

    @Volatile private var indexCache: Index? = null

    private fun index(): Index {
        indexCache?.let { return it }
        synchronized(this) {
            indexCache?.let { return it }
            val root = readJson("index.json").asMap("index.json")
            fun strs(m: Map<String, Any?>, k: String): List<String> =
                (m[k] as? List<*>)?.map { it as String } ?: throw PanchangDataException("index.json: missing table '$k'")
            val x = root["x"].asMap("index.json x")
            val cities = (root["cities"] as? List<*> ?: throw PanchangDataException("index.json: no cities")).map {
                val c = it.asMap("index.json city")
                val id = c["id"] as String
                val (nameHi, placeHi) = CityNames.of(id)
                City(
                    id = id, nameHi = nameHi, placeHi = placeHi,
                    lat = (c["lat"] as Number).toDouble(), lon = (c["lon"] as Number).toDouble(),
                    years = (c["years"] as List<*>).map { y -> (y as Number).toInt() }.sorted(),
                    state = c["state"] as? String ?: "",
                )
            }
            val states = (root["states"] as? List<*>).orEmpty().map {
                val s = it.asMap("index.json state")
                StateInfo(s["code"] as String, s["name"] as String, s["name_hi"] as String,
                    s["zone"] as? String ?: "", s["zone_hi"] as? String ?: "")
            }
            val idx = Index(
                cities, states,
                strs(root, "tithi"), strs(root, "paksha"), strs(root, "nakshatra"), strs(root, "yoga"),
                strs(root, "karana"), strs(root, "rashi"), strs(root, "vara"), strs(root, "choghadiya"),
                strs(root, "hora"),
                strs(x, "masa"), strs(x, "samvatsara"), strs(x, "ritu"), strs(x, "special_yoga_hi"),
                strs(x, "panchaka_hi"), strs(x, "disha"),
                DataInfo(
                    generated = root["gen"] as? String ?: "",
                    engine = root["engine"] as? String ?: "",
                    formatVersion = (root["v"] as? Number)?.toInt() ?: 0,
                    companionVersion = (root["xv"] as? Number)?.toInt() ?: 0,
                ),
            )
            if (idx.tithi.size < 16 || idx.nakshatra.size != 27 || idx.choghadiya.size != 7 || idx.hora.size != 7)
                throw PanchangDataException("index.json: unexpected table sizes")
            indexCache = idx
            return idx
        }
    }

    // ------------------------------------------------------------------ file cache

    private class V1Year(val days: List<List<Any?>>)
    private class XYear(val days: List<List<Any?>>, val events: List<CalendarEvent>, val periods: List<CalendarEvent>)

    private val cache = object : LinkedHashMap<String, Any>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Any>?) = size > cacheFiles
    }

    private fun readJson(name: String): Any? {
        val text = try {
            open(name).use { it.readBytes().toString(Charsets.UTF_8) }
        } catch (e: IOException) {
            throw PanchangDataException("Panchang data file missing or unreadable: $name", e)
        }
        return try { MiniJson.parse(text) } catch (e: PanchangDataException) {
            throw PanchangDataException("Panchang data file broken: $name (${e.message})", e)
        }
    }

    private fun <T : Any> cached(name: String, load: () -> T): T {
        synchronized(cache) {
            @Suppress("UNCHECKED_CAST")
            (cache[name] as T?)?.let { return it }
        }
        val v = load()   // parse outside the lock; a rare double parse is harmless
        synchronized(cache) { cache[name] = v }
        return v
    }

    private fun checkYear(city: City, year: Int) {
        if (year !in city.years)
            throw PanchangDataException("No panchang data for ${city.id} in $year (data years: ${city.years.joinToString()})")
    }

    private fun v1Year(city: City, year: Int): V1Year {
        checkYear(city, year)
        val name = "${city.id}_$year.json"
        return cached(name) {
            val root = readJson(name).asMap(name)
            @Suppress("UNCHECKED_CAST")
            val days = root["d"] as? List<List<Any?>> ?: throw PanchangDataException("$name: no 'd'")
            if (days.size != LocalDate.of(year, 1, 1).lengthOfYear())
                throw PanchangDataException("$name: ${days.size} days")
            V1Year(days)
        }
    }

    private fun xYear(city: City, year: Int): XYear {
        checkYear(city, year)
        val name = "${city.id}_${year}_x.json"
        return cached(name) {
            val root = readJson(name).asMap(name)
            @Suppress("UNCHECKED_CAST")
            val days = root["d"] as? List<List<Any?>> ?: throw PanchangDataException("$name: no 'd'")
            if (days.size != LocalDate.of(year, 1, 1).lengthOfYear())
                throw PanchangDataException("$name: ${days.size} days")
            val idx = index()
            val events = (root["f"] as? List<*>).orEmpty().mapNotNull { rowToEvent(it.asMap(name), idx) }
            val periods = (root["p"] as? List<*>).orEmpty().mapNotNull { periodToEvent(it.asMap(name), idx) }
            XYear(days, events, periods)
        }
    }

    // ------------------------------------------------------------------ rows

    private fun rowToEvent(r: Map<String, Any?>, idx: Index): CalendarEvent? {
        val kind = when (r["kind"]) {
            "festival" -> EventKind.FESTIVAL
            "ekadashi" -> EventKind.EKADASHI
            "vrat" -> EventKind.VRAT
            "regional" -> EventKind.REGIONAL
            else -> return null           // unknown kind from a newer data set: skip, don't crash
        }
        val rowDate = LocalDate.parse(r["date"] as String)
        val display = r["display"] as? Map<*, *>
        val date = if (kind == EventKind.EKADASHI) (display?.get("date") as? String)?.let(LocalDate::parse) ?: rowDate else rowDate
        val shift = ((rowDate.toEpochDay() - date.toEpochDay()) * 1440).toInt()   // row minutes -> display date minutes
        fun span(v: Any?): Span? {
            val m = v as? Map<*, *> ?: return null
            val s = (m["start"] as? Number)?.toInt()
            val e = (m["end"] as? Number)?.toInt()
            if (s != null && e != null) return Span(s + shift, e + shift)
            val at = ((m["at"] ?: m["after"]) as? Number)?.toInt() ?: return null
            return Span(at + shift, at + shift)
        }
        val tithiObj = r["tithi"] as? Map<*, *>
        val tithiHi = (tithiObj?.get("t") as? Number)?.toInt()?.let { tithiPlain(it, idx) }
            ?: if (kind == EventKind.EKADASHI) idx.tithi[10] else null
        val note = if (kind == EventKind.EKADASHI && display?.get("alt_date") != null) display["note_hi"] as? String else null
        @Suppress("UNCHECKED_CAST")
        val states = (r["states"] as? List<String>)
        return CalendarEvent(
            id = r["id"] as? String ?: "",
            kind = kind,
            nameHi = r["name_hi"] as? String ?: r["name"] as? String ?: "",
            name = r["name"] as? String ?: "",
            date = date,
            states = states,
            muhurat = span(r["muhurat"]),
            parana = span(r["parana"]),
            noteHi = note,
            tithiHi = tithiHi,
            masaHi = r["masa_purnimanta_hi"] as? String,
            adhika = r["adhika"] == true,
        )
    }

    private fun periodToEvent(r: Map<String, Any?>, idx: Index): CalendarEvent? {
        val kind = when (r["kind"]) {
            "gand_mool" -> EventKind.GAND_MOOL
            "panchak" -> EventKind.PANCHAK
            else -> return null
        }
        val s = (r["start"] as? Number)?.toInt() ?: return null
        val e = (r["end"] as? Number)?.toInt() ?: return null
        val naks = (r["nakshatras"] as? List<*>)?.mapNotNull { n ->
            ((n as? Map<*, *>)?.get("i") as? Number)?.toInt()?.let { idx.nakshatra.getOrNull(it) }
        }
        return CalendarEvent(
            id = r["id"] as? String ?: r["kind"] as String,
            kind = kind,
            nameHi = r["name_hi"] as? String ?: "",
            name = r["name"] as? String ?: "",
            date = LocalDate.parse(r["date"] as String),
            states = null,
            period = Span(s, e),
            noteHi = naks?.takeIf { it.isNotEmpty() }?.joinToString(", "),
        )
    }

    private fun visible(e: CalendarEvent, stateCode: String?): Boolean =
        e.states == null || (stateCode != null && stateCode in e.states)

    private fun absMin(date: LocalDate, m: Int): Long = date.toEpochDay() * 1440 + m

    private fun periodKey(e: CalendarEvent) = "${e.kind}|${e.date}|${e.period?.start}|${e.period?.end}"

    private fun sortKeyDate(e: CalendarEvent, from: LocalDate) = if (e.period != null && e.date < from) from else e.date

    // ------------------------------------------------------------------ PanchangRepository

    override fun cities(): List<City> = index().cities

    override fun states(): List<StateInfo> = index().states

    override fun dataInfo(): DataInfo = index().info

    override fun city(id: String): City? = index().cities.firstOrNull { it.id == id }

    private fun requireCity(id: String): City = city(id) ?: throw PanchangDataException("Unknown city '$id'")

    override fun nearestCity(lat: Double, lon: Double): City =
        index().cities.minByOrNull { greatCircleKm(lat, lon, it.lat, it.lon) }
            ?: throw PanchangDataException("index.json: no cities")

    override fun range(cityId: String): ClosedRange<LocalDate> {
        val c = requireCity(cityId)
        if (c.years.isEmpty()) throw PanchangDataException("No data years for $cityId")
        return LocalDate.of(c.years.first(), 1, 1)..LocalDate.of(c.years.last(), 12, 31)
    }

    override fun events(cityId: String, from: LocalDate, to: LocalDate, stateCode: String?,
                        includePeriods: Boolean): List<CalendarEvent> {
        val city = requireCity(cityId)
        if (to < from) return emptyList()
        val out = ArrayList<CalendarEvent>()
        val seen = HashSet<String>()
        val winStart = absMin(from, 0)
        val winEnd = absMin(to.plusDays(1), 0)
        for (y in from.year..to.year) {
            if (y !in city.years) continue          // outside the data: stop at the data's end
            val xy = xYear(city, y)
            xy.events.filterTo(out) { it.date >= from && it.date <= to && visible(it, stateCode) }
            if (includePeriods) for (p in xy.periods) {
                val sp = p.period ?: continue
                if (absMin(p.date, sp.start) < winEnd && absMin(p.date, sp.end) > winStart && seen.add(periodKey(p))) out.add(p)
            }
        }
        out.sortWith(compareBy<CalendarEvent>({ sortKeyDate(it, from) }, { it.kind.ordinal }, { it.period?.start ?: 0 }, { it.id }))
        return out
    }

    override fun upcoming(cityId: String, today: LocalDate, days: Int, stateCode: String?): List<CalendarEvent> =
        if (days <= 0) emptyList()
        else events(cityId, today, today.plusDays((days - 1).toLong()), stateCode, includePeriods = true)

    override fun day(cityId: String, date: LocalDate, stateCode: String?): DayPanchang {
        val idx = index()
        val city = requireCity(cityId)
        val y = date.year
        val i = date.dayOfYear - 1
        val v = v1Year(city, y).days[i]
        val xy = xYear(city, y)
        val x = xy.days[i]
        val where = "${city.id} $date"
        if (v.size != 79) throw PanchangDataException("$where: day record has ${v.size} values, expected 79")
        if (x.size < 19) throw PanchangDataException("$where: companion record has ${x.size} values, expected 19")

        fun n(k: Int): Int = (v[k] as? Number)?.toInt() ?: throw PanchangDataException("$where: value $k missing")
        fun nn(k: Int): Int? = (v[k] as? Number)?.toInt()
        fun xl(k: Int): List<Any?> = x[k] as? List<Any?> ?: throw PanchangDataException("$where: companion $k missing")
        fun xi(l: List<Any?>, k: Int): Int? = (l.getOrNull(k) as? Number)?.toInt()
        fun spanOf(l: List<Any?>, k: Int): Span? {
            val s = xi(l, k); val e = xi(l, k + 1)
            return if (s == null || e == null) null else Span(s, e)
        }
        fun need(s: Span?, what: String) = s ?: throw PanchangDataException("$where: $what missing")
        fun pairs(l: List<Any?>): List<Span> = (0 until l.size / 2).mapNotNull { spanOf(l, 2 * it) }
        fun triples(l: List<Any?>, name: (Int) -> String): List<NamedSpan> = (0 until l.size / 3).map {
            val k = xi(l, 3 * it) ?: -1
            NamedSpan(name(k), xi(l, 3 * it + 1), xi(l, 3 * it + 2), index = k)
        }
        fun table(t: List<String>, k: Int) = t.getOrNull(k) ?: throw PanchangDataException("$where: index $k outside table")

        val sunrise = n(13); val sunset = n(14)
        val nextSunrise = xi(xl(18), 0) ?: throw PanchangDataException("$where: next sunrise missing")

        val tithis = triples(xl(4)) { tithiFull(it, idx, where) }
        val nakshatras = triples(xl(5)) { table(idx.nakshatra, it) }
        val padas = (0 until xl(6).size / 3).map { k ->
            val l = xl(6)
            val s = xi(l, 3 * k + 1); val e = xi(l, 3 * k + 2)
            val t = s ?: e?.minus(1)
            val nak = nakshatras.firstOrNull { ns -> t != null && (ns.start ?: Int.MIN_VALUE) <= t && t < (ns.end ?: Int.MAX_VALUE) }
            NamedSpan(nak?.name ?: "", s, e, detail = "पद ${xi(l, 3 * k)}", index = xi(l, 3 * k))
        }
        val yogas = triples(xl(7)) { table(idx.yoga, it) }
        val karanas = triples(xl(8)) { table(idx.karana, it) }
        val moonSigns = triples(xl(9)) { table(idx.rashi, it) }

        // Choghadiya and hora: digit strings + inner bounds; night ends at the next sunrise.
        val chStr = v[23] as? String ?: throw PanchangDataException("$where: choghadiya missing")
        val hoStr = v[38] as? String ?: throw PanchangDataException("$where: hora missing")
        if (chStr.length != 16 || hoStr.length != 24) throw PanchangDataException("$where: bad choghadiya/hora digits")
        val chDayB = listOf(sunrise) + (24..30).map(::n) + sunset
        val chNightB = listOf(sunset) + (31..37).map(::n) + nextSunrise
        val hoDayB = listOf(sunrise) + (39..49).map(::n) + sunset
        val hoNightB = listOf(sunset) + (50..60).map(::n) + nextSunrise
        fun chog(k: Int, b: List<Int>, j: Int): NamedSpan {
            val c = chStr[k] - '0'
            val (good, detail) = when (c) { 0, 1, 2 -> true to "शुभ"; 3 -> true to "सामान्य"; else -> false to "अशुभ" }
            return NamedSpan(table(idx.choghadiya, c), b[j], b[j + 1], detail = detail, good = good)
        }
        fun hora(k: Int, b: List<Int>, j: Int) = NamedSpan(table(idx.hora, hoStr[k] - '0'), b[j], b[j + 1])

        val mu = xl(10)
        val masa = xl(0); val samvat = xl(1); val ritu = xl(2); val sunNak = xl(3)
        val panchaka = xl(17)

        val events = xy.events.filter { it.date == date && visible(it, stateCode) }
            .sortedWith(compareBy<CalendarEvent>({ it.kind.ordinal }, { it.id }))
        val dayStart = absMin(date, sunrise); val dayEnd = absMin(date, nextSunrise)
        val periodSrc = buildList {
            addAll(xy.periods)   // a year's file holds every period touching that year
            // Dec 31's Vedic day runs into Jan 1 morning: a period starting then is only in next year's file
            if (date.monthValue == 12 && date.dayOfMonth == 31 && (y + 1) in city.years) addAll(xYear(city, y + 1).periods)
        }
        val seen = HashSet<String>()
        val periods = periodSrc.filter { p ->
            val sp = p.period!!
            absMin(p.date, sp.start) < dayEnd && absMin(p.date, sp.end) > dayStart && seen.add(periodKey(p))
        }.sortedBy { absMin(it.date, it.period!!.start) }

        // Lagna: sign at sunrise [61], degree x100 [62], 13 bounds [63..75] of 12 signs from [61].
        val lagnaFirst = n(61)
        val lagnaBounds = (63..75).map(::n)
        val lagnas = (0 until 12).map { k ->
            val sign = (lagnaFirst + k) % 12
            NamedSpan(table(idx.rashi, sign), lagnaBounds[k], lagnaBounds[k + 1], index = sign)
        }
        val weekday = n(78)
        return DayPanchang(
            date = date, city = city,
            varaHi = table(idx.vara, weekday),
            sunrise = sunrise, sunset = sunset, nextSunrise = nextSunrise,
            moonrise = nn(15), moonset = nn(16),
            tithis = tithis,
            pakshaHi = table(idx.paksha, n(1)),
            nakshatras = nakshatras, nakshatraPadas = padas, yogas = yogas, karanas = karanas, moonSigns = moonSigns,
            sunSignHi = table(idx.rashi, n(77)),
            sunNakshatraHi = "${table(idx.nakshatra, xi(sunNak, 0) ?: -1)} (पद ${xi(sunNak, 1)})",
            sunNakshatraIndex = xi(sunNak, 0) ?: -1,
            sunNakshatraPada = xi(sunNak, 1) ?: 0,
            lagnas = lagnas,
            lagnaAtSunriseDeg100 = n(62),
            masaPurnimantaHi = table(idx.masa, xi(masa, 1) ?: -1),
            masaAmantaHi = table(idx.masa, xi(masa, 0) ?: -1),
            adhika = xi(masa, 2) == 1,
            vikramSamvat = Samvat(xi(samvat, 0) ?: 0, table(idx.samvatsara, xi(samvat, 1) ?: -1)),
            shakaSamvat = Samvat(xi(samvat, 2) ?: 0, table(idx.samvatsara, xi(samvat, 3) ?: -1)),
            gujaratiSamvat = Samvat(xi(samvat, 4) ?: 0, table(idx.samvatsara, xi(samvat, 5) ?: -1)),
            rituHi = table(idx.ritu, xi(ritu, 1) ?: -1),
            ayanaHi = if (xi(ritu, 2) == 1) "उत्तरायण" else "दक्षिणायन",
            dishaShoolHi = table(idx.disha, (x[12] as? Number)?.toInt() ?: -1),
            brahmaMuhurta = Span(n(21), n(22)),
            pratahSandhya = need(spanOf(mu, 0), "pratah sandhya"),
            abhijit = spanOf(mu, 2),
            vijaya = need(spanOf(mu, 4), "vijaya"),
            sayahnaSandhya = need(spanOf(mu, 6), "sayahna sandhya"),
            nishita = need(spanOf(mu, 8), "nishita"),
            godhuli = need(spanOf(mu, 10), "godhuli"),
            amritKalam = triples(xl(13)) { "" }.map { Span(it.start!!, it.end!!) },
            specialYogas = triples(xl(16)) { table(idx.specialYoga, it) },
            rahuKaal = Span(n(17), n(18)),
            yamaganda = need(spanOf(mu, 12), "yamaganda"),
            gulika = need(spanOf(mu, 14), "gulika"),
            durMuhurtam = pairs(xl(11)),
            varjyam = triples(xl(14)) { "" }.map { Span(it.start!!, it.end!!) },
            bhadra = pairs(xl(15)),
            panchakaRahita = (0 until panchaka.size / 3).map { k ->
                val kind = xi(panchaka, 3 * k) ?: -1
                NamedSpan(table(idx.panchaka, kind), xi(panchaka, 3 * k + 1), xi(panchaka, 3 * k + 2),
                    detail = if (kind == 0) null else "पंचक", good = kind == 0)
            },
            choghadiyaDay = (0 until 8).map { chog(it, chDayB, it) },
            choghadiyaNight = (0 until 8).map { chog(8 + it, chNightB, it) },
            horaDay = (0 until 12).map { hora(it, hoDayB, it) },
            horaNight = (0 until 12).map { hora(12 + it, hoNightB, it) },
            events = events,
            periods = periods,
        )
    }

    // ------------------------------------------------------------------ naming helpers

    /** Tithi number 1..30 (companion) -> "शुक्ल त्रयोदशी" / "कृष्ण प्रतिपदा" / "पूर्णिमा" / "अमावस्या". */
    private fun tithiFull(no: Int, idx: Index, where: String): String = when (no) {
        in 1..14 -> "${idx.paksha[0]} ${idx.tithi[no - 1]}"
        15 -> idx.tithi[14]
        in 16..29 -> "${idx.paksha[1]} ${idx.tithi[no - 16]}"
        30 -> idx.tithi[15]
        else -> throw PanchangDataException("$where: tithi number $no")
    }

    /** Tithi number 1..30 -> plain name without paksha ("त्रयोदशी", "पूर्णिमा", "अमावस्या"). */
    private fun tithiPlain(no: Int, idx: Index): String? = when (no) {
        in 1..15 -> idx.tithi[no - 1]
        in 16..29 -> idx.tithi[no - 16]
        30 -> idx.tithi[15]
        else -> null
    }

    companion object {
        /** Great-circle distance in km (haversine). */
        fun greatCircleKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val r = 6371.0
            val p1 = Math.toRadians(lat1); val p2 = Math.toRadians(lat2)
            val dp = p2 - p1; val dl = Math.toRadians(lon2 - lon1)
            val a = Math.sin(dp / 2).let { it * it } + Math.cos(p1) * Math.cos(p2) * Math.sin(dl / 2).let { it * it }
            return 2 * r * Math.asin(Math.min(1.0, Math.sqrt(a)))
        }
    }
}

private fun Any?.asMap(what: String): Map<String, Any?> {
    @Suppress("UNCHECKED_CAST")
    return this as? Map<String, Any?> ?: throw PanchangDataException("$what: expected an object")
}
