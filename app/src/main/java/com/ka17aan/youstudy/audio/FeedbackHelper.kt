package com.ka17aan.youstudy.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.ka17aan.youstudy.data.StudyRepository

object FeedbackHelper {
    fun tick(context: Context) {
        if (!StudyRepository.hapticsEnabled) return
        vibrate(context, 18L, 60)
    }

    fun success(context: Context, playChime: Boolean = false) {
        if (StudyRepository.hapticsEnabled) {
            vibrate(context, 38L, 120)
        }
        if (playChime && StudyRepository.hapticsEnabled) {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 55)
                tone.startTone(ToneGenerator.TONE_PROP_ACK, 160)
                tone.release()
            } catch (_: Exception) {}
        }
    }

    fun warning(context: Context) {
        if (!StudyRepository.hapticsEnabled) return
        vibrate(context, 55L, 180)
    }

    @Suppress("DEPRECATION")
    private fun vibrate(context: Context, ms: Long, amp: Int) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(ms, amp.coerceIn(1, 255)))
            } else {
                vibrator.vibrate(ms)
            }
        } catch (_: Exception) {}
    }
}
