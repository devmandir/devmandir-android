package com.devmandir.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.Tab
import com.devmandir.app.ui.theme.Dm

/** 58dp bottom bar, 5 flat tabs (prototype .nav). [selected] null on pages that belong to no tab. */
@Composable
fun BottomNav(selected: Tab?, onSelect: (Tab) -> Unit) {
    val c = Dm.c
    val t = Dm.t
    Column(Modifier.fillMaxWidth().background(c.navBg)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.navLine))
        Row(Modifier.fillMaxWidth().height(Dm.s.bottomNav - 1.dp)) {
            for (tab in Tab.values()) {
                val on = tab == selected
                val col = if (on) c.hl else c.mut
                Box(Modifier.weight(1f).fillMaxHeight().testTag("nav_" + tab.id).clickable { onSelect(tab) }, contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                            DmIcon(tab.icon, tint = col, size = if (tab == Tab.Chat) 24.dp else 22.dp,
                                stroke = if (on) 2.2f else Dm.s.stroke)
                        }
                        Spacer(Modifier.height(1.dp))
                        Tx(tab.title, t.px(13.5f, 1.2f, 1f + (t.z - 1f) * 0.5f), color = col, bold = on, maxLines = 1,
                            align = TextAlign.Center)
                    }
                }
            }
        }
    }
}
