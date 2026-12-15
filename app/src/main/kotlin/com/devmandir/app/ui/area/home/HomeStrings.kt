package com.devmandir.app.ui.area.home

/** Hindi texts of the home area, as written in the prototype (index_nodata.html). */
object H {
    // hero
    const val vedicTime = "वैदिक समय"
    const val karana = "करण"
    const val yoga = "योग"
    const val lagna = "लग्न"
    const val surya = "सूर्य"
    const val chandra = "चन्द्र"

    // sections
    const val upcoming = "आगामी पर्व"
    const val upcomingSub = "त्यौहार की तिथि, व्रत और शुभ मुहूर्त"
    const val allFest = "सभी पर्व देखें"
    const val special = "आज का विशेष"
    const val whatToDo = "आज क्या करें"
    const val shubhMantra = "आज का शुभ मंत्र"
    const val todayRashi = "आज का राशिफल"
    const val todayRashiSub = "अपनी राशि चुनें · चंद्रबल, ताराबल"
    const val todayMuhurat = "आज के मुहूर्त"
    const val todayMuhuratSub = "चौघड़िया · होरा · लग्न"
    const val rahu = "राहु काल ⚠"
    const val rahuStartsIn = "शुरू होने में"
    const val rahuEndsIn = "चल रहा है · समाप्त होने में"
    const val rahuOver = "आज का राहु काल बीत गया"
    const val seePanchang = "पंचांग देखें"
    const val aradhya = "आज के आराध्य"
    fun dayOf(deity: String) = "$deity का दिन"
    fun pujaOf(deity: String) = "$deity की पूजा"
    fun pujaSub(color: String, bhog: String) = "शुभ रंग $color · भोग $bhog"
    fun startWith(aarti: String) = "आज की शुरुआत: $aarti"
    const val listenRead = "सुनें और पढ़ें"
    const val sahitya = "भक्ति साहित्य"
    const val sahityaSub = "आरती · चालीसा · भजन · मंत्र · कथाएँ"
    const val chalisa = "हनुमान चालीसा"
    const val chalisaSub = "पद-दर-पद पाठ"
    const val bhajan = "भजन"
    const val bhajanSub = "श्री राम · श्री कृष्ण · हनुमान"
    const val mantraStotra = "मंत्र एवं स्तोत्र"
    const val mantraStotraSub = "महामृत्युंजय · आदित्य हृदय"
    const val katha = "कथाएँ एवं कहानियाँ"
    const val kathaSub = "सत्यनारायण · एकादशी"
    const val allSahitya = "पूरा साहित्य देखें"
    const val temples = "टॉप मंदिर"
    const val templesSub = "सत्यापित मंदिर · दर्शन और आरती"
    const val allTemples = "सभी मंदिर देखें"
    const val mantraOfDay = "आज का मंत्र"
    fun mantraLine(deity: String, vara: String) = "$deity को समर्पित बीज-मंत्र · $vara के लिए"
    const val send = "भेजें"
    const val jaapMala = "जाप माला"
    const val waSample = "WhatsApp शेयर: जल्द उपलब्ध"
    const val sampleNote = "नमूना डेटा · असली गणना इंजन से आएगी"
    const val noUpcoming = "अगले 60 दिनों में कोई पर्व नहीं"

    /** Weekday table (prototype WD), index 0 = रविवार. vara, deity, what to do, mantra, colour, bhog, aarti. */
    class Wd(val vara: String, val deity: String, val todo: String, val mantra: String, val color: String, val bhog: String, val aarti: String)
    val wd = listOf(
        Wd("रविवार", "सूर्य देव", "सूर्य को जल अर्पित करें", "ॐ घृणि सूर्याय नमः", "लाल", "गुड़", "सूर्य आरती"),
        Wd("सोमवार", "शिव जी", "शिवलिंग पर जल चढ़ाएँ", "ॐ नमः शिवाय", "सफ़ेद", "दूध", "शिव आरती"),
        Wd("मंगलवार", "हनुमान जी", "हनुमान चालीसा का पाठ करें", "ॐ हनुमते नमः", "लाल", "गुड़-चना", "हनुमान आरती"),
        Wd("बुधवार", "गणेश जी", "गणेश जी को दूर्वा चढ़ाएँ", "ॐ गं गणपतये नमः", "हरा", "मोदक", "गणेश आरती"),
        Wd("गुरुवार", "विष्णु जी", "विष्णु जी को पीले फूल चढ़ाएँ", "ॐ नमो भगवते वासुदेवाय", "पीला", "चने की दाल", "विष्णु आरती"),
        Wd("शुक्रवार", "लक्ष्मी माँ", "लक्ष्मी जी के आगे दीप जलाएँ", "ॐ श्रीं महालक्ष्म्यै नमः", "गुलाबी", "खीर", "लक्ष्मी आरती"),
        Wd("शनिवार", "शनि देव", "पीपल के नीचे दीप जलाएँ", "ॐ शं शनैश्चराय नमः", "नीला", "तिल", "शनि आरती"),
    )

    /** Prototype SAH[0..4]: aarti cards (title, sub). */
    val aartis = listOf("गणेश आरती" to "बुधवार", "हनुमान आरती" to "मंगलवार", "शिव आरती" to "सोमवार",
        "लक्ष्मी आरती" to "शुक्रवार", "सूर्य आरती" to "रविवार")
    /** Prototype TEMPLES. */
    val temples5 = listOf("काशी विश्वनाथ" to "वाराणसी · शिव", "सिद्धिविनायक" to "मुंबई · गणेश", "वैष्णो देवी" to "कटरा · देवी",
        "महाकालेश्वर" to "उज्जैन · शिव", "बद्रीनाथ" to "चमोली · विष्णु")

    // drawer
    const val appName = "देव मंदिर"
    const val bharat = "भारत"
    const val purnimanta = "पूर्णिमांत"
    const val amanta = "अमांत"
    const val featureSearch = "फ़ीचर खोजें"
    const val textSize = "अक्षर का आकार"
    val zLabels = listOf("अ", "अ+", "अ++")
    const val secCalendar = "कैलेंडर"
    const val secAstro = "ज्योतिष"
    const val secOther = "अन्य"
    const val version = "देव मंदिर · v2"

    // search
    const val searchHint = "खोजें · हिंदी, English या Hinglish"
    const val quickOpen = "जल्दी खोलें"
    const val gPages = "फ़ीचर / पेज"
    const val gFest = "पर्व और व्रत"
    const val gTemples = "मंदिर"
    const val gSahitya = "आरती · चालीसा · भजन · मंत्र"
    const val gRingtone = "रिंगटोन"
    fun nothing(q: String) = "“$q” के लिए कुछ नहीं मिला। हिंदी, English या Hinglish में दूसरा शब्द आज़माएँ।"
    fun found(n: Int, q: String) = "$n नतीजे मिले · “$q”"
    fun notFound(q: String) = "कुछ नहीं मिला · “$q”"
    const val searchDone = "खोज पूरी हुई"
    const val searchNone = "कुछ नहीं मिला"

    // notifications
    const val notifTitle = "मुझे इनकी सूचना दें…"
    const val notifLine = "चुने गए प्रत्येक पर्व से एक दिन पहले शाम को रिमाइंडर पाएँ।"
    const val notifWarn = "ध्यान दें: कुछ डिवाइस बैटरी बचाने के लिए सूचनाओं में देरी करते हैं या उन्हें रोक देते हैं, इसलिए सूचना मिलने की गारंटी नहीं है।"
    const val cancel = "रद्द करें"
    const val ok = "ठीक है"

    // exit
    const val exitTitle = "ऐप से बाहर जाएँ?"
    const val exitLine1 = "क्या आप सच में "
    const val exitLine2 = " बंद करना चाहते हैं?"
    const val stay = "रुकें"
    const val leave = "बाहर जाएँ"

    // account
    const val tProfile = "प्रोफ़ाइल"
    const val tEdit = "प्रोफ़ाइल बदलें"
    const val tWallet = "वॉलेट"
    const val tRecharge = "रिचार्ज पैक चुनें"
    const val tRefer = "रेफ़र करें और कमाएँ"
    const val tHelp = "सहायता और समर्थन"
    const val edit = "संपादित करें"
    const val walletBal = "वॉलेट बैलेंस"
    const val addMoney = "पैसे जोड़ें"
    const val sReward = "पुरस्कार"
    const val refer = "रेफ़र करें और कमाएँ"
    const val referVal = "बोनस पाएँ"
    const val sActivity = "मेरी गतिविधि"
    const val chatHist = "चैट इतिहास"
    const val myReports = "मेरी रिपोर्ट्स"
    const val myOrders = "मेरे ऑर्डर"
    const val myOrdersToast = "मेरे ऑर्डर: जल्द आएगा"
    const val walletTx = "वॉलेट और लेन-देन"
    const val sAccount = "अकाउंट"
    const val updateProfile = "अपडेट प्रोफ़ाइल"
    const val birthChart = "जन्म चार्ट विवरण"
    const val sPrefs = "प्राथमिकताएँ"
    const val settings = "सेटिंग्स"
    const val theme = "थीम"
    val themes = listOf("system" to "सिस्टम", "light" to "लाइट", "dark" to "डार्क")
    const val sHelp = "सहायता"
    const val help = "सहायता और समर्थन"
    const val about = "देव मंदिर के बारे में"
    const val sManage = "खाता प्रबंधन"
    const val logout = "लॉग आउट"
    const val delAcc = "खाता हटाएँ"
    const val acctNote = "नमूना · असली डेटा बैकएंड से जुड़ने पर आएगा"
    const val logoutQ = "क्या आप लॉग आउट करना चाहते हैं?"
    const val no = "नहीं"
    const val yes = "हाँ"
    const val logoutToast = "लॉग आउट: प्रोटोटाइप में केवल संदेश"
    const val delTitle = "खाता हटाएँ?"
    const val delLine = "आपकी प्रोफ़ाइल, कुंडलियाँ और वॉलेट का बैलेंस हमेशा के लिए हट जाएगा।"
    const val delLine2 = "पुष्टि के लिए नीचे अंग्रेज़ी में DELETE टाइप करें।"
    const val delBtn = "हटाएँ"
    const val delToast = "खाता हटाना: प्रोटोटाइप में केवल संदेश"

    // edit
    const val changePhoto = "फ़ोटो बदलें"
    const val fName = "नाम"
    const val fEmail = "ईमेल (वैकल्पिक)"
    const val fGender = "लिंग (वैकल्पिक)"
    val genders = listOf("", "पुरुष", "महिला", "अन्य")
    const val choose = "चुनें"
    const val fDob = "जन्म तिथि (वैकल्पिक)"
    const val fTob = "जन्म समय (वैकल्पिक)"
    const val fPob = "जन्म स्थान (वैकल्पिक)"
    const val pobHint = "शहर, राज्य"
    const val dobHint = "दिन/माह/वर्ष"
    const val tobHint = "घंटा:मिनट"
    const val editNote = "जन्म-विवरण आपकी \"मेरी कुंडली\" से जुड़ा है। चैट में भरने पर यह अपने-आप यहाँ भी दिखेगा।"
    const val save = "बदलाव सहेजें"
    const val saved = "प्रोफ़ाइल सहेजी गई"
    const val photoToast = "फ़ोटो चुनना: फ़ोन की गैलरी से (जल्द)"
    const val photoTitle = "प्रोफ़ाइल फ़ोटो"
    const val photoCam = "कैमरे से फ़ोटो लें"
    const val photoGal = "गैलरी से चुनें"

    // wallet / recharge
    const val txHist = "लेन-देन का इतिहास"
    const val noTx = "अभी कोई लेन-देन नहीं"
    const val txRecharge = "वॉलेट रिचार्ज"
    const val sample = "नमूना"
    const val available = "उपलब्ध बैलेंस"
    const val enterAmount = "अपनी राशि लिखें"
    const val minHint = "न्यूनतम ₹50"
    const val proceed = "आगे बढ़ें"
    const val minToast = "न्यूनतम राशि ₹50 है"
    const val rcNote = "नमूना ऑफ़र · असली पैक आगे तय होंगे"
    const val payTitle = "भुगतान की पुष्टि"
    const val payRazor = "Razorpay से भुगतान करें"
    const val paying = "भुगतान हो रहा है…"
    fun payLine(a: String, cr: String?) = "राशि $a" + (cr?.let { " · वॉलेट में जुड़ेगा $it" } ?: "")
    fun paid(cr: String) = "भुगतान सफल · $cr जुड़ा"
    fun get(a: String) = "पाएँ $a"
    fun extra(p: Int) = "$p% अतिरिक्त"

    // refer / help
    const val rfTitle = "दोस्तों को बुलाएँ, बोनस पाएँ"
    const val rfLine = "आपके कोड से कोई ऐप जोड़े, तो आपको बोनस मिलेगा। बोनस की राशि और शर्तें समय-समय पर बदल सकती हैं।"
    const val code = "DEVMANDIR50"
    const val yourCode = "आपका कोड"
    const val waShare = "WhatsApp पर शेयर करें"
    const val copyCode = "कोड कॉपी करें"
    const val copied = "कोड कॉपी हो गया"
    const val earnings = "आपकी कमाई"
    const val friends = "जुड़े दोस्त"
    const val bonus = "कमाया बोनस"
    const val how = "कैसे काम करता है"
    val howSteps = listOf("अपना कोड दोस्त को भेजें।", "दोस्त ऐप में कोड डालकर जुड़े।", "बोनस आपके वॉलेट में आ जाएगा।")
    const val rfNote = "बोनस की राशि, शर्तें और कमाई बैकएंड से तय होंगी · अभी नमूना"
    const val rfMsg = "देव मंदिर ऐप: पंचांग, मुहूर्त, कुंडली और AI ज्योतिषी एक जगह। मेरा कोड DEVMANDIR50 डालकर जुड़ें।"
    const val talk = "हमसे बात करें"
    const val talkLine = "हमारी सहायता टीम WhatsApp पर आपकी मदद के लिए उपलब्ध है।"
    const val waChat = "WhatsApp पर चैट करें"
    const val talkNote = "उपलब्धता का समय और नंबर बैकएंड से तय होंगे।"
    const val helpToast = "सहायता नंबर बैकएंड से जुड़ेगा"
    const val faq = "अक्सर पूछे सवाल"
    val faqs = listOf(
        "चैट का पैसा कैसे कटता है?" to "पहली चैट निःशुल्क है। उसके बाद ज्योतिषी के प्रति मिनट शुल्क के अनुसार वॉलेट से कटता है।",
        "वॉलेट में पैसे कैसे जोड़ें?" to "प्रोफ़ाइल या वॉलेट के आइकन से \"पैसे जोड़ें\" चुनें और भुगतान का तरीका चुनें।",
        "रिपोर्ट कहाँ मिलेगी?" to "खरीदी हुई रिपोर्ट \"मेरी रिपोर्ट्स\" में मिलेगी, जहाँ से डाउनलोड की जा सकती है।",
        "मेरी जन्म-जानकारी सुरक्षित है?" to "आपकी जानकारी केवल आपकी कुंडली और सलाह के लिए इस्तेमाल होती है।",
        "खाता कैसे हटाएँ?" to "प्रोफ़ाइल में सबसे नीचे \"खाता हटाएँ\" चुनें।",
    )
}

/** Ami's deity pictures (assets/ui/deva_*.webp, 360x360), index 0 = रविवार like [H.wd]. */
object DevaPics {
    val byDay = listOf("deva_surya.webp", "deva_shiv.webp", "deva_hanuman.webp", "deva_ganesh.webp",
        "deva_vishnu.webp", "deva_lakshmi.webp", "deva_shani.webp")
    /** Picture for an aarti or deity title such as "गणेश आरती" or "शनि देव"; null when none fits. */
    fun forTitle(t: String): String? = when {
        t.startsWith("सूर्य") -> byDay[0]
        t.startsWith("शिव") -> byDay[1]
        t.startsWith("हनुमान") -> byDay[2]
        t.startsWith("गणेश") -> byDay[3]
        t.startsWith("विष्णु") -> byDay[4]
        t.startsWith("लक्ष्मी") -> byDay[5]
        t.startsWith("शनि") -> byDay[6]
        else -> null
    }
    /** The same deity's face only (deva_face_*.webp, 144x144), for small round icons. */
    fun faceFor(t: String): String? = forTitle(t)?.replace("deva_", "deva_face_")
}

/** Ami's temple photos (assets/ui/mandir_*.webp, 560x560), by the temple's name. */
object TemplePics {
    private val byName = mapOf("काशी विश्वनाथ" to "mandir_kashi.webp", "सिद्धिविनायक" to "mandir_siddhivinayak.webp",
        "वैष्णो देवी" to "mandir_vaishno.webp", "महाकालेश्वर" to "mandir_mahakal.webp", "बद्रीनाथ" to "mandir_badrinath.webp")
    fun forName(n: String): String? = byName[n]
}
