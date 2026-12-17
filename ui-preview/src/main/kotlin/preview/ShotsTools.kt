package preview

import com.devmandir.app.ui.*

/** Screenshots of the tools area (names start with "tools_"). Render only these with SHOTS=tools_ sh ui-preview/render.sh */
fun toolsShots(): List<Shot> {
    val pages = listOf("settings", "info", "tools", "sahitya", "lit", "path", "jaap", "ringtone", "compass", "city", "state")
    val out = mutableListOf<Shot>()
    for (dark in listOf(false, true)) {
        val m = if (dark) "dark" else "light"
        for (p in pages) out += Shot("tools_${p}_$m", dark, setup = { registerAllPages(); open(p) })
    }
    out += listOf(
        Shot("tools_settings_light_full", full = true, setup = { registerAllPages(); open("settings") }),
        Shot("tools_sahitya_bhajan_light", setup = { registerAllPages(); open("sahitya", "भजन") }),
        Shot("tools_sahitya_light_full", full = true, setup = { registerAllPages(); open("sahitya") }),
        Shot("tools_lit_light_full", full = true, setup = { registerAllPages(); open("lit", "सूर्य आरती|आरती · रविवार") }),
        Shot("tools_lit_chalisa_light", setup = { registerAllPages(); open("lit", "शिव चालीसा|चालीसा · सोमवार") }),
        Shot("tools_murti_sahitya_light_full", full = true, setup = { registerAllPages(); open("sahitya") }),
        Shot("tools_murti_sahitya_dark_full", true, full = true, setup = { registerAllPages(); open("sahitya") }),
        Shot("tools_murti_lit_light", setup = { registerAllPages(); open("lit", "हनुमान आरती|आरती · मंगलवार") }),
        Shot("tools_murti_katha_light", setup = { registerAllPages(); open("lit", "सत्यनारायण व्रत कथा|कथा · पूर्णिमा") }),
        Shot("tools_murti_katha_dark", true, setup = { registerAllPages(); open("lit", "एकादशी कथा|कथा · एकादशी") }),
        Shot("tools_murti_kathalist_light", setup = { registerAllPages(); open("sahitya", "कथा") }),
        Shot("tools_murti_prerak_dark", true, setup = { registerAllPages(); open("lit", "प्रेरक कहानी|कथा · आज की कहानी") }),
        Shot("tools_murti_lit_dark", true, setup = { registerAllPages(); open("lit", "दुर्गा चालीसा|चालीसा · नवरात्रि") }),
        Shot("tools_path_light_full", full = true, setup = { registerAllPages(); open("path") }),
        Shot("tools_jaap_light_full", full = true, setup = { registerAllPages(); open("jaap") }),
        Shot("tools_ringtone_light_full", full = true, setup = { registerAllPages(); open("ringtone") }),
        Shot("tools_ringtone_search_light", setup = { registerAllPages(); open("ringtone", "गायत्री") }),
        Shot("tools_ringtone_none_light", setup = { registerAllPages(); open("ringtone", "xyz") }),
        Shot("tools_compass_light_full", full = true, setup = { registerAllPages(); open("compass") }),
        Shot("tools_notif_sheet_light", setup = { registerAllPages(); open("settings"); com.devmandir.app.ui.screens.openNotifSheet(this) }),
        Shot("tools_city_error_light", setup = { registerAllPages(); open("city"); locationFailed = true; locationError = LocResult.DeniedForever }),
        Shot("tools_city_servicesoff_dark", dark = true, setup = { registerAllPages(); open("city"); locationFailed = true; locationError = LocResult.ServicesOff }),
    )
    return out
}
