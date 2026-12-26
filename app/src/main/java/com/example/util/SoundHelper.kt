package com.example.util

import android.media.AudioManager
import android.media.ToneGenerator

class SoundHelper {
    private var toneGenerator: ToneGenerator? = null

    private fun generator(): ToneGenerator? {
        if (toneGenerator == null) {
            toneGenerator = runCatching {
                ToneGenerator(AudioManager.STREAM_MUSIC, 55)
            }.getOrNull()
        }
        return toneGenerator
    }

    fun playCorrect(enabled: Boolean) {
        if (!enabled) return
        runCatching { generator()?.startTone(ToneGenerator.TONE_PROP_BEEP2, 140) }
    }

    fun playWrong(enabled: Boolean) {
        if (!enabled) return
        runCatching { generator()?.startTone(ToneGenerator.TONE_PROP_NACK, 200) }
    }

    fun playCombo(enabled: Boolean) {
        if (!enabled) return
        runCatching { generator()?.startTone(ToneGenerator.TONE_PROP_ACK, 180) }
    }

    fun playVictory(enabled: Boolean) {
        if (!enabled) return
        runCatching { generator()?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 260) }
    }

    fun release() {
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }
}
