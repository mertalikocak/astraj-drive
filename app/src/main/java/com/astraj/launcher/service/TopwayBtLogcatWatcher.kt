package com.astraj.launcher.service

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.SystemClock
import android.util.Log
import android.view.KeyEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.atomic.AtomicBoolean

/**
 * High-performance background Logcat watcher for Topway (com.tw.*) automotive head units.
 * Intercepts Bluetooth ID3 metadata directly from logcat output:
 * - Block 1: Tag BTModel (com.tw.rightview) with "RETURN_ID3:musicTitle:X musicAlbum:Y musicArtist:Z"
 * - Block 2: Tag blink with "name : X", "artist : Y", "album : Z", "playing times : ..."
 */
object TopwayBtLogcatWatcher {
    private const val TAG = "TopwayBtWatcher"

    private val isWatching = AtomicBoolean(false)
    private var watcherJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var currentProcess: Process? = null

    fun start(context: Context) {
        if (isWatching.getAndSet(true)) {
            Log.d(TAG, "Watcher already running")
            return
        }

        Log.i(TAG, "Starting Topway Bluetooth Logcat Watcher...")
        watcherJob = scope.launch {
            var blinkTitle = ""
            var blinkArtist = ""

            while (isActive) {
                try {
                    Log.d(TAG, "Executing logcat process for BTModel and blink tags")
                    // logcat -v brief -s BTModel:D blink:D
                    val process = ProcessBuilder(
                        "logcat",
                        "-v", "brief",
                        "-s",
                        "BTModel:D",
                        "blink:D"
                    ).redirectErrorStream(true).start()

                    currentProcess = process

                    val reader = BufferedReader(InputStreamReader(process.inputStream))
                    Log.d(TAG, "Logcat process started successfully, waiting for lines...")

                    while (isActive) {
                        val line = reader.readLine()
                        if (line == null) {
                            val exit = try { process.exitValue() } catch (e: Exception) { -999 }
                            Log.w(TAG, "Logcat reached EOF. Process exitValue=$exit")
                            break
                        }
                        Log.d(TAG, "Logcat line: $line")
                        if (line.isBlank()) continue

                        // 1. Tag BTModel: RETURN_ID3:musicTitle:X musicAlbum:Y musicArtist:Z
                        if (line.contains("RETURN_ID3:")) {
                            parseReturnId3(line)?.let { (title, artist) ->
                                Log.i(TAG, "Captured Topway RETURN_ID3: title='$title', artist='$artist'")
                                MediaHub.updateMedia(title, artist)
                            }
                        }
                        // 2. Tag blink: send_streaming MusicStatus : Play / Pause/Stop
                        else if (line.contains("MusicStatus :") || line.contains("MusicStatus:")) {
                            val statusPart = line.substringAfter("MusicStatus").substringAfter(":").trim()
                            Log.i(TAG, "Captured Topway MusicStatus: '$statusPart'")
                            if (statusPart.contains("Play", ignoreCase = true) && !statusPart.contains("Pause", ignoreCase = true)) {
                                Log.i(TAG, "Topway playback state updated: PLAYING")
                                MediaHub.updateMedia(null, null, isPlaying = true)
                            } else if (statusPart.contains("Pause", ignoreCase = true) || statusPart.contains("Stop", ignoreCase = true)) {
                                Log.i(TAG, "Topway playback state updated: PAUSED / STOPPED")
                                MediaHub.updateMedia(null, null, isPlaying = false)
                            }
                        }
                        // 3. Fallback Tag blink: name : X / artist : Y / album : Z
                        else if (line.contains("name :") || line.contains("name:")) {
                            val name = line.substringAfter("name :", "")
                                .ifBlank { line.substringAfter("name:", "") }
                                .trim()
                            if (name.isNotBlank() && name != "null") {
                                blinkTitle = name
                            }
                        } else if (line.contains("artist :") || line.contains("artist:")) {
                            val artist = line.substringAfter("artist :", "")
                                .ifBlank { line.substringAfter("artist:", "") }
                                .trim()
                            if (artist.isNotBlank() && artist != "null") {
                                blinkArtist = artist
                                if (blinkTitle.isNotBlank()) {
                                    Log.i(TAG, "Captured blink metadata: title='$blinkTitle', artist='$blinkArtist'")
                                    MediaHub.updateMedia(blinkTitle, blinkArtist)
                                }
                            }
                        } else if (line.contains("playing times :") || line.contains("playing times:")) {
                            MediaHub.updateMedia(null, null, isPlaying = true)
                        }
                    }

                    try {
                        process.destroy()
                    } catch (ignored: Exception) {}

                } catch (e: Exception) {
                    Log.w(TAG, "Logcat reading exception, retrying in 3 seconds...", e)
                }

                if (isActive) {
                    delay(3000)
                }
            }
        }
    }

    fun stop() {
        isWatching.set(false)
        watcherJob?.cancel()
        watcherJob = null
        try {
            currentProcess?.destroy()
        } catch (ignored: Exception) {}
        currentProcess = null
        Log.i(TAG, "Topway Bluetooth Logcat Watcher stopped")
    }

    /**
     * Parses RETURN_ID3 format:
     * RETURN_ID3:musicTitle:TAMAM SENSİN musicAlbum:TAMAM SENSİN musicArtist:AYDEED
     */
    fun parseReturnId3(line: String): Pair<String, String>? {
        val returnId3Index = line.indexOf("RETURN_ID3:")
        if (returnId3Index == -1) return null

        val payload = line.substring(returnId3Index + "RETURN_ID3:".length).trim()

        val titleKey = "musicTitle:"
        val albumKey = "musicAlbum:"
        val artistKey = "musicArtist:"

        val titleIdx = payload.indexOf(titleKey)
        if (titleIdx == -1) return null

        val titleContentStart = titleIdx + titleKey.length

        val albumIdx = payload.indexOf(albumKey, titleContentStart)
        val artistIdx = payload.indexOf(artistKey, titleContentStart)

        val titleEnd = when {
            albumIdx != -1 && (artistIdx == -1 || albumIdx < artistIdx) -> albumIdx
            artistIdx != -1 -> artistIdx
            else -> payload.length
        }

        val title = payload.substring(titleContentStart, titleEnd).trim()

        val artist = if (artistIdx != -1) {
            val artistContentStart = artistIdx + artistKey.length
            val albumAfterArtist = payload.indexOf(albumKey, artistContentStart)
            val artistEnd = if (albumAfterArtist != -1) albumAfterArtist else payload.length
            payload.substring(artistContentStart, artistEnd).trim()
        } else {
            ""
        }

        return if (title.isNotBlank() && title != "null") {
            Pair(title, if (artist == "null") "" else artist)
        } else null
    }

    /**
     * Sends hardware & Topway specific Bluetooth playback commands
     */
    fun sendMediaCommand(context: Context, keyCode: Int, audioManager: AudioManager?) {
        try {
            when (keyCode) {
                KeyEvent.KEYCODE_MEDIA_NEXT -> {
                    TopwayMediaController.nextTrack(context, audioManager)
                }
                KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                    TopwayMediaController.previousTrack(context, audioManager)
                }
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                    TopwayMediaController.togglePlayPause(context, audioManager, MediaHub.isPlaying.value)
                }
                KeyEvent.KEYCODE_MEDIA_PLAY -> {
                    TopwayMediaController.togglePlayPause(context, audioManager, false)
                }
                KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                    TopwayMediaController.togglePlayPause(context, audioManager, true)
                }
                else -> {
                    val eventTime = SystemClock.uptimeMillis()
                    val downEvent = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0)
                    val upEvent = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0)
                    audioManager?.dispatchMediaKeyEvent(downEvent)
                    audioManager?.dispatchMediaKeyEvent(upEvent)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error sending Topway media command for keyCode $keyCode", e)
        }
    }

    /**
     * Attempts to launch the native Bluetooth music player on Topway head units
     */
    fun launchBtMusicApp(context: Context): Boolean {
        val pm = context.packageManager

        // 1. Try explicit components known on Topway / TW firmwares
        val targetComponents = listOf(
            ComponentName("com.tw.bt", "com.tw.bt.ui.BtMusicActivity"),
            ComponentName("com.tw.bt", "com.tw.bt.BtMusicActivity"),
            ComponentName("com.tw.bt", "com.tw.bt.MainActivity"),
            ComponentName("com.tw.rightview", "com.tw.rightview.BtMusicActivity"),
            ComponentName("com.tw.rightview", "com.tw.rightview.MainActivity"),
            ComponentName("com.tw.btmusic", "com.tw.btmusic.MainActivity")
        )

        for (component in targetComponents) {
            try {
                val intent = Intent().apply {
                    this.component = component
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                    putExtra("page", "music")
                    putExtra("tab", 2)
                }
                if (intent.resolveActivity(pm) != null) {
                    context.startActivity(intent)
                    Log.i(TAG, "Launched Topway BT music component: $component")
                    return true
                }
            } catch (ignored: Exception) {}
        }

        // 2. Try action broadcasts/intents used by Topway
        val actions = listOf(
            "com.tw.bt.music",
            "com.tw.bt.open.music"
        )
        for (action in actions) {
            try {
                val intent = Intent(action).apply {
                    setPackage("com.tw.bt")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (intent.resolveActivity(pm) != null) {
                    context.startActivity(intent)
                    Log.i(TAG, "Launched Topway BT music action: $action")
                    return true
                }
            } catch (ignored: Exception) {}
        }

        // 3. Fallback: launch intent for package
        val targetPackages = listOf("com.tw.bt", "com.tw.rightview", "com.tw.btmusic")
        for (pkg in targetPackages) {
            try {
                val launchIntent = pm.getLaunchIntentForPackage(pkg)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    putExtra("page", "music")
                }
                if (launchIntent != null) {
                    context.startActivity(launchIntent)
                    Log.i(TAG, "Launched package: $pkg")
                    return true
                }
            } catch (ignored: Exception) {}
        }

        return false
    }
}
