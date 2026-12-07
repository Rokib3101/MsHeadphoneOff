package com.rokib3101.msheadphoneoff

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.util.Log

class SpeakerTest {

    private var toneGenerator: ToneGenerator? = null

    fun playTestSound(onComplete: (() -> Unit)? = null) {
        try {
            stopTestSound()
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
            toneGenerator?.startTone(ToneGenerator.TONE_DTMF_1, 1000)

            Handler(Looper.getMainLooper()).postDelayed({
                stopTestSound()
                onComplete?.invoke()
            }, 1200)
        } catch (e: Exception) {
            Log.e(TAG, "Error playing test tone", e)
            onComplete?.invoke()
        }
    }

    fun stopTestSound() {
        try {
            toneGenerator?.stopTone()
            toneGenerator?.release()
            toneGenerator = null
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping test tone", e)
        }
    }

    companion object {
        private const val TAG = "SpeakerTest"
    }
}
