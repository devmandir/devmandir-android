package com.devmandir.app.panchang

/**
 * Temple directory (assets/mandir/temples.json, merged by tools/merge_temples.py from checked sources).
 * Blank strings / empty lists mean "not verified", and the UI hides them.
 */
data class Aarti(val name: String, val time: Mins)

data class Mandir(
    val id: String,
    val n: String,
    val en: String,
    val dev: String,
    val deity: String,
    val city: String,
    val st: String,
    val lat: Double,
    val lon: Double,
    val cir: List<String>,
    val intro: String,
    val est: String,
    val open: String,
    val darshan: String,
    val aarti: List<Aarti>,
    val aartiNote: String,
    val fee: String,
    val dress: String,
    val photo: String,
    val rail: String,
    val air: String,
    val road: String,
    val addr: String,
    val best: String,
    val fest: List<String>,
    val web: String,
    val live: String,
    val liveName: String,
    val src: List<String>,
    val checked: String,
    /** Freely licensed photo (assets/ui/mp/<file>) and its credit: author, licence, source page. Empty when none. */
    val pic: String = "",
    val picBy: String = "",
    val picLic: String = "",
    val picPage: String = "",
) {
    companion object {
        fun parseAll(text: String): List<Mandir> {
            val root = MiniJson.parse(text) as? List<*> ?: throw PanchangDataException("temples.json: not an array")
            return root.mapNotNull { (it as? Map<*, *>)?.let { m -> runCatching { from(m) }.getOrNull() } }
        }

        private fun from(m: Map<*, *>): Mandir {
            fun s(k: String) = (m[k] as? String)?.trim().orEmpty()
            fun d(k: String) = (m[k] as? Number)?.toDouble() ?: Double.NaN  // NaN = coordinates not known
            fun l(k: String) = (m[k] as? List<*>)?.mapNotNull { (it as? String)?.trim()?.takeIf { x -> x.isNotEmpty() } }.orEmpty()
            val aarti = (m["aarti"] as? List<*>).orEmpty().mapNotNull { a ->
                val am = a as? Map<*, *> ?: return@mapNotNull null
                val n = (am["n"] as? String)?.trim().orEmpty()
                val t = (am["t"] as? String)?.trim().orEmpty()
                val hh = t.substringBefore(':').toIntOrNull(); val mm = t.substringAfter(':', "").toIntOrNull()
                if (n.isEmpty() || hh == null || mm == null || hh !in 0..23 || mm !in 0..59) null else Aarti(n, hh * 60 + mm)
            }.sortedBy { it.time }
            val id = s("id"); val n = s("n")
            if (id.isEmpty() || n.isEmpty()) throw PanchangDataException("temples.json: id/n")
            return Mandir(id, n, s("en"), s("dev").ifEmpty { "अन्य" }, s("deity"), s("city"), s("st"), d("lat"), d("lon"), l("cir"),
                s("intro"), s("est"), s("open"), s("darshan"), aarti, s("aarti_note"), s("fee"), s("dress"), s("photo"),
                s("rail"), s("air"), s("road"), s("addr"), s("best"), l("fest"), s("web"), s("live"), s("live_name"),
                l("src").filter { it.startsWith("http") }, s("checked"),
                s("pic"), s("pic_by"), s("pic_lic"), s("pic_page"))
        }

        /** Great-circle distance in km. */
        fun km(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val r = 6371.0
            val p1 = Math.toRadians(lat1); val p2 = Math.toRadians(lat2)
            val dp = p2 - p1; val dl = Math.toRadians(lon2 - lon1)
            val a = Math.sin(dp / 2).let { it * it } + Math.cos(p1) * Math.cos(p2) * Math.sin(dl / 2).let { it * it }
            return 2 * r * Math.asin(Math.sqrt(a.coerceIn(0.0, 1.0)))
        }
    }
}
