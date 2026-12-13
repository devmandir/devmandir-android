package com.devmandir.app.ui.area.mandir

import com.devmandir.app.ui.Pages
import com.devmandir.app.ui.S

/** Mandir area: aichat tab (aiprof, chist, chview), mandir tab (live, vd, profile, deva), status tab. */
fun registerMandirArea() {
    Pages.add("aichat", S.appName) { app, _ -> ChatScreen(app) }
    Pages.add("mandir", S.titleMandir) { app, _ -> MandirScreen(app) }
    Pages.add("status", S.titleStatus) { app, _ -> StatusScreen(app) }
}
