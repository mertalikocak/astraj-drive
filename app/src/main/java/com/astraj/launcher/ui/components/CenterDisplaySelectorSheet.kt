package com.astraj.launcher.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astraj.launcher.domain.model.AppLanguage
import com.astraj.launcher.domain.model.AppStrings
import com.astraj.launcher.domain.model.CenterDisplayMode
import com.astraj.launcher.domain.model.CenterWaitWidget
import com.astraj.launcher.domain.model.MusicAnimIntensity
import com.astraj.launcher.service.SpeedProvider
import com.astraj.launcher.service.SpeedStatus
import com.astraj.launcher.ui.theme.OpelCockpitCard
import com.astraj.launcher.ui.theme.OpelCockpitSurface
import com.astraj.launcher.ui.theme.OpelMetallicBorder
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelPureBlack
import com.astraj.launcher.ui.theme.OpelTextMuted
import com.astraj.launcher.ui.theme.OpelTextPrimary

@Composable
fun CenterDisplaySelectorSheet(
    currentMode: CenterDisplayMode,
    currentWaitWidget: CenterWaitWidget = CenterWaitWidget.LOGO,
    centerMusicAnim: Boolean = false,
    centerMusicAnimIntensity: MusicAnimIntensity = MusicAnimIntensity.HIGH,
    appLanguage: AppLanguage = AppLanguage.TURKISH,
    onSelectMode: (CenterDisplayMode) -> Unit,
    onSelectWaitWidget: ((CenterWaitWidget) -> Unit)? = null,
    onToggleMusicAnim: ((Boolean) -> Unit)? = null,
    onSelectMusicAnimIntensity: ((MusicAnimIntensity) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OpelPureBlack)
    ) {
        // Cockpit Ambient Horizon Accents
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x35E10613), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0x40E10613))
                    )
                )
        )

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
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OpelCockpitCard,
                            contentColor = OpelTextPrimary
                        ),
                        border = BorderStroke(1.dp, OpelMetallicBorder),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = AppStrings.back(appLanguage),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = AppStrings.back(appLanguage), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.width(14.dp))
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(OpelPrimaryRed)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = AppStrings.centerSelectorTitle(appLanguage),
                        color = OpelTextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(40.dp)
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

            Spacer(modifier = Modifier.height(16.dp))

            // 4 Choices in 2 Rows x 2 Columns Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Row 1: App Logo & Opel Logo
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DisplayModeCard(
                        title = CenterDisplayMode.APP_LOGO.getLabel(appLanguage),
                        description = CenterDisplayMode.APP_LOGO.getDescription(appLanguage),
                        icon = Icons.Filled.DirectionsCar,
                        isSelected = currentMode == CenterDisplayMode.APP_LOGO,
                        onClick = { onSelectMode(CenterDisplayMode.APP_LOGO) },
                        modifier = Modifier.weight(1f)
                    )

                    DisplayModeCard(
                        title = CenterDisplayMode.OPEL_LOGO.getLabel(appLanguage),
                        description = CenterDisplayMode.OPEL_LOGO.getDescription(appLanguage),
                        icon = Icons.Filled.DirectionsCar,
                        isSelected = currentMode == CenterDisplayMode.OPEL_LOGO,
                        onClick = { onSelectMode(CenterDisplayMode.OPEL_LOGO) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 2: Digital & Analog Speedometers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DisplayModeCard(
                        title = CenterDisplayMode.DIGITAL_SPEEDOMETER.getLabel(appLanguage),
                        description = CenterDisplayMode.DIGITAL_SPEEDOMETER.getDescription(appLanguage),
                        icon = Icons.Filled.Pin,
                        isSelected = currentMode == CenterDisplayMode.DIGITAL_SPEEDOMETER,
                        onClick = { onSelectMode(CenterDisplayMode.DIGITAL_SPEEDOMETER) },
                        modifier = Modifier.weight(1f)
                    )

                    DisplayModeCard(
                        title = CenterDisplayMode.ANALOG_SPEEDOMETER.getLabel(appLanguage),
                        description = CenterDisplayMode.ANALOG_SPEEDOMETER.getDescription(appLanguage),
                        icon = Icons.Filled.Speed,
                        isSelected = currentMode == CenterDisplayMode.ANALOG_SPEEDOMETER,
                        onClick = { onSelectMode(CenterDisplayMode.ANALOG_SPEEDOMETER) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 3: Analog Clock
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DisplayModeCard(
                        title = CenterDisplayMode.ANALOG_CLOCK.getLabel(appLanguage),
                        description = CenterDisplayMode.ANALOG_CLOCK.getDescription(appLanguage),
                        icon = Icons.Filled.AccessTime,
                        isSelected = currentMode == CenterDisplayMode.ANALOG_CLOCK,
                        onClick = { onSelectMode(CenterDisplayMode.ANALOG_CLOCK) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // GPS Bekleme Ekranı Seçici (Yalnızca Merkez Bileşen Hız Göstergesiyken Görünür)
                if (currentMode == CenterDisplayMode.DIGITAL_SPEEDOMETER ||
                    currentMode == CenterDisplayMode.ANALOG_SPEEDOMETER
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(OpelCockpitSurface)
                            .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = AppStrings.settingGpsWaitWidget(appLanguage).uppercase(),
                            color = OpelPrimaryRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = AppStrings.settingGpsWaitWidgetDesc(appLanguage),
                            color = OpelTextMuted,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CenterWaitWidget.values().forEach { waitWidget ->
                                val isSelected = (currentWaitWidget == waitWidget)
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
                                        .clickable { onSelectWaitWidget?.invoke(waitWidget) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = waitWidget.getLabel(appLanguage),
                                        color = if (isSelected) OpelPrimaryRed else OpelTextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                // Müzik Animasyonu Ayarları (B1)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = AppStrings.musicAnimTitle(appLanguage),
                        color = OpelPrimaryRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // 1. Müzik animasyonu anahtarı
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp)
                        ) {
                            Text(
                                text = AppStrings.musicAnim(appLanguage),
                                color = OpelTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = AppStrings.musicAnimDesc(appLanguage),
                                color = OpelTextMuted,
                                fontSize = 11.sp
                            )
                        }

                        Switch(
                            checked = centerMusicAnim,
                            onCheckedChange = { isChecked ->
                                onToggleMusicAnim?.invoke(isChecked)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = OpelPrimaryRed,
                                uncheckedThumbColor = OpelTextMuted,
                                uncheckedTrackColor = OpelCockpitCard,
                                uncheckedBorderColor = OpelMetallicBorder
                            )
                        )
                    }

                    // 2. Hareket Şiddeti seçici (Düşük / Orta / Yüksek)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = AppStrings.musicAnimIntensity(appLanguage),
                        color = OpelTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MusicAnimIntensity.values().forEach { item ->
                            val isSelected = (centerMusicAnimIntensity == item)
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
                                    .clickable { onSelectMusicAnimIntensity?.invoke(item) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item.getLabel(appLanguage),
                                    color = if (isSelected) OpelPrimaryRed else OpelTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Canlı GPS Bilgisi Bölümü (A2 - Yalnızca Merkez Bileşen Hız Göstergesiyken Görünür)
                if (currentMode == CenterDisplayMode.DIGITAL_SPEEDOMETER ||
                    currentMode == CenterDisplayMode.ANALOG_SPEEDOMETER
                ) {
                    val speedStatus by SpeedProvider.status.collectAsState()
                    val satellites by SpeedProvider.satellites.collectAsState()
                    val debugInfoText by SpeedProvider.debugInfo.collectAsState()

                    val statusDescription = when (speedStatus) {
                        SpeedStatus.SEARCHING -> if (appLanguage == AppLanguage.ENGLISH) "Searching GPS" else "GPS aranıyor"
                        SpeedStatus.OK -> if (appLanguage == AppLanguage.ENGLISH) "Location acquired" else "Konum alındı"
                        SpeedStatus.NO_PERMISSION -> if (appLanguage == AppLanguage.ENGLISH) "Location permission missing" else "Konum izni yok"
                        SpeedStatus.GPS_OFF -> if (appLanguage == AppLanguage.ENGLISH) "Location disabled" else "Konum kapalı"
                    }
                    val infoPrefix = if (appLanguage == AppLanguage.ENGLISH) "Info" else "Bilgi"
                    val infoFirstLine = if (satellites.isNotBlank()) {
                        "$infoPrefix: $statusDescription | $satellites"
                    } else {
                        "$infoPrefix: $statusDescription"
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(OpelCockpitSurface)
                            .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = AppStrings.gpsInfoTitle(appLanguage),
                            color = OpelPrimaryRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = infoFirstLine,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = debugInfoText,
                            color = Color(0xFFD6D6DC),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DisplayModeCard(
    title: String,
    description: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(130.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) Color(0xFF1E0A0C) else OpelCockpitSurface)
            .border(
                width = if (isSelected) 1.8.dp else 1.dp,
                color = if (isSelected) OpelPrimaryRed else OpelMetallicBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) OpelPrimaryRed.copy(alpha = 0.25f) else Color(0x22333333))
                    .border(
                        1.dp,
                        if (isSelected) OpelPrimaryRed else Color(0x44888888),
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) OpelPrimaryRed else OpelTextPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = if (isSelected) OpelPrimaryRed else OpelTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    color = OpelTextMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }

            if (isSelected) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(OpelPrimaryRed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Seçili",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

