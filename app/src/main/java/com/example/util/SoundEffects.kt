package com.example.util

import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Lightweight 100% offline synthesized sound cues using Android's ToneGenerator.
 * Fails silently on devices/emulators without an audio stream.
 */
object SoundEffects {
    private var generator: ToneGenerator? = null

    private fun getTone(): ToneGenerator? {
        return try {
            if (generator == null) {
                generator = ToneGenerator(AudioManager.STREAM_MUSIC, 42)
            }
            generator
        } catch (_: Throwable) {
            null
        }
    }

    fun playCorrect(enabled: Boolean) {
        if (!enabled) return
        try {
            getTone()?.startTone(ToneGenerator.TONE_PROP_ACK, 90)
        } catch (_: Throwable) {
        }
    }

    fun playWrong(enabled: Boolean) {
        if (!enabled) return
        try {
            getTone()?.startTone(ToneGenerator.TONE_PROP_NACK, 120)
        } catch (_: Throwable) {
        }
    }

    fun playTick(enabled: Boolean) {
        if (!enabled) return
        try {
            getTone()?.startTone(ToneGenerator.TONE_PROP_BEEP, 45)
        } catch (_: Throwable) {
        }
    }

    fun playWin(enabled: Boolean) {
        if (!enabled) return
        try {
            getTone()?.startTone(ToneGenerator.TONE_PROP_BEEP2, 180)
        } catch (_: Throwable) {
        }
    }

    fun release() {
        try {
            generator?.release()
            generator = null
        } catch (_: Throwable) {
        }
    }
}
