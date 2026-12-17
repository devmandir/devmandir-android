package com.devmandir.app.ui.area.mandir

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.Tab
import com.devmandir.app.ui.components.DmIcon
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.softShadow
import com.devmandir.app.ui.theme.Dm
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/* ------------------------------------------------------------------------------------------------
 * स्टेटस tab (prototype flow62 "रील्स"): 7 greeting cards, vertical paging, 8 s auto-advance with
 * progress bars, शुभेच्छु name pill (name sheet), फ़ोटो / पसंद / शेयर.
 * ---------------------------------------------------------------------------------------------- */

object StT {
    const val wishFrom = "शुभेच्छु"
    const val addName = "अपना नाम जोड़ें"
    const val photo = "फ़ोटो"
    const val like = "पसंद"
    const val share = "शेयर"
    const val sheetTitle = "शुभकामना में आपका नाम"
    const val nameHint = "अपना नाम लिखें"
    const val save = "सेव करें"
    const val rmName = "नाम हटाएँ"
    const val rmPhoto = "फ़ोटो हटाएँ"
    const val saved = "नाम सेव हुआ"
    const val nameGone = "नाम हटा दिया"
    const val photoGone = "फ़ोटो हटा दी"
    const val liked = "पसंद में जोड़ा"
    const val unliked = "पसंद हटाई"
    const val photoAdded = "फ़ोटो जुड़ गई"
    const val photoNone = "फ़ोन पर फ़ोटो चुनने की सुविधा नहीं मिली"
    const val changePhoto = "दूसरी फ़ोटो चुनें"
    const val photoTitle = "शुभकामना में आपकी फ़ोटो"
    const val app = "देव मंदिर"
}

/** One story card: title, line, icon, two gradient colours, tag (prototype RLS). */
class Story(val t: String, val p: String, val ic: Ic, val c0: Color, val c1: Color, val tag: String, val bg: String? = null)

val STORIES = listOf(
    Story("सुप्रभात", "आपका दिन मंगलमय हो", Ic.Sun, Color(0xFFF59E0B), Color(0xFFB45309), "सुप्रभात", "status/suprabhat.webp"),
    Story("जय श्री गणेश", "हर कार्य निर्विघ्न संपन्न हो", Ic.Star, Color(0xFFE8590C), Color(0xFF9A2E0A), "बुधवार विशेष", "status/ganesh.webp"),
    Story("आज का श्लोक", "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन॥", Ic.Book, Color(0xFF0F766E), Color(0xFF0B3F3A), "गीता 2.47", "status/shlok.webp"),
    Story("आज का मंत्र", "ॐ घृणि सूर्याय नमः", Ic.Sun, Color(0xFFB91C1C), Color(0xFF6B0F1A), "रविवार", "status/mantra.webp"),
    Story("कार्तिक पूर्णिमा की शुभकामनाएँ", "दीप जलाएँ, पुण्य कमाएँ", Ic.Lamp, Color(0xFF7C3AED), Color(0xFF3B1B7A), "त्यौहार", "status/tyohar.webp"),
    Story("शुभ संध्या", "दीप जलाकर करें दिन का समापन", Ic.Lamp, Color(0xFF1D4ED8), Color(0xFF10265F), "संध्या", "status/sandhya.webp"),
    Story("शुभ रात्रि", "प्रभु की कृपा बनी रहे", Ic.Moon, Color(0xFF1E293B), Color(0xFF0B1220), "रात्रि", "status/ratri.webp"),
)

/** Status tab state kept while the app runs (name in prefs). */
class StatusState(app: AppState) {
    var idx by mutableStateOf(0)
    var name by mutableStateOf(app.prefs.get("mandir_st_name") ?: "")
    var photo by mutableStateOf(runCatching { app.platform.savedPhoto() }.getOrNull())
    val liked = HashSet<Int>()
    var likeRev by mutableStateOf(0)
    /** Bumped to restart the 8 s timer (after a sheet closes, a tap ...). */
    var arm by mutableStateOf(0)
}

private val stStates = java.util.WeakHashMap<AppState, StatusState>()
val AppState.st: StatusState get() = synchronized(stStates) { stStates.getOrPut(this) { StatusState(this) } }

private val gold = Color(0xFFFFE9A8)
private val shadowTx = Shadow(Color(0x73000000), Offset(0f, 2f), 10f)

@Composable
fun StatusScreen(app: AppState) {
    val s = app.st
    val n = STORIES.size
    val scope = rememberCoroutineScope()
    var hPx by remember { mutableStateOf(1f) }
    val drag = remember { Animatable(0f) }
    var dragging by remember { mutableStateOf(false) }
    var open by remember { mutableStateOf(false) }   // name pill expanded
    val fill = remember { Animatable(0f) }

    fun goTo(i: Int) {
        scope.launch {
            val target = i.coerceIn(0, n - 1)
            val from = (target - s.idx) * hPx + drag.value
            s.idx = target
            drag.snapTo(from)
            drag.animateTo(0f, tween(320))
            s.arm++
        }
    }

    // 8 s auto-advance + progress of the current bar (paused while dragging, a sheet is open or the pill is open).
    val paused = app.testMode || dragging || app.sheet != null || open || app.tab != Tab.Status || app.stack.isNotEmpty()
    LaunchedEffect(s.idx, s.arm, paused) {
        if (paused) { fill.stop(); return@LaunchedEffect }
        fill.snapTo(0f)
        fill.animateTo(1f, tween(8000, easing = LinearEasing))
        val next = (s.idx + 1) % n
        if (next == 0) { s.idx = 0; drag.snapTo(0f); s.arm++ } else goTo(next)
    }
    LaunchedEffect(open) { if (open && !app.testMode) { delay(3500); open = false } }

    Box(Modifier.fillMaxSize().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 18.dp)) {
        val shape = RoundedCornerShape(24.dp)
        Box(
            Modifier.fillMaxSize().testTag("status_reel").softShadow(shape, 8.dp).clip(shape).clipToBounds()
                .onSizeChanged { hPx = it.height.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { dragging = true },
                        onDragEnd = {
                            dragging = false
                            val d = drag.value
                            val lim = hPx * 0.18f
                            when {
                                d < -lim && s.idx < n - 1 -> goTo(s.idx + 1)
                                d > lim && s.idx > 0 -> goTo(s.idx - 1)
                                else -> scope.launch { drag.animateTo(0f, tween(220)) }
                            }
                        },
                        onDragCancel = { dragging = false; scope.launch { drag.animateTo(0f, tween(220)) } },
                        onVerticalDrag = { ch, dy ->
                            ch.consume()
                            scope.launch {
                                var v = drag.value + dy
                                if ((s.idx == 0 && v > 0) || (s.idx == n - 1 && v < 0)) v = drag.value + dy * 0.3f
                                drag.snapTo(v)
                            }
                        },
                    )
                },
        ) {
            for (k in (s.idx - 1).coerceAtLeast(0)..(s.idx + 1).coerceAtMost(n - 1)) {
                val y = ((k - s.idx) * hPx + drag.value).roundToInt()
                Box(Modifier.fillMaxSize().offset { IntOffset(0, y) }) { StoryCard(app, k, open, { open = it }) }
            }
            // progress bars (.rbar)
            Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 10.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (i in 0 until n) {
                    Box(Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(2.dp)).background(Color(0x59FFFFFF))) {
                        val w = when { i < s.idx -> 1f; i == s.idx -> fill.value; else -> 0f }
                        if (w > 0f) Box(Modifier.fillMaxHeight().fillMaxWidth(w).background(Color.White))
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryCard(app: AppState, i: Int, open: Boolean, setOpen: (Boolean) -> Unit) {
    val s = app.st
    val r = STORIES[i]
    // Ami's 7 status backgrounds (17 Dec, Status-WebP.zip, 1080 x 1920): the art fills the card, the words sit in its open middle.
    val art = r.bg?.let { com.devmandir.app.ui.components.img(it) }
    BoxWithConstraints(
        Modifier.fillMaxSize()
            .drawBehind {
                if (art != null) {
                    // centre-crop the picture to the card
                    val sc = maxOf(size.width / art.width, size.height / art.height)
                    val w = (art.width * sc).toInt(); val h = (art.height * sc).toInt()
                    drawImage(art, dstOffset = androidx.compose.ui.unit.IntOffset(((size.width - w) / 2).toInt(), ((size.height - h) / 2).toInt()),
                        dstSize = androidx.compose.ui.unit.IntSize(w, h))
                    // a soft shade behind the words so they read on light skies and water
                    val c = Offset(size.width * .5f, size.height * .56f)
                    drawCircle(Brush.radialGradient(listOf(Color(0x59000000), Color(0x00000000)), c, size.width * .75f), size.width * .75f, c)
                    return@drawBehind
                }
                // linear-gradient(165deg, c0, c1)
                drawRect(Brush.linearGradient(listOf(r.c0, r.c1), Offset(size.width * .37f, 0f), Offset(size.width * .63f, size.height)))
                // .rs::before: soft light at 50% 30% and thin rings every 34px around 50% 38%
                val c1 = Offset(size.width * .5f, size.height * .30f)
                drawCircle(Brush.radialGradient(listOf(Color(0x38FFFFFF), Color(0x00FFFFFF)), c1, size.maxDimension * .55f), size.maxDimension, c1)
                val c2 = Offset(size.width * .5f, size.height * .38f)
                val step = 34.dp.toPx()
                var rr = step
                while (rr < size.maxDimension) { drawCircle(Color(0x12FFFFFF), rr, c2, style = Stroke(1.dp.toPx())); rr += step }
            },
    ) {
        // tag (.rt)
        Box(Modifier.padding(start = 18.dp, top = 26.dp).clip(RoundedCornerShape(14.dp)).background(Color(0x47000000))
            .padding(horizontal = 12.dp, vertical = 3.dp)) {
            Tx(r.tag, Dm.t.s14, color = Color.White)
        }
        Column(
            Modifier.fillMaxSize().testTag("status_card_$i").padding(start = 26.dp, end = 70.dp,
                top = if (art != null) maxHeight * .34f else 60.dp, bottom = if (art != null) maxHeight * .24f else 110.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            if (art == null) Box(Modifier.size(84.dp).clip(CircleShape).background(Color(0x2EFFFFFF)).border(2.dp, Color(0xCCFFECAA), CircleShape),
                contentAlignment = Alignment.Center) { DmIcon(r.ic, tint = gold, size = 44.dp, stroke = 2f) }
            if (art == null) Spacer(Modifier.height(18.dp))
            Tx(r.t, Dm.t.px(34f, 1.3f).copy(shadow = shadowTx), color = Color.White, weight = FontWeight.ExtraBold, align = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Tx(r.p, Dm.t.s20.copy(lineHeight = Dm.t.s20.fontSize * 1.6f, shadow = shadowTx), color = Color.White, weight = FontWeight.SemiBold, align = TextAlign.Center)
        }
        // name pill (.rsig)
        val has = s.name.isNotEmpty()
        val showText = !has || open
        Row(
            Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 22.dp).testTag("status_name_$i")
                .clip(RoundedCornerShape(30.dp)).background(if (showText) Color(0x4D000000) else Color.Transparent)
                .clickable {
                    when {
                        !has -> nameSheet(app)
                        open -> { setOpen(false); nameSheet(app) }
                        else -> setOpen(true)
                    }
                }
                .padding(start = if (showText) 6.dp else 0.dp, end = if (showText) 16.dp else 0.dp, top = if (showText) 6.dp else 0.dp, bottom = if (showText) 6.dp else 0.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val ph = s.photo
            Box(Modifier.size(if (ph != null) 58.dp else 46.dp).clip(CircleShape).background(Color(0x40FFFFFF)).border(2.dp, gold, CircleShape), contentAlignment = Alignment.Center) {
                if (ph != null) androidx.compose.foundation.Image(ph, null, Modifier.fillMaxSize().testTag("status_photo_img"), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                else if (has) Tx(s.name.take(1), Dm.t.s20, color = Color.White, bold = true) else DmIcon(Ic.Person, tint = Color.White, size = 24.dp)
            }
            if (showText) {
                Spacer(Modifier.width(10.dp))
                Column {
                    Tx(StT.wishFrom, Dm.t.s12, color = gold)
                    Tx(if (has) s.name else StT.addName, Dm.t.s16, color = Color.White, bold = true, maxLines = 1)
                }
            }
        }
        // actions (.ract)
        Column(Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 24.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            val likeOn = s.likeRev >= 0 && i in s.liked
            RAct(StT.photo, Ic.Plus, s.photo != null, "status_photo_$i") { if (s.photo == null) pickStatusPhoto(app) else photoSheet(app) }
            RAct(StT.like, Ic.Star, likeOn, "status_like_$i") {
                if (i in s.liked) s.liked.remove(i) else s.liked.add(i)
                s.likeRev++
                app.toast(if (i in s.liked) StT.liked else StT.unliked)
            }
            RAct(StT.share, Ic.Share, false, "status_share_$i") {
                val tx = r.t + " — " + r.p + (if (s.name.isNotEmpty()) "\n— " + s.name else "") + "\n" + StT.app
                app.platform.share(tx)
            }
        }
    }
}

@Composable
private fun RAct(label: String, icon: Ic, on: Boolean, tag: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.testTag(tag).clickable(onClick = onClick)) {
        Box(Modifier.size(50.dp).clip(CircleShape).background(if (on) gold else Color(0x52000000)).border(1.5.dp, Color(0xB3FFECAA), CircleShape),
            contentAlignment = Alignment.Center) { DmIcon(icon, tint = if (on) Color(0xFF8A2E00) else Color.White, size = 24.dp) }
        Spacer(Modifier.height(3.dp))
        Tx(label, Dm.t.s12.copy(shadow = Shadow(Color(0x99000000), Offset(0f, 1f), 4f)), color = Color.White)
    }
}

/** Opens the phone's photo picker and keeps the picked photo for the cards. */
fun pickStatusPhoto(app: AppState) {
    app.platform.pickPhoto { bmp ->
        val s = app.st
        if (bmp != null) { s.photo = bmp; app.toast(StT.photoAdded) }
        s.arm++
    }
}

/** When a photo is set: choose another, or remove it. */
fun photoSheet(app: AppState) {
    app.sheet = Sheet.Custom("status_photo", StT.photoTitle) { a ->
        val s = a.st
        val c = Dm.c
        val shape = RoundedCornerShape(14.dp)
        Column(Modifier.fillMaxWidth()) {
            MFab(StT.changePhoto, "status_photo_change", Modifier.fillMaxWidth(), height = 50.dp) { a.sheet = null; pickStatusPhoto(a) }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().testTag("status_photo_remove").clip(shape).background(c.soft).border(1.dp, c.bd, shape)
                .clickable { s.photo = null; a.platform.clearPhoto(); a.sheet = null; a.toast(StT.photoGone); s.arm++ }
                .padding(12.dp), contentAlignment = Alignment.Center) {
                Tx(StT.rmPhoto, Dm.t.s16, color = c.bad, bold = true)
            }
        }
    }
}

/** Name sheet (prototype #nmSheet): input, सेव करें, नाम हटाएँ (when a name is saved). */
fun nameSheet(app: AppState) {
    app.sheet = Sheet.Custom("status_name", StT.sheetTitle) { a ->
        val s = a.st
        val c = Dm.c
        var v by remember { mutableStateOf(s.name) }
        Column(Modifier.fillMaxWidth()) {
            val shape = RoundedCornerShape(14.dp)
            Box(Modifier.fillMaxWidth().height(52.dp).clip(shape).background(c.card).border(1.5.dp, c.bd, shape).padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart) {
                MField(v, { if (it.length <= 30) v = it }, StT.nameHint, "status_name_input", Modifier.fillMaxWidth(), style = Dm.t.s18)
            }
            Spacer(Modifier.height(12.dp))
            MFab(StT.save, "status_name_save", Modifier.fillMaxWidth(), height = 50.dp) {
                s.name = v.trim(); a.prefs.put("mandir_st_name", s.name.ifEmpty { null }); a.sheet = null; a.toast(StT.saved); s.arm++
            }
            if (s.name.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().testTag("status_name_remove").clip(shape).background(c.soft).border(1.dp, c.bd, shape)
                    .clickable { s.name = ""; a.prefs.put("mandir_st_name", null); a.sheet = null; a.toast(StT.nameGone); s.arm++ }
                    .padding(12.dp), contentAlignment = Alignment.Center) {
                    Tx(StT.rmName, Dm.t.s16, color = c.bad, bold = true)
                }
            }
        }
    }
}
