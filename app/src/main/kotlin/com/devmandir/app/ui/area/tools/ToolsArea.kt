package com.devmandir.app.ui.area.tools

import com.devmandir.app.ui.Pages
import com.devmandir.app.ui.S
import com.devmandir.app.ui.Tab
import com.devmandir.app.ui.screens.CityPickerScreen
import com.devmandir.app.ui.screens.SettingsScreen
import com.devmandir.app.ui.screens.StatePickerScreen

/**
 * Tools area: settings, city, state, info, tools, sahitya, lit, path, jaap, ringtone, compass.
 * Header and bottom-nav as the prototype: ☰ on its MAIN pages, back arrow on readers (lit, path) and the
 * compass; sahitya / lit / path / jaap / ringtone keep होम selected (prototype NV map).
 *
 * Page arguments (app.open(id, arg)):
 *  - sahitya: a filter pill to start with ("आरती", "चालीसा", "भजन", "मंत्र", "कथा"); none = सभी
 *  - lit:     "title|kind · sub", e.g. "सूर्य आरती|आरती · रविवार"
 *  - path:    the title (default हनुमान चालीसा)
 *  - jaap:    mantra index 0..5 (home's "जाप माला" under आज का मंत्र passes "5")
 *  - ringtone: a search text (e.g. from the global search)
 */
fun registerToolsArea() {
    Pages.add("settings", S.titleSettings) { app, _ -> SettingsScreen(app) }
    Pages.add("city", S.chooseCity, back = true) { app, _ -> CityPickerScreen(app) }
    Pages.add("state", S.chooseState, back = true) { app, _ -> StatePickerScreen(app) }
    Pages.add("info", TS.info) { app, _ -> InfoScreen(app) }
    Pages.add("tools", TS.tools) { app, _ -> ToolsScreen(app) }
    Pages.add("sahitya", TS.sahitya, tab = Tab.Home) { app, r -> SahityaScreen(app, r) }
    Pages.add("lit", TS.lit, tab = Tab.Home, back = true) { app, r -> LitScreen(app, r) }
    Pages.add("path", TS.path, tab = Tab.Home, back = true) { app, r -> PathScreen(app, r) }
    Pages.add("jaap", TS.jaap, tab = Tab.Home) { app, r -> JaapScreen(app, r) }
    Pages.add("ringtone", TS.ringtone, tab = Tab.Home) { app, r -> RingtoneScreen(app, r) }
    Pages.add("compass", TS.compass, back = true) { app, _ -> CompassScreen(app) }
}
