package com.devmandir.app.ui.area.jyotish

import com.devmandir.app.panchang.DayPanchang
import com.devmandir.app.panchang.GocharData
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.S
import com.devmandir.app.ui.area.jyotish.astro.BirthChart
import com.devmandir.app.ui.area.jyotish.astro.Kundli
import com.devmandir.app.ui.area.panchang.moonLon
import com.devmandir.app.ui.area.panchang.rashiOfLon
import com.devmandir.app.ui.screens.F
import java.time.LocalDate

/**
 * राशिफल worked out on the phone, with no fixed sample text:
 *  - the Moon and nakshatra of each day from the panchang day files, and the planets from gochar.json
 *    (Swiss Ephemeris, Lahiri, as the panchang and gochar pages);
 *  - for a saved birth profile, the janma rashi, janma nakshatra, lagna and Vimshottari dasha from its
 *    kundli ([chartOf]); without a profile, the chosen rashi alone;
 *  - the classical gochar rules counted from the janma rashi (good houses as in Phaladeepika), chandrabal
 *    and the nine-tara cycle of tarabal.
 * The sentences are general traditional results for those positions, not a personal prediction.
 */
object RashiCalc {
    /** Who the reading is for: a profile's kundli, or a bare rashi. */
    class Basis(val rashi: Int, val nak: Int?, val lagna: Int?, val name: String?, val chart: BirthChart?, val birth: LocalDate?)

    fun basisOf(p: Prof, ch: BirthChart): Basis =
        Basis(ch.moonSign, ch.moonNak, ch.lagnaSign, p.n, ch, runCatching { LocalDate.parse(p.d) }.getOrNull())

    fun house(sign: Int, from: Int) = (sign - from + 12) % 12 + 1

    /** Ordinal before "घर" / "भाव": पहले, दूसरे ... बारहवें. */
    private val ORD = listOf("पहले", "दूसरे", "तीसरे", "चौथे", "पाँचवें", "छठे", "सातवें", "आठवें", "नौवें", "दसवें", "ग्यारहवें", "बारहवें")
    fun ord(h: Int) = ORD[h - 1]

    // ------------------------------------------------------------------ rules
    /** Good houses from the janma rashi for each planet (Phaladeepika, gochar). */
    private val GOOD = mapOf(
        "Su" to setOf(3, 6, 10, 11), "Mo" to setOf(1, 3, 6, 7, 10, 11), "Ma" to setOf(3, 6, 11),
        "Me" to setOf(2, 4, 6, 8, 10, 11), "Ju" to setOf(2, 5, 7, 9, 11), "Ve" to setOf(1, 2, 3, 4, 5, 8, 9, 11, 12),
        "Sa" to setOf(3, 6, 11), "Ra" to setOf(3, 6, 11), "Ke" to setOf(3, 6, 11),
    )
    fun good(code: String, h: Int) = h in GOOD.getValue(code)

    val NAME = mapOf("Su" to "सूर्य", "Mo" to "चंद्रमा", "Ma" to "मंगल", "Me" to "बुध", "Ju" to "गुरु", "Ve" to "शुक्र", "Sa" to "शनि", "Ra" to "राहु", "Ke" to "केतु")

    /** What a planet's gochar brings when it is in a good / other house. */
    private val EFFECT = mapOf(
        "Su" to ("मान-सम्मान और काम में सहयोग" to "थकान और बड़ों से मतभेद की आशंका"),
        "Ma" to ("साहस, प्रतियोगिता और ज़मीन-जायदाद में बढ़त" to "ग़ुस्से, चोट और विवाद से बचें"),
        "Me" to ("बातचीत, व्यापार और पढ़ाई में लाभ" to "काग़ज़ी काम और बातचीत में सावधानी रखें"),
        "Ju" to ("धन, परिवार और शुभ कामों में बढ़त" to "ख़र्च और बड़े फ़ैसलों में धैर्य रखें"),
        "Ve" to ("सुख-सुविधा, रिश्तों और कला में अनुकूलता" to "मौज-शौक़ पर ख़र्च सोच-समझकर करें"),
        "Sa" to ("मेहनत का फल और स्थिरता" to "देरी और ज़िम्मेदारियों का बोझ, धैर्य रखें"),
        "Ra" to ("नए संपर्क और अचानक लाभ" to "भ्रम और जल्दबाज़ी से बचें"),
        "Ke" to ("आध्यात्मिक रुचि, पुरानी उलझनें सुलझें" to "बेचैनी और ध्यान भटकने से बचें"),
    )
    fun effect(code: String, good: Boolean) = EFFECT.getValue(code).let { if (good) it.first else it.second }

    /** Chandrabal class of the Moon's house from the janma rashi: g शुभ, m मध्यम, b अशुभ. */
    fun cbClass(h: Int): Char = when (h) { 1, 3, 6, 7, 10, 11 -> 'g'; 2, 5, 9 -> 'm'; else -> 'b' }

    /** Moon in each house from the janma rashi (traditional chandra gochar results). */
    private val MOON = listOf(
        "चंद्रमा आपकी राशि में है: मन प्रसन्न रहने और भोजन-आराम अच्छा रहने के योग माने जाते हैं।",
        "चंद्रमा आपकी राशि से दूसरे घर में है: ख़र्च और बोलचाल में सावधानी रखना ठीक रहेगा।",
        "चंद्रमा आपकी राशि से तीसरे घर में है: प्रयासों में सफलता और लाभ के योग माने जाते हैं।",
        "चंद्रमा आपकी राशि से चौथे घर में है: मन कुछ बेचैन रह सकता है, घर-परिवार में धैर्य रखें।",
        "चंद्रमा आपकी राशि से पाँचवें घर में है: काम में अड़चन और चिंता हो सकती है, बड़े फ़ैसले टालना ठीक माना जाता है।",
        "चंद्रमा आपकी राशि से छठे घर में है: सेहत ठीक रहने, विरोधियों पर बढ़त और धन लाभ के योग माने जाते हैं।",
        "चंद्रमा आपकी राशि से सातवें घर में है: सम्मान, अच्छे भोजन और साथी से सुख के योग माने जाते हैं।",
        "चंद्रमा आपकी राशि से आठवें घर में है: चिंता और अनचाहा ख़र्च हो सकता है, सावधानी रखें।",
        "चंद्रमा आपकी राशि से नौवें घर में है: थकान और रुकावट हो सकती है, धर्म-कर्म में मन लगाना अच्छा रहेगा।",
        "चंद्रमा आपकी राशि से दसवें घर में है: काम पूरे होने और मान बढ़ने के योग माने जाते हैं।",
        "चंद्रमा आपकी राशि से ग्यारहवें घर में है: लाभ, ख़ुशी और मित्रों से मिलने के योग माने जाते हैं।",
        "चंद्रमा आपकी राशि से बारहवें घर में है: ख़र्च और थकान बढ़ सकती है, आराम पर ध्यान दें।",
    )
    fun moonText(h: Int) = MOON[h - 1]

    /** Tara 1..9 counted from the janma nakshatra to [today]: 1 जन्म, 2 संपत् ... 9 अति मित्र. */
    fun tara(janma: Int, today: Int) = (today - janma + 27) % 27 % 9 + 1
    /** Index into JyData.TBN / TBG (which start at संपत् and end with जन्म). */
    fun tbIdx(t: Int) = (t + 7) % 9
    fun taraName(t: Int) = JyData.TBN[tbIdx(t)]
    fun taraClass(t: Int): Char = JyData.TBG[tbIdx(t)]
    private val TARA_TEXT = listOf(
        "जन्म तारा है: नए बड़े काम आज टालना ठीक माना जाता है।",
        "संपत् तारा है: धन और काम के लिए शुभ माना जाता है।",
        "विपत् तारा है: रुकावट की आशंका रहती है, सावधानी रखें।",
        "क्षेम तारा है: कुशलता और आराम का दिन माना जाता है।",
        "प्रत्यरि तारा है: विरोध और बहस से बचना ठीक रहेगा।",
        "साधक तारा है: प्रयास सफल होने के योग माने जाते हैं।",
        "वध तारा है: जोखिम वाले काम टालना ठीक माना जाता है।",
        "मित्र तारा है: लोगों से सहयोग मिलने के योग माने जाते हैं।",
        "अति मित्र तारा है: बहुत शुभ माना जाता है।",
    )
    fun taraText(t: Int) = TARA_TEXT[t - 1]

    /** The nakshatras whose padas fall in rashi [r] (each rashi holds 9 padas). */
    fun naksOf(r: Int): List<Int> = ((9 * r) / 4..(9 * r + 8) / 4).toList()

    /** What each house from the lagna stands for. */
    val BHAVA = listOf("आप स्वयं और सेहत", "धन, परिवार और वाणी", "साहस, भाई-बहन और छोटी यात्रा", "घर, माता और सुख",
        "संतान, पढ़ाई और बुद्धि", "सेहत, प्रतियोगिता और कर्ज़", "जीवनसाथी और साझेदारी", "अचानक बदलाव",
        "भाग्य, धर्म और पिता", "काम-काज और पद", "आमदनी और लाभ", "ख़र्च, विदेश और आराम")

    /** Weekday colour by its lord (traditional). */
    private val COLOR = listOf("सफ़ेद", "लाल", "हरा", "पीला", "सफ़ेद या गुलाबी", "नीला", "केसरिया या लाल") // Mon..Sun
    fun color(d: LocalDate) = COLOR[d.dayOfWeek.value - 1]

    fun combine(vararg k: Char): Char {
        val s = k.sumOf { when (it) { 'g' -> 1; 'b' -> -1; else -> 0 }.toInt() }
        return when { s >= 1 -> 'g'; s <= -1 -> 'b'; else -> 'm' }
    }

    // ------------------------------------------------------------------ areas
    val AREAS = JyData.RAREA
    /** Planets read for each area (करियर, धन, स्वास्थ्य, संबंध), for the week / month and for the year. */
    private val AREA_FAST = listOf(listOf("Su", "Me", "Ma"), listOf("Ve", "Me"), listOf("Su", "Ma"), listOf("Ve", "Ma"))
    private val AREA_SLOW = listOf(listOf("Sa", "Ju"), listOf("Ju", "Ra"), listOf("Sa", "Ke"), listOf("Ju", "Sa"))
    private val AREA_TEXT = listOf(
        Triple("काम में प्रगति और सहयोग के योग माने जाते हैं।", "काम सामान्य चलेगा, बड़े फ़ैसले सोचकर लें।", "काम में रुकावट आ सकती है, धैर्य और मेहनत बनाए रखें।"),
        Triple("आमदनी और बचत के लिए अनुकूल समय माना जाता है।", "आमदनी ठीक रहेगी, ख़र्च पर नज़र रखें।", "ख़र्च बढ़ सकता है, उधार और जोखिम से बचें।"),
        Triple("सेहत और ऊर्जा अच्छी रहने के योग माने जाते हैं।", "दिनचर्या और नींद का ध्यान रखें।", "थकान या छोटी परेशानियाँ हो सकती हैं, लापरवाही न करें।"),
        Triple("परिवार और रिश्तों में मेल-जोल बढ़ने के योग माने जाते हैं।", "रिश्ते सामान्य रहेंगे, बातचीत में नरमी रखें।", "छोटी बातों पर मतभेद हो सकते हैं, धैर्य रखें।"),
    )
    class Area(val name: String, val k: Char, val text: String, val why: String)

    /** One planet over a period: its signs in order with the day each starts, and the share of days in a good house. */
    class Run(val code: String, val segs: List<Pair<LocalDate, Int>>, val goodShare: Double) {
        val good get() = goodShare >= 0.5
        /** g most of the period in a good house, b most of it in another, m split. */
        val k: Char get() = when { goodShare >= 0.75 -> 'g'; goodShare <= 0.25 -> 'b'; else -> 'm' }
    }

    fun run(g: GocharData, code: String, from: LocalDate, to: LocalDate, jr: Int): Run? {
        val segs = mutableListOf<Pair<LocalDate, Int>>()
        var n = 0; var ok = 0
        var d = from
        while (!d.isAfter(to)) {
            val s = g.sign(code, d)
            if (s != null) {
                if (segs.isEmpty() || segs.last().second != s) segs += d to s
                n++; if (good(code, house(s, jr))) ok++
            }
            d = d.plusDays(1)
        }
        return if (n == 0) null else Run(code, segs, ok.toDouble() / n)
    }

    /** "धनु में, आपकी राशि से 9वें घर में; 15 जनवरी से मकर में (10वें घर)". */
    fun runLine(r: Run, jr: Int): String = r.segs.mapIndexed { i, (d, s) ->
        val h = house(s, jr)
        if (i == 0) "${JyData.RASHI[s]} में, आपकी राशि से ${ord(h)} घर में" else "${S.dateShort(d)} से ${JyData.RASHI[s]} में (${ord(h)} घर)"
    }.joinToString("; ")

    fun areas(runs: Map<String, Run>, slow: Boolean): List<Area> = AREAS.mapIndexed { i, a ->
        val ps = (if (slow) AREA_SLOW else AREA_FAST)[i].mapNotNull { runs[it] }
        val avg = if (ps.isEmpty()) 0.0 else ps.sumOf { when (it.k) { 'g' -> 1.0; 'b' -> -1.0; else -> 0.0 } } / ps.size
        val k = when { avg > 0.3 -> 'g'; avg < -0.3 -> 'b'; else -> 'm' }
        val t = AREA_TEXT[i].let { when (k) { 'g' -> it.first; 'b' -> it.third; else -> it.second } }
        val why = ps.joinToString(", ") { "${NAME[it.code]} ${when (it.k) { 'g' -> "अनुकूल"; 'b' -> "प्रतिकूल"; else -> "मिला-जुला" }}" }
        Area(a, k, t, if (why.isEmpty()) "" else "आधार: $why")
    }

    // ------------------------------------------------------------------ days
    fun day(app: AppState, d: LocalDate): DayPanchang? = try { app.repo.day(app.cityId, d, app.stateCode) } catch (e: Exception) { null }

    /** Moon sign and nakshatra at sunrise of [d]. */
    class DayStar(val date: LocalDate, val moonSign: Int?, val nak: Int?)
    fun dayStar(app: AppState, d: LocalDate): DayStar {
        val p = day(app, d) ?: return DayStar(d, null, null)
        val ml = moonLon(p, p.sunrise)
        return DayStar(d, ml?.let { rashiOfLon(it) } ?: p.moonSigns.firstOrNull()?.index, F.at(p.nakshatras, p.sunrise)?.index ?: p.nakshatras.firstOrNull()?.index)
    }

    /** Quality of a day for the basis: chandrabal, with tarabal when the janma nakshatra is known. */
    fun dayClass(s: DayStar, b: Basis): Char? {
        val ms = s.moonSign ?: return null
        val cb = cbClass(house(ms, b.rashi))
        val n = b.nak; val t = s.nak
        return if (n != null && t != null) combine(cb, taraClass(tara(n, t))) else cb
    }

    // ------------------------------------------------------------------ dasha
    class DashaRow(val md: Int, val ad: Int, val from: LocalDate, val to: LocalDate)
    /** Vimshottari maha / antar periods running between [from] and [to]. */
    fun dashas(b: Basis, from: LocalDate, to: LocalDate): List<DashaRow> {
        val ch = b.chart ?: return emptyList(); val birth = b.birth ?: return emptyList()
        val out = mutableListOf<DashaRow>()
        var d = from; var guard = 0
        while (!d.isAfter(to) && guard++ < 20) {
            val x = Kundli.dasha(ch.lon[1], birth, d)
            val end = if (x.adEnd.isBefore(d)) d else x.adEnd
            out += DashaRow(x.md, x.ad, d, end)
            d = end.plusDays(1)
        }
        return out
    }

    /** साढ़ेसाती / ढैया from Saturn's house. */
    fun saturnPhase(h: Int): String? = when (h) {
        12 -> "साढ़ेसाती का पहला चरण"
        1 -> "साढ़ेसाती का दूसरा चरण"
        2 -> "साढ़ेसाती का तीसरा चरण"
        4 -> "कंटक ढैया"
        8 -> "अष्टम ढैया"
        else -> null
    }
}
