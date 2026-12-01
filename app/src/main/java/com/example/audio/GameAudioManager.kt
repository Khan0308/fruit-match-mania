package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class GameAudioManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true

    @Volatile
    private var isForeground: Boolean = true

    private val sampleRate = 22050

    fun setForeground(active: Boolean) {
        isForeground = active
        if (!active) {
            stopMusic()
        } else if (musicEnabled) {
            startMusicIfAllowed()
        }
    }

    fun updateSettings(sound: Boolean, music: Boolean) {
        soundEnabled = sound
        musicEnabled = music
        if (music && isForeground) {
            startMusicIfAllowed()
        } else {
            stopMusic()
        }
    }

    fun playButtonClick() {
        if (!soundEnabled) return
        playToneSequence(listOf(660.0 to 45), volume = 0.22f)
    }

    fun playSelect() {
        if (!soundEnabled) return
        playToneSequence(listOf(523.25 to 40), volume = 0.20f)
    }

    fun playSwap() {
        if (!soundEnabled) return
        playToneSequence(listOf(392.0 to 40, 523.25 to 55), volume = 0.22f)
    }

    fun playInvalidSwap() {
        if (!soundEnabled) return
        playToneSequence(listOf(280.0 to 70, 210.0 to 90), volume = 0.24f)
    }

    fun playMatch(combo: Int) {
        if (!soundEnabled) return
        val scale = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0, 1046.5, 1174.66, 1318.51)
        val idx = (combo - 1).coerceIn(0, scale.lastIndex)
        val root = scale[idx]
        playToneSequence(listOf(root to 65, root * 1.25 to 90), volume = 0.28f)
    }

    fun playRocket() {
        if (!soundEnabled) return
        playToneSequence(listOf(440.0 to 45, 660.0 to 50, 987.77 to 80), volume = 0.30f)
    }

    fun playBomb() {
        if (!soundEnabled) return
        playToneSequence(listOf(180.0 to 80, 130.0 to 110, 523.25 to 70), volume = 0.34f)
    }

    fun playRainbow() {
        if (!soundEnabled) return
        playToneSequence(
            listOf(523.25 to 55, 659.25 to 55, 783.99 to 55, 1046.5 to 120),
            volume = 0.30f
        )
    }

    fun playHammer() {
        if (!soundEnabled) return
        playToneSequence(listOf(320.0 to 45, 740.0 to 65), volume = 0.30f)
    }

    fun playWin() {
        if (!soundEnabled) return
        playToneSequence(
            listOf(523.25 to 90, 659.25 to 90, 783.99 to 90, 1046.5 to 220),
            volume = 0.32f
        )
    }

    fun playLose() {
        if (!soundEnabled) return
        playToneSequence(
            listOf(392.0 to 130, 349.23 to 130, 311.13 to 220),
            volume = 0.28f
        )
    }

    private fun startMusicIfAllowed() {
        if (musicJob?.isActive == true || !musicEnabled || !isForeground) return
        musicJob = scope.launch {
            val melody = listOf(
                523.25 to 260, 659.25 to 260, 783.99 to 260, 659.25 to 260,
                587.33 to 260, 698.46 to 260, 880.0 to 260, 698.46 to 260,
                523.25 to 260, 659.25 to 260, 783.99 to 260, 1046.5 to 260,
                880.0 to 260, 783.99 to 260, 659.25 to 520
            )
            val pcm = buildPcmSequence(melody, volume = 0.06f, softAttack = true)
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, pcm.size * 2))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.setLoopPoints(0, pcm.size, -1)
                track.play()

                while (isActive && musicEnabled && isForeground) {
                    kotlinx.coroutines.delay(250L)
                }
            } catch (_: Throwable) {
                // Gracefully no-op in headless test/JVM environments
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun playToneSequence(
        notes: List<Pair<Double, Int>>,
        volume: Float
    ) {
        scope.launch {
            var track: AudioTrack? = null
            try {
                val pcm = buildPcmSequence(notes, volume = volume, softAttack = false)
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(maxOf(minBuf, pcm.size * 2))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val totalMs = notes.sumOf { it.second } + 40
                kotlinx.coroutines.delay(totalMs.toLong())
            } catch (_: Throwable) {
                // Gracefully no-op if audio hardware unavailable
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun buildPcmSequence(
        notes: List<Pair<Double, Int>>,
        volume: Float,
        softAttack: Boolean
    ): ShortArray {
        val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
        val buffer = ShortArray(totalSamples)
        var offset = 0
        for ((freq, durationMs) in notes) {
            val count = (sampleRate * durationMs) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val progress = i.toFloat() / count.coerceAtLeast(1)
                val attack = if (softAttack) (progress * 8f).coerceAtMost(1f) else (progress * 20f).coerceAtMost(1f)
                val decay = exp((-progress * 3.5f).toDouble()).toFloat()
                val harmonic = sin(2.0 * PI * freq * t) + 0.25 * sin(4.0 * PI * freq * t)
                val sample = (harmonic * volume * attack * decay * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                if (offset + i < buffer.size) {
                    buffer[offset + i] = sample.toShort()
                }
            }
            offset += count
        }
        return buffer
    }

    fun release() {
        stopMusic()
    }
}
