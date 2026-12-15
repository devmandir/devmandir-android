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

    /** Off by default (Ami: sounds stay off until the speaker button turns them on). The vibration still plays. */
    @Volatile var soundOn = false

    fun playTempleBell(context: Context) {
        if (!soundOn) { triggerHaptic(context, 30); return }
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
        if (!soundOn) { triggerHaptic(context, 30); return }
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
        if (!soundOn) return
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
