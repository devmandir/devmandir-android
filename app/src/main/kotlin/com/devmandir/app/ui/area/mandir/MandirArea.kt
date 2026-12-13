package com.devmandir.app.ui.area.mandir

import com.devmandir.app.ui.Pages
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.S
import androidx.compose.runtime.Composable

/** Mandir area: aichat tab (aiprof, chist, chview), mandir tab (live, vd, profile, deva), status tab. */
fun registerMandirArea() {
    Pages.add("aichat", S.appName) { app, _ -> ChatScreen(app) }
    // On Android the mandir tab is the virtual mandir ("आज के दर्शन"), full screen with the bottom nav only.
    val vm = PlatformPages.virtualMandir
    if (vm != null) Pages.add("mandir", S.titleMandir, header = false) { app, _ -> vm(app) }
    else Pages.add("mandir", S.titleMandir) { app, _ -> MandirScreen(app) }
    Pages.add("status", S.titleStatus) { app, _ -> StatusScreen(app) }
}

/** Screens only the Android app can draw (Android resources, sound); set by MainActivity before the UI starts. */
object PlatformPages {
    var virtualMandir: (@Composable (AppState) -> Unit)? = null
}
