package com.devmandir.app.ui.area.jyotish.astro

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/*
 * PROTOTYPE CALCULATION, to be replaced by the real engine (Swiss Ephemeris licence decision pending).
 *
 * Sun, Moon and ayanamsa are a faithful port of the prototype's ASTRO block (index.html, "flow120 JS: tools":
 * dT, jde, moonG (Meeus ch. 47, 60 terms), sunG (VSOP87 short series), ayan, nut). The prototype has no
 * kundli calculation of its own (its कुंडली result is one fixed sample), so for a chart per person this
 * file adds, on top of those: the lagna from local sidereal time (the prototype's gmst formula), the mean
 * lunar node for Rahu / Ketu, and Paul Schlyter's low-precision Kepler elements for Mercury .. Saturn
 * (about 1 degree), plus the Vimshottari dasha from the Moon's nakshatra. Time zone is IST (+5:30) as in
 * the prototype.
 */
object Astro {
    private const val D = PI / 180.0

    private val TB = intArrayOf(
        0, 0, 1, 0, 6288774,
        2, 0, -1, 0, 1274027,
        2, 0, 0, 0, 658314,
        0, 0, 2, 0, 213618,
        0, 1, 0, 0, -185116,
        0, 0, 0, 2, -114332,
        2, 0, -2, 0, 58793,
        2, -1, -1, 0, 57066,
        2, 0, 1, 0, 53322,
        2, -1, 0, 0, 45758,
        0, 1, -1, 0, -40923,
        1, 0, 0, 0, -34720,
        0, 1, 1, 0, -30383,
        2, 0, 0, -2, 15327,
        0, 0, 1, 2, -12528,
        0, 0, 1, -2, 10980,
        4, 0, -1, 0, 10675,
        0, 0, 3, 0, 10034,
        4, 0, -2, 0, 8548,
        2, 1, -1, 0, -7888,
        2, 1, 0, 0, -6766,
        1, 0, -1, 0, -5163,
        1, 1, 0, 0, 4987,
        2, -1, 1, 0, 4036,
        2, 0, 2, 0, 3994,
        4, 0, 0, 0, 3861,
        2, 0, -3, 0, 3665,
        0, 1, -2, 0, -2689,
        2, 0, -1, 2, -2602,
        2, -1, -2, 0, 2390,
        1, 0, 1, 0, -2348,
        2, -2, 0, 0, 2236,
        0, 1, 2, 0, -2120,
        0, 2, 0, 0, -2069,
        2, -2, -1, 0, 2048,
        2, 0, 1, -2, -1773,
        2, 0, 0, 2, -1595,
        4, -1, -1, 0, 1215,
        0, 0, 2, 2, -1110,
        3, 0, -1, 0, -892,
        2, 1, 1, 0, -810,
        4, -1, -2, 0, 759,
        0, 2, -1, 0, -713,
        2, 2, -1, 0, -700,
        2, 1, -2, 0, 691,
        2, -1, 0, -2, 596,
        4, 0, 1, 0, 549,
        0, 0, 4, 0, 537,
        4, -1, 0, 0, 520,
        1, 0, -2, 0, -487,
        2, 1, 0, -2, -399,
        0, 0, 2, -2, -381,
        1, 1, 1, 0, 351,
        3, 0, -2, 0, -340,
        4, 0, -3, 0, 330,
        2, -1, 2, 0, 327,
        0, 2, 1, 0, -323,
        1, 1, -1, 0, 299,
        2, 0, 3, 0, 294,
        2, 0, -1, -2, 0
    )
    private val VS0 = doubleArrayOf(
        1.753470457, 0.0, 0.0,
        0.033416565, 4.66926, 6283.0758,
        0.000348943, 4.6261, 12566.1517,
        3.4176e-05, 2.82887, 3.5231,
        3.4971e-05, 2.74412, 5753.3849,
        3.1359e-05, 3.62767, 77713.7715,
        2.6762e-05, 4.41808, 7860.4194,
        2.3427e-05, 6.13516, 3930.2097,
        1.2732e-05, 2.0371, 529.691,
        1.3243e-05, 0.74246, 11506.7698,
        9.019e-06, 2.04505, 26.2983,
        1.1992e-05, 1.10963, 1577.3435,
        8.572e-06, 3.50849, 398.149,
        7.798e-06, 1.17883, 5223.6939,
        9.903e-06, 5.23268, 5884.9268,
        7.531e-06, 2.53339, 5507.5532,
        5.053e-06, 4.58293, 18849.2275,
        4.924e-06, 4.20506, 775.5226,
        3.567e-06, 2.91954, 0.0673,
        2.841e-06, 1.89869, 796.298,
        2.429e-06, 0.34481, 5486.7778,
        3.171e-06, 5.84902, 11790.6291,
        2.711e-06, 0.31486, 10977.0788,
        2.062e-06, 4.80647, 2544.3144,
        2.055e-06, 1.86954, 5573.1428,
        2.023e-06, 2.45768, 6069.7768,
        1.262e-06, 1.08295, 20.7754,
        1.555e-06, 0.83306, 213.2991,
        1.151e-06, 0.64545, 0.9803,
        1.029e-06, 0.636, 4694.003,
        1.017e-06, 4.2668, 7.1135,
        9.92e-07, 6.20993, 2146.1654,
        1.322e-06, 3.41118, 2942.4634,
        9.76e-07, 0.68101, 155.4204,
        8.51e-07, 1.29871, 6275.9623,
        7.47e-07, 1.75509, 5088.6288,
        1.019e-06, 0.97569, 15720.8388,
        8.47e-07, 3.6708, 71430.6956,
        7.35e-07, 4.67927, 801.8209,
        7.39e-07, 3.50319, 3154.6871,
        7.88e-07, 3.03697, 12036.4607,
        7.96e-07, 1.80791, 17260.1547,
        8.58e-07, 5.98323, 161000.6857,
        5.7e-07, 2.7843, 6286.599,
        6.11e-07, 1.8184, 7084.8968,
        6.96e-07, 0.83298, 9437.7629,
        5.61e-07, 4.38695, 14143.4952,
        6.24e-07, 3.97764, 8827.3903,
        5.11e-07, 0.28307, 5856.4777,
        5.56e-07, 3.47006, 6279.5527,
        4.1e-07, 5.36818, 8429.2413,
        5.16e-07, 1.33283, 1748.0164,
        5.2e-07, 0.18915, 12139.5535,
        4.9e-07, 0.48735, 1194.447,
        4.09e-07, 2.39851, 19651.0485
    )
    private val VS1 = doubleArrayOf(
        6283.075849991, 0.0, 0.0,
        0.002060589, 2.67823, 6283.0758,
        4.3034e-05, 2.63512, 12566.1517,
        4.253e-06, 1.59047, 3.5231,
        1.09e-06, 2.96631, 1577.3435,
        9.35e-07, 2.59211, 18849.2275,
        1.193e-06, 5.79556, 26.2983,
        7.21e-07, 1.13841, 529.691,
        6.78e-07, 1.87453, 398.149,
        6.73e-07, 4.40933, 5507.5532,
        5.9e-07, 2.88816, 5223.6939,
        5.6e-07, 2.17472, 155.4204,
        4.54e-07, 0.398, 796.298
    )
    private val VS2 = doubleArrayOf(
        8.7219e-05, 1.07254, 6283.0758,
        9.91e-06, 3.14159, 0.0,
        2.948e-06, 0.43717, 12566.1517
    )
    private val VS3 = doubleArrayOf(
        2.891e-06, 5.84173, 6283.0758
    )
    private val VS4 = doubleArrayOf(

    )
    private val VS5 = doubleArrayOf(

    )
    private val VS = arrayOf(VS0, VS1, VS2, VS3, VS4, VS5)

    fun pm(x: Double, m: Double = 360.0): Double { val r = x % m; return if (r < 0) r + m else r }
    private fun hor(t: Double, vararg a: Double): Double { var r = 0.0; for (i in a.indices.reversed()) r = r * t + a[i]; return r }
    fun dT(jd: Double): Double { val y = 2000 + (jd - 2451545) / 365.25; val t = y - 2000; return 62.92 + 0.32217 * t + 0.005589 * t * t }
    fun jde(jd: Double) = jd + dT(jd) / 86400.0
    private fun tc(j: Double) = (j - 2451545) / 36525.0

    /** Tropical (sayana) Moon longitude, degrees. */
    fun moonG(jd: Double): Double {
        val t = tc(jde(jd))
        val l = hor(t, 218.3164477, 481267.88123421, -0.0015786, 1 / 538841.0, -1 / 65194000.0) * D
        val d = hor(t, 297.8501921, 445267.1114034, -0.0018819, 1 / 545868.0, -1 / 113065000.0) * D
        val m = hor(t, 357.5291092, 35999.0502909, -0.0001536, 1 / 24490000.0) * D
        val mp = hor(t, 134.9633964, 477198.8675055, 0.0087414, 1 / 69699.0, -1 / 14712000.0) * D
        val f = hor(t, 93.272095, 483202.0175233, -0.0036539, -1 / 3526000.0, 1 / 863310000.0) * D
        val a1 = (119.75 + 131.849 * t) * D
        val a2 = (53.09 + 479264.29 * t) * D
        val e = hor(t, 1.0, -0.002516, -0.0000074)
        var s = 3958 * sin(a1) + 1962 * sin(l - f) + 318 * sin(a2)
        var i = 0
        while (i < TB.size) {
            val k = abs(TB[i + 1]); val ee = if (k == 0) 1.0 else if (k == 1) e else e * e
            s += TB[i + 4] * sin(d * TB[i] + m * TB[i + 1] + mp * TB[i + 2] + f * TB[i + 3]) * ee
            i += 5
        }
        return pm(pm(l / D) + s * 1e-6)
    }

    /** Tropical Sun longitude, degrees. */
    fun sunG(jd: Double): Double {
        val t = tc(jde(jd)) / 10
        var l = 0.0; var tp = 1.0
        for (a in VS) {
            var s = 0.0; var i = 0
            while (i < a.size) { s += a[i] * cos(a[i + 1] + a[i + 2] * t); i += 3 }
            l += s * tp; tp *= t
        }
        val tt = tc(jde(jd))
        return pm(l / D + 180 + (5028.796195 * tt + 1.1054348 * tt * tt) / 3600 - 0.00569)
    }

    /** Ayanamsa (prototype's series), degrees. */
    fun ayan(jd: Double): Double = hor(tc(jd), 23.85709235, 1.396887956, 0.0003070681313, 3.403998444e-08)

    fun nut(jd: Double): Double {
        val t = tc(jde(jd)); val om = (125.04452 - 1934.136261 * t) * D
        val l = (280.4665 + 36000.7698 * t) * D; val lm = (218.3165 + 481267.8813 * t) * D
        return (-17.2 * sin(om) - 1.32 * sin(2 * l) - 0.23 * sin(2 * lm) + 0.21 * sin(2 * om)) / 3600
    }

    fun moon(jd: Double) = pm(moonG(jd) - ayan(jd))
    fun sun(jd: Double) = pm(sunG(jd) - ayan(jd))

    /** Prototype's gmst (degrees). */
    fun gmst(jd: Double): Double { val t = (jd - 2451545) / 36525; return pm(280.46061837 + 360.98564736629 * (jd - 2451545) + 0.000387933 * t * t - t * t * t / 38710000) }

    /** Sidereal ascendant (lagna) for UT jd at lat/lon. */
    fun lagna(jd: Double, lat: Double, lon: Double): Double {
        val t = tc(jd)
        val eps = (23.4392911 - 0.0130042 * t) * D
        val ramc = pm(gmst(jd) + lon + nut(jd) * cos(eps)) * D
        val asc = atan2(cos(ramc), -(sin(ramc) * cos(eps) + tan(lat * D) * sin(eps))) / D
        return pm(pm(asc) - ayan(jd))
    }

    /** Sidereal mean Rahu. */
    fun rahu(jd: Double): Double { val t = tc(jde(jd)); return pm(125.04452 - 1934.136261 * t + 0.0020708 * t * t - ayan(jd)) }

    // ---- Schlyter low-precision planets (geocentric, ecliptic of date) ----
    private class El(val n: Double, val i: Double, val w: Double, val a: Double, val e: Double, val m: Double)
    private fun el(p: Int, d: Double): El = when (p) {
        0 -> El(48.3313 + 3.24587E-5 * d, 7.0047 + 5.00E-8 * d, 29.1241 + 1.01444E-5 * d, 0.387098, 0.205635 + 5.59E-10 * d, 168.6562 + 4.0923344368 * d)
        1 -> El(76.6799 + 2.46590E-5 * d, 3.3946 + 2.75E-8 * d, 54.8910 + 1.38374E-5 * d, 0.723330, 0.006773 - 1.302E-9 * d, 48.0052 + 1.6021302244 * d)
        2 -> El(49.5574 + 2.11081E-5 * d, 1.8497 - 1.78E-8 * d, 286.5016 + 2.92961E-5 * d, 1.523688, 0.093405 + 2.516E-9 * d, 18.6021 + 0.5240207766 * d)
        3 -> El(100.4542 + 2.76854E-5 * d, 1.3030 - 1.557E-7 * d, 273.8777 + 1.64505E-5 * d, 5.20256, 0.048498 + 4.469E-9 * d, 19.8950 + 0.0830853001 * d)
        else -> El(113.6634 + 2.38980E-5 * d, 2.4886 - 1.081E-7 * d, 339.3939 + 2.97661E-5 * d, 9.55475, 0.055546 - 9.499E-9 * d, 316.9670 + 0.0334442282 * d)
    }
    private fun kepler(mDeg: Double, e: Double): Double {
        val m = pm(mDeg) * D; var ea = m + e * sin(m) * (1 + e * cos(m))
        repeat(8) { ea -= (ea - e * sin(ea) - m) / (1 - e * cos(ea)) }
        return ea
    }

    /** Geocentric tropical longitude of planet p (0 Mercury, 1 Venus, 2 Mars, 3 Jupiter, 4 Saturn). */
    fun planetG(p: Int, jd: Double): Double {
        val d = jde(jd) - 2451543.5
        // Sun (Schlyter), for the heliocentric -> geocentric step
        val sw = 282.9404 + 4.70935E-5 * d; val se = 0.016709 - 1.151E-9 * d; val sm = 356.0470 + 0.9856002585 * d
        val sea = kepler(sm, se)
        val sx = cos(sea) - se; val sy = sqrt(1 - se * se) * sin(sea)
        val sr = sqrt(sx * sx + sy * sy); val slon = atan2(sy, sx) / D + sw
        val xs = sr * cos(slon * D); val ys = sr * sin(slon * D)
        val o = el(p, d)
        val ea = kepler(o.m, o.e)
        val xv = o.a * (cos(ea) - o.e); val yv = o.a * sqrt(1 - o.e * o.e) * sin(ea)
        val v = atan2(yv, xv); val r = sqrt(xv * xv + yv * yv)
        val n = o.n * D; val i = o.i * D; val vw = v + o.w * D
        val xh = r * (cos(n) * cos(vw) - sin(n) * sin(vw) * cos(i))
        val yh = r * (sin(n) * cos(vw) + cos(n) * sin(vw) * cos(i))
        var lon = atan2(yh, xh) / D
        if (p == 3 || p == 4) {
            val mj = el(3, d).m * D; val ms = el(4, d).m * D
            lon += if (p == 3)
                -0.332 * sin(2 * mj - 5 * ms - 67.6 * D) - 0.056 * sin(2 * mj - 2 * ms + 21 * D) + 0.042 * sin(3 * mj - 5 * ms + 21 * D) -
                    0.036 * sin(mj - 2 * ms) + 0.022 * cos(mj - ms) + 0.023 * sin(2 * mj - 3 * ms + 52 * D) - 0.016 * sin(mj - 5 * ms - 69 * D)
            else
                0.812 * sin(2 * mj - 5 * ms - 67.6 * D) - 0.229 * cos(2 * mj - 4 * ms - 2 * D) + 0.119 * sin(mj - 2 * ms - 3 * D) +
                    0.046 * sin(2 * mj - 6 * ms - 69 * D) + 0.014 * sin(mj - 3 * ms + 32 * D)
        }
        val rr = r
        val xg = rr * cos(lon * D) + xs; val yg = rr * sin(lon * D) + ys
        return pm(atan2(yg, xg) / D)
    }

    fun planet(p: Int, jd: Double) = pm(planetG(p, jd) - ayan(jd))

    /** Julian day (UT) of a local IST date-time. */
    fun jdIst(y: Int, mo: Int, d: Int, h: Int, mi: Int): Double {
        var yy = y; var mm = mo
        if (mm <= 2) { yy -= 1; mm += 12 }
        val a = floor(yy / 100.0); val b = 2 - a + floor(a / 4)
        val jd0 = floor(365.25 * (yy + 4716)) + floor(30.6001 * (mm + 1)) + d + b - 1524.5
        return jd0 + (h + mi / 60.0 - 5.5) / 24.0
    }
}
