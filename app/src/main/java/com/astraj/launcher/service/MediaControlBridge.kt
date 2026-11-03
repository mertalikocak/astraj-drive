package com.astraj.launcher.service

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import com.astraj.launcher.MainActivity
import com.astraj.launcher.diagnostic.DiagLog
import com.astraj.launcher.diagnostic.TwAccessibilityService
import java.util.ArrayDeque
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Topway Bluetooth Media Control Bridge via Accessibility & Intent fallback.
 */
object MediaControlBridge {

    private const val TAG = "MEDIA_BRIDGE"
    private const val PACKAGE_TW_BT = "com.tw.bt"
    private const val ID_NEXT = "com.tw.bt:id/iv_next"
    private const val ID_PREV = "com.tw.bt:id/iv_prev"
    private const val ID_A2DP = "com.tw.bt:id/ib_a2dp"

    private val isExecuting = AtomicBoolean(false)
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private fun log(message: String, isError: Boolean = false, isWarn: Boolean = false) {
        if (isError) {
            Log.e(TAG, message)
        } else if (isWarn) {
            Log.w(TAG, message)
        } else {
            Log.i(TAG, message)
        }
        appContext?.let {
            DiagLog.log(it, "[MEDIA_BRIDGE] $message")
        }
    }

    fun sendNext(fallbackAction: () -> Unit) {
        dispatchAction(isNext = true, fallbackAction = fallbackAction)
    }

    fun sendPrevious(fallbackAction: () -> Unit) {
        dispatchAction(isNext = false, fallbackAction = fallbackAction)
    }

    private fun dispatchAction(isNext: Boolean, fallbackAction: () -> Unit) {
        val actionName = if (isNext) "NEXT" else "PREV"
        // e. Üst üste hızlı basışlarda iş kuyruğa alınmasın, çalışan iş bitene kadar yeni basışı yok say.
        if (!isExecuting.compareAndSet(false, true)) {
            log("Önceki işlem devam ediyor, yeni $actionName basışı yok sayıldı.", isWarn = true)
            return
        }

        // e. Tüm işi arka plan thread'inde çalıştır, ana thread'i bloklama.
        executor.execute {
            try {
                executeAction(isNext, fallbackAction)
            } catch (t: Throwable) {
                log("MediaControlBridge hatası: ${t.message}", isError = true)
            } finally {
                isExecuting.set(false)
            }
        }
    }

    private fun executeAction(isNext: Boolean, fallbackAction: () -> Unit) {
        val actionName = if (isNext) "NEXT" else "PREV"
        val targetId = if (isNext) ID_NEXT else ID_PREV
        val context = appContext ?: run {
            log("Context atanmamış, eski yöntem çalıştırılıyor.", isWarn = true)
            fallbackAction()
            return
        }

        // a. TwAccessibilityService instance'ı yoksa:
        val service = TwAccessibilityService.getInstance()
        if (service == null) {
            log("TwAccessibilityService instance'ı yok. Eski yöntem çalıştırılıyor.", isWarn = true)
            mainHandler.post {
                Toast.makeText(context, "Erişilebilirlik servisi kapalı", Toast.LENGTH_SHORT).show()
            }
            fallbackAction()
            return
        }

        log("TwAccessibilityService mevcut. $actionName aranıyor (Hedef ID: $targetId)...")

        // b. Servis varsa ve com.tw.bt penceresi zaten görünüyorsa:
        var btRoot = findBtWindowRoot(service)
        if (btRoot != null) {
            log("com.tw.bt penceresi zaten görünür durumda.")
            var targetNode = findNodeById(btRoot, targetId)
            if (targetNode == null) {
                // ib_a2dp sekmesine tıklamayı dene
                val a2dpNode = findNodeById(btRoot, ID_A2DP)
                if (a2dpNode != null) {
                    log("Görünür pencerede $ID_A2DP bulundu, tıklanıyor...")
                    performClick(a2dpNode)
                    Thread.sleep(150)
                    btRoot = findBtWindowRoot(service) ?: btRoot
                    targetNode = findNodeById(btRoot, targetId)
                }
            }

            if (targetNode != null) {
                val clicked = performClick(targetNode)
                log("Görünür penceredeki $targetId düğmesine tıklandı -> sonuç: $clicked")
                return
            }
        }

        // c. Görünmüyorsa: packageManager.getLaunchIntentForPackage("com.tw.bt") ile com.tw.bt'yi aç:
        log("com.tw.bt penceresi görünmüyor. Intent ile başlatılıyor...")
        val launchIntent = context.packageManager.getLaunchIntentForPackage(PACKAGE_TW_BT)
        if (launchIntent == null) {
            log("com.tw.bt launch intent bulunamadı! Eski yöntem çalıştırılıyor.", isError = true)
            fallbackAction()
            return
        }
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(launchIntent)
            log("com.tw.bt başlatıldı, pencere açılması bekleniyor (maksimum 2000ms)...")
        } catch (e: Exception) {
            log("com.tw.bt başlatılamadı: ${e.message}", isError = true)
            fallbackAction()
            return
        }

        // Penceresini 100 ms aralıkla en fazla 2 sn bekle
        val startTime = SystemClock.elapsedRealtime()
        val timeoutMs = 2000L
        var success = false

        while (SystemClock.elapsedRealtime() - startTime < timeoutMs) {
            Thread.sleep(100)
            val currentBtRoot = findBtWindowRoot(service) ?: continue

            var targetNode = findNodeById(currentBtRoot, targetId)
            if (targetNode == null) {
                // Hedef düğüm yoksa önce com.tw.bt:id/ib_a2dp'ye tıkla ve düğümü tekrar ara
                val a2dpNode = findNodeById(currentBtRoot, ID_A2DP)
                if (a2dpNode != null) {
                    log("A2DP butonu ($ID_A2DP) bulundu, tıklanıyor...")
                    performClick(a2dpNode)
                    Thread.sleep(150)
                    val refreshedRoot = findBtWindowRoot(service) ?: currentBtRoot
                    targetNode = findNodeById(refreshedRoot, targetId)
                }
            }

            if (targetNode != null) {
                val clicked = performClick(targetNode)
                log("Hedef düğüme ($targetId) tıklandı -> sonuç: $clicked")
                success = true
                break
            }
        }

        // Düğüme tıkladıktan sonra kısa bir bekleme ile launcher'ı öne getir
        // Zaman aşımı olursa da launcher'a dön ve logla
        if (success) {
            Thread.sleep(150)
            log("İşlem tamamlandı, Launcher öne getiriliyor.")
        } else {
            log("Zaman aşımı (2000ms): com.tw.bt penceresi veya hedef düğüm bulunamadı. Launcher'a dönülüyor.", isWarn = true)
        }
        bringLauncherToFront(context)
    }

    private fun bringLauncherToFront(context: Context) {
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            }
            context.startActivity(intent)
            log("MainActivity FLAG_ACTIVITY_REORDER_TO_FRONT ile öne getirildi.")
        } catch (e: Exception) {
            log("Launcher öne getirilemedi: ${e.message}", isError = true)
        }
    }

    private fun findBtWindowRoot(service: TwAccessibilityService): AccessibilityNodeInfo? {
        val windows = service.windows ?: return null
        for (w in windows) {
            val root = w.root ?: continue
            val pkg = root.packageName?.toString() ?: ""
            if (pkg == PACKAGE_TW_BT) {
                return root
            }
        }
        return null
    }

    private fun findNodeById(root: AccessibilityNodeInfo, targetId: String): AccessibilityNodeInfo? {
        try {
            val nodes = root.findAccessibilityNodeInfosByViewId(targetId)
            if (!nodes.isNullOrEmpty()) {
                return nodes.first()
            }
        } catch (e: Exception) {
            // ignore
        }

        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        while (queue.isNotEmpty()) {
            val curr = queue.removeFirst()
            if (curr.viewIdResourceName?.equals(targetId, ignoreCase = true) == true) {
                return curr
            }
            for (i in 0 until curr.childCount) {
                curr.getChild(i)?.let { queue.add(it) }
            }
        }
        return null
    }

    private fun performClick(node: AccessibilityNodeInfo): Boolean {
        var curr: AccessibilityNodeInfo? = node
        while (curr != null) {
            if (curr.isClickable) {
                return curr.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            curr = curr.parent
        }
        return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }
}

