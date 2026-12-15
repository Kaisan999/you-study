package com.ka17aan.youstudy.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

object AmbientAudioEngine {
    @Volatile
    private var isPlaying = false
    private var audioThread: Thread? = null
    private var currentTrackName = "Silent"

    fun start(trackName: String) {
        if (trackName == "Silent") {
            stop()
            return
        }
        if (isPlaying && currentTrackName == trackName) return
        stop()
        currentTrackName = trackName
        isPlaying = true

        audioThread = thread(start = true, isDaemon = true) {
            val sampleRate = 44100
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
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
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            try {
                track.play()
                val buffer = ShortArray(bufferSize / 2)
                var lp1 = 0.0
                var lp2 = 0.0
                var fade = 0.0
                var phase1 = 0.0
                var phase2 = 0.0
                var modPhase = 0.0

                while (isPlaying) {
                    for (i in buffer.indices) {
                        if (fade < 1.0) fade = (fade + 0.0002).coerceAtMost(1.0)

                        val raw: Double = when (trackName) {
                            "Soft Rain" -> {
                                val w = Random.nextDouble(-1.0, 1.0)
                                lp1 = lp1 + 0.045 * (w - lp1)
                                lp2 = lp2 + 0.08 * (lp1 - lp2)
                                lp2 * 1.15
                            }
                            "Warm Fireplace" -> {
                                val w = Random.nextDouble(-1.0, 1.0)
                                lp1 = lp1 + 0.022 * (w - lp1)
                                lp2 = lp2 + 0.05 * (lp1 - lp2)
                                val pop = if (Random.nextInt(3200) == 0) Random.nextDouble(-0.18, 0.18) else 0.0
                                (lp2 * 1.3) + pop
                            }
                            "40Hz Focus Pad" -> {
                                phase1 += 2.0 * PI * 174.0 / sampleRate
                                phase2 += 2.0 * PI * 261.6 / sampleRate
                                modPhase += 2.0 * PI * 40.0 / sampleRate
                                val pad = (sin(phase1) * 0.6 + sin(phase2) * 0.4) * (0.82 + 0.18 * sin(modPhase))
                                pad * 0.12
                            }
                            else -> { // Deep Brown Noise
                                val w = Random.nextDouble(-1.0, 1.0)
                                lp1 = lp1 + 0.015 * (w - lp1)
                                lp2 = lp2 + 0.04 * (lp1 - lp2)
                                lp2 * 1.45
                            }
                        }
                        val out = (raw * fade).coerceIn(-0.85, 0.85)
                        buffer[i] = (out * Short.MAX_VALUE).toInt().toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } catch (_: Exception) {
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {}
            }
        }
    }

    fun stop() {
        isPlaying = false
        currentTrackName = "Silent"
        audioThread?.interrupt()
        audioThread = null
    }
}
