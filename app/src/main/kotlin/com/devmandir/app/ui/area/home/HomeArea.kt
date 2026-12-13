package com.devmandir.app.ui.area.home

import com.devmandir.app.ui.Pages
import com.devmandir.app.ui.S
import com.devmandir.app.ui.screens.HomeScreen

/** Home area: home tab, drawer, header pages (search, notif, acct ...). */
fun registerHomeArea() {
    Pages.add("home", S.appName) { app, _ -> HomeScreen(app) }
}
