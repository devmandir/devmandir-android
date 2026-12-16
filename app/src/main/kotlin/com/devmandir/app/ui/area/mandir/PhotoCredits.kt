package com.devmandir.app.ui.area.mandir

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.components.Page
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.theme.Dm

/**
 * फ़ोटो श्रेय: every temple photo taken from Wikimedia Commons under a free licence, with its author and
 * licence (what CC BY / CC BY-SA ask for); a row opens the photo's page on Commons.
 */
@Composable
fun PhotoCreditsScreen(app: AppState) {
    val c = Dm.c
    val list = MandirDir.credited(app)
    Page(top = 14.dp) {
        Tx("ये तस्वीरें Wikimedia Commons से उनके खुले लाइसेंस के तहत ली गई हैं। किसी पर दबाने से उसका मूल पेज खुलेगा।",
            Dm.t.s16.copy(lineHeight = Dm.t.s16.fontSize * 1.5f), color = c.mut, modifier = Modifier.padding(bottom = 10.dp))
        list.forEachIndexed { i, m ->
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp).background(c.card, RoundedCornerShape(14.dp))
                .border(1.dp, c.bd, RoundedCornerShape(14.dp))
                .clickable(enabled = m.picPage.isNotEmpty()) { app.platform.openUrl(m.picPage) }
                .padding(horizontal = 14.dp, vertical = 10.dp).testTag("photocredit_$i")) {
                Tx(m.n, Dm.t.s18, color = c.tx, bold = true, maxLines = 1)
                Tx("फ़ोटो: ${m.picBy}", Dm.t.s14, color = c.tx)
                Tx("${m.picLic} · Wikimedia Commons", Dm.t.s14, color = c.mut, maxLines = 1)
            }
        }
    }
}
