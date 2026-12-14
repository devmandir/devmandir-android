package com.devmandir.app.ui.area.jyotish.astro

import java.time.LocalDate
import kotlin.math.floor

/**
 * A birth chart from [Astro]. PROTOTYPE CALCULATION, to be replaced by the real engine (Swiss Ephemeris
 * licence decision pending).
 */
class BirthChart(
    val lagna: Double,
    /** Sidereal longitudes in order सू चं मं बु गु शु श रा के. */
    val lon: DoubleArray,
    val retro: BooleanArray,
    val dasha: Dasha,
) {
    val lagnaSign get() = (lagna / 30).toInt()
    val moonSign get() = (lon[1] / 30).toInt()
    val sunSign get() = (lon[0] / 30).toInt()
    val moonNak get() = (lon[1] / (360.0 / 27)).toInt()
    val moonPada get() = ((lon[1] % (360.0 / 27)) / (360.0 / 108)).toInt() + 1
    val sunNak get() = (lon[0] / (360.0 / 27)).toInt()
    /** House 1..12 of planet i (whole-sign houses from the lagna sign). */
    fun house(i: Int) = ((lon[i] / 30).toInt() - lagnaSign + 12) % 12 + 1
}

class Dasha(val md: Int, val ad: Int, val adEnd: LocalDate, val mdEnd: LocalDate)

object Kundli {
    /** Short names on the chart, in BirthChart order. */
    val SHORT = listOf("सू", "चं", "मं", "बु", "गु", "शु", "श", "रा", "के")
    val FULL = listOf("सूर्य", "चंद्र", "मंगल", "बुध", "गुरु", "शुक्र", "शनि", "राहु", "केतु")
    /** Vimshottari lords from Ketu: index into FULL; years. */
    private val VL = intArrayOf(8, 5, 0, 1, 2, 7, 4, 6, 3)
    private val VY = intArrayOf(7, 20, 6, 10, 7, 18, 16, 19, 17)

    fun compute(date: LocalDate, hh: Int, mm: Int, lat: Double, lon: Double, today: LocalDate): BirthChart {
        val jd = Astro.jdIst(date.year, date.monthValue, date.dayOfMonth, hh, mm)
        val l = DoubleArray(9)
        val r = BooleanArray(9)
        l[0] = Astro.sun(jd)
        l[1] = Astro.moon(jd)
        val order = intArrayOf(2, 0, 3, 1, 4) // Mars, Mercury, Jupiter, Venus, Saturn -> Schlyter index
        for (k in 0 until 5) {
            val p = order[k]
            l[2 + k] = Astro.planet(p, jd)
            val a = Astro.planetG(p, jd - 0.5); val b = Astro.planetG(p, jd + 0.5)
            r[2 + k] = Astro.pm(b - a + 180) - 180 < 0
        }
        l[7] = Astro.rahu(jd); l[8] = Astro.pm(l[7] + 180); r[7] = true; r[8] = true
        val lg = Astro.lagna(jd, lat, lon)
        return BirthChart(lg, l, r, dasha(l[1], date, today))
    }

    /** Vimshottari maha / antar dasha running on [today]. */
    fun dasha(moon: Double, birth: LocalDate, today: LocalDate): Dasha {
        val span = 360.0 / 27
        val n = (moon / span).toInt()
        val frac = (moon % span) / span
        var i = n % 9
        val y = 365.25
        // start of the birth mahadasha (in days relative to birth)
        var start = -frac * VY[i] * y
        val target = (today.toEpochDay() - birth.toEpochDay()).toDouble()
        var guard = 0
        while (start + VY[i] * y <= target && guard++ < 40) { start += VY[i] * y; i = (i + 1) % 9 }
        val md = i
        var as0 = start; var j = md
        guard = 0
        while (guard++ < 9) {
            val len = VY[md] * VY[j] / 120.0 * y
            if (as0 + len > target) break
            as0 += len; j = (j + 1) % 9
        }
        val adLen = VY[md] * VY[j] / 120.0 * y
        val adEnd = birth.plusDays(floor(as0 + adLen).toLong())
        val mdEnd = birth.plusDays(floor(start + VY[md] * y).toLong())
        return Dasha(VL[md], VL[j], adEnd, mdEnd)
    }

    /** Degrees within sign as d°m′. */
    fun dms(x: Double): String {
        val inSign = x % 30
        val d = inSign.toInt(); val m = ((inSign - d) * 60).toInt()
        return "$d°${m.toString().padStart(2, '0')}′"
    }
}
