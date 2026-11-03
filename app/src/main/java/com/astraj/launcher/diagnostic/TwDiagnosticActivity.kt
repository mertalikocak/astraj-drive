package com.astraj.launcher.diagnostic

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.astraj.launcher.ui.theme.AstraJLauncherTheme
import com.astraj.launcher.ui.theme.OpelCockpitCard
import com.astraj.launcher.ui.theme.OpelCockpitSurface
import com.astraj.launcher.ui.theme.OpelMetallicBorder
import com.astraj.launcher.ui.theme.OpelMetallicDark
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelPureBlack
import com.astraj.launcher.ui.theme.OpelTextMuted
import com.astraj.launcher.ui.theme.OpelTextPrimary
import com.astraj.launcher.ui.theme.OpelTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TwDiagnosticActivity : ComponentActivity() {

    private var countdownJob: Job? = null
    private val countdownTarget = MutableStateFlow<String?>(null) // "DUMP", "NEXT", "PREV"
    private val countdownRemaining = MutableStateFlow<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val target by countdownTarget.collectAsState()
            val remaining by countdownRemaining.collectAsState()

            AstraJLauncherTheme {
                TwDiagnosticScreen(
                    countdownTarget = target,
                    countdownRemaining = remaining,
                    onBackPressed = { finish() },
                    onRunProbe = { executeAsync("Keşif Çalıştırılıyor...") { TwProbe.runFullProbe(applicationContext) } },
                    onStrategyANext = { executeAsync("TWUtil Next Deneniyor...") { TwCommandSender.executeStrategyA(applicationContext, isNext = true) } },
                    onStrategyAPrev = { executeAsync("TWUtil Prev Deneniyor...") { TwCommandSender.executeStrategyA(applicationContext, isNext = false) } },
                    onStrategyA2Next = { executeAsync("TWUtil A2 Next Deneniyor...") { TwCommandSender.executeStrategyA2(applicationContext, isNext = true) } },
                    onStrategyA2Prev = { executeAsync("TWUtil A2 Prev Deneniyor...") { TwCommandSender.executeStrategyA2(applicationContext, isNext = false) } },
                    onStrategyA3Next = { executeAsync("TWUtil A3 Next (19) Deneniyor...") { TwCommandSender.executeStrategyA3(applicationContext, isNext = true) } },
                    onStrategyA3Prev = { executeAsync("TWUtil A3 Prev (21) Deneniyor...") { TwCommandSender.executeStrategyA3(applicationContext, isNext = false) } },
                    onCompileTest = { executeAsync("Speed-profile Derleme Deneniyor...") { TwCommandSender.executeCompileTest(applicationContext) } },
                    onToggleTwUtilListener = {
                        val active = TwCommandSender.toggleTwUtilListener(applicationContext)
                        Toast.makeText(this, if (active) "TWUtil Dinleyici Açıldı" else "TWUtil Dinleyici Kapatıldı", Toast.LENGTH_SHORT).show()
                    },
                    onStrategyBNext = { executeAsync("Broadcast Next Deneniyor...") { TwCommandSender.executeStrategyB(applicationContext, isNext = true) } },
                    onStrategyBPrev = { executeAsync("Broadcast Prev Deneniyor...") { TwCommandSender.executeStrategyB(applicationContext, isNext = false) } },
                    onStartLogcatCapture = {
                        LogcatCapture.startCapture(applicationContext, 15)
                        Toast.makeText(this, "15 sn logcat kaydı başladı! Araç tuşlarına basın.", Toast.LENGTH_LONG).show()
                    },
                    onOpenAccessibilitySettings = {
                        try {
                            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        } catch (e: Exception) {
                            Toast.makeText(this, "Ayarlar açılamadı: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDumpActiveWindow = {
                        startCountdownAndRun("DUMP") {
                            TwAccessibilityService.dumpActiveWindow(applicationContext)
                        }
                    },
                    onStrategyCNext = {
                        startCountdownAndRun("NEXT") {
                            TwAccessibilityService.clickMediaNode(applicationContext, isNext = true)
                        }
                    },
                    onStrategyCPrev = {
                        startCountdownAndRun("PREV") {
                            TwAccessibilityService.clickMediaNode(applicationContext, isNext = false)
                        }
                    },
                    onClearLog = { DiagLog.clear(applicationContext) },
                    onShareLog = { shareLogFile() }
                )
            }
        }
    }

    private fun startCountdownAndRun(actionKey: String, block: suspend () -> Unit) {
        if (countdownTarget.value != null) return
        countdownJob?.cancel()
        countdownJob = lifecycleScope.launch {
            countdownTarget.value = actionKey
            for (sec in 5 downTo 1) {
                countdownRemaining.value = sec
                delay(1000)
            }
            countdownTarget.value = null
            countdownRemaining.value = null
            withContext(Dispatchers.IO) {
                try {
                    block()
                } catch (t: Throwable) {
                    DiagLog.log(applicationContext, "[GENEL HATA] ${t.javaClass.simpleName}: ${t.message}")
                }
            }
        }
    }

    private fun executeAsync(loadingMsg: String, block: suspend () -> Unit) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                block()
            } catch (t: Throwable) {
                DiagLog.log(applicationContext, "[GENEL HATA] ${t.javaClass.simpleName}: ${t.message}")
            }
        }
    }

    private fun shareLogFile() {
        try {
            val file = DiagLog.getLogFile(applicationContext)
            if (!file.exists() || file.length() == 0L) {
                Toast.makeText(this, "Paylaşılacak log bulunamadı veya boş.", Toast.LENGTH_SHORT).show()
                return
            }

            val uri = FileProvider.getUriForFile(
                applicationContext,
                "${packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Topway Diagnostic Log - Astra J Launcher")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, "TW Teşhis Logunu Paylaş"))
        } catch (e: Exception) {
            Toast.makeText(this, "Paylaşım hatası: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun TwDiagnosticScreen(
    countdownTarget: String? = null,
    countdownRemaining: Int? = null,
    onBackPressed: () -> Unit,
    onRunProbe: () -> Unit,
    onStrategyANext: () -> Unit,
    onStrategyAPrev: () -> Unit,
    onStrategyA2Next: () -> Unit,
    onStrategyA2Prev: () -> Unit,
    onStrategyA3Next: () -> Unit,
    onStrategyA3Prev: () -> Unit,
    onCompileTest: () -> Unit,
    onToggleTwUtilListener: () -> Unit,
    onStrategyBNext: () -> Unit,
    onStrategyBPrev: () -> Unit,
    onStartLogcatCapture: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onDumpActiveWindow: () -> Unit,
    onStrategyCNext: () -> Unit,
    onStrategyCPrev: () -> Unit,
    onClearLog: () -> Unit,
    onShareLog: () -> Unit
) {
    val logs by DiagLog.logs.collectAsState()
    val listState = rememberLazyListState()

    // Auto-scroll to bottom as new logs arrive
    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            listState.animateScrollToItem(logs.size - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OpelPureBlack)
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // HEADER BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackPressed,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(OpelCockpitCard)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Geri",
                            tint = OpelTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(OpelPrimaryRed)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "TOPWAY (TW) DİAGNOSTİK MERKEZİ",
                        color = OpelTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onShareLog,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1B3A24),
                            contentColor = Color(0xFF4CAF50)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("LOGU PAYLAŞ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onClearLog,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OpelCockpitCard,
                            contentColor = OpelTextMuted
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, OpelMetallicBorder),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("TEMİZLE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // DUAL PANEL: Left is Control Actions, Right is Live Console
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // LEFT PANEL: ACTION BUTTONS (Width 360dp, Scrollable)
                Column(
                    modifier = Modifier
                        .width(360.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.dp, OpelMetallicDark, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 1. KEŞİF
                    SectionHeader("1. SİSTEM KEŞFİ (PROBE)")
                    ActionButton(
                        label = "KEŞİF ÇALIŞTIR (TwProbe)",
                        icon = Icons.Filled.Search,
                        color = OpelPrimaryRed,
                        onClick = onRunProbe
                    )
                    ActionButton(
                        label = "TWUtil Dinle (Aç/Kapat)",
                        icon = Icons.Filled.Hearing,
                        color = Color(0xFFCC5500),
                        onClick = onToggleTwUtilListener
                    )
                    ActionButton(
                        label = "Logcat Kaydı (15 sn)",
                        icon = Icons.Filled.Radio,
                        color = Color(0xFF8822AA),
                        onClick = onStartLogcatCapture
                    )
                    ActionButton(
                        label = "Derleme dene",
                        icon = Icons.Filled.Build,
                        color = Color(0xFF455A64),
                        onClick = onCompileTest
                    )

                    // 2. STRATEJİ A
                    SectionHeader("2. STRATEJİ A: TWUtil REFLECTION")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ActionButton(
                            label = "A: Next (19)",
                            icon = Icons.Filled.SkipNext,
                            color = OpelPrimaryRed,
                            modifier = Modifier.weight(1f),
                            onClick = onStrategyANext
                        )
                        ActionButton(
                            label = "A: Prev (21)",
                            icon = Icons.Filled.SkipPrevious,
                            color = OpelPrimaryRed,
                            modifier = Modifier.weight(1f),
                            onClick = onStrategyAPrev
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ActionButton(
                            label = "A2: Next byte[]",
                            icon = Icons.Filled.SkipNext,
                            color = Color(0xFFD32F2F),
                            modifier = Modifier.weight(1f),
                            onClick = onStrategyA2Next
                        )
                        ActionButton(
                            label = "A2: Prev byte[]",
                            icon = Icons.Filled.SkipPrevious,
                            color = Color(0xFFD32F2F),
                            modifier = Modifier.weight(1f),
                            onClick = onStrategyA2Prev
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ActionButton(
                            label = "A3: write(0x201,1,19)",
                            icon = Icons.Filled.SkipNext,
                            color = Color(0xFFC2185B),
                            modifier = Modifier.weight(1f),
                            onClick = onStrategyA3Next
                        )
                        ActionButton(
                            label = "A3: write(0x201,1,21)",
                            icon = Icons.Filled.SkipPrevious,
                            color = Color(0xFFC2185B),
                            modifier = Modifier.weight(1f),
                            onClick = onStrategyA3Prev
                        )
                    }

                    // 3. STRATEJİ B
                    SectionHeader("3. STRATEJİ B: BROADCAST ELEME")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ActionButton(
                            label = "B: Next Bcast",
                            icon = Icons.Filled.SkipNext,
                            color = Color(0xFF006699),
                            modifier = Modifier.weight(1f),
                            onClick = onStrategyBNext
                        )
                        ActionButton(
                            label = "B: Prev Bcast",
                            icon = Icons.Filled.SkipPrevious,
                            color = Color(0xFF006699),
                            modifier = Modifier.weight(1f),
                            onClick = onStrategyBPrev
                        )
                    }

                    // 4. STRATEJİ C
                    SectionHeader("4. STRATEJİ C: ERİŞİLEBİLİRLİK (FALLBACK)")
                    ActionButton(
                        label = "Erişilebilirlik Ayarları",
                        icon = Icons.Filled.AccessibilityNew,
                        color = Color(0xFF225577),
                        onClick = onOpenAccessibilitySettings
                    )

                    val isCountdownRunning = countdownRemaining != null

                    if (isCountdownRunning) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF1B5E20).copy(alpha = 0.25f))
                                .border(1.dp, Color(0xFF4CAF50), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Geri sayım: $countdownRemaining sn... (Müzik ekranına geçin)",
                                color = Color(0xFF81C784),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    ActionButton(
                        label = if (countdownTarget == "DUMP" && isCountdownRunning) {
                            "Ekranı Dök ($countdownRemaining sn...)"
                        } else {
                            "Ekranı Dök (Dump Tree)"
                        },
                        icon = Icons.Filled.Build,
                        color = Color(0xFF334455),
                        enabled = !isCountdownRunning,
                        onClick = onDumpActiveWindow
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ActionButton(
                            label = if (countdownTarget == "NEXT" && isCountdownRunning) {
                                "C: Next tıkla ($countdownRemaining...)"
                            } else {
                                "C: Next tıkla"
                            },
                            icon = Icons.Filled.SkipNext,
                            color = Color(0xFF1B5E20),
                            modifier = Modifier.weight(1f),
                            enabled = !isCountdownRunning,
                            onClick = onStrategyCNext
                        )
                        ActionButton(
                            label = if (countdownTarget == "PREV" && isCountdownRunning) {
                                "C: Prev tıkla ($countdownRemaining...)"
                            } else {
                                "C: Prev tıkla"
                            },
                            icon = Icons.Filled.SkipPrevious,
                            color = Color(0xFF1B5E20),
                            modifier = Modifier.weight(1f),
                            enabled = !isCountdownRunning,
                            onClick = onStrategyCPrev
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                Spacer(modifier = Modifier.width(10.dp))

                // RIGHT PANEL: LIVE CONSOLE LOG
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF070709))
                        .border(1.2.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CANLI LOG ÇIKTISI (${logs.size} satır)",
                            color = OpelTextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "tw_diag_log.txt",
                            color = OpelTextSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (logs.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Henüz log kaydı yok. Sol taraftaki bir test butonuna basın.",
                                color = OpelTextMuted,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            items(logs) { logLine ->
                                val lineColor = when {
                                    logLine.contains("HATA", ignoreCase = true) -> Color(0xFFFF5252)
                                    logLine.contains("BULUNDU", ignoreCase = true) || logLine.contains("TEPKİ", ignoreCase = true) -> Color(0xFF69F0AE)
                                    logLine.contains("MATCH", ignoreCase = true) -> Color(0xFFFFD740)
                                    logLine.contains("STRATEGY", ignoreCase = true) -> Color(0xFF40C4FF)
                                    else -> Color(0xFFECEFF1)
                                }
                                Text(
                                    text = logLine,
                                    color = lineColor,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = OpelPrimaryRed,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
    )
}

@Composable
private fun ActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = color.copy(alpha = if (enabled) 0.25f else 0.1f),
            contentColor = if (enabled) color else color.copy(alpha = 0.4f),
            disabledContainerColor = Color(0xFF141418),
            disabledContentColor = Color(0xFF555555)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (enabled) color.copy(alpha = 0.7f) else Color(0xFF2E2E34)
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

