package com.devmandir.app.panchang

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Planet positions for the gochar page and the muhurat rules, from gochar.json (tools/gen_gochar.py, made
 * with the kundli engine: Swiss Ephemeris, Lahiri, the same as the panchang files). Times are India time.
 * Planets: "Su","Ma","Me","Ju","Ve","Sa","Ra","Ke" (the Moon comes from the day files).
 */
class GocharData private constructor(
    private val start: LocalDate,
    private val lon: Map<String, DoubleArray>,
    val ingresses: List<Ingress>,
    val stations: List<Station>,
    val asta: List<Asta>,
) {
    data class Ingress(val time: LocalDateTime, val planet: String, val fromSign: Int, val toSign: Int)
    /** [retro] true: the planet turns retrograde (वक्री) at [time]; false: turns direct (मार्गी). */
    data class Station(val time: LocalDateTime, val planet: String, val retro: Boolean)
    /** Combust (अस्त) from [first] to [last], both days included. */
    data class Asta(val first: LocalDate, val last: LocalDate, val planet: String)

    val firstDay: LocalDate get() = start
    val lastDay: LocalDate get() = start.plusDays((lon.values.first().size - 1).toLong())

    /** Sidereal longitude at 05:30 India time on [d], or null outside the file. */
    fun longitude(planet: String, d: LocalDate): Double? {
        val a = lon[planet] ?: return null
        val k = java.time.temporal.ChronoUnit.DAYS.between(start, d).toInt()
        return if (k in a.indices) a[k] else null
    }

    fun sign(planet: String, d: LocalDate): Int? = longitude(planet, d)?.let { (it / 30).toInt() % 12 }

    /** Retrograde on [d] (between a "turns retrograde" and the next "turns direct"). Rahu/Ketu always. */
    fun retro(planet: String, d: LocalDate): Boolean {
        if (planet == "Ra" || planet == "Ke") return true
        val t = d.atTime(5, 30)
        return stations.lastOrNull { it.planet == planet && !it.time.isAfter(t) }?.retro ?: false
    }

    fun isAsta(planet: String, d: LocalDate): Boolean = asta.any { it.planet == planet && !d.isBefore(it.first) && !d.isAfter(it.last) }

    companion object {
        fun parse(text: String): GocharData {
            val root = MiniJson.parse(text) as? Map<*, *> ?: throw PanchangDataException("gochar.json: not an object")
            val start = LocalDate.parse(root["start"] as String)
            val lon = (root["lon"] as Map<*, *>).entries.associate { (k, v) ->
                k as String to (v as List<*>).map { (it as Number).toDouble() }.toDoubleArray()
            }
            fun dt(s: Any?) = LocalDateTime.parse(s as String)
            val ing = (root["ing"] as List<*>).map { val r = it as List<*>; Ingress(dt(r[0]), r[1] as String, (r[2] as Number).toInt(), (r[3] as Number).toInt()) }
            val st = (root["retro"] as List<*>).map { val r = it as List<*>; Station(dt(r[0]), r[1] as String, r[2] == "R") }
            val asta = (root["asta"] as List<*>).map { val r = it as List<*>; Asta(LocalDate.parse(r[0] as String), LocalDate.parse(r[1] as String), r[2] as String) }
            return GocharData(start, lon, ing, st, asta)
        }
    }
}
