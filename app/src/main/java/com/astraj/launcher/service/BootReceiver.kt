package com.astraj.launcher.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import com.astraj.launcher.MainActivity

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED || action == "android.intent.action.QUICKBOOT_POWERON") {
            Log.i(TAG, "Boot broadcast received: $action. Resetting screen display mode to AUTO and starting service...")

            val appContext = context.applicationContext
            Thread {
                TopwayBrightnessController.setScreenDisplayMode(appContext, ScreenDisplayMode.AUTO)
            }.start()

            // 1. Önce servisi başlat
            try {
                val serviceIntent = Intent(context, TopwayBtLogcatService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to start TopwayBtLogcatService on boot", e)
            }

            // 2. Settings.canDrawOverlays(context) true ise 3 sn gecikmeyle MainActivity'yi FLAG_ACTIVITY_NEW_TASK ile öne getir
            if (Settings.canDrawOverlays(context)) {
                Log.i(TAG, "Overlay permission granted. Scheduling MainActivity launch in 3 seconds...")
                val handler = Handler(Looper.getMainLooper())
                handler.postDelayed({
                    try {
                        val mainIntent = Intent(context, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                        }
                        context.startActivity(mainIntent)
                        Log.i(TAG, "MainActivity brought to front after boot.")
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to launch MainActivity on boot", e)
                    }
                }, 3000L)
            } else {
                Log.i(TAG, "canDrawOverlays is false. Service started without launching Activity.")
            }
        }
    }

    companion object {
        private const val TAG = "BootReceiver"
    }
}

