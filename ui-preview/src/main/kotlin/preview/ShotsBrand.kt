package preview

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.loadXmlImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.*
import org.xml.sax.InputSource
import java.io.File
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlin.math.abs
import kotlin.math.pow

/** Screenshots of the brand area (names start with "brand_"). Render only these with SHOTS=brand_ sh ui-preview/render.sh
 *  The brand area has no app pages: its previews (launcher icon + splash) come from [BrandPreview] below. */
fun brandShots(): List<Shot> = listOf(
    Shot("brand_splash_light", setup = { splashDone = false }),
    Shot("brand_splash_dark", dark = true, setup = { splashDone = false }),
    Shot("brand_drawer_logo", setup = { drawerOpen = true }),
    Shot("brand_info_logo", setup = { open("info") }),
)

/**
 * Renders the REAL launcher-icon and splash vector drawables (app/src/main/res/drawable, parsed with the
 * desktop Android-vector-XML loader) into preview PNGs:
 *   icon_preview.png (full bleed 108dp + safe zone, circle / squircle / rounded masks, themed mono, 48dp on wallpapers),
 *   icon_mdpi.png / icon_xxhdpi.png / icon_192px.png (48dp circle icon at real pixel sizes),
 *   splash_light.png / splash_dark.png (360x780dp phone at 1.5x, as the SplashScreen API shows it).
 * Run from the ui-preview build:  java -cp <runtime classpath> preview.BrandPreview <res dir> <out dir> <fonts dir>
 */
object BrandPreview {
    private lateinit var RES: File
    private lateinit var FAM: FontFamily
    private fun vec(name: String): ImageVector = File(RES, "drawable/$name.xml").inputStream().use { loadXmlImageVector(InputSource(it), Density(1f)) }
    /** A drawable as the app has it: a bitmap in drawable-nodpi (.webp/.png) or a vector in drawable. */
    @Composable
    private fun pnt(name: String): androidx.compose.ui.graphics.painter.Painter {
        val bmp = listOf("webp", "png").map { File(RES, "drawable-nodpi/$name.$it") }.firstOrNull { it.exists() }
        return if (bmp != null) androidx.compose.ui.graphics.painter.BitmapPainter(org.jetbrains.skia.Image.makeFromEncoded(bmp.readBytes()).toComposeImageBitmap())
        else rememberVectorPainter(vec(name))
    }

    private val Squircle = GenericShape { size, _ ->
        val n = 4.0; val a = size.width / 2; val b = size.height / 2
        for (i in 0..360) {
            val t = Math.toRadians(i.toDouble())
            val c = Math.cos(t); val s = Math.sin(t)
            val x = a + a * Math.signum(c) * abs(c).pow(2 / n); val y = b + b * Math.signum(s) * abs(s).pow(2 / n)
            if (i == 0) moveTo(x.toFloat(), y.toFloat()) else lineTo(x.toFloat(), y.toFloat())
        }
        close()
    }

    /** An adaptive icon shown at [size] (the mask size), layers drawn 108/72 larger and clipped. */
    @Composable
    private fun AdaptiveIcon(size: Dp, shape: Shape?, mono: Boolean = false, monoBg: Color = Color(0xFFFFE0CC), monoFg: Color = Color(0xFF7A2E10)) {
        val layer = size * 108f / 72f
        val bg = pnt("ic_launcher_background")
        val fg = pnt(if (mono) "ic_launcher_monochrome" else "ic_launcher_foreground")
        Box(Modifier.size(size).let { if (shape != null) it.clip(shape) else it }, contentAlignment = Alignment.Center) {
            Box(Modifier.requiredSize(layer)) {
                if (mono) Box(Modifier.fillMaxSize().background(monoBg))
                else Image(bg, null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                Image(fg, null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds,
                    colorFilter = if (mono) ColorFilter.tint(monoFg) else null)
            }
        }
    }

    @Composable
    private fun Label(t: String, color: Color = Color(0xFF5A3F30), size: Int = 13, bold: Boolean = false) =
        BasicText(t, style = TextStyle(color = color, fontSize = size.sp, fontFamily = FAM, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal))

    @Composable
    private fun IconPreview() {
        Column(Modifier.fillMaxSize().background(Color(0xFFFFFBF3)).padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Label("देव मंदिर · लॉन्चर आइकन (adaptive)", Color(0xFF2B1A12), 20, true)
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.Bottom) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // full bleed 108 with safe zone (66) and visible circle (72)
                    val s = 216.dp
                    Box(Modifier.size(s)) {
                        Image(pnt("ic_launcher_background"), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                        Image(pnt("ic_launcher_foreground"), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                        Canvas(Modifier.fillMaxSize()) {
                            val u = size.width / 108f
                            drawCircle(Color.White.copy(alpha = .7f), 33 * u, center, style = Stroke(1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))
                            drawCircle(Color.Black.copy(alpha = .35f), 36 * u, center, style = Stroke(1.5f))
                        }
                    }
                    Label("पूरी परत 108dp · सेफ़ ज़ोन 66dp (- - -)", size = 12)
                }
                for ((name, shape) in listOf("गोल" to CircleShape, "स्क्विर्कल" to Squircle, "गोल कोने" to RoundedCornerShape(22))) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AdaptiveIcon(144.dp, shape); Label(name, size = 12)
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AdaptiveIcon(144.dp, CircleShape, mono = true); Label("थीम्ड (Android 13)", size = 12)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                for ((wall, txt) in listOf(Brush.linearGradient(listOf(Color(0xFF6B8FB8), Color(0xFF2E4A6B))) to Color.White,
                                             Brush.linearGradient(listOf(Color(0xFFF4EEE6), Color(0xFFD9CFC2))) to Color(0xFF222222),
                                             Brush.linearGradient(listOf(Color(0xFF1B1B1F), Color(0xFF0B0B0E))) to Color.White)) {
                    Column(Modifier.clip(RoundedCornerShape(16.dp)).background(wall).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Label("48dp, होम स्क्रीन", txt, 11)
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            for (shape in listOf(CircleShape, Squircle, RoundedCornerShape(22))) Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AdaptiveIcon(48.dp, shape); Label("देव मंदिर", txt, 10)
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun SplashPreview(dark: Boolean) {
        val bg = if (dark) Color(0xFF0D0A07) else Color.White
        Box(Modifier.fillMaxSize().background(bg), contentAlignment = Alignment.Center) {
            // what the system shows: the 240dp icon masked to its central circle of 2/3 (160dp)
            Box(Modifier.size(240.dp), contentAlignment = Alignment.Center) {
                Image(pnt("splash_icon"), null, Modifier.fillMaxSize())
            }
        }
    }

    private fun shot(file: File, w: Int, h: Int, density: Float, content: @Composable () -> Unit) {
        val scene = ImageComposeScene(w, h, Density(density)) { content() }
        try { scene.render(0); val img = scene.render(100_000_000); file.writeBytes(img.encodeToData()!!.bytes); println("wrote $file") } finally { scene.close() }
    }

    @JvmStatic fun main(args: Array<String>) {
        RES = File(args[0]); val out = File(args[1]).apply { mkdirs() }; val fonts = File(args[2])
        FAM = FontFamily(Font("n4", File(fonts, "NotoSansDevanagari-400.ttf").readBytes(), FontWeight.Normal),
                         Font("n7", File(fonts, "NotoSansDevanagari-700.ttf").readBytes(), FontWeight.Bold))
        shot(File(out, "icon_preview.png"), 1420, 720, 1.5f) { IconPreview() }
        shot(File(out, "splash_light.png"), 540, 1170, 1.5f) { SplashPreview(false) }
        shot(File(out, "splash_dark.png"), 540, 1170, 1.5f) { SplashPreview(true) }
        // 48dp at real densities
        for ((n, px) in listOf("mdpi" to 48, "xxhdpi" to 144, "192px" to 192)) {
            shot(File(out, "icon_$n.png"), px, px, px / 48f) { AdaptiveIcon(48.dp, CircleShape) }
        }
    }
}
