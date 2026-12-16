package preview

import com.devmandir.app.ui.*
import com.devmandir.app.ui.area.mandir.*

/** Screenshots of the mandir area (names start with "mandir_"). Render only these with SHOTS=mandir_ sh ui-preview/render.sh */
fun mandirShots(): List<Shot> = listOf(
    Shot("mandir_aichat", setup = { goTab(Tab.Chat) }),
    Shot("mandir_aichat_dark", dark = true, setup = { goTab(Tab.Chat) }),
    Shot("mandir_aichat_list", setup = { goTab(Tab.Chat); ai.grid = false }),
    Shot("mandir_aiprof", setup = { goTab(Tab.Chat); open("aiprof", "1") }),
    Shot("mandir_aic", setup = { goTab(Tab.Chat); aiBegin(this, 0); aiFlush(this) }),
    Shot("mandir_chist_empty", setup = { goTab(Tab.Chat); open("chist") }),
    Shot("mandir_chist", setup = { goTab(Tab.Chat); aiBegin(this, 0, open = false); aiFlush(this); open("chist") }),
    Shot("mandir_status", setup = { goTab(Tab.Status) }),
    Shot("mandir_status_dark", dark = true, setup = { goTab(Tab.Status) }),
    Shot("mandir_deva", setup = { goTab(Tab.Home); open("deva") }),
    Shot("mandir_deva_dark", dark = true, setup = { goTab(Tab.Home); open("deva") }),
    Shot("mandir_live", setup = { goTab(Tab.Mandir); open("live") }),
    Shot("mandir_live_full", full = true, setup = { goTab(Tab.Mandir); open("live") }),
    Shot("mandir_live_dark", dark = true, setup = { goTab(Tab.Mandir); open("live") }),
    Shot("mandir_vd", setup = { goTab(Tab.Mandir); open("vd") }),
    Shot("mandir_profile", setup = { goTab(Tab.Mandir); open("profile", "0") }),
    Shot("mandir_profile_id", setup = { goTab(Tab.Mandir); open("profile", "ram_mandir") }),
    Shot("mandir_profile_full", full = true, setup = { goTab(Tab.Mandir); open("profile", "काशी विश्वनाथ") }),
    Shot("mandir_dir", setup = { goTab(Tab.Mandir); open("mandirdir") }),
    Shot("mandir_dir_dark", dark = true, setup = { goTab(Tab.Mandir); open("mandirdir") }),
    Shot("mandir_dir_cir", setup = { goTab(Tab.Mandir); open("mandirdir"); tp.dm = "cir" }),
    Shot("mandir_seg_live", setup = { goTab(Tab.Mandir); open("mandirdir", "x"); tp.seg = 0 }),
    Shot("mandir_dir_near_full", full = true, setup = { goTab(Tab.Mandir); open("mandirdir"); tp.dm = "near" }),
    Shot("mandir_dir_cir_light", setup = { goTab(Tab.Mandir); open("mandirdir"); tp.dm = "cir" }),
    Shot("mandir_profile_kashi_full", full = true, setup = { goTab(Tab.Mandir); open("profile", "kashi_vishwanath") }),
    Shot("mandir_live_list_full", full = true, setup = { goTab(Tab.Mandir); open("mandirdir", "x"); tp.seg = 0 }),
    Shot("mandir_live_player_full", full = true, setup = { goTab(Tab.Mandir); open("live", "kashi_vishwanath") }),
    Shot("mandir_vm_before", setup = { VmStage.withJyoti = false; PlatformPages.virtualMandir = { a -> VmStage.Page(a) }; registerMandirArea(); goTab(Tab.Mandir) }),
    Shot("mandir_vm_after_off", setup = { VmStage.withJyoti = true; PlatformPages.virtualMandir = { a -> VmStage.Page(a) }; registerMandirArea(); goTab(Tab.Mandir) }),
    Shot("mandir_vm_after_lit", prefs = listOf("vm_jyoti_since" to "2026-11-15"), setup = { VmStage.withJyoti = true; PlatformPages.virtualMandir = { a -> VmStage.Page(a) }; registerMandirArea(); goTab(Tab.Mandir) }),
    Shot("mandir_vm_jyoti_sheet_off", setup = { VmStage.withJyoti = true; PlatformPages.virtualMandir = { a -> VmStage.Page(a) }; registerMandirArea(); goTab(Tab.Mandir); openJyotiSheet(this) }),
    Shot("mandir_vm_jyoti_sheet_lit", prefs = listOf("vm_jyoti_since" to "2026-11-15"), setup = { VmStage.withJyoti = true; PlatformPages.virtualMandir = { a -> VmStage.Page(a) }; registerMandirArea(); goTab(Tab.Mandir); openJyotiSheet(this) }),
    Shot("mandir_vm_bhajan_sheet", setup = { VmStage.withJyoti = true; PlatformPages.virtualMandir = { a -> VmStage.Page(a) }; registerMandirArea(); goTab(Tab.Mandir); openBhajanSheet(this, "दुर्गा") }),
    Shot("mandir_vd_after", prefs = listOf("vm_jyoti_since" to "2026-11-15"), setup = { goTab(Tab.Mandir); open("vd") }),
    Shot("mandir_photo_credit_demo", setup = { goTab(Tab.Mandir); open("profile", "kashi_demo") }),
    Shot("mandir_chview", setup = { goTab(Tab.Chat); aiBegin(this, 0, open = false); aiFlush(this); open("chview", "0") }),
)
