package com.astraj.launcher.diagnostic

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.HandlerThread
import android.os.Message
import kotlinx.coroutines.delay
import java.io.BufferedReader
import java.io.InputStreamReader
import java.lang.reflect.Constructor
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method

/**
 * Controlled Diagnostic Command Dispatcher for Topway Automotive Head Units.
 * Encapsulates three targeted experimental strategies:
 * - Strategy A: Direct TWUtil reflection (safe domain list only: 0x0201, 0x0200)
 * - Strategy B: Broadcast elimination testing with 2-second logcat verification
 * - Strategy C: Accessibility Service UI tree fallback
 */
object TwCommandSender {

    private const val CANDIDATE_NEXT = 19
    private const val CANDIDATE_PREV = 21
    private const val WHAT_DOMAIN = 0x0201

    // State for TWUtil addHandler listener
    private var handlerThread: HandlerThread? = null
    private var twUtilListenerInstance: Any? = null
    private var isHandlerListening = false

    fun isListeningTwUtil(): Boolean = isHandlerListening

    // =========================================================================
    // STRATEGY A: TWUtil Reflection
    // =========================================================================

    fun executeStrategyA(context: Context, isNext: Boolean): Result<String> {
        val actionName = if (isNext) "NEXT (keyCode: 19)" else "PREV (keyCode: 21)"
        val keyCode = if (isNext) CANDIDATE_NEXT else CANDIDATE_PREV

        DiagLog.log(context, "\n==================================================")
        DiagLog.log(context, "[STRATEGY A: TWUtil] Başlatılıyor: $actionName")
        DiagLog.log(context, "==================================================")

        return try {
            // 1. Locate TWUtil class
            val twClass = findTwUtilClass()
            if (twClass == null) {
                val err = "TWUtil sınıfı (android.tw.john.TWUtil / com.tw.john.TWUtil / android.tw.TWUtil) bulunamadı!"
                DiagLog.log(context, "[STRATEGY A HATA] $err")
                return Result.failure(ClassNotFoundException(err))
            }
            DiagLog.log(context, "[A.1] Sınıf bulundu: ${twClass.name}")

            // 2. Instantiate TWUtil object
            val instance = instantiateTwUtil(twClass)
            if (instance == null) {
                val err = "TWUtil nesnesi örneklendirilemedi (uygun constructor bulunamadı veya çağrılamadı)."
                DiagLog.log(context, "[STRATEGY A HATA] $err")
                return Result.failure(IllegalStateException(err))
            }
            DiagLog.log(context, "[A.2] TWUtil nesnesi örneklendi: $instance")

            // 3. Call open(short[]) with safe candidates only
            // Strictly test: [0x0201], [0x0200], [0x0201, 0x0200]
            val safeDomains = listOf(
                shortArrayOf(0x0201.toShort()),
                shortArrayOf(0x0200.toShort()),
                shortArrayOf(0x0201.toShort(), 0x0200.toShort())
            )

            val openMethod = findOpenMethod(twClass)
            if (openMethod != null) {
                for (domain in safeDomains) {
                    val domainHex = domain.joinToString(", ") { "0x" + Integer.toHexString(it.toInt() and 0xFFFF) }
                    try {
                        val openResult = openMethod.invoke(instance, domain)
                        DiagLog.log(context, "[A.3] open([$domainHex]) çağrıldı -> Dönüş: $openResult")
                    } catch (t: Throwable) {
                        logReflectionError(context, "open([$domainHex])", t)
                    }
                }
            } else {
                DiagLog.log(context, "[A.3] open(short[]) metodu bulunamadı, bu adım atlandı.")
            }

            // 4. Call start() if available
            try {
                val startMethod = twClass.methods.firstOrNull { it.name == "start" && it.parameterTypes.isEmpty() }
                if (startMethod != null) {
                    val startRes = startMethod.invoke(instance)
                    DiagLog.log(context, "[A.4] start() çağrıldı -> Dönüş: $startRes")
                } else {
                    DiagLog.log(context, "[A.4] start() metodu yok.")
                }
            } catch (t: Throwable) {
                logReflectionError(context, "start()", t)
            }

            // 5. Call write(...) variants: write(int, int), write(int, int, int), write(int, int, int, Object)
            DiagLog.log(context, "[A.5] write(...) çağrıları deneniyor (what=0x0201, arg=$keyCode)...")
            val writeSuccess = tryWriteVariants(context, twClass, instance, WHAT_DOMAIN, keyCode)

            // 6. Call stop() and close() if present
            try {
                val stopMethod = twClass.methods.firstOrNull { it.name == "stop" && it.parameterTypes.isEmpty() }
                if (stopMethod != null) {
                    val stopRes = stopMethod.invoke(instance)
                    DiagLog.log(context, "[A.6] stop() çağrıldı -> Dönüş: $stopRes")
                }
            } catch (t: Throwable) {
                logReflectionError(context, "stop()", t)
            }

            try {
                val closeMethod = twClass.methods.firstOrNull { it.name == "close" && it.parameterTypes.isEmpty() }
                if (closeMethod != null) {
                    val closeRes = closeMethod.invoke(instance)
                    DiagLog.log(context, "[A.6] close() çağrıldı -> Dönüş: $closeRes")
                }
            } catch (t: Throwable) {
                logReflectionError(context, "close()", t)
            }

            val resultMsg = "Strateji A ($actionName) tamamlandı (writeSuccess=$writeSuccess)"
            DiagLog.log(context, "[STRATEGY A SONUÇ] $resultMsg\n")
            Result.success(resultMsg)
        } catch (t: Throwable) {
            val root = unwrapInvocationTargetException(t)
            DiagLog.log(context, "[STRATEGY A KRİTİK HATA] ${root.javaClass.simpleName}: ${root.message}")
            Result.failure(root)
        }
    }

    // =========================================================================
    // STRATEGY A2: TWUtil write byte[] (open -> start -> write -> stop -> close)
    // =========================================================================

    fun executeStrategyA2(context: Context, isNext: Boolean): Result<String> {
        val actionName = if (isNext) "NEXT (byte: 0x13)" else "PREV (byte: 0x15)"
        val cmdByte = if (isNext) 0x13.toByte() else 0x15.toByte()
        val payload = byteArrayOf(1, cmdByte)
        val payloadHex = payload.joinToString(" ") { "0x%02X".format(it) }

        // Start 5-second logcat capture automatically
        LogcatCapture.startCapture(context, durationSeconds = 5)

        DiagLog.log(context, "\n==================================================")
        DiagLog.log(context, "[STRATEGY A2: write byte[]] Başlatılıyor: $actionName")
        DiagLog.log(context, "==================================================")

        return try {
            val twClass = findTwUtilClass()
            if (twClass == null) {
                val err = "TWUtil sınıfı (android.tw.john.TWUtil / com.tw.john.TWUtil / android.tw.TWUtil) bulunamadı!"
                DiagLog.log(context, "[A2 HATA] $err")
                return Result.failure(ClassNotFoundException(err))
            }
            DiagLog.log(context, "[A2.1] Sınıf bulundu: ${twClass.name}")

            val instance = instantiateTwUtil(twClass)
            if (instance == null) {
                val err = "TWUtil nesnesi örneklendirilemedi."
                DiagLog.log(context, "[A2 HATA] $err")
                return Result.failure(IllegalStateException(err))
            }
            DiagLog.log(context, "[A2.2] TWUtil nesnesi örneklendi: $instance")

            // open([0x201])
            val openMethod = findOpenMethod(twClass)
            if (openMethod != null) {
                try {
                    val openRes = openMethod.invoke(instance, shortArrayOf(0x0201.toShort()))
                    DiagLog.log(context, "[A2.3] open([0x201]) çağrıldı -> Dönüş: $openRes")
                } catch (t: Throwable) {
                    logReflectionError(context, "open([0x201])", t)
                }
            } else {
                DiagLog.log(context, "[A2.3] open(short[]) metodu bulunamadı.")
            }

            // start()
            try {
                val startMethod = twClass.methods.firstOrNull { it.name == "start" && it.parameterTypes.isEmpty() }
                if (startMethod != null) {
                    val startRes = startMethod.invoke(instance)
                    DiagLog.log(context, "[A2.4] start() çağrıldı -> Dönüş: $startRes")
                } else {
                    DiagLog.log(context, "[A2.4] start() metodu bulunamadı.")
                }
            } catch (t: Throwable) {
                logReflectionError(context, "start()", t)
            }

            // write(0x201, 0, 0, byteArrayOf(1, 0x13 / 0x15))
            DiagLog.log(context, "[A2.5] write(0x201, 0, 0, [$payloadHex]) çağrılıyor...")
            var writeDone = false
            for (method in twClass.methods.filter { it.name == "write" }) {
                val p = method.parameterTypes
                if (p.size == 4 &&
                    p[0] == Int::class.javaPrimitiveType &&
                    p[1] == Int::class.javaPrimitiveType &&
                    p[2] == Int::class.javaPrimitiveType
                ) {
                    try {
                        method.isAccessible = true
                        val writeRes = method.invoke(instance, WHAT_DOMAIN, 0, 0, payload)
                        DiagLog.log(context, "  -> write(${p.joinToString { it.simpleName }}) çağrıldı -> Dönüş: $writeRes")
                        writeDone = true
                    } catch (t: Throwable) {
                        logReflectionError(context, "write(${p.joinToString { it.simpleName }})", t)
                    }
                }
            }
            if (!writeDone) {
                DiagLog.log(context, "  -> Uygun write(int, int, int, byte[]/Object) metodu bulunamadı!")
            }

            // stop()
            try {
                val stopMethod = twClass.methods.firstOrNull { it.name == "stop" && it.parameterTypes.isEmpty() }
                if (stopMethod != null) {
                    val stopRes = stopMethod.invoke(instance)
                    DiagLog.log(context, "[A2.6] stop() çağrıldı -> Dönüş: $stopRes")
                }
            } catch (t: Throwable) {
                logReflectionError(context, "stop()", t)
            }

            // close()
            try {
                val closeMethod = twClass.methods.firstOrNull { it.name == "close" && it.parameterTypes.isEmpty() }
                if (closeMethod != null) {
                    val closeRes = closeMethod.invoke(instance)
                    DiagLog.log(context, "[A2.7] close() çağrıldı -> Dönüş: $closeRes")
                }
            } catch (t: Throwable) {
                logReflectionError(context, "close()", t)
            }

            val resultMsg = "Strateji A2 ($actionName) tamamlandı (writeDone=$writeDone)"
            DiagLog.log(context, "[STRATEGY A2 SONUÇ] $resultMsg\n")
            Result.success(resultMsg)
        } catch (t: Throwable) {
            val root = unwrapInvocationTargetException(t)
            DiagLog.log(context, "[STRATEGY A2 HATA] ${root.javaClass.simpleName}: ${root.message}")
            Result.failure(root)
        }
    }

    fun executeStrategyA3(context: Context, isNext: Boolean): Result<String> {
        val keyCode = if (isNext) 19 else 21
        val actionName = if (isNext) "NEXT (what=0x201, arg1=1, arg2=19)" else "PREV (what=0x201, arg1=1, arg2=21)"

        // 5 saniyelik logcat kaydı başlat
        LogcatCapture.startCapture(context, durationSeconds = 5)

        DiagLog.log(context, "\n==================================================")
        DiagLog.log(context, "[STRATEGY A3: write(what=0x201, 1, $keyCode)] Başlatılıyor: $actionName")
        DiagLog.log(context, "==================================================")

        return try {
            val twClass = findTwUtilClass()
            if (twClass == null) {
                val err = "TWUtil sınıfı bulunamadı!"
                DiagLog.log(context, "[A3 HATA] $err")
                return Result.failure(ClassNotFoundException(err))
            }
            DiagLog.log(context, "[A3.1] Sınıf bulundu: ${twClass.name}")

            val instance = instantiateTwUtil(twClass)
            if (instance == null) {
                val err = "TWUtil nesnesi örneklendirilemedi."
                DiagLog.log(context, "[A3 HATA] $err")
                return Result.failure(IllegalStateException(err))
            }
            DiagLog.log(context, "[A3.2] TWUtil nesnesi örneklendi: $instance")

            // open([0x201])
            val openMethod = findOpenMethod(twClass)
            if (openMethod != null) {
                try {
                    val openRes = openMethod.invoke(instance, shortArrayOf(0x0201.toShort()))
                    DiagLog.log(context, "[A3.3] open([0x201]) çağrıldı -> Dönüş: $openRes")
                } catch (t: Throwable) {
                    logReflectionError(context, "open([0x201])", t)
                }
            } else {
                DiagLog.log(context, "[A3.3] open(short[]) metodu bulunamadı.")
            }

            // start()
            try {
                val startMethod = twClass.methods.firstOrNull { it.name == "start" && it.parameterTypes.isEmpty() }
                if (startMethod != null) {
                    val startRes = startMethod.invoke(instance)
                    DiagLog.log(context, "[A3.4] start() çağrıldı -> Dönüş: $startRes")
                } else {
                    DiagLog.log(context, "[A3.4] start() metodu bulunamadı.")
                }
            } catch (t: Throwable) {
                logReflectionError(context, "start()", t)
            }

            // write(what=0x201, arg1=1, arg2=19 veya 21)
            DiagLog.log(context, "[A3.5] write(0x201, 1, $keyCode) çağrılıyor...")
            var writeDone = false
            for (method in twClass.methods.filter { it.name == "write" }) {
                val p = method.parameterTypes
                if (p.size == 3 &&
                    p[0] == Int::class.javaPrimitiveType &&
                    p[1] == Int::class.javaPrimitiveType &&
                    p[2] == Int::class.javaPrimitiveType
                ) {
                    try {
                        method.isAccessible = true
                        val writeRes = method.invoke(instance, 0x0201, 1, keyCode)
                        DiagLog.log(context, "  -> write(int, int, int) çağrıldı -> Dönüş: $writeRes")
                        writeDone = true
                    } catch (t: Throwable) {
                        logReflectionError(context, "write(int, int, int)", t)
                    }
                }
            }

            if (!writeDone) {
                DiagLog.log(context, "  -> Uygun write(int, int, int) metodu bulunamadı!")
            }

            // stop()
            try {
                val stopMethod = twClass.methods.firstOrNull { it.name == "stop" && it.parameterTypes.isEmpty() }
                if (stopMethod != null) {
                    val stopRes = stopMethod.invoke(instance)
                    DiagLog.log(context, "[A3.6] stop() çağrıldı -> Dönüş: $stopRes")
                }
            } catch (t: Throwable) {
                logReflectionError(context, "stop()", t)
            }

            // close()
            try {
                val closeMethod = twClass.methods.firstOrNull { it.name == "close" && it.parameterTypes.isEmpty() }
                if (closeMethod != null) {
                    val closeRes = closeMethod.invoke(instance)
                    DiagLog.log(context, "[A3.7] close() çağrıldı -> Dönüş: $closeRes")
                }
            } catch (t: Throwable) {
                logReflectionError(context, "close()", t)
            }

            val resultMsg = "Strateji A3 ($actionName) tamamlandı (writeDone=$writeDone)"
            DiagLog.log(context, "[STRATEGY A3 SONUÇ] $resultMsg\n")
            Result.success(resultMsg)
        } catch (t: Throwable) {
            val root = unwrapInvocationTargetException(t)
            DiagLog.log(context, "[STRATEGY A3 HATA] ${root.javaClass.simpleName}: ${root.message}")
            Result.failure(root)
        }
    }

    fun executeCompileTest(context: Context): Result<String> {
        DiagLog.log(context, "\n==================================================")
        DiagLog.log(context, "[DERLEME TESTİ] cmd package compile -m speed-profile -f com.astraj.launcher")
        DiagLog.log(context, "==================================================")
        return try {
            val cmd = "cmd package compile -m speed-profile -f com.astraj.launcher"
            DiagLog.log(context, "Komut yürütülüyor: $cmd")
            val process = Runtime.getRuntime().exec(cmd)
            val stdout = process.inputStream.bufferedReader().use { it.readText() }
            val stderr = process.errorStream.bufferedReader().use { it.readText() }
            val exitCode = process.waitFor()

            DiagLog.log(context, "[DERLEME ÇIKIŞ KODU] $exitCode")
            if (stdout.isNotBlank()) DiagLog.log(context, "[DERLEME STDOUT] $stdout")
            if (stderr.isNotBlank()) DiagLog.log(context, "[DERLEME STDERR] $stderr")

            val msg = "Exit: $exitCode | Out: ${stdout.trim()} | Err: ${stderr.trim()}"
            Result.success(msg)
        } catch (t: Throwable) {
            val err = "Komut çalıştırma hatası: ${t.message}"
            DiagLog.log(context, "[DERLEME HATA] $err")
            Result.failure(t)
        }
    }

    private fun findTwUtilClass(): Class<*>? {
        val names = listOf(
            "android.tw.john.TWUtil",
            "com.tw.john.TWUtil",
            "android.tw.TWUtil"
        )
        for (name in names) {
            try {
                return Class.forName(name)
            } catch (ignored: ClassNotFoundException) {}
        }
        return null
    }

    private fun instantiateTwUtil(clazz: Class<*>): Any? {
        // Try parameterless constructor
        try {
            val ctor = clazz.getDeclaredConstructor()
            ctor.isAccessible = true
            return ctor.newInstance()
        } catch (ignored: Throwable) {}

        // Try single int constructor with 0
        try {
            val ctor = clazz.getDeclaredConstructor(Int::class.javaPrimitiveType)
            ctor.isAccessible = true
            return ctor.newInstance(0)
        } catch (ignored: Throwable) {}

        return null
    }

    private fun findOpenMethod(clazz: Class<*>): Method? {
        return clazz.methods.firstOrNull { method ->
            method.name == "open" &&
                    method.parameterTypes.size == 1 &&
                    method.parameterTypes[0] == ShortArray::class.java
        }
    }

    private fun tryWriteVariants(
        context: Context,
        clazz: Class<*>,
        instance: Any,
        what: Int,
        arg: Int
    ): Boolean {
        var anyExecuted = false

        clazz.methods.filter { it.name == "write" }.forEach { method ->
            val p = method.parameterTypes
            try {
                method.isAccessible = true
                val result = when {
                    // write(int what, int arg)
                    p.size == 2 && p[0] == Int::class.javaPrimitiveType && p[1] == Int::class.javaPrimitiveType -> {
                        anyExecuted = true
                        method.invoke(instance, what, arg)
                    }
                    // write(int what, int arg1, int arg2)
                    p.size == 3 && p[0] == Int::class.javaPrimitiveType && p[1] == Int::class.javaPrimitiveType && p[2] == Int::class.javaPrimitiveType -> {
                        anyExecuted = true
                        method.invoke(instance, what, arg, 0)
                    }
                    // write(int what, int arg1, int arg2, Object obj)
                    p.size == 4 && p[0] == Int::class.javaPrimitiveType && p[1] == Int::class.javaPrimitiveType && p[2] == Int::class.javaPrimitiveType -> {
                        anyExecuted = true
                        method.invoke(instance, what, arg, 0, null)
                    }
                    else -> null
                }
                if (result != null) {
                    DiagLog.log(context, "  -> write(${p.joinToString { it.simpleName }}) çağrıldı -> Dönüş: $result")
                }
            } catch (t: Throwable) {
                logReflectionError(context, "write(${p.joinToString { it.simpleName }})", t)
            }
        }

        if (!anyExecuted) {
            DiagLog.log(context, "  -> Uygun write(int, ...) metodu bulunamadı!")
        }
        return anyExecuted
    }

    // TWUtil addHandler listener toggle
    fun toggleTwUtilListener(context: Context): Boolean {
        return if (isHandlerListening) {
            stopTwUtilListener(context)
            false
        } else {
            startTwUtilListener(context)
            true
        }
    }

    private fun startTwUtilListener(context: Context) {
        if (isHandlerListening) return
        DiagLog.log(context, "[TWUtil Listener] Dinleyici başlatılıyor...")

        try {
            val twClass = findTwUtilClass()
            if (twClass == null) {
                DiagLog.log(context, "[TWUtil Listener HATA] TWUtil sınıfı bulunamadı.")
                return
            }

            val instance = instantiateTwUtil(twClass)
            if (instance == null) {
                DiagLog.log(context, "[TWUtil Listener HATA] TWUtil nesnesi oluşturulamadı.")
                return
            }
            twUtilListenerInstance = instance

            // 1. open(short[]{0x201})
            val openMethod = findOpenMethod(twClass)
            if (openMethod != null) {
                try {
                    val openRes = openMethod.invoke(instance, shortArrayOf(0x0201.toShort()))
                    DiagLog.log(context, "[TWUtil Listener] open([0x201]) çağrıldı -> Dönüş: $openRes")
                } catch (t: Throwable) {
                    logReflectionError(context, "open([0x201])", t)
                }
            } else {
                DiagLog.log(context, "[TWUtil Listener] open(short[]) metodu bulunamadı.")
            }

            // 2. addHandler
            val thread = HandlerThread("TWUtilListenerThread").apply { start() }
            handlerThread = thread

            val handler = object : Handler(thread.looper) {
                override fun handleMessage(msg: Message) {
                    val whatHex = "0x" + Integer.toHexString(msg.what)
                    val objStr = when (val obj = msg.obj) {
                        is ByteArray -> "byteArray[${obj.size}]: " + obj.joinToString(" ") { "0x%02X".format(it) }
                        null -> "null"
                        else -> obj.toString()
                    }
                    DiagLog.log(context, "[TWUtil MESAJ] what=$whatHex (${msg.what}), arg1=${msg.arg1}, arg2=${msg.arg2}, obj=$objStr")
                }
            }

            // Look for addHandler(String, Handler) or addHandler(Handler)
            var attached = false
            for (method in twClass.methods.filter { it.name.contains("Handler", ignoreCase = true) }) {
                val params = method.parameterTypes
                try {
                    method.isAccessible = true
                    if (params.size == 2 && params[0] == String::class.java && Handler::class.java.isAssignableFrom(params[1])) {
                        method.invoke(instance, "AstraJDiag", handler)
                        DiagLog.log(context, "[TWUtil Listener] ${method.name}(String, Handler) ile bağlandı!")
                        attached = true
                    } else if (params.size == 1 && Handler::class.java.isAssignableFrom(params[0])) {
                        method.invoke(instance, handler)
                        DiagLog.log(context, "[TWUtil Listener] ${method.name}(Handler) ile bağlandı!")
                        attached = true
                    }
                } catch (t: Throwable) {
                    logReflectionError(context, method.name, t)
                }
            }

            if (!attached) {
                DiagLog.log(context, "[TWUtil Listener] addHandler metodu bulunamadı.")
                thread.quitSafely()
                return
            }

            // 3. start()
            try {
                val startMethod = twClass.methods.firstOrNull { it.name == "start" && it.parameterTypes.isEmpty() }
                if (startMethod != null) {
                    val startRes = startMethod.invoke(instance)
                    DiagLog.log(context, "[TWUtil Listener] start() çağrıldı -> Dönüş: $startRes")
                } else {
                    DiagLog.log(context, "[TWUtil Listener] start() metodu bulunamadı.")
                }
            } catch (t: Throwable) {
                logReflectionError(context, "start()", t)
            }

            isHandlerListening = true
            DiagLog.log(context, "[TWUtil Listener] Dinleyici AKTİF. Sistem mesajları dinleniyor.")
        } catch (t: Throwable) {
            logReflectionError(context, "startTwUtilListener", t)
        }
    }

    private fun stopTwUtilListener(context: Context) {
        DiagLog.log(context, "[TWUtil Listener] Dinleyici kapatılıyor...")
        val instance = twUtilListenerInstance
        if (instance != null) {
            try {
                instance.javaClass.methods.firstOrNull { it.name == "stop" && it.parameterTypes.isEmpty() }?.invoke(instance)
                instance.javaClass.methods.firstOrNull { it.name == "close" && it.parameterTypes.isEmpty() }?.invoke(instance)
            } catch (ignored: Throwable) {}
        }
        try {
            handlerThread?.quitSafely()
        } catch (ignored: Throwable) {}
        handlerThread = null
        twUtilListenerInstance = null
        isHandlerListening = false
        DiagLog.log(context, "[TWUtil Listener] Dinleyici KAPATILDI.")
    }

    // =========================================================================
    // STRATEGY B: Broadcast (Eleme Amaçlı)
    // =========================================================================

    suspend fun executeStrategyB(context: Context, isNext: Boolean) {
        val actionType = if (isNext) "NEXT" else "PREV"
        val keyCode = if (isNext) CANDIDATE_NEXT else CANDIDATE_PREV

        val targetActions = if (isNext) {
            listOf(
                "ON_BLINK_NEXT_SOUND",
                "a2dp_Next",
                "com.tw.action.a2dp_Next",
                "com.tw.btservice.action.NEXT"
            )
        } else {
            listOf(
                "ON_BLINK_PREV_SOUND",
                "a2dp_Last",
                "com.tw.action.a2dp_Last",
                "com.tw.btservice.action.PREV"
            )
        }

        DiagLog.log(context, "\n==================================================")
        DiagLog.log(context, "[STRATEGY B: Broadcast] $actionType Testleri Başlatılıyor...")
        DiagLog.log(context, "==================================================")

        for (action in targetActions) {
            // Test 1: Explicit broadcast to com.tw.rightview
            testSingleBroadcast(context, action, keyCode, targetPackage = "com.tw.rightview")

            // Test 2: Implicit broadcast (no package)
            testSingleBroadcast(context, action, keyCode, targetPackage = null)
        }

        DiagLog.log(context, "[STRATEGY B: Broadcast] Tüm $actionType broadcast denemeleri tamamlandı.\n")
    }

    private suspend fun testSingleBroadcast(
        context: Context,
        action: String,
        keyCode: Int,
        targetPackage: String?
    ) {
        val pkgDesc = targetPackage?.let { "package='$it'" } ?: "implicit (paketsiz)"
        DiagLog.log(context, ">>> Gönderiliyor: action='$action' [$pkgDesc], keyCode=$keyCode")

        var logcatProcess: Process? = null
        try {
            // Start reading logcat with -T 1 immediately before broadcasting to catch only fresh output
            logcatProcess = ProcessBuilder("logcat", "-v", "brief", "-T", "1", "-s", "BTModel:D", "blink:D", "rightview:D")
                .redirectErrorStream(true)
                .start()

            val intent = Intent(action).apply {
                if (targetPackage != null) {
                    setPackage(targetPackage)
                }
                putExtra("keyCode", keyCode)
                putExtra("key", keyCode)
                putExtra("what", WHAT_DOMAIN)
                putExtra("event", keyCode)
            }

            // Normal sendBroadcast (no sendBroadcastAsUser to prevent SecurityException)
            context.sendBroadcast(intent)
            DiagLog.log(context, "  -> Broadcast fırlatıldı. 2 saniye logcat tepkisi dinleniyor...")

            // Monitor logcat for 2 seconds
            val responses = captureLogcatFromProcess(logcatProcess, 2000L)
            if (responses.isEmpty()) {
                DiagLog.log(context, "  -> (2 sn içinde rightview/BTModel/blink satırı düşmedi)")
            } else {
                DiagLog.log(context, "  -> [TEPKİ YAKALANDI - ${responses.size} satır]:")
                responses.forEach { DiagLog.log(context, "     * $it") }
            }
        } catch (t: Throwable) {
            DiagLog.log(context, "  [HATA] Broadcast gönderilemedi: ${t.javaClass.simpleName}: ${t.message}")
        } finally {
            try {
                logcatProcess?.destroy()
            } catch (ignored: Exception) {}
        }
    }

    private suspend fun captureLogcatFromProcess(process: Process, timeoutMs: Long): List<String> {
        val captured = mutableListOf<String>()
        try {
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val startTime = System.currentTimeMillis()

            while (System.currentTimeMillis() - startTime < timeoutMs) {
                if (reader.ready()) {
                    val line = reader.readLine()
                    if (line != null && line.isNotBlank()) {
                        captured.add(line)
                    }
                } else {
                    delay(50)
                }
            }
        } catch (ignored: Exception) {}
        return captured
    }

    private fun logReflectionError(context: Context, step: String, t: Throwable) {
        val root = unwrapInvocationTargetException(t)
        DiagLog.log(context, "  [HATA] $step çağrısında hata: ${root.javaClass.simpleName}: ${root.message}")
    }

    private fun unwrapInvocationTargetException(t: Throwable): Throwable {
        return if (t is InvocationTargetException && t.targetException != null) {
            t.targetException
        } else t
    }
}

