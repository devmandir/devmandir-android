package preview

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.Density
import com.devmandir.app.panchang.AssetPanchangRepository
import com.devmandir.app.panchang.EventKind
import com.devmandir.app.panchang.PanchangRepository
import com.devmandir.app.panchang.folderOpener
import com.devmandir.app.ui.AppState
import com.devmandir.app.ui.DevMandirApp
import com.devmandir.app.ui.PTab
import com.devmandir.app.ui.Prefs
import com.devmandir.app.ui.Route
import com.devmandir.app.ui.Sheet
import com.devmandir.app.ui.Tab
import com.devmandir.app.ui.components.LocalDmImages
import com.devmandir.app.ui.theme.LocalDmFont
import java.io.ByteArrayInputStream
import java.io.File
import java.time.LocalDate
import javax.imageio.ImageIO

/*
 * Headless screenshots of the real UI with real data, at the prototype's screenshot size:
 * 360 x 780 dp at density 1.5 (540 x 1170 px).
 * args: fontsDir dataDir outDir imagesDir
 */

private const val W_DP = 360
private const val H_DP = 780
private const val DENSITY = 1.5f
private const val NAV_DP = 58

class MapPrefs(vararg init: Pair<String, String>) : Prefs {
    private val m = mutableMapOf(*init)
    override fun get(key: String) = m[key]
    override fun put(key: String, value: String?) { if (value == null) m.remove(key) else m[key] = value }
}

/** Defaults match the prototype's screenshots: Jammu, Sunday 22 November 2026, 13:36. */
class Shot(
    val name: String,
    val dark: Boolean = false,
    val full: Boolean = false,            // tall image of the whole scroll height
    val city: String = "jammu",
    val state: String = "JK",
    val today: LocalDate = LocalDate.of(2026, 11, 22),
    val now: Int = 13 * 60 + 36,
    val prefs: List<Pair<String, String>> = emptyList(),
    val fontScale: Float = 1f,           // the phone's own system font size (Settings > Display)
    val setup: AppState.(PanchangRepository) -> Unit = {},
)

fun main(args: Array<String>) {
    val fonts = File(args.getOrElse(0) { "fonts" })
    val data = File(args.getOrElse(1) { "/mnt/project-files/kundli-engine/app_data/assets/panchang" })
    val out = File(args.getOrElse(2) { "screenshots" }).apply { mkdirs() }
    val imagesDir = File(args.getOrElse(3) { "/mnt/project-files/devmandir-android/app/src/main/assets/ui" })
    PreviewDirs.images = imagesDir
    val family = FontFamily(
        Font("noto-deva-400", File(fonts, "NotoSansDevanagari-400.ttf").readBytes(), FontWeight.Normal),
        Font("noto-deva-700", File(fonts, "NotoSansDevanagari-700.ttf").readBytes(), FontWeight.Bold),
    )
    val cache = HashMap<String, ImageBitmap?>()
    val images: (String) -> ImageBitmap? = { name ->
        cache.getOrPut(name) {
            val f = File(imagesDir, name)
            if (!f.isFile) null
            // ImageIO can't read WebP; Skia (as on the phone) can.
            else if (name.endsWith(".webp")) org.jetbrains.skia.Image.makeFromEncoded(f.readBytes()).toComposeImageBitmap()
            else ImageIO.read(f)?.toComposeImageBitmap()
        }
    }
    val repo: PanchangRepository = AssetPanchangRepository(folderOpener(data))

    fun ekadashi(r: PanchangRepository, s: AppState) =
        r.events(s.cityId, LocalDate.of(2026, 11, 22), LocalDate.of(2027, 1, 31), s.stateCode)
            .firstOrNull { it.kind == EventKind.EKADASHI && it.parana != null }

    val shots = mutableListOf<Shot>()
    for (dark in listOf(false, true)) {
        val m = if (dark) "dark" else "light"
        shots += Shot("home_$m", dark)
        shots += Shot("home_${m}_full", dark, full = true)
        shots += Shot("panchang_$m", dark, setup = { tab = Tab.Panchang })
        shots += Shot("panchang_${m}_full", dark, full = true, setup = { tab = Tab.Panchang })
        shots += Shot("calendar_$m", dark, setup = { openMonth(today()) })
        shots += Shot("calendar_${m}_full", dark, full = true, setup = { openMonth(today()) })
        shots += Shot("festivals_$m", dark, setup = { openFestivals() })
        shots += Shot("settings_$m", dark, setup = { push(Route.Settings) })
        shots += Shot("drawer_$m", dark, setup = { drawerOpen = true })
        shots += Shot("chat_$m", dark, setup = { goTab(Tab.Chat) })
    }
    shots += listOf(
        Shot("choghadiya_light_full", full = true, setup = { tab = Tab.Panchang; panchangTab = PTab.CHOGHADIYA }),
        Shot("hora_light_full", full = true, setup = { tab = Tab.Panchang; panchangTab = PTab.HORA }),
        Shot("lagna_light_full", full = true, setup = { tab = Tab.Panchang; panchangTab = PTab.LAGNA }),
        Shot("rahukaal_light_full", full = true, setup = { tab = Tab.Panchang; panchangTab = PTab.RAHU }),
        Shot("panchak_light_full", full = true, setup = { tab = Tab.Panchang; panchangTab = PTab.PANCHAK }),
        Shot("bhadra_light_full", full = true, setup = { tab = Tab.Panchang; panchangTab = PTab.BHADRA }),
        Shot("doghati_light", setup = { tab = Tab.Panchang; panchangTab = PTab.DOGHATI }),
        Shot("festivals_light_full", full = true, setup = { openFestivals() }),
        Shot("event_sheet_light", setup = { r -> ekadashi(r, this)?.let { sheet = Sheet.Event(it) } }),
        Shot("soon_sheet_light", setup = { soon("कुंडली") }),
        Shot("mandir_light", setup = { goTab(Tab.Mandir) }),
        Shot("status_light", setup = { goTab(Tab.Status) }),
        Shot("city_picker_light", setup = { push(Route.CityPicker) }),
        Shot("home_textsize_aplusplus_light", prefs = listOf("text_size" to "2")),
        Shot("home_textsize_aplus_light_full", full = true, prefs = listOf("text_size" to "1")),
        Shot("home_textsize_aplusplus_light_full", full = true, prefs = listOf("text_size" to "2")),
        Shot("panchang_textsize_aplusplus_light", prefs = listOf("text_size" to "2"), setup = { tab = Tab.Panchang }),
        Shot("calendar_jan2027_tamilnadu_light_full", full = true, city = "chennai", state = "TN",
            setup = { openMonth(LocalDate.of(2027, 1, 1)) }),
    )
    shots += homeShots() + panchangShots() + jyotishShots() + mandirShots() + toolsShots() + brandShots()
    val only = System.getenv("SHOTS")?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
    for (s in shots) {
        if (only != null && only.none { s.name.startsWith(it) }) continue
        val prefs = MapPrefs("city_id" to s.city, "state_code" to s.state, "theme" to "system", *s.prefs.toTypedArray())
        val app = AppState(repo, prefs, { s.today }, { s.now }, { cb -> cb(com.devmandir.app.ui.LocResult.NoFix) },
            gocharText = { File(imagesDir.parentFile, "gochar.json").takeIf { it.isFile }?.readText() },
            muhuratListsText = { File(imagesDir.parentFile, "muhurat_checked.txt").takeIf { it.isFile }?.readText() },
            mandirText = { (System.getenv("TEMPLES")?.let { File(it) } ?: File(imagesDir.parentFile, "mandir/temples.json")).takeIf { it.isFile }?.readText() })
        com.devmandir.app.ui.area.mandir.PlatformPages.virtualMandir = null  // a shot sets its own (VmStage)
        com.devmandir.app.ui.registerAllPages()  // pages must exist before a shot opens one
        s.setup.invoke(app, repo)
        val hDp = if (s.full) 5200 else H_DP
        val audit = if (System.getenv("AUDIT") != null) LinkedHashMap<String, String>() else null
        if (audit != null) com.devmandir.app.ui.components.TextAudit.sink = { t, st, bold ->
            val at = Throwable().stackTrace.firstOrNull {
                it.className.startsWith("com.devmandir.app.ui") && it.fileName != "Common.kt"
            }?.let { "${it.fileName}:${it.lineNumber}" } ?: "Common.kt"
            val txt = t.replace('\n', ' ').replace('\t', ' ').take(40)
            val key = "$at|$txt"
            if (key !in audit) audit[key] = listOf(String.format("%.2f", st.fontSize.value), if (bold) "B" else "", at, txt).joinToString("\t")
        }
        val cuts = if (audit != null) LinkedHashSet<String>() else null
        if (cuts != null) com.devmandir.app.ui.components.TextAudit.cut = { t, how -> cuts += how + "\t" + t.replace('\n', ' ').take(60) }
        val bytes = renderPng(app, s.dark, family, images, hDp, s.fontScale)
        if (audit != null) {
            com.devmandir.app.ui.components.TextAudit.sink = null
            com.devmandir.app.ui.components.TextAudit.cut = null
            File(out, "audit").mkdirs()
            File(File(out, "audit"), s.name + ".tsv").writeText(audit.values.joinToString("\n"))
            if (cuts!!.isNotEmpty()) File(File(out, "audit"), s.name + ".cut").writeText(cuts.joinToString("\n"))
        }
        val png = if (s.full) cropTall(bytes) else bytes
        File(out, s.name + ".png").writeBytes(png)
        println("wrote ${s.name}.png")
    }
}

private fun renderPng(app: AppState, dark: Boolean, family: FontFamily, images: (String) -> ImageBitmap?, hDp: Int, fontScale: Float = 1f): ByteArray {
    val scene = ImageComposeScene((W_DP * DENSITY).toInt(), (hDp * DENSITY).toInt(), Density(DENSITY, fontScale)) {
        CompositionLocalProvider(LocalDmFont provides family, LocalDmImages provides images) {
            DevMandirApp(app, systemDark = dark)
        }
    }
    try {
        scene.render(0L)
        scene.render(100_000_000L)
        val img = scene.render(800_000_000L)
        return img.encodeToData()!!.bytes
    } finally {
        scene.close()
    }
}

/** Cuts the empty space between the end of the content and the bottom bar of a tall render. */
private fun cropTall(png: ByteArray): ByteArray {
    val img = ImageIO.read(ByteArrayInputStream(png))
    val w = img.width
    val h = img.height
    val nav = (NAV_DP * DENSITY).toInt() + 2   // + the bar's top line rounding
    val bg = img.getRGB(2, h - nav - 2)
    var last = h - nav - 1
    loop@ while (last > 0) {
        for (x in 0 until w) if (img.getRGB(x, last) != bg) break@loop
        last--
    }
    val minKeep = (H_DP * DENSITY).toInt() - nav
    val keep = minOf(maxOf(last + (24 * DENSITY).toInt(), minKeep), h - nav)
    val outH = keep + nav
    val o = java.awt.image.BufferedImage(w, outH, java.awt.image.BufferedImage.TYPE_INT_ARGB)
    val g = o.createGraphics()
    g.drawImage(img.getSubimage(0, 0, w, keep), 0, 0, null)
    g.drawImage(img.getSubimage(0, h - nav, w, nav), 0, keep, null)
    g.dispose()
    val bos = java.io.ByteArrayOutputStream()
    ImageIO.write(o, "png", bos)
    return bos.toByteArray()
}
