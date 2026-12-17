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
import com.devmandir.app.ui.area.mandir.MandirDeities
import com.devmandir.app.ui.area.mandir.MandirScene
import com.devmandir.app.ui.area.mandir.SceneGeo
import com.devmandir.app.ui.area.mandir.StageMedallion
import com.devmandir.app.ui.area.mandir.SoundMedallion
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

    /** The chosen murti (MandirDeities id); null = the day's deity, like the phone screen. */
    var deity: String? = null

    @Composable
    fun Page(app: AppState) {
        val sel = MandirDeities.ALL.firstOrNull { it.id == deity } ?: MandirDeities.ofDay(app.today().dayOfWeek)
        Column(Modifier.fillMaxSize().background(Color(0xFF211308))) {
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                val w = maxWidth; val h = maxHeight
                fun x(v: Float) = w * (v / 1080f)
                fun y(v: Float) = h * (v / 1700f)
                val geo = SceneGeo(w, h)
                MandirScene(sel.key, geo)
                if (withJyoti && Jyoti.lit(app)) {
                    JyotiDiya(Modifier.offset(x(232f), y(1500f)).size(x(100f), y(125f)))
                    JyotiDiya(Modifier.offset(x(745f), y(1500f)).size(x(100f), y(125f)))
                }
                res("darshan_puja_thali")?.let { Image(it, null, Modifier.offset(x(345f), y(1425f)).size(x(394f), y(230f)), contentScale = ContentScale.FillBounds) }
                val btn = w * (132f / 1080f)
                fun leftBtn(cy: Float) = Modifier.offset(x = w * (109.5f / 1080f) - btn * 0.66f, y = h * (cy / 1700f) - btn / 2)
                StageMedallion("aarti", "आरती", btn, "darshan_btn_aarti", leftBtn(822.5f)) {}
                StageMedallion("phool", "फूल", btn, "darshan_btn_phool", leftBtn(1064.5f)) {}
                StageMedallion("shankh", "शंख", btn, "darshan_btn_shankh", leftBtn(1306.5f)) {}
                StageMedallion("panchang", "पंचांग", btn, "darshan_btn_panchang", leftBtn(1548.5f)) {}
                val bb = w * (172f / 1080f)
                StageMedallion("bhajan", "भजन", bb, "darshan_btn_bhajan", Modifier.offset(x = w * (954f / 1080f) - bb * 0.66f, y = h * (1538f / 1700f) - bb / 2)) {}
                SoundMedallion(false, Modifier.offset(x(862f), h * (1064.5f / 1700f) - w * (98f / 1080f)).size(x(196f), y(210f))) {}
                if (withJyoti) JyotiMedallion(Jyoti.lit(app), Modifier.offset(x(862f), y(1225f)).size(x(196f), y(210f))) { openJyotiSheet(app) }
            }
            Row(Modifier.fillMaxWidth().background(Color(0xFF211308)).padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val dark = Dm.c.dark
                MandirDeities.ALL.forEach { d ->
                    val on = d.id == sel.id
                    Box(Modifier.background(if (on) (if (dark) Color(0xFFEED39F) else Color(0xFF8E1B10)) else Color(0xFF281508), RoundedCornerShape(50))
                        .border(1.dp, if (on) Color.Transparent else Color(0xFFD9A436), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 5.dp)) {
                        Tx(d.name, Dm.t.px(11.5f), color = if (on) (if (dark) Color(0xFF231105) else Color.White) else Color(0xFFFFE082), bold = true, maxLines = 1)
                    }
                }
            }
        }
    }
}
