package com.devmandir.app.panchang

import java.io.File
import java.time.LocalDate
import kotlin.test.Test

/** Writes our computed days per kind and month to MUHURAT_DUMP (only when that env var is set). */
class MuhuratDump {
    @Test fun dump() {
        val out = System.getenv("MUHURAT_DUMP") ?: return
        val g = GocharData.parse(File(System.getenv("GOCHAR_JSON") ?: "../app/src/main/assets/gochar.json").readText())
        val sb = StringBuilder()
        for (k in Muhurat.kinds) {
            var m = LocalDate.of(2026, 1, 1)
            while (m.year <= 2030) {
                val ds = (1..m.lengthOfMonth()).mapNotNull { n ->
                    val d = try { TestData.repo.day("delhi", m.withDayOfMonth(n), null) } catch (e: Exception) { null } ?: return@mapNotNull null
                    if (Muhurat.ok(k, d, g.sign("Su", d.date), g)) n else null
                }
                sb.append("${k.id} ${m.year}-${"%02d".format(m.monthValue)}: ${ds.joinToString(",")}\n")
                m = m.plusMonths(1)
            }
        }
        File(out).writeText(sb.toString())
    }
}
