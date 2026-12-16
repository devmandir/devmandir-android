package com.devmandir.app.ui.area.jyotish

import com.devmandir.app.panchang.DayPanchang
import com.devmandir.app.panchang.GocharData
import com.devmandir.app.ui.S
import com.devmandir.app.ui.area.jyotish.RashiCalc.house
import com.devmandir.app.ui.area.jyotish.RashiCalc.ord
import com.devmandir.app.ui.area.jyotish.astro.Kundli
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.screens.F
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * The detailed राशिफल: a सार and five areas (करियर, धन, स्वास्थ्य, प्रेम, परिवार), each with a 1..5 rating and
 * text put together from the positions of the period: the Moon's house and tara of each day, the gochar of
 * the area's karaka planets counted from the janma rashi, and, for a birth profile, the houses from the
 * lagna and the running dasha. Only the opening line of each area is chosen from a short list by its
 * rating; every reason after it names the actual planet, house and date.
 */
object RashiText {
    class Section(val id: String, val title: String, val icon: Ic, val rating: Int, val text: String, val basis: String)

    private class AreaDef(
        val id: String, val title: String, val icon: Ic,
        /** Houses (from the janma rashi, or the lagna) that stand for the area. */
        val bhava: Set<Int>,
        /** Houses that hurt the area when the Moon passes them. */
        val hurt: Set<Int>,
        val fast: List<String>, val slow: List<String>,
        val word: String,
        /** Opening lines: good (2), mixed (2), hard (2). */
        val lead: List<String>,
    )

    private val AREAS = listOf(
        AreaDef("car", "करियर और काम", Ic.Target, setOf(3, 6, 10, 11), setOf(8, 12), listOf("Su", "Me", "Ma"), listOf("Sa", "Ju"), "काम-काज",
            listOf("काम में आगे बढ़ने और अधिकारियों का साथ मिलने के योग हैं।", "रुके हुए काम आगे बढ़ सकते हैं, मेहनत का फल दिखेगा।",
                "काम सामान्य गति से चलेगा, बड़े फ़ैसले सोच-समझकर लें।", "काम में कुछ उतार-चढ़ाव रहेगा, अपनी योजना पर टिके रहें।",
                "काम में अड़चन या देरी हो सकती है, धैर्य से काम लें।", "दफ़्तर में बहस और जल्दबाज़ी वाले फ़ैसलों से बचें।")),
        AreaDef("dhan", "धन और लाभ", Ic.Lamp, setOf(2, 11), setOf(8, 12), listOf("Ve", "Me", "Ju"), listOf("Ju", "Ra"), "धन",
            listOf("आमदनी और लाभ के योग मज़बूत हैं।", "रुका हुआ पैसा मिलने या नई आमदनी के संकेत हैं।",
                "आमदनी ठीक रहेगी, पर ख़र्च पर नज़र रखें।", "पैसे के मामले सामान्य रहेंगे, बड़ा निवेश टालें।",
                "ख़र्च बढ़ सकता है, उधार देने-लेने से बचें।", "पैसे से जुड़े जोखिम वाले फ़ैसले टालना ठीक रहेगा।")),
        AreaDef("sehat", "स्वास्थ्य", Ic.Person, setOf(1, 3, 6, 11), setOf(8, 12), listOf("Su", "Ma"), listOf("Sa", "Ke"), "सेहत",
            listOf("सेहत और ऊर्जा अच्छी रहने के योग हैं।", "मन और शरीर दोनों में ताज़गी रहेगी।",
                "सेहत ठीक रहेगी, बस दिनचर्या और नींद का ध्यान रखें।", "थोड़ी थकान रह सकती है, खान-पान संतुलित रखें।",
                "थकान या छोटी परेशानी हो सकती है, लापरवाही न करें।", "सेहत पर ध्यान दें, भारी काम और देर रात से बचें।")),
        AreaDef("prem", "प्रेम और संबंध", Ic.Heart, setOf(5, 7, 11), setOf(8, 12), listOf("Ve", "Ma"), listOf("Ju", "Ra"), "रिश्ते",
            listOf("रिश्तों में मिठास और साथी से सहयोग के योग हैं।", "प्रेम और मेल-जोल के लिए अनुकूल समय है।",
                "रिश्ते सामान्य रहेंगे, बातचीत में नरमी रखें।", "साथी की बात ध्यान से सुनें, छोटी बातों को तूल न दें।",
                "छोटी बातों पर मतभेद हो सकते हैं, धैर्य रखें।", "ग़लतफ़हमी से बचने के लिए बात साफ़ और शांति से करें।")),
        AreaDef("ghar", "परिवार और घर", Ic.Home, setOf(2, 4, 9), setOf(8, 12), listOf("Ju", "Ve"), listOf("Ju", "Sa"), "घर-परिवार",
            listOf("परिवार में सुख और बड़ों का आशीर्वाद मिलने के योग हैं।", "घर का माहौल अच्छा रहेगा, परिवार के साथ समय बिताएँ।",
                "घर के काम सामान्य रहेंगे, बड़ों की सलाह लें।", "परिवार की ज़िम्मेदारियाँ बढ़ सकती हैं, मिलकर निभाएँ।",
                "घर में किसी बात पर तनाव हो सकता है, शांति रखें।", "माता-पिता की सेहत और घर के ख़र्च पर ध्यान दें।")),
    )

    /** Extra guidance for the whole year, by area and tone (good, mixed, hard). */
    private val YEAR_TIP = mapOf(
        "car" to listOf("नई ज़िम्मेदारी, पदोन्नति या नौकरी बदलने की कोशिश के लिए यह साल साथ देता है, बस अपनी मेहनत की निरंतरता बनाए रखें।",
            "साल के कुछ हिस्से तेज़ और कुछ धीमे रहेंगे, इसलिए बड़े बदलाव अच्छे महीनों में करें और बाकी समय अपना काम मज़बूत करें।",
            "साल में धैर्य की परीक्षा होगी, नौकरी या व्यापार में जल्दबाज़ी वाले बदलाव टालें और अपने हुनर पर काम करें, फल देर से पर पक्का मिलेगा।"),
        "dhan" to listOf("बचत बढ़ाने और सोच-समझकर निवेश करने के लिए यह साल अच्छा माना जाता है, आमदनी के नए रास्ते भी खुल सकते हैं।",
            "आमदनी और ख़र्च दोनों चलते रहेंगे, इसलिए साल की शुरुआत में ही बजट बना लें और बड़ा निवेश अच्छे महीनों में करें।",
            "इस साल अचानक ख़र्च आ सकते हैं, इसलिए आपात बचत रखें, उधार और जल्दी पैसा बनाने वाली योजनाओं से दूर रहें।"),
        "sehat" to listOf("नियमित दिनचर्या और योग-व्यायाम से यह साल ऊर्जा से भरा रह सकता है, पुरानी परेशानियों में भी आराम मिलने के योग हैं।",
            "सेहत सामान्य रहेगी, पर मौसम बदलते समय और काम के दबाव में नींद और खान-पान का ख़ास ध्यान रखें।",
            "इस साल सेहत को पहली प्राथमिकता दें, समय पर जाँच करवाएँ और थकान को नज़रअंदाज़ न करें।"),
        "prem" to listOf("रिश्तों में भरोसा बढ़ने और विवाह या नए संबंध की बात आगे बढ़ने के योग माने जाते हैं, परिवार का साथ भी मिलेगा।",
            "रिश्ते अपनी गति से चलेंगे, साथी के साथ समय बिताएँ और छोटी अनबन को बढ़ने न दें।",
            "साल में कुछ ग़लतफ़हमियाँ आ सकती हैं, बात साफ़ रखें और बड़े फ़ैसले भावुक होकर न लें।"),
        "ghar" to listOf("घर में शुभ काम, नई चीज़ें या परिवार में ख़ुशख़बरी आने के योग माने जाते हैं, बड़ों का आशीर्वाद साथ रहेगा।",
            "घर-परिवार की ज़िम्मेदारियाँ बढ़ेंगी, सबको साथ लेकर फ़ैसले करें तो साल अच्छा बीतेगा।",
            "घर में किसी बात पर तनाव या ख़र्च बढ़ सकता है, बड़ों की सेहत का ध्यान रखें और धैर्य से काम लें।"),
    )

    private val MONTHS_SHORT = listOf("जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर")

    /** Months of [year] that favour / test an area, from its fast karakas' gochar each month. */
    private fun months(g: GocharData, a: AreaDef, rashi: Int, from: LocalDate, to: LocalDate): Pair<List<String>, List<String>> {
        val good = mutableListOf<String>(); val bad = mutableListOf<String>()
        var m = from.withDayOfMonth(1)
        while (!m.isAfter(to)) {
            val e = m.plusMonths(1).minusDays(1)
            val sc = a.fast.mapNotNull { RashiCalc.run(g, it, m, e, rashi) }.sumOf { kv(it.k) }
            if (sc > 0.5) good += MONTHS_SHORT[m.monthValue - 1] else if (sc < -0.5) bad += MONTHS_SHORT[m.monthValue - 1]
            m = m.plusMonths(1)
        }
        return good to bad
    }

    private fun tone(r: Int) = when { r >= 4 -> 0; r == 3 -> 1; else -> 2 }
    private fun lead(a: AreaDef, r: Int, seed: Int) = a.lead[tone(r) * 2 + (seed and 1)]
    private fun rate(s: Double) = (3 + s).roundToInt().coerceIn(1, 5)
    private fun kv(k: Char) = when (k) { 'g' -> 1.0; 'b' -> -1.0; else -> 0.0 }
    private fun goodWord(g: Boolean) = if (g) "अनुकूल" else "प्रतिकूल"

    // ------------------------------------------------------------------ nakshatra
    private val NAK_DEV = listOf("अश्विनी कुमार", "यम", "अग्नि", "ब्रह्मा", "चंद्र", "रुद्र", "अदिति", "बृहस्पति", "सर्प", "पितर", "भग",
        "अर्यमा", "सविता", "विश्वकर्मा", "वायु", "इंद्र-अग्नि", "मित्र", "इंद्र", "निऋति", "जल देव", "विश्वेदेव", "विष्णु", "अष्ट वसु",
        "वरुण", "अज एकपाद", "अहिर्बुध्न्य", "पूषा")
    private val NAK_LORD = listOf("केतु", "शुक्र", "सूर्य", "चंद्र", "मंगल", "राहु", "गुरु", "शनि", "बुध")
    /** Classical nature of each nakshatra: s स्थिर, c चर, u उग्र, m मिश्र, k क्षिप्र, d मृदु, t तीक्ष्ण. */
    private const val NAK_KIND = "kumsdtckt" + "uuskdcmdt" + "tuscccusd"
    private val KIND = mapOf(
        's' to ("स्थिर (ध्रुव)" to "नींव रखने, गृह प्रवेश और लंबे समय तक चलने वाले कामों के लिए अच्छा माना जाता है।"),
        'c' to ("चर" to "यात्रा, वाहन और बदलाव वाले कामों के लिए अच्छा माना जाता है।"),
        'u' to ("उग्र" to "साहस और कठिन कामों के लिए ठीक, पर नए शुभ काम शुरू करने के लिए कम अनुकूल माना जाता है।"),
        'm' to ("मिश्र" to "रोज़ के सामान्य कामों के लिए ठीक माना जाता है।"),
        'k' to ("क्षिप्र (लघु)" to "व्यापार, सीखने, इलाज और जल्दी पूरे होने वाले कामों के लिए अच्छा माना जाता है।"),
        'd' to ("मृदु" to "कला, मित्रता, नए वस्त्र-आभूषण और मेल-जोल के कामों के लिए अच्छा माना जाता है।"),
        't' to ("तीक्ष्ण" to "कठोर कामों के लिए ठीक, पर शुभ काम टालना अच्छा माना जाता है।"),
    )
    fun nakshatraNote(n: Int): String {
        val (kind, use) = KIND.getValue(NAK_KIND[n])
        return "${JyData.NAK[n]} के देवता ${NAK_DEV[n]} और स्वामी ${NAK_LORD[n % 9]} हैं। यह $kind नक्षत्र है: $use"
    }

    private val TARA_NOTE = listOf(
        "जन्म तारा पर दिन सामान्य से कम अनुकूल माना जाता है, इसलिए नई शुरुआत और बड़े फ़ैसले टालें, पूजा-पाठ के लिए ठीक है।",
        "संपत् का अर्थ धन है: लेन-देन, ख़रीदारी और काम की शुरुआत के लिए अच्छा दिन माना जाता है।",
        "विपत् का अर्थ विपत्ति है: काम में रुकावट आ सकती है, इसलिए यात्रा और जोखिम वाले काम टालें।",
        "क्षेम का अर्थ कुशलता है: दिन सुख-शांति से बीतने और काम ठीक से होने का माना जाता है।",
        "प्रत्यरि का अर्थ विरोध है: बहस और नई साझेदारी से बचें, अपने काम पर ध्यान रखें।",
        "साधक का अर्थ सिद्धि देने वाला है: मेहनत वाले काम और लक्ष्य पूरे होने के योग माने जाते हैं।",
        "वध तारा सबसे कम अनुकूल मानी जाती है: जोखिम, यात्रा और बड़े फ़ैसले आज न करें।",
        "मित्र तारा पर लोगों से सहयोग और मेल-जोल का लाभ मिलने के योग माने जाते हैं।",
        "अति मित्र तारा बहुत शुभ मानी जाती है: नए काम और मिलने-जुलने के लिए अच्छा दिन है।",
    )
    fun taraNote(t: Int) = TARA_NOTE[t - 1]

    fun chandrabalNote(h: Int): String =
        "चंद्रबल बताता है कि आज चंद्रमा आपकी जन्म राशि से किस घर में है। पहला, तीसरा, छठा, सातवाँ, दसवाँ और ग्यारहवाँ घर शुभ माने जाते हैं, " +
            "दूसरा, पाँचवाँ और नौवाँ मध्यम। आज ${ord(h)} घर है: " + RashiCalc.moonText(h).substringAfter(": ")

    // ------------------------------------------------------------------ lucky
    private val DAY_LORD = listOf("चंद्र", "मंगल", "बुध", "गुरु", "शुक्र", "शनि", "सूर्य") // Mon..Sun
    private val DAY_NUM = listOf(2, 9, 5, 3, 6, 8, 1)
    private val RASHI_LORD = listOf(2, 5, 3, 1, 0, 3, 5, 2, 4, 6, 6, 4) // index into the hora names
    private val HORA = listOf("सूर्य", "चन्द्र", "मंगल", "बुध", "गुरु", "शुक्र", "शनि")

    fun lucky(d: DayPanchang, rashi: Int): String {
        val wd = d.date.dayOfWeek.value - 1
        val parts = mutableListOf("शुभ रंग: ${RashiCalc.color(d.date)}", "शुभ अंक: ${DAY_NUM[wd]} (आज के स्वामी ${DAY_LORD[wd]} का अंक)")
        val good = d.abhijit?.let { "अभिजित मुहूर्त ${F.span(it)}" }
            ?: d.choghadiyaDay.firstOrNull { it.name == "अमृत" || it.name == "शुभ" || it.name == "लाभ" }?.let { "${it.name} चौघड़िया ${F.nspan(it)}" }
        good?.let { parts += "शुभ समय: $it" }
        val lord = HORA[RASHI_LORD[rashi]]
        d.horaDay.firstOrNull { it.name == lord }?.let { parts += "आपकी राशि के स्वामी ${lord.replace("चन्द्र", "चंद्र")} की होरा: ${F.nspan(it)}" }
        parts += "राहु काल से बचें: ${F.span(d.rahuKaal)}"
        return parts.joinToString("\n")
    }

    // ------------------------------------------------------------------ today
    fun today(b: RashiCalc.Basis, d: DayPanchang, moon: Int, nak: Int?, g: GocharData?): List<Section> {
        val seed = d.date.dayOfYear + b.rashi
        val hm = house(moon, b.rashi)
        val cb = RashiCalc.cbClass(hm)
        val t = if (b.nak != null && nak != null) RashiCalc.tara(b.nak, nak) else null
        val tk = t?.let { RashiCalc.taraClass(it) }
        val hl = b.lagna?.let { house(moon, it) }
        val ph = mutableMapOf<String, Int>()
        if (g != null) listOf("Su", "Ma", "Me", "Ju", "Ve", "Sa", "Ra", "Ke").forEach { c -> g.sign(c, d.date)?.let { ph[c] = it } }
        val out = mutableListOf<Section>()
        val areaRatings = mutableListOf<Int>()
        AREAS.forEach { a ->
            var s = kv(cb) * 0.5 + (tk?.let { kv(it) * 0.4 } ?: 0.0)
            val why = mutableListOf<String>()
            val reasons = mutableListOf<String>()
            when (hm) {
                in a.bhava -> { s += 1.0; reasons += "चंद्रमा आज आपकी राशि से ${ord(hm)} घर में है, जो ${a.word} के लिए अच्छा घर माना जाता है।" }
                in a.hurt -> { s -= 1.0; reasons += "चंद्रमा आज आपकी राशि से ${ord(hm)} घर में है, इसलिए ${a.word} में थोड़ी सावधानी रखें।" }
            }
            if (hl != null) when (hl) {
                in a.bhava -> { s += 0.6; reasons += "आपकी कुंडली के लग्न से भी चंद्रमा ${ord(hl)} भाव में है, जो ${RashiCalc.BHAVA[hl - 1]} का भाव है।" }
                in a.hurt -> { s -= 0.4 }
            }
            why += "चंद्रबल ${cbWord(cb)}"
            if (tk != null) why += "ताराबल ${cbWord(tk)}"
            a.fast.forEach { c ->
                val sg = ph[c] ?: return@forEach
                val h = house(sg, b.rashi); val good = RashiCalc.good(c, h)
                s += if (good) 0.35 else -0.35
                why += "${RashiCalc.NAME[c]} ${goodWord(good)}"
            }
            // the karaka that agrees with the verdict, said in words
            val known = a.fast.filter { ph[it] != null }
            known.firstOrNull { c -> RashiCalc.good(c, house(ph.getValue(c), b.rashi)) == (s >= 0) }.let { it ?: known.firstOrNull() }?.let { c ->
                val h = house(ph.getValue(c), b.rashi); val good = RashiCalc.good(c, h)
                reasons += "${RashiCalc.NAME[c]} आपकी राशि से ${ord(h)} घर में ${goodWord(good)} हैं: ${RashiCalc.effect(c, good)}।"
            }
            val r = rate(s); areaRatings += r
            out += Section(a.id, a.title, a.icon, r, (listOf(lead(a, r, seed)) + reasons).joinToString(" "), "आधार: " + why.joinToString(", "))
        }
        // सार
        val avg = areaRatings.average()
        val overall = rate(avg - 3)
        val sum = mutableListOf(when { avg >= 3.6 -> "आज का दिन कुल मिलाकर अच्छा है।"; avg >= 2.6 -> "आज का दिन मिला-जुला रहेगा।"; else -> "आज संभलकर चलने का दिन है।" })
        sum += RashiCalc.moonText(hm)
        if (t != null) sum += "आज आपके लिए " + RashiCalc.taraText(t)
        dashaLine(b, d.date, g)?.let { sum += it }
        val best = out.maxByOrNull { it.rating }!!; val worst = out.minByOrNull { it.rating }!!
        if (best.rating > worst.rating) sum += "आज ${best.title} सबसे अच्छा रहेगा, ${worst.title} पर ज़्यादा ध्यान दें।"
        return listOf(Section("saar", "आज का सार", Ic.Sun, overall, sum.joinToString(" "), "")) + out
    }

    private fun cbWord(k: Char) = when (k) { 'g' -> "शुभ"; 'b' -> "अशुभ"; else -> "मध्यम" }

    /** "आप पर शुक्र महादशा और शनि अंतर्दशा चल रही है; शनि अभी गोचर में ..." for a profile. */
    private fun dashaLine(b: RashiCalc.Basis, day: LocalDate, g: GocharData?): String? {
        val ch = b.chart ?: return null
        val dr = RashiCalc.dashas(b, day, day).firstOrNull() ?: return null
        val adName = Kundli.FULL[dr.ad]
        val nat = ch.house(dr.ad)
        var s = "आप पर ${Kundli.FULL[dr.md]} की महादशा में $adName की अंतर्दशा चल रही है। आपकी कुंडली में $adName ${ord(nat)} भाव (${RashiCalc.BHAVA[nat - 1]}) में हैं"
        val code = listOf("Su", "Mo", "Ma", "Me", "Ju", "Ve", "Sa", "Ra", "Ke")[dr.ad]
        val sg = if (code == "Mo") null else g?.sign(code, day)
        s += if (sg != null) { val good = RashiCalc.good(code, house(sg, b.rashi)); ", और अभी गोचर में ${goodWord(good)} हैं, इसलिए इन बातों में ${if (good) "साथ मिलेगा" else "धैर्य रखें"}।" } else "।"
        return s
    }

    // ------------------------------------------------------------------ week / month / year
    fun period(b: RashiCalc.Basis, rt: Int, from: LocalDate, to: LocalDate, g: GocharData?, stars: List<RashiCalc.DayStar>): List<Section> {
        val slow = rt == 3
        val seed = from.dayOfYear + b.rashi + rt
        val word = when (rt) { 1 -> "इस सप्ताह"; 2 -> "इस महीने"; else -> "इस वर्ष" }
        val runs = mutableMapOf<String, RashiCalc.Run>()
        if (g != null) listOf("Su", "Ma", "Me", "Ju", "Ve", "Sa", "Ra", "Ke").forEach { c -> RashiCalc.run(g, c, from, to, b.rashi)?.let { runs[c] = it } }
        val out = mutableListOf<Section>()
        val ratings = mutableListOf<Int>()
        AREAS.forEach { a ->
            val ps = (if (slow) a.slow else a.fast).mapNotNull { runs[it] }
            var s = ps.sumOf { kv(it.k) } * (if (ps.size > 1) 0.8 else 1.0)
            val reasons = mutableListOf<String>()
            ps.forEach { r ->
                val segs = r.segs
                val first = segs.first(); val h0 = house(first.second, b.rashi)
                var line = "${RashiCalc.NAME[r.code]} ${JyData.RASHI[first.second]} में आपकी राशि से ${ord(h0)} घर में ${goodWord(RashiCalc.good(r.code, h0))} हैं"
                segs.drop(1).forEach { (d, sg) -> val h = house(sg, b.rashi); line += ", ${S.dateShort(d)} से ${JyData.RASHI[sg]} में (${ord(h)} घर, ${goodWord(RashiCalc.good(r.code, h))})" }
                reasons += "$line: ${RashiCalc.effect(r.code, r.good)}।"
            }
            if (!slow && stars.isNotEmpty()) {
                // the Moon passing the area's houses, on days that are not hard
                val days = stars.filter { st -> st.moonSign != null && house(st.moonSign, b.rashi) in a.bhava && RashiCalc.dayClass(st, b) != 'b' }
                val n = days.size.toDouble() / stars.size
                s += (n - 0.3) * 1.5
                if (days.isNotEmpty()) reasons += "${a.title} के लिए अच्छे दिन: " + days.joinToString(", ") { if (rt == 1) "${S.wdShort(it.date)} ${it.date.dayOfMonth}" else "${it.date.dayOfMonth}" } + "।"
            }
            if (b.lagna != null) {
                // slow planets crossing the area's houses from the lagna
                listOf("Ju", "Sa").forEach { c ->
                    val r = runs[c] ?: return@forEach
                    val h = house(r.segs.last().second, b.lagna)
                    if (h in a.bhava) {
                        if (c == "Ju") { s += 0.5; reasons += "आपकी कुंडली के लग्न से गुरु ${ord(h)} भाव (${RashiCalc.BHAVA[h - 1]}) से गुज़र रहे हैं, जो ${a.word} के लिए शुभ माना जाता है।" }
                        else { s -= 0.3; reasons += "लग्न से शनि ${ord(h)} भाव (${RashiCalc.BHAVA[h - 1]}) से गुज़र रहे हैं: यहाँ मेहनत ज़्यादा लगेगी, पर फल टिकाऊ रहेगा।" }
                    }
                }
            }
            if (slow && a.id == "sehat") runs["Sa"]?.let { r ->
                RashiCalc.saturnPhase(house(r.segs.last().second, b.rashi))?.let { p -> s -= 0.5; reasons += "शनि की $p चल रही है, इसलिए सेहत और नींद पर ख़ास ध्यान दें।" }
            }
            val r = rate(s); ratings += r
            if (slow) {
                reasons += YEAR_TIP.getValue(a.id)[tone(r)]
                if (g != null) {
                    val (gm, bm) = months(g, a, b.rashi, from, to)
                    if (gm.isNotEmpty()) reasons += "${a.title} के लिए अच्छे महीने: ${gm.joinToString(", ")}।"
                    if (bm.isNotEmpty()) reasons += "सावधानी के महीने: ${bm.joinToString(", ")}।"
                }
                val ch = b.chart
                if (ch != null) RashiCalc.dashas(b, from, to).firstOrNull()?.let { dr ->
                    val nat = ch.house(dr.ad)
                    if (b.lagna != null && nat in a.bhava) reasons += "चल रही ${Kundli.FULL[dr.ad]} की अंतर्दशा के स्वामी आपकी कुंडली के ${ord(nat)} भाव में हैं, जो ${a.word} से जुड़ा है, इसलिए इस साल ${a.word} की बातें ख़ास तौर पर आगे रहेंगी।"
                }
            }
            out += Section(a.id, a.title, a.icon, r, (listOf("$word " + lead(a, r, seed).replaceFirstChar { it.lowercase() }) + reasons).joinToString(" "), "")
        }
        val avg = ratings.average()
        val sum = mutableListOf(when { avg >= 3.6 -> "$word समय कुल मिलाकर अनुकूल है।"; avg >= 2.6 -> "$word समय मिला-जुला रहेगा।"; else -> "$word संभलकर चलने का समय है।" })
        val changes = runs.values.flatMap { r -> r.segs.drop(1).map { (d, sg) -> Triple(d, r.code, sg) } }.sortedBy { it.first }
            .filter { it.second in (if (slow) setOf("Ju", "Sa", "Ra", "Ke") else setOf("Su", "Ma", "Me", "Ve", "Ju", "Sa")) }
        if (changes.isNotEmpty()) sum += "ग्रहों के बदलाव: " + changes.joinToString(", ") { (d, c, sg) -> "${S.dateShort(d)} को ${RashiCalc.NAME[c]} ${JyData.RASHI[sg]} में" } + "।"
        if (slow) runs["Sa"]?.let { r ->
            val ph = r.segs.mapNotNull { (d, sg) -> RashiCalc.saturnPhase(house(sg, b.rashi))?.let { p -> if (d == from) p else "${S.dateShort(d)} से $p" } }
            sum += if (ph.isEmpty()) "इस वर्ष आपकी राशि पर शनि की साढ़ेसाती या ढैया नहीं है।" else "शनि: ${ph.joinToString("; ")}।"
        }
        dashaLine(b, from.plusDays(((to.toEpochDay() - from.toEpochDay()) / 2)), g)?.let { sum += it }
        val best = out.maxByOrNull { it.rating }!!; val worst = out.minByOrNull { it.rating }!!
        if (best.rating > worst.rating) sum += "${best.title} सबसे अच्छा रहेगा, ${worst.title} पर ज़्यादा ध्यान दें।"
        return listOf(Section("saar", "${JyData.RTN[rt]} सार", Ic.Sun, rate(avg - 3), sum.joinToString(" "), "")) + out
    }
}
