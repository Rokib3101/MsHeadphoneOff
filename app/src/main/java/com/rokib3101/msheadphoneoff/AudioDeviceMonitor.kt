package com.rokib3101.msheadphoneoff

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log

class AudioDeviceMonitor(
    private val context: Context,
    private val onAudioDeviceChanged: () -> Unit
) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var audioDeviceCallback: AudioDeviceCallback? = null
    private var headsetReceiver: BroadcastReceiver? = null
    private var isMonitoring = false

    fun startMonitoring() {
        if (isMonitoring) return
        isMonitoring = true

        // 1. AudioDeviceCallback for API 23+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            audioDeviceCallback = object : AudioDeviceCallback() {
                override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                    Log.d(TAG, "Audio devices added")
                    onAudioDeviceChanged()
                }

                override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                    Log.d(TAG, "Audio devices removed")
                    onAudioDeviceChanged()
                }
            }
            audioManager.registerAudioDeviceCallback(
                audioDeviceCallback!!,
                Handler(Looper.getMainLooper())
            )
        }

        // 2. BroadcastReceiver for ACTION_HEADSET_PLUG
        headsetReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_HEADSET_PLUG) {
                    Log.d(TAG, "ACTION_HEADSET_PLUG broadcast received")
                    onAudioDeviceChanged()
                }
            }
        }
        val filter = IntentFilter(Intent.ACTION_HEADSET_PLUG)
        context.registerReceiver(headsetReceiver, filter)
    }

    fun stopMonitoring() {
        if (!isMonitoring) return
        isMonitoring = false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && audioDeviceCallback != null) {
            audioManager.unregisterAudioDeviceCallback(audioDeviceCallback)
            audioDeviceCallback = null
        }

        headsetReceiver?.let {
            try {
                context.unregisterReceiver(it)
            } catch (e: Exception) {
                Log.e(TAG, "Error unregistering headsetReceiver", e)
            }
            headsetReceiver = null
        }
    }

    companion object {
        private const val TAG = "AudioDeviceMonitor"
    }
}
