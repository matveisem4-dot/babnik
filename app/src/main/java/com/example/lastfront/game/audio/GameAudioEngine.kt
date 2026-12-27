package com.example.lastfront.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.lastfront.game.combat.WeaponType
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class GameAudioEngine(private val context: Context) {
    private val sampleRate = 22050
    private val executor = Executors.newFixedThreadPool(3)

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vm?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    var sfxVolume = 1.0f
    var hapticsEnabled = true

    // Sound buffers synthesized off the main thread so startup stays fast and responsive
    @Volatile private var gunshotPPSh: ShortArray? = null
    @Volatile private var gunshotMosin: ShortArray? = null
    @Volatile private var gunshotMP40: ShortArray? = null
    @Volatile private var explosionSound: ShortArray? = null
    @Volatile private var ricochetSound: ShortArray? = null
    @Volatile private var reloadSound: ShortArray? = null
    @Volatile private var footstepSound: ShortArray? = null
    @Volatile private var radioChirpSound: ShortArray? = null

    init {
        executor.execute {
            gunshotPPSh = generateGunshot(0.12f, 260f, 60f, 0.9f)
            gunshotMosin = generateGunshot(0.35f, 180f, 35f, 1.4f)
            gunshotMP40 = generateGunshot(0.14f, 220f, 50f, 0.95f)
            explosionSound = generateExplosion(0.85f)
            ricochetSound = generateRicochet()
            reloadSound = generateReloadClick()
            footstepSound = generateFootstep()
            radioChirpSound = generateRadioChirp()
        }
    }

    private fun generateGunshot(duration: Float, startFreq: Float, endFreq: Float, noiseMix: Float): ShortArray {
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)
        val rnd = Random
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / sampleRate
            val progress = t / duration
            val freq = startFreq + (endFreq - startFreq) * progress
            val env = exp(-t * 22f)
            val tone = sin(2.0 * PI * freq * t).toFloat()
            val noise = (rnd.nextFloat() * 2f - 1f) * noiseMix
            val sample = ((tone * 0.4f + noise * 0.6f) * env).coerceIn(-1f, 1f)
            buffer[i] = (sample * 32767).toInt().toShort()
        }
        return buffer
    }

    private fun generateExplosion(duration: Float): ShortArray {
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)
        val rnd = Random
        var lastNoise = 0f
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 4.5f)
            val rawNoise = rnd.nextFloat() * 2f - 1f
            // Low-pass filter for deep resonant rumble
            lastNoise = lastNoise * 0.88f + rawNoise * 0.12f
            val subBass = sin(2.0 * PI * (45f - t * 25f).coerceAtLeast(18f) * t).toFloat() * 0.6f
            val sample = ((lastNoise * 0.7f + subBass * 0.5f) * env).coerceIn(-1f, 1f)
            buffer[i] = (sample * 32767).toInt().toShort()
        }
        return buffer
    }

    private fun generateRicochet(): ShortArray {
        val duration = 0.22f
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 12f)
            // Frequency drop whistle
            val freq = 2200f - t * 4500f
            val sample = (sin(2.0 * PI * freq * t).toFloat() * env * 0.8f).coerceIn(-1f, 1f)
            buffer[i] = (sample * 32767).toInt().toShort()
        }
        return buffer
    }

    private fun generateReloadClick(): ShortArray {
        val duration = 0.18f
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)
        val rnd = Random
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 35f)
            val tone = sin(2.0 * PI * 850f * t).toFloat() * 0.4f
            val click = (rnd.nextFloat() * 2f - 1f) * 0.6f
            buffer[i] = (((tone + click) * env).coerceIn(-1f, 1f) * 28000).toInt().toShort()
        }
        return buffer
    }

    private fun generateFootstep(): ShortArray {
        val duration = 0.08f
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 40f)
            val tone = sin(2.0 * PI * 75f * t).toFloat() * 0.6f
            buffer[i] = ((tone * env).coerceIn(-1f, 1f) * 22000).toInt().toShort()
        }
        return buffer
    }

    private fun generateRadioChirp(): ShortArray {
        val duration = 0.14f
        val totalSamples = (sampleRate * duration).toInt()
        val buffer = ShortArray(totalSamples)
        val rnd = Random
        for (i in 0 until totalSamples) {
            val t = i.toFloat() / sampleRate
            val beep = sin(2.0 * PI * 1350f * t).toFloat() * 0.5f
            val static = (rnd.nextFloat() * 2f - 1f) * 0.4f
            buffer[i] = (((beep + static)).coerceIn(-1f, 1f) * 25000).toInt().toShort()
        }
        return buffer
    }

    fun playGunshot(type: WeaponType) {
        val soundData = when (type) {
            WeaponType.PPSH41 -> gunshotPPSh
            WeaponType.MOSIN -> gunshotMosin
            WeaponType.MP40 -> gunshotMP40
            WeaponType.TT33 -> gunshotPPSh
        }
        if (soundData != null) playBuffer(soundData, volume = sfxVolume)

        if (hapticsEnabled) {
            vibrate(if (type == WeaponType.MOSIN) 70 else 30)
        }
    }

    var musicVolume: Float = 0.7f

    fun playExplosion() {
        explosionSound?.let { playBuffer(it, volume = sfxVolume * 1.2f) }
        if (hapticsEnabled) {
            vibrate(220)
        }
    }

    fun playRicochet() {
        ricochetSound?.let { playBuffer(it, volume = sfxVolume * 0.8f) }
    }

    fun playReload() {
        reloadSound?.let { playBuffer(it, volume = sfxVolume * 0.7f) }
    }

    fun playFootstep() {
        footstepSound?.let { playBuffer(it, volume = sfxVolume * 0.45f) }
    }

    fun playRadioChirp() {
        radioChirpSound?.let { playBuffer(it, volume = sfxVolume * 0.65f) }
    }

    fun playMeleeHit(isTenthStrike: Boolean = false) {
        val data = generateGunshot(if (isTenthStrike) 0.28f else 0.11f, if (isTenthStrike) 150f else 120f, 35f, 0.7f)
        playBuffer(data, volume = sfxVolume * (if (isTenthStrike) 1.15f else 0.75f))
        if (hapticsEnabled) vibrate(if (isTenthStrike) 140 else 45)
    }

    fun playAbilityActivate(isEmotionalMemory: Boolean = false) {
        val dur = if (isEmotionalMemory) 0.9f else 0.5f
        val total = (sampleRate * dur).toInt()
        val buf = ShortArray(total)
        val f1 = if (isEmotionalMemory) 261.6f else 196f
        val f2 = if (isEmotionalMemory) 329.6f else 246.9f
        val f3 = if (isEmotionalMemory) 392.0f else 293.7f
        for (i in 0 until total) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 2.2f)
            val chord = (sin(2.0 * PI * f1 * t) + sin(2.0 * PI * f2 * t) + sin(2.0 * PI * f3 * t)).toFloat() / 3f
            buf[i] = (chord * env * 24000).toInt().toShort()
        }
        playBuffer(buf, volume = (musicVolume * 0.8f).coerceAtLeast(sfxVolume * 0.5f))
        if (hapticsEnabled) vibrate(90)
    }

    fun playAchievementUnlocked() {
        val dur = 0.65f
        val total = (sampleRate * dur).toInt()
        val buf = ShortArray(total)
        for (i in 0 until total) {
            val t = i.toFloat() / sampleRate
            val freq = if (t < 0.18f) 523.25f else if (t < 0.36f) 659.25f else 783.99f
            val env = exp(-t * 3.8f)
            buf[i] = (sin(2.0 * PI * freq * t).toFloat() * env * 23000).toInt().toShort()
        }
        playBuffer(buf, volume = sfxVolume * 0.85f)
        if (hapticsEnabled) vibrate(110)
    }

    fun playUiClick() {
        playBuffer(generateReloadClick().copyOfRange(0, 1200), volume = sfxVolume * 0.4f)
    }

    private fun playBuffer(data: ShortArray, volume: Float) {
        if (sfxVolume <= 0.01f) return
        executor.execute {
            try {
                val vol = volume.coerceIn(0f, 1f)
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
                    .setBufferSizeInBytes(data.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.setVolume(vol)
                track.write(data, 0, data.size)
                track.play()
                Thread.sleep((data.size * 1000L / sampleRate) + 50)
                track.stop()
                track.release()
            } catch (e: Exception) {
                // Ignore audio concurrency issues
            }
        }
    }

    private fun vibrate(durationMs: Long) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {}
    }

    fun release() {
        executor.shutdown()
    }
}
