package com.rokib3101.msheadphoneoff

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import androidx.core.app.NotificationCompat

class SpeakerEnforceService : Service() {

    private lateinit var routingManager: AudioRoutingManager
    private lateinit var prefsManager: PreferencesManager

    private val handler = Handler(Looper.getMainLooper())
    private val enforceRunnable = object : Runnable {
        override fun run() {
            if (prefsManager.isEnforceEnabled) {
                val state = routingManager.enableSpeakerRouting()
                prefsManager.lastKnownState = state
                notifyStateChanged(state)
                handler.postDelayed(this, 500)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        routingManager = AudioRoutingManager(this)
        prefsManager = PreferencesManager(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundServiceNotification()

        prefsManager.isEnforceEnabled = true
        val state = routingManager.enableSpeakerRouting()
        prefsManager.lastKnownState = state
        notifyStateChanged(state)

        handler.removeCallbacks(enforceRunnable)
        handler.post(enforceRunnable)

        return START_STICKY
    }

    private fun startForegroundServiceNotification() {
        val channelId = CHANNEL_ID
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (notificationManager.getNotificationChannel(channelId) == null) {
                val channel = NotificationChannel(
                    channelId,
                    "Speaker Enforcement Service",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Redmi Note 4 Speaker Enforce Service"
                }
                notificationManager.createNotificationChannel(channel)
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("MS Headphone Off")
            .setContentText("স্পিকার মোড সক্রিয় রয়েছে")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)

        if (prefsManager.isEnforceEnabled) {
            // Re-enforce speaker routing instantly when app is cleared from Recents in MIUI
            routingManager.enableSpeakerRouting()

            // Schedule immediate service restart via AlarmManager
            try {
                val restartIntent = Intent(applicationContext, SpeakerEnforceService::class.java).apply {
                    setPackage(packageName)
                }
                val pendingIntent = PendingIntent.getService(
                    applicationContext,
                    1,
                    restartIntent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT
                )
                val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
                alarmManager.set(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    SystemClock.elapsedRealtime() + 500,
                    pendingIntent
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun notifyStateChanged(state: AudioState) {
        val intent = Intent(ACTION_STATE_CHANGED).apply {
            putExtra(EXTRA_STATE, state.name)
            setPackage(packageName)
        }
        sendBroadcast(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(enforceRunnable)

        if (!prefsManager.isEnforceEnabled) {
            routingManager.disableSpeakerRouting()
            prefsManager.lastKnownState = AudioState.STOPPED
            notifyStateChanged(AudioState.STOPPED)
        } else {
            // Re-enforce if killed unexpectedly
            routingManager.enableSpeakerRouting()
            try {
                val restartIntent = Intent(applicationContext, SpeakerEnforceService::class.java).apply {
                    setPackage(packageName)
                }
                val pendingIntent = PendingIntent.getService(
                    applicationContext,
                    1,
                    restartIntent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT
                )
                val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
                alarmManager.set(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    SystemClock.elapsedRealtime() + 500,
                    pendingIntent
                )
            } catch (_: Exception) {
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val NOTIFICATION_ID = 1001
        const val CHANNEL_ID = "speaker_enforce_channel"
        const val ACTION_STATE_CHANGED = "com.rokib3101.msheadphoneoff.STATE_CHANGED"
        const val EXTRA_STATE = "extra_state"
    }
}
