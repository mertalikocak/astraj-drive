package com.astraj.launcher.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

/**
 * Background Service to maintain the Topway Logcat Watcher lifetime.
 */
class TopwayBtLogcatService : Service() {

    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "TopwayBtLogcatService created")
        TopwayBtLogcatWatcher.start(applicationContext)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        TopwayBtLogcatWatcher.start(applicationContext)
        return START_STICKY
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

