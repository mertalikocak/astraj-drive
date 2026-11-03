package com.astraj.launcher.ui.components

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.astraj.launcher.diagnostic.TwDiagnosticActivity
import com.astraj.launcher.domain.model.LauncherFontFamily
import com.astraj.launcher.domain.model.LauncherSettings
import com.astraj.launcher.ui.theme.OpelCockpitCard
import com.astraj.launcher.ui.theme.OpelCockpitSurface
import com.astraj.launcher.ui.theme.OpelMetallicBorder
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelPureBlack
import com.astraj.launcher.ui.theme.OpelTextMuted
import com.astraj.launcher.ui.theme.OpelTextPrimary
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSettingsSheet(
    currentSettings: LauncherSettings,
    isNotificationAccessGranted: Boolean,
    onSaveSettings: (LauncherSettings) -> Unit,
    onOpenSystemSettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedFont by remember { mutableStateOf(currentSettings.fontFamily) }
    var logoSize by remember { mutableFloatStateOf(currentSettings.centerLogoSize) }
    var iconSize by remember { mutableFloatStateOf(currentSettings.menuIconSize) }
    var menuTextSize by remember { mutableFloatStateOf(currentSettings.menuTextSizeSp) }
    var menuItemHeight by remember { mutableFloatStateOf(currentSettings.menuItemHeightDp) }
    var bottomBarHeight by remember { mutableFloatStateOf(currentSettings.bottomBarHeightDp) }
    var redGlowIntensity by remember { mutableFloatStateOf(currentSettings.redAmbientGlowIntensity) }
    var uiScale by remember { mutableIntStateOf(currentSettings.uiScalePercent) }
    var bottomOffset by remember { mutableFloatStateOf(currentSettings.bottomOffsetDp) }
    var topOffset by remember { mutableFloatStateOf(currentSettings.topOffsetDp) }
    var leftOffset by remember { mutableFloatStateOf(currentSettings.leftOffsetDp) }
    var rightOffset by remember { mutableFloatStateOf(currentSettings.rightOffsetDp) }

    fun notifyChange() {
        onSaveSettings(
            LauncherSettings(
                fontFamily = selectedFont,
                centerLogoSize = logoSize,
                menuIconSize = iconSize,
                menuTextSizeSp = menuTextSize,
                menuItemHeightDp = menuItemHeight,
                bottomBarHeightDp = bottomBarHeight,
                redAmbientGlowIntensity = redGlowIntensity,
                uiScalePercent = uiScale,
                bottomOffsetDp = bottomOffset,
                topOffsetDp = topOffset,
                leftOffsetDp = leftOffset,
                rightOffsetDp = rightOffset
            )
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = OpelPureBlack,
        dragHandle = null,
        modifier = Modifier.fillMaxHeight(0.92f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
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
                        text = "TEMA VE EKRAN AYARLARI",
                        color = OpelTextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Reset all to default button
                    Button(
                        onClick = {
                            selectedFont = LauncherFontFamily.MODERN_SANS
                            logoSize = 190f
                            iconSize = 24f
                            menuTextSize = 14f
                            menuItemHeight = 50f
                            bottomBarHeight = 76f
                            redGlowIntensity = 0.7f
                            uiScale = 100
                            bottomOffset = 0f
                            topOffset = 0f
                            leftOffset = 0f
                            rightOffset = 0f
                            onSaveSettings(LauncherSettings())
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF221111),
                            contentColor = OpelPrimaryRed
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, OpelPrimaryRed.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "VARSAYILAN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Open Android settings button
                    Button(
                        onClick = onOpenSystemSettings,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OpelCockpitCard,
                            contentColor = OpelTextPrimary
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, OpelMetallicBorder),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ANDROID AYARLARI",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(OpelCockpitCard)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = OpelTextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Scrollable Settings Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 0. BLUETOOTH & MEDYA BİLGİ ERİŞİMİ
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isNotificationAccessGranted) Color(0xFF0D140E) else Color(0xFF1F0B0D))
                        .border(
                            1.2.dp,
                            if (isNotificationAccessGranted) Color(0xFF2E7D32) else OpelPrimaryRed,
                            RoundedCornerShape(10.dp)
                        )
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "BLUETOOTH & MEDYA BİLGİ ERİŞİMİ",
                                color = if (isNotificationAccessGranted) Color(0xFF81C784) else OpelPrimaryRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isNotificationAccessGranted)
                                    "Erişim Açık: Bluetooth şarkı ve sanatçı bilgileri alt barda gösteriliyor."
                                else
                                    "Bluetooth şarkı adlarının alt barda görünmesi için bildirim erişimi iznini açın.",
                                color = OpelTextMuted,
                                fontSize = 11.sp
                            )
                        }

                        if (!isNotificationAccessGranted) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = onOpenNotificationSettings,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OpelPrimaryRed,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "İZİN VER",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 0.5. TOPWAY MEDYA DİAGNOSTİK MERKEZİ
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF13101E))
                        .border(1.2.dp, Color(0xFF7E57C2), RoundedCornerShape(10.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TOPWAY (TW) MEDYA DİAGNOSTİK MERKEZİ",
                                color = Color(0xFFB39DDB),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "TWUtil reflection, broadcast ve accessibility keşif ve log araçlarını açar.",
                                color = OpelTextMuted,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Button(
                            onClick = {
                                context.startActivity(Intent(context, TwDiagnosticActivity::class.java))
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF5E35B1),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "DİAGNOSTİK",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 1. EKRAN KENAR BOŞLUKLARI (ALT, ÜST, SOL, SAĞ)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.2.dp, OpelPrimaryRed.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "EKRAN KENAR BOŞLUKLARI (ÇERÇEVE AYARI)",
                        color = OpelPrimaryRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Ekran çerçeveye taşma yapıyorsa kenarları bağımsız ayarlayabilirsiniz",
                        color = OpelTextMuted,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 1. SATIR: ALT BOŞLUK ve ÜST BOŞLUK
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // ALT BOŞLUK
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(OpelCockpitCard)
                                .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ALT BOŞLUK",
                                    color = OpelPrimaryRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${bottomOffset.roundToInt()} dp",
                                    color = OpelTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = bottomOffset,
                                onValueChange = {
                                    bottomOffset = it
                                    notifyChange()
                                },
                                valueRange = 0f..80f,
                                steps = 80,
                                colors = SliderDefaults.colors(
                                    thumbColor = OpelPrimaryRed,
                                    activeTrackColor = OpelPrimaryRed,
                                    inactiveTrackColor = OpelCockpitSurface
                                )
                            )
                        }

                        // ÜST BOŞLUK
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(OpelCockpitCard)
                                .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ÜST BOŞLUK",
                                    color = OpelPrimaryRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${topOffset.roundToInt()} dp",
                                    color = OpelTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = topOffset,
                                onValueChange = {
                                    topOffset = it
                                    notifyChange()
                                },
                                valueRange = 0f..60f,
                                steps = 60,
                                colors = SliderDefaults.colors(
                                    thumbColor = OpelPrimaryRed,
                                    activeTrackColor = OpelPrimaryRed,
                                    inactiveTrackColor = OpelCockpitSurface
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2. SATIR: SOL BOŞLUK ve SAĞ BOŞLUK
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // SOL BOŞLUK
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(OpelCockpitCard)
                                .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "SOL BOŞLUK",
                                    color = OpelPrimaryRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${leftOffset.roundToInt()} dp",
                                    color = OpelTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = leftOffset,
                                onValueChange = {
                                    leftOffset = it
                                    notifyChange()
                                },
                                valueRange = 0f..60f,
                                steps = 60,
                                colors = SliderDefaults.colors(
                                    thumbColor = OpelPrimaryRed,
                                    activeTrackColor = OpelPrimaryRed,
                                    inactiveTrackColor = OpelCockpitSurface
                                )
                            )
                        }

                        // SAĞ BOŞLUK
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(OpelCockpitCard)
                                .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "SAĞ BOŞLUK",
                                    color = OpelPrimaryRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${rightOffset.roundToInt()} dp",
                                    color = OpelTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = rightOffset,
                                onValueChange = {
                                    rightOffset = it
                                    notifyChange()
                                },
                                valueRange = 0f..60f,
                                steps = 60,
                                colors = SliderDefaults.colors(
                                    thumbColor = OpelPrimaryRed,
                                    activeTrackColor = OpelPrimaryRed,
                                    inactiveTrackColor = OpelCockpitSurface
                                )
                            )
                        }
                    }
                }

                // 6. Alt Medya ve Kontrol Barı Boyut Ayarı (60dp - 110dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.2.dp, OpelPrimaryRed.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ALT MEDYA VE KONTROL BARI BOYUTU",
                                color = OpelPrimaryRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Alt bar yüksekliği, şarkı yazıları ve butonların büyüklüğü",
                                color = OpelTextMuted,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = "${bottomBarHeight.roundToInt()} dp",
                            color = OpelTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Slider(
                        value = bottomBarHeight,
                        onValueChange = {
                            bottomBarHeight = it
                            notifyChange()
                        },
                        valueRange = 60f..110f,
                        steps = 25,
                        colors = SliderDefaults.colors(
                            thumbColor = OpelPrimaryRed,
                            activeTrackColor = OpelPrimaryRed,
                            inactiveTrackColor = OpelCockpitCard
                        )
                    )
                }

                // 7. Kırmızı Ambiyans Parlama Seviyesi (0% - 100%)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.2.dp, OpelPrimaryRed.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "KIRMIZI AMBİYANS PARLAMA SEVİYESİ",
                                color = OpelPrimaryRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Orta logo halkası ve alt konsol kırmızı ışık yoğunluğu",
                                color = OpelTextMuted,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = "${(redGlowIntensity * 100).roundToInt()} %",
                            color = OpelTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Slider(
                        value = redGlowIntensity,
                        onValueChange = {
                            redGlowIntensity = it
                            notifyChange()
                        },
                        valueRange = 0.0f..1.0f,
                        steps = 20,
                        colors = SliderDefaults.colors(
                            thumbColor = OpelPrimaryRed,
                            activeTrackColor = OpelPrimaryRed,
                            inactiveTrackColor = OpelCockpitCard
                        )
                    )
                }

                // 3. Yazı Fontu (Font Family)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "YAZI TİPİ (FONT)",
                        color = OpelPrimaryRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LauncherFontFamily.values().forEach { font ->
                            val isSelected = (selectedFont == font)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Color(0xFF221111) else OpelCockpitCard)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) OpelPrimaryRed else OpelMetallicBorder,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        selectedFont = font
                                        notifyChange()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = font.label,
                                    color = if (isSelected) OpelPrimaryRed else OpelTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontFamily = when (font) {
                                        LauncherFontFamily.MODERN_SANS -> FontFamily.SansSerif
                                        LauncherFontFamily.DIGITAL_TECH -> FontFamily.Monospace
                                        LauncherFontFamily.CLASSIC_SERIF -> FontFamily.Serif
                                    }
                                )
                            }
                        }
                    }
                }

                // 4. Ortadaki Logo Boyutu Slider (140dp - 240dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ORTADAKİ OPEL LOGO BOYUTU",
                            color = OpelPrimaryRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "${logoSize.roundToInt()} dp",
                            color = OpelTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Slider(
                        value = logoSize,
                        onValueChange = {
                            logoSize = it
                            notifyChange()
                        },
                        valueRange = 140f..240f,
                        steps = 20,
                        colors = SliderDefaults.colors(
                            thumbColor = OpelPrimaryRed,
                            activeTrackColor = OpelPrimaryRed,
                            inactiveTrackColor = OpelCockpitCard
                        )
                    )
                }

                // 5. YAN MENÜLER VE YAZI BOYUTU (ÖLÇEKLENDİRME)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "YAN MENÜLER: YAZI BOYUTU VE DİKEY GENİŞLEME",
                        color = OpelPrimaryRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Yazı Boyutu (11sp - 22sp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(OpelCockpitCard)
                                .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "YAZI BOYUTU",
                                    color = OpelPrimaryRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${menuTextSize.roundToInt()} sp",
                                    color = OpelTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = menuTextSize,
                                onValueChange = {
                                    menuTextSize = it
                                    notifyChange()
                                },
                                valueRange = 11f..22f,
                                steps = 11,
                                colors = SliderDefaults.colors(
                                    thumbColor = OpelPrimaryRed,
                                    activeTrackColor = OpelPrimaryRed,
                                    inactiveTrackColor = OpelCockpitSurface
                                )
                            )
                        }

                        // Satır Yüksekliği / Dikey Genişleme (40dp - 75dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(OpelCockpitCard)
                                .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "DİKEY GENİŞLEME",
                                    color = OpelPrimaryRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${menuItemHeight.roundToInt()} dp",
                                    color = OpelTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = menuItemHeight,
                                onValueChange = {
                                    menuItemHeight = it
                                    notifyChange()
                                },
                                valueRange = 40f..75f,
                                steps = 35,
                                colors = SliderDefaults.colors(
                                    thumbColor = OpelPrimaryRed,
                                    activeTrackColor = OpelPrimaryRed,
                                    inactiveTrackColor = OpelCockpitSurface
                                )
                            )
                        }
                    }
                }

                // 6. Alt Medya ve Kontrol Barı Boyut Ayarı (60dp - 110dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.2.dp, OpelPrimaryRed.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ALT MEDYA VE KONTROL BARI BOYUTU",
                                color = OpelPrimaryRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Alt bar yüksekliği, şarkı yazıları ve butonların büyüklüğü",
                                color = OpelTextMuted,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = "${bottomBarHeight.roundToInt()} dp",
                            color = OpelTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Slider(
                        value = bottomBarHeight,
                        onValueChange = {
                            bottomBarHeight = it
                            notifyChange()
                        },
                        valueRange = 60f..110f,
                        steps = 25,
                        colors = SliderDefaults.colors(
                            thumbColor = OpelPrimaryRed,
                            activeTrackColor = OpelPrimaryRed,
                            inactiveTrackColor = OpelCockpitCard
                        )
                    )
                }

                // 7. Kırmızı Ambiyans Parlama Seviyesi (0% - 100%)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.2.dp, OpelPrimaryRed.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "KIRMIZI AMBİYANS PARLAMA SEVİYESİ",
                                color = OpelPrimaryRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Orta logo halkası ve alt konsol kırmızı ışık yoğunluğu",
                                color = OpelTextMuted,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = "${(redGlowIntensity * 100).roundToInt()} %",
                            color = OpelTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Slider(
                        value = redGlowIntensity,
                        onValueChange = {
                            redGlowIntensity = it
                            notifyChange()
                        },
                        valueRange = 0.0f..1.0f,
                        steps = 20,
                        colors = SliderDefaults.colors(
                            thumbColor = OpelPrimaryRed,
                            activeTrackColor = OpelPrimaryRed,
                            inactiveTrackColor = OpelCockpitCard
                        )
                    )
                }

                // 6. Menü İkon / Logo Boyutu (18dp - 32dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "YAN MENÜ İKON VE LOGO BOYUTU",
                            color = OpelPrimaryRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "${iconSize.roundToInt()} dp",
                            color = OpelTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Slider(
                        value = iconSize,
                        onValueChange = {
                            iconSize = it
                            notifyChange()
                        },
                        valueRange = 18f..32f,
                        steps = 14,
                        colors = SliderDefaults.colors(
                            thumbColor = OpelPrimaryRed,
                            activeTrackColor = OpelPrimaryRed,
                            inactiveTrackColor = OpelCockpitCard
                        )
                    )
                }

                // 6. Genel Ölçek (80% - 120%)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GENEL ARAYÜZ ÖLÇEĞİ",
                            color = OpelPrimaryRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "$uiScale %",
                            color = OpelTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Slider(
                        value = uiScale.toFloat(),
                        onValueChange = {
                            uiScale = it.roundToInt()
                            notifyChange()
                        },
                        valueRange = 80f..120f,
                        steps = 8,
                        colors = SliderDefaults.colors(
                            thumbColor = OpelPrimaryRed,
                            activeTrackColor = OpelPrimaryRed,
                            inactiveTrackColor = OpelCockpitCard
                        )
                    )
                }
            }
        }
    }
}
