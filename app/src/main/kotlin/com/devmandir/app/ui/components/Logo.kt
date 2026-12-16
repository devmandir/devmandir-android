package com.devmandir.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.theme.Dm
import kotlin.math.sin

private val CREAM = Color(0xFFFFF1D6)
private val GOLD = Color(0xFFF2B33D)

private class LogoPaths(val disc: Path, val ring: Path, val parts: Map<String, Pair<LogoPart, Path>>)

private val logoPaths: LogoPaths by lazy {
    fun p(d: String, eo: Boolean = false) = PathParser().parsePathString(d).toPath().also { if (eo) it.fillType = PathFillType.EvenOdd }
    LogoPaths(p(LogoShapes.DISC), p(LogoShapes.RING), LogoShapes.parts.associate { it.name to (it to p(it.d, it.evenOdd)) })
}

private fun ease(x: Float): Float { val t = x.coerceIn(0f, 1f); return t * t * (3f - 2f * t) }
private fun span(p: Float, a: Float, b: Float) = ease((p - a) / (b - a))

/**
 * The Dev Mandir logo: one temple on a lotus inside a saffron disc. [progress] 0..1 raises it
 * (lotus opens, temple rises, kalash and flag appear, the diya lights); [time] in seconds moves the
 * flag and the flame. With the defaults it is the still logo.
 */
@Composable
fun DmLogo(size: Dp, modifier: Modifier = Modifier, progress: Float = 1f, time: Float = 0f, dark: Boolean = false) {
    Canvas(modifier.size(size)) { drawLogo(progress, time, dark) }
}

private fun DrawScope.drawLogo(p: Float, time: Float, dark: Boolean) {
    val k = size.minDimension / 108f
    val lp = logoPaths
    withTransform({ scale(k, k, Offset.Zero) }) {
        // glow behind the disc once the diya is lit
        val lit = span(p, 0.78f, 1f)
        if (lit > 0f) drawCircle(Brush.radialGradient(listOf(GOLD.copy(alpha = 0.35f * lit), Color.Transparent), Offset(54f, 54f), 54f), 54f, Offset(54f, 54f))
        val stops = if (dark) listOf(Color(0xFFB8431A), Color(0xFF9C2F0E), Color(0xFF7A2108)) else listOf(Color(0xFFE2611E), Color(0xFFC53F0C), Color(0xFF9A2A04))
        drawPath(lp.disc, Brush.radialGradient(listOf(stops[0], stops[1], stops[2]), Offset(54f, 48f), 40f))
        drawPath(lp.ring, GOLD.copy(alpha = 0.75f), style = Stroke(0.7f))
        fun part(n: String) = lp.parts.getValue(n)
        fun fill(n: String, a: Float = 1f) { val (d, path) = part(n); if (a > 0f) drawPath(path, (if (d.gold) GOLD else CREAM).copy(alpha = a)) }
        // the whole temple at icon scale (as on the splash and launcher art)
        val s = 0.80f
        withTransform({ translate(54f - s * LogoShapes.CX, 54f - s * LogoShapes.CY); scale(s, s, Offset.Zero) }) {
            // lotus opens from its centre
            val lo = span(p, 0f, 0.3f)
            if (lo > 0f) withTransform({ scale(0.4f + 0.6f * lo, lo, Offset(54f, 84f)) }) { fill("lotus_out", lo); fill("lotus_in", lo) }
            // temple rises: revealed from the plinth upwards
            val rise = span(p, 0.15f, 0.7f)
            if (rise > 0f) {
                val top = 76f - rise * (76f - 27f)
                val lift = (1f - rise) * 3f
                clipRect(0f, top, 108f, 76f) {
                    withTransform({ translate(0f, lift) }) { for (n in listOf("plinth", "mandapa", "cornice", "shikhara", "amalaka")) fill(n) }
                }
            }
            val crown = span(p, 0.62f, 0.82f)
            if (crown > 0f) withTransform({ translate(0f, (1f - crown) * 2f) }) {
                fill("kalash", crown); fill("pole", crown)
                // the flag ripples from the pole
                val wave = 1f + 0.07f * sin(time * 5.5f)
                withTransform({ scale(wave * crown, 1f + 0.04f * sin(time * 5.5f + 1.2f), Offset(54.35f, 16.4f)) }) { fill("flag", crown) }
            }
            if (lit > 0f) {
                val fl = 1f + 0.10f * sin(time * 13f) + 0.05f * sin(time * 7.3f + 0.6f)
                drawCircle(Brush.radialGradient(listOf(Color(0xFFFFE08A).copy(alpha = 0.7f * lit), Color.Transparent), Offset(54f, 64.6f), 5.5f), 5.5f, Offset(54f, 64.6f))
                withTransform({ scale(1f, fl, Offset(54f, 66.4f)) }) { fill("flame", lit) }
            }
        }
    }
}

/**
 * Opening screen after the system splash, which shows Ami's Om logo (16 Dec) at the same place and size:
 * a golden glow opens behind the logo while it breathes in and out once, the name appears, then the
 * screen fades into the app (about 1.8 s). White in the light theme, near black in the dark theme.
 */
@Composable
fun SplashOverlay(app: AppState) {
    val prog = remember { Animatable(0f) }
    val fade = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        prog.animateTo(1f, tween(1250, easing = LinearEasing))
        kotlinx.coroutines.delay(350)
        fade.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
        app.splashDone = true
    }
    val c = Dm.c
    val bg = if (app.isDark) Color(0xFF0D0A07) else Color.White
    val p = prog.value
    // zoom in to 1.06 and back to 1 (smooth), with the glow at its brightest in the middle
    val breath = sin(span(p, 0f, 0.8f) * Math.PI.toFloat())
    val om = img("logo_om.webp")
    Box(Modifier.fillMaxSize().alpha(fade.value).background(bg).testTag("splash"), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(260.dp)) {
            val a = (if (app.isDark) 0.30f else 0.22f) * (0.35f + 0.65f * breath)
            drawCircle(Brush.radialGradient(listOf(GOLD.copy(alpha = a), Color.Transparent), center, size.minDimension / 2), size.minDimension / 2)
        }
        // 146 dp wide: the logo's size on the system splash (240 dp icon, logo 146 dp)
        if (om != null) Image(om, null, Modifier.size(146.dp, 146.dp * om.height / om.width)
            .graphicsLayer { val k = 1f + 0.06f * breath; scaleX = k; scaleY = k }.testTag("splash_logo"))
        else DmLogo(146.dp, dark = app.isDark)
        val tp = span(p, 0.65f, 1f)
        Column(Modifier.align(Alignment.Center).padding(top = 236.dp).alpha(tp), horizontalAlignment = Alignment.CenterHorizontally) {
            Tx("देव मंदिर", Dm.t.s24, color = c.hl, bold = true)
            Spacer(Modifier.height(4.dp))
            Tx("पंचांग · दर्शन · भक्ति", Dm.t.s16, color = c.mut)
        }
    }
}

