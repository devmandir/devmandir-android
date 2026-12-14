package com.devmandir.app.ui.area.panchang

import com.devmandir.app.ui.Pages
import com.devmandir.app.ui.S
import com.devmandir.app.ui.Tab
import com.devmandir.app.ui.screens.FestivalsScreen
import com.devmandir.app.ui.screens.PanchangScreen

/** Panchang area: panchang tab, calendar, festivals, mytithi, hindutime, pchakra, rchakra, sankalp. */
fun registerPanchangArea() {
    Pages.add("panchang", S.titlePanchang) { app, _ -> PanchangScreen(app) }
    Pages.add("festivals", S.titleFestivals, tab = Tab.Panchang) { app, _ -> FestivalsScreen(app) }
    Pages.add("mytithi", "मेरी तिथि", tab = Tab.Panchang) { app, _ -> MyTithiPage(app) }
    Pages.add("hindutime", "वैदिक समय") { app, _ -> HinduTimePage(app) }
    Pages.add("pchakra", "पंचांग चक्र", back = true) { app, _ -> PChakraPage(app) }
    Pages.add("rchakra", "राशि चक्र", back = true) { app, _ -> RChakraPage(app) }
    Pages.add("sankalp", "संकल्प मंत्र", back = true) { app, _ -> SankalpPage(app) }
}
