package com.devmandir.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.theme.Dm

/**
 * Ami's full icon set (17 Dec, DevMandir-App.zip, packs 2 to 9), 192 px in assets/ui/<folder>/. Every lookup takes the
 * Hindi name the data or the screen shows and gives the image name for [img], or null when there is none.
 */
object PanArt {
    /**
     * Ami, 17 Dec 19:53, chose A (false). In the panchang pages' rows the picture sat far left with the data far right. true (B): a small
     * picture just before the value, the label alone on the left; false (A): no pictures in the rows, only in the popups.
     */
    @JvmField var rowIcons: Boolean = false
    private val NAK = listOf("अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशिरा", "आर्द्रा", "पुनर्वसु", "पुष्य", "आश्लेषा", "मघा",
        "पूर्वाफाल्गुनी", "उत्तराफाल्गुनी", "हस्त", "चित्रा", "स्वाति", "विशाखा", "अनुराधा", "ज्येष्ठा", "मूल", "पूर्वाषाढ़ा",
        "उत्तराषाढ़ा", "श्रवण", "धनिष्ठा", "शतभिषा", "पूर्वाभाद्रपद", "उत्तराभाद्रपद", "रेवती")
    private val YOGA = listOf("विष्कम्भ", "प्रीति", "आयुष्मान्", "सौभाग्य", "शोभन", "अतिगण्ड", "सुकर्मा", "धृति", "शूल", "गण्ड",
        "वृद्धि", "ध्रुव", "व्याघात", "हर्षण", "वज्र", "सिद्धि", "व्यतिपात", "वरीयान्", "परिघ", "शिव", "सिद्ध", "साध्य", "शुभ",
        "शुक्ल", "ब्रह्म", "इन्द्र", "वैधृति")
    private val SPECIAL = mapOf("सर्वार्थ सिद्धि" to "sarvartha", "अमृत सिद्धि" to "amrit_siddhi", "रवि पुष्य" to "ravi_pushya",
        "गुरु पुष्य" to "guru_pushya", "द्विपुष्कर" to "dvipushkar", "त्रिपुष्कर" to "tripushkar", "रवि योग" to "ravi")
    private val KARANA = mapOf("बव" to "bava", "बालव" to "balava", "कौलव" to "kaulava", "तैतिल" to "taitila", "गर" to "gara",
        "वणिज" to "vanija", "विष्टि" to "vishti", "शकुनि" to "shakuni", "चतुष्पाद" to "chatushpad", "नाग" to "naga", "किंस्तुघ्न" to "kintughna")
    private val CHOGH = mapOf("अमृत" to "amrit", "शुभ" to "shubh", "लाभ" to "labh", "चर" to "char", "रोग" to "rog", "काल" to "kaal", "उद्वेग" to "udveg")
    private val GRAHA = mapOf("सूर्य" to "surya", "चन्द्र" to "chandra", "चंद्र" to "chandra", "चन्द्रमा" to "chandra", "चंद्रमा" to "chandra",
        "मंगल" to "mangal", "बुध" to "budh", "गुरु" to "guru", "बृहस्पति" to "guru", "शुक्र" to "shukra", "शनि" to "shani", "राहु" to "rahu", "केतु" to "ketu")
    private val MASA = listOf("चैत्र", "वैशाख", "ज्येष्ठ", "आषाढ़", "श्रावण", "भाद्रपद", "आश्विन", "कार्तिक", "मार्गशीर्ष", "पौष", "माघ", "फाल्गुन")
    private val RITU = mapOf("वसंत" to "vasant", "ग्रीष्म" to "grishm", "वर्षा" to "varsha", "शरद" to "sharad", "हेमंत" to "hemant", "शिशिर" to "shishir")

    fun nakshatra(name: String): String? = NAK.indexOf(name.trim()).takeIf { it >= 0 }?.let { "nak/n%02d.webp".format(it + 1) }
    fun nakshatra(index: Int): String? = if (index in 0..26) "nak/n%02d.webp".format(index + 1) else null

    /** A daily yoga, or a special one by any of its names (सर्वार्थ सिद्धि योग, रवि योग, ...). */
    fun yoga(name: String): String? {
        val n = name.trim()
        YOGA.indexOf(n).takeIf { it >= 0 }?.let { return "yoga/y%02d.webp".format(it + 1) }
        return SPECIAL.entries.firstOrNull { n.startsWith(it.key) }?.let { "yoga/${it.value}.webp" }
    }
    fun karana(name: String): String? = KARANA[name.trim()]?.let { "karana/$it.webp" }
    fun choghadiya(name: String): String? = CHOGH[name.trim()]?.let { "chogh/$it.webp" }
    fun graha(name: String): String? = GRAHA[name.trim()]?.let { "chogh/g_$it.webp" }

    /** A masa name, also with "अधिक " in front (then the अधिक मास picture). */
    fun masa(name: String): String? {
        val n = name.trim()
        if (n.startsWith("अधिक")) return "maah/adhik.webp"
        return MASA.indexOf(n).takeIf { it >= 0 }?.let { "maah/m%02d.webp".format(it + 1) }
    }
    fun ritu(name: String): String? = RITU[name.trim().removePrefix("ऋतु ").removeSuffix(" ऋतु")]?.let { "maah/r_$it.webp" }
    fun ayana(name: String): String? = when (name.trim()) { "उत्तरायण" -> "maah/uttarayan.webp"; "दक्षिणायन" -> "maah/dakshinayan.webp"; else -> null }

    /** Times of the day ("आज के मुहूर्त" rows) by their label in the app. */
    fun samay(label: String): String? = when (label.trim()) {
        "ब्रह्म मुहूर्त" -> "panchang_ic/brahma.webp"
        "प्रातः संध्या" -> "samay/pratah.webp"
        "अभिजित", "अभिजीत", "अभिजित मुहूर्त" -> "panchang_ic/abhijit.webp"
        "विजय मुहूर्त" -> "samay/vijay.webp"
        "गोधूलि", "गोधूलि मुहूर्त" -> "panchang_ic/godhuli.webp"
        "सायं संध्या", "सायाह्न संध्या" -> "samay/sayahn.webp"
        "निशिता", "निशीथ काल" -> "samay/nishita.webp"
        "अमृत काल" -> "panchang_ic/amrit_kaal.webp"
        "राहु काल", "राहुकाल" -> "panchang_ic/rahu_kaal.webp"
        "यमगंड", "यमगण्ड" -> "panchang_ic/yamaganda.webp"
        "गुलिक काल", "गुलिक" -> "panchang_ic/gulika.webp"
        "दिशा शूल" -> "panchang_ic/disha_shool.webp"
        "दुर्मुहूर्त" -> "samay/durmuhurat.webp"
        "वर्ज्यम", "वर्ज्यम्" -> "samay/varjyam.webp"
        "भद्रा" -> "samay/bhadra.webp"
        "पंचक" -> "samay/panchak.webp"
        "गंड मूल", "गण्ड मूल" -> "samay/gandmool.webp"
        else -> yoga(label)
    }
}

/** One of Ami's pictures at [size], or nothing when [name] is null or the file is missing. */
@Composable
fun ArtIcon(name: String?, size: Dp, modifier: Modifier = Modifier): Boolean {
    val b = name?.let { img(it) } ?: return false
    Image(b, null, modifier.size(size))
    return true
}

/**
 * Ami's 9 murtis (17 Dec, PaintApp.zip): 630 x 900 px, transparent, in assets/ui/murti/. Used in the virtual mandir and as covers
 * for aarti, chalisa, bhajan and mantra. [of] takes a deity name as the screens show it ("हनुमान जी", "दुर्गा माँ", "श्री राम").
 */
object Murti {
    private val IDS = listOf("गणेश" to "ganesh", "शिव" to "shiv", "हनुमान" to "hanuman", "लक्ष्मी" to "lakshmi", "दुर्गा" to "durga",
        "राम" to "ram", "कृष्ण" to "krishna", "विष्णु" to "vishnu", "सत्यनारायण" to "vishnu", "शनि" to "shani")
    fun of(name: String?): String? {
        if (name.isNullOrBlank()) return null
        return IDS.firstOrNull { name.contains(it.first) }?.let { "murti/${it.second}.webp" }
    }
}

/**
 * Round cover with the murti's face and shoulders: the full figure is drawn larger than the circle and moved so that the top
 * part of the picture shows. Returns false when there is no murti for [deity] (the caller then draws its own fallback).
 */
@Composable
fun MurtiFace(deity: String?, size: Dp, modifier: Modifier = Modifier, ring: Color = Dm.c.bd): Boolean {
    val b = Murti.of(deity)?.let { img(it) } ?: return false
    val w = size * 1.9f
    val h = w / 0.7f
    Box(modifier.size(size).clip(CircleShape)
        .background(Brush.radialGradient(listOf(Color(0xFFFFE7B0), Color(0xFFE9A23B))))
        .border(1.dp, ring, CircleShape), contentAlignment = Alignment.Center) {
        Image(b, null, Modifier.requiredSize(w, h).offset(y = h * 0.29f), contentScale = ContentScale.FillBounds)
    }
    return true
}

/** Ami's 3 katha covers (17 Dec, Katha-WebP.zip): 720 x 720, in assets/ui/katha/. [of] takes the katha's title. */
object KathaCover {
    fun of(title: String?): String? = when {
        title == null -> null
        title.contains("सत्यनारायण") -> "katha/satyanarayan.webp"
        title.contains("एकादशी") -> "katha/ekadashi.webp"
        title.contains("प्रेरक") -> "katha/prerak.webp"
        else -> null
    }
}
