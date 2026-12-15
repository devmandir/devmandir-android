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
import com.devmandir.app.ui.LocResult
import androidx.compose.ui.platform.testTag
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
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.area.tools.DmSwitch
import com.devmandir.app.ui.area.tools.SetRow
import com.devmandir.app.ui.area.tools.TS
import com.devmandir.app.ui.area.tools.ToolNote

/**
 * Settings (prototype #v-settings: .set rows in one card). स्थान, मेरा राज्य, माह प्रणाली, ऐप भाषा (Hindi only for
 * now: English says it comes later), समय प्रारूप (saved as "tools_time_format"), थीम, अक्षर का आकार, सूचनाएँ
 * (the prototype's dialog with six switches, saved as "tools_notif_<n>") and the data version.
 */
@Composable
fun SettingsScreen(app: AppState) {
    val states = rememberLoad(app, "states") { app.repo.states() }.get()
    val stateName = states?.firstOrNull { it.code == app.stateCode }?.nameHi ?: S.chooseState
    val info = rememberLoad(app, "info") { app.repo.dataInfo() }.get()
    var h12 by remember { mutableStateOf(TimeStyle.h12) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 24.dp)) {
        DmCard(Modifier.fillMaxWidth(), radius = 20.dp) {
            // Ami, 15 Dec: "स्थान" and "मेरा राज्य" looked like the same setting twice. One row now: the city,
            // whose state follows it (the monthly calendar's state chip can still pick another state).
            SetRow(Ic.Pin, S.place, app.city?.let { "${it.nameHi}, $stateName" } ?: S.chooseCity, chevron = true, tag = "set_place") { app.push(Route.CityPicker) }
            SetRow(Ic.Cal, S.masaSystem, S.masaSystemSub)
            SegBox { Seg(listOf(S.purnimantaShort, S.amantaShort), if (app.amanta) 1 else 0, { app.setAmantaPref(it == 1) }, Modifier.testTag("set_masa")) }
            SetRow(Ic.Globe, S.language, S.languageSub)
            SegBox { Seg(listOf(S.hindi, S.english), 0, { if (it == 1) app.toast(TS.langSoon) }, Modifier.testTag("set_lang")) }
            SetRow(Ic.Time, S.timeFormat, S.timeFormatSub)
            SegBox {
                Seg(listOf(S.h12, S.h24), if (h12) 0 else 1, {
                    h12 = it == 0
                    app.prefs.put("tools_time_format", if (h12) "12" else "24")
                    TimeStyle.h12 = h12
                }, Modifier.testTag("set_time"))
            }
            SetRow(Ic.Bell, S.notifications, S.notifSub, chevron = true, tag = "set_notif") { openNotifSheet(app) }
            SetRow(Ic.Sun, S.theme, S.themeSub)
            val themes = listOf("system", "light", "dark")
            SegBox { Seg(listOf(S.themeSystem, S.themeLight, S.themeDark), themes.indexOf(app.theme).coerceAtLeast(0), { app.setThemePref(themes[it]) }, Modifier.testTag("set_theme")) }
            SetRow(Ic.Edit, S.textSize, S.textSizeSub)
            SegBox { Seg(S.textSizes, app.textSize, { app.setTextSizePref(it) }, Modifier.testTag("set_text")) }
            SetRow(Ic.Info, S.dataVersion, info?.let { S.dataLine(it.generated, it.formatVersion, it.companionVersion) } ?: S.dash, border = false)
        }
    }
}

/** "मुझे इनकी सूचना दें…" (prototype openNotif dialog): six switches, warning, रद्द करें / ठीक है. */
fun openNotifSheet(app: AppState) {
    app.sheet = Sheet.Custom("notif") { a ->
        val c = Dm.c
        var on by remember { mutableStateOf(TS.notifRows.indices.map { i -> (a.prefs.get("tools_notif_$i") ?: TS.notifRows[i][3]) == "1" }) }
        Column(Modifier.fillMaxWidth()) {
            Tx(TS.notifTitle, Dm.t.s20, color = c.hl, bold = true)
            Tx(TS.notifLine, Dm.t.s16, color = c.tx, modifier = Modifier.padding(top = 8.dp))
            Tx(TS.notifWarn, Dm.t.s12, color = c.bad, modifier = Modifier.padding(top = 8.dp))
            TS.notifRows.forEachIndexed { i, r ->
                Row(
                    Modifier.padding(top = 8.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.soft)
                        .clickable { on = on.toMutableList().also { it[i] = !it[i] } }.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DmIcon(when (r[0]) { "fest" -> Ic.Fest; "flag" -> Ic.Flag; "mytithi" -> Ic.Mytithi; "sun" -> Ic.Sun; else -> Ic.Muhurt }, tint = c.hl)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Tx(r[1], Dm.t.s18, color = c.hl, maxLines = 1)
                        if (r[2].isNotEmpty()) Tx(r[2], Dm.t.s14, color = c.mut)
                    }
                    Spacer(Modifier.width(10.dp))
                    DmSwitch(on[i], "notif_sw_$i") { on = on.toMutableList().also { it[i] = !it[i] } }
                }
            }
            Row(Modifier.padding(top = 14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val shape = RoundedCornerShape(14.dp)
                Box(
                    Modifier.weight(1f).height(46.dp).clip(shape).background(c.soft).border(1.dp, c.bd, shape).testTag("notif_cancel")
                        .clickable { a.sheet = null },
                    contentAlignment = Alignment.Center,
                ) { Tx(TS.cancel, Dm.t.s16, color = c.tx, bold = true, maxLines = 1) }
                Box(
                    Modifier.weight(1f).height(46.dp).clip(shape).background(c.hlb).testTag("notif_ok")
                        .clickable {
                            on.forEachIndexed { i, v -> a.prefs.put("tools_notif_$i", if (v) "1" else "0") }
                            a.sheet = null
                        },
                    contentAlignment = Alignment.Center,
                ) { Tx(TS.ok, Dm.t.s16, color = c.onHl, bold = true, maxLines = 1) }
            }
        }
    }
}

@Composable
private fun SegBox(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 10.dp)) { content() }
}

/** City list with search and "use my location". */
@Composable
fun CityPickerScreen(app: AppState) {
    val c = Dm.c
    var q by remember { mutableStateOf("") }
    val cities = rememberLoad(app, "cities") { app.repo.cities().sortedBy { it.nameHi } }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(12.dp, 12.dp, 12.dp, 0.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SearchField(q, { q = it }, S.searchCity, "city_search")
            PillButton(if (app.locating) S.locating else S.useLocation, { if (!app.locating) app.locate(openPickerOnFail = false) },
                Modifier.fillMaxWidth().testTag("loc_use"), icon = Ic.Pin, filled = false)
            if (app.locationFailed) {
                val err = app.locationError
                Tx(when (err) {
                    LocResult.Denied -> S.locDenied
                    LocResult.DeniedForever -> S.locDeniedForever
                    LocResult.ServicesOff -> S.locServicesOff
                    LocResult.NoFix -> S.locNoFix
                    else -> S.locationFailed
                }, Dm.t.s14, color = c.danger, modifier = Modifier.testTag("loc_error"))
                when (err) {
                    LocResult.DeniedForever -> PillButton(S.openAppSettings, { app.platform.openAppSettings() }, Modifier.fillMaxWidth().testTag("loc_app_settings"))
                    LocResult.ServicesOff -> PillButton(S.openLocationSettings, { app.platform.openLocationSettings() }, Modifier.fillMaxWidth().testTag("loc_settings"))
                    else -> Unit
                }
            }
        }
        val list = cities.get()
        if (list == null) {
            Box(Modifier.padding(12.dp)) { ErrorCard(onRetry = { app.reload++ }) }
        } else {
            val t = q.trim()
            val shown = list.filter { t.isEmpty() || it.nameHi.contains(t) || it.placeHi.contains(t) || it.id.contains(t, ignoreCase = true) }
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp, 10.dp, 12.dp, 24.dp)) {
                items(shown, key = { it.id }) { city ->
                    PickRow(city.nameHi, city.placeHi, city.id == app.cityId, "city_${city.id}") { app.setCity(city); app.pop() }
                }
                if (shown.isEmpty()) item { ToolNote(TS.noCity) }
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
                PickRow(s.nameHi, s.zoneHi, s.code == app.stateCode, "state_${s.code}") { app.setState(s.code); app.pop() }
            }
        }
    }
}

@Composable
private fun PickRow(title: String, sub: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    val c = Dm.c
    Row(
        Modifier.fillMaxWidth().height(62.dp).clip(RoundedCornerShape(14.dp))
            .background(if (selected) c.pill else Color.Transparent).testTag(tag).clickable(onClick = onClick).padding(horizontal = 12.dp),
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
private fun SearchField(value: String, onChange: (String) -> Unit, hint: String, tag: String) {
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
            BasicTextField(value, onChange, Modifier.fillMaxWidth().testTag(tag), singleLine = true,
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

