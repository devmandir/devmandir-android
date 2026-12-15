package com.devmandir.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.S
import com.devmandir.app.ui.theme.Dm
import androidx.compose.ui.platform.testTag

/**
 * Header, 46dp, light bar on the page colour (as the prototype): ☰ (or back) at left, the title (home: big
 * "देव मंदिर" at left; other pages: centred), and search, bell (with dot) and profile at right.
 */
@Composable
fun DmHeader(
    title: String,
    home: Boolean,
    left: Ic = Ic.Menu,
    onLeft: () -> Unit,
    onSearch: () -> Unit,
    onBell: () -> Unit,
    onProfile: () -> Unit,
) {
    val c = Dm.c
    val t = Dm.t
    Column(Modifier.fillMaxWidth().background(c.headerBg)) {
        Box(Modifier.fillMaxWidth().height(Dm.s.header - 1.dp)) {
            if (!home) {
                // One line, as the prototype: long titles (e.g. "हनुमान चालीसा") get a smaller size.
                val size = when { title.length > 16 -> 13.5f; title.length > 10 -> 15f; else -> 17f }
                FitTx(
                    title, t.px(size, 1.1f, 1f + (t.z - 1f) * 0.4f), color = c.headerTitle, bold = true, minScale = 0.8f,
                    align = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = 124.dp),
                )
            }
            Row(Modifier.fillMaxSize().padding(start = 6.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                HeaderBtn(left, onLeft, "hdr_left")
                if (home) {
                    Spacer(Modifier.width(6.dp))
                    Tx(title, t.px(24f, 1.3f, 1f + (t.z - 1f) * 0.4f), color = c.headerTitle, bold = true, maxLines = 1,
                        modifier = Modifier.offset(y = 1.dp))
                }
                Spacer(Modifier.weight(1f))
                HeaderBtn(Ic.Search, onSearch, "hdr_search")
                Spacer(Modifier.width(2.dp))
                Box {
                    HeaderBtn(Ic.Bell, onBell, "hdr_bell")
                    // red dot only on home, as the prototype
                    if (home) Box(
                        Modifier.align(Alignment.TopEnd).offset(x = (-10).dp, y = 7.dp).size(8.dp).clip(CircleShape)
                            .background(c.headerBg).padding(1.dp).clip(CircleShape).background(Color(0xFFD62F2F))
                    )
                }
                Spacer(Modifier.width(2.dp))
                HeaderBtn(Ic.Person, onProfile, "hdr_profile")
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.headerLine))
    }
}

@Composable
private fun HeaderBtn(icon: Ic, onClick: () -> Unit, tag: String) {
    Box(Modifier.size(40.dp).clip(CircleShape).testTag(tag).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        DmIcon(icon, tint = Dm.c.headerIcon, size = 28.dp)
    }
}

