package com.devmandir.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import com.devmandir.app.ui.theme.Dm

/**
 * The prototype's line icons (its inline SVG <symbol> set, 24x24, stroke 1.9, round caps), drawn in one
 * colour (--hl by default). Each spec is "|"-separated: P<path d>, C<cx cy r>, R<x y w h rx>.
 * Generated from devmandir-prototype/prototype/index.html; Listv, Grid and Heart are added for the chat tab.
 */
enum class Ic(internal val spec: String) {
    Home("PM4 11.500L12 4l8 7.500V20H4zM10 20v-5.500h4V20"),
    Mandir("PM12 1.800V7M12 2.300l5.200 1.900L12 6.100M12 7c-2.100 2.600-4 4.600-4 8v4.800h8V15c0-3.400-1.900-5.400-4-8zM10.500 19.800v-2.500a1.500 1.500 0 0 1 3 0v2.500M5 19.800h14"),
    Image("R3.5 4.5 17 15 2.5 | C9 10 1.8 | PM4 17l5-4.500 3.500 3 3-2.500 4.500 4"),
    Person("C12 8.5 3.8 | PM4.500 20c.8-3.800 3.700-5.800 7.500-5.800s6.700 2 7.500 5.800"),
    Menu("PM4 7h16M4 12h16M4 17h16"),
    Gear("PM4 7h9M17 7h3M4 17h3M11 17h9 | C15 7 2.2 | C9 17 2.2"),
    Bell("PM6 17V11a6 6 0 0 1 12 0v6l1.5 2h-15zM10 21h4"),
    Dots("C12 5.5 1.4 | C12 12 1.4 | C12 18.5 1.4"),
    Back("PM15 5l-7 7 7 7"),
    Fwd("PM9 5l7 7-7 7"),
    Up("PM5 15l7-7 7 7"),
    Down("PM5 9l7 7 7-7"),
    Month("R3.5 4.5 17 16 2.5 | PM3.5 10h17M9 4.5v16M15 4.5v16M3.5 15h17"),
    Panch("R4 5 16 15 2.5 | PM4 10h16M8 3v4M16 3v4 | C12 15 2"),
    Fest("PM12 3c1 2 3 3 3 5.5a3 3 0 0 1-6 0C9 6 11 5 12 3zM7 21c-2-1-3-3-3-5.5C4 12 8 11 12 11s8 1 8 4.5c0 2.500-1 4.500-3 5.500z"),
    Mytithi("R5 4 14 17 2.5 | C12 10.5 2.5 | PM7.500 18c.8-2 2.400-3 4.500-3s3.700 1 4.500 3"),
    Kundli("R3.5 3.5 17 17 1.5 | PM3.500 3.500l17 17M20.500 3.500l-17 17M12 3.500l8.500 8.500-8.500 8.500L3.500 12z"),
    Match("C8.5 8 3 | C16.5 9 2.5 | PM2.500 19c.5-3 3-5 6-5s5.500 2 6 5M14.500 14.500c3 0 5.500 1.500 6 4.500"),
    Muhurt("PM6 3.500h11a1.500 1.500 0 0 1 1.500 1.500v14.500H7.500A1.500 1.500 0 0 1 6 18zM6 18a1.500 1.500 0 0 0 1.500 1.500 | PM10 3.500v7l2-1.500 2 1.500v-7"),
    Time("C12 12 8.5 | PM12 7v5.500l3.500 2"),
    Info("C12 12 8.5 | PM12 11v5.500M12 7.800v.2"),
    Tool("PM14.500 5.500a4 4 0 0 0-4.800 5.200L4 16.500 7.500 20l5.800-5.700a4 4 0 0 0 5.200-4.800l-2.600 2.600-2.400-.6-.6-2.400z"),
    Ok("PM5 12.500l4.500 4.500L19 7.500"),
    Cal("R4 5 16 15 2.5 | PM4 10h16M8 3v4M16 3v4"),
    Calplus("R4 5 16 15 2.5 | PM4 10h16M8 3v4M16 3v4M12 13v5M9.500 15.500h5"),
    Star("PM12 3.500l2.600 5.400 5.900.8-4.300 4.100 1 5.800-5.200-2.800-5.200 2.800 1-5.800L3.500 9.700l5.900-.8z"),
    Compass("C12 12 8.5 | PM15.500 8.500l-2 5-5 2 2-5z"),
    Share("C6 12 2.2 | C17.5 6 2.2 | C17.5 18 2.2 | PM8 11l7.500-4M8 13l7.500 4"),
    Wheel("C12 12 8.5 | C12 12 2 | PM12 3.500v6.500M12 14v6.500M3.500 12H10M14 12h6.500M6 6l4.500 4.500M13.500 13.500L18 18M18 6l-4.500 4.500M10.500 13.500L6 18"),
    Target("C12 12 8.5 | C12 12 5 | C12 12 1.4"),
    Search("C10.5 10.5 6 | PM15 15l5 5"),
    Flag("PM6 21V4M6 5h11l-2.500 4L17 13H6"),
    Plus("PM12 5v14M5 12h14"),
    Trash("PM5 7h14M10 7V4.500h4V7M7 7l1 13h8l1-13M10 11v6M14 11v6"),
    Route("PM4 11l16-7-7 16-2-7z"),
    Globe("C12 12 9 | PM3 12h18M12 3c3 3 3 15 0 18M12 3c-3 3-3 15 0 18"),
    Bed("PM3 18V7M3 14h18v4M21 14v-2a3 3 0 00-3-3h-7v5 | C7 11 1.5"),
    Food("PM7 3v8M5 3v5a2 2 0 004 0V3M7 11v10M17 3c-2 2-2 6 0 8v10"),
    Car("PM4 16v-4l2-5h12l2 5v4M4 16h16M4 16v2M20 16v2 | C8 14 1 | C16 14 1"),
    Edit("PM4 20h4l11-11-4-4L4 16zM13.500 6.500l4 4"),
    Pin("PM12 21s6-5.500 6-10.500a6 6 0 0 0-12 0C6 15.500 12 21 12 21z | C12 10.5 2.2"),
    X("PM6 6l12 12M18 6L6 18"),
    Sun("C12 12 4 | PM12 2.500v2.500M12 19v2.500M2.500 12H5M19 12h2.500M5.300 5.300l1.800 1.800M16.900 16.900l1.800 1.800M18.700 5.300l-1.800 1.800M7.100 16.900l-1.800 1.800"),
    Play("PM8 5.500v13l11-6.500z"),
    Book("PM5 4.500h9.500A2.500 2.500 0 0 1 17 7v13H7.500A2.500 2.500 0 0 1 5 17.500zM5 17.500A2.500 2.500 0 0 1 7.500 15H17M9 8.500h4.500"),
    Moon("PM19.500 14.500A8 8 0 0 1 9.500 4.500a8 8 0 1 0 10 10z"),
    Mark("PM7 4h10v16l-5-3.500L7 20z"),
    Warn("PM12 4l9 15.500H3zM12 10v4M12 16.800v.2"),
    Lamp("PM12 3c1 2 3 3.500 3 6a3 3 0 0 1-6 0c0-2.500 2-4 3-6zM5 14h14l-2 5.500H7z"),
    Music("PM9 18V6l10-2v12M9 18a2.500 2.500 0 1 1-5 0 2.500 2.500 0 0 1 5 0zM19 16a2.500 2.500 0 1 1-5 0 2.500 2.500 0 0 1 5 0z"),
    Shell("PM12 20c-4-1-7-4-7-8 0-3 2-6 7-8 5 2 7 5 7 8 0 4-3 7-7 8zM12 4v16M8 7l4 6M16 7l-4 6"),
    Flower("C12 12 2.2 | PM12 9.800C10 7 10.500 4 12 3c1.500 1 2 4 0 6.800zM14.200 12c2.800-2 5.800-1.500 6.800 0-1 1.500-4 2-6.800 0zM12 14.200c2 2.800 1.500 5.800 0 6.800-1.500-1-2-4 0-6.800zM9.800 12C7 14 4 13.500 3 12c1-1.500 4-2 6.800 0z"),
    Pdf("PM6 3.500h8l4 4V20.500H6zM14 3.500v4h4M12 11v6M9.500 14.500l2.500 2.500 2.500-2.500"),
    Chat("PM4 5.500h16v10H11l-4.500 3.500v-3.500H4zM9 10.500h6"),
    Mala("C12 6 1.6 | C17.2 8.2 1.6 | C19 13.5 1.6 | C15.5 17.8 1.6 | C8.5 17.8 1.6 | C5 13.5 1.6 | C6.8 8.2 1.6 | PM12 19.500v2.500"),
    Reset("PM5 12a7 7 0 1 0 2.200-5.100M5 4.500V9h4.500"),
    Listv("PM9 6h11M9 12h11M9 18h11 | C4.5 6 1 | C4.5 12 1 | C4.5 18 1"),
    Grid("R4 4 7 7 1.5 | R13 4 7 7 1.5 | R4 13 7 7 1.5 | R13 13 7 7 1.5"),
    Speaker("PM4 9.500h3.500L12.500 5.500v13L7.500 14.500H4z | PM16 9a4 4 0 0 1 0 6M18.800 6.500a7.500 7.500 0 0 1 0 11"),
    Mute("PM4 9.500h3.500L12.500 5.500v13L7.500 14.500H4z | PM16 9.500l5 5M21 9.500l-5 5"),
    Heart("PM12 20s-7-4.4-7-10a4 4 0 0 1 7-2.6A4 4 0 0 1 19 10c0 5.6-7 10-7 10z"),
    ;

    internal val parts: List<Part> by lazy { spec.split(" | ").map { Part.of(it.trim()) } }
}

internal sealed class Part {
    class P(val path: Path) : Part()
    class C(val x: Float, val y: Float, val r: Float) : Part()
    class R(val x: Float, val y: Float, val w: Float, val h: Float, val rx: Float) : Part()

    companion object {
        fun of(s: String): Part {
            val body = s.substring(1)
            return when (s[0]) {
                'P' -> P(PathParser().parsePathString(body).toPath())
                'C' -> body.split(' ').map { it.toFloat() }.let { C(it[0], it[1], it[2]) }
                else -> body.split(' ').map { it.toFloat() }.let { R(it[0], it[1], it[2], it[3], it[4]) }
            }
        }
    }
}

@Composable
fun DmIcon(icon: Ic, modifier: Modifier = Modifier, tint: Color = Dm.c.hl, size: Dp = Dm.s.icon, stroke: Float = Dm.s.stroke) {
    Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 24f
        val st = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        scale(u, u, pivot = Offset.Zero) {
            for (p in icon.parts) when (p) {
                is Part.P -> drawPath(p.path, tint, style = st)
                is Part.C -> drawCircle(tint, p.r, Offset(p.x, p.y), style = st)
                is Part.R -> drawRoundRect(tint, Offset(p.x, p.y), Size(p.w, p.h), CornerRadius(p.rx), style = st)
            }
        }
    }
}
