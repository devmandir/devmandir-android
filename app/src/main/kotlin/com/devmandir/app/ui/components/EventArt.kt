package com.devmandir.app.ui.components

import com.devmandir.app.panchang.CalendarEvent

/**
 * Ami's pictures for vrat and festivals (assets/ui/vrat/). Every place that shows a vrat or festival
 * (home cards, event rows, the event sheet) asks [of] for its picture and falls back to its own icon when
 * there is none. To add more, put the files in assets/ui/vrat/ and add one rule here.
 */
object EventArt {
    /** Weekday file suffix, Sunday first (प्रदोष takes its name from the weekday it falls on). */
    private val WD = listOf("ravi", "som", "bhaum", "budh", "guru", "shukra", "shani")

    private class Rule(val match: (CalendarEvent) -> Boolean, val file: (CalendarEvent) -> String)

    private val RULES = listOf(
        // Ami, 17 Dec: one picture per weekday (रवि, सोम, भौम, बुध, गुरु, शुक्र, शनि प्रदोष)
        Rule({ it.nameHi.contains("प्रदोष") }) { "vrat/pradosh_${WD[it.date.dayOfWeek.value % 7]}.webp" },
    )

    /** Image name for [img] / [DmImage], or null when the event has no picture yet. */
    fun of(e: CalendarEvent): String? = RULES.firstOrNull { it.match(e) }?.file?.invoke(e)
}
