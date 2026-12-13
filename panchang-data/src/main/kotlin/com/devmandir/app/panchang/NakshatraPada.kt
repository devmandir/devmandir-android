package com.devmandir.app.panchang

/**
 * The traditional name syllable (नामाक्षर) of each nakshatra pada, e.g. Ashwini pada 2 = "चे", shown as
 * "(2 चे)" next to a nakshatra. A fixed naming table like the Hindi name tables in index.json (nothing is
 * calculated): index = nakshatra 0..26 (Ashwini = 0), then pada 1..4.
 */
object NakshatraPada {
    private val table = listOf(
        "चू", "चे", "चो", "ला",      // अश्विनी
        "ली", "लू", "ले", "लो",      // भरणी
        "अ", "ई", "उ", "ए",          // कृत्तिका
        "ओ", "वा", "वी", "वू",       // रोहिणी
        "वे", "वो", "का", "की",      // मृगशिरा
        "कू", "घ", "ङ", "छ",         // आर्द्रा
        "के", "को", "हा", "ही",      // पुनर्वसु
        "हू", "हे", "हो", "डा",      // पुष्य
        "डी", "डू", "डे", "डो",      // आश्लेषा
        "मा", "मी", "मू", "मे",      // मघा
        "मो", "टा", "टी", "टू",      // पूर्वा फाल्गुनी
        "टे", "टो", "पा", "पी",      // उत्तरा फाल्गुनी
        "पू", "ष", "ण", "ठ",         // हस्त
        "पे", "पो", "रा", "री",      // चित्रा
        "रू", "रे", "रो", "ता",      // स्वाति
        "ती", "तू", "ते", "तो",      // विशाखा
        "ना", "नी", "नू", "ने",      // अनुराधा
        "नो", "या", "यी", "यू",      // ज्येष्ठा
        "ये", "यो", "भा", "भी",      // मूल
        "भू", "धा", "फा", "ढा",      // पूर्वाषाढ़ा
        "भे", "भो", "जा", "जी",      // उत्तराषाढ़ा
        "खी", "खू", "खे", "खो",      // श्रवण
        "गा", "गी", "गू", "गे",      // धनिष्ठा
        "गो", "सा", "सी", "सू",      // शतभिषा
        "से", "सो", "दा", "दी",      // पूर्वा भाद्रपद
        "दू", "थ", "झ", "ञ",         // उत्तरा भाद्रपद
        "दे", "दो", "चा", "ची",      // रेवती
    )

    /** Syllable for nakshatra 0..26 and pada 1..4, or null outside that range. */
    fun syllable(nakshatra: Int, pada: Int): String? =
        if (nakshatra in 0..26 && pada in 1..4) table[nakshatra * 4 + pada - 1] else null

    internal val size: Int get() = table.size
}
