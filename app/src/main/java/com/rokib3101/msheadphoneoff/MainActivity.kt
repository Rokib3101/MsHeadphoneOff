package com.rokib3101.msheadphoneoff

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private lateinit var routingManager: AudioRoutingManager
    private lateinit var prefsManager: PreferencesManager
    private lateinit var speakerTest: SpeakerTest

    private lateinit var tvStatus: TextView
    private lateinit var tvOutputDevice: TextView
    private lateinit var tvMode: TextView
    private lateinit var btnStart: MaterialButton
    private lateinit var btnStop: MaterialButton
    private lateinit var btnTest: MaterialButton

    private val stateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == SpeakerEnforceService.ACTION_STATE_CHANGED) {
                val stateName = intent.getStringExtra(SpeakerEnforceService.EXTRA_STATE)
                val state = try {
                    AudioState.valueOf(stateName ?: AudioState.STOPPED.name)
                } catch (_: Exception) {
                    AudioState.STOPPED
                }
                updateUiState(state)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        routingManager = AudioRoutingManager(this)
        prefsManager = PreferencesManager(this)
        speakerTest = SpeakerTest()

        tvStatus = findViewById(R.id.tvStatus)
        tvOutputDevice = findViewById(R.id.tvOutputDevice)
        tvMode = findViewById(R.id.tvMode)
        btnStart = findViewById(R.id.btnStart)
        btnStop = findViewById(R.id.btnStop)
        btnTest = findViewById(R.id.btnTest)

        btnStart.setOnClickListener {
            startEnforceService()
        }

        btnStop.setOnClickListener {
            stopEnforceService()
        }

        btnTest.setOnClickListener {
            playTestTone()
        }

        val filter = IntentFilter(SpeakerEnforceService.ACTION_STATE_CHANGED)
        ContextCompat.registerReceiver(this, stateReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)

        // Automatically start and enforce on launch for Redmi Note 4 MIUI
        startEnforceService()
    }

    override fun onResume() {
        super.onResume()
        updateUiState(prefsManager.lastKnownState)
    }

    private fun startEnforceService() {
        try {
            val intent = Intent(this, SpeakerEnforceService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
            Toast.makeText(this, "চালু করা হয়েছে (স্থায়ী স্পিকার মোড সক্রিয়)", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(this, "সার্ভিস চালু করতে সমস্যা হয়েছে", Toast.LENGTH_SHORT).show()
        }
    }

    private fun stopEnforceService() {
        try {
            stopService(Intent(this, SpeakerEnforceService::class.java))
            routingManager.disableSpeakerRouting()
            prefsManager.isEnforceEnabled = false
            prefsManager.lastKnownState = AudioState.STOPPED
            updateUiState(AudioState.STOPPED)
            Toast.makeText(this, "বন্ধ করা হয়েছে (নরমাল মোড)", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "সার্ভিস বন্ধ করতে সমস্যা হয়েছে", Toast.LENGTH_SHORT).show()
        }
    }

    private fun playTestTone() {
        Toast.makeText(this, "টেস্ট সাউন্ড বাজছে...", Toast.LENGTH_SHORT).show()
        speakerTest.playTestSound()
    }

    private fun updateUiState(state: AudioState) {
        tvStatus.text = state.name
        tvOutputDevice.text = routingManager.getDetectedOutputDeviceName()

        when (state) {
            AudioState.ACTIVE -> {
                tvStatus.setBackgroundResource(R.drawable.bg_status_active)
                tvMode.text = "Redmi Note 4 Mode"
            }
            AudioState.ENFORCING -> {
                tvStatus.setBackgroundResource(R.drawable.bg_status_enforcing)
                tvMode.text = "Enforcing"
            }
            AudioState.DEGRADED -> {
                tvStatus.setBackgroundResource(R.drawable.bg_status_degraded)
                tvMode.text = "Fallback Mode"
            }
            AudioState.STOPPED -> {
                tvStatus.setBackgroundResource(R.drawable.bg_status_stopped)
                tvMode.text = "Inactive"
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(stateReceiver)
        } catch (_: Exception) {
        }
        speakerTest.stopTestSound()
    }
}
