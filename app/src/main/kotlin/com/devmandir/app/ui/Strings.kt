package com.devmandir.app.ui

import java.time.LocalDate

/**
 * Every user-facing text of the UI, in Hindi. An English version can later be added as a second
 * object with the same members and picked by the language setting.
 */
object S {
    const val appName = "देव मंदिर"

    // Bottom tabs
    const val tabHome = "होम"
    const val tabPanchang = "पंचांग"
    const val tabChat = "चैट"
    const val tabMandir = "मंदिर"
    const val tabStatus = "स्टेटस"

    // Page titles
    const val titlePanchang = "पंचांग"
    const val titleFestivals = "आगामी पर्व"
    const val titleSettings = "सेटिंग्स"
    const val titleMandir = "मंदिर दर्शन"
    const val titleStatus = "स्टेटस"

    // Common
    const val comingSoon = "जल्द आ रहा है"
    const val comingSoonLine = "यह सुविधा अभी तैयार हो रही है। जल्द ही ऐप में मिलेगी।"
    const val soonShort = "जल्द"
    const val ok = "ठीक है"
    const val dataError = "डेटा लोड नहीं हो सका"
    const val dataErrorHint = "कृपया थोड़ी देर बाद फिर कोशिश करें। अगर समस्या बनी रहे तो ऐप को अपडेट करें।"
    const val retry = "फिर कोशिश करें"
    const val noData = "इस तारीख का डेटा उपलब्ध नहीं है"
    const val none = "नहीं"
    const val today = "आज"
    const val tomorrow = "कल"
    const val now = "अभी"
    const val dash = "—"
    const val india = "भारत"
    const val good = "शुभ"
    const val bad = "अशुभ"
    const val search = "खोजें"
    const val notifications = "सूचनाएँ"
    const val profile = "प्रोफ़ाइल"

    // Home
    const val sunrise = "सूर्योदय"
    const val sunset = "सूर्यास्त"
    const val karana = "करण"
    const val vikram = "विक्रम संवत"
    const val pakshaWord = "पक्ष"
    const val upcomingFest = "आगामी पर्व"
    const val upcomingFestSub = "त्यौहार की तिथि, व्रत और शुभ मुहूर्त"
    const val allFestivals = "सभी पर्व देखें"
    const val noUpcoming = "आने वाले दिनों में कोई पर्व नहीं"
    // Ringtone strip: static sample titles until the ringtone feature exists (see HomeScreen).
    val ringtoneSample = listOf("भक्ति रिंगटोन", "गणपति अथर्वशीर्ष", "जय गणेश देवा", "हनुमान चालीसा", "ॐ नमः शिवाय")
    const val tileKundli = "कुंडली"
    const val tileMilan = "कुंडली मिलान"
    const val tileReports = "रिपोर्ट्स"
    const val tileRashifal = "राशिफल"
    const val tileAi = "AI ज्योतिषी"
    const val tilePalm = "पाम रीडिंग"
    const val tileFace = "फ़ेस रीडिंग"
    const val tileJaap = "जाप माला"
    const val ringtone = "भक्ति रिंगटोन"

    // Panchang tabs
    val panchangTabs = listOf(
        "मासिक", "दैनिक पंचांग", "होरा", "चौघड़िया", "लग्न", "दोघटी मुहूर्त",
        "राहुकाल", "पंचक", "भद्रा", "मुहूर्त", "गोचर", "प्रश्न पूछें",
    )
    const val tithi = "तिथि"
    const val paksha = "पक्ष"
    const val nakshatra = "नक्षत्र"
    const val yoga = "योग"
    const val vara = "वार"
    const val masaAmanta = "माह (अमावस्यांत)"
    const val masaPurnimanta = "माह (पूर्णिमांत)"
    const val adhik = "अधिक"
    const val moonSign = "चन्द्र राशि"
    const val sunSign = "सूर्य राशि"
    const val ritu = "ऋतु"
    const val ayana = "अयन"
    const val samvatsara = "संवत्सर"
    const val vikramSamvat = "विक्रम संवत"
    const val gujaratiSamvat = "गुजराती संवत"
    const val shakaSamvat = "शक संवत"
    const val dishaShool = "दिशा शूल"
    const val todayMuhurat = "आज के मुहूर्त"
    const val brahma = "ब्रह्म मुहूर्त"
    const val pratahSandhya = "प्रातः संध्या"
    const val abhijit = "अभिजित"
    const val vijaya = "विजय मुहूर्त"
    const val godhuli = "गोधूलि"
    const val sayahnaSandhya = "सायं संध्या"
    const val nishita = "निशिता"
    const val amritKalam = "अमृत काल"
    const val rahuKaal = "राहु काल"
    const val yamaganda = "यमगंड"
    const val gulika = "गुलिक काल"
    const val durMuhurtam = "दुर्मुहूर्त"
    const val varjyam = "वर्ज्यम"
    const val bhadra = "भद्रा"
    const val panchak = "पंचक"
    const val gandMool = "गंड मूल"
    const val specialYoga = "विशेष योग"
    const val sunMoon = "सूर्योदय और चंद्रोदय"
    const val moonrise = "चंद्रोदय"
    const val moonset = "चंद्रास्त"
    const val dayLength = "दिनमान"
    const val nightLength = "रात्रिमान"
    const val lagnaAtSunrise = "सूर्योदय लग्न"
    const val sunNakshatra = "सूर्य नक्षत्र"
    const val moonNakshatra = "चंद्र नक्षत्र"
    const val padaCharan = "पद, चरण"
    const val padaNote = "नक्षत्र के चरण का अक्षर नामकरण के लिए माना जाता है।"
    const val starNote = "* वाले समय आधी रात के बाद, अगले सूर्योदय से पहले के हैं (जैसे 26:36* = अगले दिन 02:36)।"
    const val dataNote = "सभी समय चुने गए शहर के स्थानीय समय में हैं।"
    const val day = "दिन"
    const val night = "रात"
    const val choghadiya = "चौघड़िया"
    const val hora = "होरा"
    const val lagna = "लग्न"
    const val currentLagna = "वर्तमान लग्न"
    const val lagnaTable = "लग्न तालिका"
    const val remaining = "शेष समय"
    const val lagnaNote = "लग्न अगले सूर्योदय से कुछ मिनट पहले तक दिए गए हैं।"
    const val rahuToday = "आज का राहुकाल"
    const val rahuWeek = "सप्ताह का राहुकाल"
    const val start = "शुरू"
    const val end = "समाप्त"
    const val dayCol = "दिन"
    const val panchakMonth = "इस माह के पंचक"
    const val noPanchakMonth = "इस माह कोई पंचक नहीं"
    const val panchakNone = "पंचक नहीं है"
    const val bhadraMonth = "इस माह की भद्रा"
    const val bhadraToday = "आज की भद्रा"
    const val noBhadra = "भद्रा नहीं है"
    const val noBhadraMonth = "इस माह भद्रा नहीं"
    const val from = "से"
    const val upto = "तक"
    const val doghatiSoon = "दोघटी मुहूर्त जल्द आ रहे हैं।"
    const val muhuratSoon = "विवाह, गृह प्रवेश और अन्य मुहूर्त जल्द आ रहे हैं।"
    const val gocharSoon = "ग्रह गोचर जल्द आ रहा है।"
    const val askSoon = "पंडित जी से प्रश्न पूछने की सुविधा जल्द आ रही है।"

    // Monthly calendar
    val weekdaysMini = listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि")   // Sunday first
    const val purnima = "पूर्णिमा"
    const val amavasya = "अमावस्या"
    const val purnimaShort = "पू"
    const val amavasyaShort = "अ"
    const val festVrat = "त्यौहार / व्रत"
    const val thisMonth = "इस माह के व्रत एवं त्योहार"
    const val noneThisMonth = "इस माह में कोई नहीं"

    // Festivals
    val festTabs = listOf("हिंदू कैलेंडर", "त्यौहार", "व्रत")
    const val myState = "मेरा राज्य"
    fun monthAhead(f: Int, v: Int) = "इस माह आगे · $f त्यौहार और $v व्रत"
    fun pastToggle(n: Int, open: Boolean) = if (open) "बीते पर्व छिपाएँ" else "इस माह के बीते पर्व देखें ($n)"
    const val gone = "बीत गया"
    const val ekadashiNote = "एकादशी व्रत उदया तिथि से; पारण अगले दिन बताए गए समय में करें।"
    const val muhurat = "मुहूर्त"
    const val parana = "पारण"
    const val period = "अवधि"
    const val date = "तारीख"
    const val kind = "प्रकार"
    const val openPanchang = "इस दिन का पंचांग"
    const val panIndia = "पूरे भारत में"
    const val region = "क्षेत्र"
    const val kindFestival = "त्योहार"
    const val kindEkadashi = "एकादशी"
    const val kindVrat = "व्रत"
    const val kindRegional = "क्षेत्रीय"
    const val kindGandMool = "गंड मूल"
    const val kindPanchak = "पंचक"

    // Settings
    const val place = "स्थान"
    const val masaSystem = "माह प्रणाली"
    const val masaSystemSub = "पूर्णिमांत या अमांत"
    const val purnimantaShort = "पूर्णिमांत"
    const val amantaShort = "अमांत"
    const val language = "ऐप भाषा"
    const val languageSub = "हिंदी या English"
    const val hindi = "हिंदी"
    const val english = "English"
    const val timeFormat = "समय प्रारूप"
    const val timeFormatSub = "12 घंटे या 24 घंटे"
    const val h12 = "12 घंटे"
    const val h24 = "24 घंटे"
    const val notifSub = "त्यौहार, व्रत, पंचक आदि"
    const val theme = "थीम"
    const val themeSub = "सिस्टम, लाइट या डार्क"
    const val themeSystem = "सिस्टम"
    const val themeLight = "लाइट"
    const val themeDark = "डार्क"
    const val textSize = "अक्षर का आकार"
    const val textSizeSub = "पढ़ने में आसान आकार चुनें"
    val textSizes = listOf("A", "A+", "A++")
    const val myStateSub = "क्षेत्रीय त्यौहार इसी राज्य के दिखेंगे"
    const val dataVersion = "पंचांग डेटा"
    fun dataLine(gen: String, v: Int, xv: Int) = if (gen.isBlank()) "ऐप के साथ आया डेटा" else "संस्करण $v.$xv · $gen"
    const val city = "शहर"
    const val useLocation = "मेरी लोकेशन से शहर चुनें"
    const val locating = "लोकेशन ढूँढ रहे हैं…"
    const val locationFailed = "लोकेशन नहीं मिली, कृपया सूची से शहर चुनें"
    fun locationFound(city: String) = "आपका शहर: $city"
    const val locDenied = "लोकेशन की अनुमति नहीं मिली। सूची से शहर चुनें या फिर कोशिश करें।"
    const val locDeniedForever = "लोकेशन की अनुमति बंद है। फ़ोन की सेटिंग में देव मंदिर को लोकेशन की अनुमति दें।"
    const val locServicesOff = "फ़ोन की लोकेशन बंद है। उसे चालू करके फिर कोशिश करें।"
    const val locNoFix = "अभी लोकेशन नहीं मिल पाई। खुले में फिर कोशिश करें या सूची से शहर चुनें।"
    const val openAppSettings = "ऐप सेटिंग खोलें"
    const val openLocationSettings = "लोकेशन चालू करें"
    const val chooseCity = "शहर चुनें"
    const val chooseState = "राज्य चुनें"
    const val searchCity = "शहर का नाम लिखें"

    // Drawer
    const val featureSearch = "फ़ीचर खोजें"
    const val secCalendar = "कैलेंडर"
    const val secAstro = "ज्योतिष"
    const val secOther = "अन्य"
    const val dMonthly = "मासिक"
    const val dMonthlySub = "महीने का कैलेंडर, तिथि और पर्व"
    const val dPanchang = "पंचांग"
    const val dPanchangSub = "आज की तिथि, नक्षत्र, योग"
    const val dFest = "आगामी पर्व"
    const val dFestSub = "त्यौहार और व्रत की तिथियाँ"
    const val dMytithi = "मेरी तिथि"
    const val dMytithiSub = "जन्म तिथि और वर्षगाँठ"
    const val dKundli = "कुंडली"
    const val dKundliSub = "जन्म कुंडली बनाएँ"
    const val dMatch = "कुंडली मिलान"
    const val dMatchSub = "गुण मिलान"
    const val dMuhurat = "मुहूर्त"
    const val dMuhuratSub = "शुभ समय, चौघड़िया, होरा"
    val dMuhuratItems = listOf("पंचांग", "मुहूर्त", "चौघड़िया", "होरा", "लग्न")
    const val dTime = "वैदिक समय"
    const val dTimeSub = "घटी, पल और प्रहर"
    const val dMusic = "भक्ति रिंगटोन"
    const val dMusicSub = "आरती, भजन और मंत्र"
    const val dTools = "टूल्स"
    const val dToolsSub = "दिशा, जाप माला और अन्य"
    const val dSettings = "सेटिंग्स"
    const val dSettingsSub = "शहर, थीम, अक्षर का आकार"
    const val dInfo = "जानकारी"
    const val dInfoSub = "ऐप के बारे में"
    const val drawerFooter = "देव मंदिर · v2"

    // Shell tabs (static tops, nothing behind them yet)
    val chatCats = listOf("सभी", "प्रेम", "करियर", "विवाह", "स्वास्थ्य")
    const val chatSoon = "AI ज्योतिषी से चैट जल्द आ रही है। तब आप अपनी कुंडली, ग्रह और मुहूर्त पर सवाल पूछ सकेंगे।"
    const val kundliReport = "कुंडली रिपोर्ट बनवाएँ"
    const val kundliReportSub = "अपनी कुंडली से पूरी PDF रिपोर्ट पाएँ"
    val mandirSeg = listOf("लाइव दर्शन", "वर्चुअल मंदिर", "निर्देशिका")
    const val mandirSearch = "मंदिर, शहर, राज्य या देवता खोजें"
    val mandirChips = listOf("मेरे पास", "देवता", "सर्किट", "राज्य")
    const val yourCity = "आपका शहर"
    const val change = "बदलें"
    const val mandirSoon = "मंदिरों की सूची, लाइव दर्शन और वर्चुअल मंदिर जल्द आ रहे हैं।"
    const val suprabhat = "सुप्रभात"
    const val suprabhatLine = "आपका दिन मंगलमय हो"
    const val statusSoon = "स्टेटस बनाना और शेयर करना जल्द आ रहा है।"
    const val photo = "फ़ोटो"
    const val like = "पसंद"
    const val share = "शेयर"
    const val wishFrom = "शुभेच्छु"
    const val addName = "अपना नाम जोड़ें"

    val monthsHi = listOf(
        "जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून",
        "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर",
    )
    val monthsShort = listOf("जन॰", "फ़र॰", "मार्च", "अप्रै॰", "मई", "जून", "जुल॰", "अग॰", "सित॰", "अक्टू॰", "नव॰", "दिस॰")
    val weekdaysHi = listOf("सोमवार", "मंगलवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार", "रविवार")
    val weekdaysShort = listOf("सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि", "रवि")   // Monday first (ISO)

    fun dateLong(d: LocalDate) = "${d.dayOfMonth} ${monthsHi[d.monthValue - 1]} ${d.year}"
    fun dateShort(d: LocalDate) = "${d.dayOfMonth} ${monthsHi[d.monthValue - 1]}"
    fun weekday(d: LocalDate) = weekdaysHi[d.dayOfWeek.value - 1]
    fun wdShort(d: LocalDate) = weekdaysShort[d.dayOfWeek.value - 1]
    fun monthYear(d: LocalDate) = "${monthsHi[d.monthValue - 1]} ${d.year}"
    /** "रवि 22 नव॰" */
    fun cardDate(d: LocalDate) = "${wdShort(d)} ${d.dayOfMonth} ${monthsShort[d.monthValue - 1]}"
    /** Countdown under a festival (Ami, 18 Dec): आज, कल, "N दिन बाद" to 13, whole weeks to 29, then whole months. */
    fun inDays(n: Long) = when {
        n <= 0L -> today
        n == 1L -> tomorrow
        n < 14L -> "$n दिन बाद"
        n < 30L -> "${n / 7} सप्ताह बाद"
        else -> "${n / 30} माह बाद"
    }
    fun hoursMins(m: Int) = if (m >= 60) "${m / 60} घं. ${m % 60} मि. में" else "$m मि. में"
    fun minutes(m: Int) = "$m मिनट"
    fun lengthHm(m: Int) = "%d घं. %02d मि.".format(m / 60, m % 60)
    fun samvat(year: Int, name: String) = "$year $name"
}
