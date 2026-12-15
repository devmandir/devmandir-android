package com.devmandir.app.panchang

import java.time.YearMonth

/**
 * Published muhurat lists (assets/muhurat_lists.txt), used only to cross-check our own computed days:
 * a day is shown when our rules give it AND the published list for that month has it.
 * Lines: "kind YYYY-MM: d,d,d" (an empty list means the source gives no day that month); "#" starts a comment.
 */
class MuhuratLists(private val byKind: Map<String, Map<YearMonth, Set<Int>>>) {
    /** Days of [month] in the published list for [kind], or null when no list covers that month. */
    fun days(kind: String, month: YearMonth): Set<Int>? = byKind[kind]?.get(month)

    /** True when any list covers [month]. */
    fun covers(month: YearMonth): Boolean = byKind.values.any { month in it }

    /** Last month covered by any list. */
    val lastMonth: YearMonth? get() = byKind.values.flatMap { it.keys }.maxOrNull()

    companion object {
        fun parse(text: String): MuhuratLists {
            val m = mutableMapOf<String, MutableMap<YearMonth, Set<Int>>>()
            for (raw in text.lineSequence()) {
                val line = raw.trim()
                if (line.isEmpty() || line.startsWith("#")) continue
                val sp = line.indexOf(' '); val colon = line.indexOf(':')
                if (sp <= 0 || colon <= sp) throw PanchangDataException("muhurat_lists: bad line: $line")
                val kind = line.substring(0, sp)
                val ym = YearMonth.parse(line.substring(sp + 1, colon).trim())
                val days = line.substring(colon + 1).split(',').map { it.trim() }.filter { it.isNotEmpty() }.map { it.toInt() }.toSet()
                m.getOrPut(kind) { mutableMapOf() }[ym] = days
            }
            return MuhuratLists(m)
        }
    }
}
