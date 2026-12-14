package com.devmandir.app.ui.area.panchang

import com.devmandir.app.panchang.atSunrise
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.S
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.components.DmCard
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.theme.Dm
import java.time.LocalDate

/**
 * मेरी तिथि (prototype v-mytithi + renderMT / mtAdd). Saved days live in prefs "panchang_mt"; the
 * "आगामी" date of a Hindu-tithi day is looked up in the panchang data (next date whose sunrise tithi and
 * masa match), of an English date the next calendar date.
 */
class MtItem(
    val name: String, val kind: String, val hindu: Boolean,
    val krishna: Boolean, val tithi: Int, val masa: Int,       // tithi 1..15 (15 = पूर्णिमा / अमावस्या), masa 0..11
    val date: LocalDate?, val gc: Boolean, val rem: String,
) {
    fun enc() = listOf(name, kind, if (hindu) "1" else "0", if (krishna) "1" else "0", "$tithi", "$masa", date?.toString() ?: "",
        if (gc) "1" else "0", rem).joinToString("\u001F")

    fun tithiText(): String =
        if (hindu) "${if (krishna && tithi == 15) S_AMA else P.tithis15[tithi - 1]}, ${P.pakshas[if (krishna) 1 else 0]}, ${P.masas[masa]}"
        else date?.let { "${it.dayOfMonth} ${S.monthsHi[it.monthValue - 1]}" } ?: ""

    fun copy(gc: Boolean) = MtItem(name, kind, hindu, krishna, tithi, masa, date, gc, rem)

    companion object {
        fun dec(s: String): MtItem? = try {
            val p = s.split("\u001F")
            MtItem(p[0], p[1], p[2] == "1", p[3] == "1", p[4].toInt(), p[5].toInt(), p[6].takeIf { it.isNotEmpty() }?.let(LocalDate::parse),
                p[7] == "1", p[8])
        } catch (e: Exception) { null }
    }
}

private const val S_AMA = "अमावस्या"
private const val KEY_MT = "panchang_mt"
private const val KEY_PUN = "panchang_pun"

/** Prototype sample list (MT), shown until the person changes the list. */
private val MT_SAMPLE = listOf(
    MtItem("पापा का जन्मदिन", "जन्मदिन", true, false, 8, 8, null, false, "1 दिन पहले"),
    MtItem("विवाह वर्षगाँठ", "विवाह वर्षगाँठ", true, false, 5, 8, null, true, "1 दिन पहले"),
    MtItem("माँ की पुण्य-तिथि", "पुण्यतिथि", true, true, 14, 11, null, false, "1 दिन पहले"),
)

private fun loadMt(app: AppState): List<MtItem> {
    val raw = app.prefs.get(KEY_MT) ?: return MT_SAMPLE
    if (raw.isEmpty()) return emptyList()
    return raw.split("\u001E").mapNotNull { MtItem.dec(it) }
}

private fun saveMt(app: AppState, l: List<MtItem>) = app.prefs.put(KEY_MT, l.joinToString("\u001E") { it.enc() })

/** Next date (from today) of the item, from the panchang data for a Hindu tithi. */
fun nextOccurrence(app: AppState, m: MtItem): LocalDate? {
    val today = app.today()
    if (!m.hindu) {
        val d = m.date ?: return null
        var x = try { d.withYear(today.year) } catch (e: Exception) { d }
        if (x < today) x = x.plusYears(1)
        return x
    }
    val want = if (m.krishna) 15 + m.tithi else m.tithi
    val masaName = P.masas[m.masa]
    val range = try { app.repo.range(app.cityId) } catch (e: Exception) { return null }
    var d = if (today < range.start) range.start else today
    var n = 0
    while (n < 400 && d <= range.endInclusive) {
        val day = try { app.repo.day(app.cityId, d, null) } catch (e: Exception) { return null }
        val masa = if (app.amanta) day.masaAmantaHi else day.masaPurnimantaHi
        if (day.atSunrise(day.tithis).index == want && masa == masaName && !day.adhika) return d
        d = d.plusDays(1); n++
    }
    return null
}

private fun gcalYearly(m: MtItem, d: LocalDate) = gcalUrl(m.name, d, P.addedFrom, yearly = true)

private fun kindIcon(k: String) = when (k) {
    "विशेष दिन" -> Ic.Star
    "पुण्यतिथि" -> Ic.Flower
    else -> Ic.Mytithi
}

@Composable
fun MyTithiPage(app: AppState) {
    val c = Dm.c
    var items by remember { mutableStateOf(loadMt(app)) }
    var pun by remember { mutableStateOf(app.prefs.get(KEY_PUN) == "1") }
    fun set(l: List<MtItem>) { items = l; saveMt(app, l) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Dm.s.page).padding(bottom = 24.dp)) {
        Tx(P.mtIntro, Dm.t.s16, color = c.tx, modifier = Modifier.padding(top = 12.dp, bottom = 12.dp))
        DmCard(Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Tx(P.punTitle, Dm.t.s16, color = c.tx, bold = true)
                    Tx(P.punSub, Dm.t.s14, color = c.mut)
                }
                PSwitch(pun, {
                    pun = !pun; app.prefs.put(KEY_PUN, if (pun) "1" else "0")
                    app.toast(if (pun) P.punOn else P.punOff)
                }, "mytithi_pun")
            }
        }
        H2Bar(P.myDays)
        val rows = items.withIndex().filter { pun || it.value.kind != "पुण्यतिथि" }
        if (rows.isEmpty()) Tx(P.noDays, Dm.t.s14, color = c.mut, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
        rows.forEach { (i, m) ->
            val next = remember(m.enc(), app.cityId, app.amanta, app.reload) { nextOccurrence(app, m) }
            MtCard(app, m, i, next,
                onGc = {
                    set(items.mapIndexed { j, x -> if (j == i) x.copy(gc = true) else x })
                    app.toast(P.gcalOpening)
                    app.platform.openUrl(gcalYearly(m, next ?: app.today()))
                },
                onWish = { app.toast(P.wishToast) },
                onDel = {
                    confirm(app, "mytithi_del", P.delTitle, P.delText(m.name), P.keep, P.remove) {
                        set(items.filterIndexed { j, _ -> j != i })
                    }
                })
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(6.dp))
        BigButton(P.addNew, "mytithi_add", Ic.Plus) {
            openAddSheet(app, pun) { m, next ->
                set(listOf(m) + items)
                app.toast(P.saved(m.rem))
                if (m.gc) app.platform.openUrl(gcalYearly(m, next ?: app.today()))
            }
        }
        DmCard(Modifier.fillMaxWidth().padding(top = 14.dp), padding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
            Tx("Google Calendar", Dm.t.s18, color = c.hd, bold = true, modifier = Modifier.padding(bottom = 6.dp))
            Tx(P.gcalCardText, Dm.t.s16, color = c.tx)
        }
    }
}

@Composable
private fun MtCard(app: AppState, m: MtItem, i: Int, next: LocalDate?, onGc: () -> Unit, onWish: () -> Unit, onDel: () -> Unit) {
    val c = Dm.c
    DmCard(Modifier.fillMaxWidth().tag("mytithi_item_$i"), padding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier.size(44.dp).clip(androidx.compose.foundation.shape.CircleShape).background(c.soft),
                contentAlignment = Alignment.Center,
            ) { DmIcon(kindIcon(m.kind), tint = c.hl, size = 24.dp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Tx(m.name, Dm.t.s16, color = c.tx, bold = true)
                Tx("${m.kind} · ${m.tithiText()}", Dm.t.s14, color = c.tx)
                Tx(if (next != null) P.upcoming(S.dateLong(next)) else P.upcomingSoon, Dm.t.s16, color = c.hl, bold = true)
            }
        }
        Spacer(Modifier.height(10.dp))
        Flow(gap = 10.dp) {
            SmallAction(if (m.gc) P.gcalAdded else P.gcalAdd, Ic.Cal, "mytithi_gc_$i", fill = if (m.gc) c.peach else c.card, onClick = onGc)
            if (m.kind != "पुण्यतिथि") SmallAction(P.wish, Ic.Share, "mytithi_wish_$i", onClick = onWish)
            SmallAction(P.remove, Ic.Trash, "mytithi_del_$i", color = c.bad, onClick = onDel)
        }
    }
}

/** Form state of the add sheet, kept outside the sheet so a choice / date sheet can come back to it. */
private class AddForm(today: LocalDate) {
    var kind by mutableStateOf(0)
    var name by mutableStateOf("")
    var hindu by mutableStateOf(true)
    var krishna by mutableStateOf(0)
    var tithi by mutableStateOf(0)
    var masa by mutableStateOf(7)
    var date by mutableStateOf(today)
    var rem by mutableStateOf(1)
    var gc by mutableStateOf(false)
}

/** "नया अवसर जोड़ें" sheet (prototype mtAdd). */
fun openAddSheet(app: AppState, pun: Boolean, onSave: (MtItem, LocalDate?) -> Unit) {
    val f = AddForm(app.today())
    lateinit var sheet: Sheet
    sheet = Sheet.Custom("mytithi_addsheet", P.addNew) { a -> AddBody(a, f, pun, { a.sheet = sheet }, onSave) }
    app.sheet = sheet
}

@Composable
private fun AddBody(app: AppState, f: AddForm, pun: Boolean, back: () -> Unit, onSave: (MtItem, LocalDate?) -> Unit) {
    val kinds = P.kinds.filter { pun || it != "पुण्यतिथि" }
    Column(Modifier.fillMaxWidth()) {
        FieldLabel(P.occasion)
        Flow { kinds.forEachIndexed { i, k -> Chip(k, i == f.kind, { f.kind = i }, "mytithi_kind_$i") } }
        FieldLabel(P.name)
        PInput(f.name, { f.name = it }, "mytithi_name", P.namePh)
        FieldLabel(P.countHow)
        Flow {
            Chip(P.hinduTithi, f.hindu, { f.hindu = true }, "mytithi_hindu")
            Chip(P.engDate, !f.hindu, { f.hindu = false }, "mytithi_eng")
        }
        if (f.hindu) {
            FieldLabel(P.paksha)
            PSelect(app, P.paksha, P.pakshas, f.krishna, { f.krishna = it; back() }, "mytithi_paksha")
            FieldLabel(S.tithi)
            PSelect(app, S.tithi, P.tithis15, f.tithi, { f.tithi = it; back() }, "mytithi_tithi")
            FieldLabel(P.masa)
            PSelect(app, P.masa, P.masas, f.masa, { f.masa = it; back() }, "mytithi_masa")
        } else {
            FieldLabel(P.dateWord)
            PField(S.dateLong(f.date), "mytithi_date", { openDatePicker(app, f.date, f.date) { f.date = it; back() } }, icon = Ic.Cal)
        }
        FieldLabel(P.remindWhen)
        Flow { P.remindOpts.forEachIndexed { i, r -> Chip(r, i == f.rem, { f.rem = i }, "mytithi_rem_$i") } }
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Tx(P.gcalAlso, Dm.t.s16, color = Dm.c.tx, bold = true)
                Tx(P.gcalAlsoSub, Dm.t.s14, color = Dm.c.mut)
            }
            PSwitch(f.gc, { f.gc = !f.gc }, "mytithi_gcsw")
        }
        Spacer(Modifier.height(16.dp))
        BigButton(P.save, "mytithi_save") {
            val k = kinds[f.kind.coerceIn(0, kinds.size - 1)]
            val m = MtItem(f.name.trim().ifEmpty { k }, k, f.hindu, f.krishna == 1, f.tithi + 1, f.masa,
                if (f.hindu) null else f.date, f.gc, P.remindOpts[f.rem])
            val next = nextOccurrence(app, m)
            app.sheet = null
            onSave(m, next)
        }
    }
}
