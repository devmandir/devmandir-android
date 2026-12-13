package com.devmandir.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.Route
import com.devmandir.app.ui.S
import com.devmandir.app.ui.components.DmCard
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.DmImage
import com.devmandir.app.ui.components.ErrorCard
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.PillButton
import com.devmandir.app.ui.components.Seg
import com.devmandir.app.ui.components.TabStrip
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm

/**
 * Settings (prototype .set rows in one card). Working: स्थान, मेरा राज्य, माह प्रणाली, थीम, अक्षर का आकार,
 * data version. ऐप भाषा (English), 12-hour time and सूचनाएँ open "जल्द आ रहा है".
 */
@Composable
fun SettingsScreen(app: AppState) {
    val c = Dm.c
    val states = rememberLoad(app, "states") { app.repo.states() }.get()
    val stateName = states?.firstOrNull { it.code == app.stateCode }?.nameHi ?: S.chooseState
    val info = rememberLoad(app, "info") { app.repo.dataInfo() }.get()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 24.dp)) {
        DmCard(Modifier.fillMaxWidth(), radius = 20.dp) {
            SetRow(Ic.Pin, S.place, app.city?.let { "${it.nameHi}, ${S.india}" } ?: S.chooseCity, chevron = true) { app.push(Route.CityPicker) }
            SetRow(Ic.Flag, S.myState, stateName, chevron = true) { app.push(Route.StatePicker) }
            SetRow(Ic.Cal, S.masaSystem, S.masaSystemSub)
            SegBox { Seg(listOf(S.purnimantaShort, S.amantaShort), if (app.amanta) 1 else 0, { app.setAmantaPref(it == 1) }) }
            SetRow(Ic.Sun, S.theme, S.themeSub)
            val themes = listOf("system", "light", "dark")
            SegBox { Seg(listOf(S.themeSystem, S.themeLight, S.themeDark), themes.indexOf(app.theme).coerceAtLeast(0), { app.setThemePref(themes[it]) }) }
            SetRow(Ic.Edit, S.textSize, S.textSizeSub)
            SegBox { Seg(S.textSizes, app.textSize, { app.setTextSizePref(it) }) }
            SetRow(Ic.Globe, S.language, S.languageSub)
            SegBox { Seg(listOf(S.hindi, "${S.english} · ${S.soonShort}"), 0, { if (it == 1) app.soon(S.english) }, dim = setOf(1)) }
            SetRow(Ic.Time, S.timeFormat, S.timeFormatSub)
            SegBox { Seg(listOf(S.h12, S.h24), 1, { if (it == 0) app.soon(S.h12) }) }
            SetRow(Ic.Bell, S.notifications, S.notifSub, chevron = true) { app.soon(S.notifications) }
            SetRow(Ic.Info, S.dataVersion, info?.let { S.dataLine(it.generated, it.formatVersion, it.companionVersion) } ?: S.dash, border = false)
        }
    }
}

@Composable
private fun SegBox(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 0.dp)) { content() }
}

@Composable
private fun SetRow(icon: Ic, title: String, sub: String, chevron: Boolean = false, border: Boolean = true, onClick: (() -> Unit)? = null) {
    val c = Dm.c
    Column {
        Row(
            Modifier.fillMaxWidth().let { if (onClick != null) it.clickable(onClick = onClick) else it }.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(40.dp)) { DmIcon(icon, tint = c.hl, size = 24.dp) }
            Column(Modifier.weight(1f)) {
                Tx(title, Dm.t.s18, color = c.hl, maxLines = 1)
                Tx(sub, Dm.t.s14, color = c.tx, maxLines = 2)
            }
            if (chevron) DmIcon(Ic.Fwd, tint = c.hl, size = 22.dp)
        }
        if (border) Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
    }
}

/** City list with search and "use my location". */
@Composable
fun CityPickerScreen(app: AppState) {
    val c = Dm.c
    var q by remember { mutableStateOf("") }
    val cities = rememberLoad(app, "cities") { app.repo.cities().sortedBy { it.nameHi } }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(12.dp, 12.dp, 12.dp, 0.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SearchField(q, { q = it }, S.searchCity)
            PillButton(if (app.locating) S.locating else S.useLocation, { app.locate(openPickerOnFail = false) },
                Modifier.fillMaxWidth(), icon = Ic.Pin, filled = false)
            if (app.locationFailed) Tx(S.locationFailed, Dm.t.s14, color = c.danger)
        }
        val list = cities.get()
        if (list == null) {
            Box(Modifier.padding(12.dp)) { ErrorCard(onRetry = { app.reload++ }) }
        } else {
            val t = q.trim()
            val shown = list.filter { t.isEmpty() || it.nameHi.contains(t) || it.placeHi.contains(t) || it.id.contains(t, ignoreCase = true) }
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp, 10.dp, 12.dp, 24.dp)) {
                items(shown, key = { it.id }) { city ->
                    PickRow(city.nameHi, city.placeHi, city.id == app.cityId) { app.setCity(city); app.pop() }
                }
            }
        }
    }
}

/** State list for "मेरा राज्य". */
@Composable
fun StatePickerScreen(app: AppState) {
    val states = rememberLoad(app, "states") { app.repo.states() }
    val list = states.get()
    if (list == null) {
        Box(Modifier.padding(12.dp)) { ErrorCard(onRetry = { app.reload++ }) }
    } else {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp, 10.dp, 12.dp, 24.dp)) {
            items(list.sortedBy { it.nameHi }, key = { it.code }) { s ->
                PickRow(s.nameHi, s.zoneHi, s.code == app.stateCode) { app.setState(s.code); app.pop() }
            }
        }
    }
}

@Composable
private fun PickRow(title: String, sub: String, selected: Boolean, onClick: () -> Unit) {
    val c = Dm.c
    Row(
        Modifier.fillMaxWidth().height(62.dp).clip(RoundedCornerShape(14.dp))
            .background(if (selected) c.pill else Color.Transparent).clickable(onClick = onClick).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Tx(title, Dm.t.s18, bold = selected, color = if (selected) c.hl else c.tx, maxLines = 1)
            Tx(sub, Dm.t.s14, color = c.mut, maxLines = 1)
        }
        if (selected) DmIcon(Ic.Ok, tint = c.hl)
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit, hint: String) {
    val c = Dm.c
    val shape = RoundedCornerShape(Dm.s.pillRadius)
    Row(
        Modifier.fillMaxWidth().height(Dm.s.buttonHeight).clip(shape).background(c.card).border(1.dp, c.bd, shape).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DmIcon(Ic.Search, tint = c.hl, size = 20.dp)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Tx(hint, Dm.t.s16, color = c.mut, maxLines = 1)
            BasicTextField(value, onChange, Modifier.fillMaxWidth(), singleLine = true,
                textStyle = Dm.t.s16.copy(color = c.tx), cursorBrush = SolidColor(c.hl))
        }
    }
}

/** Notice card used by the tabs that are only a shell for now. */
@Composable
private fun SoonNotice(line: String, icon: Ic) {
    val c = Dm.c
    DmCard(Modifier.fillMaxWidth(), fill = c.soft, border = c.bd, padding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(c.peach), contentAlignment = Alignment.Center) {
                DmIcon(icon, tint = c.hl, size = 26.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Tx(S.comingSoon, Dm.t.s18, color = c.hl, bold = true)
                Tx(line, Dm.t.s14, color = c.tx)
            }
        }
    }
}

/** चैट: the top of the prototype's AI ज्योतिषी page; nothing behind it yet (no astrologer data). */
@Composable
fun ChatScreen(app: AppState) {
    val c = Dm.c
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(c.bg), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(56.dp, 48.dp).clickable { app.soon(S.tabChat) }, contentAlignment = Alignment.Center) {
                DmIcon(Ic.Listv, tint = c.hl, size = 28.dp)
            }
            Box(Modifier.weight(1f)) { TabStrip(S.chatCats, 0, { if (it != 0) app.soon(S.chatCats[it]) }) }
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SoonNotice(S.chatSoon, Ic.Chat)
            val shape = RoundedCornerShape(18.dp)
            Row(
                Modifier.fillMaxWidth().height(72.dp).softShadow(shape, 4.dp).clip(shape)
                    .background(Brush.horizontalGradient(listOf(Color(0xFF8E1E0A), Color(0xFFC2410C))))
                    .clickable { app.soon(S.kundliReport) }.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DmImage("ico_kpdf.png", Modifier.size(48.dp), placeholder = Color.Transparent)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Tx(S.kundliReport, Dm.t.s18, color = Color(0xFFFFE9B0), bold = true, maxLines = 1)
                    Tx(S.kundliReportSub, Dm.t.s14, color = Color(0xFFFFD98A), maxLines = 1)
                }
                DmIcon(Ic.Fwd, tint = Color.White, size = 22.dp)
            }
            // Empty card frames in the prototype's grid shape: no names, ratings or prices until real data exists.
            for (r in 0 until 2) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (k in 0 until 2) {
                        val g = if ((r + k) % 2 == 0) listOf(Color(0xFF7A5A1E), Color(0xFF1E140C)) else listOf(Color(0xFF8A4416), Color(0xFF1E100A))
                        Box(
                            Modifier.weight(1f).height(160.dp).softShadow(shape, 4.dp).clip(shape)
                                .background(Brush.verticalGradient(if (c.dark) g.map { it.copy(alpha = .8f) } else g)),
                            contentAlignment = Alignment.Center,
                        ) { DmIcon(Ic.Person, tint = Color(0x88FFFFFF), size = 48.dp) }
                    }
                }
            }
        }
    }
}

/** मंदिर: the top of the prototype's मंदिर दर्शन page; the list is not built yet. */
@Composable
fun MandirScreen(app: AppState) {
    val c = Dm.c
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 14.dp)) {
        Seg(S.mandirSeg, 2, { if (it != 2) app.soon(S.mandirSeg[it]) })
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.padding(horizontal = 8.dp).fillMaxWidth().height(48.dp).clip(RoundedCornerShape(16.dp)).background(c.card)
                .border(1.dp, c.bd, RoundedCornerShape(16.dp)).clickable { app.soon(S.search) }.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DmIcon(Ic.Search, tint = c.hl, size = 22.dp)
            Spacer(Modifier.width(12.dp))
            Tx(S.mandirSearch, Dm.t.s16, color = c.mut, maxLines = 1)
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            S.mandirChips.forEachIndexed { i, chip ->
                val on = i == 0
                Box(
                    Modifier.height(42.dp).clip(RoundedCornerShape(21.dp)).background(if (on) c.hlb else c.card)
                        .border(1.dp, if (on) c.hlb else c.bd, RoundedCornerShape(21.dp)).clickable { if (!on) app.soon(chip) }
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center,
                ) { Tx(chip, Dm.t.s16, color = if (on) c.onHl else c.tx, maxLines = 1) }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            DmIcon(Ic.Pin, tint = c.hl, size = 22.dp)
            Spacer(Modifier.width(10.dp))
            Tx("${S.yourCity}: ${app.city?.nameHi ?: ""}", Dm.t.s16, color = c.tx, maxLines = 1, modifier = Modifier.weight(1f))
            Tx(S.change, Dm.t.s16, color = c.hl, bold = true, modifier = Modifier.clickable { app.push(Route.CityPicker) }.padding(4.dp))
        }
        Spacer(Modifier.height(16.dp))
        SoonNotice(S.mandirSoon, Ic.Mandir)
    }
}

/** स्टेटस: the prototype's story card (सुप्रभात) as a static shell. */
@Composable
fun StatusScreen(app: AppState) {
    val gold = Color(0xFFFFE3A0)
    val shape = RoundedCornerShape(24.dp)
    Box(Modifier.fillMaxSize().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 18.dp)) {
        Box(
            Modifier.fillMaxSize().softShadow(shape, 6.dp).clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xFFF2A21C), Color(0xFFD9761A), Color(0xFFB9580E))))
                .drawBehind {
                    val ctr = Offset(size.width * 0.5f, size.height * 0.42f)
                    for (k in 1..9) drawCircle(Color(0x14FFFFFF), radius = k * 34.dp.toPx(), center = ctr, style = Stroke(1.dp.toPx()))
                },
        ) {
            Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 10.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(7) { i -> Box(Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(2.dp)).background(if (i == 0) Color.White else Color(0x66FFFFFF))) }
            }
            Box(Modifier.padding(start = 20.dp, top = 26.dp).clip(RoundedCornerShape(14.dp)).background(Color(0x66703A00)).padding(horizontal = 12.dp, vertical = 3.dp)) {
                Tx(S.suprabhat, Dm.t.s14, color = Color.White, bold = true)
            }
            Column(Modifier.align(Alignment.Center).offset(y = (-30).dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(84.dp).clip(CircleShape).background(Color(0x33FFFFFF)).border(2.dp, gold, CircleShape), contentAlignment = Alignment.Center) {
                    DmIcon(Ic.Sun, tint = gold, size = 44.dp, stroke = 2.2f)
                }
                Spacer(Modifier.height(18.dp))
                Tx(S.suprabhat, Dm.t.px(34f, 1.2f), color = Color.White, bold = true)
                Tx(S.suprabhatLine, Dm.t.s20, color = Color.White, bold = true)
                Spacer(Modifier.height(10.dp))
                Box(Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0x55000000)).padding(horizontal = 12.dp, vertical = 3.dp)) {
                    Tx(S.comingSoon, Dm.t.s14, color = Color.White)
                }
            }
            Column(Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 40.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for ((ic, label) in listOf(Ic.Plus to S.photo, Ic.Star to S.like, Ic.Share to S.share)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { app.soon(S.statusSoon) }) {
                        Box(Modifier.size(50.dp).clip(CircleShape).background(Color(0x55703A00)).border(1.5.dp, Color(0x99FFFFFF), CircleShape),
                            contentAlignment = Alignment.Center) { DmIcon(ic, tint = Color.White, size = 24.dp) }
                        Tx(label, Dm.t.s14, color = Color.White, bold = true)
                    }
                }
            }
            Row(
                Modifier.align(Alignment.BottomStart).padding(start = 18.dp, bottom = 22.dp).clip(RoundedCornerShape(30.dp))
                    .background(Color(0x66703A00)).clickable { app.soon(S.statusSoon) }.padding(start = 6.dp, end = 18.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(46.dp).clip(CircleShape).background(Color(0x55FFFFFF)).border(2.dp, gold, CircleShape), contentAlignment = Alignment.Center) {
                    DmIcon(Ic.Person, tint = Color.White, size = 24.dp)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Tx(S.wishFrom, Dm.t.s12, color = gold)
                    Tx(S.addName, Dm.t.s16, color = Color.White, bold = true)
                }
            }
        }
    }
}
