package preview

import com.devmandir.app.ui.*
import com.devmandir.app.ui.area.home.HomeWallet
import com.devmandir.app.ui.area.home.deleteDlg
import com.devmandir.app.ui.area.home.openNotif
import com.devmandir.app.ui.area.home.payDlg
import com.devmandir.app.ui.area.home.showExitDialog

/** Screenshots of the home area (names start with "home_"). Render only these with SHOTS=home_ sh ui-preview/render.sh */
fun homeShots(): List<Shot> = listOf(
    Shot("home_fx_slide1_dark", dark = true, setup = { com.devmandir.app.ui.screens.heroStartPage = 1 }),
    Shot("home_fx_slide2_dark", dark = true, setup = { com.devmandir.app.ui.screens.heroStartPage = 2 }),
    Shot("home_fx_slide1_light", setup = { com.devmandir.app.ui.screens.heroStartPage = 1 }),
    Shot("home_fx_slide2_light", setup = { com.devmandir.app.ui.screens.heroStartPage = 2 }),
    Shot("home_fx_main_dark", dark = true, setup = { com.devmandir.app.ui.screens.heroStartPage = 0 }),
    Shot("home_drawer_light", setup = { drawerOpen = true }),
    Shot("home_search_light", setup = { push(Route("search")) }),
    Shot("home_search_query_light", setup = { push(Route("search", "ganesh")) }),
    Shot("home_search_none_light", setup = { push(Route("search", "xyzq")) }),
    Shot("home_notif_light", setup = { openNotif(this) }),
    Shot("home_exit_light", setup = { showExitDialog(this) }),
    Shot("home_exit_dark", dark = true, setup = { showExitDialog(this) }),
    Shot("home_acct_light_full", full = true, setup = { HomeWallet.bal = 0; HomeWallet.tx.clear(); push(Route("acct")) }),
    Shot("home_acct_dark", dark = true, setup = { push(Route("acct")) }),
    Shot("home_acedit_light", setup = { push(Route("acct")); push(Route("acedit")) }),
    Shot("home_wallet_light", setup = { push(Route("wallet")) }),
    Shot("home_wallet_dark", dark = true, setup = { push(Route("wallet")) }),
    Shot("home_recharge_light", setup = { push(Route("recharge")) }),
    Shot("home_recharge_dark", dark = true, setup = { push(Route("recharge")) }),
    Shot("home_pay_light", setup = { push(Route("recharge")); payDlg(this, 100, 200) {} }),
    Shot("home_delacc_light", setup = { push(Route("acct")); deleteDlg(this) }),
    Shot("home_wallettx_light", setup = {
        HomeWallet.bal = 200; HomeWallet.tx.clear()
        HomeWallet.tx.add(HomeWallet.T("वॉलेट रिचार्ज", 200, "22 नव॰ 2026 · नमूना")); push(Route("wallet"))
    }),
    Shot("home_refer_light", setup = { HomeWallet.bal = 0; HomeWallet.tx.clear(); push(Route("refer")) }),
    Shot("home_help_light", setup = { push(Route("help")) }),
)
