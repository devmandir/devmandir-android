package com.devmandir.app.panchang

/**
 * Hindi names of the 34 data cities. Names only, copied from the earlier Dev Mandir app's Cities.kt
 * (other-engine/devmandir-engine/kotlin-engine/Cities.kt, field nameHi "वाराणसी, उत्तर प्रदेश"):
 * nameHi = the part before the first comma, placeHi = the full text. No values from that engine are used.
 */
internal object CityNames {
    val PLACE_HI: Map<String, String> = mapOf(
        "varanasi" to "वाराणसी, उत्तर प्रदेश",
        "ayodhya" to "अयोध्या, उत्तर प्रदेश",
        "mathura" to "मथुरा, उत्तर प्रदेश",
        "haridwar" to "हरिद्वार, उत्तराखंड",
        "ujjain" to "उज्जैन, मध्य प्रदेश",
        "rishikesh" to "ऋषिकेश, उत्तराखंड",
        "prayagraj" to "प्रयागराज, उत्तर प्रदेश",
        "puri" to "पुरी, ओडिशा",
        "tirupati" to "तिरुपति, आंध्र प्रदेश",
        "dwarka" to "द्वारका, गुजरात",
        "delhi" to "नई दिल्ली, दिल्ली",
        "mumbai" to "मुंबई, महाराष्ट्र",
        "patna" to "पटना, बिहार",
        "raipur" to "रायपुर, छत्तीसगढ़",
        "panaji" to "पणजी, गोवा",
        "chandigarh" to "चंडीगढ़, हरियाणा और पंजाब",
        "shimla" to "शिमला, हिमाचल प्रदेश",
        "ranchi" to "राँची, झारखंड",
        "bengaluru" to "बेंगलुरु, कर्नाटक",
        "thiruvananthapuram" to "तिरुवनंतपुरम, केरल",
        "guwahati" to "गुवाहाटी, असम",
        "imphal" to "इम्फाल, मणिपुर",
        "shillong" to "शिलांग, मेघालय",
        "gangtok" to "गंगटोक, सिक्किम",
        "jaipur" to "जयपुर, राजस्थान",
        "chennai" to "चेन्नई, तमिलनाडु",
        "hyderabad" to "हैदराबाद, तेलंगाना",
        "kolkata" to "कोलकाता, पश्चिम बंगाल",
        "srinagar" to "श्रीनगर, जम्मू और कश्मीर",
        "jammu" to "जम्मू, जम्मू और कश्मीर",
        "leh" to "लेह, लद्दाख",
        "puducherry" to "पुदुच्चेरी, पुदुच्चेरी",
        "portblair" to "पोर्ट ब्लेयर (श्री विजय पुरम), अंडमान और निकोबार",
        "itanagar" to "ईटानगर, अरुणाचल प्रदेश",
    )

    /** (nameHi, placeHi); an unknown id (a city added by a data update) falls back to the id. */
    fun of(id: String): Pair<String, String> {
        val place = PLACE_HI[id] ?: return id to id
        return place.substringBefore(',').trim() to place
    }
}
