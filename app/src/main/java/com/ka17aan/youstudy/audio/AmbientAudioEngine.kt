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
            val sampleRate = 22050
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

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
                var lastOut = 0.0
                var phase = 0.0
                var modPhase = 0.0

                while (isPlaying) {
                    for (i in buffer.indices) {
                        val sample: Double = when (trackName) {
                            "Soft Rain" -> {
                                val white = Random.nextDouble(-1.0, 1.0)
                                lastOut = (lastOut + 0.06 * white) / 1.06
                                lastOut * 0.45
                            }
                            "Warm Fireplace" -> {
                                val brown = Random.nextDouble(-1.0, 1.0)
                                lastOut = (lastOut + 0.03 * brown) / 1.03
                                val crackle = if (Random.nextInt(1200) == 0) Random.nextDouble(-0.35, 0.35) else 0.0
                                (lastOut * 0.55) + crackle
                            }
                            "40Hz Binaural" -> {
                                phase += 2.0 * PI * 220.0 / sampleRate
                                modPhase += 2.0 * PI * 40.0 / sampleRate
                                val carrier = sin(phase) * (0.65 + 0.35 * sin(modPhase))
                                carrier * 0.14
                            }
                            else -> {
                                val white = Random.nextDouble(-1.0, 1.0)
                                lastOut = (lastOut + 0.02 * white) / 1.02
                                lastOut * 0.60
                            }
                        }
                        buffer[i] = (sample.coerceIn(-0.9, 0.9) * Short.MAX_VALUE).toInt().toShort()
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
