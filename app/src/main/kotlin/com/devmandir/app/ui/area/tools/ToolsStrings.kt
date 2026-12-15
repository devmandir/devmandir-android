package com.devmandir.app.ui.area.tools

/** Hindi texts of the tools area, as written in the prototype (index.html). */
object TS {
    // titles
    const val info = "जानकारी"
    const val tools = "टूल्स"
    const val sahitya = "साहित्य"
    const val lit = "पाठ"
    const val path = "हनुमान चालीसा"
    const val jaap = "जाप माला"
    const val ringtone = "भक्ति रिंगटोन"
    const val compass = "दिशा यंत्र"

    // settings
    const val langSoon = "English भाषा जल्द आएगी · अभी ऐप हिंदी में है"
    const val notifTitle = "मुझे इनकी सूचना दें…"
    const val notifLine = "चुने गए प्रत्येक पर्व से एक दिन पहले शाम को रिमाइंडर पाएँ।"
    const val notifWarn = "ध्यान दें: कुछ डिवाइस बैटरी बचाने के लिए सूचनाओं में देरी करते हैं या उन्हें रोक देते हैं, इसलिए सूचना मिलने की गारंटी नहीं है।"
    const val cancel = "रद्द करें"
    const val ok = "ठीक है"
    /** icon key, title, sub, default on */
    val notifRows = listOf(
        listOf("fest", "त्यौहार", "दीपावली, होली, कृष्ण जन्माष्टमी, गणेश चतुर्थी…", "1"),
        listOf("flag", "व्रत", "एकादशी, संकष्ट चतुर्थी, प्रदोष, अमावस्या, पूर्णिमा", "0"),
        listOf("mytithi", "मेरी तिथि", "", "1"),
        listOf("sun", "संक्रांति", "मकर संक्रांति, मेष संक्रांति…", "0"),
        listOf("muhurt", "पंचक", "", "0"),
        listOf("flag", "गंड मूल", "", "0"),
    )
    const val noCity = "कुछ नहीं मिला"

    // info
    const val logo = "देव"
    const val appName = "देव मंदिर"
    const val version = "संस्करण 2.0 (प्रोटोटाइप)"
    const val about = "देव मंदिर पंचांग, मुहूर्त, व्रत-त्यौहार और भक्ति सामग्री एक जगह देता है। तिथि, नक्षत्र, योग और करण की गणना आपके चुने हुए स्थान के सूर्योदय के अनुसार होती है। यह परंपरा-आधारित जानकारी है; किसी भी महत्त्वपूर्ण निर्णय में अपने विद्वान पंडित की सलाह लें।"
    const val infoNote = "नमूना डेटा · प्रोटोटाइप"

    // tools: page id, title, sub
    val toolRows = listOf(
        Triple("hindutime", "घटी-पल कन्वर्टर", "घटी-पल से घंटे-मिनट और उलटा"),
        Triple("compass", "दिशा यंत्र", "मोबाइल के सेंसर से सही दिशा जानें"),
        Triple("rchakra", "राशि चक्र", "12 राशियाँ, सूर्य-चंद्र की अभी की स्थिति"),
        Triple("pchakra", "पंचांग चक्र", "तिथि, वार, नक्षत्र, योग, करण और पंचक"),
        Triple("sankalp", "संकल्प मंत्र", "आज की तिथि के अनुसार पूरा संकल्प"),
    )

    // sahitya
    const val sSearch = "आरती, चालीसा, मंत्र खोजें"
    const val byDeity = "देवता के अनुसार"
    const val nothing = "कुछ नहीं मिला"
    const val sNote = "नमूना सूची · पूरा अधिकृत पाठ समीक्षा के बाद जुड़ेगा"
    fun results(n: Int, q: String) = "$n नतीजे मिले · “$q”"
    fun noResults(q: String) = "कुछ नहीं मिला · “$q”"
    const val searchDone = "खोज पूरी हुई"
    /** name, letter */
    val deities = listOf(
        "हनुमान जी" to "हं", "शिव जी" to "शि", "कृष्ण जी" to "कृ", "दुर्गा माँ" to "दु",
        "राम जी" to "रा", "विष्णु जी" to "वि", "लक्ष्मी माँ" to "श्री", "गणेश जी" to "गं",
    )
    val filters = listOf("सभी", "आरती", "चालीसा", "भजन", "मंत्र", "कथा")
    const val all = "सभी"

    // lit
    const val listen = "सुनें"
    const val share = "शेयर"
    const val waShare = "WhatsApp शेयर: जल्द उपलब्ध"
    const val zoomOut = "अ−"
    const val zoomIn = "अ+"
    const val litNote2 = "नमूना पाठ · असली अधिकृत पाठ समीक्षा के बाद जुड़ेगा"
    const val howTitle = "पढ़ने की विधि और लाभ"
    const val how1 = "दीपक जलाकर, शांत मन से, देवता के सामने पढ़ें।"
    const val how2 = "सुबह या संध्या का समय उत्तम माना जाता है।"
    const val litNote = "विज्ञापन-मुक्त पेज · नमूना"
    const val audioSample = "ऑडियो: जल्द उपलब्ध"

    // path
    const val todayStart = "आज की शुरुआत"
    fun versesRead(n: Int, of: Int) = "$n / $of पद पढ़े"
    const val pathHint = "हर पद पढ़ने के बाद उस पर टैप करें। आपकी प्रगति अपने-आप सेव होती है।"
    const val versePlaceholder = "[अधिकृत पद का पाठ समीक्षा के बाद जुड़ेगा]"
    const val pathNote = "नमूना · पूरा अधिकृत पाठ समीक्षा के बाद जुड़ेगा"
    val verses = listOf("दोहा", "दोहा", "चौपाई 1", "चौपाई 2", "चौपाई 3", "चौपाई 4", "चौपाई 5", "चौपाई 6", "चौपाई 7", "दोहा")
    fun verseHead(i: Int, v: String) = "पद ${i + 1} · $v"
    const val pathAudioSub = "पाठ · ऑडियो"

    // jaap
    const val chooseMantra = "मंत्र चुनें"
    val mantras = listOf("ॐ नमः शिवाय", "ॐ नमो भगवते वासुदेवाय", "ॐ गं गणपतये नमः", "श्री राम जय राम जय जय राम", "ॐ हनुमते नमः", "ॐ घृणि सूर्याय नमः")
    const val of108 = "/ 108"
    const val malas = "पूरी मालाएँ"
    const val todayTotal = "आज का कुल जाप"
    const val playMantra = "मंत्र चलाएँ"
    const val stopMantra = "मंत्र रोकें"
    const val mantraStopped = "मंत्र रोका गया"
    const val reset = "रीसेट"
    const val resetDone = "गिनती शून्य की गई"
    fun vib(on: Boolean) = "कंपन: " + if (on) "चालू" else "बंद"
    fun malaDone(n: Int) = "एक माला पूर्ण हुई · $n माला"
    const val jaapNote = "हर टैप पर एक गिनती · 108 पर एक माला पूरी · आज का कुल फ़ोन में सहेजा जाता है"

    // ringtone
    const val rtSearch = "रिंगटोन खोजें · जैसे: गायत्री, हनुमान चालीसा"
    const val rtNote = "20 सेकंड का प्रीव्यू (नमूना ध्वनि) · असली ऐप में रिंगटोन लगाने के लिए फ़ोन की अनुमति माँगी जाएगी"
    const val sec20 = "20 सेकंड"
    const val set = "लगाएँ"
    const val setChange = "सेट ✓ · बदलें"
    fun rtNone(q: String) = "“$q” के लिए रिंगटोन नहीं मिली"
    const val rtRequest = "यह रिंगटोन माँगें"
    const val rtRequested = "आपका अनुरोध दर्ज हुआ (नमूना)"
    const val rtWhere = "इसे कहाँ लगाना है?"
    fun rtNow(cur: String) = "अभी यह “$cur” में लगी है। बदलें या हटाएँ।"
    /** stored value, row text, short tag */
    val rtTargets = listOf(
        Triple("कॉल रिंगटोन", "कॉल रिंगटोन", "कॉल"),
        Triple("संदेश की ध्वनि", "संदेश / नोटिफ़िकेशन की ध्वनि", "संदेश"),
        Triple("अलार्म", "अलार्म की ध्वनि", "अलार्म"),
    )
    const val rtCurrent = "✓ अभी लगी है"
    const val rtRemove = "रिंगटोन हटाएँ"
    fun rtSetToast(name: String, where: String) = "“$name” $where के रूप में सेट (नमूना)"
    fun rtRemoved(name: String) = "“$name” हटाई गई (नमूना)"
    /** deity, title, kind */
    val ringtones = listOf(
        listOf("गणेश", "गणपति अथर्वशीर्ष", "मंत्र"), listOf("गणेश", "जय गणेश देवा", "आरती"), listOf("गणेश", "वक्रतुण्ड महाकाय", "श्लोक"), listOf("गणेश", "मोरया मोरया", "भजन"),
        listOf("हनुमान", "हनुमान चालीसा", "पाठ"), listOf("हनुमान", "आरती कीजै हनुमान", "आरती"), listOf("हनुमान", "जय बजरंग बली", "भजन"), listOf("हनुमान", "राम दूत अतुलित बल", "मंत्र"),
        listOf("शिव", "ॐ नमः शिवाय", "मंत्र"), listOf("शिव", "महामृत्युंजय मंत्र", "मंत्र"), listOf("शिव", "ॐ जय शिव ओंकारा", "आरती"), listOf("शिव", "शिव तांडव", "स्तोत्र"),
        listOf("कृष्ण", "हरे कृष्ण महामंत्र", "मंत्र"), listOf("कृष्ण", "ॐ जय जगदीश हरे", "आरती"), listOf("कृष्ण", "अच्युतं केशवं", "भजन"),
        listOf("राम", "श्री राम जय राम", "मंत्र"), listOf("राम", "श्री रामचन्द्र कृपालु", "भजन"), listOf("राम", "आरती श्री रामचन्द्र जी", "आरती"),
        listOf("दुर्गा", "जय अम्बे गौरी", "आरती"), listOf("दुर्गा", "या देवी सर्वभूतेषु", "स्तुति"), listOf("दुर्गा", "दुर्गा सप्तशती", "पाठ"),
        listOf("लक्ष्मी", "ॐ जय लक्ष्मी माता", "आरती"), listOf("लक्ष्मी", "श्री सूक्त", "मंत्र"),
        listOf("सूर्य", "ॐ जय सूर्य भगवान", "आरती"), listOf("सूर्य", "आदित्य हृदय", "स्तोत्र"), listOf("सूर्य", "गायत्री मंत्र", "मंत्र"),
        listOf("साईं", "साईं आरती", "आरती"), listOf("साईं", "ॐ साईं नमो नमः", "मंत्र"),
    )

    // compass
    /** name, lord, text */
    val dirs = listOf(
        Triple("उत्तर", "कुबेर", "धन और अवसर की दिशा। तिजोरी और धन का स्थान यहाँ शुभ माना जाता है।"),
        Triple("ईशान", "शिव जी (ईश)", "पूजा-स्थान के लिए सबसे शुभ दिशा। यहाँ स्वच्छता और खुलापन रखें।"),
        Triple("पूर्व", "सूर्य देव, इंद्र देव", "सूर्योदय की दिशा। मुख्य द्वार, अध्ययन और ऊर्जा के लिए अच्छी।"),
        Triple("आग्नेय", "अग्नि", "रसोई और अग्नि से जुड़े कामों की दिशा।"),
        Triple("दक्षिण", "यम", "भारी सामान और विश्राम के लिए ठीक। पूजा-स्थल यहाँ न रखें।"),
        Triple("नैऋत्य", "निऋति", "घर के मुखिया के कक्ष और भारी निर्माण की दिशा।"),
        Triple("पश्चिम", "वरुण", "भोजन-कक्ष, भंडार और बच्चों के कक्ष के लिए ठीक।"),
        Triple("वायव्य", "वायु", "अतिथि कक्ष और गतिशील कामों की दिशा।"),
    )
    val dirSub = listOf("", "उत्तर-पूर्व", "", "दक्षिण-पूर्व", "", "दक्षिण-पश्चिम", "", "उत्तर-पश्चिम")
    const val cpAsk = "दिशा जानने के लिए नीचे का बटन दबाएँ"
    const val cpLive = "फ़ोन को सपाट रखकर घुमाएँ · ऊपर की दिशा पढ़ें"
    const val cpStart = "दिशा यंत्र चालू करें"
    const val cpStarting = "सेंसर शुरू हो रहा है…"
    const val cpNoSensor = "इस फ़ोन में दिशा सेंसर नहीं मिला · नीचे स्लाइडर से दिशा घुमाएँ"
    const val cpWhere = "आप किस दिशा में हैं"
    const val cpLord = "दिशा स्वामी"
    const val cpTipsTitle = "सही रीडिंग के लिए"
    const val cpTips = "फ़ोन को सपाट पकड़ें, चुंबक, धातु या बिजली के उपकरण से दूर रखें। रीडिंग गड़बड़ लगे तो फ़ोन को हवा में आठ (8) की आकृति में घुमाकर कैलिब्रेट करें।"
    const val cpNote = "दिशाएँ वास्तु-शास्त्र की मान्यता पर आधारित मार्गदर्शन हैं"
}
