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
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Animatable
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
private class Mi(val icon: Ic, val title: String, val sub: String?, val id: String, val art: String? = null)

private val CAL = listOf(
    Mi(Ic.Month, "मासिक", "माह के पक्ष एवं तिथि", "calendar", "menu/calendar.webp"),
    Mi(Ic.Panch, "पंचांग", "दैनिक पंचांग, सूर्य-चन्द्र उदय/अस्त समय", "panchang", "menu/panchang.webp"),
    Mi(Ic.Fest, "आगामी पर्व", "त्यौहार और व्रत", "festivals", "menu/upcoming.webp"),
    Mi(Ic.Mytithi, "मेरी तिथि", "अपनी तिथि सहेजें", "mytithi", "menu/mytithi.webp"),
)
private val ASTRO = listOf(
    Mi(Ic.Kundli, "कुंडली", "ग्रह स्थिति, लग्न", "kundli", "menu/kundli.webp"),
    Mi(Ic.Match, "कुंडली मिलान", "गुण मिलान, अष्ट कूट", "milan", "menu/milan.webp"),
)
private val TIME = Mi(Ic.Time, "वैदिक समय", "इष्टकाल, घटी-पल", "hindutime", "menu/vedic_time.webp")
private val OTHER = listOf(
    Mi(Ic.Music, "भक्ति रिंगटोन", "रिंगटोन खोजें और लगाएँ", "ringtone", "menu/ringtone.webp"),
    Mi(Ic.Tool, "टूल्स", null, "tools", "menu/tools.webp"),
    Mi(Ic.Gear, "सेटिंग्स", "स्थान और पसंद बदलें", "settings", "menu/settings.webp"),
    Mi(Ic.Info, "जानकारी", "देव मंदिर के बारे में", "info", "menu/info.webp"),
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
                com.devmandir.app.ui.components.DmLogo(48.dp, dark = app.isDark)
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
            Item(app, Mi(Ic.Muhurt, "मुहूर्त", "मुहूर्त, चौघड़िया एवं होरा", "muhurat_menu", "menu/muhurat.webp"), trailing = if (muhuratOpen) Ic.Up else Ic.Down) {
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
        // Ami's menu pictures (17 Dec icon set); the line icon stays as the fallback
        val pic = m.art?.let { com.devmandir.app.ui.components.img(it) }
        if (pic != null) androidx.compose.foundation.Image(pic, null, Modifier.size(30.dp))
        else DmIcon(m.icon, tint = if (c.dark) Color(0xFFEFE4CE) else c.tx, size = 24.dp)
        Spacer(Modifier.width(if (pic != null) 12.dp else 16.dp))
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
    val current = app.sheet
    val c = Dm.c
    // Ami, 15 Dec: sheets slide up and down, and a downward swipe closes them.
    var shown by remember { mutableStateOf<Sheet?>(null) }
    val progress = remember { Animatable(1f) }          // 0 = open, 1 = hidden below the screen
    var drag by remember { mutableStateOf(0f) }           // px pulled down by the finger
    var h by remember { mutableStateOf(1200) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(current) {
        if (current != null) {
            shown = current
            if (app.testMode) progress.snapTo(0f) else progress.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
            drag = 0f
        } else if (shown != null) {
            if (!app.testMode) progress.animateTo(1f, tween(200, easing = FastOutLinearInEasing))
            shown = null; drag = 0f
        }
    }
    val sheet = current ?: shown ?: return
    val conn = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0f && drag > 0f) { val d = maxOf(available.y, -drag); drag += d; return Offset(0f, d) }
                return Offset.Zero
            }
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0f && source == NestedScrollSource.Drag) { drag += available.y; return Offset(0f, available.y) }
                return Offset.Zero
            }
            override suspend fun onPreFling(available: Velocity): Velocity {
                if (drag <= 0f) return Velocity.Zero
                if (drag > h * 0.25f || available.y > 1500f) app.sheet = null
                else animate(drag, 0f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) { v, _ -> drag = v }
                return available
            }
        }
    }
    val shut = (progress.value + drag / h.coerceAtLeast(1)).coerceIn(0f, 1f)
    if (sheet is Sheet.Custom && sheet.key.startsWith("dlg_")) {
        Box(
            Modifier.fillMaxSize().graphicsLayer { alpha = 1f - progress.value }.background(c.scrim).testTag("dlg_scrim")
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { app.sheet = null },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.padding(20.dp).widthIn(max = 400.dp).fillMaxWidth().testTag(sheet.key)
                    .graphicsLayer { val k = 0.92f + 0.08f * (1f - progress.value); scaleX = k; scaleY = k }
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { },
            ) { sheet.body(app) }
        }
        return
    }
    Box(
        Modifier.fillMaxSize().graphicsLayer { alpha = 1f - shut }.background(c.scrim)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { app.sheet = null },
    )
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        Column(
            Modifier.fillMaxWidth()
                .onSizeChanged { h = it.height.coerceAtLeast(1) }
                .graphicsLayer { translationY = progress.value * h + drag }
                .clip(shape).background(c.card)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                .draggable(
                    rememberDraggableState { d -> drag = (drag + d).coerceAtLeast(0f) },
                    Orientation.Vertical,
                    onDragStopped = { v ->
                        if (drag > h * 0.25f || v > 1500f) app.sheet = null
                        else scope.launch { animate(drag, 0f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) { x, _ -> drag = x } }
                    },
                )
                .nestedScroll(conn)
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
