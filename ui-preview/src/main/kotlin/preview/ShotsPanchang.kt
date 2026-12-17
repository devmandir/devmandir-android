package preview

import com.devmandir.app.ui.*

/** Screenshots of the panchang area (names start with "panchang_"). Render only these with SHOTS=panchang_ sh ui-preview/render.sh */
fun panchangShots(): List<Shot> {
    fun ptab(t: Int): AppState.(com.devmandir.app.panchang.PanchangRepository) -> Unit = { tab = Tab.Panchang; panchangTab = t }
    fun page(id: String): AppState.(com.devmandir.app.panchang.PanchangRepository) -> Unit = { open(id) }
    val out = mutableListOf<Shot>()
    for (dark in listOf(false, true)) {
        val m = if (dark) "dark" else "light"
        out += Shot("panchang_p_daily_$m", dark, setup = ptab(PTab.DAILY))
        out += Shot("panchang_p_calendar_$m", dark, setup = ptab(PTab.MONTH))
        out += Shot("panchang_p_festivals_$m", dark, setup = { openFestivals() })
        out += Shot("panchang_p_mytithi_$m", dark, setup = page("mytithi"))
        out += Shot("panchang_p_hindutime_$m", dark, setup = page("hindutime"))
        out += Shot("panchang_p_pchakra_$m", dark, setup = page("pchakra"))
        out += Shot("panchang_p_rchakra_$m", dark, setup = page("rchakra"))
        out += Shot("panchang_p_sankalp_$m", dark, setup = page("sankalp"))
    }
    out += listOf(
        // 17 Dec fixes (Ami): header band, tab text, date pills, इस माह button, event card order, swipes
        Shot("panchang_fx_daily_dark", true, setup = ptab(PTab.DAILY)),
        Shot("panchang_fx_daily_light", setup = ptab(PTab.DAILY)),
        Shot("panchang_fx_hora_dark", true, setup = ptab(PTab.HORA)),
        Shot("panchang_fx_month_full", full = true, setup = ptab(PTab.MONTH)),
        Shot("panchang_fx_event_dark", true, setup = { r ->
            openFestivals()
            r.events(cityId, today(), today().plusDays(40), stateCode).firstOrNull { it.nameHi.contains("गीता") }?.let { sheet = Sheet.Event(it) }
        }),
        Shot("panchang_fx_event", setup = { r ->
            openFestivals()
            r.events(cityId, today(), today().plusDays(40), stateCode).firstOrNull { it.nameHi.contains("गीता") }?.let { sheet = Sheet.Event(it) }
        }),
        Shot("panchang_fx_fest_vrat_ek", prefs = listOf("panchang_vk" to "ek"), setup = { openFestivals(); festTab = 2 }),
        // 17 Dec: Ami's प्रदोष pictures
        Shot("panchang_art_pr", prefs = listOf("panchang_vk" to "pr"), setup = { openFestivals(); festTab = 2 }),
        Shot("panchang_art_pr_dark", true, prefs = listOf("panchang_vk" to "pr"), setup = { openFestivals(); festTab = 2 }),
        Shot("panchang_art_sheet", setup = { r ->
            openFestivals()
            r.events(cityId, today(), today().plusDays(60), stateCode).firstOrNull { it.nameHi.contains("प्रदोष") }?.let { sheet = Sheet.Event(it) }
        }),
        Shot("panchang_art_sheet_dark", true, setup = { r ->
            openFestivals()
            r.events(cityId, today(), today().plusDays(60), stateCode).firstOrNull { it.nameHi.contains("प्रदोष") }?.let { sheet = Sheet.Event(it) }
        }),
        Shot("panchang_art_month_full", full = true, setup = ptab(PTab.MONTH)),
        // 17 Dec: Ami's icon packs (vrat-parv, Chandra 30 tithi, Vedic panchang)
        Shot("panchang_ic_fest_full", full = true, setup = { openFestivals(); festTab = 0 }),
        Shot("panchang_ic_fest_dark_full", true, full = true, setup = { openFestivals(); festTab = 0 }),
        Shot("panchang_ic_vrat_full", full = true, setup = { openFestivals(); festTab = 2 }),
        Shot("panchang_ic_daily", setup = ptab(PTab.DAILY)),
        Shot("panchang_ic_oct27_full", full = true, setup = { openFestivals(); festTab = 0; festPast = true; festMonth = java.time.LocalDate.of(2027, 10, 1) }),
        Shot("panchang_mu_oct27_kl_full", full = true, state = "KL", setup = { openFestivals(); festTab = 0; festPast = true; festMonth = java.time.LocalDate.of(2027, 10, 1) }),
        Shot("panchang_ic_mar27_full", full = true, setup = { openFestivals(); festTab = 0; festPast = true; festMonth = java.time.LocalDate.of(2027, 3, 1) }),
        Shot("panchang_ic_jan27v_full", full = true, setup = { openFestivals(); festTab = 2; festPast = true; festMonth = java.time.LocalDate.of(2027, 1, 1) }),
        Shot("panchang_ic_aug27_full", full = true, setup = { openFestivals(); festTab = 0; festPast = true; festMonth = java.time.LocalDate.of(2027, 8, 1) }),
        Shot("panchang_ic_daily_dark", true, setup = ptab(PTab.DAILY)),
        Shot("panchang_ic_nak", setup = { r ->
            tab = Tab.Panchang; panchangTab = PTab.DAILY
            val d = r.day(cityId, today(), stateCode); val n = d.nakshatras.first()
            com.devmandir.app.ui.screens.openPg(this, d, S.nakshatra, n.name, "")
        }),
        Shot("panchang_full_yoga", setup = { r ->
            tab = Tab.Panchang; panchangTab = PTab.DAILY
            val d = r.day(cityId, today(), stateCode); val n = d.yogas.first()
            com.devmandir.app.ui.screens.openPg(this, d, S.yoga, n.name, "")
        }),
        Shot("panchang_full_karana", setup = { r ->
            tab = Tab.Panchang; panchangTab = PTab.DAILY
            val d = r.day(cityId, today(), stateCode); val n = d.karanas.first()
            com.devmandir.app.ui.screens.openPg(this, d, S.karana, n.name, "")
        }),
        Shot("panchang_full_masa", setup = { r ->
            tab = Tab.Panchang; panchangTab = PTab.DAILY
            val d = r.day(cityId, today(), stateCode)
            com.devmandir.app.ui.screens.openPg(this, d, S.masaPurnimanta, d.masaPurnimantaHi, "")
        }),
        Shot("panchang_opta_daily_full", false, full = true, setup = { com.devmandir.app.ui.components.PanArt.rowIcons = false; tab = Tab.Panchang; panchangTab = PTab.DAILY }),
        Shot("panchang_opta_dailyd_full", true, full = true, setup = { com.devmandir.app.ui.components.PanArt.rowIcons = false; tab = Tab.Panchang; panchangTab = PTab.DAILY }),
        Shot("panchang_opta_cho_full", false, full = true, setup = { com.devmandir.app.ui.components.PanArt.rowIcons = false; tab = Tab.Panchang; panchangTab = PTab.CHOGHADIYA }),
        Shot("panchang_opta_chod_full", true, full = true, setup = { com.devmandir.app.ui.components.PanArt.rowIcons = false; tab = Tab.Panchang; panchangTab = PTab.CHOGHADIYA }),
        Shot("panchang_opta_hora_full", false, full = true, setup = { com.devmandir.app.ui.components.PanArt.rowIcons = false; tab = Tab.Panchang; panchangTab = PTab.HORA }),
        Shot("panchang_opta_gochar_full", true, full = true, setup = { com.devmandir.app.ui.components.PanArt.rowIcons = false; tab = Tab.Panchang; panchangTab = PTab.GOCHAR }),
        Shot("panchang_optb_daily_full", false, full = true, setup = { com.devmandir.app.ui.components.PanArt.rowIcons = true; tab = Tab.Panchang; panchangTab = PTab.DAILY }),
        Shot("panchang_optb_dailyd_full", true, full = true, setup = { com.devmandir.app.ui.components.PanArt.rowIcons = true; tab = Tab.Panchang; panchangTab = PTab.DAILY }),
        Shot("panchang_optb_cho_full", false, full = true, setup = { com.devmandir.app.ui.components.PanArt.rowIcons = true; tab = Tab.Panchang; panchangTab = PTab.CHOGHADIYA }),
        Shot("panchang_optb_chod_full", true, full = true, setup = { com.devmandir.app.ui.components.PanArt.rowIcons = true; tab = Tab.Panchang; panchangTab = PTab.CHOGHADIYA }),
        Shot("panchang_optb_hora_full", false, full = true, setup = { com.devmandir.app.ui.components.PanArt.rowIcons = true; tab = Tab.Panchang; panchangTab = PTab.HORA }),
        Shot("panchang_optb_gochar_full", true, full = true, setup = { com.devmandir.app.ui.components.PanArt.rowIcons = true; tab = Tab.Panchang; panchangTab = PTab.GOCHAR }),
        Shot("panchang_full_jan27_tn_full", full = true, state = "TN", setup = { openFestivals(); festTab = 0; festPast = true; festMonth = java.time.LocalDate.of(2027, 1, 1) }),
        Shot("panchang_full_aug27_kl_full", full = true, state = "KL", setup = { openFestivals(); festTab = 0; festPast = true; festMonth = java.time.LocalDate.of(2027, 8, 1) }),
        Shot("panchang_full_daily_dark_full", true, full = true, setup = ptab(PTab.DAILY)),
        Shot("panchang_full_cho_dark_full", true, full = true, setup = ptab(PTab.CHOGHADIYA)),
        Shot("panchang_full_drawer_dark", true, setup = { drawerOpen = true }),
        Shot("panchang_ic_tithi", setup = { r ->
            tab = Tab.Panchang; panchangTab = PTab.DAILY
            val d = r.day(cityId, today(), stateCode); val t = d.tithis.first()
            com.devmandir.app.ui.screens.openPg(this, d, S.tithi, com.devmandir.app.ui.screens.F.tithiPlain(t.name), "")
        }),
        Shot("panchang_t_daily_full", full = true, setup = ptab(PTab.DAILY)),
        Shot("panchang_t_daily_h12_full", full = true, prefs = listOf("tools_time_format" to "12"), setup = ptab(PTab.DAILY)),
        Shot("panchang_t_lagna_h12_full", full = true, prefs = listOf("tools_time_format" to "12"), setup = ptab(PTab.LAGNA)),
        Shot("panchang_t_cho_h12_full", full = true, prefs = listOf("tools_time_format" to "12"), setup = ptab(PTab.CHOGHADIYA)),
        Shot("panchang_t_calendar_fs130_full", full = true, fontScale = 1.3f, setup = ptab(PTab.MONTH)),
        Shot("panchang_t_calendar_aplusplus_full", full = true, prefs = listOf("text_size" to "2"), setup = ptab(PTab.MONTH)),
        Shot("panchang_t_hora_full", full = true, setup = ptab(PTab.HORA)),
        Shot("panchang_t_cho_full", full = true, setup = ptab(PTab.CHOGHADIYA)),
        Shot("panchang_t_doghati_full", full = true, setup = ptab(PTab.DOGHATI)),
        Shot("panchang_t_rahu_full", full = true, setup = ptab(PTab.RAHU)),
        Shot("panchang_t_panchak_full", full = true, setup = ptab(PTab.PANCHAK)),
        Shot("panchang_t_bhadra_full", full = true, setup = ptab(PTab.BHADRA)),
        Shot("panchang_t_muhurat_full", full = true, setup = ptab(PTab.MUHURAT)),
        Shot("panchang_t_muhurat_2027feb_full", full = true, setup = { tab = Tab.Panchang; panchangTab = PTab.MUHURAT; panchangDate = java.time.LocalDate.of(2027, 2, 1) }),
        Shot("panchang_t_muhurat_2028_full", full = true, setup = { tab = Tab.Panchang; panchangTab = PTab.MUHURAT; panchangDate = java.time.LocalDate.of(2028, 3, 1) }),
        Shot("panchang_mu_dark_full", true, full = true, setup = ptab(PTab.MUHURAT)),
        Shot("panchang_s_disha", setup = { r -> tab = Tab.Panchang; panchangTab = PTab.DAILY; com.devmandir.app.ui.screens.openDisha(this, r.day(cityId, today(), stateCode)) }),
        Shot("panchang_t_lagna_full", full = true, setup = ptab(PTab.LAGNA)),
        Shot("panchang_t_gochar_full", full = true, setup = ptab(PTab.GOCHAR)),
        Shot("panchang_t_ask", setup = ptab(PTab.ASK)),
        Shot("panchang_t_calendar_full", full = true, setup = ptab(PTab.MONTH)),
        Shot("panchang_t_festivals_vrat_full", full = true, setup = { openFestivals(); festTab = 2 }),
        Shot("panchang_t_mytithi_full", full = true, setup = page("mytithi")),
        Shot("panchang_t_hindutime_full", full = true, setup = page("hindutime")),
        Shot("panchang_t_pchakra_full", full = true, setup = page("pchakra")),
        Shot("panchang_t_rchakra_full", full = true, setup = page("rchakra")),
        Shot("panchang_t_sankalp_full", full = true, setup = page("sankalp")),
        Shot("panchang_s_datepicker_chooser", setup = { tab = Tab.Panchang; panchangTab = PTab.MONTH; com.devmandir.app.ui.area.panchang.openDatePicker(this, java.time.LocalDate.of(2026, 12, 1), null, chooser = true) { } }),
        Shot("panchang_s_datepicker", setup = { tab = Tab.Panchang; panchangTab = PTab.DAILY; com.devmandir.app.ui.screens.pickPanchangDate(this) }),
        Shot("panchang_s_tithi", setup = { r ->
            tab = Tab.Panchang; panchangTab = PTab.DAILY
            val d = r.day(cityId, today(), stateCode); val t = d.tithis.first { (it.end ?: 9999) > d.sunrise }
            com.devmandir.app.ui.screens.openPg(this, d, S.tithi, "त्रयोदशी", "26:37*",
                com.devmandir.app.ui.area.panchang.limbNext(this, d, (t.end ?: d.sunrise + 1) - 1, { it.tithis }))
        }),
        Shot("panchang_s_moonsign", setup = { r ->
            tab = Tab.Panchang; panchangTab = PTab.DAILY
            val d = r.day(cityId, today(), stateCode); val m = d.moonSigns.first()
            com.devmandir.app.ui.screens.openPg(this, d, S.moonSign, m.name, "",
                com.devmandir.app.ui.area.panchang.limbNext(this, d, (m.end ?: d.sunrise + 1) - 1, { it.moonSigns }, label = { "${it.name} राशि" }))
        }),
        Shot("panchang_s_paksha", setup = { r ->
            tab = Tab.Panchang; panchangTab = PTab.DAILY
            val d = r.day(cityId, today(), stateCode)
            com.devmandir.app.ui.screens.openPg(this, d, S.paksha, d.pakshaHi, "",
                com.devmandir.app.ui.area.panchang.limbNext(this, d, d.sunrise, { it.tithis }, key = { (it.index ?: 1) <= 15 },
                    label = { if ((it.index ?: 1) <= 15) "शुक्ल पक्ष" else "कृष्ण पक्ष" }, n = 3))
        }),
        Shot("panchang_s_sunsign", setup = { r ->
            tab = Tab.Panchang; panchangTab = PTab.DAILY
            val d = r.day(cityId, today(), stateCode)
            com.devmandir.app.ui.screens.openPg(this, d, S.sunSign, d.sunSignHi, "", com.devmandir.app.ui.area.panchang.sunSignNext(this, d))
        }),
        Shot("panchang_calmonth_today", setup = { tab = Tab.Panchang; panchangTab = PTab.MONTH; calendarMonth = java.time.LocalDate.of(2028, 3, 1) }),
        Shot("panchang_s_mytithi_add", setup = { open("mytithi"); com.devmandir.app.ui.area.panchang.openAddSheet(this, true) { _, _ -> } }),
        Shot("panchang_t_mytithi_pun_full", full = true, prefs = listOf("panchang_pun" to "1"), setup = page("mytithi")),
        Shot("panchang_s_event", setup = { r ->
            openFestivals()
            r.events(cityId, today(), today().plusDays(40), stateCode).firstOrNull()?.let { sheet = Sheet.Event(it) }
        }),
    )
    return out
}
