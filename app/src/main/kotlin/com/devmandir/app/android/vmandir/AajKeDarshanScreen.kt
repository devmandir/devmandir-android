package com.devmandir.app.android.vmandir

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devmandir.app.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class DarshanModalSheet {
    NONE,
    SHRINE_SELECTOR,
    BHAKTI_REELS,
    PANCHANG_QUICK,
    BHAJAN_PLAYER,
    CHADHAVA_TRAY,
    TEMPLE_DIRECTORY
}

private data class DarshanDeityOption(
    val id: String,
    val nameHi: String,
    val nameEn: String,
    val mantraHi: String,
    val aartiTitleHi: String,
    val accentColor: Color,
    val imageResId: Int? = null
)

private val darshanDeities = listOf(
    DarshanDeityOption(
        id = "naina_devi",
        nameHi = "श्री नैना देवी",
        nameEn = "Shri Naina Devi",
        mantraHi = "॥ ॐ जयंती मंगला काली भद्रकाली कपालिनी ॥",
        aartiTitleHi = "श्री नैना देवी जी की आरती — जय नैना मैया",
        accentColor = Color(0xFFFFB300)
    ),
    DarshanDeityOption(
        id = "durga_maa",
        nameHi = "दुर्गा माँ",
        nameEn = "Maa Durga",
        mantraHi = "॥ सर्वमंगल मांगल्ये शिवे सर्वार्थ साधिके ॥",
        aartiTitleHi = "जय अम्बे गौरी, मैया जय श्यामा गौरी",
        accentColor = Color(0xFFFF5722)
    ),
    DarshanDeityOption(
        id = "divya_darshan",
        nameHi = "दैनिक दिव्य दर्शन",
        nameEn = "Daily Divya Darshan",
        mantraHi = "॥ ॐ सर्वे भवन्तु सुखिनः सर्वे सन्तु निरामयाः ॥",
        aartiTitleHi = "ॐ जय जगदीश हरे, स्वामी जय जगदीश हरे",
        accentColor = Color(0xFFE040FB)
    ),
    DarshanDeityOption(
        id = "lakshmi_maa",
        nameHi = "लक्ष्मी माँ",
        nameEn = "Maa Lakshmi",
        mantraHi = "॥ ॐ श्रीं ह्रीं श्रीं कमले कमलालये प्रसीद प्रसीद ॥",
        aartiTitleHi = "ॐ जय लक्ष्मी माता, मैया जय लक्ष्मी माता",
        accentColor = Color(0xFFFFD54F)
    ),
    DarshanDeityOption(
        id = "kashi_vishwanath",
        nameHi = "काशी विश्वनाथ",
        nameEn = "Kashi Vishwanath",
        mantraHi = "॥ ॐ नमः शिवाय • हर हर महादेव शम्भो ॥",
        aartiTitleHi = "ॐ जय शिव ओंकारा, स्वामी जय शिव ओंकारा",
        accentColor = Color(0xFFFFAB40)
    ),
    DarshanDeityOption(
        id = "ayodhya_ram",
        nameHi = "श्री राम मंदिर अयोध्या",
        nameEn = "Shri Ram Mandir Ayodhya",
        mantraHi = "॥ श्री राम जय राम जय जय राम ॥",
        aartiTitleHi = "श्री रामचन्द्र कृपालु भजु मन हरण भवभय दारुणम्",
        accentColor = Color(0xFFFF7043)
    )
)

@Composable
fun AajKeDarshanScreen(
    uiState: DevMandirUiState,
    viewModel: DevMandirViewModel
) {
    BackHandler {
        if (uiState.activeSubScreen == SubScreen.AAJ_KE_DARSHAN) {
            viewModel.navigateBack()
        } else {
            viewModel.selectTab(BottomNavTab.TODAY)
        }
    }

    val context = LocalContext.current
    val lang = uiState.language

    // Interactive states
    var selectedDeity by remember { mutableStateOf(darshanDeities.first()) }
    var isAartiActive by remember { mutableStateOf(false) }
    var isFlowerShowerActive by remember { mutableStateOf(false) }
    var isShankhWaveActive by remember { mutableStateOf(false) }
    var leftBellTrigger by remember { mutableIntStateOf(0) }
    var rightBellTrigger by remember { mutableIntStateOf(0) }
    var activeChadhavaLabel by remember { mutableStateOf<String?>(null) }
    var activeModal by remember { mutableStateOf(DarshanModalSheet.NONE) }
    var isBhajanPlaying by remember { mutableStateOf(false) }

    // Manual drag offset for the Puja Thali
    var thaliDragOffset by remember { mutableStateOf(Offset.Zero) }
    var isDraggingThali by remember { mutableStateOf(false) }

    // Left & Right Bell Pendulum Swing Animations
    val leftBellAngle = remember { Animatable(0f) }
    val rightBellAngle = remember { Animatable(0f) }

    LaunchedEffect(leftBellTrigger) {
        if (leftBellTrigger > 0) {
            for (swing in listOf(22f, -18f, 14f, -10f, 6f, -3f, 0f)) {
                leftBellAngle.animateTo(swing, tween(135, easing = FastOutSlowInEasing))
            }
        }
    }

    LaunchedEffect(rightBellTrigger) {
        if (rightBellTrigger > 0) {
            for (swing in listOf(-22f, 18f, -14f, 10f, -6f, 3f, 0f)) {
                rightBellAngle.animateTo(swing, tween(135, easing = FastOutSlowInEasing))
            }
        }
    }

    // Flower shower: a clock from the moment it starts; it stops once the last flower has landed.
    var showerT by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isFlowerShowerActive) {
        if (isFlowerShowerActive) {
            val t0 = withFrameNanos { it }
            showerT = 0f
            while (showerT < 6.4f) {
                showerT = (withFrameNanos { it } - t0) / 1e9f
            }
            isFlowerShowerActive = false
        }
    }

    // Aarti: while it runs the bell rings every 4 seconds (only with the temple sound on); it ends by itself after 3 minutes.
    LaunchedEffect(isAartiActive) {
        if (isAartiActive) {
            var t = 0
            while (t < 180) {
                delay(4000); t += 4
                if (SacredSoundEngine.soundOn) SacredSoundEngine.playTempleBell(context)
            }
            isAartiActive = false
        }
    }

    // Auto-stop Shankh visual wave after 3.2 seconds
    LaunchedEffect(isShankhWaveActive) {
        if (isShankhWaveActive) {
            delay(3200)
            isShankhWaveActive = false
        }
    }

    // Continuous animations for Aarti orbit, petals, and Shankh waves
    val infiniteTransition = rememberInfiniteTransition(label = "pixel_darshan_anim")
    val aartiOrbitPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aarti_orbit"
    )
    val petalFallPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "petal_fall"
    )
    val auraPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_pulse"
    )

    // Root container inside the unified Scaffold (NO top header on this screen; only bottom footer)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF211308))
            .testTag("aaj_ke_darshan_screen")
    ) {
        // Main Sanctum Stage Area — crops darshan_base_stage to origY = 246..1955 (1709 px high)
        // so the golden temple arch starts at the top and the bottom bar sits cleanly below the stage without overlapping!
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(0.dp))
        ) {
            val stageW = maxWidth
            val stageH = maxHeight
            val density = LocalDensity.current
            val stageWPx = with(density) { stageW.toPx() }
            val stageHPx = with(density) { stageH.toPx() }

            // 1. Base Stage Image (1080x1700 — starts directly with the Golden Temple Arch and ends cleanly above the Aarti strip with the small-icons row removed)
            Image(
                painter = painterResource(id = R.drawable.darshan_base_stage),
                contentDescription = "Dev Mandir Sanctum Stage",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )

            // 2. Central Sanctum Deity Image Area (Fix 14: image area itself stays clean and blank when no deity image is set; shloka sits BELOW the image area)
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = stageH * 0.145f)
                    .size(width = stageW * 0.62f, height = stageH * 0.47f)
                    .testTag("darshan_deity_image_area")
            ) {
                if (selectedDeity.imageResId != null) {
                    Image(
                        painter = painterResource(id = selectedDeity.imageResId!!),
                        contentDescription = selectedDeity.nameHi,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // 2B. Shloka Box Positioned BELOW the Deity Image Area (Fix 14)
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = stageH * 0.635f)
            ) {
                // v2.5 §3.2 re-applied (v12): no close callback — the shloka
                // card is ALWAYS visible below the image area; there is no
                // close affordance.
                DivineSanctumShlokaCard(
                    deity = selectedDeity,
                    activeChadhavaLabel = activeChadhavaLabel
                )
            }

            // 2C. अखंड ज्योति: two lit diyas at the deity's feet while it burns
            if (viewModel.jyotiLit) {
                com.devmandir.app.ui.area.mandir.JyotiDiya(
                    Modifier
                        .offset(x = stageW * (225f / 1080f), y = stageH * (900f / 1700f))
                        .size(width = stageW * (120f / 1080f), height = stageH * (150f / 1700f))
                        .testTag("darshan_jyoti_left")
                )
                com.devmandir.app.ui.area.mandir.JyotiDiya(
                    Modifier
                        .offset(x = stageW * (735f / 1080f), y = stageH * (900f / 1700f))
                        .size(width = stageW * (120f / 1080f), height = stageH * (150f / 1700f))
                        .testTag("darshan_jyoti_right")
                )
            }

            // 3. Sacred Effects Canvas (Shankh golden sound waves, Aarti glow trail, falling Marigold & Rose flowers)
            if (isFlowerShowerActive || isShankhWaveActive || isAartiActive) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Shankh Concentric Golden Sound Waves
                    if (isShankhWaveActive) {
                        for (ring in 1..4) {
                            val r = (w * 0.10f * ring * auraPulse)
                            drawCircle(
                                color = Color(0xFFFFD54F).copy(alpha = (0.45f / ring).coerceIn(0f, 1f)),
                                radius = r,
                                center = Offset(w * 0.50f, h * 0.38f),
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }
                    }

                    // Falling marigold (गेंदा) flowers and loose rose (गुलाब) petals: each one has its own
                    // start, speed, size, sway and spin, fades in at the arch and out near the floor.
                    if (isFlowerShowerActive) {
                        val t = showerT
                        for (i in 0 until 34) {
                            fun rnd(k: Int): Float { val x = sin((i * 12.9898f + k * 78.233f)) * 43758.547f; return x - kotlin.math.floor(x) }
                            val start = rnd(1) * 2.6f
                            val dur = 2.6f + rnd(2) * 1.6f
                            val p = (t - start) / dur
                            if (p <= 0f || p >= 1f) continue
                            val baseX = w * (0.10f + rnd(3) * 0.80f)
                            val swayAmp = w * (0.025f + rnd(4) * 0.04f)
                            val fx = baseX + sin(p * (5f + rnd(5) * 4f) + i) * swayAmp
                            val fy = h * (0.06f + p * p * 0.25f + p * 0.62f)     // eases in like something light starting to fall
                            val alpha = (minOf(p / 0.12f, (1f - p) / 0.18f, 1f)).coerceIn(0f, 1f)
                            val spin = rnd(6) * 360f + p * (rnd(7) * 2f - 1f) * 540f
                            val tilt = 0.55f + 0.45f * kotlin.math.abs(cos(p * 7f + i))   // turning in the air
                            if (i % 3 != 2) {
                                // marigold: two rings of ruffled petals around a darker centre
                                val r = (9f + rnd(8) * 7f) * density.density / 2.6f
                                val orange = if (i % 2 == 0) Color(0xFFFF8F00) else Color(0xFFFFB300)
                                val deep = if (i % 2 == 0) Color(0xFFE65100) else Color(0xFFFF8F00)
                                rotate(spin, Offset(fx, fy)) {
                                    scale(1f, tilt, Offset(fx, fy)) {
                                        for (ring in 0..1) {
                                            val n = if (ring == 0) 12 else 9
                                            val rr = r * (if (ring == 0) 1f else 0.62f)
                                            for (k in 0 until n) {
                                                val a = (k * 360f / n + ring * 17f) * (PI.toFloat() / 180f)
                                                val cx = fx + cos(a) * rr * 0.62f
                                                val cy = fy + sin(a) * rr * 0.62f
                                                rotate(k * 360f / n + ring * 17f, Offset(cx, cy)) {
                                                    drawOval(
                                                        color = (if (ring == 0) deep else orange).copy(alpha = alpha),
                                                        topLeft = Offset(cx - rr * 0.42f, cy - rr * 0.26f),
                                                        size = androidx.compose.ui.geometry.Size(rr * 0.84f, rr * 0.52f)
                                                    )
                                                }
                                            }
                                        }
                                        drawCircle(Color(0xFFBF360C).copy(alpha = alpha), r * 0.22f, Offset(fx, fy))
                                    }
                                }
                            } else {
                                // loose rose petal: a soft rounded petal with a lighter edge
                                val r = (8f + rnd(9) * 6f) * density.density / 2.6f
                                val rose = if (rnd(10) > 0.5f) Color(0xFFC2185B) else Color(0xFFD81B60)
                                rotate(spin, Offset(fx, fy)) {
                                    scale(1f, tilt, Offset(fx, fy)) {
                                        drawOval(rose.copy(alpha = alpha), Offset(fx - r, fy - r * 0.8f), androidx.compose.ui.geometry.Size(r * 2f, r * 1.6f))
                                        drawOval(Color(0xFFF48FB1).copy(alpha = alpha * 0.55f), Offset(fx - r * 0.6f, fy - r * 0.7f), androidx.compose.ui.geometry.Size(r * 1.2f, r * 0.7f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Left Hanging Brass Bell Sprite (`darshan_bell_left`) hanging cleanly BELOW the golden arch loops (y = 199 / 1700)
            Image(
                painter = painterResource(id = R.drawable.darshan_bell_left),
                contentDescription = "Left Temple Bell",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .offset(
                        x = stageW * (38f / 1080f),
                        y = stageH * (199f / 1700f)
                    )
                    .size(
                        width = stageW * (148f / 1080f),
                        height = stageH * (296f / 1700f)
                    )
                    .graphicsLayer {
                        rotationZ = leftBellAngle.value
                        transformOrigin = TransformOrigin(0.5f, 0f)
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        leftBellTrigger++
                        SacredSoundEngine.playTempleBell(context)
                    }
                    .testTag("darshan_left_bell")
            )

            // 5. Right Hanging Brass Bell Sprite (`darshan_bell_right`) hanging cleanly BELOW the golden arch loops
            Image(
                painter = painterResource(id = R.drawable.darshan_bell_right),
                contentDescription = "Right Temple Bell",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .offset(
                        x = stageW * (894f / 1080f),
                        y = stageH * (199f / 1700f)
                    )
                    .size(
                        width = stageW * (148f / 1080f),
                        height = stageH * (296f / 1700f)
                    )
                    .graphicsLayer {
                        rotationZ = rightBellAngle.value
                        transformOrigin = TransformOrigin(0.5f, 0f)
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        rightBellTrigger++
                        SacredSoundEngine.playTempleBell(context)
                    }
                    .testTag("darshan_right_bell")
            )

            // 6. Ornate 3D Puja Thali Sprite (`darshan_puja_thali` — Fix 16: flame & mouth face inward/upward toward the deity)
            val restLeftPx = stageWPx * (345f / 1080f)
            val restTopPx = stageHPx * (1425f / 1700f)
            val thaliWidthDp = stageW * (394f / 1080f)
            val thaliHeightDp = stageH * (230f / 1700f)

            val currentThaliOffsetPx = if (isDraggingThali || thaliDragOffset != Offset.Zero) {
                Offset(restLeftPx + thaliDragOffset.x, restTopPx + thaliDragOffset.y)
            } else if (isAartiActive) {
                val centerStageX = stageWPx * (345f / 1080f) + cos(aartiOrbitPhase) * (stageWPx * 0.20f)
                val centerStageY = (stageHPx * 0.38f) + sin(aartiOrbitPhase) * (stageHPx * 0.16f)
                Offset(centerStageX, centerStageY)
            } else {
                Offset(restLeftPx, restTopPx)
            }

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            currentThaliOffsetPx.x.roundToInt(),
                            currentThaliOffsetPx.y.roundToInt()
                        )
                    }
                    .size(width = thaliWidthDp, height = thaliHeightDp)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = {
                                isDraggingThali = true
                                SacredSoundEngine.playTempleBell(context)
                            },
                            onDragEnd = {
                                isDraggingThali = false
                                thaliDragOffset = Offset.Zero
                            },
                            onDragCancel = {
                                isDraggingThali = false
                                thaliDragOffset = Offset.Zero
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                thaliDragOffset += dragAmount
                            }
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        isAartiActive = !isAartiActive
                        if (isAartiActive) {
                            SacredSoundEngine.playTempleBell(context)
                        }
                    }
                    .testTag("darshan_puja_thali")
            ) {
                if (isAartiActive || isDraggingThali) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFD54F).copy(alpha = 0.55f),
                                    Color(0xFFFF6F00).copy(alpha = 0.20f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.5f, size.height * 0.22f),
                                radius = size.width * 0.65f * auraPulse
                            )
                        )
                    }
                }
                Image(
                    painter = painterResource(id = R.drawable.darshan_puja_thali),
                    contentDescription = "Puja Thali",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 7. Interactive Side Action Buttons on the Stage (exact coordinates on 1080x1700 darshan_base_stage.png)
            // Left Column Button 1: "आरती" (y = 757..938)
            Box(
                modifier = Modifier
                    .offset(x = stageW * (15f / 1080f), y = stageH * (745f / 1700f))
                    .size(width = stageW * (195f / 1080f), height = stageH * (205f / 1700f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        isAartiActive = !isAartiActive
                        SacredSoundEngine.playTempleBell(context)
                    }
                    .testTag("darshan_btn_aarti")
            )

            // Left Column Button 2: "फूल" (y = 999..1189)
            Box(
                modifier = Modifier
                    .offset(x = stageW * (15f / 1080f), y = stageH * (985f / 1700f))
                    .size(width = stageW * (195f / 1080f), height = stageH * (210f / 1700f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        isFlowerShowerActive = true
                        SacredSoundEngine.playRudrakshaClick(context)
                    }
                    .testTag("darshan_btn_phool")
            )

            // Left Column Button 3: "शंख" (y = 1241..1423)
            Box(
                modifier = Modifier
                    .offset(x = stageW * (15f / 1080f), y = stageH * (1230f / 1700f))
                    .size(width = stageW * (195f / 1080f), height = stageH * (205f / 1700f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        isShankhWaveActive = true
                        SacredSoundEngine.playShankhNaad(context)
                    }
                    .testTag("darshan_btn_shankh")
            )

            // Left Column Button 4: "पंचांग" (Fix 15b: exact y = 1483..1664 hit-box opens Quick Panchang popup immediately)
            Box(
                modifier = Modifier
                    .offset(x = stageW * (10f / 1080f), y = stageH * (1465f / 1700f))
                    .size(width = stageW * (210f / 1080f), height = stageH * (225f / 1700f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        SacredSoundEngine.playTempleBell(context)
                        activeModal = DarshanModalSheet.PANCHANG_QUICK
                    }
                    .testTag("darshan_btn_panchang")
            )

            // Right Side Button: "भजन" (Fix 15a: music note drawn on medallion at x=877..1030, y=1464..1664)
            Box(
                modifier = Modifier
                    .offset(x = stageW * (850f / 1080f), y = stageH * (1450f / 1700f))
                    .size(width = stageW * (215f / 1080f), height = stageH * (235f / 1700f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        SacredSoundEngine.playTempleBell(context)
                        viewModel.openBhajan(selectedDeity.id)
                    }
                    .testTag("darshan_btn_bhajan")
            )

            // Right Side Button: "ज्योति" (अखंड ज्योति), drawn like the stage's own buttons, above भजन.
            // Once lit it stays lit (also after the app is closed) and counts its days.
            com.devmandir.app.ui.area.mandir.JyotiMedallion(
                lit = viewModel.jyotiLit,
                modifier = Modifier
                    .offset(x = stageW * (862f / 1080f), y = stageH * (1225f / 1700f))
                    .size(width = stageW * (196f / 1080f), height = stageH * (210f / 1700f))
            ) {
                SacredSoundEngine.playTempleBell(context)
                viewModel.openJyoti()
            }

            // Speaker button (top right, below the status bar): temple sounds on / off, off by default.
            val soundOn = viewModel.soundOn
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 8.dp, end = 12.dp)
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0x99000000))
                    .border(1.5.dp, Color(0xFFD9A436), CircleShape)
                    .clickable { viewModel.toggleSound(); if (viewModel.soundOn) SacredSoundEngine.playTempleBell(context) }
                    .testTag("darshan_sound"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (soundOn) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = if (soundOn) "आवाज़ बंद करें" else "आवाज़ चालू करें",
                    tint = Color(0xFFFFD54F),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // 8. Bottom Temple Toggle Chips Row directly above the footer (all chips 11.5sp)
        val isDarkTheme = DevMandirTheme.colors.isDark
        androidx.compose.foundation.lazy.LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF211308))
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("darshan_top_temple_chips_row"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(
                items = darshanDeities,
                key = { it.id }
            ) { deityChip ->
                val isSelected = selectedDeity.id == deityChip.id
                val selectedBg = if (isDarkTheme) Color(0xFFEED39F) else KumkumMaroon
                val selectedText = if (isDarkTheme) Color(0xFF231105) else Color.White
                Surface(
                    onClick = {
                        selectedDeity = deityChip
                        SacredSoundEngine.playTempleBell(context)
                    },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) selectedBg else Color(0xFF281508),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) selectedBg else Color(0xFFD9A436)
                    ),
                    modifier = Modifier.testTag("darshan_chip_${deityChip.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = selectedText,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = if (lang == AppLanguage.HINDI) deityChip.nameHi else deityChip.nameEn,
                            color = if (isSelected) selectedText else Color(0xFFFFE082),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
            item(key = "all_temples_selector_chip") {
                Surface(
                    onClick = { activeModal = DarshanModalSheet.SHRINE_SELECTOR },
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF3E1F0D),
                    border = BorderStroke(1.dp, Color(0xFFFFD54F)),
                    modifier = Modifier.testTag("darshan_shrine_pill_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TempleHindu,
                            contentDescription = null,
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (lang == AppLanguage.HINDI) "सभी मंदिर" else "All Temples",
                            color = Color(0xFFFFE082),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    // Modal Sheets for Shrine Selector, Bhakti Reels, Quick Panchang, Bhajan Player, Chadhava & Temple Directory
    if (activeModal != DarshanModalSheet.NONE) {
        DarshanInteractiveModal(
            modal = activeModal,
            uiState = uiState,
            selectedDeity = selectedDeity,
            isBhajanPlaying = isBhajanPlaying,
            onSelectDeity = { deity ->
                selectedDeity = deity
                SacredSoundEngine.playTempleBell(context)
                activeModal = DarshanModalSheet.NONE
            },
            onOfferChadhava = { chadhavaName ->
                activeChadhavaLabel = chadhavaName
                isFlowerShowerActive = true
                SacredSoundEngine.playTempleBell(context)
                activeModal = DarshanModalSheet.NONE
            },
            onToggleBhajan = {
                isBhajanPlaying = !isBhajanPlaying
                if (isBhajanPlaying) SacredSoundEngine.playTempleBell(context)
            },
            onOpenFullPanchang = {
                activeModal = DarshanModalSheet.NONE
                viewModel.openFullPanchang()
            },
            onOpenTempleDetail = { templeId ->
                activeModal = DarshanModalSheet.NONE
                viewModel.openTempleDetail(templeId)
            },
            onDismiss = { activeModal = DarshanModalSheet.NONE }
        )
    }
}

@Composable
private fun DivineSanctumShlokaCard(
    deity: DarshanDeityOption,
    activeChadhavaLabel: String?
) {
    // v2.5 §3.2 re-applied (v12): the card is display-only — v12 still
    // ships a Surface click handler here that closes the overlay, but the
    // overlay is ALWAYS visible and the close is dead, so no click
    // handler and no close param.
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF3E1F0D).copy(alpha = 0.94f),
        border = BorderStroke(1.2.dp, Color(0xFFD9A436)),
        modifier = Modifier
            .widthIn(max = 260.dp)
            .padding(horizontal = 16.dp)
            .testTag("darshan_shloka_below_image")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = deity.nameHi,
                color = Color(0xFFFFE082),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = activeChadhavaLabel ?: deity.mantraHi,
                color = Color.White.copy(alpha = 0.92f),
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = deity.aartiTitleHi,
                color = Color(0xFFFFCC80),
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DarshanInteractiveModal(
    modal: DarshanModalSheet,
    uiState: DevMandirUiState,
    selectedDeity: DarshanDeityOption,
    isBhajanPlaying: Boolean,
    onSelectDeity: (DarshanDeityOption) -> Unit,
    onOfferChadhava: (String) -> Unit,
    onToggleBhajan: () -> Unit,
    onOpenFullPanchang: () -> Unit,
    onOpenTempleDetail: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = DevMandirTheme.colors
    val lang = uiState.language
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF281508),
        tonalElevation = 8.dp,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = when (modal) {
                        DarshanModalSheet.SHRINE_SELECTOR -> "श्री दरबार एवं गर्भगृह दर्शन चुनें"
                        DarshanModalSheet.BHAKTI_REELS -> "भक्ति रील्स एवं दैनिक दर्शन शॉर्ट्स"
                        DarshanModalSheet.PANCHANG_QUICK -> "आज का पंचांग एवं शुभ मुहूर्त"
                        DarshanModalSheet.BHAJAN_PLAYER -> "भजन एवं आरती संग्रह"
                        DarshanModalSheet.CHADHAVA_TRAY -> "पावन चढ़ावा एवं भेंट अर्पित करें"
                        DarshanModalSheet.TEMPLE_DIRECTORY -> "मंदिर दरबार एवं भारत के प्रमुख तीर्थ"
                        DarshanModalSheet.NONE -> ""
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFFFE082),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            when (modal) {
                DarshanModalSheet.SHRINE_SELECTOR -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "गर्भगृह दर्शन के लिए अपना इष्ट दरबार चुनें (श्री नैना देवी डिफ़ॉल्ट रूप से स्क्रीनशॉट के समान सेट है):",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFE6C896)
                        )
                        darshanDeities.forEach { d ->
                            val isSel = d.id == selectedDeity.id
                            Surface(
                                onClick = { onSelectDeity(d) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) Color(0xFF4E2A10) else Color(0xFF1B0A00),
                                border = BorderStroke(1.dp, if (isSel) Color(0xFFFFD54F) else Color(0xFF5D3A1A)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${d.nameHi} (${d.nameEn})",
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = d.mantraHi,
                                            color = Color(0xFFE6C896),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                    if (isSel) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFFFFD54F)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                DarshanModalSheet.BHAKTI_REELS -> {
                    val reels = listOf(
                        "🎬 श्री नैना देवी प्रातः श्रृंगार एवं मंगला आरती दर्शन (0:45)",
                        "🎬 काशी विश्वनाथ सप्तर्षि आरती एवं शंखनाद (1:10)",
                        "🎬 अयोध्या श्री राम लला दिव्य सूर्य तिलक दर्शन (0:55)",
                        "🎬 माँ दुर्गा 108 नाम महा-मंत्र एवं पुष्प वर्षा (1:20)"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        reels.forEach { item ->
                            Surface(
                                onClick = {
                                    SacredSoundEngine.playTempleBell(context)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF1B0A00),
                                border = BorderStroke(1.dp, Color(0xFF7A4B22)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayCircleFilled,
                                        contentDescription = null,
                                        tint = Color(0xFFFF5252)
                                    )
                                    Text(
                                        text = item,
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }

                DarshanModalSheet.PANCHANG_QUICK -> {
                    val panchang = remember(uiState.selectedDate, uiState.selectedCity) {
                        PanchangEngine.calculatePanchang(uiState.selectedDate, uiState.selectedCity, uiState.currentTime)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${panchang.city.displayName(lang)} • ${panchang.varaName.get(lang)}",
                            color = Color(0xFFE6C896),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1B0A00),
                            border = BorderStroke(1.dp, Color(0xFFD9A436)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("• तिथि: ${panchang.paksha.hi} ${panchang.tithiName.hi} (${panchang.tithiEndTime} तक)", color = Color.White)
                                Text("• नक्षत्र: ${panchang.nakshatraName.hi} (${panchang.nakshatraEndTime} तक)", color = Color.White)
                                Text("• योग: ${panchang.yogaName.hi} • करण: ${panchang.karanaName.hi}", color = Color.White)
                                Text("• सूर्योदय: ${panchang.sunrise} • सूर्यास्त: ${panchang.sunset}", color = Color(0xFFFFE082))
                                Text("• अभिजीत मुहूर्त: ${panchang.shubhKaals.getOrNull(1)?.timeWindow ?: "—"}", color = Color(0xFF81C784))
                                Text("• राहुकाल: ${panchang.ashubhKaals.firstOrNull()?.timeWindow ?: "—"}", color = Color(0xFFFF8A80))
                            }
                        }
                        Button(
                            onClick = onOpenFullPanchang,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD44500)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("संपूर्ण विस्तृत पंचांग खोलें", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                DarshanModalSheet.BHAJAN_PLAYER -> {
                    val bhajans = listOf(
                        "🎵 श्री नैना देवी आरती — जय नैना मैया",
                        "🎵 जय अम्बे गौरी, मैया जय श्यामा गौरी",
                        "🎵 ॐ जय जगदीश हरे, स्वामी जय जगदीश हरे",
                        "🎵 ॐ जय लक्ष्मी माता, मैया जय लक्ष्मी माता",
                        "🎵 अच्युतम् केशवम् कृष्ण दामोदरम्"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        bhajans.forEach { b ->
                            Surface(
                                onClick = {
                                    onToggleBhajan()
                                    SacredSoundEngine.playTempleBell(context)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF1B0A00),
                                border = BorderStroke(1.dp, Color(0xFF7A4B22)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = b,
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = if (isBhajanPlaying) Icons.Rounded.VolumeUp else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD54F)
                                    )
                                }
                            }
                        }
                    }
                }

                DarshanModalSheet.CHADHAVA_TRAY -> {
                    val offerings = listOf(
                        "🌺 लाल चुनरी एवं सुहाग श्रृंगार अर्पण",
                        "🥥 श्रीफल (नारियल) एवं कलावा भेंट",
                        "🌼 गेंदा एवं गुलाब पुष्प माला अर्पण",
                        "🪔 अखंड घी ज्योति दीपदान",
                        "🍯 पंचामृत, हलवा एवं मेवा महाप्रसाद"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        offerings.forEach { item ->
                            Surface(
                                onClick = { onOfferChadhava("अर्पित: $item") },
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF1B0A00),
                                border = BorderStroke(1.dp, Color(0xFFD9A436)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "अर्पित करें",
                                        color = Color(0xFFFFD54F),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }

                DarshanModalSheet.TEMPLE_DIRECTORY -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "भारत के सत्यापित प्रमुख मंदिर एवं ज्योतिर्लिंग विवरण:",
                            color = Color(0xFFE6C896),
                            style = MaterialTheme.typography.labelMedium
                        )
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 300.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(TempleRepository.temples, key = { it.id }) { temple ->
                                Surface(
                                    onClick = { onOpenTempleDetail(temple.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF1B0A00),
                                    border = BorderStroke(1.dp, Color(0xFF7A4B22)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = temple.name.get(lang),
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${temple.city.get(lang)}, ${temple.state.get(lang)}",
                                                color = Color(0xFFE6C896),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = null,
                                            tint = Color(0xFFFFD54F)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                DarshanModalSheet.NONE -> {}
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("बंद करें", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
            }
        }
    )
}
