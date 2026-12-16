package com.devmandir.app.ui.area.mandir

import com.devmandir.app.ui.Pages
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.S
import com.devmandir.app.ui.Tab
import androidx.compose.runtime.Composable

/** Mandir area: aichat tab (aiprof, chist, chview), mandir tab (live, vd, profile, deva), status tab. */
fun registerMandirArea() {
    Pages.add("aichat", S.appName, header = false) { app, _ -> ChatScreen(app) }
    Pages.add("aiprof", AiT.profTitle, tab = Tab.Chat, back = true, header = false) { app, r -> AiProfScreen(app, r.arg) }
    Pages.add("aic", AiT.viewTitle, tab = Tab.Chat, back = true, header = false, bottomNav = false) { app, _ -> AiChatPage(app) }
    Pages.add("chist", AiT.histTitle, back = true) { app, _ -> ChatHistScreen(app) }
    Pages.add("chview", AiT.viewTitle, back = true) { app, r -> ChatViewScreen(app, r.arg) }
    // On Android the mandir tab is the virtual mandir ("आज के दर्शन"), full screen with the bottom nav only.
    val vm = PlatformPages.virtualMandir
    if (vm != null) Pages.add("mandir", S.titleMandir, header = false) { app, _ -> vm(app) }
    else Pages.add("mandir", S.titleMandir) { app, _ -> MandirScreen(app) }
    Pages.add("status", S.titleStatus) { app, _ -> StatusScreen(app) }
    Pages.add("live", TpT.liveTitle, tab = Tab.Mandir, back = true) { app, r -> LiveScreen(app, r.arg) }
    Pages.add("vd", TpT.vdTitle, tab = Tab.Mandir, back = true) { app, _ -> VdScreen(app) }
    // arg: temple id as a directory index ("2"), a temple name, or "name|city · deity"
    Pages.add("profile", TpT.profTitle, tab = Tab.Mandir, back = true) { app, r -> ProfileScreen(app, r.arg) }
    Pages.add("photocredits", "फ़ोटो श्रेय", back = true) { app, _ -> PhotoCreditsScreen(app) }
    Pages.add("deva", TpT.devaTitle, tab = Tab.Home) { app, _ -> DevaScreen(app) }
    // The prototype's मंदिर दर्शन page (लाइव / वर्चुअल / निर्देशिका) as an inner page, since the Android tab is the virtual mandir.
    Pages.add("mandirdir", S.titleMandir, tab = Tab.Mandir, back = true) { app, r -> MandirScreen(app, r.arg ?: "dir") }
}

/** Screens only the Android app can draw (Android resources, sound); set by MainActivity before the UI starts. */
object PlatformPages {
    var virtualMandir: (@Composable (AppState) -> Unit)? = null
}
