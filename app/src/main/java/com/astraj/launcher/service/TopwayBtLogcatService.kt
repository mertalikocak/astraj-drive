package com.astraj.launcher.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.util.Log
import com.astraj.launcher.R

/**
 * Foreground Service to maintain the Topway Logcat Watcher lifetime.
 */
class TopwayBtLogcatService : Service() {

    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "TopwayBtLogcatService created")

        // Sessiz (IMPORTANCE_MIN) bildirim kanalıyla startForeground çağır
        startForegroundServiceNotification()

        TopwayBtLogcatWatcher.start(applicationContext)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundServiceNotification()
        TopwayBtLogcatWatcher.start(applicationContext)
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        Log.i(TAG, "TopwayBtLogcatService onTaskRemoved called, scheduling restart")
        try {
            val restartIntent = Intent(applicationContext, TopwayBtLogcatService::class.java)
            val pendingIntent = PendingIntent.getService(
                applicationContext,
                1002,
                restartIntent,
                PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
            )
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            alarmManager?.set(
                AlarmManager.ELAPSED_REALTIME,
                SystemClock.elapsedRealtime() + 1000,
                pendingIntent
            )
        } catch (e: Exception) {
            Log.w(TAG, "Failed scheduling service restart in onTaskRemoved", e)
        }
    }

    private fun startForegroundServiceNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = "topway_bt_logcat_channel"
            val channelName = "Topway Bluetooth Service"
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
            }
            notificationManager.createNotificationChannel(channel)

            val notification: Notification = Notification.Builder(this, channelId)
                .setContentTitle("Astra J Launcher")
                .setContentText("Topway medya senkronizasyonu aktif")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setOngoing(true)
                .build()

            startForeground(1001, notification)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        TopwayBtLogcatWatcher.stop()
        Log.i(TAG, "TopwayBtLogcatService destroyed and watcher stopped")
    }

    companion object {
        private const val TAG = "TopwayBtService"
    }
}
