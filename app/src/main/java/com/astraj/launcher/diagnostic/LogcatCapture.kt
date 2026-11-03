package com.astraj.launcher.diagnostic

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.regex.Pattern

/**
 * Dedicated 15-second Logcat Session Recorder.
 * Runs independently from existing background services.
 * Filters output with specific Topway automotive regex to capture real Bluetooth events.
 */
object LogcatCapture {

    private var captureJob: Job? = null
    private var captureProcess: Process? = null

    private val targetPattern = Pattern.compile(
        "(?i)(twutil|0x0201|a2dp_|ON_BLINK|rightview|TWService|BTModel|blink|MCU|act=|BroadcastQueue|STARTUP|MEDIA_BRIDGE)"
    )

    fun isRunning(): Boolean = captureJob?.isActive == true

    fun startCapture(context: Context, durationSeconds: Int = 15, onFinished: (() -> Unit)? = null) {
        if (isRunning()) {
            DiagLog.log(context, "[LOGCAT CAPTURE] Kayıt zaten devam ediyor!")
            return
        }

        captureJob = CoroutineScope(Dispatchers.IO).launch {
            DiagLog.log(context, "\n==================================================")
            DiagLog.log(context, "[LOGCAT CAPTURE] $durationSeconds saniyelik log kaydı BAŞLADI!")
            DiagLog.log(context, ">>> ŞİMDİ ORİJİNAL ARAÇ EKRANINDA NEXT / PREV TUŞLARINA BASIN <<<")
            DiagLog.log(context, "Filtre Regex: ${targetPattern.pattern()}")
            DiagLog.log(context, "==================================================")

            var lineCount = 0
            try {
                // Clear existing logcat buffer so we only capture fresh events
                try {
                    Runtime.getRuntime().exec("logcat -c").waitFor()
                } catch (ignored: Exception) {}

                val process = ProcessBuilder(
                    "logcat",
                    "-v", "threadtime",
                    "-T", "1"
                ).redirectErrorStream(true).start()

                captureProcess = process
                val reader = BufferedReader(InputStreamReader(process.inputStream))

                // Launch timer to stop capture after durationSeconds
                val timerJob = launch {
                    delay(durationSeconds * 1000L)
                    DiagLog.log(context, "[LOGCAT CAPTURE] $durationSeconds saniye doldu, kayıt durduruluyor...")
                    stopCapture(context)
                }

                while (isActive) {
                    val line = reader.readLine() ?: break
                    if (targetPattern.matcher(line).find()) {
                        lineCount++
                        DiagLog.log(context, "[LOGCAT MATCH #$lineCount] $line")
                    }
                }

                timerJob.cancel()
            } catch (t: Throwable) {
                if (isActive) {
                    DiagLog.log(context, "[LOGCAT CAPTURE HATA] ${t.javaClass.simpleName}: ${t.message}")
                }
            } finally {
                stopCapture(context)
                DiagLog.log(context, "[LOGCAT CAPTURE] Bitti. Toplam yakalanan filtreli satır: $lineCount\n")
                onFinished?.invoke()
            }
        }
    }

    fun stopCapture(context: Context) {
        try {
            captureProcess?.destroy()
        } catch (ignored: Exception) {}
        captureProcess = null
        captureJob?.cancel()
        captureJob = null
    }
}

