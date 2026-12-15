package com.devmandir.app.panchang

import java.time.DayOfWeek
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.WEDNESDAY

/**
 * Samskara / purchase muhurat days from the day's panchang (tithi, nakshatra and weekday at sunrise, sun
 * sign, lunar month) and [GocharData] (Jupiter and Venus combust). The tables are the usual ones of the
 * Muhurta Chintamani tradition as printed in common panchangs. Lagna, the person's own chart (chandra /
 * tara bala) and local custom are NOT checked: the page says so and asks to confirm with a pandit.
 *
 * Nakshatra numbers 0..26 (अश्विनी = 0 ... रेवती = 26); tithi 1..30 (1..15 शुक्ल, 15 पूर्णिमा, 16..30
 * कृष्ण, 30 अमावस्या); sun sign 0..11 (मेष = 0).
 */
object Muhurat {
    data class Kind(
        val id: String,
        val nameHi: String,
        val nakshatras: Set<Int>,
        val weekdays: Set<DayOfWeek>,
        val shuklaTithis: Set<Int>,      // 1..15 of the bright half (15 = पूर्णिमा)
        val krishnaTithis: Set<Int>,     // 1..14 of the dark half (अमावस्या never)
        val sunSigns: Set<Int>? = null,  // allowed sun signs (solar months), null = any
        val lunarMonths: Set<String>? = null, // allowed amanta months, null = any
        val noChaturmas: Boolean = true, // देवशयनी से देवउठनी एकादशी तक नहीं
        val noKharmas: Boolean = true,   // सूर्य धनु / मीन में (खरमास) नहीं
        val noAsta: Boolean = true,      // गुरु या शुक्र अस्त हो तो नहीं
        val noAdhika: Boolean = true,    // अधिक (मल) मास नहीं
    )

    private val W4 = setOf(MONDAY, WEDNESDAY, THURSDAY, FRIDAY)
    private val ALL = DayOfWeek.values().toSet()
    private val SOFT = setOf(0, 3, 4, 6, 7, 11, 12, 13, 14, 16, 20, 21, 22, 23, 25, 26)

    val kinds = listOf(
        Kind("vivah", "विवाह मुहूर्त", setOf(3, 4, 9, 11, 12, 14, 16, 18, 20, 25, 26), ALL,
            (2..15).toSet() - 8, (1..13).toSet() - 8,
            sunSigns = setOf(0, 1, 2, 7, 9, 10)),
        Kind("mundan", "मुंडन मुहूर्त", setOf(0, 4, 6, 7, 12, 13, 14, 17, 21, 22, 23, 26), W4,
            setOf(2, 3, 5, 7, 10, 11, 13), setOf(2, 3, 5)),
        Kind("griha", "गृह प्रवेश मुहूर्त", setOf(3, 4, 11, 13, 16, 20, 22, 23, 25, 26), W4,
            setOf(2, 3, 5, 6, 7, 10, 11, 12, 13, 15), setOf(2, 3, 5),
            lunarMonths = setOf("माघ", "फाल्गुन", "वैशाख", "ज्येष्ठ", "कार्तिक", "मार्गशीर्ष")),
        Kind("naam", "नामकरण मुहूर्त", SOFT, W4,
            setOf(1, 2, 3, 5, 7, 10, 11, 12, 13, 15), setOf(1, 2, 3, 5, 7, 10, 11, 12),
            noChaturmas = false, noKharmas = false, noAsta = false, noAdhika = false),
        Kind("anna", "अन्नप्राशन मुहूर्त", SOFT, W4,
            setOf(2, 3, 5, 7, 10, 13, 15), setOf(2, 3, 5), noChaturmas = false),
        Kind("karna", "कर्णवेध मुहूर्त", setOf(0, 4, 6, 7, 12, 13, 16, 21, 22, 26), W4,
            setOf(2, 3, 5, 6, 10, 11, 12, 13), setOf(2, 3, 5)),
        Kind("vidya", "विद्यारंभ मुहूर्त", setOf(0, 4, 5, 6, 7, 10, 12, 13, 14, 18, 19, 21, 22, 23, 24, 26),
            setOf(SUNDAY, WEDNESDAY, THURSDAY, FRIDAY), setOf(2, 3, 5, 6, 10, 11, 12), setOf(2, 3, 5),
            noChaturmas = false),
        Kind("upanayan", "उपनयन (जनेऊ) मुहूर्त", setOf(0, 3, 4, 6, 7, 11, 12, 13, 14, 20, 21, 22, 23, 25, 26), W4 + SUNDAY,
            setOf(2, 3, 5, 10, 11, 12, 13), setOf(2, 3, 5), sunSigns = setOf(9, 10, 11, 0, 1, 2)),
        Kind("vahan", "वाहन ख़रीद मुहूर्त", setOf(0, 4, 6, 7, 12, 13, 14, 16, 21, 22, 23, 26), W4,
            setOf(1, 2, 3, 5, 6, 7, 10, 11, 12, 13, 15), setOf(1, 2, 3, 5, 6, 7, 10, 11, 12, 13),
            noChaturmas = false, noKharmas = false, noAsta = false, noAdhika = false),
        Kind("sampatti", "संपत्ति ख़रीद मुहूर्त", setOf(3, 4, 6, 7, 9, 15, 16, 18, 26), setOf(THURSDAY, FRIDAY),
            setOf(1, 2, 3, 5, 6, 7, 10, 11, 12, 13, 15), setOf(1, 2, 3, 5, 6, 7, 10, 11, 12, 13),
            noChaturmas = false, noKharmas = false, noAsta = false, noAdhika = false),
    )

    private val CHATUR_FULL = setOf("श्रावण", "भाद्रपद", "आश्विन")

    /** In चातुर्मास: आषाढ़ शुक्ल एकादशी (देवशयनी) to कार्तिक शुक्ल दशमी, amanta months. */
    fun chaturmas(amanta: String, tithi: Int): Boolean = when (amanta) {
        "आषाढ़" -> tithi in 11..15
        in CHATUR_FULL -> true
        "कार्तिक" -> tithi <= 10
        else -> false
    }

    /** Whether [d] suits [k]. [sunSign] 0..11; [g] may be null (then the combust check is skipped). */
    private fun tithiOk(k: Kind, t: Int) = if (t <= 15) t in k.shuklaTithis else t != 30 && (t - 15) in k.krishnaTithis

    /**
     * Whether [d] suits [k]: within the Vedic day (sunrise to next sunrise) a good nakshatra and a good tithi
     * must run at the same time (as published muhurat lists do, e.g. a marriage at night on a day whose
     * sunrise nakshatra is another one).
     */
    fun ok(k: Kind, d: DayPanchang, sunSign: Int?, g: GocharData?): Boolean {
        if (d.date.dayOfWeek !in k.weekdays) return false
        val a = d.sunrise; val b = d.nextSunrise
        fun clip(s: Int?, e: Int?) = maxOf(s ?: a, a) to minOf(e ?: b, b)
        val both = d.nakshatras.filter { it.index != null && it.index in k.nakshatras }.any { n ->
            val (ns, ne) = clip(n.start, n.end)
            d.tithis.filter { it.index != null && tithiOk(k, it.index) }.any { t ->
                val (ts, te) = clip(t.start, t.end)
                minOf(ne, te) - maxOf(ns, ts) >= 48   // at least two ghati together
            }
        }
        if (!both) return false
        val t = d.tithis.first().index ?: return false
        val masa = d.masaAmantaHi
        if (k.noAdhika && d.adhika) return false
        if (k.noChaturmas && chaturmas(masa, t)) return false
        if (sunSign != null) {
            if (k.noKharmas && (sunSign == 8 || sunSign == 11)) return false
            if (k.sunSigns != null && sunSign !in k.sunSigns) return false
        }
        if (k.lunarMonths != null && masa !in k.lunarMonths) return false
        if (k.noAsta && g != null && (g.isAsta("Ju", d.date) || g.isAsta("Ve", d.date))) return false
        return true
    }
}
