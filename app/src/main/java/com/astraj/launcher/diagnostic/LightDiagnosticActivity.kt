package com.astraj.launcher.diagnostic

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.astraj.launcher.service.ScreenDisplayMode
import com.astraj.launcher.ui.theme.AstraJLauncherTheme
import com.astraj.launcher.ui.theme.OpelCockpitCard
import com.astraj.launcher.ui.theme.OpelCockpitSurface
import com.astraj.launcher.ui.theme.OpelMetallicBorder
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelPureBlack
import com.astraj.launcher.ui.theme.OpelTextMuted
import com.astraj.launcher.ui.theme.OpelTextPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LightDiagnosticActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideSystemBars()

        setContent {
            AstraJLauncherTheme {
                LightDiagnosticScreen(onClose = { finish() })
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing && LightDiagnosticRecorder.isRecording.value) {
            LightDiagnosticRecorder.stopRecording(applicationContext)
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.hide(WindowInsetsCompat.Type.systemBars())
        insetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

@Composable
private fun LightDiagnosticScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    val logs by LightDiagnosticRecorder.logs.collectAsState()
    val isRecording by LightDiagnosticRecorder.isRecording.collectAsState()

    var canWriteSettings by remember { mutableStateOf(Settings.System.canWrite(context)) }
    var statusBanner by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canWriteSettings = Settings.System.canWrite(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            listState.animateScrollToItem(logs.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OpelPureBlack)
            .padding(14.dp)
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(OpelCockpitSurface)
                .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(OpelPrimaryRed)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "FAR & PARLAKLIK DİAGNOSTİK",
                    color = OpelTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isRecording) OpelPrimaryRed.copy(alpha = 0.2f) else OpelCockpitCard)
                        .border(
                            1.dp,
                            if (isRecording) OpelPrimaryRed else OpelMetallicBorder,
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isRecording) OpelPrimaryRed else OpelTextMuted)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRecording) "KAYITTA" else "HAZIR",
                        color = if (isRecording) Color(0xFFFF8A80) else OpelTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OpelCockpitCard,
                    contentColor = OpelTextPrimary
                ),
                border = BorderStroke(1.dp, OpelMetallicBorder),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(text = "KAPAT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Main Split Body
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Column: Controls
            Column(
                modifier = Modifier
                    .weight(0.40f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Instructions Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "TEST ADIMLARI",
                        color = OpelPrimaryRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "1. SİSTEM TARAMASI + KAYDI BAŞLAT'a bas",
                        color = OpelTextPrimary,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "2. ARAÇ AYARLARI AÇ → Ekran modunu Otomatik → Hep Gündüz → Hep Gece → Otomatik değiştir",
                        color = OpelTextPrimary,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "3. Geri dön → KAYDI DURDUR → PAYLAŞ / DRIVE",
                        color = OpelTextPrimary,
                        fontSize = 11.sp
                    )
                }

                // Primary Record Toggle
                Button(
                    onClick = {
                        statusBanner = null
                        if (isRecording) {
                            LightDiagnosticRecorder.stopRecording(context)
                        } else {
                            LightDiagnosticRecorder.startRecording(context)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRecording) Color(0xFFB71C1C) else OpelPrimaryRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isRecording) "KAYDI DURDUR" else "KAYDI BAŞLAT",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                }

                // Marker + System Scan Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { LightDiagnosticRecorder.addMarker(context) },
                        enabled = isRecording,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4E3400),
                            contentColor = Color(0xFFFFD54F),
                            disabledContainerColor = OpelCockpitCard,
                            disabledContentColor = OpelTextMuted
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isRecording) Color(0xFFFFB300) else OpelMetallicBorder
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(text = "İŞARET KOY", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { LightDiagnosticRecorder.runSystemScan(context) },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OpelCockpitCard,
                            contentColor = OpelTextPrimary
                        ),
                        border = BorderStroke(1.dp, OpelMetallicBorder),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(text = "SİSTEM TARAMASI", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Car Settings Shortcut (to toggle Day / Night / Auto while recording)
                Button(
                    onClick = {
                        val pm = context.packageManager
                        val carSettingsIntent = pm.getLaunchIntentForPackage("com.dofun.carsetting")
                            ?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                            ?: Intent(Settings.ACTION_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        try {
                            context.startActivity(carSettingsIntent)
                        } catch (e: Exception) {
                            statusBanner = false to "Araç ayarları açılamadı: ${e.message ?: "hata"}"
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1A237E),
                        contentColor = Color(0xFF9FA8DA)
                    ),
                    border = BorderStroke(1.dp, Color(0xFF5C6BC0)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text(text = "ARAÇ AYARLARI AÇ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Brightness Test Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "PARLAKLIK KONTROL TESTİ",
                        color = OpelTextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )

                    if (!canWriteSettings) {
                        Button(
                            onClick = {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_WRITE_SETTINGS,
                                    Uri.parse("package:${context.packageName}")
                                ).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF3E2723),
                                contentColor = Color(0xFFFFAB91)
                            ),
                            border = BorderStroke(1.dp, Color(0xFFFF7043)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = "PARLAKLIK İZNİ VER", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                LightDiagnosticRecorder.testSetBrightness(context, 10, isNightMode = true)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OpelCockpitCard,
                                contentColor = OpelTextPrimary
                            ),
                            border = BorderStroke(1.dp, OpelMetallicBorder),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Text(text = "PARLAKLIK 10", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                LightDiagnosticRecorder.testSetBrightness(context, 1, isNightMode = true)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OpelCockpitCard,
                                contentColor = OpelTextPrimary
                            ),
                            border = BorderStroke(1.dp, OpelMetallicBorder),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Text(text = "PARLAKLIK 1", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val modeButtons = listOf(
                            "OTO" to ScreenDisplayMode.AUTO,
                            "GÜNDÜZ" to ScreenDisplayMode.ALWAYS_DAY,
                            "GECE" to ScreenDisplayMode.ALWAYS_NIGHT
                        )
                        modeButtons.forEach { (label, mode) ->
                            Button(
                                onClick = {
                                    LightDiagnosticRecorder.testSetScreenDisplayMode(context, mode)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OpelCockpitCard,
                                    contentColor = OpelTextPrimary
                                ),
                                border = BorderStroke(1.dp, OpelMetallicBorder),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            LightDiagnosticRecorder.testProbeScreenMode(context)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4E3400),
                            contentColor = Color(0xFFFFD54F)
                        ),
                        border = BorderStroke(1.dp, Color(0xFFFFB300)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(text = "MOD PROBE (GÜNDÜZ BUL)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Export & Clear Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                val result = withContext(Dispatchers.IO) {
                                    LightDiagnosticRecorder.exportToDownloads(context)
                                }
                                statusBanner = result.fold(
                                    onSuccess = { path -> true to "Kaydedildi: $path" },
                                    onFailure = { err -> false to "Hata: ${err.message ?: "bilinmeyen"}" }
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1B5E20),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(text = "DOWNLOAD'A KAYDET", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            statusBanner = null
                            LightDiagnosticRecorder.clear(context)
                        },
                        modifier = Modifier
                            .weight(0.6f)
                            .height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OpelCockpitCard,
                            contentColor = OpelTextMuted
                        ),
                        border = BorderStroke(1.dp, OpelMetallicBorder),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(text = "TEMİZLE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Share / Google Drive Button
                Button(
                    onClick = {
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                LightDiagnosticRecorder.prepareShareFile(context)
                            }
                            result.fold(
                                onSuccess = { file ->
                                    try {
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            file
                                        )
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            putExtra(Intent.EXTRA_SUBJECT, file.name)
                                            clipData = ClipData.newRawUri(file.name, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        val chooser = Intent.createChooser(
                                            shareIntent,
                                            "Log Dosyasını Paylaş (Drive)"
                                        )
                                        context.startActivity(chooser)
                                        statusBanner = true to "Paylaşım açıldı: ${file.name}"
                                    } catch (e: Exception) {
                                        statusBanner = false to "Paylaşım hatası: ${e.message ?: "bilinmeyen"}"
                                    }
                                },
                                onFailure = { err ->
                                    statusBanner = false to "Hata: ${err.message ?: "bilinmeyen"}"
                                }
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1565C0),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text(text = "PAYLAŞ / DRIVE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                statusBanner?.let { (success, msg) ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (success) Color(0xFF0D2812) else Color(0xFF2B0B0E))
                            .border(
                                1.dp,
                                if (success) Color(0xFF4CAF50) else OpelPrimaryRed,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = msg,
                            color = if (success) Color(0xFFA5D6A7) else Color(0xFFFF8A80),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Right Column: Live Monospace Log Terminal
            Box(
                modifier = Modifier
                    .weight(0.60f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF050608))
                    .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                if (logs.isEmpty()) {
                    Text(
                        text = "Henüz kayıt yok. Soldan 'SİSTEM TARAMASI' veya 'KAYDI BAŞLAT' butonuna bas.",
                        color = OpelTextMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        items(logs) { line ->
                            Text(
                                text = line,
                                color = logLineColor(line),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun logLineColor(line: String): Color = when {
    line.contains("[MARKER") -> Color(0xFFFFD54F)
    line.contains("[SETTING]") || line.contains("[BACKLIGHT]") || line.contains("[PROP DIFF]") -> Color(0xFF81C784)
    line.contains("[MATCH]") -> Color(0xFF4DD0E1)
    line.contains("[TEST") -> Color(0xFFFFB74D)
    line.contains("HATA") || line.contains("[ERR") -> Color(0xFFFF8A80)
    else -> OpelTextPrimary
}
