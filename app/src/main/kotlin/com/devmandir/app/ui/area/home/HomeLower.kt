package com.devmandir.app.ui.area.home

import com.devmandir.app.ui.components.img
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.panchang.DayPanchang
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.PTab
import com.devmandir.app.ui.S
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.FitTx
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.rich
import com.devmandir.app.ui.theme.Dm
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

/** Hours since 1970 in local time (for the prototype's hourly banner rotation). */
fun hourIndex(today: LocalDate, nowMin: Int): Long = today.toEpochDay() * 24 + nowMin / 60

/** Weekday row of H.wd for a date (index 0 = रविवार). */
fun wdOf(d: LocalDate): H.Wd = H.wd[d.dayOfWeek.value % 7]

/** Everything below "आगामी पर्व" on the home page: four sections, the mantra card and the note. */
@Composable
fun HomeLower(app: AppState, d: DayPanchang?, nowMin: Int, hour: Long) {
    val c = Dm.c
    val today = app.today()
    val w = wdOf(today)
    Spacer(Modifier.height(10.dp))

    // ---- आज का विशेष ----
    SecCard(H.special, bannerNo(1, hour), tag = "home_sec_special") {
        Tx("${w.vara}, ${S.dateLong(today)}", Dm.t.s18, color = c.tx, maxLines = 1, modifier = Modifier.padding(top = 6.dp, bottom = 4.dp))
        NrRow(Ic.Lamp, H.whatToDo, w.todo, "home_sp_todo", image = "ico_sp_todo.webp") { app.open("deva") }
        NrRow(Ic.Star, H.shubhMantra, w.mantra, "home_sp_mantra", image = "ico_sp_mantra.webp") { app.open("deva") }
        NrRow(Ic.Moon, H.todayRashi, H.todayRashiSub, "home_sp_rashi", image = "ico_sp_rashi.webp") { app.open("rashi") }
        NrRow(Ic.Muhurt, H.todayMuhurat, H.todayMuhuratSub, "home_sp_muhurat", image = "ico_sp_muhurat.webp") { app.openPanchang(today, PTab.CHOGHADIYA) }
        if (d != null) RahuRow(app, d, nowMin)
        Spacer(Modifier.height(10.dp))
    }
    Spacer(Modifier.height(10.dp))

    // ---- आज के आराध्य ----
    SecCard(H.aradhya, bannerNo(2, hour), tag = "home_sec_aradhya") {
        Row(Modifier.padding(top = 8.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            DevaPics.forTitle(w.deity)?.let { img(it) }?.let { pic ->
                Image(pic, contentDescription = w.deity, contentScale = ContentScale.Crop,
                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)).testTag("home_ar_pic"))
                Spacer(Modifier.width(12.dp))
            }
            Tx("${w.vara} · ${H.dayOf(w.deity)}", Dm.t.s18, color = c.tx, maxLines = 1)
        }
        NrRow(Ic.Sun, H.pujaOf(w.deity), H.pujaSub(w.color, w.bhog), "home_ar_puja") { app.open("deva") }
        NrRow(Ic.Lamp, H.startWith(w.aarti), H.listenRead, "home_ar_aarti") { app.open("lit", w.aarti) }
        Spacer(Modifier.height(10.dp))
    }
    Spacer(Modifier.height(10.dp))

    // ---- भक्ति साहित्य ----
    SecCard(H.sahitya, bannerNo(3, hour), tag = "home_sec_sahitya") {
        Tx(H.sahityaSub, Dm.t.s14, color = c.hl, maxLines = 1, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
        CardRow(H.aartis, Ic.Lamp, "home_aarti") { title -> app.open("lit", title) }
        Spacer(Modifier.height(6.dp))
        NrRow(Ic.Book, H.chalisa, H.chalisaSub, "home_sh_chalisa") { app.open("path", H.chalisa) }
        NrRow(Ic.Music, H.bhajan, H.bhajanSub, "home_sh_bhajan") { app.open("sahitya", "भजन") }
        NrRow(Ic.Star, H.mantraStotra, H.mantraStotraSub, "home_sh_mantra") { app.open("sahitya", "मंत्र") }
        NrRow(Ic.Muhurt, H.katha, H.kathaSub, "home_sh_katha") { app.open("sahitya", "कथा") }
        AllLink(H.allSahitya, "home_all_sahitya") { app.open("sahitya") }
        Spacer(Modifier.height(4.dp))
    }
    Spacer(Modifier.height(10.dp))

    // ---- टॉप मंदिर ----
    SecCard(H.temples, bannerNo(4, hour), tag = "home_sec_temples") {
        Tx(H.templesSub, Dm.t.s14, color = c.hl, maxLines = 1, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
        CardRow(H.temples5, Ic.Mandir, "home_temple") { title -> app.open("profile", title) }
        AllLink(H.allTemples, "home_all_temples") { app.open("mandir") }
        Spacer(Modifier.height(4.dp))
    }

    // ---- आज का मंत्र ----
    MantraCard(app, w)
    Tx(H.sampleNote, Dm.t.s12, color = c.mut, align = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp))
}

/** राहु काल row with a live countdown (from the day's data) and "पंचांग देखें". */
@Composable
private fun RahuRow(app: AppState, d: DayPanchang, nowMin: Int) {
    val c = Dm.c
    // Seconds only when the app's clock is the real clock (on the phone); fixed clocks (preview) count whole minutes.
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(app.testMode) { if (!app.testMode) while (true) { delay(1000); tick++ } }
    val lt = LocalTime.now()
    val real = tick >= 0 && kotlin.math.abs(lt.hour * 60 + lt.minute - app.nowMinutes()) <= 1
    val r = d.rahuKaal
    val nowS = if (real) lt.toSecondOfDay() else nowMin * 60
    val (label, left) = when {
        nowS < r.start * 60 -> H.rahuStartsIn to (r.start * 60 - nowS)
        nowS < r.end * 60 -> H.rahuEndsIn to (r.end * 60 - nowS)
        else -> H.rahuOver to -1
    }
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp).fillMaxWidth().heightIn(min = 70.dp).clip(shape)
            .background(if (c.dark) Color(0xFF301D0F) else c.soft).border(1.dp, if (c.dark) Color(0xFF624424) else Color(0xFFEFE2C6), shape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val pic = img("ico_sp_rahu.webp")
        if (pic != null) Image(pic, null, Modifier.size(46.dp), contentScale = ContentScale.Fit)
        else Box(Modifier.size(40.dp).clip(CircleShape).background(c.badBg), contentAlignment = Alignment.Center) {
            DmIcon(Ic.Target, tint = c.bad, size = 22.dp)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Tx(H.rahu, Dm.t.s18, color = c.bad, bold = true, maxLines = 1)
            if (left >= 0) {
                val hms = listOf(left / 3600, left % 3600 / 60, left % 60).joinToString(":") { it.toString().padStart(2, '0') }
                FitTx(rich("$label " to null, hms to SpanStyle(color = c.bad, fontWeight = FontWeight.Bold)), Dm.t.s14, color = c.tx,
                    modifier = Modifier.testTag("home_rahu_left"))
            } else Tx(label, Dm.t.s14, color = c.tx, maxLines = 1)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier.heightIn(min = 40.dp).clip(RoundedCornerShape(20.dp)).background(c.hlb).testTag("home_rahu_panchang")
                .clickable { app.openPanchang(app.today(), PTab.RAHU) }.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) { Tx(H.seePanchang, Dm.t.s16, color = c.onHl, bold = true, maxLines = 1) }
    }
}

/** Horizontally scrolling picture cards (prototype .hs .ic): soft box with an icon, bold title, small line. */
@Composable
private fun CardRow(items: List<Pair<String, String>>, icon: Ic, tagPrefix: String, onClick: (String) -> Unit) {
    val c = Dm.c
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items.forEachIndexed { i, (title, sub) ->
            Column(Modifier.width(130.dp).clip(RoundedCornerShape(16.dp)).testTag("${tagPrefix}_$i").clickable { onClick(title) }) {
                Box(
                    Modifier.fillMaxWidth().height(104.dp).clip(RoundedCornerShape(18.dp))
                        .background(if (c.dark) Color(0xFF301D0F) else c.soft)
                        .border(1.dp, if (c.dark) Color(0xFF624424) else Color(0xFFEFE2C6), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    val pic = DevaPics.forTitle(title)?.let { img(it) }
                    if (pic != null) Image(pic, contentDescription = title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    else DmIcon(icon, tint = c.hl.copy(alpha = .8f), size = 40.dp)
                }
                Spacer(Modifier.height(6.dp))
                FitTx(title, Dm.t.s16, color = c.tx, bold = true)
                Tx(sub, Dm.t.s14, color = c.mut, maxLines = 1)
            }
        }
    }
}

/** "आज का मंत्र" card (prototype .mantra): weekday mantra, भेजें (sample toast) and जाप माला. */
@Composable
private fun MantraCard(app: AppState, w: H.Wd) {
    val shape = RoundedCornerShape(24.dp)
    val gold = Color(0xFFF2A90A)
    Column(
        Modifier.padding(start = 12.dp, end = 12.dp, top = 14.dp).fillMaxWidth().clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF4B160A), Color(0xFF7D2A12), Color(0xFFB7410E))))
            .padding(horizontal = 16.dp, vertical = 18.dp).testTag("home_mantra"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).rotate(45f).background(gold))
            Spacer(Modifier.width(10.dp))
            Tx(H.mantraOfDay, Dm.t.s18, color = gold, bold = true, maxLines = 1)
            Spacer(Modifier.width(10.dp))
            Box(Modifier.size(8.dp).rotate(45f).background(gold))
        }
        Spacer(Modifier.height(12.dp))
        Tx(w.mantra, Dm.t.s24.copy(lineHeight = Dm.t.s24.fontSize * 1.4f), color = Color(0xFFFFF1D6), bold = true, align = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Tx(H.mantraLine(w.deity, w.vara), Dm.t.s14, color = Color(0xFFFFF1D6), align = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier.widthIn(min = 120.dp).height(40.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF1B7F45))
                    .testTag("home_mantra_send").clickable { app.toast(H.waSample) }.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
            ) {
                DmIcon(Ic.Share, tint = Color.White, size = 18.dp)
                Spacer(Modifier.width(6.dp))
                Tx(H.send, Dm.t.s16, color = Color.White, bold = true, maxLines = 1)
            }
            Box(
                Modifier.widthIn(min = 120.dp).height(40.dp).clip(RoundedCornerShape(10.dp)).border(1.5.dp, gold, RoundedCornerShape(10.dp))
                    .testTag("home_mantra_jaap").clickable { app.open("jaap", "5") }.padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) { Tx(H.jaapMala, Dm.t.s16, color = gold, bold = true, maxLines = 1) }
        }
    }
}
