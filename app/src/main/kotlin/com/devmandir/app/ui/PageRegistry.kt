package com.devmandir.app.ui

/**
 * Every page of the app, by prototype id. Each area registers its own pages in its own file, so the
 * areas can be built in parallel without touching this file or DevMandirApp.kt.
 *
 *  home     : home tab, drawer, header pages (search, notif, acct, wallet, recharge ...)
 *  panchang : panchang tab (all top tabs), calendar, festivals, mytithi, hindutime, pchakra, rchakra
 *  jyotish  : kundli, milan, kpdf, kres, mres, rashi, palm, face, pandit / fq fp fc fw fr flow
 *  mandir   : aichat tab (+ aiprof, chist, chview), mandir tab (+ live, vd, profile, deva), status tab
 *  tools    : settings, city, state, info, tools, sahitya, lit, path, jaap, ringtone, compass, sankalp
 */
private var registered = false

fun registerAllPages() {
    if (registered) return
    registered = true
    com.devmandir.app.ui.area.home.registerHomeArea()
    com.devmandir.app.ui.area.panchang.registerPanchangArea()
    com.devmandir.app.ui.area.jyotish.registerJyotishArea()
    com.devmandir.app.ui.area.mandir.registerMandirArea()
    com.devmandir.app.ui.area.tools.registerToolsArea()
}
