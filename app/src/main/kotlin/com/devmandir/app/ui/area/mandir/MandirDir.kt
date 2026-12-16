package com.devmandir.app.ui.area.mandir

import com.devmandir.app.panchang.Aarti
import com.devmandir.app.panchang.Mandir
import com.devmandir.app.ui.AppState
import kotlin.math.roundToInt

/*
 * Temple directory helpers over app.mandirs (assets/mandir/temples.json, merged by tools/merge_temples.py).
 * Only checked facts are in the data; a blank field means "not verified" and the screens hide it.
 */
object MandirDir {
    /** Live darshan temples first in this order, then the rest by name. */
    val LIVE_ORDER = listOf("kashi_vishwanath", "mahakaleshwar", "somnath", "siddhivinayak", "vaishno_devi", "tirupati", "ram_mandir")

    /** Photos bundled with the app, by temple id. */
    private val PICS = mapOf("kashi_vishwanath" to "mandir_kashi.webp", "siddhivinayak" to "mandir_siddhivinayak.webp",
        "vaishno_devi" to "mandir_vaishno.webp", "mahakaleshwar" to "mandir_mahakal.webp", "badrinath" to "mandir_badrinath.webp")

    fun pic(m: Mandir?, name: String): String? = m?.let { PICS[it.id] ?: it.pic.takeIf { p -> p.isNotEmpty() }?.let { p -> "mp/$p" } }
        ?: com.devmandir.app.ui.area.home.TemplePics.forName(name)

    /** Credit line for a freely licensed photo ("फ़ोटो: author, licence, Wikimedia Commons"); null for the app's own pictures. */
    fun picCredit(m: Mandir?): String? = m?.takeIf { it.id !in PICS && it.pic.isNotEmpty() && it.picBy.isNotEmpty() }
        ?.let { "फ़ोटो: ${it.picBy}, ${it.picLic}, Wikimedia Commons" }

    private fun norm(s: String) = s.replace("श्री", "").replace("मंदिर", "").replace("धाम", "").replace(Regex("[\\s\\-–·,.()]"), "")

    /**
     * Temple for a page argument: an id ("kashi_vishwanath"), a Hindi or English name ("काशी विश्वनाथ"),
     * "name|sub", or a list index ("2"). Null when it isn't in the data.
     */
    fun find(app: AppState, arg: String?): Mandir? {
        val list = app.mandirs
        if (list.isEmpty()) return null
        val a = arg?.trim().orEmpty().substringBefore('|').trim()
        if (a.isEmpty()) return list.firstOrNull { it.id == "kashi_vishwanath" } ?: list.first()
        list.firstOrNull { it.id == a.lowercase() }?.let { return it }
        // ids the virtual mandir uses, when the directory names that temple another way
        TpData.IDS[a.lowercase()]?.let { (n, _) -> return find(app, n) }
        a.toIntOrNull()?.let { return list.getOrNull(it) }
        list.firstOrNull { it.n == a || it.en.equals(a, true) }?.let { return it }
        val k = norm(a)
        if (k.length < 2) return null
        list.firstOrNull { norm(it.n) == k }?.let { return it }
        return list.firstOrNull { norm(it.n).startsWith(k) || k.startsWith(norm(it.n)) }
    }

    fun km(a: Mandir, b: Mandir): Double = Mandir.km(a.lat, a.lon, b.lat, b.lon)

    /** Distance from the user's city (saved or located), rounded km; null if the city isn't known. */
    fun kmFromCity(app: AppState, m: Mandir): Int? = if (m.lat.isNaN()) null else app.city?.let { Mandir.km(it.lat, it.lon, m.lat, m.lon).roundToInt() }

    fun nearest(app: AppState, m: Mandir, n: Int): List<Pair<Mandir, Int>> =
        if (m.lat.isNaN()) emptyList() else app.mandirs.filter { it.id != m.id && !it.lat.isNaN() }.map { it to km(m, it).roundToInt() }.sortedBy { it.second }.take(n)

    fun liveList(app: AppState): List<Mandir> {
        val live = app.mandirs.filter { it.live.isNotEmpty() }
        val first = LIVE_ORDER.mapNotNull { id -> live.firstOrNull { it.id == id } }
        return first + live.filter { it !in first }.sortedBy { it.n }
    }

    /** Next aarti after [now] (minutes of the day): (aarti, true when it is tomorrow's first). */
    fun nextAarti(m: Mandir, now: Int): Pair<Aarti, Boolean>? {
        if (m.aarti.isEmpty()) return null
        return m.aarti.firstOrNull { it.time > now }?.let { it to false } ?: (m.aarti.first() to true)
    }

    /** The aarti going on now: started within the last 40 minutes. */
    fun aartiNow(m: Mandir, now: Int): Aarti? = m.aarti.lastOrNull { now >= it.time && now < it.time + 40 }

    fun hm(min: Int): String = "%02d:%02d".format(min / 60 % 24, min % 60)

    fun kmText(km: Int): String = if (km < 1) "1 कि.मी. से कम" else "${com.devmandir.app.ui.area.mandir.grp(km)} कि.मी."

    /** Source domains for the "स्रोत" line. */
    fun domains(m: Mandir): List<String> = m.src.mapNotNull {
        it.substringAfter("://").substringBefore('/').removePrefix("www.").takeIf { d -> d.isNotEmpty() }
    }.distinct()

    /** "2026-12-16" -> "16 दिसंबर 2026". */
    fun dateHi(iso: String): String = try {
        com.devmandir.app.ui.S.dateLong(java.time.LocalDate.parse(iso))
    } catch (e: Exception) { iso }

    // the user's own offerings for today (दीप / फूल / शंख), kept in prefs per day
    private fun ofKey(app: AppState, k: Int) = "mandir_of_${app.today()}_$k"
    fun offerings(app: AppState, k: Int): Int = app.prefs.get(ofKey(app, k))?.toIntOrNull() ?: 0
    fun offer(app: AppState, k: Int) { app.prefs.put(ofKey(app, k), (offerings(app, k) + 1).toString()) }

    fun mapsUrl(m: Mandir) = "https://www.google.com/maps/search/?api=1&query=" +
        (if (m.lat.isNaN()) java.net.URLEncoder.encode("${m.en.ifEmpty { m.n }} ${m.city}", "UTF-8") else "${m.lat},${m.lon}")

    fun shareText(m: Mandir): String = buildString {
        append(m.n)
        val place = listOf(m.city, m.st).filter { it.isNotEmpty() }.joinToString(", ")
        if (place.isNotEmpty()) append(" · ").append(place)
        if (m.darshan.isNotEmpty()) append("\nदर्शन: ").append(m.darshan)
        append("\n").append(mapsUrl(m))
        append("\nदेव मंदिर ऐप से")
    }
}
