package com.devmandir.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.PTab
import com.devmandir.app.ui.S
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.area.home.H
import com.devmandir.app.ui.area.home.ZoomChips
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.PillButton
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.theme.Dm

/** Drawer menu items: icon, title, sub line (null = none), target page id. Texts as the prototype's drawer. */
private class Mi(val icon: Ic, val title: String, val sub: String?, val id: String)

private val CAL = listOf(
    Mi(Ic.Month, "मासिक", "माह के पक्ष एवं तिथि", "calendar"),
    Mi(Ic.Panch, "पंचांग", "दैनिक पंचांग, सूर्य-चन्द्र उदय/अस्त समय", "panchang"),
    Mi(Ic.Fest, "आगामी पर्व", "त्यौहार और व्रत", "festivals"),
    Mi(Ic.Mytithi, "मेरी तिथि", "अपनी तिथि सहेजें", "mytithi"),
)
private val ASTRO = listOf(
    Mi(Ic.Kundli, "कुंडली", "ग्रह स्थिति, लग्न", "kundli"),
    Mi(Ic.Match, "कुंडली मिलान", "गुण मिलान, अष्ट कूट", "milan"),
)
private val TIME = Mi(Ic.Time, "वैदिक समय", "इष्टकाल, घटी-पल", "hindutime")
private val OTHER = listOf(
    Mi(Ic.Music, "भक्ति रिंगटोन", "रिंगटोन खोजें और लगाएँ", "ringtone"),
    Mi(Ic.Tool, "टूल्स", null, "tools"),
    Mi(Ic.Gear, "सेटिंग्स", "स्थान और पसंद बदलें", "settings"),
    Mi(Ic.Info, "जानकारी", "देव मंदिर के बारे में", "info"),
)

/** Side menu (☰), as the prototype's drawer. Every item opens its page (unbuilt pages show "जल्द आ रहा है"). */
@Composable
fun Drawer(app: AppState) {
    val c = Dm.c
    var muhuratOpen by remember { mutableStateOf(false) }
    Box(
        Modifier.fillMaxSize().background(c.scrim).testTag("drawer_scrim")
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { app.drawerOpen = false }
    ) {
        val shape = RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp)
        Column(
            Modifier.fillMaxHeight().width(316.dp).clip(shape).background(c.card).border(1.dp, c.bd, shape).testTag("drawer")
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                .verticalScroll(rememberScrollState()).padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 20.dp),
        ) {
            // header: logo, name, city · masa system
            Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(c.hlb), contentAlignment = Alignment.Center) {
                    Tx("द", Dm.t.s18, color = c.onHl, bold = true)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Tx(H.appName, Dm.t.s20.copy(lineHeight = Dm.t.s20.fontSize * 1.2f), color = c.tx, bold = true, maxLines = 1)
                    Tx("${app.city?.nameHi ?: ""}, ${H.bharat} · ${if (app.amanta) H.amanta else H.purnimanta}", Dm.t.s14, color = c.mut, maxLines = 1)
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
            Spacer(Modifier.height(8.dp))
            // feature search
            Row(
                Modifier.padding(horizontal = 8.dp, vertical = 4.dp).fillMaxWidth().height(52.dp).clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, c.bd, RoundedCornerShape(12.dp)).testTag("drawer_search")
                    .clickable { app.drawerOpen = false; app.open("search") }.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DmIcon(Ic.Search, tint = if (c.dark) Color(0xFFEFE4CE) else c.hl, size = 22.dp)
                Spacer(Modifier.width(12.dp))
                Tx(H.featureSearch, Dm.t.s16, color = c.mut, maxLines = 1)
            }
            // text size
            Column(
                Modifier.padding(top = 10.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.card)
                    .border(1.dp, c.bd, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Tx(H.textSize, Dm.t.s16, color = c.tx, maxLines = 1)
                Spacer(Modifier.height(10.dp))
                ZoomChips(app.textSize, "drawer", Modifier.fillMaxWidth()) { app.setTextSizePref(it) }
            }
            Section(H.secCalendar)
            CAL.forEach { Item(app, it) }
            Section(H.secAstro)
            ASTRO.forEach { Item(app, it) }
            Item(app, Mi(Ic.Muhurt, "मुहूर्त", "मुहूर्त, चौघड़िया एवं होरा", "muhurat_menu"), trailing = if (muhuratOpen) Ic.Up else Ic.Down) {
                muhuratOpen = !muhuratOpen
            }
            if (muhuratOpen) {
                val targets = listOf(PTab.DAILY, PTab.MUHURAT, PTab.CHOGHADIYA, PTab.HORA, PTab.LAGNA)
                Column(Modifier.padding(start = 54.dp, bottom = 4.dp)) {
                    S.dMuhuratItems.forEachIndexed { i, label ->
                        Box(
                            Modifier.fillMaxWidth().heightIn(min = 46.dp).clip(RoundedCornerShape(12.dp)).testTag("drawer_muh_$i")
                                .clickable { app.openPanchang(app.today(), targets[i]) }.padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) { Tx(label, Dm.t.s18, color = c.hl, maxLines = 1) }
                    }
                }
            }
            Item(app, TIME)
            Section(H.secOther)
            OTHER.forEach { Item(app, it, trailing = if (it.id == "tools") Ic.Fwd else null) }
            Spacer(Modifier.height(6.dp))
            val info = rememberLoad(app, "info") { app.repo.dataInfo() }.get()
            Tx("${H.version}${info?.generated?.takeIf { it.isNotBlank() }?.let { " · ${S.dataVersion} $it" } ?: ""}",
                Dm.t.s12, color = c.mut, modifier = Modifier.padding(14.dp))
        }
    }
}

@Composable
private fun Section(text: String) {
    Tx(text, Dm.t.s14, color = Dm.c.mut, modifier = Modifier.padding(start = 14.dp, top = 16.dp, bottom = 6.dp))
}

@Composable
private fun Item(app: AppState, m: Mi, trailing: Ic? = null, onClick: (() -> Unit)? = null) {
    val c = Dm.c
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.padding(bottom = 6.dp).fillMaxWidth().heightIn(min = 60.dp).clip(shape)
            .background(if (c.dark) Color(0xFF301D0F) else c.soft)
            .border(1.dp, if (c.dark) Color(0xFF624424) else Color(0xFFEFE2C6), shape)
            .testTag("drawer_${m.id}")
            .clickable { if (onClick != null) onClick() else { app.drawerOpen = false; app.open(m.id) } }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DmIcon(m.icon, tint = if (c.dark) Color(0xFFEFE4CE) else c.tx, size = 24.dp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Tx(m.title, Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.3f), color = c.hl, bold = true, maxLines = 1)
            if (m.sub != null) Tx(m.sub, Dm.t.s14.copy(lineHeight = Dm.t.s14.fontSize * 1.3f), color = c.tx, maxLines = 2)
        }
        if (trailing != null) DmIcon(trailing, tint = if (c.dark) Color(0xFFEFE4CE) else c.tx, size = 22.dp)
    }
}

/**
 * Overlay for [AppState.sheet]: "जल्द आ रहा है", an event's details, or a custom sheet. A [Sheet.Custom] whose key
 * starts with "dlg_" is drawn as a centred dialog (its body draws its own box), every other one as a bottom sheet.
 */
@Composable
fun SheetHost(app: AppState) {
    val sheet = app.sheet ?: return
    val c = Dm.c
    if (sheet is Sheet.Custom && sheet.key.startsWith("dlg_")) {
        Box(
            Modifier.fillMaxSize().background(c.scrim).testTag("dlg_scrim")
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { app.sheet = null },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.padding(20.dp).widthIn(max = 400.dp).fillMaxWidth().testTag(sheet.key)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { },
            ) { sheet.body(app) }
        }
        return
    }
    Box(
        Modifier.fillMaxSize().background(c.scrim)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { app.sheet = null },
        contentAlignment = Alignment.BottomCenter,
    ) {
        val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        Column(
            Modifier.fillMaxWidth().clip(shape).background(c.card)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                .verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 20.dp)
                .let { if (sheet is Sheet.Custom) it.testTag("sheet_" + sheet.key) else it },
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).width(44.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(c.bd))
            Spacer(Modifier.height(14.dp))
            when (sheet) {
                is Sheet.Soon -> {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)).background(c.peach), contentAlignment = Alignment.Center) {
                            DmIcon(Ic.Time, tint = c.hl, size = 32.dp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Tx(sheet.what, Dm.t.s20, color = c.hd, bold = true, align = TextAlign.Center)
                        Tx(S.comingSoon, Dm.t.s18, color = c.hl, bold = true, align = TextAlign.Center)
                        Tx(S.comingSoonLine, Dm.t.s16, color = c.mut, align = TextAlign.Center)
                        Spacer(Modifier.height(10.dp))
                        PillButton(S.ok, { app.sheet = null }, Modifier.fillMaxWidth().testTag("soon_ok"))
                    }
                }
                is Sheet.Event -> EventDetails(app, sheet.event)
                is Sheet.Custom -> {
                    sheet.title?.let { Tx(it, Dm.t.s20, color = c.hd, bold = true); Spacer(Modifier.height(10.dp)) }
                    sheet.body(app)
                }
            }
        }
    }
}
