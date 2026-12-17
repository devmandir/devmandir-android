package com.devmandir.app.panchang

import java.io.InputStream
import java.time.LocalDate

/*
 * Dev Mandir offline panchang: the app-facing model.
 *
 * Every value here is read from the engine's precomputed files (assets/panchang, format in
 * kundli-engine/app_data/APP_DATA_FORMAT.md). Nothing is calculated on the device except picking,
 * filtering and formatting. Plain Kotlin (no Android types), so the same code runs in JVM unit tests,
 * in the desktop preview harness and in the Android app.
 *
 * Times: `Mins` = minutes from local midnight of the day the value belongs to (DayPanchang.date, or
 * CalendarEvent.date). Can be negative (the day before) or >= 1440 (the next day). Format with TimeFmt.
 */
typealias Mins = Int

data class City(
    val id: String,
    val nameHi: String,          // e.g. "वाराणसी"
    val placeHi: String,         // e.g. "वाराणसी, उत्तर प्रदेश"
    val lat: Double,
    val lon: Double,
    val years: List<Int>,
    val state: String,           // state code, default for "मेरा राज्य"
)

data class StateInfo(val code: String, val name: String, val nameHi: String, val zone: String, val zoneHi: String)

data class Span(val start: Mins, val end: Mins)

/** A named stretch: one tithi, nakshatra, yoga, karana, moon sign, choghadiya, hora, special yoga... */
data class NamedSpan(
    val name: String,            // Hindi display name, e.g. "शुक्ल त्रयोदशी", "अश्विनी", "अमृत"
    val start: Mins?,            // null = started before the data covers / not applicable
    val end: Mins?,
    val detail: String? = null,  // optional extra, e.g. nakshatra pada "पद 2", choghadiya quality "शुभ"
    val good: Boolean? = null,   // choghadiya/hora/panchaka rahita quality where the data or table says so
    val index: Int? = null,      // table index from the data: tithi 1..30, nakshatra 0..26, yoga 0..26,
                                 // karana 0..10, rashi 0..11 (moon sign, lagna); pada 1..4 for nakshatraPadas
) {
    /** True for a moment rather than a stretch (start == end), e.g. a festival's "at" time. */
    val isMoment: Boolean get() = start != null && start == end
}

data class Samvat(val year: Int, val nameHi: String)

data class DayPanchang(
    val date: LocalDate,
    val city: City,
    val varaHi: String,                 // "सोमवार"
    val sunrise: Mins, val sunset: Mins, val nextSunrise: Mins,
    val moonrise: Mins?, val moonset: Mins?,

    // Limbs. The first element is the one running at sunrise; the lists hold every one touching the day.
    val tithis: List<NamedSpan>,        // name includes paksha: "शुक्ल त्रयोदशी", "पूर्णिमा", "अमावस्या"
    val pakshaHi: String,               // paksha at sunrise
    val nakshatras: List<NamedSpan>,
    val nakshatraPadas: List<NamedSpan>,
    val yogas: List<NamedSpan>,
    val karanas: List<NamedSpan>,
    val moonSigns: List<NamedSpan>,
    val sunSignHi: String,
    val sunNakshatraHi: String,         // with pada, e.g. "पूर्वाषाढ़ा (पद 2)"
    val sunNakshatraIndex: Int,         // 0..26
    val sunNakshatraPada: Int,          // 1..4

    // Lagna (ascendant): the 12 signs in order from the one holding sunrise (record positions 61..75).
    // lagnas[0] started before sunrise; the 12th ends about 4 minutes before the next sunrise, the rest of
    // the Vedic day is not in the data. name = rashi, index = rashi 0..11.
    val lagnas: List<NamedSpan>,
    val lagnaAtSunriseDeg100: Int,      // degree of the lagna in its sign at sunrise x 100 (e.g. 2690 = 26.90°)

    // Calendar
    val masaPurnimantaHi: String,       // default system (Drik): purnimanta
    val masaAmantaHi: String,
    val adhika: Boolean,
    val vikramSamvat: Samvat,
    val shakaSamvat: Samvat,
    val gujaratiSamvat: Samvat,
    val rituHi: String,                 // Drik ritu
    val ayanaHi: String,                // "उत्तरायण" / "दक्षिणायन" (Drik)
    val dishaShoolHi: String,

    // Muhurats (null = does not happen that day, e.g. Abhijit on Wednesday)
    val brahmaMuhurta: Span,
    val pratahSandhya: Span,
    val abhijit: Span?,
    val vijaya: Span,
    val godhuli: Span,
    val sayahnaSandhya: Span,
    val nishita: Span,
    val amritKalam: List<Span>,
    val specialYogas: List<NamedSpan>,  // सर्वार्थ सिद्धि, अमृत सिद्धि, रवि योग, द्विपुष्कर...

    // Inauspicious
    val rahuKaal: Span,
    val yamaganda: Span,
    val gulika: Span,
    val durMuhurtam: List<Span>,
    val varjyam: List<Span>,
    val bhadra: List<Span>,
    val panchakaRahita: List<NamedSpan>,// good == true for "शुभ"

    // Slots: 8 day + 8 night choghadiya, 12 day + 12 night hora
    val choghadiyaDay: List<NamedSpan>,
    val choghadiyaNight: List<NamedSpan>,
    val horaDay: List<NamedSpan>,       // name = planet lord, e.g. "सूर्य"
    val horaNight: List<NamedSpan>,

    // Events that fall on this date (vrat, festival, regional filtered by state), and periods
    // (gand mool, panchak) that overlap this Vedic day.
    val events: List<CalendarEvent>,
    val periods: List<CalendarEvent>,
)

/**
 * Rows of one limb list (tithis, nakshatras, yogas, karanas, moonSigns) for the day's panchang table, as the
 * prototype shows them: the one running at sunrise, then each later one that also ends before the next
 * sunrise. One that runs past the next sunrise belongs to the next day's table, so no limb is listed on two
 * days (unless it runs through both sunrises).
 */
fun DayPanchang.dayRows(list: List<NamedSpan>): List<NamedSpan> {
    // The data can start with one that ends exactly at sunrise (it belongs to the day before).
    val fromSunrise = list.dropWhile { it.end != null && it.end <= sunrise }.ifEmpty { list }
    return fromSunrise.filterIndexed { i, s -> i == 0 || (s.end != null && s.end <= nextSunrise) }
}

/** The one running at sunrise (skips one that ended exactly at sunrise). */
fun DayPanchang.atSunrise(list: List<NamedSpan>): NamedSpan = dayRows(list).first()

enum class EventKind { FESTIVAL, EKADASHI, VRAT, REGIONAL, GAND_MOOL, PANCHAK }

data class CalendarEvent(
    val id: String,
    val kind: EventKind,
    val nameHi: String,
    val name: String,
    val date: LocalDate,                // smarta / display date (APP_DATA_FORMAT rules)
    val states: List<String>?,          // null = pan-India
    val muhurat: Span? = null,          // minutes from `date` midnight
    val parana: Span? = null,           // ekadashi / janmashtami parana, minutes from `date` midnight
    val period: Span? = null,           // gand mool / panchak: start and end, minutes from `date` midnight
    val noteHi: String? = null,         // e.g. ekadashi display.note_hi, or alt date note
    val tithiHi: String? = null,        // e.g. "त्रयोदशी"
    val masaHi: String? = null,         // purnimanta month, e.g. "माघ" (vrats that carry it)
    val adhika: Boolean = false,        // falls in an adhik maas
) {
    /** Last calendar date this event touches (periods can run for days). */
    val endDate: LocalDate get() = period?.let { date.plusDays(Math.floorDiv(it.end - 1, 1440).toLong()) } ?: date
}

/**
 * The app's single data entry point. `open(name)` returns a file of the panchang set by its plain
 * name, e.g. "index.json", "delhi_2027.json", "delhi_2027_x.json". On Android this is
 * PanchangData.files(context)::open (downloaded update if present, else the APK's assets); in tests a
 * folder reader.
 */
interface PanchangRepository {
    fun cities(): List<City>
    fun states(): List<StateInfo>
    fun city(id: String): City?
    /** Nearest data city to a GPS position (for the default city). */
    fun nearestCity(lat: Double, lon: Double): City
    /** First and last date with data for this city. */
    fun range(cityId: String): ClosedRange<LocalDate>
    /** stateCode = "मेरा राज्य" filter for regional rows; null shows pan-India rows only. */
    fun day(cityId: String, date: LocalDate, stateCode: String?): DayPanchang
    /** Vrat/festival/regional rows with from <= date <= to, sorted by date; regional ones filtered by state. */
    fun events(cityId: String, from: LocalDate, to: LocalDate, stateCode: String?,
               includePeriods: Boolean = false): List<CalendarEvent>
    /** Rows and periods (gand mool, panchak) in [today, today + days - 1], like the engine's periods.upcoming(). */
    fun upcoming(cityId: String, today: LocalDate, days: Int = 30, stateCode: String?): List<CalendarEvent>
    /** Version line of the data set. */
    fun dataInfo(): DataInfo = DataInfo("", "", 0, 0)
}

typealias FileOpener = (name: String) -> InputStream

/** What index.json says about the data set (for the settings page). */
data class DataInfo(
    val generated: String,   // index "gen", e.g. "2026-12-13"
    val engine: String,      // index "engine"
    val formatVersion: Int,  // index "v"
    val companionVersion: Int, // index "xv"
)
