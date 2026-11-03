package com.astraj.launcher.service

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.view.KeyEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Topway (com.tw.*) automotive multimedia unit media controller.
 * Implements hardware broadcasts, shell keyevents, and audio focus transitions:
 * - Next Track: com.tw.rightview {what: 0x0201, keyCode: 19} + shell input keyevent 19 / 87
 * - Previous Track: com.tw.rightview {what: 0x0201, keyCode: 21} + shell input keyevent 21 / 88
 * - Play/Pause: Keycode-independent AudioFocus control + shell input keyevent 127/126/85
 */
object TopwayMediaController {
    private const val TAG = "TopwayMediaController"
    private const val ACTION_TW_BT_EVENT = "com.tw.bt.event"
    private const val PKG_TW_RIGHTVIEW = "com.tw.rightview"
    private const val PKG_TW_BT = "com.tw.bt"

    private val scope = CoroutineScope(Dispatchers.IO)
    private var currentFocusRequest: AudioFocusRequest? = null

    /**
     * Next Track:
     * Broadcast to com.tw.rightview with {what: 0x0201, keyCode: 19}
     * Fallback: Shell "input keyevent 19" and "input keyevent 87"
     */
    fun nextTrack(context: Context, audioManager: AudioManager?) {
        Log.i(TAG, "Executing nextTrack (keyCode: 19)")
        scope.launch {
            // 1. Topway direct handler broadcast
            sendTopwayEvent(context, keyCode = 19)

            // 2. Shell keyevent fallback (19 = Topway internal / DPAD_UP, 87 = KEYCODE_MEDIA_NEXT)
            runShellCommand("input keyevent 19")
            runShellCommand("input keyevent 87")

            // 3. Android AudioManager hardware key event fallback
            dispatchHardwareKeyEvent(audioManager, KeyEvent.KEYCODE_MEDIA_NEXT)

            // 4. Active MediaController (Spotify, YT Music, etc.) fallback
            MediaHub.sendMediaCommand(KeyEvent.KEYCODE_MEDIA_NEXT)
        }
    }

    /**
     * Previous Track:
     * Broadcast to com.tw.rightview with {what: 0x0201, keyCode: 21}
     * Fallback: Shell "input keyevent 21" and "input keyevent 88"
     */
    fun previousTrack(context: Context, audioManager: AudioManager?) {
        Log.i(TAG, "Executing previousTrack (keyCode: 21)")
        scope.launch {
            // 1. Topway direct handler broadcast
            sendTopwayEvent(context, keyCode = 21)

            // 2. Shell keyevent fallback (21 = Topway internal / DPAD_LEFT, 88 = KEYCODE_MEDIA_PREVIOUS)
            runShellCommand("input keyevent 21")
            runShellCommand("input keyevent 88")

            // 3. Android AudioManager hardware key event fallback
            dispatchHardwareKeyEvent(audioManager, KeyEvent.KEYCODE_MEDIA_PREVIOUS)

            // 4. Active MediaController fallback
            MediaHub.sendMediaCommand(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
    }

    /**
     * Play/Pause Toggle (Keycode-independent AudioFocus):
     * - When pausing (isPlaying == true):
     *     Request transient audio focus to automatically pause Bluetooth stream.
     *     Fallback: Shell "input keyevent 127" (PAUSE) & "input keyevent 85" (PLAY_PAUSE).
     * - When playing (isPlaying == false):
     *     Abandon audio focus to allow Bluetooth stream to resume.
     *     Fallback: Shell "input keyevent 126" (PLAY) & "input keyevent 85" (PLAY_PAUSE).
     */
    fun togglePlayPause(context: Context, audioManager: AudioManager?, currentlyPlaying: Boolean) {
        val willPause = currentlyPlaying
        Log.i(TAG, "Executing togglePlayPause: currentlyPlaying=$currentlyPlaying -> willPause=$willPause")

        // Optimistic UI state update for immediate tactile feedback
        MediaHub.updateMedia(null, null, isPlaying = !currentlyPlaying)

        scope.launch {
            if (willPause) {
                // 1. Request transient audio focus (Bluetooth stream pauses automatically when focus is lost)
                requestTransientFocus(audioManager)

                // 2. Shell keyevent fallback: 127 (KEYCODE_MEDIA_PAUSE) and 85 (KEYCODE_MEDIA_PLAY_PAUSE)
                runShellCommand("input keyevent 127")
                runShellCommand("input keyevent 85")

                // 3. Android AudioManager hardware key event fallback
                dispatchHardwareKeyEvent(audioManager, KeyEvent.KEYCODE_MEDIA_PAUSE)

                // 4. Active MediaController fallback
                MediaHub.sendMediaCommand(KeyEvent.KEYCODE_MEDIA_PAUSE)
            } else {
                // 1. Abandon audio focus to resume playback
                abandonFocus(audioManager)

                // 2. Shell keyevent fallback: 126 (KEYCODE_MEDIA_PLAY) and 85 (KEYCODE_MEDIA_PLAY_PAUSE)
                runShellCommand("input keyevent 126")
                runShellCommand("input keyevent 85")

                // 3. Android AudioManager hardware key event fallback
                dispatchHardwareKeyEvent(audioManager, KeyEvent.KEYCODE_MEDIA_PLAY)

                // 4. Active MediaController fallback
                MediaHub.sendMediaCommand(KeyEvent.KEYCODE_MEDIA_PLAY)
            }
        }
    }

    private fun sendTopwayEvent(context: Context, keyCode: Int) {
        // Targeted broadcast to com.tw.rightview
        try {
            val intent = Intent(ACTION_TW_BT_EVENT).apply {
                setPackage(PKG_TW_RIGHTVIEW)
                putExtra("what", 0x0201)
                putExtra("keyCode", keyCode)
                putExtra("event", keyCode)
                putExtra("key", keyCode)
            }
            context.sendBroadcast(intent)
            Log.d(TAG, "Sent $ACTION_TW_BT_EVENT to $PKG_TW_RIGHTVIEW (what=0x0201, keyCode=$keyCode)")
        } catch (e: Exception) {
            Log.w(TAG, "Failed sending to $PKG_TW_RIGHTVIEW", e)
        }

        // Targeted broadcast to com.tw.bt (fallback)
        try {
            val intent = Intent(ACTION_TW_BT_EVENT).apply {
                setPackage(PKG_TW_BT)
                putExtra("what", 0x0201)
                putExtra("keyCode", keyCode)
                putExtra("event", keyCode)
            }
            context.sendBroadcast(intent)
        } catch (ignored: Exception) {}

        // Implicit broadcast
        try {
            val implicit = Intent(ACTION_TW_BT_EVENT).apply {
                putExtra("what", 0x0201)
                putExtra("keyCode", keyCode)
                putExtra("event", keyCode)
            }
            context.sendBroadcast(implicit)
        } catch (ignored: Exception) {}
    }

    private fun runShellCommand(cmd: String) {
        try {
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", cmd))
            process.waitFor()
            Log.d(TAG, "Shell executed: $cmd")
        } catch (e: Exception) {
            try {
                Runtime.getRuntime().exec(cmd)
            } catch (ignored: Exception) {}
        }
    }

    @Suppress("DEPRECATION")
    private fun requestTransientFocus(audioManager: AudioManager?) {
        if (audioManager == null) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val playbackAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
                val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                    .setAudioAttributes(playbackAttributes)
                    .setOnAudioFocusChangeListener { /* Hold transient focus */ }
                    .build()
                currentFocusRequest = request
                val result = audioManager.requestAudioFocus(request)
                Log.d(TAG, "Requested AudioFocusRequest transient (result=$result)")
            } else {
                val result = audioManager.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
                )
                Log.d(TAG, "Requested legacy transient audio focus (result=$result)")
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed requesting audio focus", e)
        }
    }

    @Suppress("DEPRECATION")
    private fun abandonFocus(audioManager: AudioManager?) {
        if (audioManager == null) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                currentFocusRequest?.let { request ->
                    val result = audioManager.abandonAudioFocusRequest(request)
                    Log.d(TAG, "Abandoned AudioFocusRequest (result=$result)")
                    currentFocusRequest = null
                }
            }
            val legacyResult = audioManager.abandonAudioFocus(null)
            Log.d(TAG, "Abandoned legacy audio focus (result=$legacyResult)")
        } catch (e: Exception) {
            Log.w(TAG, "Failed abandoning audio focus", e)
        }
    }

    private fun dispatchHardwareKeyEvent(audioManager: AudioManager?, keyCode: Int) {
        if (audioManager == null) return
        try {
            val eventTime = SystemClock.uptimeMillis()
            val down = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0)
            val up = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0)
            audioManager.dispatchMediaKeyEvent(down)
            audioManager.dispatchMediaKeyEvent(up)
        } catch (ignored: Exception) {}
    }
}

