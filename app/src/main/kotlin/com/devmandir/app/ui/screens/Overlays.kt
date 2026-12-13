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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.PTab
import com.devmandir.app.ui.Route
import com.devmandir.app.ui.S
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.PillButton
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm

/** Side menu (☰), as the prototype's drawer. Items without a screen open "जल्द आ रहा है". */
@Composable
fun Drawer(app: AppState) {
    val c = Dm.c
    var muhuratOpen by remember { mutableStateOf(false) }
    Box(
        Modifier.fillMaxSize().background(c.scrim)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { app.drawerOpen = false }
    ) {
        val shape = RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp)
        Column(
            Modifier.fillMaxHeight().width(316.dp).clip(shape).background(c.card)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                .verticalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 20.dp),
        ) {
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(c.hlb), contentAlignment = Alignment.Center) {
                    Tx("द", Dm.t.s24, color = c.onHl, bold = true)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Tx(S.appName, Dm.t.s20, color = c.tx, bold = true, maxLines = 1)
                    Tx("${app.city?.nameHi ?: ""} · ${if (app.amanta) S.amantaShort else S.purnimantaShort}", Dm.t.s14, color = c.mut, maxLines = 1)
                }
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(20.dp)).clickable { app.drawerOpen = false }, contentAlignment = Alignment.Center) {
                    DmIcon(Ic.X, tint = c.mut, size = 22.dp)
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(22.dp)).background(c.soft)
                    .border(1.dp, c.bd, RoundedCornerShape(22.dp)).clickable { app.soon(S.featureSearch) }.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DmIcon(Ic.Search, tint = c.mut, size = 20.dp)
                Spacer(Modifier.width(10.dp))
                Tx(S.featureSearch, Dm.t.s16, color = c.mut, maxLines = 1)
            }
            Section(S.secCalendar)
            Item(Ic.Month, S.dMonthly, S.dMonthlySub) { app.openMonth() }
            Item(Ic.Panch, S.dPanchang, S.dPanchangSub) { app.openPanchang(app.today()) }
            Item(Ic.Fest, S.dFest, S.dFestSub) { app.openFestivals() }
            Item(Ic.Mytithi, S.dMytithi, S.dMytithiSub) { app.soon(S.dMytithi) }
            Section(S.secAstro)
            Item(Ic.Kundli, S.dKundli, S.dKundliSub) { app.soon(S.dKundli) }
            Item(Ic.Match, S.dMatch, S.dMatchSub) { app.soon(S.dMatch) }
            Item(Ic.Muhurt, S.dMuhurat, S.dMuhuratSub, trailing = if (muhuratOpen) Ic.Up else Ic.Down) { muhuratOpen = !muhuratOpen }
            if (muhuratOpen) {
                val targets = listOf(PTab.DAILY, PTab.MUHURAT, PTab.CHOGHADIYA, PTab.HORA, PTab.LAGNA)
                Column(Modifier.padding(start = 20.dp, bottom = 8.dp)) {
                    S.dMuhuratItems.forEachIndexed { i, label ->
                        Row(
                            Modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(12.dp))
                                .clickable { app.openPanchang(app.today(), targets[i]) }.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(6.dp).clip(RoundedCornerShape(3.dp)).background(c.hl))
                            Spacer(Modifier.width(10.dp))
                            Tx(label, Dm.t.s16, color = c.tx, maxLines = 1)
                        }
                    }
                }
            }
            Item(Ic.Time, S.dTime, S.dTimeSub) { app.soon(S.dTime) }
            Section(S.secOther)
            Item(Ic.Music, S.dMusic, S.dMusicSub) { app.soon(S.dMusic) }
            Item(Ic.Tool, S.dTools, S.dToolsSub) { app.soon(S.dTools) }
            Item(Ic.Gear, S.dSettings, S.dSettingsSub) { app.push(Route.Settings) }
            Item(Ic.Info, S.dInfo, S.dInfoSub) { app.soon(S.dInfo) }
            Spacer(Modifier.height(16.dp))
            val info = rememberLoad(app, "info") { app.repo.dataInfo() }.get()
            Tx("${S.drawerFooter}${info?.generated?.takeIf { it.isNotBlank() }?.let { " · ${S.dataVersion} $it" } ?: ""}",
                Dm.t.s12, color = c.mut, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun Section(text: String) {
    Tx(text, Dm.t.s14, color = Dm.c.mut, modifier = Modifier.padding(start = 6.dp, top = 16.dp, bottom = 8.dp))
}

@Composable
private fun Item(icon: Ic, title: String, sub: String, trailing: Ic? = null, onClick: () -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.padding(bottom = 8.dp).fillMaxWidth().heightIn(min = 60.dp)
            .let { if (c.dark) it else it.softShadow(shape, 3.dp) }.clip(shape).background(if (c.dark) c.soft else c.card)
            .border(1.dp, if (c.dark) c.bd else c.headerLine, shape).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DmIcon(icon, tint = c.hl, size = 24.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Tx(title, Dm.t.s18, color = c.hl, bold = true, maxLines = 1)
            Tx(sub, Dm.t.s14, color = c.mut, maxLines = 1)
        }
        if (trailing != null) DmIcon(trailing, tint = c.hl, size = 20.dp)
    }
}

/** Bottom sheet for [AppState.sheet]: "जल्द आ रहा है" or an event's details. */
@Composable
fun SheetHost(app: AppState) {
    val sheet = app.sheet ?: return
    val c = Dm.c
    Box(
        Modifier.fillMaxSize().background(c.scrim)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { app.sheet = null },
        contentAlignment = Alignment.BottomCenter,
    ) {
        val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        Column(
            Modifier.fillMaxWidth().clip(shape).background(c.card)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                .verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 20.dp),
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
                        PillButton(S.ok, { app.sheet = null }, Modifier.fillMaxWidth())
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
