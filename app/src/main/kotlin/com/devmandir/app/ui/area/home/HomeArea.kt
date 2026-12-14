package com.devmandir.app.ui.area.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.devmandir.app.ui.Pages
import com.devmandir.app.ui.S
import com.devmandir.app.ui.screens.HomeScreen

/** Home area: home tab, drawer, header pages (search, notif, acct ...), wallet, recharge, refer, help. */
fun registerHomeArea() {
    Pages.add("home", S.appName) { app, _ -> HomeScreen(app) }
    // Feature search: full screen over everything (prototype #gs).
    Pages.add("search", H.searchHint, back = true, header = false, bottomNav = false) { app, r -> SearchPage(app, r.arg) }
    // The bell opens a dialog, not a page: the route removes itself at once and shows the dialog over the page below.
    Pages.add("notif", H.notifTitle, back = true, header = false) { app, _ ->
        Box(Modifier.fillMaxSize())
        LaunchedEffect(Unit) { app.pop(); openNotif(app) }
    }
    // प्रोफ़ाइल draws its own header (no profile button while it is open, as the prototype).
    Pages.add("acct", H.tProfile, back = true, header = false) { app, _ -> AcctPage(app) }
    Pages.add("acedit", H.tEdit, back = true) { app, _ -> EditPage(app) }
    Pages.add("wallet", H.tWallet, back = true) { app, _ -> WalletPage(app) }
    Pages.add("recharge", H.tRecharge, back = true) { app, _ -> RechargePage(app) }
    Pages.add("refer", H.tRefer, back = true) { app, _ -> ReferPage(app) }
    Pages.add("help", H.tHelp, back = true) { app, _ -> HelpPage(app) }
}
