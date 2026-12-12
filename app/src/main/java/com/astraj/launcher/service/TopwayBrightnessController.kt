package com.astraj.launcher.service

import android.content.Context
import android.provider.Settings
import android.util.Log
import kotlinx.coroutines.delay
import java.lang.reflect.Modifier

enum class ScreenDisplayMode(val code: Int) {
    AUTO(0),
    ALWAYS_DAY(1),
    ALWAYS_NIGHT(2)
}

/**
 * Controls Topway hardware backlight brightness & screen day/night mode via reflection on `android.tw.john.TWUtil`.
 * Verified from head unit logs:
 * - Brightness: `what = 0x0204, arg1 = 0 (day) or 1 (night), arg2 = level (0..10)`
 * - Display mode: `what = 0x0102, arg1 = brightness level (0..10), arg2 = 0 (auto) | 1 (always day) | 2 (always night)`
 */
object TopwayBrightnessController {

    private const val TAG = "TopwayBrightness"
    private const val WHAT_BRIGHTNESS = 0x0204
    private const val WHAT_SCREEN_DISPLAY_MODE = 0x0102
    private const val ARG1_SET_DAY_BRIGHTNESS = 0
    private const val ARG1_SET_NIGHT_BRIGHTNESS = 1
    const val MIN_LEVEL = 0
    const val MAX_LEVEL = 10

    fun setBrightnessLevel(
        context: Context,
        level: Int,
        isNightMode: Boolean = true
    ): Result<Int> {
        val clamped = level.coerceIn(MIN_LEVEL, MAX_LEVEL)
        val arg1 = if (isNightMode) ARG1_SET_NIGHT_BRIGHTNESS else ARG1_SET_DAY_BRIGHTNESS
        val appContext = context.applicationContext

        return writeTwUtil(WHAT_BRIGHTNESS, arg1, clamped).fold(
            onSuccess = {
                // Best-effort sync of Topway system seekbar setting if permission is granted
                try {
                    if (Settings.System.canWrite(appContext)) {
                        Settings.System.putInt(
                            appContext.contentResolver,
                            "brightseekbar_progress0",
                            clamped
                        )
                    }
                } catch (_: Exception) {
                }
                Result.success(clamped)
            },
            onFailure = { t ->
                Log.w(TAG, "setBrightnessLevel($clamped, isNight=$isNightMode) failed", t)
                Result.failure(t)
            }
        )
    }

    fun setScreenDisplayMode(
        context: Context,
        mode: ScreenDisplayMode
    ): Result<Pair<Int, ScreenDisplayMode>> {
        val appContext = context.applicationContext
        val brightnessArg = when (mode) {
            ScreenDisplayMode.AUTO,
            ScreenDisplayMode.ALWAYS_DAY -> readSeekbarProgress(appContext, "brightseekbar_progress1", MAX_LEVEL)
            ScreenDisplayMode.ALWAYS_NIGHT -> readSeekbarProgress(appContext, "brightseekbar_progress2", 1)
        }

        return writeTwUtil(WHAT_SCREEN_DISPLAY_MODE, brightnessArg, mode.code).fold(
            onSuccess = { Result.success(brightnessArg to mode) },
            onFailure = { t ->
                Log.w(TAG, "setScreenDisplayMode($mode, bright=$brightnessArg) failed", t)
                Result.failure(t)
            }
        )
    }

    private fun readSeekbarProgress(context: Context, key: String, defaultValue: Int): Int = try {
        Settings.System.getInt(context.contentResolver, key).coerceIn(MIN_LEVEL, MAX_LEVEL)
    } catch (_: Exception) {
        defaultValue.coerceIn(MIN_LEVEL, MAX_LEVEL)
    }

    private fun writeTwUtil(what: Int, arg1: Int, arg2: Int): Result<Unit> {
        val cls = try {
            Class.forName("android.tw.john.TWUtil")
        } catch (e: ClassNotFoundException) {
            return Result.failure(IllegalStateException("TWUtil sinifi bulunamadi (emulator?)"))
        }

        return try {
            val util = cls.getConstructor().newInstance()
            try {
                val openMethod = cls.methods.firstOrNull {
                    it.name == "open" &&
                        it.parameterTypes.size == 1 &&
                        it.parameterTypes[0] == ShortArray::class.java
                }
                openMethod?.invoke(util, shortArrayOf(what.toShort()))

                val startMethod = cls.methods.firstOrNull {
                    it.name == "start" && it.parameterTypes.isEmpty()
                }
                startMethod?.invoke(util)

                val writeMethod = cls.methods.firstOrNull {
                    it.name == "write" &&
                        it.parameterTypes.size == 3 &&
                        it.parameterTypes[0] == Int::class.javaPrimitiveType &&
                        it.parameterTypes[1] == Int::class.javaPrimitiveType &&
                        it.parameterTypes[2] == Int::class.javaPrimitiveType
                } ?: return Result.failure(IllegalStateException("TWUtil.write(int, int, int) bulunamadi"))

                writeMethod.invoke(util, what, arg1, arg2)
            } finally {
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
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun probeScreenDisplayModeDay(onLog: (String) -> Unit): Result<Unit> {
        val cls = try {
            Class.forName("android.tw.john.TWUtil")
        } catch (e: ClassNotFoundException) {
            return Result.failure(IllegalStateException("TWUtil sinifi bulunamadi (emulator?)"))
        }

        return try {
            val util = cls.getConstructor().newInstance()
            try {
                val openMethod = cls.methods.firstOrNull {
                    it.name == "open" &&
                        it.parameterTypes.size == 1 &&
                        it.parameterTypes[0] == ShortArray::class.java
                }
                openMethod?.invoke(
                    util,
                    shortArrayOf(WHAT_SCREEN_DISPLAY_MODE.toShort(), WHAT_BRIGHTNESS.toShort())
                )

                val startMethod = cls.methods.firstOrNull {
                    it.name == "start" && it.parameterTypes.isEmpty()
                }
                startMethod?.invoke(util)

                delay(400)

                val write2 = cls.methods.firstOrNull {
                    it.name == "write" &&
                        it.parameterTypes.size == 2 &&
                        it.parameterTypes[0] == Int::class.javaPrimitiveType &&
                        it.parameterTypes[1] == Int::class.javaPrimitiveType
                }
                val write3 = cls.methods.firstOrNull {
                    it.name == "write" &&
                        it.parameterTypes.size == 3 &&
                        it.parameterTypes[0] == Int::class.javaPrimitiveType &&
                        it.parameterTypes[1] == Int::class.javaPrimitiveType &&
                        it.parameterTypes[2] == Int::class.javaPrimitiveType
                } ?: return Result.failure(IllegalStateException("TWUtil.write(int, int, int) bulunamadi"))

                onLog("[PROBE 1/8] write(0x0102, 1)")
                write2?.invoke(util, WHAT_SCREEN_DISPLAY_MODE, 1)
                delay(650)

                val probes = listOf(
                    Triple(WHAT_SCREEN_DISPLAY_MODE, 1, 0),
                    Triple(WHAT_SCREEN_DISPLAY_MODE, 0, 1),
                    Triple(WHAT_SCREEN_DISPLAY_MODE, 1, 1),
                    Triple(WHAT_SCREEN_DISPLAY_MODE, 2, 1),
                    Triple(WHAT_SCREEN_DISPLAY_MODE, 0xFF, 1),
                    Triple(WHAT_BRIGHTNESS, 2, 1),
                    Triple(WHAT_BRIGHTNESS, 3, 1)
                )
                probes.forEachIndexed { index, (what, arg1, arg2) ->
                    val whatHex = "0x%04X".format(what)
                    val arg1Hex = if (arg1 == 0xFF) "0xFF" else arg1.toString()
                    onLog("[PROBE ${index + 2}/8] write($whatHex, $arg1Hex, $arg2)")
                    write3.invoke(util, what, arg1, arg2)
                    delay(650)
                }
            } finally {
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
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun readBrightnessLevelsSnapshot(context: Context): String {
        val resolver = context.applicationContext.contentResolver
        fun readInt(key: String): String = try {
            Settings.System.getInt(resolver, key).toString()
        } catch (_: Exception) {
            "?"
        }
        val p0 = readInt("brightseekbar_progress0")
        val p1 = readInt("brightseekbar_progress1")
        val p2 = readInt("brightseekbar_progress2")
        return "bright0=$p0, bright1=$p1, bright2=$p2"
    }

    /**
     * Read-only reflection dump of `android.tw.john.TWUtil` static constants and declared methods.
     */
    fun dumpTwUtilApi(): List<String> {
        val cls = try {
            Class.forName("android.tw.john.TWUtil")
        } catch (_: ClassNotFoundException) {
            return listOf("TWUtil sinifi bulunamadi (emulator veya desteklenmeyen cihaz)")
        } catch (t: Throwable) {
            return listOf("TWUtil yukleme hatasi: ${t.javaClass.simpleName}: ${t.message}")
        }

        val lines = mutableListOf<String>()
        cls.declaredFields
            .filter { Modifier.isStatic(it.modifiers) }
            .sortedBy { it.name }
            .forEach { field ->
                val valueStr = try {
                    field.isAccessible = true
                    when (val raw = field.get(null)) {
                        is Int -> "$raw (0x${Integer.toHexString(raw)})"
                        is Short -> "$raw (0x${Integer.toHexString(raw.toInt() and 0xFFFF)})"
                        else -> raw?.toString() ?: "null"
                    }
                } catch (t: Throwable) {
                    "err:${t.javaClass.simpleName}"
                }
                lines.add("CONST ${field.type.simpleName} ${field.name} = $valueStr")
            }

        cls.declaredMethods
            .sortedBy { it.name }
            .forEach { method ->
                val params = method.parameterTypes.joinToString(", ") { it.simpleName }
                lines.add("METHOD ${method.returnType.simpleName} ${method.name}($params)")
            }

        return lines
    }
}
