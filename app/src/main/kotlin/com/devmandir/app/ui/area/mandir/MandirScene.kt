package com.devmandir.app.ui.area.mandir

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.components.Murti
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.components.img
import com.devmandir.app.ui.theme.Dm

/**
 * The virtual mandir's scene: Ami's temple background (17 Dec, मंदिर-पृष्ठभूमि1.webp, 1080 x 1920, assets/ui/mandir/bg.webp)
 * with the chosen murti standing on its red velvet pedestal. The background keeps its shape on every screen (no stretching):
 * it is scaled to cover the stage and centred, so on a wider stage a little of the curtain top and the floor is cut, on a
 * taller one a little of the pillars. The murti is placed in the background's own pixels, so it always stands on the pedestal.
 */
class SceneGeo(val w: Dp, val h: Dp) {
    /** Background scale (dp per background pixel) and where its top-left corner sits on the stage. */
    val s: Float = maxOf(w.value / 1080f, h.value / 1920f)
    val ox: Float = (w.value - 1080f * s) / 2f
    val oy: Float = ((h.value - 1920f * s) / 2f).coerceAtMost(0f)
    /** A background pixel position or length in dp on the stage. */
    fun x(px: Float): Dp = (ox + px * s).dp
    fun y(px: Float): Dp = (oy + px * s).dp
    fun len(px: Float): Dp = (px * s).dp

    companion object {
        /** Pedestal top, where the feet stand (background pixels, measured on Ami's picture). */
        const val FEET_Y = 1405f
        /** Murti box height in background pixels (630 x 900 picture, its figure ends 25 px above the bottom). */
        const val MURTI_H = 1040f
        const val MURTI_W = MURTI_H * 0.7f
        /** Tap areas over the two bells painted in Ami's background (background pixels): chain and bell. */
        const val BELL_L_X = 35f
        const val BELL_R_X = 942f
        const val BELL_Y = 40f
        const val BELL_W = 105f
        const val BELL_H = 280f
    }
}

/** Ami's background and the murti for [deity] (a साहित्य deity key such as "दुर्गा"); just the background when there is no murti. */
@Composable
fun MandirScene(deity: String, geo: SceneGeo, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize()) {
        img("mandir/bg.webp")?.let {
            // unbounded: the picture is larger than the stage on one side and must not be squeezed into it
            Image(it, null, Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).offset(geo.x(0f), geo.y(0f))
                .size(geo.len(1080f), geo.len(1920f)), contentScale = ContentScale.FillBounds)
        }
        val m = Murti.of(deity)?.let { img(it) } ?: return@Box
        val bottom = SceneGeo.FEET_Y + SceneGeo.MURTI_H * 25f / 900f
        val top = bottom - SceneGeo.MURTI_H
        val left = 540f - SceneGeo.MURTI_W / 2f
        Image(m, deity, Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).offset(geo.x(left), geo.y(top)).size(geo.len(SceneGeo.MURTI_W), geo.len(SceneGeo.MURTI_H))
            .testTag("darshan_murti"), contentScale = ContentScale.Fit)
    }
}

/** One of the stage's round buttons (आरती, फूल, शंख, पंचांग, भजन): its picture from the old stage and the label under it. */
@Composable
fun StageMedallion(pic: String, label: String, size: Dp, tag: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.size(size * 1.32f, size * 1.42f).clickable(onClick = onClick).testTag(tag)) {
        img("mandir/btn_$pic.webp")?.let {
            Image(it, label, Modifier.align(Alignment.TopCenter).size(size), contentScale = ContentScale.Fit)
        }
        Tx(label, Dm.t.px(size.value * 0.24f, 1.1f, 1f).copy(fontWeight = FontWeight.Bold,
            shadow = Shadow(Color(0xCC000000), Offset(0f, 2f), 6f)), color = Color.White, align = TextAlign.Center, maxLines = 1,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 0.dp))
    }
}

/** The nine murtis of the virtual mandir, in chip order: साहित्य deity key, name with honorific, mantra, aarti. */
object MandirDeities {
    class D(val id: String, val key: String, val name: String, val mantra: String, val aarti: String)
    val ALL = listOf(
        D("ganesh", "गणेश", "गणेश जी", "॥ ॐ गं गणपतये नमः ॥", "जय गणेश जय गणेश जय गणेश देवा"),
        D("shiv", "शिव", "शिव जी", "॥ ॐ नमः शिवाय ॥", "ॐ जय शिव ओंकारा, स्वामी जय शिव ओंकारा"),
        D("hanuman", "हनुमान", "हनुमान जी", "॥ ॐ हं हनुमते नमः ॥", "आरती कीजै हनुमान लला की"),
        D("lakshmi", "लक्ष्मी", "लक्ष्मी माँ", "॥ ॐ श्रीं महालक्ष्म्यै नमः ॥", "ॐ जय लक्ष्मी माता, मैया जय लक्ष्मी माता"),
        D("durga", "दुर्गा", "दुर्गा माँ", "॥ ॐ दुं दुर्गायै नमः ॥", "जय अम्बे गौरी, मैया जय श्यामा गौरी"),
        D("ram", "राम", "राम जी", "॥ श्री राम जय राम जय जय राम ॥", "श्री रामचन्द्र कृपालु भजु मन"),
        D("krishna", "कृष्ण", "कृष्ण जी", "॥ ॐ नमो भगवते वासुदेवाय ॥", "आरती कुंजबिहारी की"),
        D("vishnu", "विष्णु", "विष्णु जी", "॥ ॐ नमो नारायणाय ॥", "ॐ जय जगदीश हरे"),
        D("shani", "शनि", "शनि देव", "॥ ॐ शं शनैश्चराय नमः ॥", "जय जय श्री शनिदेव भक्तन हितकारी"),
        D("sai", "साईं", "साईं बाबा", "॥ ॐ साईं राम ॥", "आरती साईं बाबा, सौख्यदातार जीवा"),
    )
    /** The day's deity (Mon शिव, Tue हनुमान, Wed गणेश, Thu विष्णु, Fri लक्ष्मी, Sat शनि); गणेश on Sunday. */
    fun ofDay(dow: java.time.DayOfWeek): D = when (dow) {
        java.time.DayOfWeek.MONDAY -> ALL[1]; java.time.DayOfWeek.TUESDAY -> ALL[2]; java.time.DayOfWeek.WEDNESDAY -> ALL[0]
        java.time.DayOfWeek.THURSDAY -> ALL[7]; java.time.DayOfWeek.FRIDAY -> ALL[3]; java.time.DayOfWeek.SATURDAY -> ALL[8]
        else -> ALL[0]
    }
}

/** Temple sounds on / off, drawn like the stage's ज्योति button and set in the right-hand column (Ami, 17 Dec 20:26). */
@Composable
fun SoundMedallion(on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    BoxWithConstraints(modifier.clickable(onClick = onClick).testTag("darshan_sound")) {
        val w = maxWidth
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.width * 0.5f
            val r = size.width * 0.37f
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFBB36A), Color(0xFFE9733F), Color(0xFFC9402F)), Offset(cx, cy - r * 0.3f), r * 1.2f), r, Offset(cx, cy))
            drawCircle(Color(0xFFF6C35C), r, Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(r * 0.06f))
            drawCircle(Color(0x33FFFFFF), r * 0.78f, Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(r * 0.025f))
        }
        com.devmandir.app.ui.components.DmIcon(if (on) com.devmandir.app.ui.components.Ic.Speaker else com.devmandir.app.ui.components.Ic.Mute,
            Modifier.align(Alignment.TopCenter).padding(top = w * 0.5f - w * 0.19f), tint = Color.White, size = w * 0.38f, stroke = 2.4f)
        Tx("आवाज़", Dm.t.px(w.value * 0.2f, 1.1f, 1f).copy(fontWeight = FontWeight.Bold,
            shadow = Shadow(Color(0xCC000000), Offset(0f, 2f), 6f)), color = Color.White, align = TextAlign.Center,
            maxLines = 1, modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = w * 0.02f))
    }
}
