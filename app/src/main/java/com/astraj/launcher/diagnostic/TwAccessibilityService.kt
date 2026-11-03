package com.astraj.launcher.diagnostic

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.lang.ref.WeakReference

/**
 * Accessibility Service Fallback for Topway Car Head Units.
 * Interacts with com.tw.rightview UI tree to inspect nodes and simulate touch clicks.
 */
class TwAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        activeInstance = WeakReference(this)
        DiagLog.log(this, "[ACCESSIBILITY] TwAccessibilityService bağlandı ve hazır.")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Can optionally log window state changes if requested
    }

    override fun onInterrupt() {
        DiagLog.log(this, "[ACCESSIBILITY] TwAccessibilityService kesintiye uğradı.")
    }

    override fun onDestroy() {
        super.onDestroy()
        activeInstance = null
        DiagLog.log(this, "[ACCESSIBILITY] TwAccessibilityService durduruldu.")
    }

    companion object {
        private var activeInstance: WeakReference<TwAccessibilityService>? = null

        private val TARGET_PACKAGES = listOf(
            "com.tw.bt",
            "com.tw.music",
            "com.tw.rightview"
        )

        fun isConnected(): Boolean = activeInstance?.get() != null

        fun getInstance(): TwAccessibilityService? = activeInstance?.get()

        fun dumpActiveWindow(context: Context): Result<String> {
            val service = activeInstance?.get()
            if (service == null) {
                val err = "Erişilebilirlik servisi etkin değil, önce Ayarlar'dan aç"
                DiagLog.log(context, "[ACCESSIBILITY] $err")
                return Result.failure(IllegalStateException(err))
            }

            val selfPackage = context.packageName
            val visibleWindows = service.windows ?: emptyList()
            val allWindowPkgs = mutableListOf<String>()
            val targetRoots = mutableListOf<AccessibilityNodeInfo>()
            val otherWindowRoots = mutableListOf<AccessibilityNodeInfo>()

            for (window in visibleWindows) {
                val root = window.root ?: continue
                val pkg = root.packageName?.toString() ?: "unknown"
                allWindowPkgs.add(pkg)
                if (pkg in TARGET_PACKAGES) {
                    targetRoots.add(root)
                } else if (pkg != selfPackage) {
                    otherWindowRoots.add(root)
                }
            }

            val sb = StringBuilder()

            return try {
                if (targetRoots.isNotEmpty()) {
                    DiagLog.log(context, "\n--- [ACCESSIBILITY] Hedef Paket Ağaç Dökümü (${targetRoots.size} pencere) ---")
                    targetRoots.forEachIndexed { idx, rootNode ->
                        val pkg = rootNode.packageName?.toString() ?: "unknown"
                        DiagLog.log(context, ">>> Hedef Pencere #${idx + 1} Paketi: $pkg <<<")
                        sb.appendLine(">>> Hedef Pencere #${idx + 1} Paketi: $pkg <<<")
                        dumpNodeRecursive(context, rootNode, 0, sb)
                    }
                    DiagLog.log(context, "--- Hedef Paket Ağaç Dökümü Bitti ---\n")
                    Result.success(sb.toString())
                } else {
                    val notFoundMsg = "Hedef paket (${TARGET_PACKAGES.joinToString()}) penceresi bulunamadı. Görünen pencereler: $allWindowPkgs"
                    DiagLog.log(context, "[ACCESSIBILITY] $notFoundMsg")
                    sb.appendLine(notFoundMsg)

                    DiagLog.log(context, "\n--- [ACCESSIBILITY] Görünen Diğer Pencerelerin Ağaç Dökümü (Kendi paketimiz hariç, ${otherWindowRoots.size} pencere) ---")
                    otherWindowRoots.forEachIndexed { idx, rootNode ->
                        val pkg = rootNode.packageName?.toString() ?: "unknown"
                        DiagLog.log(context, ">>> Pencere #${idx + 1} Paketi: $pkg <<<")
                        sb.appendLine(">>> Pencere #${idx + 1} Paketi: $pkg <<<")
                        dumpNodeRecursive(context, rootNode, 0, sb)
                    }
                    DiagLog.log(context, "--- Diğer Pencerelerin Ağaç Dökümü Bitti ---\n")
                    Result.success(sb.toString())
                }
            } catch (t: Throwable) {
                DiagLog.log(context, "[ACCESSIBILITY HATA] dumpActiveWindow hatası: ${t.message}")
                Result.failure(t)
            }
        }

        private fun dumpNodeRecursive(context: Context, node: AccessibilityNodeInfo?, depth: Int, sb: StringBuilder) {
            if (node == null) return
            val indent = "  ".repeat(depth)
            val rect = Rect()
            node.getBoundsInScreen(rect)

            val pkg = node.packageName?.toString() ?: ""
            val id = node.viewIdResourceName ?: "null_id"
            val text = node.text?.toString() ?: ""
            val desc = node.contentDescription?.toString() ?: ""
            val cls = node.className?.toString()?.substringAfterLast('.') ?: "View"
            val click = if (node.isClickable) "clickable" else "not_clickable"

            val nodeStr = "$indent[$cls] pkg=$pkg | id=$id | txt='$text' | desc='$desc' | $click | bounds=(${rect.left},${rect.top}-${rect.right},${rect.bottom})"
            DiagLog.log(context, nodeStr)
            sb.appendLine(nodeStr)

            for (i in 0 until node.childCount) {
                dumpNodeRecursive(context, node.getChild(i), depth + 1, sb)
            }
        }

        fun clickMediaNode(context: Context, isNext: Boolean): Result<String> {
            val service = activeInstance?.get()
            if (service == null) {
                val err = "Erişilebilirlik servisi etkin değil, önce Ayarlar'dan aç"
                DiagLog.log(context, "[ACCESSIBILITY] $err")
                return Result.failure(IllegalStateException(err))
            }

            val visibleWindows = service.windows ?: emptyList()
            val allWindowPkgs = mutableListOf<String>()
            val targetRoots = mutableListOf<AccessibilityNodeInfo>()

            for (window in visibleWindows) {
                val root = window.root ?: continue
                val pkg = root.packageName?.toString() ?: "unknown"
                allWindowPkgs.add(pkg)
                if (pkg in TARGET_PACKAGES) {
                    targetRoots.add(root)
                }
            }

            if (targetRoots.isEmpty()) {
                val notFoundMsg = "Hedef paket (${TARGET_PACKAGES.joinToString()}) penceresi bulunamadı. Görünen pencereler: $allWindowPkgs"
                DiagLog.log(context, "[ACCESSIBILITY] $notFoundMsg")
                return Result.failure(IllegalStateException(notFoundMsg))
            }

            val actionName = if (isNext) "NEXT" else "PREV"
            val keywords = if (isNext) {
                listOf("next", "forward", "skip", "ileri")
            } else {
                listOf("prev", "last", "back", "rewind", "geri")
            }

            DiagLog.log(context, "[ACCESSIBILITY] $actionName düğmesi aranıyor (Hedef Paketler: $TARGET_PACKAGES, Kelimeler: $keywords)...")

            return try {
                var matchedNode: AccessibilityNodeInfo? = null
                for (root in targetRoots) {
                    matchedNode = findMatchingClickableNode(root, keywords)
                    if (matchedNode != null) break
                }

                if (matchedNode != null) {
                    val pkg = matchedNode.packageName?.toString() ?: "unknown"
                    val rect = Rect()
                    matchedNode.getBoundsInScreen(rect)
                    val id = matchedNode.viewIdResourceName ?: "null_id"
                    val desc = matchedNode.contentDescription?.toString() ?: ""
                    val txt = matchedNode.text?.toString() ?: ""

                    DiagLog.log(
                        context,
                        "[ACCESSIBILITY] Düğüm bulundu: pkg=$pkg | id=$id | txt='$txt' | desc='$desc' | bounds=(${rect.left},${rect.top}-${rect.right},${rect.bottom})"
                    )
                    val clicked = matchedNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    val resMsg = "performAction(ACTION_CLICK) sonucu: $clicked"
                    DiagLog.log(context, "[ACCESSIBILITY] $resMsg")
                    Result.success(resMsg)
                } else {
                    DiagLog.log(context, "[ACCESSIBILITY] $actionName için düğüm bulunamadı!")
                    val clickableNodes = mutableListOf<AccessibilityNodeInfo>()
                    for (root in targetRoots) {
                        collectClickableNodes(root, clickableNodes, limit = 30)
                        if (clickableNodes.size >= 30) break
                    }
                    DiagLog.log(context, "[ACCESSIBILITY] Hedef paketlerdeki ilk ${clickableNodes.size} clickable düğüm:")
                    clickableNodes.forEachIndexed { idx, cNode ->
                        val rect = Rect()
                        cNode.getBoundsInScreen(rect)
                        val cPkg = cNode.packageName?.toString() ?: ""
                        val cId = cNode.viewIdResourceName ?: "null_id"
                        val cTxt = cNode.text?.toString() ?: ""
                        val cDesc = cNode.contentDescription?.toString() ?: ""
                        val cCls = cNode.className?.toString()?.substringAfterLast('.') ?: "View"
                        DiagLog.log(
                            context,
                            "  #${idx + 1}: [$cCls] pkg=$cPkg | id=$cId | txt='$cTxt' | desc='$cDesc' | bounds=(${rect.left},${rect.top}-${rect.right},${rect.bottom})"
                        )
                    }
                    Result.failure(NoSuchElementException("Düğüm bulunamadı"))
                }
            } catch (t: Throwable) {
                DiagLog.log(context, "[ACCESSIBILITY HATA] Tıklama hatası: ${t.message}")
                Result.failure(t)
            }
        }

        private fun findMatchingClickableNode(root: AccessibilityNodeInfo, keywords: List<String>): AccessibilityNodeInfo? {
            val queue = ArrayDeque<AccessibilityNodeInfo>()
            queue.add(root)

            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()
                val id = current.viewIdResourceName?.lowercase() ?: ""
                val desc = current.contentDescription?.toString()?.lowercase() ?: ""
                val txt = current.text?.toString()?.lowercase() ?: ""

                val matches = keywords.any { kw ->
                    id.contains(kw) || desc.contains(kw) || txt.contains(kw)
                }

                if (matches && current.isClickable) {
                    return current
                }

                for (i in 0 until current.childCount) {
                    current.getChild(i)?.let { queue.add(it) }
                }
            }
            return null
        }

        private fun collectClickableNodes(node: AccessibilityNodeInfo?, list: MutableList<AccessibilityNodeInfo>, limit: Int) {
            if (node == null || list.size >= limit) return
            if (node.isClickable) {
                list.add(node)
                if (list.size >= limit) return
            }
            for (i in 0 until node.childCount) {
                collectClickableNodes(node.getChild(i), list, limit)
                if (list.size >= limit) return
            }
        }
    }
}

