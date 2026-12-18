package com.devmandir.app.ui.area.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.rich
import com.devmandir.app.ui.components.tap
import com.devmandir.app.ui.theme.Dm

/** Box of a centred dialog (prototype .dlg .box / #aiDlg .bx). */
@Composable
fun DlgBox(radius: Dp = 24.dp, content: @Composable ColumnScope.() -> Unit) {
    val c = Dm.c
    val shape = RoundedCornerShape(radius)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(c.card).border(1.dp, c.bd, shape)
            .heightIn(max = 640.dp).verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 14.dp),
        content = content,
    )
}

// ---------------- notifications (prototype openNotif) ----------------

private class Nt(val icon: Ic, val title: String, val sub: String, val on: Boolean, val art: String? = null)

private val NT = listOf(
    Nt(Ic.Fest, "त्यौहार", "दीपावली, होली, कृष्ण जन्माष्टमी, गणेश चतुर्थी…", true, "menu/n_tyohar.webp"),
    Nt(Ic.Flag, "व्रत", "एकादशी, संकष्ट चतुर्थी, प्रदोष, अमावस्या, पूर्णिमा", false, "menu/n_vrat.webp"),
    Nt(Ic.Mytithi, "मेरी तिथि", "", true, "menu/n_mytithi.webp"),
    Nt(Ic.Sun, "संक्रांति", "मकर संक्रांति, मेष संक्रांति…", false, "menu/n_sankranti.webp"),
    Nt(Ic.Muhurt, "पंचक", "", false, "menu/n_panchak.webp"),
    Nt(Ic.Flag, "गंड मूल", "", false, "menu/n_gandmool.webp"),
)

/** "मुझे इनकी सूचना दें…" dialog: six switches (saved), रद्द करें / ठीक है. */
fun openNotif(app: AppState) {
    app.drawerOpen = false
    app.sheet = Sheet.Custom("dlg_notif") { a -> NotifBody(a) }
}

@Composable
private fun NotifBody(app: AppState) {
    val c = Dm.c
    val saved = NT.mapIndexed { i, n -> app.prefs.get("home_notif_$i")?.let { it == "1" } ?: n.on }
    var st by remember { mutableStateOf(saved) }
    DlgBox {
        Tx(H.notifTitle, Dm.t.s20, color = c.hl, bold = true)
        Tx(H.notifLine, Dm.t.s16, color = c.tx, modifier = Modifier.padding(top = 8.dp))
        Tx(H.notifWarn, Dm.t.s12, color = c.bad, modifier = Modifier.padding(top = 8.dp))
        NT.forEachIndexed { i, n ->
            Row(
                Modifier.padding(top = 8.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (c.dark) Color(0xFF301D0F) else c.soft)
                    .border(1.dp, if (c.dark) Color(0xFF624424) else Color(0xFFEFE2C6), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val pic = n.art?.let { com.devmandir.app.ui.components.img(it) }
                if (pic != null) androidx.compose.foundation.Image(pic, null, Modifier.size(28.dp)) else DmIcon(n.icon, tint = c.hl, size = 24.dp)
                Spacer(Modifier.width(if (pic != null) 10.dp else 14.dp))
                Column(Modifier.weight(1f)) {
                    Tx(n.title, Dm.t.s18, color = c.hl, weight = FontWeight.Medium, maxLines = 1)
                    if (n.sub.isNotEmpty()) Tx(n.sub, Dm.t.s14, color = c.mut)
                }
                Spacer(Modifier.width(8.dp))
                DmSwitch(st[i], "notif_sw_$i") { st = st.toMutableList().also { it[i] = !it[i] } }
            }
        }
        Row(Modifier.padding(top = 14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DlgButton(H.cancel, "notif_cancel", Modifier.weight(1f), fill = c.soft, outline = c.bd, fg = c.tx, height = 46.dp) {
                app.sheet = null
            }
            DlgButton(H.ok, "notif_ok", Modifier.weight(1f), height = 46.dp) {
                st.forEachIndexed { i, v -> app.prefs.put("home_notif_$i", if (v) "1" else "0") }
                app.sheet = null
            }
        }
    }
}

// ---------------- exit (prototype exitDlg) ----------------

/**
 * "ऐप से बाहर जाएँ?" dialog. Shown by AppState.back() when nothing else is open on होम (needs the one-line change
 * described in the home area report); "बाहर जाएँ" closes the app through the platform.
 */
fun showExitDialog(app: AppState) {
    app.sheet = Sheet.Custom("dlg_exit") { a -> ExitBody(a) }
}

@Composable
private fun ExitBody(app: AppState) {
    val c = Dm.c
    val shape = RoundedCornerShape(30.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(c.card).border(1.dp, c.bd, shape)
            .padding(start = 24.dp, end = 24.dp, top = 30.dp, bottom = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(76.dp).clip(CircleShape).background(c.soft).border(2.dp, Color(0xFFE3C77A), CircleShape),
            contentAlignment = Alignment.Center,
        ) { DmIcon(Ic.Mandir, tint = c.hl, size = 38.dp) }
        Spacer(Modifier.height(14.dp))
        Tx(H.exitTitle, Dm.t.px(26f, 1.3f), color = c.hl, bold = true, align = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Tx(rich(H.exitLine1 to null, H.appName to SpanStyle(fontWeight = FontWeight.Bold), H.exitLine2 to null),
            Dm.t.px(19f, 1.5f), color = c.tx, align = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
        DlgButton(H.stay, "exit_stay", Modifier.fillMaxWidth(), height = 56.dp) { app.sheet = null }
        Spacer(Modifier.height(10.dp))
        DlgButton(H.leave, "exit_go", Modifier.fillMaxWidth(), fill = Color.Transparent, outline = c.bd, fg = c.mut, height = 56.dp) {
            app.sheet = null
            app.platform.exit()
        }
    }
}

// ---------------- account dialogs (prototype #aiDlg) ----------------

/** Two-button question (prototype .q + .two). */
fun confirmDlg(app: AppState, key: String, q: String, noText: String, yesText: String, onYes: () -> Unit) {
    app.sheet = Sheet.Custom("dlg_$key") { a ->
        val c = Dm.c
        DlgBox(22.dp) {
            Tx(q, Dm.t.s20, color = c.tx, weight = FontWeight.SemiBold, align = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DlgButton(noText, "${key}_no", Modifier.weight(1f), filled = false, outline = c.hl) { a.sheet = null }
                DlgButton(yesText, "${key}_yes", Modifier.weight(1f)) { a.sheet = null; onYes() }
            }
        }
    }
}

/** "खाता हटाएँ?": enabled only after typing DELETE. */
fun deleteDlg(app: AppState) {
    app.sheet = Sheet.Custom("dlg_delacc") { a ->
        val c = Dm.c
        var txt by remember { mutableStateOf("") }
        DlgBox(22.dp) {
            Tx(H.delTitle, Dm.t.s20, color = Color(0xFFC62828), bold = true)
            Column(
                Modifier.padding(top = 12.dp, bottom = 18.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(c.soft).padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Tx(H.delLine, Dm.t.s16, color = c.mut, align = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Tx(H.delLine2, Dm.t.s16, color = c.mut, align = TextAlign.Center)
            }
            Box(
                Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(12.dp)).border(1.5.dp, c.bd, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) { HField(txt, { txt = it }, "DELETE", "delacc_input") }
            Spacer(Modifier.height(14.dp))
            val ok = txt.trim().uppercase() == "DELETE"
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DlgButton(H.cancel, "delacc_no", Modifier.weight(1f), filled = false, outline = c.hl) { a.sheet = null }
                DlgButton(H.delBtn, "delacc_yes", Modifier.weight(1f), fill = Color(0xFFC62828), fg = Color.White, enabled = ok) {
                    a.sheet = null; a.toast(H.delToast)
                }
            }
        }
    }
}

/** "भुगतान की पुष्टि" for a recharge of [amount] (credit [credit]). */
fun payDlg(app: AppState, amount: Long, credit: Long, onPay: () -> Unit) {
    app.sheet = Sheet.Custom("dlg_pay") { a ->
        val c = Dm.c
        DlgBox(22.dp) {
            Tx(H.payTitle, Dm.t.s20, color = c.hl, bold = true)
            Tx(H.payLine(rs(amount), if (credit > amount) rs(credit) else null), Dm.t.s14, color = c.mut,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
            DlgButton(H.payRazor, "pay_go", Modifier.fillMaxWidth(), height = 52.dp) { a.sheet = null; onPay() }
            Tx(H.cancel, Dm.t.s18.copy(textDecoration = TextDecoration.Underline), color = c.tx, weight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp, bottom = 4.dp).testTag("pay_cancel")
                    .tap { a.sheet = null })
        }
    }
}
