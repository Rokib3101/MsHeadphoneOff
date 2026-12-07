package com.rokib3101.msheadphoneoff

import android.content.Context
import android.media.AudioManager
import android.util.Log

class AudioRoutingManager(context: Context) {

    private val audioManager: AudioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var previousAudioMode: Int? = null
    private var previousIsSpeakerphoneOn: Boolean? = null
    private var isRoutingApplied = false

    @Synchronized
    fun enableSpeakerRouting(): AudioState {
        try {
            if (!isRoutingApplied) {
                previousAudioMode = audioManager.mode
                @Suppress("DEPRECATION")
                previousIsSpeakerphoneOn = audioManager.isSpeakerphoneOn
            }

            // 1. Force wired headset OFF via reflection (bypasses stuck hardware jack in Redmi Note 4 MIUI)
            try {
                val setWiredHeadsetOnMethod = AudioManager::class.java.getMethod(
                    "setWiredHeadsetOn",
                    Boolean::class.javaPrimitiveType ?: Boolean::class.java
                )
                setWiredHeadsetOnMethod.invoke(audioManager, false)
            } catch (e: Exception) {
                Log.e(TAG, "setWiredHeadsetOn reflection error", e)
            }

            // 2. Force audio routing to speaker via reflection (ROUTE_SPEAKER = 8)
            try {
                val setRoutingMethod = AudioManager::class.java.getMethod(
                    "setRouting",
                    Int::class.javaPrimitiveType ?: Int::class.java,
                    Int::class.javaPrimitiveType ?: Int::class.java,
                    Int::class.javaPrimitiveType ?: Int::class.java
                )
                setRoutingMethod.invoke(audioManager, AudioManager.MODE_NORMAL, 8, -1)
                setRoutingMethod.invoke(audioManager, AudioManager.MODE_IN_COMMUNICATION, 8, -1)
                setRoutingMethod.invoke(audioManager, AudioManager.MODE_IN_CALL, 8, -1)
            } catch (e: Exception) {
                Log.e(TAG, "setRouting reflection error", e)
            }

            // 3. Set Speakerphone ON and set Audio Mode for MIUI
            @Suppress("DEPRECATION")
            audioManager.isSpeakerphoneOn = true
            audioManager.mode = AudioManager.MODE_IN_COMMUNICATION

            isRoutingApplied = true
            return AudioState.ACTIVE
        } catch (e: Exception) {
            Log.e(TAG, "Error enabling speaker routing on Redmi Note 4", e)
            return AudioState.DEGRADED
        }
    }

    @Synchronized
    fun disableSpeakerRouting() {
        try {
            if (!isRoutingApplied) return

            try {
                val setWiredHeadsetOnMethod = AudioManager::class.java.getMethod(
                    "setWiredHeadsetOn",
                    Boolean::class.javaPrimitiveType ?: Boolean::class.java
                )
                setWiredHeadsetOnMethod.invoke(audioManager, true)
            } catch (_: Exception) {
            }

            @Suppress("DEPRECATION")
            previousIsSpeakerphoneOn?.let {
                audioManager.isSpeakerphoneOn = it
            } ?: run {
                audioManager.isSpeakerphoneOn = false
            }

            previousAudioMode?.let {
                audioManager.mode = it
            } ?: run {
                audioManager.mode = AudioManager.MODE_NORMAL
            }

            previousAudioMode = null
            previousIsSpeakerphoneOn = null
            isRoutingApplied = false
            Log.d(TAG, "Audio routing disabled, restored previous state")
        } catch (e: Exception) {
            Log.e(TAG, "Error disabling speaker routing", e)
        }
    }

    fun getDetectedOutputDeviceName(): String {
        return try {
            if (isRoutingApplied) {
                "Built-in Speaker (Forced)"
            } else {
                @Suppress("DEPRECATION")
                if (audioManager.isWiredHeadsetOn) "Wired Headset" else "Built-in Speaker"
            }
        } catch (_: Exception) {
            "Built-in Speaker"
        }
    }

    companion object {
        private const val TAG = "AudioRoutingManager"
    }
}
