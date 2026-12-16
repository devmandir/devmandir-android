package preview

import com.devmandir.app.ui.*
import com.devmandir.app.ui.area.jyotish.jy

/** Screenshots of the jyotish area (names start with "jyotish_"). Render only these with SHOTS=jyotish_ sh ui-preview/render.sh */
private fun js(name: String, dark: Boolean = false, full: Boolean = false, setup: AppState.() -> Unit) =
    Shot(name, dark, full, setup = { registerAllPages(); setup() })

fun jyotishShots(): List<Shot> = listOf(
    js("jyotish_kundli_light") { open("kundli") },
    js("jyotish_kundli_dark", dark = true) { open("kundli") },
    js("jyotish_kundli_open_light") { com.devmandir.app.ui.area.jyotish.kReturn = true; jy.kTab = "open"; open("kundli") },
    js("jyotish_kres_light_full", full = true) { jy.kResult = jy.profs[0]; open("kres") },
    js("jyotish_milan_light_full", full = true) { open("milan") },
    js("jyotish_mres_light_full", full = true) { open("mres") },
    js("jyotish_kprof_light") { open("kprof") },
    js("jyotish_kpdf_light") { open("kpdf") },
    js("jyotish_kpdf_dark", dark = true) { open("kpdf") },
    js("jyotish_rpd_light_full", full = true) { open("rpd", "2") },
    js("jyotish_rpick_light") { open("rpd", "2"); com.devmandir.app.ui.area.jyotish.reportPicker(this, "कुंडली मिलान रिपोर्ट", 2) {} },
    js("jyotish_rashi_light") { open("rashi") },
    js("jyotish_rashi_dark", dark = true) { open("rashi") },
    js("jyotish_rashi_week_light") { open("rashi"); jy.rt = 1; jy.rsel = 4 },
    js("jyotish_rashi_today_full", full = true) { open("rashi"); jy.rsel = 4 },
    js("jyotish_rashi_week_full", full = true) { open("rashi"); jy.rt = 1; jy.rsel = 4 },
    js("jyotish_rashi_month_full", full = true) { open("rashi"); jy.rt = 2; jy.rsel = 4 },
    js("jyotish_rashi_year_full", full = true) { open("rashi"); jy.rt = 3; jy.rsel = 4 },
    js("jyotish_rashi_prof_today_full", full = true) { open("rashi"); jy.rprofs.add(jy.profKey(jy.profs[0])); jy.rprof = 0 },
    js("jyotish_rashi_prof_week_full", full = true) { open("rashi"); jy.rprofs.add(jy.profKey(jy.profs[0])); jy.rprof = 0; jy.rt = 1 },
    js("jyotish_rashi_prof_year_full", full = true) { open("rashi"); jy.rprofs.add(jy.profKey(jy.profs[0])); jy.rprof = 0; jy.rt = 3 },
    js("jyotish_rashi_pick_light") { open("rashi"); jy.rprofs.add(jy.profKey(jy.profs[0])); jy.rprof = 0; com.devmandir.app.ui.area.jyotish.pickRashiProfile(this, null) },
    js("jyotish_rashi_confirm_light") { open("rashi"); jy.rprofs.add(jy.profKey(jy.profs[0])); jy.rprof = 0; com.devmandir.app.ui.area.jyotish.confirmRashiProfile(this, 1) },
    js("jyotish_rashi_dark_month_full", dark = true, full = true) { open("rashi"); jy.rt = 2; jy.rsel = 4 },
    js("jyotish_palm_light") { open("palm") },
    js("jyotish_face_light") { open("face") },
    js("jyotish_face_dark", dark = true) { open("face") },
    js("jyotish_palm_sheet_light") { open("palm"); com.devmandir.app.ui.area.jyotish.photoSheet(this, "palm") },
    js("jyotish_palm_res_light_full", full = true) { open("palm"); jy.photo["palm"] = "1"; jy.res["palm"] = "done" },
    js("jyotish_pandit_light_full", full = true) { open("pandit") },
    js("jyotish_fq_light") { open("pandit"); open("fq") },
    js("jyotish_fq_dark", dark = true) { open("pandit"); open("fq") },
    js("jyotish_fq_own_light_full", full = true) { open("fq"); jy.fown = true },
    js("jyotish_fp_light") { jy.fq = "मुझे नई नौकरी कब मिलेगी?"; open("fp") },
    js("jyotish_fp_dark", dark = true) { jy.fq = "मुझे नई नौकरी कब मिलेगी?"; open("fp") },
    js("jyotish_fp_form_light_full", full = true) { open("fp"); jy.fpEdit = -1 },
    js("jyotish_fc_light") { jy.fq = "मुझे नई नौकरी कब मिलेगी?"; open("fc") },
    js("jyotish_fw_light") { open("fw") },
    js("jyotish_fr_light_full", full = true) { jy.fq = "मुझे नई नौकरी कब मिलेगी?"; open("fr") },
    js("jyotish_myrep_light_full", full = true) { open("myrep") },
)
