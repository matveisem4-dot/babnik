package com.example.shooter

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight offline PCM sound synthesizer for gunfire, hit ticks, and reloads.
 */
class ShooterSoundEngine {

    private val executor = Executors.newSingleThreadExecutor()
    private val sampleRate = 22050

    fun playGunshot(heavy: Boolean) {
        executor.execute {
            val durSec = if (heavy) 0.24f else 0.12f
            val n = (sampleRate * durSec).toInt()
            val pcm = ShortArray(n)
            val freq = if (heavy) 115f else 185f
            for (i in 0 until n) {
                val t = i.toFloat() / sampleRate
                val env = exp(-t * (if (heavy) 16f else 28f))
                val noise = (Random.nextFloat() * 2f - 1f) * 0.72f
                val boom = sin(2.0 * Math.PI * freq * exp(-t * 5f) * t).toFloat() * 0.65f
                pcm[i] = ((noise + boom) * env * Short.MAX_VALUE * 0.55f).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playBuffer(pcm)
        }
    }

    fun playHitMarker(headshot: Boolean) {
        executor.execute {
            val n = (sampleRate * 0.06f).toInt()
            val pcm = ShortArray(n)
            val freq = if (headshot) 1420f else 880f
            for (i in 0 until n) {
                val t = i.toFloat() / sampleRate
                val env = exp(-t * 55f)
                pcm[i] = (sin(2.0 * Math.PI * freq * t) * env * Short.MAX_VALUE * 0.35f).toInt().toShort()
            }
            playBuffer(pcm)
        }
    }

    fun playReload() {
        executor.execute {
            val n = (sampleRate * 0.18f).toInt()
            val pcm = ShortArray(n)
            for (i in 0 until n) {
                val t = i.toFloat() / sampleRate
                val click1 = if (t < 0.04f) sin(2.0 * Math.PI * 520.0 * t) * exp(-t * 80f) else 0.0
                val click2 = if (t in 0.11f..0.16f) sin(2.0 * Math.PI * 760.0 * (t - 0.11f)) * exp(-(t - 0.11f) * 90f) else 0.0
                pcm[i] = ((click1 + click2) * Short.MAX_VALUE * 0.35f).toInt().toShort()
            }
            playBuffer(pcm)
        }
    }

    private fun playBuffer(pcm: ShortArray) {
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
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
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(pcm.size * 2)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((pcm.size * 1000L / sampleRate) + 40L)
            track.release()
        } catch (_: Exception) {
            // Safe no-op on headless/muted audio devices
        }
    }

    fun release() {
        executor.shutdownNow()
    }
}
