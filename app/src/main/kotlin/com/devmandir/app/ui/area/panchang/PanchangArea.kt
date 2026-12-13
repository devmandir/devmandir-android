package com.devmandir.app.ui.area.panchang

import com.devmandir.app.ui.Pages
import com.devmandir.app.ui.S
import com.devmandir.app.ui.Tab
import com.devmandir.app.ui.screens.FestivalsScreen
import com.devmandir.app.ui.screens.PanchangScreen

/** Panchang area: panchang tab, calendar, festivals, mytithi, hindutime, pchakra, rchakra. */
fun registerPanchangArea() {
    Pages.add("panchang", S.titlePanchang) { app, _ -> PanchangScreen(app) }
    Pages.add("festivals", S.titleFestivals, tab = Tab.Panchang) { app, _ -> FestivalsScreen(app) }
}
