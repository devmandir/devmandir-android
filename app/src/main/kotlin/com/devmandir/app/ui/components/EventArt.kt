package com.devmandir.app.ui.components

import com.devmandir.app.panchang.CalendarEvent
import java.time.DayOfWeek

/**
 * Ami's pictures for vrat and festivals (assets/ui/vrat/). Every place that shows a vrat or festival
 * (home cards, event rows, the event sheet) asks [of] for its picture and falls back to a small lamp when
 * there is none. Exact names are in [EventArtData]; the rules below cover vrats named by weekday or month.
 */
object EventArt {
    /** Weekday file suffix, Sunday first (प्रदोष takes its name from the weekday it falls on). */
    private val WD = listOf("ravi", "som", "bhaum", "budh", "guru", "shukra", "shani")

    private fun file(slug: String) = "vrat/$slug.webp"

    /** Image name for [img] / [DmImage], or null when the event has no picture yet. */
    fun of(e: CalendarEvent): String? {
        val n = e.nameHi
        // Ami, 17 Dec: one picture per weekday (रवि, सोम, भौम, बुध, गुरु, शुक्र, शनि प्रदोष)
        if (n.contains("प्रदोष")) return file("pradosh_${WD[e.date.dayOfWeek.value % 7]}")
        EventArtData.EXACT[n]?.let { return file(it) }
        val d = EventArtData
        return file(when {
            // each month's संकष्टी has its own गणेश (लंबोदर in माघ, वक्रतुंड in कार्तिक, ...); विभुवन in an adhik maas
            n.contains("संकष्टी") -> if (e.adhika) d.vibhuvan else e.masaHi?.let { d.SANKASHTI[it] } ?: d.sankashti
            n.contains("संक्रान्ति") || n.contains("संक्रांति") ->
                d.SANKRANTI.entries.firstOrNull { n.startsWith(it.key) || n.startsWith(it.key.replace("ुं", "ुम्")) }?.value ?: d.sankranti
            n.contains("अमावस्या") -> when (e.date.dayOfWeek) {
                DayOfWeek.MONDAY -> d.somvati
                DayOfWeek.SATURDAY -> d.shanishchari
                else -> d.amavasya
            }
            n.contains("पूर्णिमा") -> d.purnima
            n.contains("एकादशी") -> d.ekadashi
            n == "विनायक चतुर्थी" -> if (e.masaHi == "माघ" && !e.adhika) d.ganeshJayanti else d.vinayaka
            n == "मासिक शिवरात्रि" -> d.masikShivratri
            else -> return null
        })
    }
}
