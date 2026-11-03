package com.astraj.launcher.diagnostic

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import java.io.BufferedReader
import java.io.InputStreamReader
import java.lang.reflect.Modifier
import java.util.concurrent.TimeUnit

/**
 * Read-Only Discovery and Inspection Engine for Topway (Allwinner) Head Units.
 * Executes reflection inspection, PackageManager queries, and shell property probes
 * WITHOUT sending any destructive or unverified commands to the hardware MCU.
 */
object TwProbe {

    fun runFullProbe(context: Context) {
        DiagLog.log(context, "==================================================")
        DiagLog.log(context, ">>> TOPWAY DISCOVERY PROBE BAŞLATILDI <<<")
        DiagLog.log(context, "==================================================")

        // 1. TWUtil Reflection Inspection
        probeTwUtilClasses(context)

        // 2. PackageManager Inspection: com.tw.rightview
        probeRightviewComponents(context)

        // 3. Broadcast Receivers Query
        probeBroadcastReceivers(context)

        // 4. All Topway Packages Scan
        probeTopwayPackages(context)

        // 5. Shell & System Property Probes
        probeShellProperties(context)

        DiagLog.log(context, "==================================================")
        DiagLog.log(context, ">>> TOPWAY DISCOVERY PROBE TAMAMLANDI <<<")
        DiagLog.log(context, "==================================================")
    }

    private fun probeTwUtilClasses(context: Context) {
        DiagLog.log(context, "\n--- [1/5] TWUtil Sınıf Taraması ---")
        val candidateClasses = listOf(
            "android.tw.john.TWUtil",
            "com.tw.john.TWUtil",
            "android.tw.TWUtil"
        )

        var foundAny = false
        for (className in candidateClasses) {
            try {
                val clazz = Class.forName(className)
                foundAny = true
                DiagLog.log(context, "[BULUNDU] Sınıf Mevcut: $className")
                DiagLog.log(context, "  -> Superclass: ${clazz.superclass?.name ?: "None"}")
                DiagLog.log(context, "  -> Interfaces: ${clazz.interfaces.joinToString { it.name }.ifEmpty { "None" }}")

                // Constructors
                DiagLog.log(context, "  -> Constructors (${clazz.declaredConstructors.size}):")
                clazz.declaredConstructors.forEach { ctor ->
                    val params = ctor.parameterTypes.joinToString { it.simpleName }
                    val mods = Modifier.toString(ctor.modifiers)
                    DiagLog.log(context, "     * $mods ${ctor.name}($params)")
                }

                // Declared Methods
                DiagLog.log(context, "  -> Declared Methods (${clazz.declaredMethods.size}):")
                clazz.declaredMethods.sortedBy { it.name }.forEach { method ->
                    val params = method.parameterTypes.joinToString { it.simpleName }
                    val ret = method.returnType.simpleName
                    val mods = Modifier.toString(method.modifiers)
                    DiagLog.log(context, "     * $mods $ret ${method.name}($params)")
                }

                // Declared Fields
                DiagLog.log(context, "  -> Declared Fields (${clazz.declaredFields.size}):")
                clazz.declaredFields.forEach { field ->
                    val type = field.type.simpleName
                    val mods = Modifier.toString(field.modifiers)
                    DiagLog.log(context, "     * $mods $type ${field.name}")
                }

            } catch (e: ClassNotFoundException) {
                DiagLog.log(context, "[YOK] Sınıf bulunamadı: $className")
            } catch (t: Throwable) {
                DiagLog.log(context, "[HATA] $className incelenirken hata: ${t.javaClass.simpleName}: ${t.message}")
            }
        }

        if (!foundAny) {
            DiagLog.log(context, "[SONUÇ] TWUtil sınıflarından hiçbiri ClassLoader'da bulunamadı.")
        }
    }

    private fun probeRightviewComponents(context: Context) {
        DiagLog.log(context, "\n--- [2/5] com.tw.rightview Paket Bileşenleri ---")
        val targetPackage = "com.tw.rightview"
        val pm = context.packageManager

        try {
            val flags = PackageManager.GET_ACTIVITIES or
                    PackageManager.GET_SERVICES or
                    PackageManager.GET_RECEIVERS or
                    PackageManager.GET_PROVIDERS or
                    PackageManager.GET_PERMISSIONS

            val pkgInfo = getPackageInfoCompat(pm, targetPackage, flags)
            if (pkgInfo == null) {
                DiagLog.log(context, "[UYARI] $targetPackage paketi cihazda yüklü değil!")
                return
            }

            DiagLog.log(context, "Paket bulundu: $targetPackage (Version: ${pkgInfo.versionName}, code: ${getPackageVersionCode(pkgInfo)})")

            // Activities
            val activities = pkgInfo.activities ?: emptyArray()
            DiagLog.log(context, "  -> Activities (${activities.size}):")
            activities.forEach { act ->
                DiagLog.log(context, "     * ${act.name} [exported=${act.exported}, enabled=${act.enabled}, perm=${act.permission ?: "none"}]")
            }

            // Services
            val services = pkgInfo.services ?: emptyArray()
            DiagLog.log(context, "  -> Services (${services.size}):")
            services.forEach { srv ->
                DiagLog.log(context, "     * ${srv.name} [exported=${srv.exported}, enabled=${srv.enabled}, perm=${srv.permission ?: "none"}]")
            }

            // Receivers
            val receivers = pkgInfo.receivers ?: emptyArray()
            DiagLog.log(context, "  -> Broadcast Receivers (${receivers.size}):")
            receivers.forEach { rc ->
                DiagLog.log(context, "     * ${rc.name} [exported=${rc.exported}, enabled=${rc.enabled}, perm=${rc.permission ?: "none"}]")
            }

            // Providers
            val providers = pkgInfo.providers ?: emptyArray()
            DiagLog.log(context, "  -> Content Providers (${providers.size}):")
            providers.forEach { pr ->
                DiagLog.log(context, "     * ${pr.name} [auth=${pr.authority}, exported=${pr.exported}, enabled=${pr.enabled}]")
            }

        } catch (t: Throwable) {
            DiagLog.log(context, "[HATA] $targetPackage sorgulanırken hata: ${t.message}")
        }
    }

    private fun probeBroadcastReceivers(context: Context) {
        DiagLog.log(context, "\n--- [3/5] Broadcast Receiver Action Taraması ---")
        DiagLog.log(context, "NOT: runtime'da registerReceiver ile kaydedilenler bu sorguda görünmez, sadece manifest receiver'ları listelenir.")

        val actions = listOf(
            "com.tw.btservice.action.NEXT",
            "com.tw.action.a2dp_Next",
            "a2dp_Next",
            "ON_BLINK_NEXT_SOUND",
            "com.tw.btservice.action.PREV",
            "com.tw.btservice.action.LAST",
            "com.tw.action.a2dp_Last",
            "a2dp_Last",
            "ON_BLINK_PREV_SOUND",
            "com.tw.bt.event"
        )

        val pm = context.packageManager
        for (action in actions) {
            try {
                val intent = Intent(action)
                val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryBroadcastReceivers(intent, PackageManager.ResolveInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryBroadcastReceivers(intent, 0)
                }

                if (resolveInfos.isEmpty()) {
                    DiagLog.log(context, "  * Action: '$action' -> 0 alıcı bulundu")
                } else {
                    DiagLog.log(context, "  * Action: '$action' -> [${resolveInfos.size} ALICI BULUNDU]:")
                    resolveInfos.forEach { ri ->
                        val actInfo = ri.activityInfo
                        DiagLog.log(context, "     -> ${actInfo.packageName} / ${actInfo.name} [exported=${actInfo.exported}, perm=${actInfo.permission ?: "none"}]")
                    }
                }
            } catch (t: Throwable) {
                DiagLog.log(context, "  * Action: '$action' sorgu hatası: ${t.message}")
            }
        }
    }

    private fun probeTopwayPackages(context: Context) {
        DiagLog.log(context, "\n--- [4/5] 'com.tw.' ve 'android.tw.' Paketleri ---")
        val pm = context.packageManager
        try {
            val allPackages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getInstalledPackages(0)
            }

            val twPackages = allPackages.filter {
                it.packageName.startsWith("com.tw.") || it.packageName.startsWith("android.tw.")
            }

            DiagLog.log(context, "Toplam bulunan Topway paketi: ${twPackages.size}")
            twPackages.forEach { pkg ->
                val appInfo = pkg.applicationInfo
                val isSystem = if (appInfo != null) (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 else false
                val sourceDir = appInfo?.sourceDir ?: "unknown"

                val detailedInfo = try {
                    val flags = PackageManager.GET_ACTIVITIES or PackageManager.GET_SERVICES or PackageManager.GET_RECEIVERS
                    getPackageInfoCompat(pm, pkg.packageName, flags)
                } catch (ignored: Exception) {
                    null
                }

                val actCount = detailedInfo?.activities?.size ?: 0
                val srvCount = detailedInfo?.services?.size ?: 0
                val recCount = detailedInfo?.receivers?.size ?: 0

                DiagLog.log(context, "  * ${pkg.packageName} [System=$isSystem, Acts=$actCount, Srvs=$srvCount, Recs=$recCount]")
                DiagLog.log(context, "    Dir: $sourceDir")
            }
        } catch (t: Throwable) {
            DiagLog.log(context, "[HATA] Topway paketleri listelenirken hata: ${t.message}")
        }
    }

    private fun probeShellProperties(context: Context) {
        DiagLog.log(context, "\n--- [5/5] Shell & Sistem Özellikleri Komutları ---")
        val commands = listOf(
            "getprop ro.build.version.release",
            "getprop ro.product.model",
            "getprop ro.build.fingerprint",
            "pm list packages tw",
            "pm path com.tw.rightview",
            "dumpsys package com.tw.rightview"
        )

        for (cmd in commands) {
            DiagLog.log(context, ">>> Komut: $cmd")
            try {
                val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", cmd))
                val stdoutLines = mutableListOf<String>()
                val stderrLines = mutableListOf<String>()

                val outReader = BufferedReader(InputStreamReader(process.inputStream))
                val errReader = BufferedReader(InputStreamReader(process.errorStream))

                var line: String?
                while (outReader.readLine().also { line = it } != null) {
                    line?.let { stdoutLines.add(it) }
                }
                while (errReader.readLine().also { line = it } != null) {
                    line?.let { stderrLines.add(it) }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    process.waitFor(3, TimeUnit.SECONDS)
                } else {
                    process.waitFor()
                }

                if (cmd == "dumpsys package com.tw.rightview") {
                    // Dumpsys is very large, log first 80 lines + summary
                    val preview = stdoutLines.take(80)
                    preview.forEach { DiagLog.log(context, "  [out] $it") }
                    if (stdoutLines.size > 80) {
                        DiagLog.log(context, "  ... (dumpsys ${stdoutLines.size} satırdan ilk 80 satır loglandı)")
                    }
                } else {
                    stdoutLines.forEach { DiagLog.log(context, "  [out] $it") }
                }

                stderrLines.forEach { DiagLog.log(context, "  [err] $it") }

                if (stdoutLines.isEmpty() && stderrLines.isEmpty()) {
                    DiagLog.log(context, "  (Çıktı boş döndü, exitCode=${process.exitValue()})")
                }
            } catch (t: Throwable) {
                DiagLog.log(context, "  [HATA] Komut çalıştırılamadı: ${t.javaClass.simpleName}: ${t.message}")
            }
        }
    }

    private fun getPackageInfoCompat(pm: PackageManager, packageName: String, flags: Int): PackageInfo? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, flags)
            }
        } catch (e: Exception) {
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun getPackageVersionCode(pkg: PackageInfo): Long {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pkg.longVersionCode
        } else {
            pkg.versionCode.toLong()
        }
    }
}

