package com.devmandir.app.ui.area.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.components.DmCard
import com.devmandir.app.ui.components.Ic
import com.devmandir.app.ui.components.Page
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.theme.Dm

/** जानकारी (prototype #v-info): logo card, about text, note. */
@Composable
fun InfoScreen(app: AppState) {
    val c = Dm.c
    Page(top = 14.dp) {
        DmCard(Modifier.fillMaxWidth(), radius = 20.dp, padding = PaddingValues(horizontal = 16.dp, vertical = 20.dp)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                com.devmandir.app.ui.components.DmLogo(84.dp, dark = app.isDark)
                Spacer(Modifier.height(10.dp))
                Tx(TS.appName, Dm.t.s20, color = c.hl, bold = true, maxLines = 1)
                Tx(TS.version, Dm.t.s14, color = c.mut, maxLines = 1)
            }
        }
        Spacer(Modifier.height(12.dp))
        DmCard(Modifier.fillMaxWidth(), radius = 20.dp, padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
            Tx(TS.about, Dm.t.s16.copy(lineHeight = Dm.t.size(16) * 1.7f), color = c.tx)
        }
        // credits of the freely licensed temple photos (their licences ask for the author's name and the licence)
        if (com.devmandir.app.ui.area.mandir.MandirDir.credited(app).isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            RowsCard {
                SetRow(Ic.Mandir, "फ़ोटो श्रेय", "मंदिरों की तस्वीरें किसने लीं और उनका लाइसेंस", chevron = true, border = false,
                    tag = "info_photocredits") { app.open("photocredits") }
            }
        }
        ToolNote(TS.infoNote)
    }
}

/** Ami's pictures for the tool rows (17 Dec icon set, assets/ui/menu). */
private val TOOL_ART = mapOf("hindutime" to "menu/ghati.webp", "compass" to "menu/compass.webp", "rchakra" to "menu/rashichakra.webp",
    "pchakra" to "menu/chakra.webp", "sankalp" to "menu/sankalp.webp")

/** टूल्स (prototype #v-tools): five rows in one card, each opens its page. */
@Composable
fun ToolsScreen(app: AppState) {
    val icons = listOf(Ic.Time, Ic.Compass, Ic.Wheel, Ic.Target, null)
    Page(top = 14.dp) {
        RowsCard {
            TS.toolRows.forEachIndexed { i, (id, title, sub) ->
                SetRow(icons[i], title, sub, chevron = true, border = i < TS.toolRows.size - 1, tag = "tools_$id",
                    iconText = if (icons[i] == null) "ॐ" else null, art = TOOL_ART[id]) { app.open(id) }
            }
        }
    }
}
