package com.astraj.launcher.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import android.view.KeyEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Universal Media Hub that aggregates metadata from NotificationListenerService,
 * MediaSessionManager, and automotive BroadcastReceivers.
 */
object MediaHub {
    private const val TAG = "MediaHub"

    private val _mediaTitle = MutableStateFlow("")
    val mediaTitle: StateFlow<String> = _mediaTitle.asStateFlow()

    private val _mediaArtist = MutableStateFlow("")
    val mediaArtist: StateFlow<String> = _mediaArtist.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _albumArt = MutableStateFlow<Bitmap?>(null)
    val albumArt: StateFlow<Bitmap?> = _albumArt.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _positionUpdateTimeMs = MutableStateFlow(0L)
    val positionUpdateTimeMs: StateFlow<Long> = _positionUpdateTimeMs.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _isNotificationAccessGranted = MutableStateFlow(false)
    val isNotificationAccessGranted: StateFlow<Boolean> = _isNotificationAccessGranted.asStateFlow()

    var activeMediaController: MediaController? = null

    fun checkNotificationAccess(context: Context) {
        try {
            val pkgName = context.packageName
            val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            val isGranted = flat != null && flat.contains(pkgName)
            _isNotificationAccessGranted.value = isGranted
        } catch (e: Exception) {
            Log.w(TAG, "Error checking notification access", e)
        }
    }

    fun updateMedia(title: String?, artist: String?, isPlaying: Boolean? = null) {
        if (!title.isNullOrBlank()) {
            val cleanTitle = title.trim()
            val cleanArtist = artist?.trim() ?: ""
            _mediaTitle.value = cleanTitle
            _mediaArtist.value = cleanArtist
        }
        if (isPlaying != null) {
            _isPlaying.value = isPlaying
        }
    }

    fun updateArtwork(bitmap: Bitmap?) {
        _albumArt.value = bitmap
    }

    fun updateDuration(durationMs: Long) {
        _durationMs.value = durationMs.coerceAtLeast(0L)
    }

    fun updatePlaybackPosition(positionMs: Long, updateTimeMs: Long, speed: Float) {
        _positionMs.value = positionMs.coerceAtLeast(0L)
        _positionUpdateTimeMs.value = updateTimeMs.coerceAtLeast(0L)
        _playbackSpeed.value = if (speed > 0f) speed else 1f
    }

    fun sendMediaCommand(keyCode: Int): Boolean {
        return try {
            val controller = activeMediaController ?: return false
            when (keyCode) {
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                    if (controller.playbackState?.state == PlaybackState.STATE_PLAYING) {
                        controller.transportControls?.pause()
                        _isPlaying.value = false
                    } else {
                        controller.transportControls?.play()
                        _isPlaying.value = true
                    }
                    true
                }
                KeyEvent.KEYCODE_MEDIA_PLAY -> {
                    controller.transportControls?.play()
                    _isPlaying.value = true
                    true
                }
                KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                    controller.transportControls?.pause()
                    _isPlaying.value = false
                    true
                }
                KeyEvent.KEYCODE_MEDIA_NEXT -> {
                    controller.transportControls?.skipToNext()
                    true
                }
                KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                    controller.transportControls?.skipToPrevious()
                    true
                }
                else -> false
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error sending command via MediaController", e)
            false
        }
    }
}

/**
 * Service to intercept active media sessions and music notifications across the Android system.
 * Essential for Android 11+ and aftermarket automotive head units (FOR-X, UIS7862, Topway, etc.).
 */
class AstraMediaNotificationListenerService : NotificationListenerService() {

    private var mediaSessionManager: MediaSessionManager? = null

    private val activeSessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        handleControllers(controllers)
    }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            handleMetadata(metadata)
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            handlePlaybackState(state)
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.i(TAG, "AstraMediaNotificationListenerService connected")
        MediaHub.checkNotificationAccess(this)
        setupActiveSessions()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        Log.i(TAG, "AstraMediaNotificationListenerService disconnected")
        try {
            mediaSessionManager?.removeOnActiveSessionsChangedListener(activeSessionsListener)
        } catch (ignored: Exception) {}
        try {
            MediaHub.activeMediaController?.unregisterCallback(controllerCallback)
        } catch (ignored: Exception) {}
        MediaHub.activeMediaController = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return
        extractMediaFromNotification(sbn)
    }

    private fun setupActiveSessions() {
        try {
            mediaSessionManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
            val component = ComponentName(this, AstraMediaNotificationListenerService::class.java)
            mediaSessionManager?.addOnActiveSessionsChangedListener(activeSessionsListener, component)
            val controllers = mediaSessionManager?.getActiveSessions(component)
            handleControllers(controllers)
        } catch (e: Exception) {
            Log.w(TAG, "Error setting up active sessions listener", e)
        }
    }

    private fun handleControllers(controllers: List<MediaController>?) {
        if (controllers.isNullOrEmpty()) return
        val active = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull()

        MediaHub.activeMediaController?.unregisterCallback(controllerCallback)
        MediaHub.activeMediaController = active
        active?.registerCallback(controllerCallback)

        handleMetadata(active?.metadata)
        handlePlaybackState(active?.playbackState)
    }

    private fun handleMetadata(metadata: MediaMetadata?) {
        if (metadata == null) return
        val title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
        val artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: metadata.getString(MediaMetadata.METADATA_KEY_AUTHOR)

        if (!title.isNullOrBlank()) {
            MediaHub.updateMedia(title, artist)
        }

        val art = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata.getBitmap(MediaMetadata.METADATA_KEY_ART)
        MediaHub.updateArtwork(art)

        val duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION)
        if (duration >= 0L) {
            MediaHub.updateDuration(duration)
        }
    }

    private fun handlePlaybackState(state: PlaybackState?) {
        if (state == null) return
        val isPlaying = state.state == PlaybackState.STATE_PLAYING
        MediaHub.updateMedia(null, null, isPlaying)
        MediaHub.updatePlaybackPosition(
            positionMs = state.position,
            updateTimeMs = state.lastPositionUpdateTime,
            speed = state.playbackSpeed
        )
    }

    private fun extractMediaFromNotification(sbn: StatusBarNotification) {
        try {
            val notification = sbn.notification ?: return
            val extras = notification.extras ?: return
            val pkg = sbn.packageName.lowercase()

            // Filter for media, bluetooth, car audio, or transport notifications
            val isMediaCategory = notification.category == Notification.CATEGORY_TRANSPORT
            val hasMediaSession = extras.containsKey(Notification.EXTRA_MEDIA_SESSION)
            val isAudioPkg = pkg.contains("music") || pkg.contains("audio") || pkg.contains("spotify") ||
                    pkg.contains("blue") || pkg.contains("bt") || pkg.contains("radio") ||
                    pkg.contains("sound") || pkg.contains("media") || pkg.contains("tlink") ||
                    pkg.contains("link") || pkg.contains("forx") || pkg.contains("car")

            if (isMediaCategory || hasMediaSession || isAudioPkg) {
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
                val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()

                if (!title.isNullOrBlank() && title != "null") {
                    val artist = when {
                        !text.isNullOrBlank() && text != title && text != "null" -> text
                        !subText.isNullOrBlank() && subText != title && subText != "null" -> subText
                        else -> ""
                    }
                    MediaHub.updateMedia(title, artist)
                }

                if (MediaHub.albumArt.value == null) {
                    val largeIcon = notification.getLargeIcon()
                    if (largeIcon != null) {
                        val drawable = largeIcon.loadDrawable(this)
                        val bitmap = when (drawable) {
                            is BitmapDrawable -> drawable.bitmap
                            null -> null
                            else -> {
                                val w = drawable.intrinsicWidth.coerceIn(64, 256)
                                val h = drawable.intrinsicHeight.coerceIn(64, 256)
                                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                                val canvas = Canvas(bmp)
                                drawable.setBounds(0, 0, w, h)
                                drawable.draw(canvas)
                                bmp
                            }
                        }
                        if (bitmap != null) {
                            MediaHub.updateArtwork(bitmap)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Notification media extract error", e)
        }
    }

    companion object {
        private const val TAG = "AstraMediaService"
    }
}

