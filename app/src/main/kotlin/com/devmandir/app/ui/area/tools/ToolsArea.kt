package com.devmandir.app.ui.area.tools

import com.devmandir.app.ui.Pages
import com.devmandir.app.ui.S
import com.devmandir.app.ui.screens.CityPickerScreen
import com.devmandir.app.ui.screens.SettingsScreen
import com.devmandir.app.ui.screens.StatePickerScreen

/** Tools area: settings, city, state, info, tools, sahitya, lit, path, jaap, ringtone, compass, sankalp. */
fun registerToolsArea() {
    Pages.add("settings", S.titleSettings) { app, _ -> SettingsScreen(app) }
    Pages.add("city", S.chooseCity, back = true) { app, _ -> CityPickerScreen(app) }
    Pages.add("state", S.chooseState, back = true) { app, _ -> StatePickerScreen(app) }
}
