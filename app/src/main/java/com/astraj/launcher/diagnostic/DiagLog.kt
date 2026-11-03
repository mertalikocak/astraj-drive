package com.astraj.launcher.diagnostic

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Thread-safe Central Diagnostic Logger for Topway probe and discovery experiments.
 * Dual-output: Emits to StateFlow for live UI display, Logcat with tag "TWPROBE",
 * and persists to external files directory for easy exporting.
 */
object DiagLog {
    const val TAG = "TWPROBE"
    private const val FILE_NAME = "tw_diag_log.txt"
    private const val MAX_UI_LINES = 600

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
    private val lock = Any()
    private val fileExecutor = java.util.concurrent.Executors.newSingleThreadExecutor()

    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs: StateFlow<List<String>> = _logs.asStateFlow()

    fun log(context: Context, message: String) {
        val timestamp = synchronized(dateFormat) { dateFormat.format(Date()) }
        val formatted = "[$timestamp] $message"

        // 1. Android Logcat
        Log.d(TAG, message)

        // 2. In-memory StateFlow for Compose UI (non-blocking memory update)
        synchronized(lock) {
            val current = _logs.value.toMutableList()
            current.add(formatted)
            if (current.size > MAX_UI_LINES) {
                current.removeAt(0)
            }
            _logs.value = current
        }

        // 3. File persistence on background thread (does not block main thread)
        val appContext = context.applicationContext
        fileExecutor.execute {
            try {
                val file = getLogFile(appContext)
                FileWriter(file, true).use { writer ->
                    writer.appendLine(formatted)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed writing to diagnostic log file", e)
            }
        }
    }

    fun getLogFile(context: Context): File {
        val dir = context.getExternalFilesDir(null) ?: context.filesDir
        if (!dir.exists()) dir.mkdirs()
        return File(dir, FILE_NAME)
    }

    fun clear(context: Context) {
        synchronized(lock) {
            _logs.value = emptyList()
        }
        val appContext = context.applicationContext
        fileExecutor.execute {
            try {
                val file = getLogFile(appContext)
                if (file.exists()) {
                    file.delete()
                }
                file.createNewFile()
            } catch (e: Exception) {
                Log.e(TAG, "Failed clearing diagnostic log file", e)
            }
        }
        log(context, "--- Log temizlendi ---")
    }
}

