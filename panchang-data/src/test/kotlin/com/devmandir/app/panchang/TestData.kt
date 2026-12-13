package com.devmandir.app.panchang

import java.io.File
import java.time.LocalDate
import kotlin.test.assertEquals

object TestData {
    val dir = File(System.getenv("PANCHANG_DIR") ?: "/mnt/project-files/kundli-engine/app_data/assets/panchang")
    val repo: PanchangRepository by lazy { AssetPanchangRepository(folderOpener(dir)) }

    /** "2027-01-02T07:14" relative to [base] -> minutes from base's midnight. */
    fun isoToMins(iso: String, base: LocalDate): Int {
        val d = LocalDate.parse(iso.substring(0, 10))
        val h = iso.substring(11, 13).toInt(); val m = iso.substring(14, 16).toInt()
        return ((d.toEpochDay() - base.toEpochDay()) * 1440).toInt() + h * 60 + m
    }

    fun assertTime(iso: String?, actual: Mins?, base: LocalDate, what: String) {
        if (iso == null) { assertEquals(null, actual, what); return }
        assertEquals(isoToMins(iso, base), actual, "$what minutes")
        assertEquals(iso.substring(11, 16), TimeFmt.hhmm(actual!!), "$what HH:MM")
    }
}
