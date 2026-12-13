package com.devmandir.app.android.vmandir

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.devmandir.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/**
 * Sacred Sound Engine for authentic Temple Bell (Ghanti), Shankh (Conch), layered Aarti sound,
 * and Rudraksha Mala click. Plays bundled raw audio assets via MediaPlayer guarded by try/catch.
 */
object SacredSoundEngine {
    private val scope = CoroutineScope(Dispatchers.Default)

    fun playTempleBell(context: Context) {
        triggerHaptic(context, 45)
        try {
            val mp = MediaPlayer.create(context.applicationContext, R.raw.temple_bell)
            if (mp != null) {
                mp.setOnCompletionListener { player ->
                    try {
                        player.release()
                    } catch (_: Exception) {
                    }
                }
                mp.setOnErrorListener { player, _, _ ->
                    try {
                        player.release()
                    } catch (_: Exception) {
                    }
                    true
                }
                mp.start()
            }
        } catch (_: Exception) {
        }
    }

    fun playShankhNaad(context: Context) {
        triggerHaptic(context, 80)
        try {
            val mp = MediaPlayer.create(context.applicationContext, R.raw.shankh)
            if (mp != null) {
                mp.setOnCompletionListener { player ->
                    try {
                        player.release()
                    } catch (_: Exception) {
                    }
                }
                mp.setOnErrorListener { player, _, _ ->
                    try {
                        player.release()
                    } catch (_: Exception) {
                    }
                    true
                }
                mp.start()
            }
        } catch (_: Exception) {
        }
    }

    fun playAartiSound(context: Context) {
        playTempleBell(context)
        playShankhNaad(context)
    }

    fun playRudrakshaClick(context: Context) {
        triggerHaptic(context, 20)
        scope.launch {
            try {
                val sampleRate = 22050
                val numSamples = (sampleRate * 0.06).toInt()
                val pcm = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-55.0 * t)
                    val wave = 0.7 * sin(2.0 * PI * 340.0 * t) + 0.3 * sin(2.0 * PI * 680.0 * t)
                    pcm[i] = (wave * env * Short.MAX_VALUE * 0.6).toInt().toShort()
                }
                playPcmBuffer(pcm, sampleRate)
            } catch (_: Exception) {
            }
        }
    }

    private fun playPcmBuffer(pcm: ShortArray, sampleRate: Int) {
        val byteSize = pcm.size * 2
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(byteSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(pcm, 0, pcm.size)
        track.play()
    }

    fun triggerHaptic(context: Context, durationMs: Long) {
        try {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {
        }
    }
}

/**
 * 1. Interactive Digital Garbhagriha & Live Puja Thali Card:
 * Allows the user to light the sacred Diya, ring the Temple Bell,
 * blow the Shankh, shower Pushpanjali flowers, and perform Circular Aarti.
 */
@Composable
fun InteractiveSanctumCard(
    language: AppLanguage,
    varaDevata: String,
    dailyMantra: String,
    onAartiCompleted: () -> Unit,
    modifier: Modifier = Modifier,
    imageUrl: String? = "android.resource://com.devmandir.app/drawable/darshan_base_stage"
) {
    val context = LocalContext.current
    val colors = DevMandirTheme.colors

    var isDiyaLit by remember { mutableStateOf(false) }
    var isAartiRotating by remember { mutableStateOf(false) }
    var bellSwingTrigger by remember { mutableIntStateOf(0) }
    var flowerShowerTrigger by remember { mutableIntStateOf(0) }
    var shankhRippleTrigger by remember { mutableIntStateOf(0) }
    var punyaCount by remember { mutableIntStateOf(11) }
    var imageLoadError by remember(imageUrl) { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "sanctum_anim")
    val flameFlicker by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_flicker"
    )
    val aartiAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aarti_orbit"
    )

    val flowerProgress = remember { Animatable(0f) }
    LaunchedEffect(flowerShowerTrigger) {
        if (flowerShowerTrigger > 0) {
            flowerProgress.snapTo(0f)
            flowerProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2200, easing = LinearOutSlowInEasing)
            )
        }
    }

    val bellAngle = remember { Animatable(0f) }
    LaunchedEffect(bellSwingTrigger) {
        if (bellSwingTrigger > 0) {
            bellAngle.animateTo(22f, tween(90))
            bellAngle.animateTo(-20f, tween(110))
            bellAngle.animateTo(14f, tween(100))
            bellAngle.animateTo(-10f, tween(100))
            bellAngle.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    LaunchedEffect(isAartiRotating) {
        if (isAartiRotating) {
            delay(6400)
            isAartiRotating = false
            onAartiCompleted()
        }
    }

    DevMandirCard(
        modifier = modifier.testTag("interactive_sanctum_card"),
        title = if (language == AppLanguage.HINDI) "डिजिटल गर्भगृह • नित्य दर्शन व आरती थाली" else "Digital Garbhagriha • Live Darshan & Aarti",
        subtitle = if (language == AppLanguage.HINDI) "आज के आराध्य: $varaDevata" else "Presiding Deity Today: $varaDevata",
        icon = Icons.Rounded.TempleHindu,
        trailingHeader = {
            PremiumSwarnaBadge(
                text = if (language == AppLanguage.HINDI) "$punyaCount पुण्य मुद्रा" else "$punyaCount Punya"
            )
        }
    ) {
        // Sacred Garbhagriha 190dp Window (Photo via Coil AsyncImage with Canvas Fallback + Interactive Foreground Overlay)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.heroCardSurface,
            border = BorderStroke(1.5.dp, colors.swarnaGold),
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val showPhoto = !imageUrl.isNullOrBlank() && !imageLoadError
                if (showPhoto) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = varaDevata,
                        contentScale = ContentScale.Crop,
                        onError = { imageLoadError = true },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Fallback Sacred Arch & Lotus Mandala Canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val cx = w / 2f
                        val cy = h / 2f
                        val archColor = if (colors.isDark) HeadingDark else KumkumMaroon
                        val goldColor = SwarnaGold

                        drawRoundRect(
                            color = archColor.copy(alpha = 0.16f),
                            topLeft = Offset(18f, 16f),
                            size = Size(22f, h - 32f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        drawRoundRect(
                            color = archColor.copy(alpha = 0.16f),
                            topLeft = Offset(w - 40f, 16f),
                            size = Size(22f, h - 32f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    LogoBrightOrange.copy(alpha = 0.28f * flameFlicker),
                                    goldColor.copy(alpha = 0.14f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy - 6f),
                                radius = 86f * flameFlicker
                            ),
                            radius = 86f * flameFlicker,
                            center = Offset(cx, cy - 6f)
                        )

                        for (deg in 0 until 360 step 30) {
                            rotate(deg.toFloat(), pivot = Offset(cx, cy - 6f)) {
                                drawOval(
                                    color = SindooriKesariya.copy(alpha = 0.22f),
                                    topLeft = Offset(cx - 8f, cy - 58f),
                                    size = Size(16f, 36f)
                                )
                            }
                        }

                        drawCircle(
                            color = if (colors.isDark) archColor else Color(0xFFFFF3CC),
                            radius = 34f,
                            center = Offset(cx, cy - 6f)
                        )
                        drawCircle(
                            color = goldColor,
                            radius = 35f,
                            center = Offset(cx, cy - 6f),
                            style = Stroke(width = 2.5f)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.offset(y = (-6).dp)
                    ) {
                        Text(
                            text = "ॐ",
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (colors.isDark) Color(0xFFFFF3CC) else KumkumMaroon,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Interactive Foreground Overlay (Garland, Swinging Bells, High-Contrast Diya + Bright Flame, Orbiting Aarti, 14 Petal-Shaped Pushpanjali Flowers)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f
                    val cy = h / 2f
                    val goldColor = SwarnaGold

                    // Top Kalash & Torana Garland (Bandhanwar of marigold & mango leaves)
                    val garlandCount = 11
                    val span = (w - 60f) / garlandCount
                    for (i in 0 until garlandCount) {
                        val gx = 30f + i * span + span / 2f
                        drawCircle(
                            color = if (i % 2 == 0) SindooriKesariya else LogoBrightOrange,
                            radius = 9f,
                            center = Offset(gx, 18f)
                        )
                        drawCircle(
                            color = goldColor,
                            radius = 3.5f,
                            center = Offset(gx, 18f)
                        )
                    }

                    // Hanging Brass Temple Bells (Left & Right) that swing when tapped
                    val bellOffsets = listOf(w * 0.22f, w * 0.78f)
                    bellOffsets.forEach { bx ->
                        drawLine(
                            color = goldColor,
                            start = Offset(bx, 18f),
                            end = Offset(bx, 46f),
                            strokeWidth = 3f
                        )
                        rotate(degrees = bellAngle.value, pivot = Offset(bx, 46f)) {
                            val bellPath = Path().apply {
                                moveTo(bx - 14f, 68f)
                                quadraticTo(bx - 10f, 46f, bx, 46f)
                                quadraticTo(bx + 10f, 46f, bx + 14f, 68f)
                                close()
                            }
                            drawPath(bellPath, color = goldColor)
                            drawCircle(
                                color = SindooriKesariya,
                                radius = 4f,
                                center = Offset(bx, 71f)
                            )
                        }
                    }

                    // Bottom High-Contrast Brass Diya Lamp (Fix 10: Larger bowl + 2x bigger bright glowing flame when lit)
                    val diyaY = h - 30f
                    val diyaBowl = Path().apply {
                        moveTo(cx - 34f, diyaY)
                        quadraticTo(cx, diyaY + 26f, cx + 34f, diyaY)
                        close()
                    }
                    // High-contrast dark rim + golden brass fill
                    drawPath(diyaBowl, color = Color(0xFF4A1810), style = Stroke(width = 5f))
                    drawPath(diyaBowl, color = goldColor)
                    drawOval(
                        color = Color(0xFFB87314),
                        topLeft = Offset(cx - 32f, diyaY - 5f),
                        size = Size(64f, 10f)
                    )

                    if (isDiyaLit) {
                        // Warm radial glow around the lit Diya flame
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFE082).copy(alpha = 0.72f * flameFlicker),
                                    LogoBrightOrange.copy(alpha = 0.38f * flameFlicker),
                                    Color.Transparent
                                ),
                                center = Offset(cx, diyaY - 20f),
                                radius = 46f * flameFlicker
                            ),
                            radius = 46f * flameFlicker,
                            center = Offset(cx, diyaY - 20f)
                        )

                        // ~2x Bigger Bright Multi-Layered Flame
                        val flameHeight = 46f * flameFlicker
                        val outerFlame = Path().apply {
                            moveTo(cx, diyaY - flameHeight)
                            quadraticTo(cx + 20f, diyaY - 10f, cx, diyaY)
                            quadraticTo(cx - 20f, diyaY - 10f, cx, diyaY - flameHeight)
                            close()
                        }
                        drawPath(outerFlame, color = LogoBrightOrange)

                        val innerFlameHeight = 32f * flameFlicker
                        val innerFlame = Path().apply {
                            moveTo(cx, diyaY - innerFlameHeight)
                            quadraticTo(cx + 12f, diyaY - 8f, cx, diyaY - 2f)
                            quadraticTo(cx - 12f, diyaY - 8f, cx, diyaY - innerFlameHeight)
                            close()
                        }
                        drawPath(innerFlame, color = Color(0xFFFFD54F))

                        drawCircle(
                            color = Color(0xFFFFFDE7),
                            radius = 7.5f,
                            center = Offset(cx, diyaY - 9f)
                        )
                    }

                    // Orbiting Circular Aarti Thali when user taps "शंख व आरती"
                    if (isAartiRotating) {
                        val rad = Math.toRadians(aartiAngle.toDouble())
                        val tx = cx + (64f * cos(rad)).toFloat()
                        val ty = (cy - 6f) + (52f * sin(rad)).toFloat()
                        drawCircle(
                            color = goldColor,
                            radius = 15f,
                            center = Offset(tx, ty)
                        )
                        drawCircle(
                            color = LogoBrightOrange,
                            radius = 9f * flameFlicker,
                            center = Offset(tx, ty - 7f)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 4f,
                            center = Offset(tx, ty - 7f)
                        )
                    }

                    // Pushpanjali Flower Petal Shower Animation (Fix 12: 14 petals, ~2x bigger radius ~15f, rotated oval petal shapes)
                    if (flowerProgress.value > 0f && flowerProgress.value < 1f) {
                        val p = flowerProgress.value
                        val petalPositions = listOf(
                            0.10f, 0.16f, 0.22f, 0.28f, 0.34f, 0.40f, 0.46f,
                            0.52f, 0.58f, 0.64f, 0.70f, 0.76f, 0.82f, 0.88f
                        )
                        petalPositions.forEachIndexed { idx, xRatio ->
                            val py = ((p * 1.25f - (idx % 4) * 0.09f).coerceIn(0f, 1f)) * (h - 18f)
                            val sway = 16f * sin((p * 6f) + idx)
                            val px = w * xRatio + sway
                            val rotDeg = (p * 240f + idx * 38f) % 360f
                            val petalColor = when (idx % 3) {
                                0 -> LogoBrightOrange
                                1 -> SindooriKesariya
                                else -> Color(0xFFFFC107)
                            }
                            rotate(degrees = rotDeg, pivot = Offset(px, py)) {
                                drawOval(
                                    color = petalColor,
                                    topLeft = Offset(px - 15f, py - 9f),
                                    size = Size(30f, 18f)
                                )
                                drawOval(
                                    color = goldColor.copy(alpha = 0.85f),
                                    topLeft = Offset(px - 6f, py - 4f),
                                    size = Size(12f, 8f)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = dailyMantra,
            style = MaterialTheme.typography.labelLarge,
            color = colors.headingText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Interactive 4-Button Devotional Thali Bar (SVG Vector Icons, Zero Emojis)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PoojaActionPill(
                label = if (language == AppLanguage.HINDI) "दीप जलाएँ" else "Light Diya",
                icon = SacredVectorIcons.DiyaLamp,
                active = isDiyaLit,
                onClick = {
                    if (!isDiyaLit) {
                        punyaCount += 1
                    }
                    isDiyaLit = true
                    SacredSoundEngine.triggerHaptic(context, 30)
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("pooja_diya_btn")
            )
            PoojaActionPill(
                label = if (language == AppLanguage.HINDI) "घंटी बजाएँ" else "Ring Bell",
                icon = Icons.Rounded.NotificationsActive,
                active = bellSwingTrigger > 0,
                onClick = {
                    bellSwingTrigger += 1
                    punyaCount += 1
                    SacredSoundEngine.playTempleBell(context)
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("pooja_bell_btn")
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PoojaActionPill(
                label = if (language == AppLanguage.HINDI) "पुष्प अर्पण" else "Offer Flowers",
                icon = Icons.Rounded.LocalFlorist,
                active = flowerProgress.isRunning,
                onClick = {
                    flowerShowerTrigger += 1
                    punyaCount += 2
                    SacredSoundEngine.playTempleBell(context)
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("pooja_flower_btn")
            )
            PoojaActionPill(
                label = if (language == AppLanguage.HINDI) {
                    if (isAartiRotating) "आरती चालू..." else "शंख व आरती"
                } else {
                    if (isAartiRotating) "Aarti Live..." else "Shankh & Aarti"
                },
                icon = if (isAartiRotating) SacredVectorIcons.DharmaWheel else SacredVectorIcons.ShankhConch,
                active = isAartiRotating,
                onClick = {
                    shankhRippleTrigger += 1
                    isAartiRotating = true
                    isDiyaLit = true
                    punyaCount += 5
                    SacredSoundEngine.playAartiSound(context)
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("pooja_shankh_aarti_btn")
            )
        }
    }
}

@Composable
private fun PoojaActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DevMandirTheme.colors
    val pillBg = when {
        colors.isDark && active -> colors.filledButtonBg
        colors.isDark && !active -> colors.iconBadgeBg
        !colors.isDark && active -> Color(0xFFEDB84B)
        else -> Color(0xFFFFF3CC)
    }
    val pillText = if (colors.isDark) {
        if (active) colors.filledButtonText else colors.headingText
    } else {
        KumkumMaroon
    }
    val pillBorder = if (colors.isDark) {
        if (active) colors.swarnaGold else colors.primaryAccent
    } else {
        KumkumMaroon
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = pillBg,
        contentColor = pillText,
        border = BorderStroke(1.2.dp, pillBorder),
        modifier = modifier
            .heightIn(min = 40.dp)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = pillText,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = pillText,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

/**
 * 2. Compact Solar-Lunar Timings Card ("सूर्य-चंद्र खगोलीय पथ"):
 * Clean, space-efficient 2x2 grid without bulky graphics:
 * - Top Row (Left & Right): सूर्योदय (Sunrise) | सूर्यास्त (Sunset)
 * - Bottom Row (Left & Right): चंद्रोदय (Moonrise) | चंद्रास्त (Moonset)
 * Uses custom SVG Vector Icons (SacredVectorIcons) and clear single-line typography.
 */
@Composable
fun CelestialPanchangArcCard(
    panchang: DailyPanchang,
    currentTime: LocalTime,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val colors = DevMandirTheme.colors

    // Lunar illumination percentage from tithiNumber (1..15 waxing, 16..30 waning)
    val illuminationPct = remember(panchang.tithiNumber) {
        if (panchang.tithiNumber <= 15) {
            ((panchang.tithiNumber / 15f) * 100).toInt()
        } else {
            (((30 - panchang.tithiNumber) / 15f) * 100).toInt().coerceAtLeast(4)
        }
    }

    DevMandirCard(
        modifier = modifier,
        title = if (language == AppLanguage.HINDI) "सूर्य-चंद्र खगोलीय पथ" else "Sun & Moon Timings",
        subtitle = if (language == AppLanguage.HINDI) {
            "${panchang.paksha.hi} ($illuminationPct% चंद्र कला) • दिनमान: ${panchang.dinamana.hi}"
        } else {
            "${panchang.paksha.en} ($illuminationPct% Lunar) • Daylight: ${panchang.dinamana.en}"
        },
        icon = Icons.Rounded.WbTwilight
    ) {
        val pillBg = if (colors.isDark) colors.heroCardSurface else Color(0xFFFFF3CC)
        val pillBorder = if (colors.isDark) colors.border else KumkumMaroon.copy(alpha = 0.75f)
        val pillTitleColor = if (colors.isDark) colors.secondaryText else KumkumMaroon
        val pillValueColor = if (colors.isDark) colors.headingText else TextPrimaryLight
        val pillIconTint = if (colors.isDark) colors.swarnaGold else KumkumMaroon

        val row1Items = listOf(
            Triple(SacredVectorIcons.Sunrise, if (language == AppLanguage.HINDI) "सूर्योदय" else "Sunrise", panchang.sunrise),
            Triple(SacredVectorIcons.Sunset, if (language == AppLanguage.HINDI) "सूर्यास्त" else "Sunset", panchang.sunset)
        )
        val row2Items = listOf(
            Triple(SacredVectorIcons.Moonrise, if (language == AppLanguage.HINDI) "चंद्रोदय" else "Moonrise", panchang.moonrise),
            Triple(SacredVectorIcons.Moonset, if (language == AppLanguage.HINDI) "चंद्रास्त" else "Moonset", panchang.moonset)
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(row1Items, row2Items).forEach { rowList ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowList.forEach { (svgIcon, lbl, timeVal) ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = pillBg,
                            contentColor = pillValueColor,
                            border = BorderStroke(1.dp, pillBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (colors.isDark) colors.iconBadgeBg else Color(0xFFF5DC9C),
                                        border = BorderStroke(0.8.dp, pillBorder.copy(alpha = 0.55f)),
                                        modifier = Modifier.size(18.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = svgIcon,
                                                contentDescription = lbl,
                                                tint = pillIconTint,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = lbl,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = pillTitleColor,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = timeVal,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = pillValueColor,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 3. Interactive 27-Bead Visual Rudraksha Ring for Digital Jap Mala 108 Screen:
 * Rotates smoothly with every bead tap, highlights the golden Sumeru bead, and plays a tactile wooden click.
 */
@Composable
fun InteractiveRudrakshaRing(
    currentBead: Int,
    language: AppLanguage,
    onTapBead: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = DevMandirTheme.colors

    val animatedRotation by animateFloatAsState(
        targetValue = (currentBead * (360f / 27f)),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "rudraksha_ring_rotation"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(250.dp)
                .clip(CircleShape)
                .clickable {
                    SacredSoundEngine.playRudrakshaClick(context)
                    onTapBead()
                }
                .testTag("jap_bead_tap_circle")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val ringRadius = size.minDimension * 0.39f

                // Sacred Mala Thread
                drawCircle(
                    color = SindooriKesariya.copy(alpha = 0.5f),
                    radius = ringRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 4f)
                )

                // 27 visible Rudraksha beads around the circle (4 quarters = 108)
                rotate(degrees = animatedRotation, pivot = Offset(cx, cy)) {
                    for (i in 0 until 27) {
                        val angleRad = Math.toRadians((i * (360.0 / 27.0)) - 90.0)
                        val bx = cx + (ringRadius * cos(angleRad)).toFloat()
                        val by = cy + (ringRadius * sin(angleRad)).toFloat()

                        val isSumeru = i == 0
                        val beadColor = when {
                            isSumeru -> SwarnaGold
                            i % 2 == 0 -> Color(0xFF7A3818)
                            else -> Color(0xFF5E2810)
                        }
                        val beadRadius = if (isSumeru) 15f else 11.5f

                        drawCircle(
                            color = beadColor,
                            radius = beadRadius,
                            center = Offset(bx, by)
                        )
                        drawCircle(
                            color = Color(0xFFFFD16B).copy(alpha = if (isSumeru) 0.9f else 0.35f),
                            radius = beadRadius * 0.45f,
                            center = Offset(bx - 2f, by - 2f)
                        )
                    }
                }

                // Center Sanctum Counter Disc
                drawCircle(
                    color = if (colors.isDark) DarkHeroCard else ChandanBeige,
                    radius = ringRadius * 0.66f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = SwarnaGold,
                    radius = ringRadius * 0.66f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3f)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "ॐ",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.primaryAccent
                )
                Text(
                    text = "$currentBead / 108",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.headingText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (language == AppLanguage.HINDI) "मनका आगे बढ़ाने हेतु टैप करें" else "Tap anywhere to count bead",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText
                )
            }
        }
    }
}

/**
 * 4. Temple Architectural Shikhara Illustration & Yatra Passport Stamp Card
 */
@Composable
fun YatraPassportStampBar(
    visitedCount: Int,
    totalCount: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val colors = DevMandirTheme.colors
    val badges = listOf(
        Triple(
            if (language == AppLanguage.HINDI) "काशी यात्री" else "Kashi Yatri",
            visitedCount >= 1,
            Icons.Rounded.WorkspacePremium
        ),
        Triple(
            if (language == AppLanguage.HINDI) "ज्योतिर्लिंग साधक" else "Jyotirlinga Sadhak",
            visitedCount >= 2,
            Icons.Rounded.Verified
        ),
        Triple(
            if (language == AppLanguage.HINDI) "चार धाम पथिक" else "Char Dham Pilgrim",
            visitedCount >= 4,
            Icons.Rounded.MilitaryTech
        ),
        Triple(
            if (language == AppLanguage.HINDI) "तीर्थ रत्न ($visitedCount/$totalCount)" else "Teerth Ratna ($visitedCount/$totalCount)",
            visitedCount >= 6,
            Icons.Rounded.EmojiEvents
        )
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        badges.forEach { (label, unlocked, icon) ->
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (unlocked) colors.premiumBadgeBg else colors.cardSurface,
                border = BorderStroke(1.dp, if (unlocked) colors.swarnaGold else colors.border),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (unlocked) (if (colors.isDark) colors.swarnaGold else KumkumMaroon) else colors.secondaryText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (unlocked) colors.premiumBadgeText else colors.secondaryText,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * 5. Animated Audio Waveform Player Strip for Kathas & Aartis
 */
@Composable
fun DevotionalAudioWaveformBar(
    title: String,
    durationLabel: String,
    isPlaying: Boolean,
    isUnlocked: Boolean,
    language: AppLanguage,
    onTogglePlay: () -> Unit,
    onUnlockRewarded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DevMandirTheme.colors
    val infiniteTransition = rememberInfiniteTransition(label = "audio_wave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.heroCardSurface,
        border = BorderStroke(1.dp, colors.primaryAccent),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconBadge36(icon = if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.Headphones)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        SwipeableSingleLineText(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.headingText,
                            fontWeight = FontWeight.Bold
                        )
                        SwipeableSingleLineText(
                            text = if (language == AppLanguage.HINDI) {
                                "मानव-वाचित भक्ति ऑडियो • $durationLabel"
                            } else {
                                "Human-Narrated Devotional Audio • $durationLabel"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.secondaryText
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                if (isUnlocked) {
                    DevMandirPrimaryButton(
                        text = if (isPlaying) {
                            if (language == AppLanguage.HINDI) "रोकें" else "Pause"
                        } else {
                            if (language == AppLanguage.HINDI) "सुनें" else "Listen"
                        },
                        icon = if (isPlaying) Icons.Rounded.PauseCircle else Icons.Rounded.PlayCircle,
                        onClick = onTogglePlay
                    )
                } else {
                    DevMandirOutlineButton(
                        text = if (language == AppLanguage.HINDI) "अनलॉक" else "Unlock",
                        icon = Icons.Rounded.LockOpen,
                        onClick = onUnlockRewarded
                    )
                }
            }

            AnimatedVisibility(visible = isPlaying) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                    ) {
                        val barCount = 28
                        val spacing = size.width / barCount
                        for (i in 0 until barCount) {
                            val ratio = 0.25f + 0.7f * kotlin.math.abs(sin(wavePhase + i * 0.45f))
                            val barH = size.height * ratio
                            drawRoundRect(
                                color = if (i % 2 == 0) SindooriKesariya else SwarnaGold,
                                topLeft = Offset(i * spacing + 2f, (size.height - barH) / 2f),
                                size = Size(spacing - 5f, barH),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        }
                    }
                }
            }
        }
    }
}
