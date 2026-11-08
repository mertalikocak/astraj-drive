package com.astraj.launcher.service

import android.util.Log
import java.util.concurrent.Executors

/**
 * Topway TWUtil hardware media key sender via reflection.
 * Validated on Topway car unit: 0x201 domain with keycodes 19 (Next) and 21 (Prev).
 */
object TwMediaKeys {

    private const val TAG = "TwMediaKeys"
    private const val WHAT = 0x0201
    private const val KEY_NEXT = 19
    private const val KEY_PREV = 21

    private val executor = Executors.newSingleThreadExecutor()

    fun next() {
        executor.execute { sendKey(KEY_NEXT) }
    }

    fun prev() {
        executor.execute { sendKey(KEY_PREV) }
    }

    private fun sendKey(key: Int) {
        val cls = try {
            Class.forName("android.tw.john.TWUtil")
        } catch (e: ClassNotFoundException) {
            // Emülatör veya TWUtil olmayan sistemlerde sessizce çık
            return
        }

        try {
            val util = cls.getConstructor().newInstance()

            try {
                // open(ShortArray)
                val openMethod = cls.methods.firstOrNull {
                    it.name == "open" &&
                    it.parameterTypes.size == 1 &&
                    it.parameterTypes[0] == ShortArray::class.java
                }
                openMethod?.invoke(util, shortArrayOf(WHAT.toShort()))

                // start()
                val startMethod = cls.methods.firstOrNull {
                    it.name == "start" && it.parameterTypes.isEmpty()
                }
                startMethod?.invoke(util)

                // write(Int, Int, Int) -> (0x201, 1, key)
                val writeMethod = cls.methods.firstOrNull {
                    it.name == "write" &&
                    it.parameterTypes.size == 3 &&
                    it.parameterTypes[0] == Int::class.javaPrimitiveType &&
                    it.parameterTypes[1] == Int::class.javaPrimitiveType &&
                    it.parameterTypes[2] == Int::class.javaPrimitiveType
                }
                writeMethod?.invoke(util, WHAT, 1, key)
            } finally {
                // stop() ve close() çağır (finally içinde, her biri ayrı try/catch)
                try {
                    val stopMethod = cls.methods.firstOrNull {
                        it.name == "stop" && it.parameterTypes.isEmpty()
                    }
                    stopMethod?.invoke(util)
                } catch (t: Throwable) {
                    Log.w(TAG, "stop() failed: ${t.message}")
                }

                try {
                    val closeMethod = cls.methods.firstOrNull {
                        it.name == "close" && it.parameterTypes.isEmpty()
                    }
                    closeMethod?.invoke(util)
                } catch (t: Throwable) {
                    Log.w(TAG, "close() failed: ${t.message}")
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "sendKey($key) failed: ${t.message}")
        }
    }
}

