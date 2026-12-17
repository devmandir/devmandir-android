package com.devmandir.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Dev Mandir design tokens. The ONLY place in the UI where colours, text sizes and fixed box sizes are
 * written down. Values come from the prototype (devmandir-prototype/design/tokens_computed_light_dark.json,
 * light and dark), plus a few surface colours read from the prototype's screenshots where the token file
 * has none (header, bottom bar, home hero/tiles). Every screen reads them through Dm.c / Dm.t / Dm.s.
 */

@Immutable
data class DmColors(
    val dark: Boolean,
    // --- token file (both themes) ---
    val bg: Color,        // --bg     page
    val card: Color,      // --card   card surface
    val soft: Color,      // --soft   zebra rows, inner items
    val pill: Color,      // --pill   selected row, small pills
    val peach: Color,     // --peach  date pill, "अभी"
    val bd: Color,        // --bd     borders, dividers
    val tx: Color,        // --tx     main text
    val mut: Color,       // --mut    muted text
    val hl: Color,        // --hl     highlight: labels, icons, times, selected tab
    val hlb: Color,       // --hlb    filled button / selected segment (light: same as hl)
    val onHl: Color,      // --on-hl  text on hlb
    val hd: Color,        // --hd     card titles ("चौघड़िया, दिन")
    val good: Color,      // --good   auspicious / values in panchang rows
    val bad: Color,       // --bad    inauspicious
    val badBg: Color,     // --badbg
    val soft2: Color,     // --soft2
    val pill2: Color,     // --pill2
    val nowRow: Color = Color.Unspecified, // running / selected row in panchang lists (Ami, 15 Dec: pill was too faint)
    val primary: Color,   // --primary
    val deep: Color,      // --deep
    val gold: Color,      // --gold
    val green: Color,     // --green  "आज" badge fill
    val danger: Color,    // --danger
    val tg: Color,        // --tg     text of small outlined tags (नक्षत्र, राशि)
    // --- surfaces read from the screenshots ---
    val headerBg: Color,
    val headerLine: Color,
    val headerIcon: Color,
    val headerTitle: Color,
    val navBg: Color,
    val navLine: Color,
    val secBd: Color,     // big home sections (hero, tile grid)
    val tileBd: Color,    // home tile box border
    val itemBd: Color,    // inner items inside cards (drawer rows, event cards)
    val strip1: Color, val strip2: Color, val strip3: Color,  // ringtone strip gradient
    val bannerTop: Color, val bannerBottom: Color,              // "आगामी पर्व" band
    val todayCard1: Color, val todayCard2: Color, val todayCardBd: Color, // home event card for today
    val heroText: Color, val heroAccent: Color,
    val scrim: Color,
    val shadow: Color,
)

val LightColors = DmColors(
    dark = false,
    bg = Color(0xFFFFFBF3), card = Color(0xFFFFFFFF), soft = Color(0xFFFBF4E7), pill = Color(0xFFF3E0BB),
    peach = Color(0xFFFFC77A), bd = Color(0xFFE4CFA2), tx = Color(0xFF2B1A12), mut = Color(0xFF5A3F30),
    hl = Color(0xFFBA3408), hlb = Color(0xFFBA3408), onHl = Color(0xFFFFFFFF), hd = Color(0xFF1F4A3A),
    good = Color(0xFF1B7F45), bad = Color(0xFFBA3408), badBg = Color(0xFFFBE9E6),
    soft2 = Color(0xFFFCF7EC), pill2 = Color(0xFFF5E4C2), nowRow = Color(0xFFF2C878),
    primary = Color(0xFFBA3408), deep = Color(0xFF710600), gold = Color(0xFFF2A90A), green = Color(0xFF1B7F45),
    danger = Color(0xFFC62828), tg = Color(0xFF5B6788),
    headerBg = Color(0xFFFCF8EE), headerLine = Color(0xFFE6D5B2), headerIcon = Color(0xFF7A1F12),
    headerTitle = Color(0xFFC2410C),
    navBg = Color(0xFFFFFFFF), navLine = Color(0xFFEADDBF),
    secBd = Color(0xFFDDBF86), tileBd = Color(0xFFE9D8B5), itemBd = Color(0xFFEFE2C6),
    strip1 = Color(0xFFE2701C), strip2 = Color(0xFFC23A12), strip3 = Color(0xFFD9621A),
    bannerTop = Color(0xFFB05400), bannerBottom = Color(0xFF8E4300),
    todayCard1 = Color(0xFFFFE6DA), todayCard2 = Color(0xFFFFD3BE), todayCardBd = Color(0xFFF3B89B),
    heroText = Color(0xFF3E1F0E), heroAccent = Color(0xFF9A2E0A),
    scrim = Color(0x73000000), shadow = Color(0x246E4614),
)

val DarkColors = DmColors(
    // Ami, 17 Dec: bottom bar the same near-black as the header; golden card borders at ~60% so they sit back
    dark = true,
    bg = Color(0xFF16100A), card = Color(0xFF20170F), soft = Color(0xFF291F15), pill = Color(0xFF33261A),
    peach = Color(0xFF3A2A18), bd = Color(0xFF3B2C1D), tx = Color(0xFFD6CAB2), mut = Color(0xFFA6957A),
    hl = Color(0xFFD9A02A), hlb = Color(0xFF9C2F0E), onHl = Color(0xFFFFF1D6), hd = Color(0xFFD6CAB2),
    good = Color(0xFF52B86A), bad = Color(0xFFFF7468), badBg = Color(0xFF4A2216),
    soft2 = Color(0xFF301D0F), pill2 = Color(0xFF372213), nowRow = Color(0xFF5E3D14),
    primary = Color(0xFFBA3408), deep = Color(0xFF710600), gold = Color(0xFFD9A02A), green = Color(0xFF1B7F45),
    danger = Color(0xFFC62828), tg = Color(0xFFB4BEDD),
    headerBg = Color(0xFF16100A), headerLine = Color(0xFF553A19), headerIcon = Color(0xFFD8CBB2),
    headerTitle = Color(0xFFD9A02A),
    navBg = Color(0xFF16100A), navLine = Color(0xFF553A19),
    secBd = Color(0x9975532E), tileBd = Color(0x99624424), itemBd = Color(0x99624424),
    strip1 = Color(0xFF8A4A12), strip2 = Color(0xFF7A2E10), strip3 = Color(0xFF8A4A12),
    bannerTop = Color(0xFF8B4900), bannerBottom = Color(0xFF6A3700),
    todayCard1 = Color(0xFF5A3426), todayCard2 = Color(0xFF4E2B1E), todayCardBd = Color(0xB37A4A33),
    heroText = Color(0xFFFFF6E2), heroAccent = Color(0xFFD9A02A),
    scrim = Color(0x99000000), shadow = Color(0x66000000),
)

/**
 * Text styles: six steps (named s12..s24, sizes 12 / 13 / 15 / 16.5 / 18.5 / 22), each multiplied by the zoom z (Hindi: A 1.06, A+ 1.12,
 * A++ 1.18; the prototype's --z).
 */
@Immutable
class DmType(f: FontFamily, val z: Float, private val steps: FloatArray = FULL) {
    private val fam = f
    private fun s(i: Int, lh: Float = 1.45f) = TextStyle(
        fontFamily = fam, fontSize = (steps[i] * z).sp, lineHeight = (steps[i] * z * lh).sp,
    )
    val s12 = s(0)
    val s14 = s(1)
    val s16 = s(2)
    val s18 = s(3)
    val s20 = s(4)
    val s24 = s(5, 1.3f)

    /** A size the prototype writes outside the six steps (e.g. bottom bar 13.5, header 17), also zoomed. */
    fun px(v: Float, lh: Float = 1.3f, zoom: Float = z) =
        TextStyle(fontFamily = fam, fontSize = (v * zoom).sp, lineHeight = (v * zoom * lh).sp)

    /** Step size by its name (12..24), zoomed. */
    fun size(px: Int): TextUnit = (steps[STEP_NAMES.indexOf(px).coerceAtLeast(0)] * z).sp

    /**
     * The prototype's home page (#v-home) redefines its six steps smaller: 11 / 12.5 / 14 / 15.5 / 17 / 20.
     * HomeScreen provides this variant so the home page matches the prototype; every other page uses FULL.
     */
    fun compact(): DmType = DmType(fam, z, COMPACT)

    // Short names used by small helpers
    val caption get() = s12
    val meta get() = s14
    val label get() = s16
    val main get() = s18
    val title get() = s20
    val page get() = s24.copy(fontWeight = FontWeight.Bold)

    companion object {
        private val STEP_NAMES = listOf(12, 14, 16, 18, 20, 24)
        // The one scale for every page: between the prototype's home (COMPACT) and the earlier full scale
        // (13 / 14 / 16 / 18 / 20 / 24), which made text too big and cut it short on many pages.
        val FULL = floatArrayOf(12f, 13f, 15f, 16.5f, 18.5f, 22f)
        val COMPACT = floatArrayOf(11f, 12.5f, 14f, 15.5f, 17f, 20f)
    }
}

/** Text-size setting (A / A+ / A++) -> zoom. */
object DmZoom {
    val levels = listOf(1.06f, 1.12f, 1.18f)
    fun of(level: Int) = levels[level.coerceIn(0, levels.size - 1)]
}

/** Fixed sizes (dp). Boxes keep these sizes at any text size; text adjusts inside. */
object DmSize {
    val header = 46.dp
    val bottomNav = 58.dp
    val cardRadius = 18.dp
    val pillRadius = 26.dp          // every button: one pill radius
    val buttonHeight = 44.dp        // every button: one height
    val page = 12.dp                // page side padding
    val gap = 12.dp
    val icon = 24.dp
    const val stroke = 1.9f         // icon stroke on the 24 grid
    val tabsHeight = 49.dp
    val tabLine = 48.dp
    val kvLabel = 128.dp
    val rowMin = 34.dp
}

/** Font for all text. Android: the system font (has Devanagari). Desktop preview injects Noto Sans Devanagari. */
val LocalDmFont = staticCompositionLocalOf<FontFamily> { FontFamily.Default }
internal val LocalDmColors = staticCompositionLocalOf { LightColors }
val LocalDmType = staticCompositionLocalOf { DmType(FontFamily.Default, 1.06f) }

object Dm {
    val c: DmColors @Composable @ReadOnlyComposable get() = LocalDmColors.current
    val t: DmType @Composable @ReadOnlyComposable get() = LocalDmType.current
    val s = DmSize
}

@Composable
fun DmTheme(dark: Boolean, zoom: Float = DmZoom.levels[0], content: @Composable () -> Unit) {
    val font = LocalDmFont.current
    CompositionLocalProvider(
        LocalDmColors provides if (dark) DarkColors else LightColors,
        LocalDmType provides remember(font, zoom) { DmType(font, zoom) },
        content = content,
    )
}
