package com.devmandir.app.ui.area.jyotish

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.Prefs
import java.util.WeakHashMap

/** One saved birth profile (prototype S.profs entry): n, g, d (ISO yyyy-mm-dd), t (HH:MM), p, m, o. */
data class Prof(val n: String, val g: String, val d: String, val t: String, val p: String, val m: String = "अविवाहित", val o: String = "नौकरी")

/** Saved matching (prototype MS entry). */
data class Match(val b: Prof, val g: Prof, val sc: Double)

/** One row in मेरी रिपोर्ट्स (prototype REPORTS). kind: "doc" or "heart". */
data class MyReport(val t: String, val s: String, val d: String, val c: Long, val kind: String = "doc")

/** भविष्य देखें profile (prototype PR entry). */
data class FProf(val n: String, val r: String, val g: String, val iso: String, val t: String, val p: String, val nt: Boolean = false)

/** History of भविष्य questions (prototype FH). */
data class FHist(val c: String, val q: String, val pn: String, val dt: String)

/**
 * State of the jyotish pages, kept per app (keyed by its Prefs) so it lives while pages are pushed / popped,
 * and saved in prefs under "jyotish_*" keys.
 */
class JyStore(private val prefs: Prefs) {
    // ---- profiles shared by कुंडली, जन्म प्रोफ़ाइल and the report flow (prototype S.profs) ----
    val profs = mutableStateListOf<Prof>()
    var sel by mutableStateOf(0)
    val recent = mutableStateListOf<Prof>()
    val matches = mutableStateListOf<Match>()
    val reports = mutableStateListOf<MyReport>()
    val fprofs = mutableStateListOf<FProf>()
    val fhist = mutableStateListOf<FHist>()

    // ---- kundli page ----
    var kTab by mutableStateOf("new")
    var mTab by mutableStateOf("new")
    var kForm by mutableStateOf(KForm())
    var mForm by mutableStateOf(MForm())
    var kSave by mutableStateOf(true)
    var mSave by mutableStateOf(true)
    var kOpenQ by mutableStateOf("")
    var mOpenQ by mutableStateOf("")
    var kCloud by mutableStateOf(false)
    var mCloud by mutableStateOf(false)
    var kResult by mutableStateOf<Prof?>(null)
    var mResult by mutableStateOf<Match?>(null)

    // ---- rashi ----
    var rsel by mutableStateOf(0)
    var rt by mutableStateOf(0)
    /** Whose राशिफल: index into [profs], -1 सामान्य (the chosen rashi alone), -2 not picked yet (the first rashifal profile, else सामान्य). */
    var rprof by mutableStateOf(-2)
    /** Profiles the user added to the राशिफल page, by [profKey]; only these show there. */
    val rprofs = mutableStateListOf<String>()
    fun profKey(p: Prof) = "${p.n}|${p.d}|${p.t}"
    /** Indexes into [profs] of the राशिफल profiles that still exist, in the order they were added. */
    fun rashiProfs(): List<Int> = rprofs.mapNotNull { k -> profs.indexOfFirst { profKey(it) == k }.takeIf { it >= 0 } }
    fun saveRprofs() { prefs.put("jyotish_rprofs", rprofs.joinToString("\n")) }
    /** True once profiles were saved on this phone (false while only the two sample profiles are there). */
    var ownProfs = false
        private set

    // ---- reports ----
    var repCat by mutableStateOf("all")
    var repCur by mutableStateOf(0)
    /** rpd state: 0 idle, 1 making, 2 done. */
    var repState by mutableStateOf(0)

    // ---- palm / face: has photo, language, result state (0 none, 1 busy, 2 shown) ----
    val photo = mutableStateMapOf2()
    val lang = mutableStateMapOf2()
    val res = mutableStateMapOf2()

    // ---- भविष्य देखें (prototype FS) ----
    var fc by mutableStateOf("नौकरी")
    var fq by mutableStateOf("")
    var fown by mutableStateOf(false)
    var fownText by mutableStateOf("")
    var fp by mutableStateOf(0)
    var fpEdit by mutableStateOf(-2)  // -2 closed, -1 new, >=0 edit
    var fpForm by mutableStateOf(FProf("", "स्वयं", "पुरुष", "1990-08-14", "06:30", "", false))

    init { load() }

    fun question(): String = if (fown) fownText.trim() else fq

    // ---------------------------------------------------------------- persistence
    private fun load() {
        val p = read("jyotish_profs")
        ownProfs = p != null
        if (p != null) p.forEach { f -> if (f.size >= 7) profs.add(Prof(f[0], f[1], f[2], f[3], f[4], f[5], f[6])) }
        else profs.addAll(listOf(
            Prof("अर्जुन", "पुरुष", "1995-08-15", "06:30", "आगरा, उत्तर प्रदेश", "अविवाहित", "नौकरी"),
            Prof("सीमा", "महिला", "1997-03-02", "09:10", "जयपुर, राजस्थान", "विवाहित", "गृहिणी"),
        ))
        sel = prefs.get("jyotish_sel")?.toIntOrNull()?.coerceIn(0, (profs.size - 1).coerceAtLeast(0)) ?: 0
        recent.addAll(profs.take(3))
        val rp = prefs.get("jyotish_rprofs")
        if (rp != null) rprofs.addAll(rp.split("\n").filter { it.isNotBlank() })
        else if (ownProfs) profs.getOrNull(sel)?.let { rprofs.add(profKey(it)) }
        val m = read("jyotish_match")
        if (m != null) m.forEach { f -> if (f.size >= 9) matches.add(Match(Prof(f[0], "", f[1], f[2], f[3]), Prof(f[4], "", f[5], f[6], f[7]), f[8].toDoubleOrNull() ?: 27.0)) }
        else if (profs.isNotEmpty()) {
            val a = profs[0]; val b = profs.getOrElse(1) { profs[0] }
            matches.add(Match(a, b, 27.0))
        }
        val r = read("jyotish_reports")
        if (r != null) r.forEach { f -> if (f.size >= 5) reports.add(MyReport(f[0], f[1], f[2], f[3].toLongOrNull() ?: 0xFFBA3408, f[4])) }
        else reports.addAll(listOf(
            MyReport("कुंडली रिपोर्ट", "नमूना", "20 नव॰ 2026", 0xFFBA3408, "doc"),
            MyReport("कुंडली मिलान रिपोर्ट", "नमूना", "12 नव॰ 2026", 0xFFC62828, "heart"),
        ))
        val fpr = read("jyotish_fprofs")
        if (fpr != null) fpr.forEach { f -> if (f.size >= 7) fprofs.add(FProf(f[0], f[1], f[2], f[3], f[4], f[5], f[6] == "1")) }
        else fprofs.addAll(listOf(
            FProf("राम शर्मा", "स्वयं", "पुरुष", "1990-08-14", "06:30", "जम्मू, जम्मू-कश्मीर"),
            FProf("सीता शर्मा", "परिवार", "महिला", "1993-02-03", "18:10", "दिल्ली"),
        ))
        read("jyotish_fhist")?.forEach { f -> if (f.size >= 4) fhist.add(FHist(f[0], f[1], f[2], f[3])) }
    }

    fun saveProfs() { ownProfs = true; write("jyotish_profs", profs.map { listOf(it.n, it.g, it.d, it.t, it.p, it.m, it.o) }); prefs.put("jyotish_sel", sel.toString()) }
    fun saveMatches() { write("jyotish_match", matches.map { listOf(it.b.n, it.b.d, it.b.t, it.b.p, it.g.n, it.g.d, it.g.t, it.g.p, it.sc.toString()) }) }
    fun saveReports() { write("jyotish_reports", reports.map { listOf(it.t, it.s, it.d, it.c.toString(), it.kind) }) }
    fun saveFProfs() { write("jyotish_fprofs", fprofs.map { listOf(it.n, it.r, it.g, it.iso, it.t, it.p, if (it.nt) "1" else "0") }) }
    fun saveFHist() { write("jyotish_fhist", fhist.take(5).map { listOf(it.c, it.q, it.pn, it.dt) }) }

    private fun read(key: String): List<List<String>>? {
        val s = prefs.get(key) ?: return null
        if (s.isEmpty()) return emptyList()
        return s.split(REC).map { it.split(FLD) }
    }
    private fun write(key: String, rows: List<List<String>>) {
        prefs.put(key, rows.joinToString(REC) { r -> r.joinToString(FLD) { it.replace(REC, " ").replace(FLD, " ") } })
    }

    /** Prototype save(p): same name + date updates, else adds; moves it to the front of "recent". Returns true when it existed. */
    fun saveProf(p: Prof): Boolean {
        val i = profs.indexOfFirst { it.n == p.n && it.d == p.d }
        val had = i >= 0
        if (had) profs[i] = p else profs.add(p)
        touch(p)
        saveProfs()
        return had
    }

    fun touch(p: Prof) {
        recent.removeAll { it.n == p.n && it.d == p.d }
        recent.add(0, p)
        while (recent.size > 3) recent.removeAt(recent.size - 1)
    }

    fun deleteProf(i: Int) {
        val p = profs.removeAt(i)
        recent.removeAll { it.n == p.n && it.d == p.d }
        if (sel >= profs.size) sel = 0
        saveProfs()
    }

    fun addReport(r: MyReport) { reports.add(0, r); saveReports() }

    companion object {
        private const val REC = "\u001E"
        private const val FLD = "\u001F"
        private val stores = WeakHashMap<Prefs, JyStore>()
        fun of(app: AppState): JyStore = synchronized(stores) { stores.getOrPut(app.prefs) { JyStore(app.prefs) } }
    }
}

/** कुंडली form fields (date as typed DD/MM/YYYY, time HH:MM). */
data class KForm(val n: String = "", val d: String = "", val t: String = "", val p: String = "", val g: String = "पुरुष",
                 val m: String = "अविवाहित", val o: String = "नौकरी", val bad: Set<String> = emptySet())

/** मिलान form: 8 fields (वर n d t p, वधू n d t p). */
data class MForm(val f: List<String> = List(8) { "" }, val bad: Set<Int> = emptySet())

/** Small observable string map (palm / face state). */
class StrMap {
    private val m = androidx.compose.runtime.mutableStateMapOf<String, String>()
    operator fun get(k: String): String? = m[k]
    operator fun set(k: String, v: String?) { if (v == null) m.remove(k) else m[k] = v }
}
fun mutableStateMapOf2() = StrMap()

val AppState.jy: JyStore get() = JyStore.of(this)
