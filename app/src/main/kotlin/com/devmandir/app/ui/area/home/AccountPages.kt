package com.devmandir.app.ui.area.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.S
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.components.DmCard
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Note
import com.devmandir.app.ui.components.Seg
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ---------------- sample account + wallet (prototype window.ACCT / window.WAL) ----------------

/** Wallet of the prototype: starts at ₹0 every run, recharges add a "नमूना" transaction. */
object HomeWallet {
    class T(val title: String, val amount: Long, val date: String)
    var bal by mutableStateOf(0L)
    val tx = mutableStateListOf<T>()
}

/** Profile fields, saved in prefs (keys home_acct_*). Defaults are the prototype's sample user. */
class Acct(private val app: AppState) {
    private fun g(k: String, d: String = "") = app.prefs.get("home_acct_$k") ?: d
    val name get() = g("name", "अर्जुन")
    val phone get() = g("phone", "+91 98765 43210")
    val email get() = g("email")
    val gender get() = g("g")
    val dob get() = g("dob")
    val tob get() = g("tob")
    val pob get() = g("pob")
    fun initial() = name.firstOrNull()?.toString() ?: "अ"
    fun save(name: String, email: String, gender: String, dob: String, tob: String, pob: String) {
        if (name.isNotBlank()) app.prefs.put("home_acct_name", name.trim())
        app.prefs.put("home_acct_email", email); app.prefs.put("home_acct_g", gender)
        app.prefs.put("home_acct_dob", dob); app.prefs.put("home_acct_tob", tob); app.prefs.put("home_acct_pob", pob)
    }
}

private val maroon = Brush.linearGradient(listOf(Color(0xFF8E2410), Color(0xFF4A0A06)), start = Offset.Zero, end = Offset.Infinite)

/** Page body with the prototype's side padding (12) and bottom room. */
@Composable
fun HPage(tag: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).testTag(tag).padding(start = 12.dp, end = 12.dp, bottom = 28.dp), content = content)
}

// ---------------- प्रोफ़ाइल (acct) ----------------

/** Header of the प्रोफ़ाइल page: as the app header, without the profile button (prototype .app.pfp). */
@Composable
fun AcctHeader(app: AppState, title: String) {
    val c = Dm.c
    val t = Dm.t
    Column(Modifier.fillMaxWidth().background(c.headerBg)) {
        Box(Modifier.fillMaxWidth().height(Dm.s.header - 1.dp)) {
            Tx(title, t.px(17f, 1.1f, 1f + (t.z - 1f) * 0.4f), color = c.headerTitle, bold = true, maxLines = 1,
                align = TextAlign.Center, modifier = Modifier.align(Alignment.Center).padding(horizontal = 100.dp))
            Row(Modifier.fillMaxSize().padding(start = 6.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                HdrBtn(Ic.Back, "hdr_left") { app.pop() }
                Spacer(Modifier.weight(1f))
                HdrBtn(Ic.Search, "hdr_search") { app.open("search") }
                Spacer(Modifier.width(2.dp))
                Box {
                    HdrBtn(Ic.Bell, "hdr_bell") { app.open("notif") }
                    Box(Modifier.align(Alignment.TopEnd).offset(x = (-10).dp, y = 7.dp).size(8.dp).clip(CircleShape)
                        .background(c.headerBg).padding(1.dp).clip(CircleShape).background(Color(0xFFD62F2F)))
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.headerLine))
    }
}

@Composable
private fun HdrBtn(icon: Ic, tag: String, onClick: () -> Unit) {
    Box(Modifier.size(40.dp).clip(CircleShape).testTag(tag).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        DmIcon(icon, tint = Dm.c.headerIcon, size = 28.dp)
    }
}

@Composable
fun AcctPage(app: AppState) {
    val c = Dm.c
    val a = Acct(app)
    Column(Modifier.fillMaxSize()) {
        AcctHeader(app, H.tProfile)
        HPage("acct_scroll") {
            // pr-h: avatar, name, phone, संपादित करें
            val sh = RoundedCornerShape(20.dp)
            Row(
                Modifier.padding(top = 12.dp).fillMaxWidth().softShadow(sh, 3.dp).clip(sh).background(c.card).border(1.dp, c.bd, sh).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Avatar(a.initial(), 68.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Tx(a.name, Dm.t.s20, color = c.tx, bold = true, maxLines = 1)
                    Tx(a.phone, Dm.t.s16, color = c.mut, maxLines = 2)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier.heightIn(min = 40.dp).clip(RoundedCornerShape(26.dp)).border(1.5.dp, c.bd, RoundedCornerShape(26.dp)).background(c.card)
                        .testTag("acct_edit").clickable { app.open("acedit") }.padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) { Tx(H.edit, Dm.t.s14, color = c.tx, bold = true, maxLines = 1) }
            }
            // pr-w: wallet
            val ws = RoundedCornerShape(20.dp)
            Row(
                Modifier.padding(top = 12.dp).fillMaxWidth().softShadow(ws, 3.dp).clip(ws).background(maroon).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(52.dp).clip(CircleShape).background(Color.White.copy(alpha = .1f)).border(1.5.dp, Color.White.copy(alpha = .25f), CircleShape),
                    contentAlignment = Alignment.Center) { HIcon(HIc.wal, tint = Color(0xFFFFC94D), size = 26.dp, stroke = 1.8f) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Tx(H.walletBal, Dm.t.s14, color = Color(0xFFF3D2B8), maxLines = 1)
                    Tx(rs2(HomeWallet.bal), Dm.t.s24.copy(lineHeight = Dm.t.s24.fontSize * 1.2f), color = Color.White, bold = true, maxLines = 1,
                        modifier = Modifier.testTag("acct_balance"))
                }
                Box(
                    Modifier.heightIn(min = 42.dp).clip(RoundedCornerShape(22.dp)).background(c.primary).testTag("acct_add")
                        .clickable { app.open("recharge") }.padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) { Tx(H.addMoney, Dm.t.s16, color = Color.White, bold = true, maxLines = 1) }
            }
            PrS(H.sReward)
            PrC {
                PrRow(HIc.gift, H.refer, H.referVal, "acct_refer", first = true) { app.open("refer") }
            }
            PrS(H.sActivity)
            PrC {
                PrRow(HIc.hist, H.chatHist, "", "acct_chist", first = true) { app.open("chist") }
                PrRow(HIc.doc, H.myReports, "2", "acct_myrep") { app.open("myrep") }
                PrRow(HIc.box, H.myOrders, "", "acct_orders") { app.toast(H.myOrdersToast) }
                PrRow(HIc.wal, H.walletTx, "", "acct_wallet") { app.open("wallet") }
            }
            PrS(H.sAccount)
            PrC {
                PrRow(HIc.ppl, H.updateProfile, "", "acct_update", first = true) { app.open("acedit") }
                PrRow(HIc.spark, H.birthChart, "", "acct_kprof") { app.open("kprof") }
            }
            PrS(H.sPrefs)
            PrC {
                PrRow(HIc.sliders, H.settings, "", "acct_settings", first = true) { app.open("settings") }
                PrLine()
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    PrIcon(HIc.aa)
                    Spacer(Modifier.width(14.dp))
                    Tx(H.textSize, Dm.t.s18, color = c.tx, maxLines = 2, modifier = Modifier.weight(1f))
                    ZoomChips(app.textSize, "acct", wide = false) { app.setTextSizePref(it) }
                }
                PrLine()
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PrIcon(HIc.moon)
                        Spacer(Modifier.width(14.dp))
                        Tx(H.theme, Dm.t.s18, color = c.tx, maxLines = 1)
                    }
                    Spacer(Modifier.height(8.dp))
                    val sel = H.themes.indexOfFirst { it.first == app.theme }.coerceAtLeast(0)
                    Seg(H.themes.map { it.second }, sel, { app.setThemePref(H.themes[it].first) }, Modifier.testTag("acct_theme"))
                }
            }
            PrS(H.sHelp)
            PrC {
                PrRow(HIc.help, H.help, "", "acct_help", first = true) { app.open("help") }
                PrRow(HIc.info, H.about, "", "acct_info") { app.open("info") }
            }
            PrS(H.sManage)
            PrC {
                PrRow(HIc.out, H.logout, "", "acct_logout", first = true) {
                    confirmDlg(app, "logout", H.logoutQ, H.no, H.yes) { app.toast(H.logoutToast) }
                }
                PrRow(HIc.trash, H.delAcc, "", "acct_delete", red = true) { deleteDlg(app) }
            }
            Note(H.acctNote)
        }
    }
}

@Composable
fun Avatar(initial: String, size: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier.size(size).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF8A2410), Color(0xFF4A0A06)))),
        contentAlignment = Alignment.Center,
    ) { Tx(initial, Dm.t.px(size.value * 30f / 68f, 1.2f), color = Color.White, bold = true, maxLines = 1) }
}

@Composable
private fun PrS(text: String) {
    Tx(text, Dm.t.s16, color = Dm.c.mut, weight = FontWeight.SemiBold, maxLines = 1,
        modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 20.dp, bottom = 8.dp))
}

/** White card holding rows (prototype .pr-c). */
@Composable
fun PrC(content: @Composable ColumnScope.() -> Unit) {
    val c = Dm.c
    val sh = RoundedCornerShape(20.dp)
    Column(Modifier.fillMaxWidth().softShadow(sh, 3.dp).clip(sh).background(c.card).border(1.dp, c.bd, sh), content = content)
}

@Composable
private fun PrLine() {
    Box(Modifier.padding(start = 68.dp).fillMaxWidth().height(1.dp).background(Dm.c.bd))
}

@Composable
private fun PrIcon(d: String) {
    val c = Dm.c
    Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(c.soft), contentAlignment = Alignment.Center) {
        HIcon(d, tint = if (c.dark) Color(0xFFEFE4CE) else c.hl, size = 22.dp)
    }
}

/** One row (prototype .pr-r): icon tile, label, optional value, chevron. */
@Composable
private fun PrRow(icon: String, label: String, value: String, tag: String, first: Boolean = false, red: Boolean = false, onClick: () -> Unit) {
    val c = Dm.c
    if (!first) PrLine()
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).testTag(tag).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PrIcon(icon)
        Spacer(Modifier.width(14.dp))
        Tx(label, Dm.t.s18, color = if (red) c.danger else c.tx, maxLines = 1, modifier = Modifier.weight(1f))
        if (value.isNotEmpty()) { Tx(value, Dm.t.s16, color = c.mut, maxLines = 1); Spacer(Modifier.width(10.dp)) }
        DmIcon(Ic.Fwd, tint = c.mut, size = 20.dp)
    }
}

// ---------------- प्रोफ़ाइल बदलें (acedit) ----------------

@Composable
fun EditPage(app: AppState) {
    val c = Dm.c
    val a = remember { Acct(app) }
    var name by remember { mutableStateOf(a.name) }
    var email by remember { mutableStateOf(a.email) }
    var gender by remember { mutableStateOf(a.gender) }
    var dob by remember { mutableStateOf(a.dob) }
    var tob by remember { mutableStateOf(a.tob) }
    var pob by remember { mutableStateOf(a.pob) }
    HPage("acedit_scroll") {
        Box(Modifier.padding(top = 18.dp, bottom = 6.dp).align(Alignment.CenterHorizontally).size(130.dp)) {
            Box(Modifier.fillMaxSize().clip(CircleShape).background(c.soft).testTag("acedit_avatar").clickable { photoSheet(app) },
                contentAlignment = Alignment.Center) { HIcon(HIc.person, tint = c.mut, size = 56.dp) }
            Box(
                Modifier.align(Alignment.BottomEnd).offset(x = (-2).dp, y = (-2).dp).size(44.dp).clip(CircleShape).background(c.bg).padding(3.dp)
                    .clip(CircleShape).background(c.hlb).testTag("acedit_camera").clickable { photoSheet(app) },
                contentAlignment = Alignment.Center,
            ) { HIcon(HIc.camera, tint = Color.White, size = 22.dp) }
        }
        Tx(H.changePhoto, Dm.t.s18, color = c.hl, bold = true, align = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp).testTag("acedit_photo").clickable { photoSheet(app) })
        EdField(H.fName) { HField(name, { name = it }, "", "acedit_name") }
        EdField(H.fEmail) { HField(email, { email = it }, "", "acedit_email") }
        EdField(H.fGender, Modifier.testTag("acedit_gender").clickable { genderSheet(app, gender) { gender = it } }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Tx(gender.ifEmpty { H.choose }, Dm.t.s18, color = c.tx, maxLines = 1, modifier = Modifier.weight(1f))
                DmIcon(Ic.Down, tint = c.mut, size = 20.dp)
            }
        }
        EdField(H.fDob) { HField(dob, { dob = it }, H.dobHint, "acedit_dob") }
        EdField(H.fTob) { HField(tob, { tob = it }, H.tobHint, "acedit_tob") }
        EdField(H.fPob) { HField(pob, { pob = it }, H.pobHint, "acedit_pob") }
        Tx(H.editNote, Dm.t.s12, color = c.mut, modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 10.dp))
        DlgButton(H.save, "acedit_save", Modifier.padding(top = 18.dp).fillMaxWidth(), height = 52.dp) {
            a.save(name, email, gender, dob, tob, pob)
            app.toast(H.saved)
            app.pop()
        }
    }
}

/** Outlined field with its label on the top border (prototype .ed-f). */
@Composable
private fun EdField(label: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = Dm.c
    val sh = RoundedCornerShape(16.dp)
    Box(Modifier.padding(top = 14.dp).fillMaxWidth()) {
        Box(
            Modifier.padding(top = 9.dp).fillMaxWidth().heightIn(min = 54.dp).clip(sh).background(c.card).border(1.5.dp, c.bd, sh)
                .then(modifier).padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart,
        ) { content() }
        Tx(label, Dm.t.s14, color = c.mut, maxLines = 1,
            modifier = Modifier.padding(start = 14.dp).drawBehind { drawRect(c.bg) }.padding(horizontal = 6.dp))
    }
}

private fun photoSheet(app: AppState) {
    app.sheet = Sheet.Custom("acct_photo") { a ->
        val c = Dm.c
        Tx(H.photoTitle, Dm.t.s20, color = c.tx, bold = true, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        PrC {
            PhRow(HIc.camera, H.photoCam, "photo_cam", first = true) { a.sheet = null; a.toast(H.photoToast) }
            PhRow(HIc.image, H.photoGal, "photo_gal") { a.sheet = null; a.toast(H.photoToast) }
        }
    }
}

@Composable
private fun PhRow(icon: String, label: String, tag: String, first: Boolean = false, onClick: () -> Unit) {
    val c = Dm.c
    if (!first) PrLine()
    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).testTag(tag).clickable(onClick = onClick).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        PrIcon(icon)
        Spacer(Modifier.width(14.dp))
        Tx(label, Dm.t.s18, color = c.tx, maxLines = 1)
    }
}

private fun genderSheet(app: AppState, cur: String, onPick: (String) -> Unit) {
    app.sheet = Sheet.Custom("acct_gender", H.fGender) { a ->
        val c = Dm.c
        H.genders.forEachIndexed { i, g ->
            val on = g == cur
            Row(
                Modifier.padding(top = 8.dp).fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(16.dp))
                    .background(if (on) c.pill else c.soft).testTag("gender_$i").clickable { onPick(g); a.sheet = null }.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Tx(g.ifEmpty { H.choose }, Dm.t.s18, color = if (on) c.hl else c.tx, bold = on, maxLines = 1, modifier = Modifier.weight(1f))
                if (on) DmIcon(Ic.Ok, tint = c.hl, size = 20.dp)
            }
        }
    }
}

// ---------------- वॉलेट (wallet) ----------------

@Composable
fun WalletPage(app: AppState) {
    val c = Dm.c
    HPage("wallet_scroll") {
        val sh = RoundedCornerShape(20.dp)
        Column(Modifier.padding(top = 12.dp).fillMaxWidth().softShadow(sh, 4.dp).clip(sh).background(maroon).padding(18.dp)) {
            Tx(H.walletBal, Dm.t.s16, color = Color(0xFFF3D2B8), maxLines = 1)
            Tx(rs2(HomeWallet.bal), Dm.t.px(34f, 1.3f), color = Color.White, bold = true, maxLines = 1,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp).testTag("wallet_balance"))
            Box(
                Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(26.dp)).background(Color.White).testTag("wallet_add")
                    .clickable { app.open("recharge") },
                contentAlignment = Alignment.Center,
            ) { Tx(H.addMoney, Dm.t.s18, color = Color(0xFF6E1A0C), bold = true, maxLines = 1) }
        }
        H2l(H.txHist)
        if (HomeWallet.tx.isEmpty()) {
            Tx(H.noTx, Dm.t.s16, color = c.mut, align = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 36.dp).testTag("wallet_empty"))
        } else PrC {
            HomeWallet.tx.forEachIndexed { i, t ->
                if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp).testTag("wallet_tx_$i"), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF1B7F45)), contentAlignment = Alignment.Center) {
                        DmIcon(Ic.Plus, tint = Color.White, size = 22.dp, stroke = 2f)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Tx(t.title, Dm.t.s16, color = c.tx, bold = true, maxLines = 1)
                        Tx(t.date, Dm.t.s14, color = c.mut, maxLines = 1)
                    }
                    Tx("+" + rs(t.amount), Dm.t.s18, color = c.good, bold = true, maxLines = 1)
                }
            }
        }
    }
}

/** Heading with a gold bar at its left (prototype .h2l). */
@Composable
fun H2l(text: String) {
    val c = Dm.c
    Row(Modifier.padding(start = 2.dp, end = 2.dp, top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(24.dp).background(Color(0xFFC9A227)))
        Spacer(Modifier.width(10.dp))
        Tx(text, Dm.t.s18.copy(lineHeight = Dm.t.s18.fontSize * 1.2f), color = c.hd, bold = true, maxLines = 1)
    }
}

// ---------------- रिचार्ज पैक चुनें (recharge) ----------------

/** Prototype PK: pay, credit. */
private val PK = listOf(50L to 75L, 100L to 200L, 199L to 300L, 300L to 315L, 500L to 550L, 1000L to 1090L, 2000L to 2220L,
    3000L to 3360L, 5000L to 5700L, 10000L to 11600L, 20000L to 23600L)

private fun packBadge(p: Pair<Long, Long>): String {
    val ex = p.second - p.first
    if (ex <= 0) return ""
    return if (p.first <= 199) H.get(rs(p.second)) else H.extra(Math.round(ex.toDouble() / p.first * 100).toInt())
}

/** Starts the prototype's payment: confirm dialog, "भुगतान हो रहा है…", then the credit and the wallet page. */
private fun startPay(app: AppState, amount: Long, launch: (suspend () -> Unit) -> Unit) {
    val credit = PK.firstOrNull { it.first == amount }?.second ?: amount
    payDlg(app, amount, credit) {
        app.toast(H.paying)
        launch {
            delay(900)
            HomeWallet.bal += credit
            val d = app.today()
            HomeWallet.tx.add(0, HomeWallet.T(H.txRecharge, credit, "${d.dayOfMonth} ${S.monthsShort[d.monthValue - 1]} ${d.year} · ${H.sample}"))
            app.toast(H.paid(rs(credit)))
            if (app.stack.lastOrNull()?.id == "recharge" && app.stack.getOrNull(app.stack.size - 2)?.id == "wallet") app.pop()
            else app.open("wallet")
        }
    }
}

@Composable
fun RechargePage(app: AppState) {
    val c = Dm.c
    val scope = rememberCoroutineScope()
    val go: (Long) -> Unit = { a -> startPay(app, a) { block -> scope.launch { block() } } }
    var amt by remember { mutableStateOf("") }
    HPage("recharge_scroll") {
        Row(Modifier.padding(top = 12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Tx(H.available, Dm.t.s20, color = c.tx, bold = true, maxLines = 1, modifier = Modifier.weight(1f))
            Tx(rs2(HomeWallet.bal), Dm.t.px(32f, 1.3f), color = c.tx, bold = true, maxLines = 1, modifier = Modifier.testTag("recharge_balance"))
        }
        val sh = RoundedCornerShape(18.dp)
        Column(Modifier.padding(top = 10.dp).fillMaxWidth().clip(sh).background(c.card).border(1.5.dp, c.bd, sh).padding(12.dp)) {
            Tx(H.enterAmount, Dm.t.s18, color = c.tx, bold = true, maxLines = 1, modifier = Modifier.padding(bottom = 8.dp))
            val ish = RoundedCornerShape(30.dp)
            Row(Modifier.fillMaxWidth().clip(ish).border(1.5.dp, c.bd, ish).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                HField(amt, { v -> amt = v.filter { it.isDigit() }.take(7) }, H.minHint, "recharge_amount",
                    Modifier.weight(1f).padding(horizontal = 10.dp), number = true)
                Box(
                    Modifier.height(48.dp).clip(RoundedCornerShape(26.dp)).background(c.hlb).testTag("recharge_go")
                        .clickable {
                            val v = amt.toLongOrNull() ?: 0L
                            if (v < 50) app.toast(H.minToast) else go(v)
                        }.padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center,
                ) { Tx(H.proceed, Dm.t.s18, color = c.onHl, bold = true, maxLines = 1) }
            }
        }
        Spacer(Modifier.height(20.dp))
        PK.chunked(3).forEach { rowPk ->
            Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowPk.forEach { p ->
                    Box(Modifier.weight(1f)) {
                        val ps = RoundedCornerShape(22.dp)
                        Box(
                            Modifier.padding(top = 0.dp).fillMaxWidth().clip(ps).background(c.card).border(1.5.dp, c.bd, ps)
                                .testTag("recharge_pk_${p.first}").clickable { go(p.first) }.padding(top = 28.dp, bottom = 18.dp, start = 4.dp, end = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) { Tx(rs(p.first), Dm.t.s20.copy(lineHeight = Dm.t.s20.fontSize * 1.25f), color = c.tx, bold = true, maxLines = 1, align = TextAlign.Center) }
                        val b = packBadge(p)
                        if (b.isNotEmpty()) Box(
                            Modifier.padding(horizontal = 8.dp).offset(y = (-12).dp).fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(c.hlb)
                                .padding(vertical = 2.dp),
                            contentAlignment = Alignment.Center,
                        ) { Tx(b, Dm.t.px(12.5f, 1.35f), color = c.onHl, bold = true, maxLines = 1, align = TextAlign.Center) }
                    }
                }
                repeat(3 - rowPk.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        Note(H.rcNote, Modifier.padding(top = 0.dp))
    }
}

// ---------------- रेफ़र करें और कमाएँ (refer) ----------------

/** Card of the refer / help pages (prototype .card.cp-card). */
@Composable
private fun CpCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    DmCard(Modifier.padding(top = 14.dp).fillMaxWidth(), padding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
        Tx(title, Dm.t.s18, color = Dm.c.hl, bold = true, modifier = Modifier.padding(bottom = 4.dp))
        content()
    }
}

@Composable
private fun WaButton(text: String, tag: String, onClick: () -> Unit) {
    val sh = RoundedCornerShape(26.dp)
    Row(
        Modifier.padding(top = 12.dp).fillMaxWidth().height(52.dp).softShadow(sh, 3.dp).clip(sh).background(Color(0xFF128C7E))
            .testTag(tag).clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
    ) {
        HIcon(HIc.wa, tint = Color.White, size = 24.dp, stroke = 1.8f)
        Spacer(Modifier.width(10.dp))
        Tx(text, Dm.t.s18, color = Color.White, bold = true, maxLines = 1)
    }
}

@Composable
fun ReferPage(app: AppState) {
    val c = Dm.c
    HPage("refer_scroll") {
        CpCard(H.rfTitle) {
            Tx(H.rfLine, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.6f), color = c.tx)
            Row(
                Modifier.padding(top = 10.dp).fillMaxWidth().drawBehind {
                    drawRoundRect(c.hl, cornerRadius = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx()),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx(),
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 5.dp.toPx()))))
                }.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Tx(H.code, Dm.t.px(21f, 1.3f).copy(letterSpacing = androidx.compose.ui.unit.TextUnit(1.5f, androidx.compose.ui.unit.TextUnitType.Sp)),
                    color = c.hl, bold = true, maxLines = 1, modifier = Modifier.weight(1f).testTag("refer_code"))
                Tx(H.yourCode, Dm.t.s14, color = c.mut, maxLines = 1)
            }
            WaButton(H.waShare, "refer_share") {
                if (!app.platform.openUrl("https://wa.me/?text=" + urlEnc(H.rfMsg))) app.platform.share(H.rfMsg)
            }
            DlgButton(H.copyCode, "refer_copy", Modifier.padding(top = 12.dp).fillMaxWidth(), fill = c.soft, fg = c.tx, height = 52.dp) {
                app.platform.copy(H.code); app.toast(H.copied)
            }
        }
        CpCard(H.earnings) {
            Row(Modifier.padding(top = 10.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("0" to H.friends, "₹0" to H.bonus).forEach { (v, l) ->
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(c.soft).padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Tx(v, Dm.t.s24, color = c.hl, bold = true, maxLines = 1)
                        Tx(l, Dm.t.s14, color = c.mut, maxLines = 1)
                    }
                }
            }
        }
        CpCard(H.how) {
            H.howSteps.forEachIndexed { i, s ->
                Tx("${i + 1}. $s", Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.8f), color = c.tx, modifier = Modifier.padding(start = 6.dp))
            }
        }
        Note(H.rfNote)
    }
}

private fun urlEnc(s: String): String {
    val sb = StringBuilder()
    for (b in s.toByteArray(Charsets.UTF_8)) {
        val ch = b.toInt() and 0xFF
        if (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code || ch in '0'.code..'9'.code || ch == '-'.code || ch == '_'.code || ch == '.'.code) sb.append(ch.toChar())
        else sb.append('%').append("0123456789ABCDEF"[ch shr 4]).append("0123456789ABCDEF"[ch and 15])
    }
    return sb.toString()
}

// ---------------- सहायता और समर्थन (help) ----------------

@Composable
fun HelpPage(app: AppState) {
    val c = Dm.c
    var open by remember { mutableStateOf(setOf<Int>()) }
    HPage("help_scroll") {
        CpCard(H.talk) {
            Tx(H.talkLine, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.6f), color = c.tx)
            WaButton(H.waChat, "help_wa") { app.toast(H.helpToast) }
            Tx(H.talkNote, Dm.t.s14, color = c.mut, modifier = Modifier.padding(top = 10.dp))
        }
        CpCard(H.faq) {
            H.faqs.forEachIndexed { i, (q, ans) ->
                if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(c.bd))
                val on = i in open
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("help_q$i").clickable { open = if (on) open - i else open + i },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Tx(q, Dm.t.s16, color = c.tx, bold = true, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(10.dp))
                    DmIcon(if (on) Ic.Down else Ic.Fwd, tint = c.tx, size = 20.dp)
                }
                if (on) Tx(ans, Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.6f), color = c.mut, modifier = Modifier.padding(bottom = 12.dp))
            }
        }
    }
}
