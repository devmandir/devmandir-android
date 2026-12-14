package com.devmandir.app.ui.area.jyotish

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The prototype's वर / वधू avatars (inline SVG, 48x48, clipped to a circle), drawn with the same paths. */
@Composable
fun CoupleAvatar(girl: Boolean, size: Dp = 40.dp, modifier: Modifier = Modifier) {
    val paths = remember(girl) {
        fun p(d: String): Path = PathParser().parsePathString(d).toPath()
        if (!girl) listOf(
            p("M6 48c1-10 8-14 18-14s17 4 18 14z") to Color(0xFFE07B1F),
            p("M19 34l5 5 5-5z") to Color(0xFFFFF3D6),
        ) else listOf(
            p("M10 24c0-11 6-17 14-17s14 6 14 17v16H10z") to Color(0xFF2B1B10),
            p("M6 48c1-10 8-14 18-14s17 4 18 14z") to Color(0xFFB3262E),
        )
    }
    val hair = remember(girl) {
        PathParser().parsePathString(
            if (girl) "M14.800 19c0-7 4.500-10.500 9.200-10.500s9.200 3.500 9.200 10.500c-2-3-5-4-9.200-4s-7.200 1-9.200 4z"
            else "M14.500 19c-1-8 4-12 9.500-12s10.500 4 9.500 12c-1.500-3.500-4-5-9.500-5s-8 1.500-9.500 5z"
        ).toPath()
    }
    val smile = remember { PathParser().parsePathString("M21.500 25.200q2.500 1.800 5 0").toPath() }
    val neck = remember { PathParser().parsePathString("M17 36q7 6 14 0").toPath() }
    Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 48f
        scale(u, u, pivot = Offset.Zero) {
            val clip = Path().apply { addOval(androidx.compose.ui.geometry.Rect(1f, 1f, 47f, 47f)) }
            clipPath(clip) {
                paths.forEach { (pa, col) -> drawPath(pa, col) }
                if (girl) drawPath(neck, Color(0xFFF2A90A), style = Stroke(1.6f))
                drawRoundRect(Color(0xFFD79A66), Offset(21f, 27f), Size(6f, 8f), CornerRadius(2.5f))
                drawCircle(Color(0xFFE8B07C), if (girl) 9.2f else 9.5f, Offset(24f, 20f))
                drawPath(hair, Color(0xFF2B1B10))
                drawCircle(Color(0xFF2B1B10), 1.1f, Offset(20.5f, 21f))
                drawCircle(Color(0xFF2B1B10), 1.1f, Offset(27.5f, 21f))
                drawPath(smile, if (girl) Color(0xFFB3262E) else Color(0xFF8A4B2A), style = Stroke(1.3f, cap = StrokeCap.Round))
                if (girl) {
                    drawCircle(Color(0xFFC62828), 1.2f, Offset(24f, 16.2f))
                    drawCircle(Color(0xFFF2A90A), 1.3f, Offset(14.5f, 24f))
                    drawCircle(Color(0xFFF2A90A), 1.3f, Offset(33.5f, 24f))
                }
            }
        }
    }
}
