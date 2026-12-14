package com.devmandir.app.ui.area.mandir

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.devmandir.app.ui.AppState
import java.util.WeakHashMap

/** One AI astrologer of the prototype's sample list (window.AI_ASTRO). */
class Astro(
    val n: String, val sk: String, val k: String, val lg: List<String>, val r: Double, val c: Int, val ex: Int,
    val fl: String, val cat: List<String>, val g0: Color, val g1: Color,
) {
    /** Initial shown on the avatar: name without the title (डॉ., श्री, आचार्य, पं., गुरु). */
    val ini: String = n.replace(Regex("^(डॉ\\.|श्री|आचार्य|पं\\.|गुरु)\\s*"), "").take(1)
    val rating: String = r.toString()
    val langs: String get() = lg.joinToString(", ") { AiData.LN[it] ?: it }
}

/** Saved birth profile (kundli) used to start a chat. */
data class Prof(val n: String, val g: String, val d: String, val t: String, val p: String, val m: String, val o: String)

/** One chat message. [user] = sent by the user. */
class Msg(val user: Boolean, val text: String, val time: String) {
    var up by mutableStateOf(false)
    var down by mutableStateOf(false)
}

/** One chat session (prototype S.sess): kept in चैट इतिहास. */
class Sess(val who: Int, val date: String) {
    val msgs = mutableStateListOf<Msg>()
    var sec by mutableStateOf(0)
    var end by mutableStateOf(false)
}

/** Prototype sample data, copied exactly. */
object AiData {
    val A = listOf(
        Astro("डॉ. रमन", "वैदिक ज्योतिष", "vedic", listOf("hi", "en"), 4.5, 116867, 21, "1,10,753", listOf("career", "money", "marriage", "business"), Color(0xFF8A4A14), Color(0xFF2A1206)),
        Astro("श्री कृष्णमूर्ति", "KP ज्योतिष", "kp", listOf("hi", "en"), 4.5, 430496, 28, "98,210", listOf("career", "marriage", "health", "legal"), Color(0xFF7A5A12), Color(0xFF2E1F05)),
        Astro("आचार्य मीरा", "प्रेम और रिश्ते", "love", listOf("hi", "mr"), 4.9, 52310, 12, "40,120", listOf("love", "marriage", "preg"), Color(0xFF9A2F5E), Color(0xFF3A0F24)),
        Astro("पं. ज्ञाननाथ", "करियर और धन", "vedic", listOf("hi", "en"), 4.8, 38950, 18, "52,330", listOf("career", "money", "business", "edu"), Color(0xFF1F5A7A), Color(0xFF0B2233)),
        Astro("गुरु अनिल", "अंक ज्योतिष", "num", listOf("hi"), 4.3, 7035, 9, "8,120", listOf("money", "health", "love", "edu"), Color(0xFF2E7A6A), Color(0xFF0E2E28)),
        Astro("टैरो राजीव", "टैरो", "tarot", listOf("hi", "en"), 4.5, 63074, 7, "21,400", listOf("love", "career", "legal"), Color(0xFF5A3A8A), Color(0xFF1E1033)),
    )

    /** Category tabs: id, label, emoji. */
    val CH = listOf(
        Triple("all", "सभी", ""), Triple("love", "प्रेम", "❤️"), Triple("career", "करियर", "💼"), Triple("marriage", "विवाह", "🎀"),
        Triple("health", "स्वास्थ्य", "🩺"), Triple("money", "फ़ाइनेंस", "💰"), Triple("business", "व्यापार", "🏪"),
        Triple("edu", "शिक्षा", "🎓"), Triple("preg", "गर्भावस्था", "🤰"), Triple("legal", "कानूनी", "⚖️"),
    )
    val LN = mapOf("hi" to "हिंदी", "en" to "English", "mr" to "मराठी")
    val REV = listOf(
        Triple("अ***", "मार्गदर्शन बहुत सटीक और शांत भाषा में मिला। जवाब साफ़ थे।", "24 नव॰ 2026"),
        Triple("रि***", "करियर के सवाल पर अच्छे सुझाव मिले। उपाय भी आसान थे।", "19 नव॰ 2026"),
        Triple("स***", "जवाब जल्दी मिले। थोड़ा और विस्तार होता तो अच्छा रहता।", "12 नव॰ 2026"),
    )
    val RPL = listOf(
        "आपका प्रश्न समझ गया। जन्म-विवरण के अनुसार यह समय धैर्य और योजना का माना जाता है। आप किस क्षेत्र के बारे में जानना चाहते हैं: करियर, विवाह या स्वास्थ्य?",
        "आपकी कुंडली में आने वाले महीनों में अच्छे बदलाव के संकेत माने जाते हैं। शनिवार को हनुमान चालीसा का पाठ करना शुभ रहेगा।",
        "यह परंपरा पर आधारित मार्गदर्शन है। बड़े निर्णय लेते समय अपने विवेक और परिवार की सलाह भी लें। और कुछ पूछना हो तो बताइए।",
    )
    val QS = listOf("मेरा करियर कैसा रहेगा?", "विवाह कब होगा?", "आज का दिन कैसा रहेगा?", "कौन-सा उपाय करूँ?")
    val PROFS = listOf(
        Prof("अर्जुन", "पुरुष", "1995-08-15", "06:30", "आगरा, उत्तर प्रदेश", "अविवाहित", "नौकरी"),
        Prof("सीमा", "महिला", "1997-03-02", "09:10", "जयपुर, राजस्थान", "विवाहित", "गृहिणी"),
    )
    val GENDERS = listOf("पुरुष", "महिला", "अन्य")
    val MARITAL = listOf("अविवाहित", "विवाहित", "बताना नहीं चाहते")
    val OCC = listOf("नौकरी", "व्यापार", "विद्यार्थी", "गृहिणी", "अन्य")
    /** Free chat length in seconds (prototype S.lim). */
    const val LIM = 300
    val MON = listOf("जन॰", "फ़र॰", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अग॰", "सितं॰", "अक्टू॰", "नव॰", "दिसं॰")
}

/** Chat state of the AI ज्योतिषी area (prototype's S object), one per AppState. */
class AiState(private val app: AppState) {
    var cat by mutableStateOf("all")
    var grid by mutableStateOf(true)
    val fol = mutableStateMapOf<Int, Boolean>()
    val profs = mutableStateListOf<Prof>().apply { addAll(AiData.PROFS) }
    var sel by mutableStateOf(0)
    var who by mutableStateOf(0)
    var cur by mutableStateOf(0)
    var det: Prof = AiData.PROFS[0]
    var act by mutableStateOf(false)
    var ended by mutableStateOf(false)
    /** Wall clock (ms) when the current free time started; elapsed seconds come from it. */
    var startMs by mutableStateOf(0L)
    var frozenSec by mutableStateOf(0)
    val hist = mutableStateListOf<Sess>()
    var sess: Sess? by mutableStateOf(null)
    var rep = 0
    /** A reply that is "typing" until [pendingDue] (wall clock ms). */
    var pending: String? by mutableStateOf(null)
    var pendingDue by mutableStateOf(0L)
    /** After the reply: show the follow card + closing line (end flow). */
    var followCard by mutableStateOf(false)
    /** Open dialog on the chat page: "end", "ended", "running", "timeup". */
    var dialog: String? by mutableStateOf(null)
    val seen = HashSet<Int>()
    val acted = HashSet<Int>()

    init {
        app.prefs.get("mandir_ai_fol")?.split(",")?.mapNotNull { it.toIntOrNull() }?.forEach { fol[it] = true }
    }

    fun saveFol() = app.prefs.put("mandir_ai_fol", fol.filterValues { it }.keys.joinToString(","))

    fun sec(now: Long = System.currentTimeMillis()): Int =
        if (act && !ended) (((now - startMs) / 1000L).toInt()).coerceAtLeast(0) else frozenSec

    fun running() = act && !ended
}

private val aiStates = WeakHashMap<AppState, AiState>()
val AppState.ai: AiState get() = synchronized(aiStates) { aiStates.getOrPut(this) { AiState(this) } }
