package preview

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.area.mandir.JyotiDiya
import com.devmandir.app.ui.area.mandir.JyotiMedallion
import com.devmandir.app.ui.area.mandir.Jyoti
import com.devmandir.app.ui.area.mandir.openJyotiSheet
import com.devmandir.app.ui.components.Tx
import com.devmandir.app.ui.theme.Dm
import java.io.File
import javax.imageio.ImageIO

object PreviewDirs { var images: File = File(".") }

/**
 * Desktop stand-in for the phone's virtual mandir stage (android/vmandir/AajKeDarshanScreen, which needs
 * Android resources): the same stage pictures at the same positions, plus the shared अखंड ज्योति parts.
 * [withJyoti] = false draws it as before the ज्योति button existed.
 */
object VmStage {
    var withJyoti = true
    var withShloka = false
    private val cache = HashMap<String, ImageBitmap?>()
    private fun res(n: String) = cache.getOrPut(n) {
        val f = File(PreviewDirs.images, "../../res/drawable-nodpi/$n.png")
        if (f.isFile) ImageIO.read(f)?.toComposeImageBitmap() else null
    }

    @Composable
    fun Page(app: AppState) {
        Column(Modifier.fillMaxSize().background(Color(0xFF211308))) {
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                val w = maxWidth; val h = maxHeight
                fun x(v: Float) = w * (v / 1080f)
                fun y(v: Float) = h * (v / 1700f)
                res("darshan_base_stage")?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds) }
                if (withJyoti && Jyoti.lit(app)) {
                    JyotiDiya(Modifier.offset(x(232f), y(1500f)).size(x(100f), y(125f)))
                    JyotiDiya(Modifier.offset(x(745f), y(1500f)).size(x(100f), y(125f)))
                }
                if (withShloka) Box(Modifier.align(Alignment.TopCenter).padding(top = h * 0.635f)) {
                    Column(Modifier.widthIn(max = 260.dp).padding(horizontal = 16.dp).background(Color(0xF03E1F0D), RoundedCornerShape(14.dp))
                        .border(1.2.dp, Color(0xFFD9A436), RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Tx("श्री नैना देवी", Dm.t.s14, color = Color(0xFFFFE082), bold = true)
                        Tx("॥ ॐ जयंती मंगला काली भद्रकाली कपालिनी ॥", Dm.t.s12, color = Color(0xEBFFFFFF), align = TextAlign.Center)
                        Tx("श्री नैना देवी जी की आरती — जय नैना मैया", Dm.t.s12, color = Color(0xFFFFCC80), align = TextAlign.Center, maxLines = 1)
                    }
                }
                res("darshan_bell_left")?.let { Image(it, null, Modifier.offset(x(38f), y(199f)).size(x(148f), y(296f)), contentScale = ContentScale.FillBounds) }
                res("darshan_bell_right")?.let { Image(it, null, Modifier.offset(x(894f), y(199f)).size(x(148f), y(296f)), contentScale = ContentScale.FillBounds) }
                res("darshan_puja_thali")?.let { Image(it, null, Modifier.offset(x(345f), y(1425f)).size(x(394f), y(230f)), contentScale = ContentScale.FillBounds) }
                if (withJyoti) JyotiMedallion(Jyoti.lit(app), Modifier.offset(x(862f), y(1225f)).size(x(196f), y(210f))) { openJyotiSheet(app) }
            }
            Row(Modifier.fillMaxWidth().background(Color(0xFF211308)).padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("श्री नैना देवी", "दुर्गा माँ", "दैनिक दिव्य दर्शन", "लक्ष्मी माँ").forEachIndexed { i, n ->
                    Box(Modifier.background(if (i == 0) Color(0xFFEED39F) else Color(0xFF281508), RoundedCornerShape(50))
                        .border(1.dp, Color(0xFFD9A436), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 5.dp)) {
                        Tx(n, Dm.t.px(11.5f), color = if (i == 0) Color(0xFF231105) else Color(0xFFFFE082), bold = true, maxLines = 1)
                    }
                }
            }
        }
    }
}
